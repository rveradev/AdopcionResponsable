package cl.unab.adopcionresponsable.ui.pet

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import cl.unab.adopcionresponsable.R
import cl.unab.adopcionresponsable.data.db.entity.Mascota
import cl.unab.adopcionresponsable.data.db.entity.MascotaDTO
import cl.unab.adopcionresponsable.databinding.FragmentInformacionMascotaBinding

class InformacionMascotaFragment : Fragment() {

    private var _binding: FragmentInformacionMascotaBinding? = null
    private val binding get() = _binding!!

    private val viewModel: MascotaViewModel by activityViewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        _binding = FragmentInformacionMascotaBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        viewModel.iniciarNuevoRegistro()
        setupListener()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    fun setupListener(){
        binding.btnSiguiente.setOnClickListener {
            val action = InformacionMascotaFragmentDirections.actionToFormulario()
            findNavController().navigate(action)
        }
    }
}