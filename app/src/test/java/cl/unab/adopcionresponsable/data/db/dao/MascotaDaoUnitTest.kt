package cl.unab.adopcionresponsable.data.db.dao

import android.content.Context
import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import cl.unab.adopcionresponsable.data.db.AppDatabase
import cl.unab.adopcionresponsable.data.db.entity.Mascota
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.io.IOException

@RunWith(RobolectricTestRunner::class)
class MascotaDaoUnitTest {

    @get:Rule
    val instantTaskExecutorRule = InstantTaskExecutorRule()

    private lateinit var database: AppDatabase
    private lateinit var mascotaDao: MascotaDao

    // Datos de prueba
    private val mascota1 = Mascota(
        id = 1,
        nombre = "Fido",
        descripcion = "",
        especie = "Perro",
        sexo = "Macho",
        raza = "",
        color = "",
        region = "RM",
        comuna = "",
        tamanio = "Mediano",
        esterilizado = true,
        vacunado = false,
        estado_salud = "Excelente",
        requerimientos_especificos = "",
        registro_nacional = "",
        microchip = "",
        ruta_imagen = "",
        email_duenio = "duenio1@test.com",
        fecha_nacimiento = "01/01/2020"
    )
    private val mascota2 = Mascota(
        id = 2,
        nombre = "Garfield",
        descripcion = "",
        especie = "Gato",
        sexo = "Macho",
        raza = "",
        color = "",
        region = "RM",
        comuna = "",
        tamanio = "Mediano",
        esterilizado = true,
        vacunado = false,
        estado_salud = "Excelente",
        requerimientos_especificos = "",
        registro_nacional = "",
        microchip = "",
        ruta_imagen = "",
        email_duenio = "duenio1@test.com",
        fecha_nacimiento = "01/01/2021"
    )
    private val mascota3 = Mascota(
        id = 3,
        nombre = "Pulgas",
        descripcion = "",
        especie = "Perro",
        sexo = "Macho",
        raza = "",
        color = "",
        region = "RM",
        comuna = "",
        tamanio = "Gigante",
        esterilizado = true,
        vacunado = false,
        estado_salud = "Bien",
        requerimientos_especificos = "",
        registro_nacional = "",
        microchip = "",
        ruta_imagen = "",
        email_duenio = "duenio2@test.com",
        fecha_nacimiento = "01/01/2022"
    )

    @Before
    fun setup() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        database = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        mascotaDao = database.mascotaDao()
    }

    @After
    @Throws(IOException::class)
    fun teardown() {
        database.close()
    }

    @Test
    fun `insertAndGetAll devuelve todas las mascotas insertadas`() = runBlocking {
        mascotaDao.insert(mascota1)
        mascotaDao.insert(mascota2)
        val mascotas = mascotaDao.getAll()
        assertEquals(2, mascotas.size)
        assertEquals(mascota1.nombre, mascotas[0].nombre)
    }

    @Test
    fun `getMascotasByDuenio devuelve solo las mascotas del dueno`() = runBlocking {
        mascotaDao.insert(mascota1)
        mascotaDao.insert(mascota2)
        mascotaDao.insert(mascota3)

        val mascotasDuenio1 = mascotaDao.getMascotasByDuenio("duenio1@test.com")

        assertEquals(2, mascotasDuenio1.size)
        assertEquals(mascota1.nombre, mascotasDuenio1[0].nombre)
        assertEquals(mascota2.nombre, mascotasDuenio1[1].nombre)
    }

    @Test
    fun `deleteById elimina correctamente la mascota`() = runBlocking {
        mascotaDao.insert(mascota1)
        mascotaDao.insert(mascota2)

        mascotaDao.deleteById(mascota1.id)

        val mascotaEliminada = mascotaDao.getById(mascota1.id)
        val mascotasRestantes = mascotaDao.getAll()

        assertNull(mascotaEliminada)
        assertEquals(1, mascotasRestantes.size)
        assertEquals(mascota2.id, mascotasRestantes[0].id)
    }
}