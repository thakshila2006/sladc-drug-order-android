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

        val sqliteDb: SupportSQLiteDatabase = db.openHelper.writableDatabase
        sqliteDb.execSQL("PRAGMA foreign_keys = OFF;")
        sqliteDb.beginTransaction()
        try {
            var executed = 0
            for (rawStmt in sqlStatements) {
                val stmt = rawStmt.replaceFirst(
                    Regex("^INSERT\\s+INTO\\s+", RegexOption.IGNORE_CASE),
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
        var inInsert = false

        context.assets.open(assetFileName).use { input ->
            BufferedReader(InputStreamReader(input, Charsets.UTF_8)).use { reader ->
                reader.forEachLine { rawLine ->
                    val trimmed = rawLine.trim()
                    if (trimmed.isEmpty() || trimmed.startsWith("--")) {
                        return@forEachLine
                    }

                    if (!inInsert && trimmed.startsWith("INSERT", ignoreCase = true)) {
                        inInsert = true
                    }

                    if (inInsert) {
                        current.append(trimmed).append(' ')
                        if (trimmed.endsWith(";")) {
                            val sql = current.toString().trim().removeSuffix(";").trim()
                            if (sql.isNotEmpty()) {
                                statements.add(sql)
                            }
                            current.clear()
                            inInsert = false
                        }
                    }
                }
            }
        }
        return statements
    }
}
