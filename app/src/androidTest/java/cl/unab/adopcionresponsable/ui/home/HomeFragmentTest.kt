package cl.unab.adopcionresponsable.ui.home

import android.view.View
import androidx.fragment.app.testing.FragmentScenario
import androidx.fragment.app.testing.launchFragmentInContainer
import androidx.lifecycle.Lifecycle
import androidx.navigation.NavController
import androidx.navigation.Navigation
import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.action.ViewActions.*
import androidx.test.espresso.assertion.ViewAssertions.matches
import androidx.test.espresso.matcher.RootMatchers.withDecorView
import androidx.test.espresso.matcher.ViewMatchers.*
import androidx.test.ext.junit.runners.AndroidJUnit4
import cl.unab.adopcionresponsable.R
import org.hamcrest.CoreMatchers.not
import org.hamcrest.CoreMatchers.`is`
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mockito.mock
import org.hamcrest.CoreMatchers.allOf
import androidx.test.espresso.matcher.ViewMatchers.isDescendantOfA

@RunWith(AndroidJUnit4::class)
class HomeFragmentTest {

    private lateinit var scenario: FragmentScenario<HomeFragment>
    private lateinit var decorView: View
    private val mockNavController = mock(NavController::class.java)

    @Before
    fun setup() {
        scenario = launchFragmentInContainer<HomeFragment>(
            themeResId = R.style.Theme_AdopcionResponsable,
            initialState = Lifecycle.State.CREATED
        )

        scenario.moveToState(Lifecycle.State.STARTED)
        scenario.onFragment { fragment ->
            decorView = fragment.requireActivity().window.decorView
            Navigation.setViewNavController(fragment.requireView(), mockNavController)
        }
    }

    @Test
    fun test_componentes_iniciales_son_visibles() {
        onView(withId(R.id.sv_mascotas)).check(matches(isDisplayed()))
        onView(withId(R.id.btn_open_filters)).check(matches(isDisplayed())).check(matches(isClickable()))
    }

    @Test
    fun test_buscarMascota_simulacion_y_limpiar_enfasis() {
        val textoBusqueda = "Pastor Aleman"

        // Matcher para el EditText interno del SearchView
        val searchEditTextMatcher = allOf(
            withId(androidx.appcompat.R.id.search_src_text),
            isDescendantOfA(withId(R.id.sv_mascotas))
        )

        // Escribir texto en el EditText interno
        onView(searchEditTextMatcher)
            .perform(typeText(textoBusqueda))


        onView(searchEditTextMatcher).perform(pressImeActionButton())
        onView(withText(textoBusqueda)).check(matches(isDisplayed()))

        onView(isRoot()).perform(closeSoftKeyboard())
    }


    @Test
    fun test_abrir_dialogo_principal_de_filtros() {
        onView(withId(R.id.btn_open_filters)).perform(click())

        onView(withText("Opciones de Filtrado Activas")).check(matches(isDisplayed()))
        onView(withText("Limpiar Todos los Filtros")).check(matches(isDisplayed()))

        onView(withText("Cerrar")).perform(click())
    }

    @Test
    fun test_abrir_dialogo_comuna_sin_region_muestra_toast() {
        onView(withId(R.id.btn_open_filters)).perform(click())

        onView(withText("Comuna")).perform(click())

        // Verificar que el Toast de error se muestre
        onView(withText("Debes seleccionar una Región primero"))
            // Usa el decorView que inicializamos en setup()
            .inRoot(withDecorView(not(`is`(decorView))))
            .check(matches(isDisplayed()))
    }
}