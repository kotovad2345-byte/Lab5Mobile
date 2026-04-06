package com.example.lab5.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.lab5.data.entity.AirportEntity
import com.example.lab5.data.repository.FlightRepository
import com.example.lab5.data.datastore.PreferencesManager
import com.example.lab5.domain.model.Flight
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class MainViewModel(
    private val repository: FlightRepository,
    private val preferencesManager: PreferencesManager
) : ViewModel() {

    enum class Mode {
        ALL, SEARCH, FLIGHTS, FAVORITES
    }

    private val _query = MutableStateFlow("")
    private val _selectedAirport = MutableStateFlow<AirportEntity?>(null)
    private val _mode = MutableStateFlow(Mode.ALL)

    val mode = _mode.asStateFlow()

    val airports =
        repository.getAllAirports()
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(), emptyList())

    val suggestions =
        _query
            .debounce(300)
            .flatMapLatest {
                if (it.isEmpty()) flowOf(emptyList())
                else repository.searchAirports(it)
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(), emptyList())

    val flights =
        _selectedAirport
            .flatMapLatest { airport ->
                if (airport == null) flowOf(emptyList())
                else repository.getFlights(airport.iata_code)
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(), emptyList())

    val favorites =
        repository.getFavorites()
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(), emptyList())

    init {
        viewModelScope.launch {
            val code = preferencesManager.lastQueryFlow.firstOrNull()

            when {
                code == null -> {
                    _mode.value = Mode.ALL
                }

                code.isEmpty() -> {
                    _mode.value = Mode.FAVORITES
                }

                else -> {
                    val airport = repository.getAirportByCode(code)
                    if (airport != null) {
                        _query.value = code
                        _selectedAirport.value = airport
                        _mode.value = Mode.FLIGHTS
                    } else {
                        _mode.value = Mode.FAVORITES
                    }
                }
            }
        }
    }

    fun onQuery(q: String) {
        _query.value = q

        _mode.value = if (q.isEmpty()) {
            viewModelScope.launch {
                preferencesManager.saveQuery("")
            }
            Mode.FAVORITES
        } else {
            Mode.SEARCH
        }

        _selectedAirport.value = null
    }

    fun select(a: AirportEntity) {
        _selectedAirport.value = a
        _mode.value = Mode.FLIGHTS

        viewModelScope.launch {
            preferencesManager.saveQuery(a.iata_code)
        }
    }

    fun showAll() {
        _mode.value = Mode.ALL
    }

    fun toggleFavorite(dep: String, dest: String) {
        viewModelScope.launch {
            repository.toggleFavorite(dep, dest)
        }
    }

    fun getQuery(): String = _query.value
}