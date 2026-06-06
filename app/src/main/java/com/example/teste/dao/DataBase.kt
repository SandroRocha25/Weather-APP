package com.example.teste.dao

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [City::class, CachedForecast::class, CachedAirQuality::class],
    version = 2,
    exportSchema = false
)
abstract class DataBase : RoomDatabase() {

    abstract fun cityDao(): CityDao
    abstract fun cachedForecastDao(): CachedForecastDao
    abstract fun cachedAirQualityDao(): CachedAirQualityDao

    companion object {
        @Volatile
        private var INSTANCE: DataBase? = null

        // Migration de versão 1 para 2: cria as tabelas de cache
        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS cached_forecast (" +
                            "locationKey TEXT NOT NULL PRIMARY KEY, " +
                            "jsonData TEXT NOT NULL, " +
                            "timestamp INTEGER NOT NULL)"
                )
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS cached_air_quality (" +
                            "locationKey TEXT NOT NULL PRIMARY KEY, " +
                            "jsonData TEXT NOT NULL, " +
                            "timestamp INTEGER NOT NULL)"
                )
            }
        }

        fun getDatabase(context: Context): DataBase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    DataBase::class.java,
                    "city_database"
                )
                    .addMigrations(MIGRATION_1_2)
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}