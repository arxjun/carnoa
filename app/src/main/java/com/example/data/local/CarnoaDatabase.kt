package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        UserEntity::class,
        ProductEntity::class,
        CartItemEntity::class,
        OrderEntity::class,
        OrderItemEntity::class,
        OrderTrackingEventEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class CarnoaDatabase : RoomDatabase() {
    abstract fun carnoaDao(): CarnoaDao

    companion object {
        @Volatile
        private var INSTANCE: CarnoaDatabase? = null

        fun getInstance(context: Context): CarnoaDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    CarnoaDatabase::class.java,
                    "carnoa_pantry.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
