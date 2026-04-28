package com.example.financeapp.data.local.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.financeapp.data.local.dao.TransactionDao
import com.example.financeapp.data.local.entity.TransactionEntity

/**
 * @Database: khai báo tất cả Entity và version
 * version tăng lên khi thay đổi schema (thêm cột, đổi tên...)
 * exportSchema = false: không export schema ra file JSON (đơn giản hơn)
 *
 * Singleton pattern: đảm bảo chỉ có 1 instance DB trong toàn app
 * → tránh data inconsistency, tiết kiệm bộ nhớ
 */
@Database(
    entities = [TransactionEntity::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun transactionDao(): TransactionDao

    companion object {
        // @Volatile: đảm bảo mọi thread đều thấy giá trị mới nhất
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            // synchronized: chỉ 1 thread được tạo DB tại một thời điểm
            return INSTANCE ?: synchronized(this) {
                Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "finance_db"       // tên file SQLite trên thiết bị
                )
                .fallbackToDestructiveMigration() // dev mode: xóa và tạo lại khi version thay đổi
                .build()
                .also { INSTANCE = it }
            }
        }
    }
}
