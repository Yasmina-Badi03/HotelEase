package com.example.frontend.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.frontend.database.dao.BookingDao
import com.example.frontend.database.dao.HotelDao
import com.example.frontend.database.entities.BookingEntity
import com.example.frontend.database.entities.HotelEntity

@Database(entities = [HotelEntity::class, BookingEntity::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun hotelDao(): HotelDao
    abstract fun bookingDao(): BookingDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "hotelease_database"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}
