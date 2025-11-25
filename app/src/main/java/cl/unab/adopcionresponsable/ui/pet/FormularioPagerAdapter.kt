package cl.unab.adopcionresponsable.ui.pet

import androidx.fragment.app.Fragment
import androidx.viewpager2.adapter.FragmentStateAdapter
import cl.unab.adopcionresponsable.ui.pet.form.ConfirmacionMascotaFragment
import cl.unab.adopcionresponsable.ui.pet.form.DatosBasicosMascotaFragment
import cl.unab.adopcionresponsable.ui.pet.form.DatosClinicosMascotaFragment
import cl.unab.adopcionresponsable.ui.pet.form.FotosMascotaFragment
import cl.unab.adopcionresponsable.ui.pet.form.IdentificacionLegalMascotaFragment

class FormularioPagerAdapter(
    fragment: Fragment
) : FragmentStateAdapter(fragment) {

    private val fragmentCache = arrayOfNulls<Fragment>(5)
    override fun getItemCount(): Int = 5

    override fun createFragment(position: Int): Fragment {
        val fragment = when (position) {
            0 -> DatosBasicosMascotaFragment()
            1 -> DatosClinicosMascotaFragment()
            2 -> IdentificacionLegalMascotaFragment()
            3 -> FotosMascotaFragment()
            4 -> ConfirmacionMascotaFragment()
            else -> throw IllegalArgumentException("Posición no valida.")
        }

        fragmentCache[position] = fragment
        return fragment
    }

    fun getFragmentAt(position: Int): Fragment? {
        return fragmentCache[position]
    }
}