package com.golnaz.fridgelist

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.golnaz.fridgelist.data.ActivityHolder

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContent { App() }
        handleNotificationIntent(intent)
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        handleNotificationIntent(intent)
    }

    override fun onStart() {
        super.onStart()
        ActivityHolder.activity = this
    }

    override fun onStop() {
        super.onStop()
        ActivityHolder.activity = null
    }

    private fun handleNotificationIntent(intent: Intent?) {
        val openTab = intent?.getIntExtra("open_tab", -1) ?: -1
        if (openTab >= 0) {
            AppNavigationBus.navigateTo(openTab)
        }
    }
}

@Preview
@Composable
fun AppAndroidPreview() {
    App()
}
