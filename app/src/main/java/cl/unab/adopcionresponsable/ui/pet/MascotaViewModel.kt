package cl.unab.adopcionresponsable.ui.pet

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import kotlinx.coroutines.channels.Channel
import androidx.lifecycle.viewModelScope
import cl.unab.adopcionresponsable.data.db.AppDatabase
import cl.unab.adopcionresponsable.data.db.entity.Mascota
import cl.unab.adopcionresponsable.data.db.entity.MascotaDTO
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class MascotaViewModel(application: Application) : AndroidViewModel(application) {

    private val dao = AppDatabase.getDB(application).mascotaDao()

    private val _mascotaData = MutableStateFlow(MascotaDTO())
    val mascotaData: StateFlow<MascotaDTO> = _mascotaData.asStateFlow()

    private val _events = Channel<MascotaEvent>()
    val events = _events.receiveAsFlow()

    private val PREFS_NAME = "MyAppPrefs"
    private val EMAIL_KEY = "CURRENT_USER_EMAIL"

    fun iniciarNuevoRegistro() {
        _mascotaData.value = MascotaDTO()
    }

    fun actualizarMascota(updateFunction: (MascotaDTO) -> MascotaDTO) {
        _mascotaData.update(updateFunction)
    }

    // Actualizar datos basicos
    fun actualizarDatosBasicos(
        nombre: String,
        especie: String,
        sexo: String,
        fechaNacimiento: String,
        raza: String,
        color: String,
        tamanio: String,
        descripcion: String
    ) {
        _mascotaData.update {
            it.copy(
                nombre = nombre,
                especie = especie,
                sexo = sexo,
                fecha_nacimiento = fechaNacimiento,
                raza = raza,
                color = color,
                tamanio = tamanio,
                descripcion = descripcion
            )
        }
    }

    // Actualizar datos clinicos
    fun actualizarDatosClinicos(
        esterilizado: Boolean?,
        vacunado: Boolean?,
        estadoSalud: String,
        requerimientos: String
    ) {
        _mascotaData.update {
            it.copy(
                esterilizado = esterilizado,
                vacunado = vacunado,
                estado_salud = estadoSalud,
                requerimientos_especificos = requerimientos
            )
        }
    }

    fun actualizarDatosLegalesYUbicacion(
        microchip: String,
        registroNacional: String,
        region: String,
        comuna: String
    ) {
        _mascotaData.update {
            it.copy(
                microchip = microchip,
                registro_nacional = registroNacional,
                comuna = comuna,
                region = region
            )
        }
    }

    fun actualizarRutaImagen( ruta: String) {
        _mascotaData.update {
            it.copy(
                ruta_imagen = ruta
            )
        }
    }

    // --- CONVERSION y PERSISTENCIA ---
    fun guardarMascota(mascotaDTO: MascotaDTO) {
        viewModelScope.launch {
            try {
                val duenioEmail = getDuenoEmail()

                // Conversion
                val mascotaFinal = Mascota(
                    nombre = mascotaDTO.nombre!!,
                    especie = mascotaDTO.especie!!,
                    descripcion = mascotaDTO.descripcion ?: "",
                    sexo = mascotaDTO.sexo ?: "",
                    raza = mascotaDTO.raza ?: "",
                    color = mascotaDTO.color ?: "",
                    comuna = mascotaDTO.comuna ?: "",
                    region = mascotaDTO.region ?: "",
                    tamanio = mascotaDTO.tamanio ?: "",
                    esterilizado = mascotaDTO.esterilizado ?: false,
                    vacunado = mascotaDTO.vacunado ?: false,
                    estado_salud = mascotaDTO.estado_salud ?: "",
                    requerimientos_especificos = mascotaDTO.requerimientos_especificos ?: "",
                    fecha_nacimiento = mascotaDTO.fecha_nacimiento ?: "",
                    registro_nacional = mascotaDTO.registro_nacional ?: "",
                    microchip = mascotaDTO.microchip ?: "",
                    ruta_imagen = mascotaDTO.ruta_imagen ?: "",
                    email_duenio = duenioEmail
                )

                dao.insert(mascotaFinal)
                iniciarNuevoRegistro()
                _events.send(MascotaEvent.SaveSuccess)

            } catch (e: IllegalArgumentException) {
                _events.send(MascotaEvent.Error(e.message ?: "Datos incompletos requeridos."))
                e.printStackTrace()
            } catch (e: Exception) {
                _events.send(MascotaEvent.Error("Error al guardar la mascota: ${e.message}"))
                e.printStackTrace()
            }
        }
    }

    private fun getDuenoEmail(): String {
        val sharedPref = getApplication<Application>().getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return sharedPref.getString(EMAIL_KEY, "") ?: ""
    }
}