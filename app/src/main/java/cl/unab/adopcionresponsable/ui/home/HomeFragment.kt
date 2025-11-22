package cl.unab.adopcionresponsable.ui.home

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.GridLayoutManager
import cl.unab.adopcionresponsable.data.db.entity.Mascota
import cl.unab.adopcionresponsable.databinding.FragmentHomeBinding
import kotlinx.coroutines.launch

class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!

    private val viewModel: HomeViewModel by viewModels()
    private lateinit var mascotaAdapter: MascotaAdapter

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

        viewModel.error.observe(viewLifecycleOwner) {
            if (it != null) {
                Toast.makeText(requireContext(), it, Toast.LENGTH_LONG).show()
                viewModel.limpiarError()
            }
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.cargarMascotas()
            }
        }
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