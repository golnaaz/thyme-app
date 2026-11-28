package com.golnaz.fridgelist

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
    }

    override fun onStart() {
        super.onStart()
        ActivityHolder.activity = this
    }

    override fun onStop() {
        super.onStop()
        ActivityHolder.activity = null
    }
}

@Preview
@Composable
fun AppAndroidPreview() {
    App()
}