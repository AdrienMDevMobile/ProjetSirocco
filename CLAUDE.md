# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## What this app is

"Sirocco App" (`m.adrien.projetsirocco`) is a single-module Android app that wraps
duelingbook.com replays in a WebView and adds a native, touch-friendly playback
control board on top of them. Duelingbook's own replay controls are tiny on a
phone, so the app drives them by injecting JavaScript clicks into the page
instead of reimplementing the replay logic.

A replay URL reaches the app three ways: typed into the search bar, opened as an
`http(s)` deep link, or shared to the app as `text/plain` (see the intent filters
in `app/src/main/AndroidManifest.xml`, read in `MainActivity.onCreate`).

## Commands

Gradle wrapper (Gradle 9.1, AGP 9.0.1, Kotlin 2.0.21, JDK 11 target, minSdk 25 /
target+compile SDK 36). `local.properties` must point `sdk.dir` at an Android SDK.

```bash
./gradlew assembleDebug                 # build debug APK
./gradlew installDebug                  # build + install on connected device/emulator
./gradlew build                         # full build incl. lint + unit tests
./gradlew test                          # JVM unit tests (app/src/test)
./gradlew testDebugUnitTest --tests "m.adrien.projetsirocco.ExampleUnitTest.addition_isCorrect"
./gradlew connectedDebugAndroidTest     # instrumented/Compose UI tests (needs a device)
./gradlew lint                          # Android Lint -> app/build/reports/lint-results-*.html
```

There is no ktlint/detekt setup; `lint` is Android Lint only.

## Architecture

Unidirectional data flow, one screen, no DI framework and no repository layer —
the WebView *is* the data source.

- `MainActivity` — single activity, `enableEdgeToEdge`, Compose `NavHost` with
  type-safe routes declared as `@Serializable` classes in its companion object
  (`ReplayViewer(replayId)`, plus an unused `Home`). The initial URL from the
  intent is passed as the route argument.
- `replay/viewmodel/ReplayViewerViewModel` — owns all state as `StateFlow`s and
  accepts exactly one entry point, `onUserInput(UserInput)`, where `UserInput`
  is a sealed interface nested in the ViewModel. It reads the start URL from
  `SavedStateHandle["replayId"]` — **that string key must match the property
  name of the `ReplayViewer` route**, so renaming one requires renaming both.
- `replay/ReplayViewerScreen` — three layers, deliberately: the stateful
  `ReplayViewerScreen` (hoists the ViewModel), the stateless
  `ReplayViewerScreenUi`, and `ReplayViewerScreenUiAroundWebView`, which takes
  the WebView as a `@Composable (String, Modifier) -> Unit` slot so `@Preview`
  can substitute a colored `Box`. Keep new UI in the stateless layers and add
  previews there.
- `replay/component/` — dumb composables (`SearchTopBar`, `ReplayControlBoard`,
  `ReplayControlBoardButton`, `AutoPlayButton`, `DBAndroidWebView`). They take
  values and lambdas only; no ViewModel references.

### How replay control works

`ReplayAction` (sealed interface in `replay/data/`) is mapped by
`toJsonButtonId()` to the *DOM element id of the corresponding duelingbook
button* (`play_btn`, `pause_replay_btn`, `fast_btn`, `next_btn`, `show_rb`,
`show1_rb`, `show2_rb`). The ViewModel emits that id through the
`injectAction: StateFlow<SingleLiveEvent<String>?>` flow; `ReplayViewerScreen`
collects it and calls `webView.evaluateJavascript("document.getElementById('…').click();")`.
So: the app is coupled to duelingbook's DOM — if a control stops working, the
page's element id is the first thing to check.

`AUTO_PLAY` is the one action with no DOM counterpart (`toJsonButtonId()` throws
for it): the ViewModel toggles a flag and runs a coroutine loop that emits
`NEXT_PLAY` every second.

`SingleLiveEvent<T>` (`shared/`) is a hand-rolled one-shot wrapper — `getValue()`
returns the value once, then `null` forever — used because a `StateFlow` would
otherwise replay the same injection on recomposition. Emit every one-shot
WebView command through it.

`DBAndroidWebView` enables `javaScriptEnabled` + `domStorageEnabled` (required to
load a replay at all) and `loadWithOverviewMode` + `useWideViewPort` (required to
see the whole duel board). Don't strip these.

### URL validation

`shared/DBUrls.hasDBReplayUrl()` is the single gate: only URLs starting with
`www.duelingbook.com/replay` (with or without scheme) are accepted, both for the
intent-supplied URL and for the search bar. Anything else leaves `currentUrl`
null and the screen shows the `load_db_warning` string.

## Conventions

- All user-facing text goes through `stringResource(R.string.…)`; strings are
  French-leaning in `app/src/main/res/values/strings.xml` with no other locale.
- Replay board colors (`ReplayControlBackground`, `ReplayButtonColor`) live in
  `ui/theme/Color.kt` alongside the Material baseline palette; `ProjetSiroccoTheme`
  uses dynamic color on Android 12+.
- Every composable gets a `modifier: Modifier = Modifier` as its last positional
  parameter and a `@Preview` in the same file.
- Recent history is a series of "Cleaning code : <file>" commits — the codebase
  is actively being refactored toward the layering above.
