package cl.unab.adopcionresponsable.ui.pet.form

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.AutoCompleteTextView
import androidx.fragment.app.activityViewModels
import cl.unab.adopcionresponsable.R
import cl.unab.adopcionresponsable.databinding.FragmentIdentificacionLegalMascotaBinding
import cl.unab.adopcionresponsable.ui.pet.MascotaViewModel
import com.google.android.material.textfield.TextInputEditText

class IdentificacionLegalMascotaFragment : Fragment() {

    private var _binding: FragmentIdentificacionLegalMascotaBinding? = null
    private val binding get() = _binding!!

    private val mascotaViewModel: MascotaViewModel by activityViewModels()

    private val comunasArrayIds: List<Int> = listOf(
        R.array.comunas_region_arica_y_parinacota,
        R.array.comunas_region_tarapaca,
        R.array.comunas_region_antofagasta,
        R.array.comunas_region_atacama,
        R.array.comunas_region_coquimbo,
        R.array.comunas_region_valparaiso,
        R.array.comunas_region_ohiggins,
        R.array.comunas_region_maule,
        R.array.comunas_region_nuble,
        R.array.comunas_region_biobio,
        R.array.comunas_region_araucania,
        R.array.comunas_region_los_rios,
        R.array.comunas_region_los_lagos,
        R.array.comunas_region_aysen,
        R.array.comunas_region_magallanes,
        R.array.comunas_region_metropolitana,
    )

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentIdentificacionLegalMascotaBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupRegionDropdown()
        cargarDatosExistentes()
    }

    private fun setupRegionDropdown() {
        val regiones = resources.getStringArray(R.array.regiones_array)

        val regionAdapter = ArrayAdapter(
            requireContext(),
            android.R.layout.simple_dropdown_item_1line,
            regiones
        )
        binding.autocompleteRegion.setAdapter(regionAdapter)

        binding.autocompleteRegion.setOnItemClickListener { _, _, position, _ ->
            val selectedRegionIndex = position
            loadComunasForRegion(selectedRegionIndex)
        }
    }

    private fun loadComunasForRegion(regionIndex: Int) {
        binding.autocompleteComuna.isEnabled = true
        binding.autocompleteComuna.setText("")

        if (regionIndex < 0 || regionIndex >= comunasArrayIds.size) {
            binding.autocompleteComuna.isEnabled = false
            return
        }

        val comunasResId = comunasArrayIds[regionIndex]
        val comunas = resources.getStringArray(comunasResId)

        val comunaAdapter = ArrayAdapter(
            requireContext(),
            android.R.layout.simple_dropdown_item_1line,
            comunas
        )

        binding.autocompleteComuna.setAdapter(comunaAdapter)
    }

    private fun cargarDatosExistentes() {
        mascotaViewModel.mascotaData.value.let {
            binding.inputMicrochip.editText?.setText(it.microchip)
            binding.inputRegistroNacional.editText?.setText(it.registro_nacional)
            binding.autocompleteComuna.setText(it.region, false)
            binding.autocompleteComuna.setText(it.comuna, false)
        }
    }

    fun guardarDatosLegalesYUbicacion() {
        val microchip = binding.inputMicrochip.editText?.text?.toString() ?: ""
        val registroNacional = binding.inputRegistroNacional.editText?.text?.toString() ?: ""
        val region = binding.autocompleteRegion.text.toString()
        val comuna = binding.autocompleteComuna.text.toString()

        mascotaViewModel.actualizarDatosLegalesYUbicacion(
            microchip = microchip,
            registroNacional = registroNacional,
            region = region,
            comuna = comuna
        )
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}