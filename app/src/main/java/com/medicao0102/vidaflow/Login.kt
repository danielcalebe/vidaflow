package com.medicao0102.vidaflow

import android.util.Log
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Popup
import androidx.navigation.NavHostController
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun Login(navController: NavHostController, sh: SnackbarHostState, apiService: ApiService) {

  var scope = rememberCoroutineScope()
  var loading by remember { mutableStateOf(false) }
  var email by remember { mutableStateOf("") }
  var senha by remember { mutableStateOf("") }

  Column(
    Modifier.fillMaxSize(),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.Center
  ) {


    Image(
      painter = painterResource(R.drawable.logo),
      null,
      modifier = Modifier.fillMaxWidth(0.5f),
    )

    Column(Modifier.fillMaxWidth(0.7f)) {
      OutlinedTextField(
        value = email,
        onValueChange = { email = it },
        label = { Text("E-mail") },
        trailingIcon = {
          Icon(Icons.Default.Email, null)
        },
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email)
      )

      var showPass by remember { mutableStateOf(false) }
      OutlinedTextField(
        value = senha,
        onValueChange = { senha = it },
        label = { Text("Senha") },
        trailingIcon = {
          if (showPass) IconButton(onClick = {
            showPass = false
          }) {
            Icon(Icons.Default.VisibilityOff, null)
          }
          else IconButton(onClick = {
            showPass = true
          }) {
            Icon(Icons.Default.Visibility, null)
          }
        },
        shape = shape,
        visualTransformation = if (!showPass) PasswordVisualTransformation() else VisualTransformation.None,
        modifier = Modifier.fillMaxWidth(),
      )

      Spacer(Modifier.height(4.dp))
      Button(
        enabled = senha.isNotEmpty() && email.isNotEmpty(),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth(),
        onClick = {

          loading = true
          scope.launch {
            delay(300)

            val result = apiService.login(
              LoginRequest(
                email = email,
                password = senha
              )
            )
            loading = false

            if (result == null) {
              sh.showSnackbar(
                "Erro! Verifique suas credenciais null",
                duration = SnackbarDuration.Indefinite
              )
            } else if (result.isFailure) {
              sh.showSnackbar(
                "Erro! Verifique suas credenciais aaaa",
                duration = SnackbarDuration.Indefinite
              )
            } else if (result.isSuccess) {
              navController.navigate("home")
            }

          }

        }) {
        Text("Entrar")
      }

      if (loading)
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
          Loading()
        }
    }
  }
}