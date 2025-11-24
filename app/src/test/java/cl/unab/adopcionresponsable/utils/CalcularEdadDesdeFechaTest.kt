package cl.unab.adopcionresponsable.utils

import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate

class CalcularEdadDesdeFechaTest {
    @Test
    fun `calcularEdadDesdeFecha devuelve 'Recien nacido' para fecha de hoy`() {
        val today = LocalDate.now().format(java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy"))
        assertEquals("Recién nacido", today.calcularEdadDesdeFecha())
    }

    @Test
    fun `calcularEdadDesdeFecha devuelve la edad en dias`() {
        // Hace 5 días
        val birthDate = LocalDate.now().minusDays(5).format(java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy"))
        assertEquals("5 días", birthDate.calcularEdadDesdeFecha())
    }

    @Test
    fun `calcularEdadDesdeFecha devuelve la edad en meses`() {
        // Hace 3 meses
        val birthDate = LocalDate.now().minusMonths(3).format(java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy"))
        assertEquals("3 meses", birthDate.calcularEdadDesdeFecha())
    }

    @Test
    fun `calcularEdadDesdeFecha devuelve la edad en años`() {
        // Hace 2 años y 6 meses (debe dar 2 años)
        val birthDate = LocalDate.now().minusYears(2).minusMonths(6).format(java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy"))
        assertEquals("2 años", birthDate.calcularEdadDesdeFecha())
    }

    @Test
    fun `calcularEdadDesdeFecha maneja fecha futura`() {
        // Mañana
        val futureDate = LocalDate.now().plusDays(1).format(java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy"))
        assertEquals("Recién nacido (Futuro)", futureDate.calcularEdadDesdeFecha())
    }

    @Test
    fun `calcularEdadDesdeFecha maneja formato incorrecto`() {
        assertEquals("Edad desconocida", "01-01-2020".calcularEdadDesdeFecha())
    }

    @Test
    fun `calcularEdadDesdeFecha maneja string vacio`() {
        assertEquals("Fecha inválida", "".calcularEdadDesdeFecha())
    }
}