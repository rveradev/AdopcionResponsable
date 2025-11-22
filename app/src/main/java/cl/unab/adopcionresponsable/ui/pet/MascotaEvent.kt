package cl.unab.adopcionresponsable.ui.pet

sealed class MascotaEvent {
    data object SaveSuccess : MascotaEvent()
    data class Error(val message: String) : MascotaEvent()
}