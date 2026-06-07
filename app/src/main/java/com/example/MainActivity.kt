package com.example

import android.annotation.SuppressLint
import android.app.Activity
import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import android.os.Bundle
import android.view.ViewGroup
import android.webkit.CookieManager
import android.webkit.ValueCallback
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout
import com.example.ui.theme.MyApplicationTheme
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {

    // Store private callback for web uploads
    private var fileUploadCallback: ValueCallback<Array<Uri>>? = null

    // Launcher for file chooser activity
    private val selectFileLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val results = WebChromeClient.FileChooserParams.parseResult(result.resultCode, result.data)
            fileUploadCallback?.onReceiveValue(results)
        } else {
            fileUploadCallback?.onReceiveValue(null)
        }
        fileUploadCallback = null
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Fully edge-to-edge drawing
        enableEdgeToEdge()
        
        setContent {
            MyApplicationTheme {
                var showSplash by rememberSaveable { mutableStateOf(true) }

                // Splash timer duration (2.5 seconds)
                LaunchedEffect(Unit) {
                    delay(2500)
                    showSplash = false
                }

                AnimatedContent(
                    targetState = showSplash,
                    transitionSpec = {
                        fadeIn(animationSpec = tween(500)) togetherWith fadeOut(animationSpec = tween(500))
                    },
                    label = "AppTransition"
                ) { isSplash ->
                    if (isSplash) {
                        SplashScreen()
                    } else {
                        MainScreen(
                            onFileUploadRequested = { callback, params ->
                                fileUploadCallback = callback
                                try {
                                    val intent = params.createIntent()
                                    selectFileLauncher.launch(intent)
                                } catch (e: Exception) {
                                    fileUploadCallback?.onReceiveValue(null)
                                    fileUploadCallback = null
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun SplashScreen() {
    // Soft animation states
    var logoScaleValue by remember { mutableStateOf(0.7f) }
    var logoAlphaValue by remember { mutableStateOf(0f) }
    var textAlphaValue by remember { mutableStateOf(0f) }
    var textOffsetValue by remember { mutableIntStateOf(30) }

    LaunchedEffect(Unit) {
        logoScaleValue = 1.0f
        logoAlphaValue = 1.0f
        
        // Tagline staggered fade-in + slide-up
        delay(350)
        textAlphaValue = 1.0f
        textOffsetValue = 0
    }

    // Gradient background: Premium Royal Blue down to deep high-contrast Navy Space Blue
    val backgroundBrush = Brush.verticalGradient(
        colors = listOf(
            Color(0xFF1E88E5), // Radiant sky blue
            Color(0xFF0F52BA), // Deep Majestic blue
            Color(0xFF071426)  // Cosmic high-tech navy/dark
        )
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(backgroundBrush)
            .statusBarsPadding()
            .navigationBarsPadding(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Beautiful glowing logo container
            Box(
                modifier = Modifier
                    .size(175.dp)
                    .scale(logoScaleValue)
                    .alpha(logoAlphaValue)
                    .drawBehind {
                        // Soft elegant radial glow around logo
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    Color(0xFF42A5F5).copy(alpha = 0.45f),
                                    Color.Transparent
                                )
                            ),
                            radius = size.width * 0.9f
                        )
                    },
                contentAlignment = Alignment.Center
            ) {
                // Skoolyn Logo loaded as resource
                Image(
                    painter = painterResource(id = R.drawable.skoolyn_logo),
                    contentDescription = "Skoolyn Logo",
                    modifier = Modifier
                        .size(112.dp)
                        .clip(RoundedCornerShape(24.dp))
                )
            }

            Spacer(modifier = Modifier.height(28.dp))

            // Main Brand Display Name
            Text(
                text = "Skoolyn",
                color = Color.White,
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.SansSerif,
                letterSpacing = 2.sp,
                modifier = Modifier
                    .alpha(textAlphaValue)
                    .offset { IntOffset(0, textOffsetValue) }
            )

            Spacer(modifier = Modifier.height(6.dp))

            // Tagline text highlighting cognitive companion element
            Text(
                text = "Smarter by AI",
                color = Color(0xFFE3F2FD),
                fontSize = 15.sp,
                fontWeight = FontWeight.Normal,
                fontFamily = FontFamily.SansSerif,
                letterSpacing = 4.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .alpha(textAlphaValue)
                    .offset { IntOffset(0, textOffsetValue * 2) }
            )
        }

        // Subdued elegant educational copyright tag at bottom
        Text(
            text = "© 2026 Skoolyn. All Rights Reserved.",
            color = Color.White.copy(alpha = 0.5f),
            fontSize = 11.sp,
            fontWeight = FontWeight.Normal,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 24.dp)
                .alpha(textAlphaValue)
        )
    }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun MainScreen(
    onFileUploadRequested: (ValueCallback<Array<Uri>>, WebChromeClient.FileChooserParams) -> Unit
) {
    var webViewInstance by remember { mutableStateOf<WebView?>(null) }
    var webViewCanGoBack by remember { mutableStateOf(false) }
    var isLoading by remember { mutableStateOf(true) }
    var loadingProgress by remember { mutableIntStateOf(0) }

    // Intercept back button to navigate history in WebView
    BackHandler(enabled = webViewCanGoBack) {
        webViewInstance?.goBack()
    }

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding(),
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Android WebView integrated with SwipeRefreshLayout for pulling refresh
            AndroidView(
                factory = { context ->
                    SwipeRefreshLayout(context).apply {
                        // Set modern colors matching our theme palette
                        setColorSchemeColors(
                            0xFF0F52BA.toInt(), // SkoolynBluePrimary
                            0xFF1E88E5.toInt(), // SkoolynBlueSecondary
                            0xFF071426.toInt()  // Dark contrast blue
                        )
                        
                        // Set layout parameters
                        layoutParams = ViewGroup.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.MATCH_PARENT
                        )

                        val webView = WebView(context).apply {
                            layoutParams = ViewGroup.LayoutParams(
                                ViewGroup.LayoutParams.MATCH_PARENT,
                                ViewGroup.LayoutParams.MATCH_PARENT
                            )
                            
                            // Essential settings to support professional modern apps
                            settings.apply {
                                javaScriptEnabled = true
                                domStorageEnabled = true
                                databaseEnabled = true
                                useWideViewPort = true
                                loadWithOverviewMode = true
                                cacheMode = WebSettings.LOAD_DEFAULT
                                allowFileAccess = true
                                blockNetworkImage = false
                                mixedContentMode = WebSettings.MIXED_CONTENT_ALWAYS_ALLOW
                            }

                            // Keep login persistence intact
                            val cookieManager = CookieManager.getInstance()
                            cookieManager.setAcceptCookie(true)
                            cookieManager.setAcceptThirdPartyCookies(this, true)

                            webViewClient = object : WebViewClient() {
                                override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
                                    super.onPageStarted(view, url, favicon)
                                    isLoading = true
                                }

                                override fun onPageFinished(view: WebView?, url: String?) {
                                    super.onPageFinished(view, url)
                                    isLoading = false
                                    isRefreshing = false // Stop swipe to refresh animation
                                    webViewCanGoBack = view?.canGoBack() ?: false
                                }

                                override fun doUpdateVisitedHistory(view: WebView?, url: String?, isReload: Boolean) {
                                    super.doUpdateVisitedHistory(view, url, isReload)
                                    webViewCanGoBack = view?.canGoBack() ?: false
                                }

                                override fun shouldOverrideUrlLoading(view: WebView?, request: WebResourceRequest?): Boolean {
                                    val url = request?.url?.toString() ?: ""
                                    if (url.startsWith("http://") || url.startsWith("https://")) {
                                        view?.loadUrl(url)
                                        return true
                                    }
                                    return super.shouldOverrideUrlLoading(view, request)
                                }
                            }

                            webChromeClient = object : WebChromeClient() {
                                override fun onProgressChanged(view: WebView?, newProgress: Int) {
                                    super.onProgressChanged(view, newProgress)
                                    loadingProgress = newProgress
                                    if (newProgress >= 100) {
                                        isLoading = false
                                        isRefreshing = false
                                    }
                                }

                                // High quality file selector integration
                                override fun onShowFileChooser(
                                    webView: WebView?,
                                    filePathCallback: ValueCallback<Array<Uri>>?,
                                    fileChooserParams: FileChooserParams?
                                ): Boolean {
                                    if (filePathCallback == null || fileChooserParams == null) return false
                                    onFileUploadRequested(filePathCallback, fileChooserParams)
                                    return true
                                }
                            }

                            // Initial URL call
                            loadUrl("https://skoolyn.net/login")
                        }

                        addView(webView)
                        webViewInstance = webView

                        // Handle Swipe To Refresh Gesture
                        setOnRefreshListener {
                            webView.reload()
                        }
                    }
                },
                modifier = Modifier.fillMaxSize(),
                update = { swipeRefreshLayout ->
                    // Re-sync loader status if updated
                    if (!isLoading) {
                        swipeRefreshLayout.isRefreshing = false
                    }
                }
            )

            // Sleek horizontal progress bar at the very top of the screen during active loading
            if (isLoading) {
                LinearProgressIndicator(
                    progress = { loadingProgress / 100f },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(3.dp)
                        .align(Alignment.TopCenter),
                    color = MaterialTheme.colorScheme.primary,
                    trackColor = Color.Transparent
                )
            }
        }
    }
}
