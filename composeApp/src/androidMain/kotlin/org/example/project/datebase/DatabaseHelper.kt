package org.example.project.database

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import org.example.project.entities.PortfolioItem

class DatabaseHelper(context: Context) : SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        private const val DATABASE_NAME = "portfolio_database"
        private const val DATABASE_VERSION = 1
        private const val TABLE_PORTFOLIO = "portfolio_items"

        private const val COLUMN_STOCK_NAME = "stockName"
        private const val COLUMN_QUANTITY = "quantity"
        private const val COLUMN_AVERAGE_PRICE = "averagePrice"
        private const val COLUMN_TOTAL_INVESTED = "totalInvested"
    }

    override fun onCreate(db: SQLiteDatabase) {
        val createTable = """
            CREATE TABLE $TABLE_PORTFOLIO (
                $COLUMN_STOCK_NAME TEXT PRIMARY KEY,
                $COLUMN_QUANTITY INTEGER NOT NULL,
                $COLUMN_AVERAGE_PRICE REAL NOT NULL,
                $COLUMN_TOTAL_INVESTED REAL NOT NULL
            )
        """.trimIndent()
        db.execSQL(createTable)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLE_PORTFOLIO")
        onCreate(db)
    }

    fun insertOrUpdatePortfolioItem(item: PortfolioItem) {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COLUMN_STOCK_NAME, item.stockName)
            put(COLUMN_QUANTITY, item.quantity)
            put(COLUMN_AVERAGE_PRICE, item.averagePrice)
            put(COLUMN_TOTAL_INVESTED, item.totalInvested)
        }

        db.insertWithOnConflict(
            TABLE_PORTFOLIO,
            null,
            values,
            SQLiteDatabase.CONFLICT_REPLACE
        )
        db.close()
    }

    fun getAllPortfolioItems(): List<PortfolioItem> {
        val items = mutableListOf<PortfolioItem>()
        val db = readableDatabase
        val cursor = db.query(
            TABLE_PORTFOLIO,
            null, null, null, null, null, null
        )

        cursor.use {
            while (it.moveToNext()) {
                val item = PortfolioItem(
                    stockName = it.getString(it.getColumnIndexOrThrow(COLUMN_STOCK_NAME)),
                    quantity = it.getInt(it.getColumnIndexOrThrow(COLUMN_QUANTITY)),
                    averagePrice = it.getDouble(it.getColumnIndexOrThrow(COLUMN_AVERAGE_PRICE)),
                    totalInvested = it.getDouble(it.getColumnIndexOrThrow(COLUMN_TOTAL_INVESTED))
                )
                items.add(item)
            }
        }
        db.close()
        return items
    }

    fun getPortfolioItem(stockName: String): PortfolioItem? {
        val db = readableDatabase
        val cursor = db.query(
            TABLE_PORTFOLIO,
            null,
            "$COLUMN_STOCK_NAME = ?",
            arrayOf(stockName),
            null, null, null
        )

        val item = cursor.use {
            if (it.moveToFirst()) {
                PortfolioItem(
                    stockName = it.getString(it.getColumnIndexOrThrow(COLUMN_STOCK_NAME)),
                    quantity = it.getInt(it.getColumnIndexOrThrow(COLUMN_QUANTITY)),
                    averagePrice = it.getDouble(it.getColumnIndexOrThrow(COLUMN_AVERAGE_PRICE)),
                    totalInvested = it.getDouble(it.getColumnIndexOrThrow(COLUMN_TOTAL_INVESTED))
                )
            } else {
                null
            }
        }
        db.close()
        return item
    }

    fun deletePortfolioItem(stockName: String) {
        val db = writableDatabase
        db.delete(
            TABLE_PORTFOLIO,
            "$COLUMN_STOCK_NAME = ?",
            arrayOf(stockName)
        )
        db.close()
    }

    fun getTotalPortfolioValue(): Double {
        val db = readableDatabase
        val cursor = db.rawQuery(
            "SELECT SUM($COLUMN_TOTAL_INVESTED) FROM $TABLE_PORTFOLIO",
            null
        )

        val total = cursor.use {
            if (it.moveToFirst()) {
                it.getDouble(0)
            } else {
                0.0
            }
        }
        db.close()
        return total
    }

    fun getStockQuantity(stockName: String): Int {
        val db = readableDatabase
        val cursor = db.query(
            TABLE_PORTFOLIO,
            arrayOf(COLUMN_QUANTITY),
            "$COLUMN_STOCK_NAME = ?",
            arrayOf(stockName),
            null, null, null
        )

        val quantity = cursor.use {
            if (it.moveToFirst()) {
                it.getInt(it.getColumnIndexOrThrow(COLUMN_QUANTITY))
            } else {
                0
            }
        }
        db.close()
        return quantity
    }

}