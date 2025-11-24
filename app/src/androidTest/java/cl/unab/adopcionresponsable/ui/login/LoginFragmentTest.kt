package cl.unab.adopcionresponsable.ui.login

import android.content.Context
import android.view.View
import androidx.fragment.app.testing.launchFragmentInContainer
import androidx.lifecycle.Lifecycle
import androidx.navigation.NavController
import androidx.navigation.Navigation
import androidx.test.core.app.ApplicationProvider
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

@RunWith(AndroidJUnit4::class)
class LoginFragmentTest {

    private val testContext: Context = ApplicationProvider.getApplicationContext()
    private val USER_EMAIL = "user1"
    private val USER_PASSWORD = "user1"
    private val BAD_EMAIL = "unknown"
    private val BAD_PASSWORD = "wrong"

    private lateinit var decorView: View
    private val mockNavController = mock(NavController::class.java)

    @Before
    fun setup() {
        testContext.getSharedPreferences("MyAppPrefs", Context.MODE_PRIVATE).edit().clear().commit()

        val scenario = launchFragmentInContainer<LoginFragment>(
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
    fun test_componentes_iniciales_visibles() {
        onView(withId(R.id.login_content_container)).check(matches(isDisplayed()))
        onView(withId(R.id.progressBar)).check(matches(not(isDisplayed())))

        onView(withId(R.id.et_email)).check(matches(isDisplayed()))
        onView(withId(R.id.et_password)).check(matches(isDisplayed()))
        onView(withId(R.id.btn_login)).check(matches(isDisplayed()))
    }

    @Test
    fun test_login_exitoso_navega_y_muestra_toast() {
        onView(withId(R.id.et_email)).perform(typeText(USER_EMAIL))
        onView(withId(R.id.et_password)).perform(typeText(USER_PASSWORD))
        onView(isRoot()).perform(closeSoftKeyboard())

        onView(withId(R.id.btn_login)).perform(click())

        // Verificar estado de carga
        onView(withId(R.id.progressBar)).check(matches(isDisplayed()))
        onView(withId(R.id.login_content_container)).check(matches(not(isDisplayed())))
        Thread.sleep(1600)

        // Verificar el Toast de éxito
        onView(withText("Bienvenido, ${USER_EMAIL}!"))
            .inRoot(withDecorView(not(`is`(decorView))))
            .check(matches(isDisplayed()))


        // Verificar que el estado de login se guardó en SharedPreferences
        val sharedPref = testContext.getSharedPreferences("MyAppPrefs", Context.MODE_PRIVATE)
        assert(sharedPref.getBoolean("IS_LOGGED_IN", false))
        assert(sharedPref.getString("CURRENT_USER_EMAIL", "") == USER_EMAIL)
    }

    @Test
    fun test_login_fallido_muestra_toast_y_resetea_estado() {
        onView(withId(R.id.et_email)).perform(typeText(BAD_EMAIL))
        onView(withId(R.id.et_password)).perform(typeText(BAD_PASSWORD))
        onView(isRoot()).perform(closeSoftKeyboard())

        onView(withId(R.id.btn_login)).perform(click())

        onView(withId(R.id.progressBar)).check(matches(isDisplayed()))
        Thread.sleep(1600)

        // Verificar el Toast de error
        onView(withText("Email o contraseña incorrectos"))
            .inRoot(withDecorView(not(`is`(decorView))))
            .check(matches(isDisplayed()))

        // Verificar que el estado de carga se resetea
        onView(withId(R.id.progressBar)).check(matches(not(isDisplayed())))
        onView(withId(R.id.login_content_container)).check(matches(isDisplayed()))
    }
}