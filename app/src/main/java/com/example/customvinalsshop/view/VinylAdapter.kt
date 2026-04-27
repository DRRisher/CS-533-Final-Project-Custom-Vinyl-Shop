package com.example.customvinalsshop.view

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.customvinalsshop.R
import com.example.customvinalsshop.model.Vinyl

class VinylAdapter(
    private var vinyls: List<Vinyl>,
    private val onClick: (Vinyl) -> Unit
) : RecyclerView.Adapter<VinylAdapter.VinylViewHolder>() {

    class VinylViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val title: TextView = view.findViewById(R.id.vinylTitle)
        val artist: TextView = view.findViewById(R.id.vinylArtist)
        val price: TextView = view.findViewById(R.id.vinylPrice)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VinylViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_vinyl, parent, false)
        return VinylViewHolder(view)
    }

    override fun onBindViewHolder(holder: VinylViewHolder, position: Int) {
        val vinyl = vinyls[position]
        holder.title.text = vinyl.title
        holder.artist.text = vinyl.artist
        holder.price.text = "$${String.format("%.2f", vinyl.price)}"
        
        holder.itemView.setOnClickListener {
            onClick(vinyl)
        }
    }

    override fun getItemCount() = vinyls.size

    fun updateData(newVinyls: List<Vinyl>) {
        this.vinyls = newVinyls
        notifyDataSetChanged()
    }
}
