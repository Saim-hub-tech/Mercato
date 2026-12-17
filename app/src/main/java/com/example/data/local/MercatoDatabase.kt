package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
  entities = [ProductEntity::class, CartItemEntity::class, OrderEntity::class],
  version = 1,
  exportSchema = false
)
abstract class MercatoDatabase : RoomDatabase() {
  abstract fun productDao(): ProductDao
  abstract fun cartDao(): CartDao
  abstract fun orderDao(): OrderDao

  companion object {
    @Volatile
    private var INSTANCE: MercatoDatabase? = null

    fun getInstance(context: Context): MercatoDatabase {
      return INSTANCE ?: synchronized(this) {
        INSTANCE ?: Room.databaseBuilder(
          context.applicationContext,
          MercatoDatabase::class.java,
          "mercato_store.db"
        )
          .fallbackToDestructiveMigration(dropAllTables = true)
          .build()
          .also { INSTANCE = it }
      }
    }
  }
}
