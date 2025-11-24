package cl.unab.adopcionresponsable.ui.home

import android.content.Context
import androidx.fragment.app.testing.launchFragmentInContainer
import androidx.navigation.NavController
import androidx.navigation.Navigation
import androidx.test.core.app.ApplicationProvider
import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.assertion.ViewAssertions.matches
import androidx.test.espresso.matcher.ViewMatchers.*
import androidx.test.ext.junit.runners.AndroidJUnit4
import cl.unab.adopcionresponsable.R
import cl.unab.adopcionresponsable.data.db.entity.Mascota
import org.hamcrest.CoreMatchers.not
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mockito.mock

@RunWith(AndroidJUnit4::class)
class DetalleMascotaFragmentTest {

    private val mascotaCompleta = Mascota(
        id = 1,
        nombre = "Boby",
        descripcion = "Un perro muy juguetón.",
        especie = "Perro",
        sexo = "Macho",
        raza = "Golden",
        region = "Metropolitana",
        comuna = "Santiago",
        tamanio = "Mediano",
        estado_salud = "Excelente",
        requerimientos_especificos = "Necesita mucho espacio.",
        color = "Dorado",
        fecha_nacimiento = "01/01/2020",
        vacunado = true,
        esterilizado = true,
        microchip = "12345",
        registro_nacional = "RN-67890",
        email_duenio = "duenio@test.com",
        ruta_imagen = "android.resource://cl.unab.adopcionresponsable/${R.drawable.ic_camera}"
    )

    private val mockNavController = mock(NavController::class.java)
    private val testContext: Context = ApplicationProvider.getApplicationContext()

    @Before
    fun setup() {
        testContext.getSharedPreferences("MyAppPrefs", Context.MODE_PRIVATE).edit().clear().commit()
    }

    // --- Helpers para configurar SharedPreferences ---
    private fun setLoggedInUser(email: String) {
        val prefs = testContext.getSharedPreferences("MyAppPrefs", Context.MODE_PRIVATE).edit()
        prefs.putBoolean("IS_LOGGED_IN", true)
        prefs.putString("CURRENT_USER_EMAIL", email)
        prefs.commit()
    }

    private fun launchFragment(mascota: Mascota) {
        val bundle = DetalleMascotaFragmentArgs(mascota).toBundle()

        val scenario = launchFragmentInContainer<DetalleMascotaFragment>(
            fragmentArgs = bundle,
            themeResId = R.style.Theme_AdopcionResponsable
        )

        scenario.onFragment { fragment ->
            Navigation.setViewNavController(fragment.requireView(), mockNavController)
        }
    }

    @Test
    fun test_cargarMascota_muestra_datos_correctos_y_chips_activos() {
        launchFragment(mascotaCompleta)

        onView(withId(R.id.tv_nombre)).check(matches(withText("Boby")))
        onView(withId(R.id.tv_comuna)).check(matches(withText("Santiago, Metropolitana")))
        onView(withId(R.id.tv_descripcion)).check(matches(withText("Un perro muy juguetón.")))

        onView(withId(R.id.tv_raza)).check(matches(withText("Golden")))
        onView(withId(R.id.tv_tamanio)).check(matches(withText("Mediano")))
        onView(withId(R.id.tv_estado_salud)).check(matches(withText("Excelente")))

        onView(withId(R.id.chip_vacunado)).check(matches(isDisplayed()))
        onView(withId(R.id.chip_esterilizado)).check(matches(isDisplayed()))
        onView(withId(R.id.chip_microchip)).check(matches(isDisplayed()))
        onView(withId(R.id.chip_registro_nacional)).check(matches(isDisplayed()))
    }

    @Test
    fun test_chips_inactivos_estan_GONE() {
        val mascotaMinima = mascotaCompleta.copy(
            vacunado = false,
            esterilizado = false,
            microchip = "",
            registro_nacional = ""
        )
        launchFragment(mascotaMinima)

        onView(withId(R.id.chip_vacunado)).check(matches(not(isDisplayed())))
        onView(withId(R.id.chip_esterilizado)).check(matches(not(isDisplayed())))
        onView(withId(R.id.chip_microchip)).check(matches(not(isDisplayed())))
        onView(withId(R.id.chip_registro_nacional)).check(matches(not(isDisplayed())))
    }

    @Test
    fun test_btnSolicitarVisita_oculto_si_no_logueado() {
        launchFragment(mascotaCompleta)

        onView(withId(R.id.btn_solicitar_visita)).check(matches(not(isDisplayed())))
    }

    @Test
    fun test_btnSolicitarVisita_oculto_si_usuario_es_duenio() {
        setLoggedInUser("duenio@test.com")
        launchFragment(mascotaCompleta)

        onView(withId(R.id.btn_solicitar_visita)).check(matches(not(isDisplayed())))
    }

    @Test
    fun test_btnSolicitarVisita_visible_si_logueado_y_no_es_duenio() {
        setLoggedInUser("usuario@test.com")
        launchFragment(mascotaCompleta)

        onView(withId(R.id.btn_solicitar_visita)).check(matches(isDisplayed()))
    }
}