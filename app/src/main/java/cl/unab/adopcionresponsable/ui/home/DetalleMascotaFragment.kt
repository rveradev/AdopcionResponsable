package cl.unab.adopcionresponsable.ui.home

import android.net.Uri
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import cl.unab.adopcionresponsable.R
import cl.unab.adopcionresponsable.data.db.entity.Mascota
import cl.unab.adopcionresponsable.databinding.FragmentDetalleMascotaBinding
import cl.unab.adopcionresponsable.utils.calcularEdadDesdeFecha

class DetalleMascotaFragment : Fragment() {

    private var _binding: FragmentDetalleMascotaBinding? = null
    private val binding get() = _binding!!

    private val args: DetalleMascotaFragmentArgs by navArgs()
    private lateinit var mascotaActual: Mascota

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        _binding = FragmentDetalleMascotaBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        mascotaActual = args.mascota
        cargarMascota(mascotaActual)

        setupListener()
    }

    private fun setupListener() {
        binding.toolbarDetalle.setNavigationOnClickListener {
            findNavController().popBackStack()
        }

        binding.btnSolicitarVisita.setOnClickListener {
        }
    }

    private fun cargarMascota(mascota: Mascota) {
        binding.apply {
            tvNombre.text = mascota.nombre
            tvComuna.text = "${mascota.comuna}, ${mascota.region}"
            tvEdad.text = mascota.fecha_nacimiento.calcularEdadDesdeFecha()

            val iconSexo = if (mascota.sexo.equals("Macho", ignoreCase = true)) {
                R.drawable.ic_male
            } else {
                R.drawable.ic_female
            }
            imgSexo.setImageResource(iconSexo)

            if (mascota.ruta_imagen.isNotEmpty()) {
                try {
                    imgMascota.setImageURI(Uri.parse(mascota.ruta_imagen))
                } catch (e: Exception) {
                    imgMascota.setImageResource(R.drawable.ic_camera)
                }
            } else {
                imgMascota.setImageResource(R.drawable.ic_camera)
            }

            tvDescripcion.text = mascota.descripcion
            tvRequerimientos.text = mascota.requerimientos_especificos

            tvColor.text = mascota.color
            tvTamanio.text = mascota.tamanio
            tvRaza.text = mascota.raza
            tvEstadoSalud.text = mascota.estado_salud

            chipVacunado.visibility = if (mascota.vacunado) View.VISIBLE else View.GONE
            chipEsterilizado.visibility = if (mascota.esterilizado) View.VISIBLE else View.GONE

            chipMicrochip.visibility = if (mascota.microchip.isNotBlank()) View.VISIBLE else View.GONE
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

}