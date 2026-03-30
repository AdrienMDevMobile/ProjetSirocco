package com.example.projetsirocco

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
import androidx.navigation.NavController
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
        
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFFF0F0F0))
                .padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.padding(5.dp),
                horizontalArrangement = Arrangement.Center
            ) {
                Button(
                    onClick = { injectAction(webViewRef, "show_rb") },
                    modifier = Modifier
                        .padding(5.dp)
                        .size(150.dp, 60.dp),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD3D3D3))
                ) {
                    Text("Hide", fontSize = 12.sp)
                }
                
                Button(
                    onClick = { injectAction(webViewRef, "show1_rb") },
                    modifier = Modifier
                        .padding(5.dp)
                        .size(150.dp, 60.dp),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD3D3D3))
                ) {
                    Text("Show", fontSize = 12.sp)
                }
                
                Button(
                    onClick = { injectAction(webViewRef, "show2_rb") },
                    modifier = Modifier
                        .padding(5.dp)
                        .size(150.dp, 60.dp),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD3D3D3))
                ) {
                    Text("Both", fontSize = 12.sp)
                }
            }
            
            Row(
                modifier = Modifier.padding(5.dp),
                horizontalArrangement = Arrangement.Center
            ) {
                Button(
                    onClick = { injectAction(webViewRef, "play_btn") },
                    modifier = Modifier
                        .padding(5.dp)
                        .size(150.dp, 60.dp),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD3D3D3))
                ) {
                    Text("Play", fontSize = 12.sp)
                }
                
                Button(
                    onClick = { injectAction(webViewRef, "pause_replay_btn") },
                    modifier = Modifier
                        .padding(5.dp)
                        .size(150.dp, 60.dp),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD3D3D3))
                ) {
                    Text("Pause", fontSize = 12.sp)
                }
                
                Button(
                    onClick = { injectAction(webViewRef, "fast_btn") },
                    modifier = Modifier
                        .padding(5.dp)
                        .size(150.dp, 60.dp),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD3D3D3))
                ) {
                    Text("Fast forward", fontSize = 12.sp)
                }
            }
            
            Button(
                onClick = { injectAction(webViewRef, "next_btn") },
                modifier = Modifier
                    .padding(10.dp)
                    .size(150.dp, 80.dp),
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD3D3D3))
            ) {
                Text("Next play", fontSize = 20.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

private fun injectAction(webView: WebView?, elementId: String) {
    webView?.evaluateJavascript("document.getElementById('${elementId}').click();", null)
}