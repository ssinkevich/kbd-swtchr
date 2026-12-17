# kbd-swtchr

A small, offline Android app that fixes text typed in the wrong keyboard layout:
`ghbdtn` ⇄ `привет`, `Ghbdtn? rfr ltkf&` ⇄ `Привет, как дела?`.

- Type or paste text and the converted text appears as you type.
- The direction (English → Russian or Russian → English) is detected automatically;
  the swap button overrides it, and the **Auto-detect** chip turns detection back on.
- **Copy** in one tap, with feedback. The clip is marked sensitive, so Android 13+ does not
  preview it. **Share** sends the result to another app.
- Select text in any app and choose **Switch layout** from the selection menu. In editable
  fields, **Replace selection** writes the result back in place.
- Share text to the app from any share sheet.
- Material 3 with dynamic color, light and dark themes, edge-to-edge, and a two-pane layout on
  tablets and in landscape. English and Russian UI.

Supported layouts: US English QWERTY and Russian ЙЦУКЕН (Windows layout). The conversion
handles upper and lower case, punctuation, and digits by physical key position, so
`Dcnhtxf d 10^30` becomes `Встреча в 10:30`. Characters the source layout cannot type,
such as spaces, emoji, or text already in the other script, are left unchanged.

## How the conversion works

Each layout is pure data in
[`KeyboardLayouts.kt`](app/src/main/java/com/ssinkevich/kbdswtchr/layout/KeyboardLayouts.kt):
four rows of characters per Shift level, aligned to the physical keys of an ANSI keyboard.
To convert, the app looks up which key and Shift level produced each character in the source
layout, then takes the character on that key in the target layout.

Auto-detection counts the characters that only one of the two layouts can type (each
script's letters, plus symbols such as `[`, `@` or `№`) and picks the layout with more of
them. If the counts tie, it keeps the previous direction.

### Adding a layout

1. Add a `KeyboardLayout` to `KeyboardLayouts` with its four `KeyRow`s (13, 13, 11 and
   10 keys) and add it to `all`. The constructor rejects wrong row sizes and duplicate characters.
2. Pair it with another layout through `LayoutPair` (the app currently uses `EnglishRussian`).
3. Extend the unit tests in `app/src/test/.../layout/`.

## Building

Requirements: JDK 17 or newer and the Android SDK with platform 36. Android Studio provides
both. Without Android Studio, install the
[command-line tools](https://developer.android.com/studio#command-tools), then point
`ANDROID_HOME` or `local.properties` (`sdk.dir=...`) at the SDK.

```bash
./gradlew assembleDebug        # app/build/outputs/apk/debug/app-debug.apk
./gradlew testDebugUnitTest    # unit and Robolectric UI tests
./gradlew lint                 # Android lint (fails on errors)
adb install app/build/outputs/apk/debug/app-debug.apk
```

Debug builds use the application ID `com.ssinkevich.kbdswtchr.debug`, so they install alongside
release builds (`com.ssinkevich.kbdswtchr`).

## CI

`.github/workflows/ci.yml` runs on every pull request and every push to `main`. It runs lint,
the unit tests, a debug build, and an unsigned R8-minified release build. It also checks that
no APK requests network access. The debug APK is uploaded as the `kbd-swtchr-debug-apk`
artifact on the workflow run.

## Releases

Pushing a tag `vMAJOR.MINOR.PATCH` (optionally `-suffix`, for example `v1.0.0-rc.1`) runs
`.github/workflows/release.yml`:

1. The version name comes from the tag (`1.2.3`), and the version code is
   `MAJOR*1000000 + MINOR*1000 + PATCH`.
2. The workflow runs lint and the tests, then builds the release APK signed with the release
   keystore (APK Signature Scheme v2 and v3) and verifies the signature with `apksigner`.
3. It creates a GitHub Release with auto-generated notes and attaches `kbd-swtchr-1.2.3.apk`
   and `kbd-swtchr-1.2.3.apk.sha256`. Tags with a suffix are marked as pre-releases.

```bash
git tag v0.1.0
git push origin v0.1.0
```

**If the signing secrets are missing**, the workflow does not fail. It builds the release APK
signed with a throwaway debug key and uploads it only as a workflow artifact, named
`kbd-swtchr-<version>-debug-signed.apk`. It publishes **no** GitHub Release, and both the
run's annotations and its summary say why. To publish, add the secrets, delete the tag, and
push it again:

```bash
git push --delete origin v0.1.0 && git push origin v0.1.0
```

### Release signing

Signing material is never stored in the repository. Release builds read it from environment
variables. CI fills those variables from repository secrets.

1. Create an upload keystore once, on your machine. Keep it and its passwords somewhere safe,
   such as a password manager. **If you lose it, you can't ship updates that install over
   existing installs.**

   ```bash
   keytool -genkeypair -v \
     -keystore kbd-swtchr-release.jks -storetype PKCS12 \
     -alias kbd-swtchr -keyalg RSA -keysize 4096 -validity 10000
   ```

   With a PKCS12 keystore, the key password is the same as the keystore password.

2. Add four repository secrets under *Settings → Secrets and variables → Actions → New
   repository secret*, or with the GitHub CLI:

   | Secret              | Value                                    |
   |---------------------|------------------------------------------|
   | `KEYSTORE_BASE64`   | `base64 -w0 kbd-swtchr-release.jks` (macOS: `base64 -i kbd-swtchr-release.jks`) |
   | `KEYSTORE_PASSWORD` | the keystore password                    |
   | `KEY_ALIAS`         | `kbd-swtchr` (the `-alias` above)        |
   | `KEY_PASSWORD`      | the key password (same as the keystore password for PKCS12) |

   ```bash
   base64 -w0 kbd-swtchr-release.jks | gh secret set KEYSTORE_BASE64
   gh secret set KEYSTORE_PASSWORD
   gh secret set KEY_ALIAS --body kbd-swtchr
   gh secret set KEY_PASSWORD
   ```

3. Optional: build a signed release locally.

   ```bash
   export KBD_KEYSTORE_PATH=/path/to/kbd-swtchr-release.jks
   export KBD_KEYSTORE_PASSWORD=... KBD_KEY_ALIAS=kbd-swtchr KBD_KEY_PASSWORD=...
   ./gradlew assembleRelease
   ```

   Without `KBD_KEYSTORE_PATH`, `assembleRelease` produces an unsigned APK. Pass
   `-Pkbd.release.debugSigned=true` to sign it with your debug key for testing.

### Verifying a downloaded APK

```bash
sha256sum -c kbd-swtchr-1.2.3.apk.sha256
apksigner verify --print-certs kbd-swtchr-1.2.3.apk   # compare the certificate SHA-256 digest across releases
```

The release workflow's run summary also prints the certificate's SHA-256 digest.

## Privacy and security

- No network permission. The manifest strips `INTERNET` even if a library declares it, and CI
  checks the built APKs. No analytics and no logging of user text. Release builds also strip
  any `android.util.Log` calls.
- The app writes nothing to storage itself. Text survives rotation and process death only
  through Android's saved instance state, capped at 20,000 characters. Backups and device transfer are disabled
  (`allowBackup=false`, `dataExtractionRules`).
- Copied text is flagged with `ClipDescription.EXTRA_IS_SENSITIVE`.
- Release builds use R8 minification and resource shrinking. The APK omits the dependency
  metadata block.
- Dependency versions are pinned in `gradle/libs.versions.toml`, and the Gradle wrapper is
  pinned by SHA-256 checksum. GitHub Actions are pinned to commit SHAs, and workflows run with
  read-only tokens. Only the release-publishing job can write repository contents, and it never
  sees the signing secrets. Dependabot proposes updates weekly.

### Why compileSdk is 36 and targetSdk 35

`compileSdk` is 36 and `targetSdk` is 35. Raising `compileSdk` only changes which APIs the code
can compile against; raising `targetSdk` changes runtime behavior, so that stays deliberate.
Newer AndroidX releases (core 1.19+, lifecycle 2.11+, Compose BOM 2026.08+ with Compose UI 1.12+
and Material 3 1.5+) require `compileSdk` 37 (Compose also AGP 9.1+), so those lines are held back in `gradle/libs.versions.toml` and
`.github/dependabot.yml`. A Dependabot pull request that needs a newer `compileSdk` fails the
`checkDebugAarMetadata` step in CI. Close it, or raise `compileSdk` first.
