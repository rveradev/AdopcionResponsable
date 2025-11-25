package cl.unab.adopcionresponsable.ui.profile

import android.content.Context
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.navigation.NavOptions
import androidx.navigation.fragment.findNavController
import cl.unab.adopcionresponsable.R
import cl.unab.adopcionresponsable.databinding.FragmentPerfilBinding
import cl.unab.adopcionresponsable.ui.MainActivity

class PerfilFragment : Fragment() {

    private var _binding: FragmentPerfilBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentPerfilBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)


        setupListener()
        cargarDatosUsuario()
    }


    private fun setupListener() {
        binding.btnMascotasEnAdopcion.setOnClickListener {
            findNavController().navigate(R.id.action_perfilFragment_to_mascotasAdopcionFragment)
        }

        binding.optionLogout.setOnClickListener {
            cerrarSesionYRedirigir()
        }
    }
    private fun cargarDatosUsuario() {
        val sharedPref = requireContext().getSharedPreferences("MyAppPrefs", Context.MODE_PRIVATE)
        val currentUserEmail = sharedPref.getString("CURRENT_USER_EMAIL", "Invitado")

        binding.tvUsername.text = currentUserEmail
        binding.tvUserTitle.text = "Usuario de Adopción"
    }

    private fun cerrarSesionYRedirigir() {
        setLoadingState(true)

        Handler(Looper.getMainLooper()).postDelayed({
            val sharedPref = requireActivity().getSharedPreferences("MyAppPrefs", Context.MODE_PRIVATE)
            with (sharedPref.edit()) {
                putBoolean("IS_LOGGED_IN", false)
                remove("CURRENT_USER_EMAIL")
                apply()
            }

            (activity as? MainActivity)?.actualizarVisibilidadNavbar(false)

            val navController = findNavController()

            val navOptions = NavOptions.Builder()
                .setPopUpTo(navController.graph.startDestinationId, true)
                .build()

            navController.navigate(
                R.id.loginFragment,
                null,
                navOptions
            )
        }, 500)
    }

    private fun setLoadingState(isLoading: Boolean) {
        if (isLoading) {
            binding.progressBar.visibility = View.VISIBLE
            binding.perfilContainer.visibility = View.GONE
        } else {
            binding.progressBar.visibility = View.GONE
            binding.perfilContainer.visibility = View.VISIBLE
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

}