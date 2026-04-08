package com.example.lab5.ui

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.lab5.data.entity.AirportEntity
import com.example.lab5.databinding.ItemAirportBinding

class AirportAdapter(
    private val onClick: (AirportEntity) -> Unit
) : RecyclerView.Adapter<AirportAdapter.VH>() {

    private var items = listOf<AirportEntity>()

    fun submitList(list: List<AirportEntity>) {
        items = list
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        return VH(ItemAirportBinding.inflate(LayoutInflater.from(parent.context), parent, false))
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        holder.bind(items[position])
    }

    override fun getItemCount() = items.size

    inner class VH(private val b: ItemAirportBinding) : RecyclerView.ViewHolder(b.root) {
        fun bind(item: AirportEntity) {
            b.tvCode.text = item.iata_code
            b.tvName.text = item.name
            b.root.setOnClickListener { onClick(item) }
        }
    }
}