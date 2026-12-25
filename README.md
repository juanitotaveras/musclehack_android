# Musclehack Android app

Workout app which you can download
on [Google Play](https://play.google.com/store/apps/details?id=com.musclehack.targetedHypertrophyTraining&hl=en_US).

More than 5k downloads, 400+ ratings, 4.9 stars average rating.

I started this app in 2018 and decided to open source the code.

## Running tests

### All unit tests

```
./gradlew test
```

### All integration tests

Ensure that a real device is connected via ADB before running this command.

```
./gradlew connectedDebugAndroidTest
```

## CI/CD & Google Play Deployment

GitHub Actions automates testing and Google Play releases:

1. **Pull requests to `main`** ([`android-ci.yml`](.github/workflows/android-ci.yml)) run both unit tests (`testDebugUnitTest`) and instrumentation tests (`connectedDebugAndroidTest` on an API 35 `aosp_atd` emulator).
2. **Merges to `main`** run both test suites and, if all secrets below are configured, build a signed release App Bundle (`.aab`) with a monotonically increasing `versionCode` and upload it to Google Play's **`internal`** track.
3. **Production releases** ([`release-production.yml`](.github/workflows/release-production.yml)) trigger when pushing a version tag (e.g. `git tag v3.4.0 && git push origin v3.4.0`) or via manual **Actions → Release to Google Play → Run workflow**. Tag pushes default to a **10% staged rollout** (`userFraction: 0.1`) on `production` and create a GitHub Release.

### Required GitHub Repository Secrets

Configure these under **Settings → Secrets and variables → Actions**:

| Secret | Description |
| :--- | :--- |
| `KEYSTORE_BASE64` | Base64-encoded upload keystore (`base64 -w0 keystore.jks` on Linux or `base64 -i keystore.jks \| tr -d '\n'` on macOS) |
| `KEYSTORE_PASSWORD` | Keystore password |
| `KEY_ALIAS` | Upload key alias |
| `KEY_PASSWORD` | Upload key password |
| `GOOGLE_SERVICES_JSON` | Contents of your real `app/google-services.json` (raw JSON or base64) |
| `PLAY_SERVICE_ACCOUNT_JSON` | Google Cloud service account JSON key invited to Play Console (**Users and permissions**) with release access |

> Optionally configure a **`production`** environment under **Settings → Environments** with required reviewers to add a manual approval gate before production uploads run.

