package com.example.aplicacionclimamovil.Model

data class WeatherResponse(
    val name: String,
    val sys: Sys,
    val main: Main,
    val weather: List<Weather>,
    val wind: Wind,
    val timezone: Int, // Desplazamiento en segundos desde UTC
    val dt: Long // Timestamp actual en la ubicación
)

data class Sys(val country: String, val sunrise: Long, val sunset: Long)
data class Main(val temp: Double, val humidity: Int)
data class Weather(val description: String, val icon: String)
data class Wind(val speed: Double)