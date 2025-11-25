package cl.unab.adopcionresponsable.data.db.dao

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import cl.unab.adopcionresponsable.data.db.entity.Mascota

@Dao
interface MascotaDao {
    // Crear
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(mascota: Mascota)

    // Leer
    @Query("SELECT * FROM mascotas ORDER BY id ASC")
    suspend fun getAll(): List<Mascota>

    // Leer mascota por ID
    @Query("SELECT * FROM mascotas WHERE id = :mascotaId")
    suspend fun getById(mascotaId: Long): Mascota?

    // Leer mascotas por duenño
    @Query("SELECT * FROM mascotas WHERE email_duenio = :email")
    suspend fun getMascotasByDuenio(email: String): List<Mascota>

    // Actualizar
    @Update
    suspend fun update(mascota: Mascota)

    // Eliminar
    @Delete
    suspend fun delete(mascota: Mascota)

    // Eliminar una mascota por ID
    @Query("DELETE FROM mascotas WHERE id = :mascotaId")
    suspend fun deleteById(mascotaId: Long)
}