package cl.unab.adopcionresponsable.ui.home

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import androidx.appcompat.widget.SearchView
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.GridLayoutManager
import cl.unab.adopcionresponsable.data.db.entity.Mascota
import cl.unab.adopcionresponsable.databinding.FragmentHomeBinding
import cl.unab.adopcionresponsable.R
import com.google.android.material.dialog.MaterialAlertDialogBuilder

class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!

    private val viewModel: HomeViewModel by viewModels()
    private lateinit var mascotaAdapter: MascotaAdapter

    private val opcionesRegiones: List<String> by lazy {
        resources.getStringArray(R.array.regiones_array).toList()
    }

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

    private val opcionesTamano: List<String> by lazy {
        resources.getStringArray(R.array.tamanios_array).toList()
    }

    private val opcionesEdad: List<String> by lazy {
        resources.getStringArray(R.array.edades_array).toList()
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupRecyclerview()
        setupObserver()
        setupListeners()
        // Llama a la carga inicial de datos/caché
        viewModel.loadAllMascotas()
    }

    private fun setupRecyclerview(){
        mascotaAdapter = MascotaAdapter(onMascotaClicked = ::detalleMascota)

        with(binding.rvMascotas) {
            layoutManager = GridLayoutManager(context, 2)
            adapter = mascotaAdapter
        }
    }

    private fun setupObserver(){
        viewModel.mascotas.observe(viewLifecycleOwner) {
            mascotaAdapter.submitList(it)
        }

        viewModel.cargando.observe(viewLifecycleOwner) { isLoading ->
            binding.progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
            binding.rvMascotas.visibility = if (isLoading) View.GONE else View.VISIBLE
        }

        viewModel.error.observe(viewLifecycleOwner) {
            if (it != null) {
                Toast.makeText(requireContext(), it, Toast.LENGTH_LONG).show()
                viewModel.limpiarError()
            }
        }
    }

    private fun setupListeners() {
        // --- 1. Listener para el SearchView ---
        binding.svMascotas.setOnQueryTextListener(object : SearchView.OnQueryTextListener {

            override fun onQueryTextSubmit(query: String?): Boolean {
                viewModel.applyFilters(query = query ?: "")
                binding.svMascotas.clearFocus()
                return true
            }

            override fun onQueryTextChange(newText: String?): Boolean {
                val query = newText ?: ""
                // Resetea el filtro de búsqueda si el campo queda vacío
                if (query.isBlank() && viewModel.currentQuery.value?.isNotBlank() == true) {
                    viewModel.applyFilters(query = "")
                }
                return true
            }
        })

        // --- 2. Listener para el nuevo botón de Filtro Maestro ---
        binding.btnOpenFilters.setOnClickListener {
            showMainFilterDialog()
        }

    }

    // ----------------------------------------------------------------------
    // --- DIÁLOGOS DE FILTRADO (NUEVAS FUNCIONES) ---
    // ----------------------------------------------------------------------

    private fun showMainFilterDialog() {

        // 🌟 OPCIONES: Incluir Región y Comuna por separado
        val regionText = viewModel.currentRegion.value?.let { "Región: $it" } ?: "Región"
        val comunaText = viewModel.currentComuna.value?.let { "Comuna: $it" } ?: "Comuna"
        val sizeText = viewModel.currentTamanio.value?.let { "Tamaño: $it" } ?: "Tamaño"
        val ageText = viewModel.currentEdad.value?.let { "Edad: $it" } ?: "Edad"

        val filterNames = arrayOf(
            regionText, // Muestra el filtro activo
            comunaText, // Muestra el filtro activo
            sizeText,   // Muestra el filtro activo
            ageText,    // Muestra el filtro activo
            "Limpiar Todos los Filtros"
        )

        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Opciones de Filtrado Activas")
            .setItems(filterNames) { dialog, which ->
                dialog.dismiss()
                when (which) {
                    0 -> showRegionDialog()        // Nuevo diálogo
                    1 -> showComunaDialog()        // Nuevo diálogo
                    2 -> showSizeDialog()          // Existente
                    3 -> showAgeDialog()           // Existente
                    4 -> {                         // Limpiar todo
                        viewModel.applyFilters(
                            query = viewModel.currentQuery.value,
                            region = null, comuna = null,
                            tamano = null, edad = null
                        )
                        Toast.makeText(requireContext(), "Todos los filtros limpiados", Toast.LENGTH_SHORT).show()
                    }
                }
            }
            .setNegativeButton("Cerrar") { dialog, _ -> dialog.dismiss() }
            .show()
    }

    private fun showSizeDialog() {
        showFilterDialog(
            title = "Filtrar por Tamaño",
            options = opcionesTamano,
            currentSelection = viewModel.currentTamanio.value
        ) { selectedTamano ->
            viewModel.applyFilters(tamano = selectedTamano)
        }
    }

    private fun showAgeDialog() {
        showFilterDialog(
            title = "Filtrar por Edad",
            options = opcionesEdad,
            currentSelection = viewModel.currentEdad.value
        ) { selectedEdad ->
            viewModel.applyFilters(edad = selectedEdad)
        }
    }

    private fun showRegionDialog() {
        showFilterDialog(
            title = "Filtrar por Región",
            options = opcionesRegiones,
            currentSelection = viewModel.currentRegion.value
        ) { selectedRegion ->
            // Si la región cambia, reseteamos Comuna en applyFilters (ver sección 2)
            viewModel.applyFilters(region = selectedRegion)
        }
    }

    private fun showComunaDialog() {
        val currentRegion = viewModel.currentRegion.value

        // Validar si la región está seleccionada para poder mostrar las comunas
        if (currentRegion == null) {
            Toast.makeText(requireContext(), "Debes seleccionar una Región primero", Toast.LENGTH_LONG).show()
            return
        }

        val opcionesComuna = getComunasForRegion(currentRegion)

        showFilterDialog(
            title = "Filtrar por Comuna en $currentRegion",
            options = opcionesComuna,
            currentSelection = viewModel.currentComuna.value
        ) { selectedComuna ->
            // Aplicamos la comuna, manteniendo la región actual
            viewModel.applyFilters(comuna = selectedComuna)
        }
    }

    // ----------------------------------------------------------------------
    // --- FUNCIONES AUXILIARES (Sin Cambios) ---
    // ----------------------------------------------------------------------

    private fun getComunasForRegion(regionName: String): List<String> {
        val regionIndex = opcionesRegiones.indexOf(regionName)

        return if (regionIndex != -1 && regionIndex < comunasArrayIds.size) {
            val comunasResId = comunasArrayIds[regionIndex]
            resources.getStringArray(comunasResId).toList()
        } else {
            emptyList()
        }
    }

    private fun showFilterDialog(
        title: String,
        options: List<String>,
        currentSelection: String?,
        onOptionSelected: (String?) -> Unit
    ) {
        val allOptions = listOf("Todos") + options
        val checkedItem = allOptions.indexOf(currentSelection ?: "Todos")

        MaterialAlertDialogBuilder(requireContext())
            .setTitle(title)
            .setSingleChoiceItems(allOptions.toTypedArray(), checkedItem) { dialog, which ->
                val selectedOption = allOptions[which]

                if (selectedOption == "Todos") {
                    onOptionSelected(null)
                } else {
                    onOptionSelected(selectedOption)
                }
                dialog.dismiss()
            }
            .setNegativeButton("Cancelar") { dialog, _ ->
                dialog.dismiss()
            }
            .show()
    }

    private fun detalleMascota(mascota: Mascota){
        val action = HomeFragmentDirections.actionHomeFragmentToDetalleMascotaFragment(mascota)
        findNavController().navigate(action)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

}