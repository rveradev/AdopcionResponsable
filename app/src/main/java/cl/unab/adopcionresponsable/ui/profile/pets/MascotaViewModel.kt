package cl.unab.adopcionresponsable.ui.profile.pets

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import cl.unab.adopcionresponsable.data.db.AppDatabase
import cl.unab.adopcionresponsable.data.db.entity.Mascota
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class MascotaViewModel(application: Application) : AndroidViewModel(application) {

    private val dao = AppDatabase.getDB(application).mascotaDao()

    private val _mascotas = MutableLiveData<List<Mascota>>()
    val mascotas: LiveData<List<Mascota>> = _mascotas

    private val _cargando = MutableLiveData(false)
    val cargando: LiveData<Boolean> = _cargando

    private val _error = MutableLiveData<String?>(null)
    val error: LiveData<String?> = _error

    fun cargarMascotas() {
        viewModelScope.launch(Dispatchers.IO) {
            _cargando.postValue(true)
            try {
                val email = getDuenoEmail()
                val lista = dao.getMascotasByDuenio(email)
                println(email)
                _mascotas.postValue(lista)
                _error.postValue(null)
            } catch (e: Exception) {
                _error.postValue("ERROR al cargar: ${e.message}")
            } finally {
                _cargando.postValue(false)
            }
        }

    }

    fun eliminarMascota(mascota: Mascota) {
        _error.postValue(null)
        viewModelScope.launch {
            try {
                dao.delete(mascota)
                cargarMascotas()
                _error.postValue(null)
            } catch (e: Exception) {
                _error.postValue("ERROR al eliminar: ${e.message}")
            }
        }
    }

    fun limpiarError() {
        _error.postValue(null)
    }

    private fun getDuenoEmail(): String {
        val sharedPref = getApplication<Application>().getSharedPreferences("MyAppPrefs", Context.MODE_PRIVATE)
        return sharedPref.getString("CURRENT_USER_EMAIL", "") ?: ""
    }

}