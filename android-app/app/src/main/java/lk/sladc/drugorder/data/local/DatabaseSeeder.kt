package lk.sladc.drugorder.data.local

import android.content.Context
import androidx.sqlite.db.SupportSQLiteDatabase
import java.io.BufferedReader
import java.io.InputStreamReader

object DatabaseSeeder {

    suspend fun seedIfEmpty(context: Context, db: AppDatabase) {
        val dao = db.drugOrderDao()
        if (dao.getDrugCount() > 0) return

        val sqlStatements = loadInsertStatements(context, "sladc_seed_2026.sql")
        val sqliteDb: SupportSQLiteDatabase = db.openHelper.writableDatabase
        sqliteDb.beginTransaction()
        try {
            for (stmt in sqlStatements) {
                sqliteDb.execSQL(stmt)
            }
            sqliteDb.setTransactionSuccessful()
        } finally {
            sqliteDb.endTransaction()
        }
    }

    private fun loadInsertStatements(context: Context, assetFileName: String): List<String> {
        val statements = mutableListOf<String>()
        val current = StringBuilder()

        context.assets.open(assetFileName).use { input ->
            BufferedReader(InputStreamReader(input, Charsets.UTF_8)).use { reader ->
                reader.forEachLine { rawLine ->
                    val line = rawLine.trim()
                    if (line.isEmpty() || line.startsWith("--") ||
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
                        val sql = current.toString().trim().dropLast(1)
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