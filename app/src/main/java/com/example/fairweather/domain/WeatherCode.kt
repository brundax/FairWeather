package com.example.fairweather.domain

enum class WeatherKind {
    Clear, PartlyCloudy, Cloudy, Fog, Drizzle, Rain, Snow, Storm
}

data class WeatherInfo(val kind: WeatherKind, val label: String)

fun weatherInfo(code: Int, isDay: Boolean): WeatherInfo = when (code) {
    0 -> WeatherInfo(WeatherKind.Clear, if (isDay) "Ensoleillé" else "Nuit dégagée")
    1 -> WeatherInfo(WeatherKind.PartlyCloudy, "Plutôt ensoleillé")
    2 -> WeatherInfo(WeatherKind.PartlyCloudy, "Partiellement nuageux")
    3 -> WeatherInfo(WeatherKind.Cloudy, "Nuageux")
    45, 48 -> WeatherInfo(WeatherKind.Fog, "Brouillard")
    51, 53, 55, 56, 57 -> WeatherInfo(WeatherKind.Drizzle, "Bruine")
    61, 63, 65, 66, 67, 80, 81, 82 -> WeatherInfo(WeatherKind.Rain, "Pluie")
    71, 73, 75, 77, 85, 86 -> WeatherInfo(WeatherKind.Snow, "Neige")
    95, 96, 99 -> WeatherInfo(WeatherKind.Storm, "Orage")
    else -> WeatherInfo(WeatherKind.Cloudy, "Variable")
}
