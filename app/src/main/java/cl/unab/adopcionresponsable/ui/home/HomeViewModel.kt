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

class HomeViewModel(application: Application) : AndroidViewModel(application) {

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
                val lista = dao.getAll()
                _mascotas.postValue(lista)
                _error.postValue(null)
            } catch (e: Exception) {
                _error.postValue("ERROR al cargar: ${e.message}")
            } finally {
                _cargando.postValue(false)
            }
        }

    }

    fun limpiarError() {
        _error.postValue(null)
    }
}