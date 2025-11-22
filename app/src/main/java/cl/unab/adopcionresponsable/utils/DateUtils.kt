package cl.unab.adopcionresponsable.utils

import java.lang.Exception
import java.time.LocalDate
import java.time.Period
import java.time.format.DateTimeFormatter

fun String.calcularEdadDesdeFecha(): String {
    if (this.isBlank()) {
        return "Fecha inválida"
    }

    return try {
        val formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd")
        val birthDate = LocalDate.parse(this, formatter)
        val today = LocalDate.now()
        val period = Period.between(birthDate, today)

        when {
            period.years > 0 -> "${period.years} año(s)"
            period.months > 0 -> "${period.months} mes(es)"
            period.days > 0 -> "< 1 mes"
            else -> "Recién nacido"
        }
    } catch (e: Exception) {
        "Edad desconocida"
    }
}