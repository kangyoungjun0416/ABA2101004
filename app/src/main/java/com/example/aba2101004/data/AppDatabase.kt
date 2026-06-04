package com.example.aba2101004.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

@Database(
    entities = [
        ProductEntity::class,
        InventoryItemEntity::class,
        StorageLocationEntity::class,
        AppSettingEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun inventoryDao(): InventoryDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "inventory_database"
                )
                .addCallback(DatabaseCallback())
                .build()
                INSTANCE = instance
                instance
            }
        }
    }

    private class DatabaseCallback : RoomDatabase.Callback() {
        override fun onCreate(db: SupportSQLiteDatabase) {
            super.onCreate(db)
            INSTANCE?.let { database ->
                CoroutineScope(Dispatchers.IO).launch {
                    populateSeedData(database.inventoryDao())
                }
            }
        }

        private suspend fun populateSeedData(dao: InventoryDao) {
            val now = getCurrentIso8601String()
            
            val locations = listOf(
                "냉장고", "냉동고", "김치냉장고", "창고", "펜트리", 
                "발코니", "세탁실", "보일러실", "욕실", "안방", 
                "신발장", "화장대", "책상", "싱크대", "옷장", 
                "서랍장", "서재", "드레스룸", "아이방", "거실", 
                "주방", "현관", "다용도실", "다락방", "지하실", 
                "차고", "마당", "기타"
            )

            for (loc in locations) {
                dao.insertStorageLocation(
                    StorageLocationEntity(name = loc, createdAt = now)
                )
            }

            dao.setAppSetting(
                AppSettingEntity(key = "expiration_alert_days", value = "3")
            )
        }
        
        private fun getCurrentIso8601String(): String {
            val sdf = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US)
            sdf.timeZone = TimeZone.getTimeZone("UTC")
            return sdf.format(Date())
        }
    }
}
