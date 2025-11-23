package cl.unab.adopcionresponsable.ui

import android.content.Context
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.navigation.NavOptions
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.NavigationUI
import androidx.navigation.ui.setupWithNavController
import cl.unab.adopcionresponsable.R
import cl.unab.adopcionresponsable.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        setupBottomNavigation()
    }

    override fun onStart() {
        super.onStart()

        val estaLogueado = esUsuarioLogueado()
        actualizarVisibilidadNavbar(estaLogueado)
    }

    private fun setupBottomNavigation(){
        val navHostFragment = supportFragmentManager.findFragmentById(R.id.nav_host_fragment) as NavHostFragment
        val navController = navHostFragment.navController
        val bottomNavView = binding.bottomNavigation

        bottomNavView.setOnItemSelectedListener { item ->
            val estaLogueado = esUsuarioLogueado()

            val navOptions = NavOptions.Builder()
                .setLaunchSingleTop(true)
                .setPopUpTo(navController.graph.startDestinationId, false)
                .build()


            return@setOnItemSelectedListener when (item.itemId) {
                R.id.perfilFragment -> {
                    val destinoFinal = if (estaLogueado) R.id.perfilFragment else R.id.loginFragment
                    navController.navigate(destinoFinal, null, navOptions)
                    true
                }

                R.id.registroMascotaFlow -> {
                    navController.navigate(R.id.registroMascotaFlow, null, navOptions)
                    true
                }

                R.id.homeFragment, R.id.informacionFragment -> {
                    navController.navigate(item.itemId, null, navOptions)
                    true
                }

                else -> false
            }
        }
    }

    private fun esUsuarioLogueado(): Boolean {
        val sharedPref = getSharedPreferences("MyAppPrefs", Context.MODE_PRIVATE)
        return sharedPref.getBoolean("IS_LOGGED_IN", false)
    }

    fun actualizarVisibilidadNavbar(estaLogueado: Boolean) {
        val menu = binding.bottomNavigation.menu
        val itemIngresar = menu.findItem(R.id.registroMascotaFlow)
        itemIngresar?.isVisible = estaLogueado
    }
}