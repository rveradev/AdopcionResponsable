package cl.unab.adopcionresponsable.data.db.entity

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class MascotaDTO(
    val nombre: String? = null,
    val descripcion: String? = null,
    val especie: String? = null,
    val sexo: String? = null,
    val raza: String? = null,
    val color: String? = null,
    val region: String? = null,
    val comuna: String? = null,
    val tamanio: String? = null,
    val esterilizado: Boolean? = null,
    val vacunado: Boolean? = null,
    val estado_salud: String? = null,
    val requerimientos_especificos: String? = null,
    val fecha_nacimiento: String? = null,
    val registro_nacional: String? = null,
    val microchip: String? = null,
    val ruta_imagen: String? = null
) : Parcelable