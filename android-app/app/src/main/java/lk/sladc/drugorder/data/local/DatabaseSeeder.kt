package lk.sladc.drugorder.data.local

import android.content.Context
import android.util.Log
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

sealed interface SeedResult {
    data class Success(val categoryCount: Int, val drugCount: Int) : SeedResult
    data class Error(val messageSi: String, val cause: Throwable? = null) : SeedResult
}

object DatabaseSeeder {
    private const val TAG = "DatabaseSeeder"
    private const val SEED_ASSET_NAME = "sladc_seed_2026.sql"
    const val EXPECTED_CATEGORY_COUNT = 32
    const val EXPECTED_DRUG_COUNT = 242

    private val seedMutex = Mutex()

    private val INSERT_PREFIX_REGEX = Regex(
        pattern = """^(?:INSERT\s+(?:OR\s+(?:ABORT|FAIL|IGNORE|REPLACE|ROLLBACK)\s+)?INTO|REPLACE\s+INTO)\s+""",
        options = setOf(RegexOption.IGNORE_CASE)
    )

    private val TARGET_TABLE_REGEX = Regex(
        pattern = """^(?:INSERT\s+(?:OR\s+(?:ABORT|FAIL|IGNORE|REPLACE|ROLLBACK)\s+)?INTO|REPLACE\s+INTO)\s+[`"\[]?([A-Za-z_][A-Za-z0-9_]*)[`"\]]?""",
        options = setOf(RegexOption.IGNORE_CASE)
    )

    suspend fun seedIfEmpty(database: AppDatabase, context: Context): SeedResult =
        seedMutex.withLock {
            withContext(Dispatchers.IO) {
                try {
                    val dao = database.drugOrderDao()
                    val existingCategories = dao.getCategoryCount()
                    val existingDrugs = dao.getDrugCount()

                    if (existingCategories >= EXPECTED_CATEGORY_COUNT &&
                        existingDrugs >= EXPECTED_DRUG_COUNT
                    ) {
                        return@withContext SeedResult.Success(existingCategories, existingDrugs)
                    }

                    val rawSql = context.assets.open(SEED_ASSET_NAME)
                        .bufferedReader(Charsets.UTF_8)
                        .use { it.readText() }

                    val statements = splitSqlStatements(rawSql)
                    val categorized = classifyStatements(statements)

                    if (categorized.categoryInserts.isEmpty() || categorized.drugInserts.isEmpty()) {
                        return@withContext SeedResult.Error(
                            "දත්ත ගොනුවෙන් ප්‍රවර්ග හෝ ඖෂධ දත්ත කියවීමට නොහැකි විය."
                        )
                    }

                    val writableDb = database.openHelper.writableDatabase
                    executeSeedStatements(writableDb, categorized)

                    database.invalidationTracker.refreshVersionsAsync()

                    val finalCategories = dao.getCategoryCount()
                    val finalDrugs = dao.getDrugCount()

                    if (finalCategories < EXPECTED_CATEGORY_COUNT || finalDrugs < EXPECTED_DRUG_COUNT) {
                        SeedResult.Error(
                            "දත්ත ගබඩාව සම්පූර්ණයෙන් පිරවීමට නොහැකි විය (ප්‍රවර්ග: $finalCategories/$EXPECTED_CATEGORY_COUNT, ඖෂධ: $finalDrugs/$EXPECTED_DRUG_COUNT). කරුණාකර නැවත උත්සාහ කරන්න."
                        )
                    } else {
                        SeedResult.Success(finalCategories, finalDrugs)
                    }
                } catch (t: Throwable) {
                    Log.e(TAG, "Failed to seed database from $SEED_ASSET_NAME", t)
                    SeedResult.Error(
                        messageSi = "ඖෂධ දත්ත ගබඩාව පූරණය කිරීමේ දෝෂයකි: ${t.localizedMessage ?: "නොදන්නා දෝෂයකි"}",
                        cause = t
                    )
                }
            }
        }

    private fun executeSeedStatements(
        writableDb: SupportSQLiteDatabase,
        categorized: CategorizedStatements
    ) {
        check(!writableDb.inTransaction()) {
            "PRAGMA foreign_keys cannot be toggled inside an active SQLite transaction."
        }

        writableDb.execSQL("PRAGMA foreign_keys = OFF")
        try {
            writableDb.beginTransaction()
            try {
                categorized.categoryInserts.forEach { sql -> writableDb.execSQL(sql) }
                categorized.drugInserts.forEach { sql -> writableDb.execSQL(sql) }
                categorized.otherInserts.forEach { sql -> writableDb.execSQL(sql) }
                writableDb.setTransactionSuccessful()
            } finally {
                if (writableDb.inTransaction()) {
                    writableDb.endTransaction()
                }
            }
        } finally {
            if (!writableDb.inTransaction()) {
                writableDb.execSQL("PRAGMA foreign_keys = ON")
            }
        }
    }

    internal data class CategorizedStatements(
        val categoryInserts: List<String>,
        val drugInserts: List<String>,
        val otherInserts: List<String>
    )

    internal fun classifyStatements(statements: List<String>): CategorizedStatements {
        val categoryInserts = mutableListOf<String>()
        val drugInserts = mutableListOf<String>()
        val otherInserts = mutableListOf<String>()

        for (rawStatement in statements) {
            val trimmed = rawStatement.trim()
            if (trimmed.isEmpty()) continue

            val upper = trimmed.uppercase()
            if (upper.startsWith("PRAGMA") ||
                upper.startsWith("BEGIN") ||
                upper.startsWith("COMMIT") ||
                upper.startsWith("END") ||
                upper.startsWith("ROLLBACK") ||
                upper.startsWith("CREATE") ||
                upper.startsWith("DROP") ||
                upper.startsWith("ALTER") ||
                upper.startsWith("DELETE")
            ) {
                continue
            }

            val tableMatch = TARGET_TABLE_REGEX.find(trimmed) ?: continue
            val tableName = tableMatch.groupValues[1].lowercase()
            val safeStatement = toSafeInsertOrIgnore(trimmed)

            when (tableName) {
                "categories" -> categoryInserts.add(safeStatement)
                "drugs" -> drugInserts.add(safeStatement)
                else -> otherInserts.add(safeStatement)
            }
        }

        return CategorizedStatements(
            categoryInserts = categoryInserts,
            drugInserts = drugInserts,
            otherInserts = otherInserts
        )
    }

    internal fun toSafeInsertOrIgnore(statement: String): String {
        return INSERT_PREFIX_REGEX.replaceFirst(statement, "INSERT OR IGNORE INTO ")
    }

    internal fun splitSqlStatements(rawSql: String): List<String> {
        val sql = rawSql.removePrefix("\uFEFF")
        val statements = mutableListOf<String>()
        val current = StringBuilder()

        var i = 0
        val length = sql.length
        var inSingleQuote = false
        var inDoubleQuote = false
        var inBacktick = false
        var inLineComment = false
        var inBlockComment = false

        while (i < length) {
            val ch = sql[i]
            val next = if (i + 1 < length) sql[i + 1] else '\u0000'

            when {
                inLineComment -> {
                    if (ch == '\n' || ch == '\r') {
                        inLineComment = false
                        current.append(' ')
                    }
                }

                inBlockComment -> {
                    if (ch == '*' && next == '/') {
                        inBlockComment = false
                        i++
                        current.append(' ')
                    }
                }

                inSingleQuote -> {
                    current.append(ch)
                    if (ch == '\'') {
                        if (next == '\'') {
                            current.append(next)
                            i++
                        } else {
                            inSingleQuote = false
                        }
                    }
                }

                inDoubleQuote -> {
                    current.append(ch)
                    if (ch == '"') {
                        if (next == '"') {
                            current.append(next)
                            i++
                        } else {
                            inDoubleQuote = false
                        }
                    }
                }

                inBacktick -> {
                    current.append(ch)
                    if (ch == '`') {
                        inBacktick = false
                    }
                }

                else -> {
                    when {
                        ch == '-' && next == '-' -> {
                            inLineComment = true
                            i++
                        }

                        ch == '/' && next == '*' -> {
                            inBlockComment = true
                            i++
                        }

                        ch == '\'' -> {
                            inSingleQuote = true
                            current.append(ch)
                        }

                        ch == '"' -> {
                            inDoubleQuote = true
                            current.append(ch)
                        }

                        ch == '`' -> {
                            inBacktick = true
                            current.append(ch)
                        }

                        ch == ';' -> {
                            val stmt = current.toString().trim()
                            if (stmt.isNotEmpty()) {
                                statements.add(stmt)
                            }
                            current.clear()
                        }

                        else -> current.append(ch)
                    }
                }
            }
            i++
        }

        val trailing = current.toString().trim()
        if (trailing.isNotEmpty()) {
            statements.add(trailing)
        }

        return statements
    }
}
