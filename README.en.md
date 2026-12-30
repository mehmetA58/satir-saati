# Satır Saati

[Turkish](README.md) · [Book sources](Kaynaklar.md) · [Minute schedule](Dakikalar.csv)

![Animated preview of the reading and pixel clock faces](docs/satir-saati.gif)

Turn a landscape Android phone into a desk clock. When a passage mentions the current minute, the clock highlights the time in a Turkish book excerpt. Between passages it shows a moving pixel skyline, local date, time and weather.

- 94 excerpts from 41 Turkish books cover 137 minutes of the day.
- The remaining 1,303 minutes use the 128 × 60 pixel display.
- Tap **Konum** to search for a place, choose a preset, or request a one-time approximate location. Location access is optional.
- Twelve regions have custom artwork. Outside those regions, coordinates determine a stylized cityscape. The clock always uses the phone’s time zone.
- The app interface and excerpts are in Turkish. Tap to change brightness or theme. Long-press to cycle through excerpts for the current minute.

![The twelve hand-drawn locations](docs/sehirler.png)

## Build

Use JDK 17, Android SDK Platform 33, Build Tools 35.0.1, Bash, OpenSSL and zip. Set `ANDROID_HOME` to your SDK directory. Run `bash test.sh` for the JVM tests or `bash build.sh` for a signed APK at `out/SatirSaati.apk`. The first build generates a local signing key under `~/.satir-saati/`. Keep this key for updates.

## Data

Weather by [Open-Meteo](https://open-meteo.com/), geocoding data by [GeoNames](https://www.geonames.org/). Search queries and rounded weather coordinates go to Open-Meteo. There is no background location tracking. Time and reading mode work offline. Preview temperatures are illustrative. Excerpts are credited to their respective authors.
