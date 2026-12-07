package m.adrien.projetsirocco.replay

import android.webkit.WebView
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.LocalLifecycleOwner
import kotlinx.coroutines.flow.collectLatest
import m.adrien.projetsirocco.replay.data.ReplayAction
import m.adrien.projetsirocco.replay.data.toJsonButtonId
import m.adrien.projetsirocco.replay.script.HandsModeScript
import m.adrien.projetsirocco.replay.script.HideOpponentFaceDownDefStatsScript
import m.adrien.projetsirocco.replay.script.ReplayReadyScript
import m.adrien.projetsirocco.replay.script.ReplayTitleScript
import m.adrien.projetsirocco.replay.script.ViewPanelScript
import m.adrien.projetsirocco.replay.script.injectAction
import m.adrien.projetsirocco.replay.viewmodel.ReplayViewerViewModel
import m.adrien.projetsirocco.replay.viewmodel.ReplayViewerViewModel.UserInput

// Runs the ViewModel's one-shot WebView commands and reports the app's lifecycle to it.
// No UI: webView is read through a lambda so the effects always reach the current WebView.
@Composable
internal fun ReplayViewerWebViewEffects(
    viewModel: ReplayViewerViewModel,
    webView: () -> WebView?,
) {
    LaunchedEffect(viewModel) {
        viewModel.injectAction.collectLatest { event ->
            event?.getValue()?.let { action -> injectAction(webView(), action) }
        }
    }

    LaunchedEffect(viewModel) {
        viewModel.refreshPage.collectLatest { event ->
            event?.getValue()?.let { webView()?.reload() }
        }
    }

    LaunchedEffect(viewModel) {
        viewModel.runHideOpponentStatsScript.collectLatest { event ->
            event?.getValue()?.let { enabled ->
                val view = webView() ?: return@let
                view.evaluateJavascript(
                    if (enabled) {
                        HideOpponentFaceDownDefStatsScript.start(view.context)
                    } else {
                        HideOpponentFaceDownDefStatsScript.stop(view.context)
                    },
                    null
                )
            }
        }
    }

    LaunchedEffect(viewModel) {
        viewModel.extractReplayTitle.collectLatest { event ->
            event?.getValue()?.let {
                webView()?.evaluateJavascript(ReplayTitleScript.GET) { result ->
                    viewModel.onUserInput(UserInput.OnReplayTitleExtracted(result))
                }
            }
        }
    }

    LaunchedEffect(viewModel) {
        viewModel.scanViewPanel.collectLatest { event ->
            event?.getValue()?.let {
                webView()?.evaluateJavascript(ViewPanelScript.GET) { result ->
                    viewModel.onUserInput(UserInput.OnViewPanelScanned(result))
                }
            }
        }
    }

    LaunchedEffect(viewModel) {
        viewModel.readHandsMode.collectLatest { event ->
            event?.getValue()?.let {
                webView()?.evaluateJavascript(HandsModeScript.GET) { result ->
                    viewModel.onUserInput(UserInput.OnHandsModeRead(result))
                }
            }
        }
    }

    LaunchedEffect(viewModel) {
        viewModel.checkReplayReady.collectLatest { event ->
            event?.getValue()?.let {
                webView()?.evaluateJavascript(ReplayReadyScript.GET) { result ->
                    viewModel.onUserInput(UserInput.OnReplayReadyChecked(result))
                }
            }
        }
    }

    LaunchedEffect(viewModel) {
        viewModel.closeViewPanel.collectLatest { event ->
            event?.getValue()?.let {
                webView()?.evaluateJavascript(ViewPanelScript.CLOSE, null)
            }
        }
    }

    LifecycleEventEffect(Lifecycle.Event.ON_STOP) {
        viewModel.onUserInput(UserInput.OnScreenHidden)
    }
    LifecycleEventEffect(Lifecycle.Event.ON_START) {
        viewModel.onUserInput(UserInput.OnScreenVisible)
    }

    val lifecycle = LocalLifecycleOwner.current.lifecycle
    LaunchedEffect(viewModel) {
        viewModel.pauseWebView.collectLatest { event ->
            event?.getValue()?.let { clickPauseFirst ->
                val view = webView() ?: return@let
                // The pause click is asynchronous: the app may already be back on screen.
                val pause = {
                    if (!lifecycle.currentState.isAtLeast(Lifecycle.State.STARTED)) {
                        view.pauseWhileHidden()
                    }
                }
                if (clickPauseFirst) {
                    injectAction(view, ReplayAction.Pause.toJsonButtonId(), pause)
                } else {
                    pause()
                }
            }
        }
    }
    LaunchedEffect(viewModel) {
        viewModel.resumeWebView.collectLatest { event ->
            event?.getValue()?.let { webView()?.resumeWhenVisible() }
        }
    }
}

// onPause doesn't stop JavaScript: pauseTimers does, for every WebView of the app.
private fun WebView.pauseWhileHidden() {
    onPause()
    pauseTimers()
}

private fun WebView.resumeWhenVisible() {
    resumeTimers()
    onResume()
}
