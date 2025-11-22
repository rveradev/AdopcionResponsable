package cl.unab.adopcionresponsable.data.db.entity

import android.os.Parcelable
import androidx.room.Entity
import androidx.room.PrimaryKey
import kotlinx.parcelize.Parcelize

@Parcelize
@Entity(tableName = "mascotas")
data class Mascota(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val nombre: String,
    val descripcion: String,
    val especie: String,
    val sexo: String,
    val raza: String,
    val color: String,
    val region: String,
    val comuna: String,
    val tamanio: String,
    val esterilizado: Boolean,
    val vacunado: Boolean,
    val estado_salud: String,
    val requerimientos_especificos: String,
    val fecha_nacimiento: String,
    val registro_nacional: String,
    val microchip: String,
    val ruta_imagen: String,
    val email_duenio: String
) : Parcelable
