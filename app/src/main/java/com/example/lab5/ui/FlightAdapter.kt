package com.example.lab5.ui

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.lab5.data.entity.FavoriteEntity
import com.example.lab5.databinding.ItemFlightBinding
import com.example.lab5.domain.model.Flight

class FlightAdapter(
    private val onClick: (String, String) -> Unit,
    private var favorites: List<FavoriteEntity>
) : RecyclerView.Adapter<FlightAdapter.VH>() {

    private var items = listOf<Flight>()

    fun submitList(
        list: List<Flight>,
        favs: List<FavoriteEntity>
    ) {
        items = list
        favorites = favs
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        return VH(ItemFlightBinding.inflate(LayoutInflater.from(parent.context), parent, false))
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        holder.bind(items[position])
    }

    override fun getItemCount() = items.size

    inner class VH(private val b: ItemFlightBinding) : RecyclerView.ViewHolder(b.root) {
        fun bind(item: Flight) {

            val dep = item.departure
            val arr = item.arrival

            b.tvDeparture.text = dep.iata_code
            b.tvFlightId.text = item.id
            b.tvArrival.text = "${arr.iata_code} - ${arr.name}"

            val isFav = favorites.any {
                it.departure_code == dep.iata_code &&
                        it.destination_code == arr.iata_code
            }

            b.ivFavorite.setImageResource(
                if (isFav)
                    android.R.drawable.btn_star_big_on
                else
                    android.R.drawable.btn_star_big_off
            )

            b.ivFavorite.setOnClickListener {
                onClick(dep.iata_code, arr.iata_code)
            }
        }
    }
}