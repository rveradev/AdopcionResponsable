package cl.unab.adopcionresponsable.ui.login

import android.content.Context
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.navigation.fragment.findNavController
import cl.unab.adopcionresponsable.R
import cl.unab.adopcionresponsable.databinding.FragmentLoginBinding
import android.os.Handler
import android.os.Looper
import androidx.navigation.NavOptions
import cl.unab.adopcionresponsable.ui.MainActivity

class LoginFragment : Fragment() {
    private var _binding: FragmentLoginBinding? = null
    private val binding get() = _binding!!

    // Credenciales para la demo
    private val USER1 = "user1"
    private val USER2 = "user2"


    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentLoginBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.btnLogin.setOnClickListener {
            val email = binding.etEmail.text.toString()
            val password = binding.etPassword.text.toString()
            setLoadingState(true)

            Handler(Looper.getMainLooper()).postDelayed({
                var isAuthenticated = false

                if ((email == USER1 && password == USER1) ||
                    (email == USER2 && password == USER2)) {
                    isAuthenticated = true
                }

                if (isAuthenticated) {
                    val sharedPref = requireActivity().getSharedPreferences("MyAppPrefs", Context.MODE_PRIVATE)
                    with (sharedPref.edit()) {
                        putBoolean("IS_LOGGED_IN", true)
                        putString("CURRENT_USER_EMAIL", email)
                        apply()
                    }

                    (activity as? MainActivity)?.actualizarVisibilidadNavbar(true)

                    Toast.makeText(context, "Bienvenido, ${email}!", Toast.LENGTH_SHORT).show()

                    val navOptions = NavOptions.Builder()
                        .setPopUpTo(R.id.homeFragment, true)
                        .setLaunchSingleTop(true)
                        .build()

                    findNavController().navigate(R.id.action_loginFragment_to_homeFragment, null, navOptions)

                } else {
                    setLoadingState(false)
                    Toast.makeText(context, "Email o contraseña incorrectos", Toast.LENGTH_SHORT).show()
                }
            }, 1500)
        }
    }

    private fun setLoadingState(isLoading: Boolean) {
        if (isLoading) {
            binding.progressBar.visibility = View.VISIBLE
            binding.loginContentContainer.visibility = View.GONE
        } else {
            binding.progressBar.visibility = View.GONE
            binding.loginContentContainer.visibility = View.VISIBLE
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}