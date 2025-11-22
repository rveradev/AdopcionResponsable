package cl.unab.adopcionresponsable.ui.home

import android.net.Uri
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import cl.unab.adopcionresponsable.R
import cl.unab.adopcionresponsable.data.db.entity.Mascota
import cl.unab.adopcionresponsable.databinding.ItemMascotaBinding

class MascotaAdapter(
    private val items: MutableList<Mascota> = mutableListOf(),
    private val onMascotaClicked: (Mascota) -> Unit
) : RecyclerView.Adapter<MascotaAdapter.VH>() {

    class VH(val binding: ItemMascotaBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val binding = ItemMascotaBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return VH(binding)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val mascota = items[position]

        holder.binding.tvNombreMascota.text = mascota.nombre
        holder.binding.tvRazaMascota.text = mascota.raza
        holder.binding.tvComunaMascota.text = mascota.comuna

        if (mascota.ruta_imagen.isNotBlank()){
            try {
                holder.binding.ivImagenMascota.setImageURI((Uri.parse(mascota.ruta_imagen)))
            } catch (e: Exception) {
                holder.binding.ivImagenMascota.setImageResource(R.drawable.ic_camera)
            }

            holder.binding.root.setOnClickListener {
                onMascotaClicked(mascota)
            }
        }
    }

    override fun getItemCount(): Int = items.size

    fun submitList(newList: List<Mascota>) {
        items.clear()
        items.addAll(newList)
        notifyDataSetChanged()
    }
}