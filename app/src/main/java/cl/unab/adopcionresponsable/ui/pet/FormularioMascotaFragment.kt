package cl.unab.adopcionresponsable.ui.pet

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.activityViewModels
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import androidx.viewpager2.widget.ViewPager2
import cl.unab.adopcionresponsable.R
import cl.unab.adopcionresponsable.data.db.entity.MascotaDTO
import cl.unab.adopcionresponsable.databinding.FragmentFormularioMascotaBinding
import cl.unab.adopcionresponsable.ui.pet.form.DatosBasicosMascotaFragment
import cl.unab.adopcionresponsable.ui.pet.form.DatosClinicosMascotaFragment
import cl.unab.adopcionresponsable.ui.pet.form.FotosMascotaFragment
import cl.unab.adopcionresponsable.ui.pet.form.IdentificacionLegalMascotaFragment
import kotlinx.coroutines.launch

class FormularioMascotaFragment : Fragment() {
    private var _binding: FragmentFormularioMascotaBinding? = null
    private val binding get() = _binding!!

    private val viewModel: MascotaViewModel by activityViewModels()

    private val totalPasos = 5
    private var pasoActual = 0

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentFormularioMascotaBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupViewPager()
        setupListeners()
        updateUI(0)

        observeViewModelEvents()
    }

    private fun observeViewModelEvents() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.events.collect { event ->
                    when (event) {
                        is MascotaEvent.SaveSuccess -> {
                            //Toast.makeText(requireContext(), "Mascota registrada exitosamente.", Toast.LENGTH_LONG).show()
                            findNavController().navigate(R.id.action_formularioMascotaFragment_to_exitoRegistroFragment)
                        }
                        is MascotaEvent.Error -> {
                            Toast.makeText(requireContext(), event.message, Toast.LENGTH_LONG).show()
                        }
                    }
                }
            }
        }
    }

    private fun setupViewPager() {
        binding.viewPagerForm.adapter = FormularioPagerAdapter(this)
        binding.viewPagerForm.isUserInputEnabled = false
        binding.progressBar.max = totalPasos

        binding.viewPagerForm.registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
            override fun onPageSelected(position: Int) {
                pasoActual = position
                updateUI(position)
            }
        })
    }

    private fun setupListeners() {
        binding.btnSiguiente.setOnClickListener {
            handleNavigation(avanzar = true)
        }
        binding.btnAnterior.setOnClickListener {
            handleNavigation(avanzar = false)
        }
    }

    private fun handleNavigation(avanzar: Boolean) {
        val nextStep = if (avanzar) pasoActual + 1 else pasoActual - 1

        if (avanzar) {
            saveCurrentStepData()
            if (!validateCurrentStepData()) {
                return
            }
        }

        if (nextStep >= 0 && nextStep < totalPasos) {
            binding.viewPagerForm.setCurrentItem(nextStep, true)
        } else if (avanzar && nextStep == totalPasos) {
            handleFinalizarRegistro()
        }
    }

    private fun validateCurrentStepData(): Boolean {
        // Obtiene la versión actual del objeto de datos compartido DTO
        val currentData = viewModel.mascotaData.value
        var isValid = false
        var message = ""

        when (pasoActual) {

            // --- Datos Basicos (Obligatorios: Nombre, Especie, Sexo, Tamaño, Fecha nacimiento) ---
            0 -> {
                isValid = !currentData.nombre.isNullOrBlank() &&
                        !currentData.especie.isNullOrBlank() &&
                        !currentData.sexo.isNullOrBlank() &&
                        !currentData.tamanio.isNullOrBlank() &&
                        !currentData.fecha_nacimiento.isNullOrBlank()
                message = "El nombre, especie, sexo, tamaño y fecha de nacimiento son obligatorios."
            }

            // --- Datos Clinicos (Obligatorios: Esterilizado, Vacunado, Estado Salud) ---
            1 -> {
                isValid = currentData.esterilizado != null &&
                        currentData.vacunado != null &&
                        !currentData.estado_salud.isNullOrBlank()
                message = "Estado de esterilización, vacunación y salud son obligatorios."
            }

            // --- Identificación Legal (Obligatorios: Region, Comuna) ---
            2 -> {
                isValid = !currentData.region.isNullOrBlank() &&
                        !currentData.comuna.isNullOrBlank()
                message = "La region y comuna son obligatorios."
            }

            // --- Fotos de la Mascota (Obligatorio: Ruta de la Imagen) ---
            3 -> {
                isValid = !currentData.ruta_imagen.isNullOrBlank()
                message = "Debes subir al menos una foto de la mascota."
            }

            4 -> isValid = true
            else -> isValid = true
        }


        if (!isValid) {
            Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show()
        }

        return isValid
    }

    private fun saveCurrentStepData() {
        val adapter = binding.viewPagerForm.adapter

        if (adapter !is FormularioPagerAdapter) return

        val currentFragment = adapter.getFragmentAt(pasoActual)
        when (currentFragment) {
            is DatosBasicosMascotaFragment -> currentFragment.guardarDatosBasicos()
            is DatosClinicosMascotaFragment -> currentFragment.guardarDatosClinicos()
            is IdentificacionLegalMascotaFragment -> currentFragment.guardarDatosLegalesYUbicacion()
            is FotosMascotaFragment -> currentFragment.guardarDatosFotos()
        }
    }

    private fun handleFinalizarRegistro() {
        saveCurrentStepData()
        val datosFinales = viewModel.mascotaData.value
        viewModel.guardarMascota(datosFinales)
    }

    private fun updateUI(position: Int) {
        binding.progressBar.progress = position + 1


        binding.btnAnterior.isEnabled = position > 0

        val isFinalStep = position == totalPasos - 1
        binding.btnSiguiente.text =
            if (isFinalStep) getString(R.string.finalizar_registro) else getString(R.string.siguiente)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

}