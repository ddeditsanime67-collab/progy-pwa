package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.ai.configureAppCheck
import com.example.ui.ProgyApp
import com.example.ui.theme.NavaratnaTheme

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)

    // Must run before Compose UI, ViewModels, or Firebase AI calls so debug token is captured.
    configureAppCheck(this, intent)

    enableEdgeToEdge()
    setContent {
      NavaratnaTheme {
        ProgyApp()
      }
    }
  }
}
