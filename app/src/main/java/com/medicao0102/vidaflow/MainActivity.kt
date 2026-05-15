package com.medicao0102.vidaflow

import android.app.Activity
import android.content.Context
import android.os.Build
import android.os.Bundle
import android.util.Log
import android.view.WindowInsets.Type
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.annotation.RequiresApi
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.medicao0102.vidaflow.ui.theme.VidaflowTheme

val shape = RoundedCornerShape(12.dp)

class MainActivity : ComponentActivity() {
  @RequiresApi(Build.VERSION_CODES.R)
  override fun onCreate(savedInstanceState: Bundle?) {
    val sharedPrefs = applicationContext.getSharedPreferences("app_prefs", Context.MODE_PRIVATE)
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent {
      val navController = rememberNavController()
      val navBackStackEntry = navController.currentBackStackEntryAsState()
      val currentRoute = navBackStackEntry.value?.destination?.route
      val context = LocalContext.current
      val sh = remember { SnackbarHostState() }

      LaunchedEffect(Unit) {}

      val windowInsetsController = WindowCompat.getInsetsController(window, window.decorView)
      if (currentRoute == "splash")
        windowInsetsController.hide(Type.statusBars())
      else
        windowInsetsController.show(Type.statusBars())

      val apiService = ApiService(context)
      VidaflowTheme {
        Scaffold(snackbarHost = {
          SnackbarHost(sh)
        }, modifier = Modifier.fillMaxSize()) { innerPadding ->
          Column(
            modifier = Modifier.padding(innerPadding)
          ) {
            NavHost(
              navController = navController,
              startDestination = "splash"
            ) {

              composable("splash") {
                Splash(navController, apiService, context as Activity)
              }
              composable("login") {
                Login(navController, sh, apiService)
              }
              composable("home") {
                Home()
              }
            }

          }
        }
      }
    }
  }
}
