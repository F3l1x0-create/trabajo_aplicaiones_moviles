
package com.example.mygossport.data

import android.content.Context
import androidx.room.Room
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

object DatabaseProvider {

    private val MIGRATION_2_3 = object : Migration(2, 3) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL(
                "ALTER TABLE usuarios ADD COLUMN idXano INTEGER NOT NULL DEFAULT 0"
            )
        }
    }

    private val MIGRATION_3_4 = object : Migration(3, 4) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL(
                "ALTER TABLE eventos ADD COLUMN idXano INTEGER NOT NULL DEFAULT 0"
            )
        }
    }

    @Volatile
    private var INSTANCE: MygosDatabase? = null

    fun obtenerBaseDatos(context: Context): MygosDatabase {
        return INSTANCE ?: synchronized(this) {
            val instancia = Room.databaseBuilder(
                context.applicationContext,
                MygosDatabase::class.java,
                "mygos_simple_database"
            )
                .addMigrations(MIGRATION_2_3, MIGRATION_3_4)
                .fallbackToDestructiveMigration()
                .build()

            INSTANCE = instancia
            instancia
        }
    }
}
