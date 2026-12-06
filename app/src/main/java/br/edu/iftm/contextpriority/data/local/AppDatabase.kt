package br.edu.iftm.contextpriority.data.local

import android.content.Context

import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

/**
 * Banco local com as pendências e os limites de cada usuário.
 */
@Database(entities = [TaskEntity::class, CapacityEntity::class], version = 1, exportSchema = true)
abstract class AppDatabase : RoomDatabase() {

    /**
     * Acesso às pendências.
     *
     * @return o DAO das pendências.
     */
    abstract fun taskDao(): TaskDao

    /**
     * Acesso aos limites.
     *
     * @return o DAO dos limites.
     */
    abstract fun capacityDao(): CapacityDao

    companion object {

        /**
         * Abre o banco do app.
         *
         * @param context contexto da aplicação.
         * @return o banco aberto.
         */
        fun build(context: Context): AppDatabase =
            Room.databaseBuilder(context, AppDatabase::class.java, "context-priority.db").build()
    }
}
