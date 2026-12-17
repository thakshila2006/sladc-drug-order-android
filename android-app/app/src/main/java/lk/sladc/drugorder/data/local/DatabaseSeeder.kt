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

        val sqlStatements = loadInsertStatements(context, "sladc_seed_2026.sql")
        Log.d(TAG, "Parsed SQL statements count: ${sqlStatements.size}")
        if (sqlStatements.isEmpty()) {
            error("sladc_seed_2026.sql තුළ INSERT statements හමු නොවීය.")
        }

        // Insert categories first, then drugs so foreign keys and ordering are clean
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

        context.assets.open(assetFileName).use { input ->
            BufferedReader(InputStreamReader(input, Charsets.UTF_8)).use { reader ->
                reader.forEachLine { rawLine ->
                    val cleaned = rawLine.replace("\uFEFF", "").trim()
                    if (cleaned.isEmpty() || cleaned.startsWith("--")) {
                        return@forEachLine
                    }

                    // Support single-line and multi-line INSERT statements separated by ';'
                    for (ch in cleaned) {
                        if (ch == ';') {
                            val sql = current.toString().trim()
                            if (sql.startsWith("INSERT", ignoreCase = true)) {
                                statements.add(sql)
                            }
                            current.clear()
                        } else {
                            current.append(ch)
                        }
                    }
                    if (current.isNotEmpty()) {
                        current.append(' ')
                    }
                }
            }
        }
        return statements
    }
}
