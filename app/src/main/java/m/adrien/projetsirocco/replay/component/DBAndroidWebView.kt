package m.adrien.projetsirocco.replay.component

import android.annotation.SuppressLint
import android.graphics.Bitmap
import android.os.Build
import android.view.View
import android.webkit.ConsoleMessage
import android.webkit.WebChromeClient
import android.webkit.RenderProcessGoneDetail
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.annotation.RequiresApi
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import m.adrien.projetsirocco.navigation.DBUrls.hasDBReplayUrl
import m.adrien.projetsirocco.replay.script.Diag
import m.adrien.projetsirocco.replay.script.DiagProbeScript

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun DBAndroidWebView(
    loadedUrl: String,
    defineWebView: (WebView) -> Unit,
    onPageFinished: () -> Unit,
    onRenderProcessGone: () -> Unit,
    modifier: Modifier = Modifier,
) {
    // A dead renderer can't be reused: a new key replaces the WebView, which reloads the replay.
    var rendererGeneration by remember { mutableIntStateOf(0) }

    key(rendererGeneration) {
        // Tracks which URL is currently loaded in the WebView so `update` only calls loadUrl
        // when loadedUrl actually changed (e.g. a new search), not on every recomposition.
        var lastLoadedUrl by remember { mutableStateOf<String?>(null) }

        AndroidView(
            factory = { context ->
                WebView(context).apply {
                    webViewClient = object : WebViewClient() {
                        //true to cancel the current load, otherwise return false.
                        override fun shouldOverrideUrlLoading(
                            view: WebView?,
                            request: WebResourceRequest,
                        ): Boolean = !allowsNavigation(
                            url = request.url.toString(),
                            isMainFrame = request.isForMainFrame,
                            isRedirect = request.isRedirect,
                        )

                        override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
                            super.onPageStarted(view, url, favicon)
                            Diag.show("onPageStarted $url")
                        }

                        override fun onPageFinished(view: WebView?, url: String?) {
                            super.onPageFinished(view, url)
                            Diag.show("onPageFinished $url")
                            view?.evaluateJavascript(DiagProbeScript.START, null)
                            onPageFinished()
                        }

                        // Returning false would let the system kill the whole app.
                        @RequiresApi(Build.VERSION_CODES.O)
                        override fun onRenderProcessGone(
                            view: WebView?,
                            detail: RenderProcessGoneDetail?,
                        ): Boolean {
                            Diag.show("renderer gone, crash=${detail?.didCrash()}")
                            rendererGeneration++
                            onRenderProcessGone()
                            return true
                        }
                    }
                    webChromeClient = object : WebChromeClient() {
                        override fun onConsoleMessage(message: ConsoleMessage): Boolean {
                            val text = message.message()
                            if (!text.startsWith(DiagProbeScript.CONSOLE_PREFIX)) return false
                            Diag.show(text.removePrefix(DiagProbeScript.CONSOLE_PREFIX))
                            return true
                        }
                    }
                    // A replay won't load without these two.
                    settings.javaScriptEnabled = true
                    settings.domStorageEnabled = true
                    // The board is cropped without these two.
                    settings.loadWithOverviewMode = true
                    settings.useWideViewPort = true

                    // Card images flickered between a sharp and a dull version (not in Chrome):
                    // own GPU layer, isolated from Compose redraws, and full-resolution tiles.
                    setLayerType(View.LAYER_TYPE_HARDWARE, null)
                    settings.offscreenPreRaster = true

                    // The WebView survives rotation and keeps its old scale, cropping the board in
                    // portrait: zoom out to the minimum, the fit-to-width overview scale. The
                    // renderer learns the new minimum ~500 ms after the resize and ignores zoomBy
                    // until then, so retry for a while instead of zooming once.
                    val refitZoom = object : Runnable {
                        var triesLeft = 0

                        @Suppress("DEPRECATION")
                        override fun run() {
                            if (canZoomOut()) zoomBy(MIN_ZOOM_FACTOR)
                            if (--triesLeft > 0) postDelayed(this, ZOOM_REFIT_RETRY_MS)
                        }
                    }
                    addOnLayoutChangeListener { _, left, _, right, _, oldLeft, _, oldRight, _ ->
                        val oldWidth = oldRight - oldLeft
                        if (oldWidth != right - left) {
                            Diag.show("layout width $oldWidth -> ${right - left}")
                        }
                        if (oldWidth != 0 && oldWidth != right - left) {
                            removeCallbacks(refitZoom)
                            refitZoom.triesLeft = ZOOM_REFIT_TRIES
                            post(refitZoom)
                        }
                    }

                    loadUrl(loadedUrl)
                    lastLoadedUrl = loadedUrl
                    defineWebView(this)
                }
            },
            update = { view ->
                // factory only runs once; without this, searching a new URL never reaches the
                // already-created WebView.
                if (loadedUrl != lastLoadedUrl) {
                    Diag.show("update loadUrl $lastLoadedUrl -> $loadedUrl")
                    view.loadUrl(loadedUrl)
                    lastLoadedUrl = loadedUrl
                }
            },
            // Not called when rotating: movableContentOf moves the view instead of releasing it.
            onRelease = { it.destroy() },
            modifier = modifier,
        )
    }
}

// zoomBy rejects 0.01 itself (strictly greater); the result is clamped to the minimum scale anyway.
private const val MIN_ZOOM_FACTOR = 0.02f
private const val ZOOM_REFIT_RETRY_MS = 100L
private const val ZOOM_REFIT_TRIES = 20

// Links touched in the page are ignored: the app would not know the WebView left its replay.
// Only redirects of the replay being loaded (http -> https...) go through.
internal fun allowsNavigation(url: String, isMainFrame: Boolean, isRedirect: Boolean): Boolean =
    !isMainFrame || (isRedirect && url.hasDBReplayUrl())
//request.isForMainFrame indique si la navigation concerne la page principale de la WebView ou une iframe à l'intérieur de la page.
//Si c'est une requête à l'intérieur de la page cela veut dire qu'il ne navigue pas
