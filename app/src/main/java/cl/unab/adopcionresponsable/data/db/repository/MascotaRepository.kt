package cl.unab.adopcionresponsable.data.db.repository

import cl.unab.adopcionresponsable.data.db.dao.MascotaDao
import cl.unab.adopcionresponsable.data.db.entity.Mascota

class MascotaRepository(
    private val dao: MascotaDao
) {
    // LEER
    suspend fun getAllMascotas() : List<Mascota> {
        return dao.getAll()
    }

    // LEER por ID
    suspend fun getMascotaById(id: Long): Mascota? {
        return dao.getById(id)
    }

    // CREAR
    suspend fun insertar(mascota: Mascota) {
        dao.insert(mascota)
    }

    // ACTUALIZAR
    suspend fun actualizar(mascota: Mascota) {
        dao.update(mascota)
    }

    // ELIMINAR
    suspend fun eliminar(mascota: Mascota) {
        dao.delete(mascota)
    }

    // ELIMINAR por ID
    suspend fun eliminarProductoById(id: Long) {
        dao.deleteById(id)
    }
}