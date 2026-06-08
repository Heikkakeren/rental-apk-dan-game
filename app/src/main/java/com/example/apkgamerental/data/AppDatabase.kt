package com.example.apkgamerental.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.apkgamerental.data.dao.CartDao
import com.example.apkgamerental.data.dao.ProductDao
import com.example.apkgamerental.data.dao.RentalDao
import com.example.apkgamerental.data.dao.UserDao
import com.example.apkgamerental.data.entity.CartEntity
import com.example.apkgamerental.data.entity.ProductEntity
import com.example.apkgamerental.data.entity.RentalEntity
import com.example.apkgamerental.data.entity.UserEntity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [UserEntity::class, ProductEntity::class, CartEntity::class, RentalEntity::class],
    version = 2,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun productDao(): ProductDao
    abstract fun cartDao(): CartDao
    abstract fun rentalDao(): RentalDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "apk_game_rental_db"
                )
                    .addCallback(SeedDatabaseCallback())
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }

    private class SeedDatabaseCallback : RoomDatabase.Callback() {
        override fun onCreate(db: SupportSQLiteDatabase) {
            super.onCreate(db)
            INSTANCE?.let { database ->
                CoroutineScope(Dispatchers.IO).launch {
                    val userDao = database.userDao()
                    // Seed Admin account
                    userDao.insertUser(
                        UserEntity(
                            name = "Administrator",
                            email = "admin@gmail.com",
                            password = "password123",
                            role = "admin"
                        )
                    )
                    // Seed Buyer account
                    userDao.insertUser(
                        UserEntity(
                            name = "Buyer User",
                            email = "buyer@gmail.com",
                            password = "password123",
                            role = "buyer"
                        )
                    )
                }
            }
        }
    }
}
