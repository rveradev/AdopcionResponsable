package cl.unab.adopcionresponsable.ui.profile

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.DividerItemDecoration
import androidx.recyclerview.widget.LinearLayoutManager
import cl.unab.adopcionresponsable.data.db.entity.Mascota
import cl.unab.adopcionresponsable.databinding.FragmentMascotasAdopcionBinding
import cl.unab.adopcionresponsable.ui.profile.pets.MascotaViewModel
import cl.unab.adopcionresponsable.ui.profile.pets.MascotasAdopcionAdapter
import kotlinx.coroutines.launch

class MascotasAdopcionFragment : Fragment() {

    private var _binding: FragmentMascotasAdopcionBinding? = null
    private val binding get() = _binding!!

    private val viewModel: MascotaViewModel by activityViewModels()
    private lateinit var mascotasAdapter: MascotasAdopcionAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentMascotasAdopcionBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupRecyclerView()
        setupObservers()
    }

    private fun setupRecyclerView() {
        mascotasAdapter = MascotasAdopcionAdapter(onDeleteClicked = ::confirmarEliminarMascota)

        with(binding.rvMascotas) {
            layoutManager = LinearLayoutManager(context)
            adapter = mascotasAdapter
            addItemDecoration(DividerItemDecoration(context, LinearLayoutManager.VERTICAL))
        }
    }

    private fun setupObservers() {
        viewModel.mascotas.observe(viewLifecycleOwner) {
            mascotasAdapter.submitList(it)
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

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.cargarMascotas()
            }
        }
    }

    private fun confirmarEliminarMascota(mascota: Mascota) {
        AlertDialog.Builder(requireContext())
            .setTitle("Confirmar Eliminación")
            .setMessage("¿Estás seguro de que deseas eliminar a ${mascota.nombre} de la lista de adopción?")
            .setPositiveButton("Sí, Eliminar") { dialog, _ ->
                viewModel.eliminarMascota(mascota)
                dialog.dismiss()
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}