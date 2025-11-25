package cl.unab.adopcionresponsable.ui.profile.pets

import android.net.Uri
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import cl.unab.adopcionresponsable.R
import cl.unab.adopcionresponsable.data.db.entity.Mascota
import cl.unab.adopcionresponsable.databinding.ItemMascotaAdopcionBinding

class MascotasAdopcionAdapter(
    private val items: MutableList<Mascota> = mutableListOf(),
    private val onDeleteClicked: (Mascota) -> Unit
) : RecyclerView.Adapter<MascotasAdopcionAdapter.VH>() {


    class VH(val binding: ItemMascotaAdopcionBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val binding = ItemMascotaAdopcionBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return VH(binding)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val currentItem = items[position]

        holder.binding.apply {
            tvNombreMascota.text = currentItem.nombre
            tvEstado.text = "${currentItem.especie} | ${currentItem.tamanio}"

            if (currentItem.ruta_imagen.isNotEmpty()) {
                try {
                    imgMascota.setImageURI(Uri.parse(currentItem.ruta_imagen))
                } catch (e: Exception) {
                    imgMascota.setImageResource(R.drawable.ic_camera)
                }
            } else {
                imgMascota.setImageResource(R.drawable.ic_camera)
            }

            btnDelete.setOnClickListener {
                onDeleteClicked(currentItem)
            }
        }
    }

    override fun getItemCount() = items.size

    fun submitList(newList: List<Mascota>) {
        items.clear()
        items.addAll(newList)
        notifyDataSetChanged()
    }
}