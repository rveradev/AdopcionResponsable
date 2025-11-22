package cl.unab.adopcionresponsable.ui.home

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import cl.unab.adopcionresponsable.data.db.AppDatabase
import cl.unab.adopcionresponsable.data.db.entity.Mascota
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit

class HomeViewModel(application: Application) : AndroidViewModel(application) {

    private val dao = AppDatabase.getDB(application).mascotaDao()

    private val _allMascotas = MutableLiveData<List<Mascota>>()
    private val _mascotas = MutableLiveData<List<Mascota>>()
    val mascotas: LiveData<List<Mascota>> = _mascotas

    private val _cargando = MutableLiveData(false)
    val cargando: LiveData<Boolean> = _cargando

    private val _error = MutableLiveData<String?>(null)
    val error: LiveData<String?> = _error


    // --- Estado Interno de los Filtros ---
    private val _currentQuery = MutableLiveData("")
    val currentQuery: LiveData<String> = _currentQuery

    private val _currentRegion = MutableLiveData<String?>(null)
    val currentRegion: LiveData<String?> = _currentRegion

    private val _currentComuna = MutableLiveData<String?>(null)
    val currentComuna: LiveData<String?> = _currentComuna

    private val _currentTamanio = MutableLiveData<String?>(null)
    val currentTamanio: LiveData<String?> = _currentTamanio

    private val _currentEdad = MutableLiveData<String?>(null)
    val currentEdad: LiveData<String?> = _currentEdad

    fun loadAllMascotas() {
        viewModelScope.launch(Dispatchers.IO) {
            _cargando.postValue(true)
            try {
                // Carga la lista completa solo desde la base de datos (DAO)
                val fetchedList = dao.getAll()
                _allMascotas.postValue(fetchedList) // Guarda en caché

                // Después de cargar, aplica el filtro inicial (que será 'Todos')
                filterMascotas(fetchedList)

                _error.postValue(null)
            } catch (e: Exception) {
                _error.postValue("ERROR al cargar mascotas: ${e.message}")
                _mascotas.postValue(emptyList()) // Asegura que la lista esté vacía en caso de error
            } finally {
                _cargando.postValue(false)
            }
        }
    }

    fun applyFilters(
        query: String = _currentQuery.value ?: "",
        region: String? = _currentRegion.value,
        comuna: String? = _currentComuna.value,
        tamano: String? = _currentTamanio.value,
        edad: String? = _currentEdad.value
    ) {
        _currentQuery.value = query

        if (region != _currentRegion.value) {
            _currentComuna.value = null
        } else {
            _currentComuna.value = comuna
        }

        _currentRegion.value = region
        _currentTamanio.value = tamano
        _currentEdad.value = edad

        // Disparamos la función de filtrado con los nuevos estados
        filterMascotas(_allMascotas.value ?: emptyList())
    }

    fun filterMascotas(listaCompleta: List<Mascota>) {
        viewModelScope.launch(Dispatchers.Default) {
            // Mantenemos el _cargando, aunque el filtrado sea rápido.
            // Opcional: podrías omitir postValue(true) aquí para no mostrar el spinner
            // en filtros de memoria rápidos, y solo en loadAllMascotas().
            // _cargando.postValue(true) // <- Opcional, si quieres que el filtro sea instantáneo

            try {
                val queryActual = _currentQuery.value ?: ""
                val regionActual = _currentRegion.value
                val comunaActual = _currentComuna.value
                val tamanoActual = _currentTamanio.value
                val edadActual = _currentEdad.value

                val listaFiltrada = listaCompleta.filter {
                    val matchesQuery = if (queryActual.isBlank()) true else
                        it.nombre.contains(queryActual, true) ||
                                it.raza.contains(queryActual, true) ||
                                it.especie.contains(queryActual, true)

                    // 🌟 CORREGIDO: Usar regionActual
                    val matchesRegion = if (regionActual == null) true else it.region == regionActual
                    // 🌟 CORREGIDO: Usar comunaActual
                    val matchesComuna = if (comunaActual == null) true else it.comuna == comunaActual
                    // 🌟 CORREGIDO: Usar tamanoActual
                    val matchesTamano = if (tamanoActual == null) true else it.tamanio == tamanoActual

                    // 🌟 CORREGIDO: Usar edadActual
                    val matchesEdad = if (edadActual == null) {
                        true
                    } else {
                        val ageInYears = getAgeInYears(it.fecha_nacimiento)

                        if (ageInYears < 0) {
                            false
                        } else {
                            when (edadActual) { // Usamos edadActual
                                "Cachorro" -> ageInYears in 0..1L
                                "Junior" -> ageInYears in 2..3L
                                "Adulto" -> ageInYears in 4..7L
                                "Senior" -> ageInYears >= 8L
                                else -> false
                            }
                        }
                    }

                    matchesQuery && matchesRegion && matchesComuna && matchesTamano && matchesEdad
                }

                _mascotas.postValue(listaFiltrada)
                _error.postValue(null)
            } catch (e: Exception) {
                _error.postValue("ERROR al aplicar filtros: ${e.message}")
            } // finally { _cargando.postValue(false) } // No es necesario si se usa solo en loadAllMascotas
        }
    }

    private fun getAgeInYears(birthDateString: String): Long {
        return try {
            // 🌟 CLAVE: Definir el formato de fecha que usa la BD (dd/MM/yyyy)
            val formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy")

            // 🌟 USAR EL FORMATTER AL PARSEAR
            val birthDate = LocalDate.parse(birthDateString, formatter)

            val currentDate = LocalDate.now()
            ChronoUnit.YEARS.between(birthDate, currentDate)
        } catch (e: Exception) {
            // Si hay un error de parseo (formato incorrecto), devuelve -1
            -1L
        }
    }

    fun limpiarError() {
        _error.postValue(null)
    }
}