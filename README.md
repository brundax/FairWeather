# FairWeather

Application météo Android native (Kotlin + Jetpack Compose) au style inspiré de
Fairphone : interface épurée, tons vert profond sur fond sable, grandes
typographies légères et cartes très arrondies.

## Fonctionnalités

- Météo actuelle : température, ressenti, humidité, vent, précipitations
- Prévisions horaires (24 h) et sur 7 jours
- Recherche de ville (géocodage Open-Meteo, résultats en français)
- Icônes météo dessinées en Compose (soleil, lune, nuages, pluie, neige, orage…)
- Données fournies par [Open-Meteo](https://open-meteo.com/) — API gratuite, sans clé

## Style Fairphone

- Palette : vert Fairphone (`#1B4332` → `#95D5B2`) sur fond sable `#F4F6F1`
- Material 3, thème clair uniquement, coins à 20–28 dp
- Typographie : grands chiffres fins pour la température

## Compilation

Ouvrir le dossier dans Android Studio (qui générera le Gradle wrapper), ou en
ligne de commande :

```bash
./gradlew assembleDebug
```

Nécessite le JDK 17 et le SDK Android 35.
