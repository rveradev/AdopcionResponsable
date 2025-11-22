package cl.unab.adopcionresponsable.ui.pet.form

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.MediaStore
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import cl.unab.adopcionresponsable.R
import cl.unab.adopcionresponsable.databinding.FragmentFotosMascotaBinding
import cl.unab.adopcionresponsable.ui.pet.MascotaViewModel

class FotosMascotaFragment : Fragment() {

    private var _binding: FragmentFotosMascotaBinding? = null
    private val binding get() = _binding!!

    private val mascotaViewModel: MascotaViewModel by activityViewModels()

    private var selectedImageUri: Uri? = null
    private val imagePickerLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val data: Intent? = result.data
            val imageUri: Uri? = data?.data

            if (imageUri != null) {
                val flags = Intent.FLAG_GRANT_READ_URI_PERMISSION
                context?.contentResolver?.takePersistableUriPermission(imageUri, flags)

                selectedImageUri = imageUri

                binding.imagePreview.setImageURI(imageUri)
                val uriString = imageUri.toString()
                binding.tvRutaImagen.text = uriString
            }
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        _binding = FragmentFotosMascotaBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.btnSeleccionarFoto.setOnClickListener {
            openImagePicker()
        }

        cargarDatosExistentes()
    }

    private fun openImagePicker() {
        val flags = Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION

        val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
            addCategory(Intent.CATEGORY_OPENABLE)
            type = "image/*"
            this.flags = flags
        }

        val chooser = Intent.createChooser(intent, "Selecciona una foto de la mascota con:")
        imagePickerLauncher.launch(chooser)
    }

    private fun cargarDatosExistentes() {
        mascotaViewModel.mascotaData.value.let {
            val ruta = it.ruta_imagen
            if (!ruta.isNullOrBlank()) {
                binding.tvRutaImagen.text = ruta
                try {
                    binding.imagePreview.setImageURI(Uri.parse(ruta))
                } catch (e: Exception) {
                    e.printStackTrace()
                    binding.imagePreview.setImageResource(R.drawable.ic_camera)
                }
            } else {
                binding.tvRutaImagen.text = ""
                binding.imagePreview.setImageResource(R.drawable.ic_camera)
            }
        }
    }

    fun guardarDatosFotos() {
        val ruta = binding.tvRutaImagen.text.toString()
        mascotaViewModel.actualizarRutaImagen(
            ruta = ruta
        )
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}