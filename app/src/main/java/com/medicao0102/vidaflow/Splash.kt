package com.medicao0102.vidaflow

import android.app.Activity
import android.content.Context
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.navigation.NavHostController
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun Splash(navController: NavHostController, apiService: ApiService, context: Context) {
  var loading by remember { mutableStateOf(false) }
  var showDialog by remember { mutableStateOf(false) }
  var response by remember { mutableStateOf<StatusResponse?>(null) }
  val scope = rememberCoroutineScope()
  LaunchedEffect(Unit) {
    apiService.u()
    delay(500)
    loading = true
    response = apiService.getStatus()
    delay(3000)
    loading = false
    if (response?.status == "ok") {
      navController.navigate("login")
    } else {
      showDialog = true
    }

  }


  Column(
    Modifier
      .fillMaxSize()
      .background(MaterialTheme.colorScheme.background)
      .clickable {
        if (response?.status == "ok")
          navController.navigate("login")
      },
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.Center
  ) {

    response?.let {

    }

    Image(
      painter = painterResource(R.drawable.logo),
      null,
      modifier = Modifier.fillMaxSize(0.5f),
      contentScale = ContentScale.Crop
    )
    AnimatedVisibility(loading) {
      Column(
        Modifier.fillMaxWidth(0.7f),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)
      ) {
        Text(
          "Cuide de você, um hábito de cada vez",
          style = MaterialTheme.typography.bodyLarge.copy(
            fontStyle = FontStyle.Italic,
            textAlign = TextAlign.Center
          ),
        )
        if (loading)
          Loading()
      }
    }
    if (showDialog) {
      Dialog(
        onDismissRequest = {}
      ) {
        Column(
          Modifier
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.background)
            .padding(24.dp)
        ) {
          Text("Não foi possível se conectar ao servidor", color = MaterialTheme.colorScheme.error)
          Spacer(Modifier.height(12.dp))
          Button(shape = RoundedCornerShape(12.dp), onClick = {

            scope.launch {
              showDialog = false
              loading = true
              response = apiService.getStatus()
              delay(3000)
              loading = false
              if (response?.status == "ok") {
                navController.navigate("login")
              } else {
                showDialog = true
              }


            }
          }) {
            Text("Tentar novamente")
          }
          TextButton(shape = RoundedCornerShape(12.dp), onClick = {
            (context as? Activity)?.finish()
          }) {
            Text("Sair")
          }
        }
      }
    }

  }
}

@Composable
fun Loading() {
  CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
}