package cl.unab.adopcionresponsable.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import cl.unab.adopcionresponsable.data.db.dao.MascotaDao
import cl.unab.adopcionresponsable.data.db.entity.Mascota

@Database(entities = [Mascota::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun mascotaDao(): MascotaDao
    companion object {
        @Volatile
        private var INSTANCIA: AppDatabase? = null
        fun getDB(context: Context): AppDatabase {
            return INSTANCIA ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "adopcion_responsable_app.db"
                ).build()
                INSTANCIA = instance
                instance
            }
        }
    }
}