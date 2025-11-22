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
import cl.unab.adopcionresponsable.databinding.FragmentDatosClinicosMascotaBinding
import cl.unab.adopcionresponsable.ui.pet.MascotaViewModel
import com.google.android.material.textfield.TextInputEditText

class DatosClinicosMascotaFragment : Fragment() {

    private var _binding: FragmentDatosClinicosMascotaBinding? = null
    private val binding get() = _binding!!

    private val mascotaViewModel: MascotaViewModel by activityViewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        _binding = FragmentDatosClinicosMascotaBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupDropdowns()
        cargarDatosExistentes()
    }

    private fun setupDropdowns() {
        val dropdownLayoutId = android.R.layout.simple_spinner_dropdown_item

        val estadosSalud = resources.getStringArray(R.array.estado_salud_array)
        val estadoAdapter = ArrayAdapter(requireContext(), dropdownLayoutId, estadosSalud)
        (binding.inputEstadoSalud.editText as? AutoCompleteTextView)?.setAdapter(estadoAdapter)
    }

    private fun cargarDatosExistentes() {
        mascotaViewModel.mascotaData.value.let {

            // Esterilizado
            when (it.esterilizado) {
                true -> binding.radioGroupEsterilizado.check(R.id.radio_esterilizado_si)
                false -> binding.radioGroupEsterilizado.check(R.id.radio_esterilizado_no)
                null -> binding.radioGroupEsterilizado.clearCheck()
            }

            // Vacunado
            when (it.vacunado) {
                true -> binding.radioGroupVacunado.check(R.id.radio_vacunado_si)
                false -> binding.radioGroupVacunado.check(R.id.radio_vacunado_no)
                null -> binding.radioGroupVacunado.clearCheck()
            }

            // Estado de Salud
            (binding.inputEstadoSalud.editText as? AutoCompleteTextView)?.setText(it.estado_salud, false)

            // Requerimientos Específicos
            (binding.inputRequerimientos.editText as? TextInputEditText)?.setText(it.requerimientos_especificos)
        }
    }

    fun guardarDatosClinicos() {
        val esterilizado = when (binding.radioGroupEsterilizado.checkedRadioButtonId) {
            R.id.radio_esterilizado_si -> true
            R.id.radio_esterilizado_no -> false
            else -> null
        }

        val vacunado = when (binding.radioGroupVacunado.checkedRadioButtonId) {
            R.id.radio_vacunado_si -> true
            R.id.radio_vacunado_no -> false
            else -> null
        }

        val estadoSalud = binding.inputEstadoSalud.editText?.text?.toString() ?: ""

        val requerimientos = binding.inputRequerimientos.editText?.text?.toString() ?: ""

        mascotaViewModel.actualizarDatosClinicos(
            esterilizado = esterilizado,
            vacunado = vacunado,
            estadoSalud = estadoSalud,
            requerimientos = requerimientos
        )
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}