package com.medicao0102.vidaflow

import androidx.compose.ui.layout.ContentScale
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.engine.android.Android
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.get
import io.ktor.client.statement.HttpResponse
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json

class ApiService() {

  val client = HttpClient(Android) {
    install(ContentNegotiation) {
      json(
        Json {
          ignoreUnknownKeys = true
        }
      )
    }


  }

  val BASE_URL = "http://10.0.2.2:5000/v1"


  suspend fun getStatus(

  ): StatusResponse {

    try {
      val response: HttpResponse = client.get("$BASE_URL/status")
      when (response.status.value) {
        200 -> {
          val result = response.body<StatusResponse>()
          return result
        }

        else -> {
          val result = StatusResponse(
            message = "Erro",
            status = response.status.value.toString()
          )

          return result
        }
      }

    } catch (e: Exception) {
      return StatusResponse(
        message = "Erro",
        status = "fail"
      )

    }
  }
}