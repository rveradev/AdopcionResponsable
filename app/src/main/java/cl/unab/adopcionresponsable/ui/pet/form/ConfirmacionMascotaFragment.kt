package cl.unab.adopcionresponsable.ui.pet.form

import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import cl.unab.adopcionresponsable.R
import cl.unab.adopcionresponsable.data.db.entity.MascotaDTO
import cl.unab.adopcionresponsable.databinding.FragmentConfirmacionMascotaBinding
import cl.unab.adopcionresponsable.ui.pet.MascotaViewModel
import kotlinx.coroutines.launch

class ConfirmacionMascotaFragment : Fragment() {

    private var _binding: FragmentConfirmacionMascotaBinding? = null
    private val binding get() = _binding!!

    private val mascotaViewModel: MascotaViewModel by activityViewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentConfirmacionMascotaBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Observar los datos del ViewModel y actualizar la UI
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                mascotaViewModel.mascotaData.collect { dto ->
                    mostrarDatos(dto)
                }
            }
        }
    }

    private fun mostrarDatos(dto: MascotaDTO) {
        // --- FOTO ---
        if (!dto.ruta_imagen.isNullOrBlank()) {
            binding.textRutaImagenConfirmacion.text = dto.ruta_imagen
            try {
                binding.imagePreviewConfirmacion.setImageURI(Uri.parse(dto.ruta_imagen))
            } catch (e: Exception) {
                binding.imagePreviewConfirmacion.setImageResource(R.drawable.ic_camera)
                binding.textRutaImagenConfirmacion.text = "Error al cargar foto"
            }
        } else {
            binding.imagePreviewConfirmacion.setImageResource(R.drawable.ic_camera)
            binding.textRutaImagenConfirmacion.text = "No seleccionada"
        }

        // --- DATOS BASICOS ---
        binding.textNombre.text = "Nombre: ${dto.nombre ?: "N/D"}"
        binding.textEspecie.text = "Especie: ${dto.especie ?: "N/D"}"
        binding.textSexo.text = "Sexo: ${dto.sexo ?: "N/D"}"
        binding.textRaza.text = "Raza: ${dto.raza ?: "N/D"}"
        binding.textColor.text = "Color: ${dto.color ?: "N/D"}"
        binding.textTamanio.text = "Tamaño: ${dto.tamanio ?: "N/D"}"
        binding.textFechaNacimiento.text = "F. Nacimiento: ${dto.fecha_nacimiento ?: "N/D"}"
        binding.textDescripcion.text = "Descripcion: ${dto.descripcion ?: "Sin descripción"}"

        // --- DATOS CLINICOS ---
        val esterilizadoStr = when (dto.esterilizado) {
            true -> "Sí"
            false -> "No"
            else -> "N/D"
        }
        val vacunadoStr = when (dto.vacunado) {
            true -> "Sí"
            false -> "No"
            else -> "N/D"
        }
        binding.textEsterilizado.text = "Esterilizado: $esterilizadoStr"
        binding.textVacunado.text = "Vacunado: $vacunadoStr"
        binding.textEstadoSalud.text = "Estado de Salud: ${dto.estado_salud ?: "N/D"}"
        binding.textRequerimientos.text = "Req. Especificos: ${dto.requerimientos_especificos ?: "Ninguno"}"


        // --- LEGAL Y UBICACION ---
        binding.textMicrochip.text = "Microchip: ${dto.microchip ?: "N/D"}"
        binding.textRegistroNacional.text = "Reg. Nacional: ${dto.registro_nacional ?: "N/D"}"
        binding.textRegion.text = "Region: ${dto.region ?: "N/D"}"
        binding.textComuna.text = "Comuna: ${dto.comuna ?: "N/D"}"
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

}