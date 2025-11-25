package cl.unab.adopcionresponsable.ui.pet.form

import android.app.DatePickerDialog
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.AutoCompleteTextView
import android.widget.EditText
import androidx.fragment.app.activityViewModels
import cl.unab.adopcionresponsable.R
import cl.unab.adopcionresponsable.databinding.FragmentDatosBasicosMascotaBinding
import cl.unab.adopcionresponsable.ui.pet.MascotaViewModel
import java.util.Calendar

class DatosBasicosMascotaFragment : Fragment() {

    private var _binding: FragmentDatosBasicosMascotaBinding? = null
    private val binding get() = _binding!!

    private val mascotaViewModel: MascotaViewModel by activityViewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        _binding = FragmentDatosBasicosMascotaBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupDropdowns()
        cargarDatosExistentes()
        setupDatePicker()
    }

    private fun setupDropdowns() {
        val dropdownLayoutId = android.R.layout.simple_spinner_dropdown_item

        val especies = resources.getStringArray(R.array.especies_array)
        val especieAdapter = ArrayAdapter(requireContext(), dropdownLayoutId, especies)
        (binding.inputEspecie.editText as? AutoCompleteTextView)?.setAdapter(especieAdapter)

        val sexos = resources.getStringArray(R.array.sexos_array)
        val sexoAdapter = ArrayAdapter(requireContext(), dropdownLayoutId, sexos)
        (binding.inputSexo.editText as? AutoCompleteTextView)?.setAdapter(sexoAdapter)

        val tamanios = resources.getStringArray(R.array.tamanios_array)
        val tamanioAdapter = ArrayAdapter(requireContext(), dropdownLayoutId, tamanios)
        (binding.inputTamanio.editText as? AutoCompleteTextView)?.setAdapter(tamanioAdapter)
    }

    private fun cargarDatosExistentes() {
        mascotaViewModel.mascotaData.value.let {
            binding.inputNombre.editText?.setText(it.nombre)
            (binding.inputEspecie.editText as? AutoCompleteTextView)?.setText(it.especie, false)
            (binding.inputSexo.editText as? AutoCompleteTextView)?.setText(it.sexo, false)
            binding.inputRaza.editText?.setText(it.raza)
            binding.inputColor.editText?.setText(it.color)
            (binding.inputTamanio.editText as? AutoCompleteTextView)?.setText(it.tamanio, false)
            binding.inputFechaNacimiento.editText?.setText(it.fecha_nacimiento)
            binding.inputDescripcion.editText?.setText(it.descripcion)
        }
    }

    private fun setupDatePicker() {
        // Obtenemos el EditText dentro del TextInputLayout de Fecha de Nacimiento
        val fechaNacimientoEditText = binding.inputFechaNacimiento.editText

        // Aseguramos que el campo no muestre el teclado y agregamos el listener
        fechaNacimientoEditText?.setOnClickListener {
            mostrarDatePicker(fechaNacimientoEditText)
        }
    }

    private fun mostrarDatePicker(editText: EditText) {
        val calendar = Calendar.getInstance()

        val year = calendar.get(Calendar.YEAR)
        val month = calendar.get(Calendar.MONTH)
        val day = calendar.get(Calendar.DAY_OF_MONTH)

        val datePickerDialog = DatePickerDialog(
            requireContext(),
            { _, selectedYear, selectedMonth, selectedDayOfMonth ->
                val fechaFormateada = String.format(
                    "%02d/%02d/%d",
                    selectedDayOfMonth,
                    selectedMonth + 1,
                    selectedYear
                )
                editText.setText(fechaFormateada)
            },
            year,
            month,
            day
        )

        datePickerDialog.datePicker.maxDate = System.currentTimeMillis()
        datePickerDialog.show()
    }

    fun guardarDatosBasicos() {
        val nombre = binding.inputNombre.editText?.text.toString()
        val especie = binding.inputEspecie.editText?.text?.toString() ?: ""
        val sexo = binding.inputSexo.editText?.text.toString()
        val fechaNacimiento = binding.inputFechaNacimiento.editText?.text.toString()
        val raza = binding.inputRaza.editText?.text?.toString() ?: ""
        val color = binding.inputColor.editText?.text?.toString() ?: ""
        val tamanio = binding.inputTamanio.editText?.text.toString()
        val descripcion = binding.inputDescripcion.editText?.text?.toString() ?: ""

        mascotaViewModel.actualizarDatosBasicos(
            nombre = nombre,
            especie = especie,
            sexo = sexo,
            fechaNacimiento = fechaNacimiento,
            raza = raza,
            color = color,
            tamanio = tamanio,
            descripcion = descripcion
        )
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

}