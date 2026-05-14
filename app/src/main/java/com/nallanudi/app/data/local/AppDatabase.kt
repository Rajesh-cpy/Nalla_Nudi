package com.nallanudi.app.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.nallanudi.app.data.local.dao.TermDao
import com.nallanudi.app.data.local.entity.TermEntity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.io.InputStreamReader

@Database(entities = [TermEntity::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {

    abstract fun termDao(): TermDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "nallanudi_database"
                )
                .addCallback(DatabaseCallback(context))
                .build()
                INSTANCE = instance
                instance
            }
        }
    }

    private class DatabaseCallback(private val context: Context) : RoomDatabase.Callback() {
        override fun onCreate(db: SupportSQLiteDatabase) {
            super.onCreate(db)
            CoroutineScope(Dispatchers.IO).launch {
                prePopulateDatabase(context)
            }
        }

        private suspend fun prePopulateDatabase(context: Context) {
            val dao = getDatabase(context).termDao()
            try {
                context.assets.open("glossary.json").use { inputStream ->
                    val reader = InputStreamReader(inputStream)
                    val termType = object : TypeToken<List<TermEntity>>() {}.type
                    val terms: List<TermEntity> = Gson().fromJson(reader, termType)
                    dao.insertAll(terms)
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
}
