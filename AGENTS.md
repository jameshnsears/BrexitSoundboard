# Brexit Soundboard — agent notes

Single-module Android app (`:app` only, see `settings.gradle.kts`): Kotlin, **fully Compose UI**
(Material 3, `setContent` in Activities, which are all `ComponentActivity`s; not edge-to-edge, so
the
system bars remain visible around the app).
There are no `res/layout/` screens left. Versions
(AGP/Kotlin/Compose BOM/firebase/…) live in `gradle/libs.versions.toml`; repositories are declared
only in `settings.gradle.kts` (`FAIL_ON_PROJECT_REPOS` — don't add repos in module build files).
In `app/build.gradle.kts`: `compileSdk` 37 (minor 2) / `targetSdk` 37 / `minSdk` 30,
`versionName` "1.13.0", `versionCode` 363037.

## Layout / gotchas

- Package mismatch is intentional: Kotlin sources are in `com.github.jameshnsears.brexitsoundboard`, but the Android `namespace`/`applicationId` is `na.brexitsoundboard` — so `R` and `BuildConfig` are imported from `na.brexitsoundboard.*`. Don't "fix" either side.
- Launcher is `ActivityBrexitSoundboard` (home screen, Compose: `ui/home/HomeScreen.kt` +
  `ui/theme/`, state held in a `MutableStateFlow` in the activity). `HomeScreen` is a `Scaffold`
  whose `bottomBar` is a `NavigationBar` holding `HomeFooter` (plain version text + GitHub logo,
  which clicks through to `HomeCatalog.GITHUB_URL`; person names to their `wikipediaUrl`, portraits
  to
  the person activity). Person screens have no `Scaffold`: `PersonScreen` is a `Box` with
  `windowInsetsPadding(WindowInsets.systemBars)` containing a non-scrolling `PersonTopBar` (back
  `IconButton` using `res/drawable/ic_arrow_back.xml` + person-name title) and a `Favourites`
  `FilterChip` above a weighted scrolling sounds `Column`. `PersonScreen` takes `personNameResId`,
  `sounds`, `FavouritesState` (`soundIds`, `filterSelected`) and `PersonActions` (`onSoundClick`,
  `onFavouriteClick`, `onSoundAction`, `onFilterSelectedChange`, `onBackClick`). Each sound row is
  a star `IconToggleButton`, a play `Button`, then a trailing overflow `IconButton`
  (`ic_more_vert`) with a `DropdownMenu` of short actions (`Ringtone`, `Notification`, `Alarm`,
  `Share`; `SoundAction`). `AbstractActivityPerson` delegates those to `sound/SoundLibrary`, which
  copies raw MP3s into the MediaStore `Ringtones/Notifications/Alarms` collections (no storage
  permission) or to `cacheDir/share/` for sharing via the `${applicationId}.fileprovider`
  `FileProvider` (paths in `res/xml/file_paths.xml`); results are shown with a Toast.
  `FavouritesStore` persists sound `testTag` IDs as a string set
  under `SharedPreferencesHelper.FAVOURITE_SOUND_IDS`, and `AbstractActivityPerson` collects its
  `StateFlow`. Unknown stored IDs are filtered out via `PersonCatalog.allSoundIds`, and toggling an
  unknown ID is ignored. The Favourites filter has a per-person boolean preference
  (`PersonDefinition.favouritesFilterPreferenceKey`, the `FAVOURITES_FILTER_*` keys) owned by
  `FavouritesFilterStore`, which defaults to selected when that person has a favourite and nothing
  is stored. It is togglable while favourites exist, is automatically deselected and disabled when
  none remain, and shows only the current person's starred sounds.
  The five person screens
  (`ActivityBoris/Liam/David/Theresa/Jacob`, "Jacob" = Rees-Mogg/`mogg_*` resources) are thin
  `ComponentActivity` subclasses of `AbstractActivityPerson` differing only by `personType`; they
  render `ui/person/PersonScreen.kt` from `ui/person/PersonCatalog` (name from
  `HomeCatalog.definitionFor(personType).nameResId`; back calls
  `onBackPressedDispatcher.onBackPressed()`). New activities must also be
  added to `AndroidManifest.xml`. The launcher is the only activity with
  `configChanges="orientation|screenSize"`. `HomeFooter` gets `navigationBarsPadding()`.
  `@Preview` composables live in the **main** source set (`ui/home/HomeScreenPreview.kt`,
  `ui/person/PersonScreenPreview.kt`), not `debug/`.
- Home-screen widgets are addressed by Compose `testTag`s, not view IDs: `portrait_<person>` (the
  `testTag` field on each `PersonDefinition` in `HomeCatalog`, `ui/home/HomeUiState.kt`), plus
  `home_scroll`, `footer_version`, `footer_github`
  (constants in `HomeScreen.kt`). Person screens: `person_scroll` (`PERSON_SCROLL_TEST_TAG`),
  `back` (`BACK_BUTTON_TEST_TAG`), `person_name` (`PERSON_NAME_TEST_TAG`) and `favourites_filter`
  (`FAVOURITES_FILTER_TEST_TAG`) in `ui/person/PersonScreen.kt`, plus one tag per sound button =
  its raw resource name (from `PersonCatalog`, applied in `PersonScreen`'s `SoundButton`),
  `favourite_<sound testTag>` (`favouriteButtonTestTag`) on its star and
  `sound_options_<sound testTag>` (`soundOptionsButtonTestTag`) on its overflow; the menu items use
  `SOUND_ACTION_{RINGTONE,NOTIFICATION,ALARM,SHARE}_TEST_TAG`. Instrumented and Robolectric tests
  below rely on these.
- Colours live in the Compose theme in `ui/theme/{Theme,Color,Type}.kt` (light `BrexitRed`/
  `BrexitBlue`/… and the `Dark*` palette). `BrexitSoundboardTheme` follows
  `isSystemInDarkTheme()` by default and accepts `darkTheme` for previews/tests. The framework
  `AppTheme` in `res/values/styles.xml` (extended for API 27+ in `values-v27/` and API 31+ splash
  in `values-v31/`) uses semantic window/bar resources whose dark variants live in
  `res/values-night/{colors,bools}.xml`. The back arrow, GitHub logo and star icons are black
  vectors, tinted in Compose with theme colours. Check the Compose palette and night resources when
  changing colours.
- Build needs `app/google-services.json` (google-services + Crashlytics plugins). It's gitignored but present locally; GPG-encrypted dev/prod variants (`google-services.json-{development,production}.gpg`, and `keystore.jks.gpg`) sit next to it in `app/`. A fresh clone without it will fail at `processDebugGoogleServices`. Never commit `google-services.json`, `keystore.jks`, or local keys (all gitignored).
- `BuildConfig.GIT_HASH` is the first 8 chars of the current branch's `git rev-parse HEAD`
  (`providers.exec` in `app/build.gradle.kts`, wired into both debug and release) — builds require
  a git checkout. The home footer shows `BuildConfig.VERSION_NAME` + `/` + `GIT_HASH`
  (`R.string.footer_version`).
- Gradle uses the wrapper (9.9.4) with configuration cache on; daemon JVM is 21
  (`gradle/gradle-daemon-jvm.properties`) while `compileOptions` target Java 18.
  `android.lint.abortOnError = true`, so Android lint errors fail the build; warnings remain non-blocking.
  Lint uses baseline `config/baselines/lint.xml` (configured in `app/build.gradle.kts`).
- `.github/workflows/` is empty (no CI workflow is checked in); `.github/dependabot.yml` is the
  only GitHub config. `fastlane/` contains Play metadata only, no Fastfile.
- `Timber` is planted only in debug, only in the home activity (`TimberDebugTree`).
  `AuditEventHelper` (Firebase Analytics singleton) is initialised from the home activity's
  `onCreate`; log keys/values are truncated to 40/100 chars in `AuditEventHelper.trackEvent`.
  Tapping a sound does not toast.
- `migration_artifacts/` is self-gitignored local scratch (Compose-migration plan/screenshots) — not
  tracked source, don't treat it as authoritative.

## Adding/changing a sound (must touch all of these)

1. MP3 in `app/src/main/res/raw/` (naming: `<person>_sound_<slug>.mp3` — Jacob's are `mogg_*`;
   one legacy exception, `david_sounds_no_downside_to_brexit.mp3`, whose plural `sounds` is also
   its `testTag`; see `CONTENT_CREATION_TOOLS.md`).
2. String for the button label in `app/src/main/res/values/strings.xml`. Naming is mostly
   `button_<person>_<CamelCaseSlug>` (e.g. `button_boris_350MillionPoundsAWeek`) — follow the
   neighbouring entries for that person (Jacob's older ones are snake_case, e.g.
   `button_jacob_brexit_cheap_food`); there is no single slug convention.
3. Entry in `ui/person/PersonCatalog.kt`'s `soundsByPerson` map:
   `SoundButtonUiState(labelResId, soundResId, testTag)` inserted at the desired visual position
   in that person's list (`testTag` = the raw resource name; `soundsFor()` reads the map with
   `getValue`, so a missing person entry crashes).
4. Matching entry, in the same order, in `PersonCatalogTest` (`ui/person/PersonCatalogTest.kt`),
   which asserts each person's catalog list exactly.

For a new home-screen portrait cycle image: add the drawable (`res/drawable/<person>NN.png`), append
its `R.drawable.…` to that person's `portraitResIds` in `HomeCatalog` (`ui/home/HomeUiState.kt`),
and add a `SELECTED_BUTTONID_*` key in `utils/SharedPreferencesHelper.kt` only for a new person.
`ActivityBrexitSoundboard` restores indices from SharedPreferences (`sharedPreferencesRestore`,
out-of-range values normalised to 0) and advances the clicked person's portrait in `onResume`, then
saves (`sharedPreferencesSave`). There is no `activity_home.xml` any more.

For a wholly new person, additionally: a `PersonType` enum entry and a `HomeCatalog.people`
entry (`ui/home/HomeUiState.kt` — list order is the home-screen order; `nameResId` and
`contentDescriptionResId` are both `R.string.button_<person>`, plus `wikipediaUrl`,
`targetActivityClass`, `preferenceKey`, `testTag = "portrait_<person>"`), a
`SELECTED_BUTTONID_<PERSON>` `var` in `utils/SharedPreferencesHelper.kt` (they are `var`, not
`const`), an `Activity<Person> : AbstractActivityPerson()` overriding `personType` in `person/`
plus its `AndroidManifest.xml` entry, a `soundsByPerson` entry in `PersonCatalog`, and the
name/sound strings in `strings.xml`.

## Commands

```bash
./gradlew :app:assembleDebug                                   # build
./gradlew :app:testDebugUnitTest                               # JVM unit tests (incl. Robolectric VisualBaselineTest)
./gradlew :app:testDebugUnitTest --tests "*PersonCatalogTest"  # single test class
./gradlew :app:ktlintCheck :app:ktlintFormat                   # lint / auto-format Kotlin
./gradlew :app:detekt                                          # static analysis (maxIssues: 0)
./gradlew :app:espresso                                        # = connectedDebugAndroidTest, needs device/emulator
```

- No coverage reporter is configured in Gradle (the legacy `codecov.yml`, which ignores `app/src/androidTest`, is still present).
- Instrumented tests use AndroidX Test Orchestrator
  (`testOptions.execution = ANDROIDX_TEST_ORCHESTRATOR`, `clearPackageData=true` runner arg in
  `defaultConfig`); unit tests run with `isReturnDefaultValues = true` and
  `isIncludeAndroidResources = true` (the latter for the Robolectric/Compose tests).
- Robolectric screenshot tests (unit-test source set, `@GraphicsMode(NATIVE)`, sdk 35,
  `w360dp-h800dp-xxhdpi`) launch real activities and write to
  `app/build/outputs/screenshots/<TestClass>/`: `VisualBaselineTest` (home: initial / pressed /
  after portrait cycle / scrolled-to-bottom, incl. the pinned footer, in light and `-night`
  variants) and `PersonVisualBaselineTest` (Jacob initial + pressed, Theresa initial, also in
  light and `-night` variants). `BrexitSoundboardThemeTest` checks scheme selection and text
  contrast.
  `HomeUiStateTest` covers `HomeCatalog`/`nextPortraitIndex`/`normalizePortraitIndex`;
  `PersonScreenTest` (Robolectric Compose, no activity) covers Theresa button order/clicks,
  Jacob button presence, the back button click callback, the person-name title, the favourite
  toggle (without playback), the sound options menu and Favourites filter toggle/auto-deselect;
  `SoundLibraryTest` covers MediaStore insert flags/paths, replacement and share-intent setup;
  `FavouritesStoreTest` covers favourite persistence, unknown IDs and preservation of portrait
  preferences;
  `FavouritesFilterStoreTest` covers per-person filter persistence and independence;
  `AbstractActivityPersonLifecycleTest` (Robolectric, `ActivityScenario` on `ActivityTheresa`)
  asserts sound release on back, background and destroy plus favourite and filter persistence after
  reopening the screen; `MediaPlayerHelperTest` covers
  `MediaPlayerHelper` stop/release/error/callback behaviour; `AuditEventHelperTest` is a plain
  JVM test.
  Instrumented: `ActivityBrexitSoundboardTest` (`ActivityScenarioRule`, portrait wrap-around,
  clears SharedPreferences before/after) and `espresso/TheresaTest` (`@LargeTest`,
  `createAndroidComposeRule`, taps `portrait_theresa`).
- Static-analysis baselines all live under root `config/baselines/`: detekt (`app/detekt.yml`,
  baseline `config/baselines/detekt.xml`), ktlint (baseline `config/baselines/ktlint.xml`;
  `.editorconfig` ignores function naming on `@Composable`s, and the Compose files also carry
  `@file:Suppress("FunctionNaming")`), and Android lint (`config/baselines/lint.xml`, set in
  `app/build.gradle.kts`). Detekt/ktlint gate at zero new issues — fix code rather than
  regenerating baselines, and check baselines before adding suppressions.
