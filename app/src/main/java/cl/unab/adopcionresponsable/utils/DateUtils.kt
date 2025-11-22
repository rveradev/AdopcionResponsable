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
        val formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy")

        val birthDate = LocalDate.parse(this, formatter)
        val today = LocalDate.now()
        val period = Period.between(birthDate, today)

        when {
            period.isNegative -> "Recién nacido (Futuro)"

            period.years > 0 -> {
                val yearsText = if (period.years == 1) "año" else "años"
                "${period.years} $yearsText"
            }

            period.months > 0 -> {
                val monthsText = if (period.months == 1) "mes" else "meses"
                "${period.months} $monthsText"
            }

            period.days > 0 -> {
                val daysText = if (period.days == 1) "día" else "días"
                "${period.days} $daysText"
            }

            else -> "Recién nacido"
        }
    } catch (e: Exception) {
        "Edad desconocida"
    }
}