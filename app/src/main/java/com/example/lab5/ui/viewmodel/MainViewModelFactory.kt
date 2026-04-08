package com.example.lab5.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.lab5.data.datastore.PreferencesManager
import com.example.lab5.data.repository.FlightRepository

class MainViewModelFactory(
    private val repository: FlightRepository,
    private val preferencesManager: PreferencesManager
) : ViewModelProvider.Factory {

    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return MainViewModel(repository, preferencesManager) as T
    }
}