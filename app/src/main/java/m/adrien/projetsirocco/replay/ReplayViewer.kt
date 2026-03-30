package m.adrien.projetsirocco.replay

import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.navigation.compose.rememberNavController

@Composable
fun ReplayViewer(url: String?) {
    val navController = rememberNavController()
    val webView = remember { WebView(LocalContext.current).apply {
        webViewClient = WebViewClient()
    } }
    
    var webViewRef by remember { mutableStateOf<WebView?>(null) }
    
    LaunchedEffect(webView) {
        webViewRef = webView
    }
    
    Column(
        modifier = Modifier.fillMaxSize()
    ) {
        AndroidView(
            factory = { webView },
            modifier = Modifier.weight(1f)
        ) {
            url?.let { webView.loadUrl(it) }
        }
        

    }
}

private fun injectAction(webView: WebView?, elementId: String) {
    webView?.evaluateJavascript("document.getElementById('${elementId}').click();", null)
}