# Holiday Bridges

Android app for finding Israeli holidays that connect well with weekends, so you can plan trips while spending fewer vacation days.

The app UI is Hebrew-only and focused on the next two years.

## What It Does

`חופשות חכמות` shows upcoming Israeli non-working holidays that are close to weekends. Each row shows the holiday name and the number of consecutive days in the opportunity.

The app supports these calculation options:

- Count `חול המועד`, enabled by default.
- Count a 1-day bridge between a holiday and weekend, enabled by default.
- Count a 2-day bridge between a holiday and weekend, disabled by default.

Opening a holiday shows a calendar view with a color legend for:

- Holidays
- Holiday evenings
- Chol Hamoed
- Weekends
- Bridge days

## Holiday Rules

Holiday calculation lives in the standalone `holiday-core` module so it can be tested and run outside Android.

The calculator uses [KosherJava Zmanim](https://github.com/KosherJava/zmanim) and is configured for Israel:

- Israeli holiday rules are enabled.
- Modern Israeli holidays are enabled.
- Only non-working holidays are counted as holidays.
- Holiday evening is counted as the previous day.
- `חול המועד פסח` and `חול המועד סוכות` are included only when the Chol Hamoed option is enabled.
- `חנוכה` is not counted because it is not a non-working holiday.

## Tech Stack

- Kotlin
- Android / Jetpack Compose
- Gradle Kotlin DSL
- KosherJava Zmanim
- JUnit/Kotlin tests in `holiday-core`

## Project Structure

```text
.
├── app/                    # Android Compose application
├── holiday-core/           # Holiday calculation logic and console runner
├── store-assets/           # Play Store icon and listing draft
├── README_RELEASE.md       # Play Store release notes/checklist
├── privacy_policy_he.md    # Hebrew privacy policy draft
└── keystore.properties.example
```

## Build

Debug APK:

```powershell
.\gradlew.bat :app:assembleDebug
```

Release Android App Bundle:

```powershell
.\gradlew.bat :app:bundleRelease
```

Release output:

```text
app/build/outputs/bundle/release/app-release.aab
```

## Run The Console Calculator

Print holiday opportunities for the current year:

```powershell
.\gradlew.bat :holiday-core:printThisYearHolidays
```

This is useful for validating the calculation logic without launching Android.

## Tests

Run the calculator tests:

```powershell
.\gradlew.bat :holiday-core:test
```

The tests cover Sukkot/Chol Hamoed behavior and guard against unrelated options changing `יום העצמאות`.

## Release Notes

Current package/application ID:

```text
com.bernshtam.holidaybridges
```

Current version:

```text
versionCode = 1
versionName = 1.0
```

Release signing is configured through a local `keystore.properties` file. Do not commit real keystores or passwords.

For Play Store details, see `README_RELEASE.md`.

## Store Assets

Included:

- `store-assets/play-store-icon-512.png`
- `store-assets/listing-he.md`
- `privacy_policy_he.md`

Screenshots, feature graphic, Data Safety, content rating, pricing, and target audience are configured in Google Play Console.

## Privacy

The app does not collect, store, or send personal data. Calculations run locally on the device.
