package com.example.ringsiderevolution.data

import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import android.content.Context
import com.example.ringsiderevolution.data.converters.Converters
import com.example.ringsiderevolution.data.dao.*
import com.example.ringsiderevolution.data.entities.User
import com.example.ringsiderevolution.data.entities.Event
import com.example.ringsiderevolution.data.entities.Wrestler
import com.example.ringsiderevolution.data.entities.Company
import com.example.ringsiderevolution.data.entities.Comment

@Database(
    entities = [
        User::class,
        Event::class,
        Wrestler::class,
        Company::class,
        Comment::class,
    ],
    version = 1,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class RingsideDatabase : RoomDatabase() {

    // ===== DAO's EXISTENTES =====
    abstract fun userDAO(): UserDAO
    abstract fun eventDAO(): EventDAO
    abstract fun wrestlerDAO(): WrestlerDAO
    abstract fun companyDAO(): CompanyDAO
    abstract fun commentDAO(): CommentDAO


    companion object {
        @Volatile
        private var INSTANCE: RingsideDatabase? = null

        fun getDatabase(context: Context): RingsideDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    RingsideDatabase::class.java,
                    "ringside_database"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}