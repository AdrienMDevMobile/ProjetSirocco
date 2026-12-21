package m.adrien.projetsirocco.replay.component

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Rect
import android.os.SystemClock
import android.util.Log
import android.webkit.WebView
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import kotlinx.coroutines.delay
import m.adrien.projetsirocco.ui.theme.ProjetSiroccoTheme
import m.adrien.projetsirocco.ui.theme.ReplayBackground
import m.adrien.projetsirocco.ui.theme.ReplayText
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import kotlin.math.abs

// Needs a device with internet; PNGs land in /sdcard/Android/data/m.adrien.projetsirocco/files/screenshots.
@RunWith(AndroidJUnit4::class)
class WebViewScreenshotTest {

    private val instrumentation = InstrumentationRegistry.getInstrumentation()
    private val outputDir =
        File(instrumentation.targetContext.getExternalFilesDir(null), "screenshots").apply { mkdirs() }
    private lateinit var webView: WebView
    private val pageFinished = CountDownLatch(1)

    @Test
    fun cardsStayVisible_withoutComposeRedraws() = runBurst("sans_compteur", withRedraws = false)

    // The original flicker came from Compose redrawing around the WebView.
    @Test
    fun cardsStayVisible_withComposeRedraws() = runBurst("avec_compteur", withRedraws = true)

    @Test
    fun findChangedZone_ignoresSmallChangesAndReportsCardSizedOnes() {
        val reference = Bitmap.createBitmap(200, 200, Bitmap.Config.ARGB_8888).apply { eraseColor(Color.BLACK) }
        val speck = reference.copy(Bitmap.Config.ARGB_8888, true).apply {
            Canvas(this).drawRect(50f, 50f, 55f, 55f, Paint().apply { color = Color.WHITE })
        }
        val card = reference.copy(Bitmap.Config.ARGB_8888, true).apply {
            Canvas(this).drawRect(100f, 40f, 160f, 130f, Paint().apply { color = Color.WHITE })
        }

        assertNull(findChangedZone(reference, reference))
        assertNull(findChangedZone(reference, speck))
        assertEquals(Rect(100, 40, 160, 130), findChangedZone(reference, card))
    }

    private fun runBurst(name: String, withRedraws: Boolean) {
        ActivityScenario.launch(ComponentActivity::class.java).use { scenario ->
            scenario.onActivity { activity ->
                activity.setContent {
                    ProjetSiroccoTheme {
                        Column(
                            Modifier
                                .fillMaxSize()
                                .background(ReplayBackground)
                                .windowInsetsPadding(WindowInsets.safeDrawing)
                        ) {
                            if (withRedraws) RedrawCounter()
                            MvpWebView(
                                url = MVP_REPLAY_URL,
                                onCreated = { webView = it },
                                onPageFinished = { pageFinished.countDown() },
                                modifier = Modifier.weight(1f).fillMaxWidth(),
                            )
                        }
                    }
                }
            }
            assertTrue("Page non chargée en 30 s", pageFinished.await(30, TimeUnit.SECONDS))
            waitWhileCloudflare()

            val reference = waitForStableBoard()
            var last = reference
            repeat(BURST_COUNT) { index ->
                Thread.sleep(BURST_INTERVAL_MS)
                val frame = captureWebView()
                findChangedZone(reference, frame)?.let { zone ->
                    val files = save(
                        name,
                        "reference" to reference,
                        "fautive" to frame,
                        "diff" to diffImage(frame, zone),
                    )
                    fail(
                        "Carte disparue ($name) : capture ${index + 1}/$BURST_COUNT " +
                            "(t=${(index + 1) * BURST_INTERVAL_MS} ms), zone x=${zone.left} y=${zone.top} " +
                            "${zone.width()}×${zone.height()} px. PNG : $files"
                    )
                }
                last = frame
            }
            save(name, "reference" to reference, "derniere" to last)
        }
    }

    private fun waitWhileCloudflare() {
        val deadline = SystemClock.uptimeMillis() + CAPTCHA_TIMEOUT_MS
        while (pageTitle().isCloudflareTitle()) {
            assertTrue("Captcha non résolu en 5 min", SystemClock.uptimeMillis() < deadline)
            Log.w(TAG, "Captcha ? Résous-le sur l'appareil")
            Thread.sleep(2_000)
        }
    }

    private fun waitForStableBoard(): Bitmap {
        val deadline = SystemClock.uptimeMillis() + STABLE_TIMEOUT_MS
        var previous = captureWebView()
        var identicalInARow = 1
        while (identicalInARow < STABLE_FRAMES) {
            assertTrue("Page jamais stable en 60 s", SystemClock.uptimeMillis() < deadline)
            Thread.sleep(1_000)
            val frame = captureWebView()
            identicalInARow = if (findChangedZone(previous, frame) == null) identicalInARow + 1 else 1
            previous = frame
        }
        return previous
    }

    private fun pageTitle(): String? {
        var title: String? = null
        instrumentation.runOnMainSync { title = webView.title }
        return title
    }

    private fun captureWebView(): Bitmap {
        val location = IntArray(2)
        var width = 0
        var height = 0
        instrumentation.runOnMainSync {
            webView.getLocationOnScreen(location)
            width = webView.width
            height = webView.height
        }
        val screen = instrumentation.uiAutomation.takeScreenshot()
        assertNotNull("Capture d'écran impossible", screen)
        // Recent APIs hand back a HARDWARE bitmap, whose pixels can't be read.
        val readable = screen.copy(Bitmap.Config.ARGB_8888, false)
        return Bitmap.createBitmap(readable, location[0], location[1], width, height)
    }

    private fun save(name: String, vararg images: Pair<String, Bitmap>): List<String> =
        images.map { (suffix, bitmap) ->
            File(outputDir, "${name}_$suffix.png").apply {
                outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
            }.absolutePath
        }

    private fun diffImage(frame: Bitmap, zone: Rect): Bitmap =
        frame.copy(Bitmap.Config.ARGB_8888, true).apply {
            Canvas(this).drawRect(zone, Paint().apply {
                color = Color.RED
                style = Paint.Style.STROKE
                strokeWidth = 6f
            })
        }

    private companion object {
        const val TAG = "WebViewScreenshotTest"
        const val BURST_COUNT = 20
        const val BURST_INTERVAL_MS = 250L
        const val STABLE_FRAMES = 3
        const val STABLE_TIMEOUT_MS = 60_000L
        const val CAPTCHA_TIMEOUT_MS = 5 * 60_000L
    }
}

private fun String?.isCloudflareTitle(): Boolean =
    this != null && listOf("moment", "captcha", "verify").any { contains(it, ignoreCase = true) }

private const val BLOCK_PX = 10
private const val MIN_ZONE_PX = 20
private const val CHANNEL_TOLERANCE = 24

// Changed pixels are grouped by 10 px blocks; a connected group at least 20×20 px counts as a card.
internal fun findChangedZone(reference: Bitmap, frame: Bitmap): Rect? {
    assertEquals("Taille de capture différente", reference.width to reference.height, frame.width to frame.height)
    val width = reference.width
    val height = reference.height
    val a = IntArray(width * height).also { reference.getPixels(it, 0, width, 0, 0, width, height) }
    val b = IntArray(width * height).also { frame.getPixels(it, 0, width, 0, 0, width, height) }
    val cols = width / BLOCK_PX
    val rows = height / BLOCK_PX
    val changed = BooleanArray(cols * rows) { block ->
        val left = block % cols * BLOCK_PX
        val top = block / cols * BLOCK_PX
        var count = 0
        for (y in top until top + BLOCK_PX) for (x in left until left + BLOCK_PX) {
            if (pixelDiffers(a[y * width + x], b[y * width + x])) count++
        }
        count * 2 > BLOCK_PX * BLOCK_PX
    }
    val seen = BooleanArray(changed.size)
    for (start in changed.indices) {
        if (!changed[start] || seen[start]) continue
        var minCol = cols; var maxCol = -1; var minRow = rows; var maxRow = -1
        val queue = ArrayDeque(listOf(start))
        seen[start] = true
        while (queue.isNotEmpty()) {
            val block = queue.removeFirst()
            val col = block % cols
            val row = block / cols
            minCol = minOf(minCol, col); maxCol = maxOf(maxCol, col)
            minRow = minOf(minRow, row); maxRow = maxOf(maxRow, row)
            listOfNotNull(
                (block - 1).takeIf { col > 0 },
                (block + 1).takeIf { col < cols - 1 },
                (block - cols).takeIf { row > 0 },
                (block + cols).takeIf { row < rows - 1 },
            ).filter { changed[it] && !seen[it] }.forEach {
                seen[it] = true
                queue.addLast(it)
            }
        }
        val zone = Rect(minCol * BLOCK_PX, minRow * BLOCK_PX, (maxCol + 1) * BLOCK_PX, (maxRow + 1) * BLOCK_PX)
        if (zone.width() >= MIN_ZONE_PX && zone.height() >= MIN_ZONE_PX) return zone
    }
    return null
}

private fun pixelDiffers(p: Int, q: Int): Boolean =
    abs(Color.red(p) - Color.red(q)) > CHANNEL_TOLERANCE ||
        abs(Color.green(p) - Color.green(q)) > CHANNEL_TOLERANCE ||
        abs(Color.blue(p) - Color.blue(q)) > CHANNEL_TOLERANCE

@Composable
private fun RedrawCounter(modifier: Modifier = Modifier) {
    var tick by remember { mutableIntStateOf(0) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(100)
            tick++
        }
    }
    Text("$tick", color = ReplayText, modifier = modifier)
}
