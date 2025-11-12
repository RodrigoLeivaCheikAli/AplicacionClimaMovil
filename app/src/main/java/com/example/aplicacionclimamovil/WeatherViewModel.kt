package com.example.aplicacionclimamovil

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.aplicacionclimamovil.Model.WeatherResponse
import com.example.aplicacionclimamovil.WeatherApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class WeatherViewModel : ViewModel() {

    private val api = Retrofit.Builder()
        .baseUrl("https://api.openweathermap.org/data/2.5/")
        .addConverterFactory(GsonConverterFactory.create())
        .build()
        .create(WeatherApi::class.java)

    private val _weather = MutableStateFlow<WeatherResponse?>(null)
    val weather = _weather.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error = _error.asStateFlow()

    private val apiKey = "9eabe8ab3b4b9acb5c9a471b446aa61e"

    fun fetchWeather(city: String) {
        viewModelScope.launch {
            try {
                _error.value = null
                val result = api.getWeather(city, apiKey)
                _weather.value = result
            } catch (e: Exception) {
                _error.value = "Ciudad no encontrada o error de conexión"
            }
        }
    }

    // NUEVA FUNCIÓN para buscar por coordenadas
    fun fetchWeatherByCoordinates(lat: Double, lon: Double) {
        viewModelScope.launch {
            try {
                _error.value = null
                val result = api.getWeatherByCoordinates(lat, lon, apiKey)
                _weather.value = result
            } catch (e: Exception) {
                _error.value = "Error al obtener ubicación: ${e.message}"
                _weather.value = null
            }
        }
    }
}