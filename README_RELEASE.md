# Release Notes

## Version

The first Play Store version is configured in `app/build.gradle.kts`:

```kotlin
versionCode = 1
versionName = "1.0"
```

Increase `versionCode` for every upload to Play Console.

## Signing

Create a release keystore locally and keep it outside git:

```powershell
keytool -genkeypair -v -keystore release-keystore.jks -alias release -keyalg RSA -keysize 2048 -validity 10000
```

Copy `keystore.properties.example` to `keystore.properties` and fill in the real values.

## Build

Build the release Android App Bundle:

```powershell
.\gradlew.bat :app:bundleRelease
```

The bundle is created at:

```text
app/build/outputs/bundle/release/app-release.aab
```

If `keystore.properties` is missing, Gradle can still build release variants locally, but the Play Store upload must be signed with a real release key.

## Store Listing Checklist

- App name: `חופשות חכמות`
- App icon: `store-assets/play-store-icon-512.png`
- Feature graphic: create a 1024x500 PNG for Play Console.
- Screenshots: capture the main list and calendar screen.
- Listing text: `store-assets/listing-he.md`
- Privacy policy: use `privacy_policy_he.md` as a starting point if the app continues to collect no user data.
