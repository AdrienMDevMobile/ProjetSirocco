package m.adrien.projetsirocco

import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

// Checks AGENTS.md rules on the sources; unit tests run with app/ as working directory.
class ConventionsTest {

    private val root = File("src/main/java")
    private val sources = root.walk().filter { it.extension == "kt" }.toList()

    private fun File.relativePath() = relativeTo(root).invariantSeparatorsPath

    @Test
    fun sourcesAreFound() {
        assertTrue("No Kotlin source under ${root.absolutePath}", sources.isNotEmpty())
    }

    @Test
    fun noForbiddenPattern() {
        val violations = sources.flatMap { file ->
            file.readLines().mapIndexedNotNull { index, line ->
                FORBIDDEN.firstOrNull { it.containsMatchIn(line) }
                    ?.let { "${file.relativePath()}:${index + 1}: ${line.trim()}" }
            }
        }
        assertTrue(
            "Use viewModelScope and the Replay* colors (AGENTS.md):\n${violations.joinToString("\n")}",
            violations.isEmpty(),
        )
    }

    @Test
    fun everyFileWithPublicComposableHasPreview() {
        val violations = sources
            .filter { it.relativePath() !in PREVIEW_EXEMPT }
            .filter { file ->
                val text = file.readText()
                PUBLIC_COMPOSABLE.containsMatchIn(text) && "@Preview" !in text
            }
            .map { it.relativePath() }
        assertTrue(
            "Add an @Preview in the same file (AGENTS.md):\n${violations.joinToString("\n")}",
            violations.isEmpty(),
        )
    }

    private companion object {
        val FORBIDDEN = listOf(
            Regex("""\bCoroutineScope\("""),
            Regex("""\bGlobalScope\b"""),
            Regex("""MaterialTheme\.colorScheme"""),
        )

        val PUBLIC_COMPOSABLE =
            Regex("""@Composable\s+(?:@[\w.]+(?:\([^)]*\))?\s+)*(?:public\s+)?fun\s+[A-Z]""")

        val PREVIEW_EXEMPT = setOf(
            // A WebView does not render in a preview.
            "m/adrien/projetsirocco/replay/component/DBAndroidWebView.kt",
            "m/adrien/projetsirocco/replay/component/MvpWebView.kt",
            // Theme wrapper, previewed through every other composable.
            "m/adrien/projetsirocco/ui/theme/Theme.kt",
        )
    }
}
