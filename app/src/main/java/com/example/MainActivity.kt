package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.VidyaViewModel
import com.example.ui.navigation.VidyaNavApp
import com.example.ui.theme.VidyaTheme

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent {
      VidyaTheme {
        val vm: VidyaViewModel = viewModel()
        VidyaNavApp(viewModel = vm)
      }
    }
  }
}

