<!-- bmad:context -->
<!-- Verified 2026-12-04 against 5a4d30a. Managed by bmad-project-context; edits inside this block are replaced on refresh. Keep anything you want preserved outside the markers. -->

## Sirocco App

Android app (`m.adrien.projetsirocco`, single `:app` module) that shows duelingbook.com replays in a WebView and drives them from a native Jetpack Compose board by injecting JavaScript clicks, since duelingbook's own controls are tiny on a phone. Kotlin, Compose + Material3, no DI framework; three screens: Home, ReplayViewer, ReplayHistory. Planning output goes to `_bmad-output/`.

## Policy

- Commit on `main` with messages shaped `Subject : detail`, e.g. `Landscape mode : buttons`, `Cleaning code : <file>`.

## Where things are

- Routes are `@Serializable` classes in `MainActivity`'s companion object; the URL from a deep link or a `text/plain` share is read by `navigation/GetInitialUrl.kt`.
- Only URLs passing `hasDBReplayUrl()` in `navigation/DBUrls.kt` load, from the intent and from Home's URL field; the Replay screen has no URL entry and shows `ReplayNoUrlContent` (back to Home) when it has no valid URL.
- Replay history and favorites: `history/data/ReplayHistoryRepository.kt` (DataStore JSON), built once in `SiroccoApplication`; each ViewModel `Factory` reads it from there.
- Scripts injected into the page: `replay/script/` (short ones as Kotlin strings annotated `@Language("JavaScript")`) and `assets/scripts/` (long ones). One-shot WebView commands run in `replay/ReplayViewerWebViewEffects.kt`.

## Running and verifying

- Lint is Android Lint only (`./gradlew lint`); there is no ktlint or detekt.
- `./gradlew connectedDebugAndroidTest` needs a connected device or emulator; JVM unit tests in `app/src/test` do not.

## Conventions that differ from defaults

- Each ViewModel exposes `StateFlow`s and one entry point, `onUserInput(UserInput)`, with `UserInput` a sealed interface nested in it; add a case, never a new public method.
- `ReplayViewerViewModel` reads `SavedStateHandle["replayId"]`; the key must equal the `ReplayViewer` route's property name, so rename both together.
- Keep the stateful screen (hoists the ViewModel) apart from a stateless layer: `HomeContent`, `ReplayHistoryContent`, `ReplayViewerScreenUi`. `ReplayViewerScreenUiAroundWebView` takes the WebView as a slot so previews swap in a `Box`. Put new UI in the stateless layers.
- `component/` composables take values and lambdas only, never a ViewModel.
- Every composable takes `modifier: Modifier = Modifier` as its last positional parameter and has an `@Preview` in the same file.
- Emit every one-shot WebView command as a `SingleLiveEvent` (`shared/SingleLiveEvent.kt`) in a `StateFlow`; a plain value is replayed on recomposition.
- Use the `Replay*` colors of `ui/theme/Color.kt`, not `MaterialTheme.colorScheme`, which nothing uses and dynamic color would vary per device.
- User-facing text goes through `stringResource(R.string.…)`; add every new string in English (`values/`, the default), French (`values-fr/`) and German (`values-de/`).
- Comment sparingly: only a non-obvious why, never what the code already says.

## Known pitfalls

- Controls are coupled to duelingbook's DOM: `ReplayAction.toJsonButtonId()` returns element ids clicked with `getElementById` (`replay/script/InjectAction.kt`). When a control stops working, check the page's element id first.
- Check whether a DOM target is an id or a class before wiring it: `exit_btn` is a class, clicked by `ViewPanelScript.CLOSE`, not through `toJsonButtonId()`.
- `toJsonButtonId()` throws for actions with no DOM id (`AutoPlay`, `ToggleHideOpponentStats`, `ShowNextGameHint`, `CloseView`); handle them in `ReplayViewerViewModel.onReplayAction` before `injectAction`.
- `injectAction` is a `StateFlow`: two injections emitted back to back conflate, so delay between them (see `startAutoPlayLoop`).
- Keep `javaScriptEnabled` + `domStorageEnabled` (a replay won't load without them) and `loadWithOverviewMode` + `useWideViewPort` (the board is cropped without them) in `DBAndroidWebView`.
- Rotation must not recreate the WebView: keep `configChanges` on `MainActivity` and render the board only through the `movableContentOf` `board` slot of `ReplayViewerScreenUiAroundWebView`.

<!-- /bmad:context -->
