package com.example.aplicacionclimamovil

import android.os.Bundle
import android.widget.TextView
import androidx.activity.ComponentActivity
import androidx.lifecycle.lifecycleScope
import com.example.aplicacionclimamovil.databinding.ActivityMainBinding
import kotlinx.coroutines.flow.collectLatest
import coil.load
import android.graphics.Color
import androidx.activity.viewModels
import java.text.SimpleDateFormat
import java.util.*
import android.Manifest
import android.content.pm.PackageManager
import android.content.Intent
import android.location.Location
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.example.aplicacionclimamovil.LoginActivity

class MainActivity : ComponentActivity() {

    private lateinit var binding: ActivityMainBinding
    private val viewModel: WeatherViewModel by viewModels()
    private lateinit var fusedLocationClient: FusedLocationProviderClient

    // Launcher para pedir permisos de ubicación
    private val locationPermissionRequest = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        when {
            permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true -> {
                getCurrentLocationAndFetchWeather()
            }
            permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true -> {
                getCurrentLocationAndFetchWeather()
            }
            else -> {
                Toast.makeText(
                    this,
                    "Permiso de ubicación denegado. Busca una ciudad manualmente.",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }

    private fun formatLocalTime(timestamp: Long, timezoneOffset: Int): String {
        val localTime = (timestamp + timezoneOffset) * 1000L
        val sdf = SimpleDateFormat("HH:mm - EEEE, d MMM", Locale("es", "ES"))
        sdf.timeZone = TimeZone.getTimeZone("UTC")
        return sdf.format(Date(localTime))
    }

    private fun getTimeEmoji(currentTime: Long, sunrise: Long, sunset: Long): String {
        return when {
            currentTime < sunrise -> "🌙"
            currentTime in sunrise..(sunrise + 3600) -> "🌅"
            currentTime in (sunset - 3600)..sunset -> "🌆"
            currentTime > sunset -> "🌙"
            else -> "☀️"
        }
    }

    private fun checkLocationPermissionAndFetch() {
        when {
            ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED -> {
                getCurrentLocationAndFetchWeather()
            }
            else -> {
                locationPermissionRequest.launch(
                    arrayOf(
                        Manifest.permission.ACCESS_FINE_LOCATION,
                        Manifest.permission.ACCESS_COARSE_LOCATION
                    )
                )
            }
        }
    }

    private fun getCurrentLocationAndFetchWeather() {
        if (ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED
        ) {
            fusedLocationClient.getCurrentLocation(
                Priority.PRIORITY_HIGH_ACCURACY,
                null
            ).addOnSuccessListener { location: Location? ->
                location?.let {
                    viewModel.fetchWeatherByCoordinates(it.latitude, it.longitude)
                    binding.cityInput.hint = "📍 Ubicación actual detectada"
                } ?: run {
                    Toast.makeText(
                        this,
                        "No se pudo obtener la ubicación. Intenta buscar manualmente.",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }.addOnFailureListener {
                Toast.makeText(
                    this,
                    "Error al obtener ubicación: ${it.message}",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    private fun updateWeatherEffect(weatherDescription: String, iconCode: String, currentTime: Long, sunrise: Long, sunset: Long) {
        val effectView = binding.root.findViewById<WeatherEffectView>(R.id.weatherEffectView)
        val isNight = currentTime < sunrise || currentTime > sunset

        // Convertir a minúsculas para mejor comparación
        val desc = weatherDescription.lowercase()

        val effect = when {
            // TORMENTAS - cualquier mención de tormenta, trueno o rayo
            desc.contains("thunderstorm") || desc.contains("tormenta") || desc.contains("lluvia de gran intensidad") ||
                    desc.contains("trueno") || desc.contains("thunder") ||
                    desc.contains("lightning") || desc.contains("rayo") -> {
                WeatherEffectView.EffectType.THUNDERSTORM
            }

            // LLUVIA - todas las variaciones de lluvia
            desc.contains("rain") || desc.contains("lluvia") ||
                    desc.contains("drizzle") || desc.contains("llovizna") ||
                    desc.contains("shower") || desc.contains("chubasco") ||
                    desc.contains("rainy") || desc.contains("lluvioso") ||
                    desc.contains("light rain") || desc.contains("moderate rain") ||
                    desc.contains("heavy rain") || desc.contains("lluvia ligera") ||
                    desc.contains("lluvia moderada") || desc.contains("lluvia intensa") -> {
                WeatherEffectView.EffectType.RAIN
            }

            // NIEVE - todas las variaciones de nieve
            desc.contains("snow") || desc.contains("nieve") ||
                    desc.contains("sleet") || desc.contains("aguanieve") ||
                    desc.contains("flurries") || desc.contains("nevada") ||
                    desc.contains("light snow") || desc.contains("heavy snow") ||
                    desc.contains("nevada ligera") || desc.contains("nevada intensa") ||
                    desc.contains("nevando") || desc.contains("snowing") -> {
                WeatherEffectView.EffectType.SNOW
            }

            // NIEBLA - todas las variaciones de niebla
            desc.contains("mist") || desc.contains("niebla") ||
                    desc.contains("fog") || desc.contains("bruma") ||
                    desc.contains("haze") || desc.contains("neblina") ||
                    desc.contains("foggy") || desc.contains("misty") ||
                    desc.contains("nubosidad") -> {
                WeatherEffectView.EffectType.MIST
            }

            // NUBES - todas las variaciones de nublado
            desc.contains("cloud") || desc.contains("nube") ||
                    desc.contains("overcast") || desc.contains("nublado") ||
                    desc.contains("nuboso") || desc.contains("cloudy") ||
                    desc.contains("parcialmente nublado") || desc.contains("partly cloudy") ||
                    desc.contains("algo de nubes") || desc.contains("few clouds") ||
                    desc.contains("scattered clouds") || desc.contains("nubes dispersas") ||
                    desc.contains("broken clouds") || desc.contains("muy nuboso") -> {
                WeatherEffectView.EffectType.CLOUDS
            }

            // DESPEJADO - todas las variaciones de cielo claro
            desc.contains("clear") || desc.contains("despejado") ||
                    desc.contains("sunny") || desc.contains("soleado") ||
                    desc.contains("cielo claro") || desc.contains("clear sky") ||
                    desc.contains("sun") || desc.contains("sol") ||
                    desc.contains("bright") || desc.contains("brillante") -> {
                if (isNight) WeatherEffectView.EffectType.NIGHT_CLEAR
                else WeatherEffectView.EffectType.SUNNY
            }

            else -> WeatherEffectView.EffectType.NONE
        }

        effectView.setEffect(effect)
        updateBackgroundGradient(weatherDescription, isNight)
    }
    private fun logout() {
        val prefs = getSharedPreferences("WeatherAppPrefs", MODE_PRIVATE)
        prefs.edit().apply {
            putBoolean("isLoggedIn", false)
            remove("username")
            remove("loginTime")
            apply()
        }

        // Volver a login
        val intent = Intent(this, LoginActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)

        // Animación opcional
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
    }
    private fun updateBackgroundGradient(weatherDescription: String, isNight: Boolean) {
        val topColor: Int
        val bottomColor: Int
        val desc = weatherDescription.lowercase()

        if (isNight) {
            when {
                // Lluvia/Tormenta nocturna
                desc.contains("rain") || desc.contains("lluvia") ||
                        desc.contains("storm") || desc.contains("tormenta") -> {
                    topColor = Color.parseColor("#1B2735")
                    bottomColor = Color.parseColor("#090A0F")
                }
                // Nieve nocturna
                desc.contains("snow") || desc.contains("nieve") -> {
                    topColor = Color.parseColor("#2C3E50")
                    bottomColor = Color.parseColor("#3F5164")
                }
                // Despejado nocturno
                desc.contains("clear") || desc.contains("despejado") -> {
                    topColor = Color.parseColor("#0F2027")
                    bottomColor = Color.parseColor("#203A43")
                }
                // Nubes/Niebla nocturna
                desc.contains("cloud") || desc.contains("nube") ||
                        desc.contains("mist") || desc.contains("niebla") -> {
                    topColor = Color.parseColor("#232526")
                    bottomColor = Color.parseColor("#414345")
                }
                else -> {
                    topColor = Color.parseColor("#2C3E50")
                    bottomColor = Color.parseColor("#4CA1AF")
                }
            }
        } else {
            when {
                // Tormenta diurna
                desc.contains("thunder") || desc.contains("tormenta") ||
                        desc.contains("storm") -> {
                    topColor = Color.parseColor("#2C3E50")
                    bottomColor = Color.parseColor("#4A5F7F")
                }
                // Lluvia diurna
                desc.contains("rain") || desc.contains("lluvia") ||
                        desc.contains("drizzle") || desc.contains("llovizna") -> {
                    topColor = Color.parseColor("#536976")
                    bottomColor = Color.parseColor("#798EA4")
                }
                // Nieve diurnaa
                desc.contains("snow") || desc.contains("nieve") -> {
                    topColor = Color.parseColor("#E0E8F0")
                    bottomColor = Color.parseColor("#FFFFFF")
                }
                // Niebla diurna
                desc.contains("mist") || desc.contains("niebla") ||
                        desc.contains("fog") || desc.contains("haze") -> {
                    topColor = Color.parseColor("#B0BEC5")
                    bottomColor = Color.parseColor("#CFD8DC")
                }
                // Nubes diurnas
                desc.contains("cloud") || desc.contains("nube") ||
                        desc.contains("nublado") || desc.contains("nuboso") -> {
                    topColor = Color.parseColor("#7B8FA3")
                    bottomColor = Color.parseColor("#A8B8C8")
                }
                // Despejado/Soleado
                desc.contains("clear") || desc.contains("despejado") ||
                        desc.contains("sunny") || desc.contains("sol") -> {
                    topColor = Color.parseColor("#56CCF2")
                    bottomColor = Color.parseColor("#2F80ED")
                }
                else -> {
                    topColor = Color.parseColor("#87CEEB")
                    bottomColor = Color.parseColor("#4A90E2")
                }
            }
        }

        val gradientDrawable = android.graphics.drawable.GradientDrawable(
            android.graphics.drawable.GradientDrawable.Orientation.TOP_BOTTOM,
            intArrayOf(topColor, bottomColor)
        )
        binding.root.background = gradientDrawable
    }

    override fun onPause() {
        super.onPause()
        binding.root.findViewById<WeatherEffectView>(R.id.weatherEffectView)?.stopEffect()
    }
    private fun showLoading() {
        binding.resultCard.visibility = android.view.View.GONE
        binding.errorText.visibility = android.view.View.GONE
    }
    override fun onResume() {
        super.onResume()
        val description = binding.description.text.toString()
        if (description.isNotEmpty() && description.contains("Clima:")) {
            val cleanDescription = description.replace("Clima: ", "")
            val iconCode = binding.weatherIcon.tag as? String ?: "01d"

            val timeData = binding.localTime.tag as? String
            if (timeData != null) {
                val parts = timeData.split(",")
                if (parts.size == 3) {
                    val dt = parts[0].toLongOrNull() ?: 0L
                    val sunrise = parts[1].toLongOrNull() ?: 0L
                    val sunset = parts[2].toLongOrNull() ?: 0L
                    updateWeatherEffect(cleanDescription, iconCode, dt, sunrise, sunset)
                }
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Inicializar cliente de ubicación
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this)

        // Obtener ubicación automáticamente al iniciar
        checkLocationPermissionAndFetch()

        binding.searchButton.setOnClickListener {
            val city = binding.cityInput.text.toString().trim()
            if (city.isNotEmpty()) {
                viewModel.fetchWeather(city)
            } else {
                Toast.makeText(this, "Ingresa una ciudad", Toast.LENGTH_SHORT).show()
            }
        }

        // Botón para recargar ubicación actual
        binding.locationButton.setOnClickListener {
            binding.cityInput.text?.clear()
            checkLocationPermissionAndFetch()
            showLoading()
        }

        lifecycleScope.launchWhenStarted {
            viewModel.weather.collectLatest { weather ->
                weather?.let {
                    binding.resultCard.visibility = android.view.View.VISIBLE
                    binding.errorText.visibility = android.view.View.GONE

                    binding.cityName.text = "${it.name}, ${it.sys.country}"

                    val timeEmoji = getTimeEmoji(it.dt, it.sys.sunrise, it.sys.sunset)
                    val localTime = formatLocalTime(it.dt, it.timezone)
                    binding.localTime.text = "$timeEmoji $localTime"

                    binding.temperature.text = "Temperatura: ${it.main.temp} °C"
                    binding.description.text = "Clima: ${it.weather[0].description}"
                    binding.humidity.text = "Humedad: ${it.main.humidity}%"
                    binding.wind.text = "Viento: ${it.wind.speed} m/s"

                    val iconCode = it.weather[0].icon
                    binding.weatherIcon.load("https://openweathermap.org/img/wn/${iconCode}@2x.png")

                    binding.weatherIcon.tag = iconCode
                    binding.localTime.tag = "${it.dt},${it.sys.sunrise},${it.sys.sunset}"

                    updateWeatherEffect(it.weather[0].description, iconCode, it.dt, it.sys.sunrise, it.sys.sunset)
                    if (intent.getBooleanExtra("fromLoading", false)) {
                        setResult(RESULT_OK)
                        finish()
                    }
                }

            }
        }

        lifecycleScope.launchWhenStarted {
            viewModel.error.collectLatest { msg ->
                msg?.let {
                    binding.resultCard.visibility = android.view.View.GONE
                    binding.errorText.text = it
                    binding.errorText.visibility = android.view.View.VISIBLE
                } ?: run {
                    binding.errorText.visibility = android.view.View.GONE
                }
            }
        }



        // Botón de cerrar sesión
        binding.logoutButton.setOnClickListener {
            logout()
        }


        }


    }



