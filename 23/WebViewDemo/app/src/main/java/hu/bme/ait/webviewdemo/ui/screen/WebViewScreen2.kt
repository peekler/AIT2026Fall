package hu.bme.ait.webviewdemo.ui.screen

import android.util.Log
import android.view.ViewGroup
import android.webkit.ConsoleMessage
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.google.accompanist.web.rememberWebViewState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WebViewScreen2() {

    val state = rememberWebViewState(url = "https://www.ait-budapest.com/")

    var url by remember {
        mutableStateOf("https://www.bme.hu/")
    }
    var myUrl by remember {
        mutableStateOf("https://www.bme.hu/")
    }

    var backHandlerEnabled by remember {
        mutableStateOf(true)
    }
    var webBackPressed by remember {
        mutableStateOf(false)
    }
    var progress by remember { mutableStateOf(0) }

    BackHandler(enabled = backHandlerEnabled) {
        webBackPressed = true
    }

    Column {
        Row {
            OutlinedTextField(value = url, onValueChange = {
                url = it
            })
            Button(onClick = {
                myUrl = url
            }) {
                Text(text = "Go")
            }
        }
        Text("Progress: $progress",
            fontSize = 30.sp)

        // Adding a WebView inside AndroidView
        // with layout as full screen
        AndroidView(factory = {
            WebView(it).apply {
                this.layoutParams = ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT
                )
                this.settings.javaScriptEnabled = true
                this.webViewClient = CustomWebViewClient()
                this.webChromeClient = CustomWebChromeClient(
                    {progress = it}
                )
            }
        }, update = {
            it.loadUrl(myUrl)
            if (webBackPressed) {
                if (it.canGoBack()) {
                    it.goBack()
                }
                webBackPressed=false
                backHandlerEnabled = !it.canGoBack()
            }
        })
    }
}


class CustomWebViewClient : WebViewClient() {
    override fun shouldOverrideUrlLoading(view: WebView?, url: String?): Boolean {
        if (url != null && url.startsWith("https://google.com")) {
            return true
        }
        return false
    }


}

class CustomWebChromeClient(val progUpdate: (Int)->Unit) : WebChromeClient() {
    override fun onCloseWindow(window: WebView?) {}

    override fun onConsoleMessage(consoleMessage: ConsoleMessage?): Boolean {
        return true
    }

    override fun onProgressChanged(view: WebView?, newProgress: Int) {
        progUpdate(newProgress)
        super.onProgressChanged(view, newProgress)
    }
}