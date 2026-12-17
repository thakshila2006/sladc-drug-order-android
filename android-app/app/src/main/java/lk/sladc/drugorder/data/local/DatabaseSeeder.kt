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
        Log.d(TAG, "Parsed INSERT statements count: ${sqlStatements.size}")
        if (sqlStatements.isEmpty()) {
            error("sladc_seed_2026.sql තුළ INSERT statements හමු නොවීය.")
        }

        val sqliteDb: SupportSQLiteDatabase = db.openHelper.writableDatabase
        sqliteDb.execSQL("PRAGMA foreign_keys = OFF;")
        sqliteDb.beginTransaction()
        try {
            var executed = 0
            for (stmt in sqlStatements) {
                sqliteDb.execSQL(stmt)
                executed++
            }
            sqliteDb.setTransactionSuccessful()
            Log.d(TAG, "Successfully seeded $executed statements. Final drug count: ${dao.getDrugCount()}")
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
                    val line = rawLine.trim()
                    if (
                        line.isEmpty() ||
                        line.startsWith("--") ||
                        line.startsWith("PRAGMA", ignoreCase = true) ||
                        line.equals("BEGIN TRANSACTION;", ignoreCase = true) ||
                        line.equals("COMMIT;", ignoreCase = true) ||
                        line.startsWith("DROP TABLE", ignoreCase = true) ||
                        line.startsWith("CREATE TABLE", ignoreCase = true) ||
                        line.startsWith("CREATE INDEX", ignoreCase = true)
                    ) {
                        return@forEachLine
                    }

                    current.append(line).append(' ')
                    if (line.endsWith(";")) {
                        val sql = current.toString().trim().removeSuffix(";").trim()
                        if (sql.startsWith("INSERT INTO", ignoreCase = true)) {
                            statements.add(sql)
                        }
                        current.clear()
                    }
                }
            }
        }
        return statements
    }
}
