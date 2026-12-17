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
            val afterCount = dao.getDrugCount()
            Log.d(TAG, "Executed $executed statements. Drug count after seed: $afterCount")
            if (afterCount == 0) {
                error("SQL statements ($executed) ක්‍රියාත්මක වුවද drugs වගුවේ දත්ත 0 කි.")
            }
        } finally {
            sqliteDb.endTransaction()
            sqliteDb.execSQL("PRAGMA foreign_keys = ON;")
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
