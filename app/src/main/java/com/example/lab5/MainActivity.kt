package com.example.lab5

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.lab5.data.database.AppDatabase
import com.example.lab5.data.datastore.PreferencesManager
import com.example.lab5.data.entity.AirportEntity
import com.example.lab5.data.entity.FavoriteEntity
import com.example.lab5.data.repository.FlightRepository
import com.example.lab5.databinding.ActivityMainBinding
import com.example.lab5.domain.model.Flight
import com.example.lab5.ui.AirportAdapter
import com.example.lab5.ui.FlightAdapter
import com.example.lab5.ui.viewmodel.MainViewModel
import com.example.lab5.ui.viewmodel.MainViewModelFactory
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private lateinit var b: ActivityMainBinding
    private lateinit var airportAdapter: AirportAdapter
    private lateinit var flightAdapter: FlightAdapter

    private val vm: MainViewModel by viewModels {
        MainViewModelFactory(
            FlightRepository(
                AppDatabase.getDatabase(this).airportDao(),
                AppDatabase.getDatabase(this).favoriteDao()
            ),
            PreferencesManager(this)
        )
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        b = ActivityMainBinding.inflate(layoutInflater)
        setContentView(b.root)

        airportAdapter = AirportAdapter {
            vm.select(it)
        }

        flightAdapter = FlightAdapter(
            { dep, dest -> vm.toggleFavorite(dep, dest) },
            emptyList()
        )

        b.recyclerView.layoutManager = LinearLayoutManager(this)

        b.searchEditText.setText(vm.getQuery())

        b.searchEditText.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                vm.onQuery(s.toString())
            }

            override fun afterTextChanged(s: Editable?) {}
        })

        b.btnAll.setOnClickListener {
            vm.showAll()
        }

        lifecycleScope.launch {
            combine(
                vm.airports,
                vm.favorites,
                vm.flights,
                vm.suggestions,
                vm.mode
            ) { airports, favs, flights, suggestions, mode ->
                UiData(airports, favs, flights, suggestions, mode)
            }.collect { data ->

                when (data.mode) {

                    MainViewModel.Mode.FLIGHTS -> {
                        b.recyclerView.adapter = flightAdapter
                        flightAdapter.submitList(data.flights, data.favs)
                        b.tvEmpty.visibility =
                            if (data.flights.isEmpty()) View.VISIBLE else View.GONE
                    }

                    MainViewModel.Mode.SEARCH -> {
                        b.recyclerView.adapter = airportAdapter
                        airportAdapter.submitList(data.suggestions)
                        b.tvEmpty.visibility =
                            if (data.suggestions.isEmpty()) View.VISIBLE else View.GONE
                    }

                    MainViewModel.Mode.FAVORITES -> {
                        val favFlights = data.favs.mapNotNull { fav ->
                            val dep = data.airports.find { it.iata_code == fav.departure_code }
                            val arr = data.airports.find { it.iata_code == fav.destination_code }
                            if (dep != null && arr != null) Flight("FL-${dep.iata_code}-${arr.iata_code}", dep, arr) else null
                        }

                        b.recyclerView.adapter = flightAdapter
                        flightAdapter.submitList(favFlights, data.favs)
                        b.tvEmpty.visibility =
                            if (favFlights.isEmpty()) View.VISIBLE else View.GONE
                    }

                    MainViewModel.Mode.ALL -> {
                        b.recyclerView.adapter = airportAdapter
                        airportAdapter.submitList(data.airports)
                        b.tvEmpty.visibility =
                            if (data.airports.isEmpty()) View.VISIBLE else View.GONE
                    }
                }
            }
        }
    }
}

data class UiData(
    val airports: List<AirportEntity>,
    val favs: List<FavoriteEntity>,
    val flights: List<Flight>,
    val suggestions: List<AirportEntity>,
    val mode: MainViewModel.Mode
)