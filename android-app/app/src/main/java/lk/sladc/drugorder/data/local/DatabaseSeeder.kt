package lk.sladc.drugorder.data.local

import android.content.Context
import android.util.Log
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.BufferedReader
import java.io.InputStreamReader

object DatabaseSeeder {

    private const val TAG = "DatabaseSeeder"

    suspend fun seedIfEmpty(context: Context, db: AppDatabase) = withContext(Dispatchers.IO) {
        val dao = db.drugOrderDao()
        val existingCount = dao.getDrugCount()
        Log.d(TAG, "Existing drug count before seed: $existingCount")
        if (existingCount > 0) return@withContext

        val assetName = "sladc_seed_2026.sql"
        val sqlStatements = loadInsertStatements(context, assetName)
        Log.d(TAG, "Parsed SQL statements count: ${sqlStatements.size}")
        if (sqlStatements.isEmpty()) {
            error("$assetName තුළ INSERT statements හමු නොවීය.")
        }

        val orderedStatements = sqlStatements.sortedBy { stmt ->
            when {
                stmt.contains("INTO categories", ignoreCase = true) -> 0
                stmt.contains("INTO drugs", ignoreCase = true) -> 1
                else -> 2
            }
        }

        val sqliteDb: SupportSQLiteDatabase = db.openHelper.writableDatabase
        sqliteDb.execSQL("PRAGMA foreign_keys = OFF;")
        sqliteDb.beginTransaction()
        try {
            var executed = 0
            for (rawStmt in orderedStatements) {
                val stmt = rawStmt.replaceFirst(
                    Regex("^INSERT\\s+(OR\\s+IGNORE\\s+|OR\\s+REPLACE\\s+)?INTO\\s+", RegexOption.IGNORE_CASE),
                    "INSERT OR REPLACE INTO "
                )
                sqliteDb.execSQL(stmt)
                executed++
            }
            sqliteDb.setTransactionSuccessful()
            Log.d(TAG, "Executed $executed SQLite statements.")
        } finally {
            sqliteDb.endTransaction()
            sqliteDb.execSQL("PRAGMA foreign_keys = ON;")
        }

        // Also parse & insert via Room DAO if any rows were missed
        val parsedCategories = parseCategoryEntities(orderedStatements)
        if (parsedCategories.isNotEmpty()) {
            dao.insertCategories(parsedCategories)
        }

        val parsedDrugs = parseDrugEntities(orderedStatements)
        if (parsedDrugs.isNotEmpty()) {
            dao.insertDrugs(parsedDrugs)
        }

        db.invalidationTracker.refreshVersionsAsync()

        val afterCount = dao.getDrugCount()
        Log.d(TAG, "Final drug count after seed: $afterCount (cats=${parsedCategories.size}, drugs=${parsedDrugs.size})")
        if (afterCount == 0) {
            error("දත්ත ඇතුළත් කිරීමෙන් පසුවත් drugs වගුවේ දත්ත 0 කි.")
        }
    }

    private fun parseCategoryEntities(statements: List<String>): List<CategoryEntity> {
        val result = mutableListOf<CategoryEntity>()
        val regex = Regex(
            """INSERT\s+(?:OR\s+\w+\s+)?INTO\s+categories\s*\([^)]+\)\s*VALUES\s*\(([^;]+)\)\s*$""",
            setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL)
        )
        for (stmt in statements) {
            val match = regex.find(stmt.trim()) ?: continue
            val parts = splitSqlValues(match.groupValues[1])
            if (parts.size >= 3) {
                val id = parts[0].trim().toIntOrNull() ?: 0
                val nameSi = unquoteSql(parts[1].trim())
                val sortOrder = parts[2].trim().toIntOrNull() ?: id
                if (nameSi.isNotEmpty()) {
                    result.add(CategoryEntity(id = id, nameSi = nameSi, sortOrder = sortOrder))
                }
            }
        }
        return result
    }

    private fun parseDrugEntities(statements: List<String>): List<DrugEntity> {
        val result = mutableListOf<DrugEntity>()
        val regex = Regex(
            """INSERT\s+(?:OR\s+\w+\s+)?INTO\s+drugs\s*\([^)]+\)\s*VALUES\s*\(([^;]+)\)\s*$""",
            setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL)
        )
        for (stmt in statements) {
            val match = regex.find(stmt.trim()) ?: continue
            val parts = splitSqlValues(match.groupValues[1])
            if (parts.size >= 5) {
                val id = parts[0].trim().toIntOrNull() ?: 0
                val categoryId = parts[1].trim().toIntOrNull() ?: 1
                val nameSi = unquoteSql(parts[2].trim())
                val packSize = unquoteSql(parts[3].trim())
                val unitPrice = parts[4].trim().toDoubleOrNull() ?: 0.0
                val isActive = if (parts.size >= 6) (parts[5].trim().toIntOrNull() ?: 1) else 1
                val effDate = if (parts.size >= 7) unquoteSql(parts[6].trim()).ifEmpty { "2026-01-01" } else "2026-01-01"
                if (nameSi.isNotEmpty()) {
                    result.add(
                        DrugEntity(
                            id = id,
                            categoryId = categoryId,
                            nameSi = nameSi,
                            packSize = packSize,
                            unitPrice = unitPrice,
                            isActive = isActive,
                            priceEffectiveDate = effDate
                        )
                    )
                }
            }
        }
        return result
    }

    private fun splitSqlValues(raw: String): List<String> {
        val list = mutableListOf<String>()
        val sb = StringBuilder()
        var inQuote = false
        var i = 0
        while (i < raw.length) {
            val c = raw[i]
            if (c == '\'') {
                if (inQuote && i + 1 < raw.length && raw[i + 1] == '\'') {
                    sb.append("''")
                    i++
                } else {
                    inQuote = !inQuote
                    sb.append(c)
                }
            } else if (c == ',' && !inQuote) {
                list.add(sb.toString().trim())
                sb.clear()
            } else {
                sb.append(c)
            }
            i++
        }
        if (sb.isNotEmpty()) {
            list.add(sb.toString().trim())
        }
        return list
    }

    private fun unquoteSql(token: String): String {
        val t = token.trim()
        return if (t.length >= 2 && t.startsWith("'") && t.endsWith("'")) {
            t.substring(1, t.length - 1).replace("''", "'")
        } else {
            t
        }
    }

    private fun loadInsertStatements(context: Context, assetFileName: String): List<String> {
        val statements = mutableListOf<String>()
        val current = StringBuilder()
        var inSingleQuote = false
        var escapeNext = false

        context.assets.open(assetFileName).use { input ->
            BufferedReader(InputStreamReader(input, Charsets.UTF_8)).use { reader ->
                reader.forEachLine { rawLine ->
                    val line = rawLine.replace("\uFEFF", "")
                    val trimmed = line.trim()
                    if (!inSingleQuote && (trimmed.isEmpty() || trimmed.startsWith("--"))) {
                        return@forEachLine
                    }

                    var i = 0
                    while (i < line.length) {
                        val ch = line[i]
                        if (escapeNext) {
                            current.append(ch)
                            escapeNext = false
                        } else if (ch == '\\' && inSingleQuote) {
                            current.append(ch)
                            escapeNext = true
                        } else if (ch == '\'') {
                            if (inSingleQuote && i + 1 < line.length && line[i + 1] == '\'') {
                                current.append("''")
                                i++
                            } else {
                                inSingleQuote = !inSingleQuote
                                current.append(ch)
                            }
                        } else if (ch == ';' && !inSingleQuote) {
                            val sql = current.toString().trim()
                            if (sql.startsWith("INSERT", ignoreCase = true)) {
                                statements.add(sql)
                            }
                            current.clear()
                        } else {
                            current.append(ch)
                        }
                        i++
                    }
                    if (current.isNotEmpty()) {
                        current.append('\n')
                    }
                }
            }
        }
        return statements
    }
}
