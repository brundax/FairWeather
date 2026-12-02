package com.example.fairweather.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.fairweather.data.WeatherRepository
import com.example.fairweather.data.remote.GeoResult
import com.example.fairweather.domain.WeatherKind
import com.example.fairweather.domain.weatherInfo
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.roundToInt

data class HourlyUi(
    val hour: String,
    val temp: Int,
    val kind: WeatherKind,
    val precip: Int?
)

data class DailyUi(
    val day: String,
    val kind: WeatherKind,
    val max: Int,
    val min: Int,
    val precip: Int?
)

sealed interface WeatherUiState {
    data object Loading : WeatherUiState

    data class Success(
        val city: String,
        val country: String?,
        val isDay: Boolean,
        val temp: Int,
        val feelsLike: Int,
        val humidity: Int,
        val windKmh: Double,
        val precipMm: Double,
        val kind: WeatherKind,
        val label: String,
        val hours: List<HourlyUi>,
        val days: List<DailyUi>
    ) : WeatherUiState

    data class Error(val message: String) : WeatherUiState
}

class WeatherViewModel(
    private val repository: WeatherRepository = WeatherRepository()
) : ViewModel() {

    private val _state = MutableStateFlow<WeatherUiState>(WeatherUiState.Loading)
    val state: StateFlow<WeatherUiState> = _state.asStateFlow()

    private val _suggestions = MutableStateFlow<List<GeoResult>>(emptyList())
    val suggestions: StateFlow<List<GeoResult>> = _suggestions.asStateFlow()

    private var lastLatitude: Double? = null
    private var lastLongitude: Double? = null
    private var lastName: String = "Paris"
    private var lastCountry: String? = "France"

    init {
        loadCity("Paris", 48.8566, 2.3522, "France")
    }

    fun searchCities(query: String) {
        if (query.trim().length < 2) {
            _suggestions.value = emptyList()
            return
        }
        viewModelScope.launch {
            _suggestions.value = try {
                repository.searchCities(query.trim())
            } catch (e: Exception) {
                emptyList()
            }
        }
    }

    fun selectCity(city: GeoResult) {
        _suggestions.value = emptyList()
        loadCity(city.name, city.latitude, city.longitude, city.country)
    }

    fun reload() {
        val lat = lastLatitude
        val lon = lastLongitude
        if (lat != null && lon != null) {
            loadCity(lastName, lat, lon, lastCountry)
        } else {
            loadCity("Paris", 48.8566, 2.3522, "France")
        }
    }

    private fun loadCity(name: String, latitude: Double, longitude: Double, country: String?) {
        lastName = name
        lastLatitude = latitude
        lastLongitude = longitude
        lastCountry = country
        _state.value = WeatherUiState.Loading
        viewModelScope.launch {
            _state.value = try {
                val forecast = repository.forecast(latitude, longitude)
                val current = forecast.current
                val isDay = current.isDay == 1
                val info = weatherInfo(current.weatherCode, isDay)
                WeatherUiState.Success(
                    city = name,
                    country = country,
                    isDay = isDay,
                    temp = current.temperature2m.roundToInt(),
                    feelsLike = current.apparentTemperature.roundToInt(),
                    humidity = current.relativeHumidity2m,
                    windKmh = current.windSpeed10m,
                    precipMm = current.precipitation,
                    kind = info.kind,
                    label = info.label,
                    hours = forecast.hourly.time.take(24).mapIndexedNotNull { index, time ->
                        val temp = forecast.hourly.temperature2m.getOrNull(index)
                            ?: return@mapIndexedNotNull null
                        HourlyUi(
                            hour = time.substringAfter('T').substringBefore(':') + "h",
                            temp = temp.roundToInt(),
                            kind = weatherInfo(
                                forecast.hourly.weatherCode.getOrNull(index) ?: 0, isDay
                            ).kind,
                            precip = forecast.hourly.precipitationProbability.getOrNull(index)
                        )
                    },
                    days = forecast.daily.time.mapIndexed { index, day ->
                        DailyUi(
                            day = formatDay(day),
                            kind = weatherInfo(
                                forecast.daily.weatherCode.getOrNull(index) ?: 0, true
                            ).kind,
                            max = forecast.daily.temperature2mMax.getOrNull(index)?.roundToInt() ?: 0,
                            min = forecast.daily.temperature2mMin.getOrNull(index)?.roundToInt() ?: 0,
                            precip = forecast.daily.precipitationProbabilityMax.getOrNull(index)
                        )
                    }
                )
            } catch (e: Exception) {
                WeatherUiState.Error(
                    "Impossible de charger la météo. Vérifiez votre connexion."
                )
            }
        }
    }

    private fun formatDay(isoDate: String): String = try {
        LocalDate.parse(isoDate)
            .format(DateTimeFormatter.ofPattern("EEE d MMM", Locale.FRENCH))
            .replaceFirstChar { it.uppercase() }
    } catch (e: Exception) {
        isoDate
    }
}
