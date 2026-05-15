package com.medicao0102.vidaflow

import android.accounts.AccountAuthenticatorResponse
import android.content.Context
import android.util.Log
import androidx.compose.foundation.layout.Row
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.geometry.Rect
import com.medicao0102.vidaflow.LoginResponse
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.engine.android.Android
import io.ktor.client.plugins.auth.Auth
import io.ktor.client.plugins.auth.providers.BearerTokens
import io.ktor.client.plugins.auth.providers.bearer
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.get
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.HttpResponse
import io.ktor.http.ContentType
import io.ktor.http.contentType
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json

class ApiService(private val context: Context) {

  val sp = context.getSharedPreferences("app_prefs", Context.MODE_PRIVATE)

  val bearerTokenStorage = mutableListOf<BearerTokens>()

  fun u() {
    val token = Json.decodeFromString<LoginResponse>(
      sp.getString("login_response", "") ?: ""
    ).token

    if (token.isNotEmpty()) {
      bearerTokenStorage.add(
        BearerTokens(
          accessToken = token,
          refreshToken = ""
        )
      )
    }
  }


  val client = HttpClient(Android) {
    install(ContentNegotiation) {
      json(
        Json {
          ignoreUnknownKeys = true
        })
    }
    install(Auth) {
      bearer {
        loadTokens {
          bearerTokenStorage.last()
        }
        refreshTokens { null }
      }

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
            message = "Erro", status = response.status.value.toString()
          )

          return result
        }
      }

    } catch (e: Exception) {
      return StatusResponse(
        message = "Erro", status = "fail"
      )

    }
  }


  suspend fun login(credenciais: LoginRequest): Result<LoginResponse>? {
    try {
      val response = client.post("$BASE_URL/login") {
        contentType(ContentType.Application.Json)
        setBody(credenciais)
      }


      Log.d("loginsssss", response.toString())
      when (response.status.value) {
        200 -> {

          val result = response.body<LoginResponse>()

          Log.d("login", result.toString())

          saveLogin(result)
          bearerTokenStorage.add(BearerTokens(result.token, ""))

           return Result.success(result)
        }

        else -> {
          return Result.failure(Exception())
        }
      }
    } catch (e: Exception) {
      return Result.failure<LoginResponse>(e)
    }
  }


  fun saveLogin(loginResponse: LoginResponse) {
    sp.edit().putString("login_response", Json.encodeToString(loginResponse)).apply()
  }

  suspend fun getLoggedUser(): LoginResponse? {
    val a = getTip()
    a?.let {
      if (a.isFailure) {
        return null
      } else if (a.isSuccess) {
        val res = Json.decodeFromString<LoginResponse>(
          sp.getString("login_response", "") ?: ""
        )
        return res
      }
    }
    return null
  }

  suspend fun getTip(): Result<TipResponse> {
    try {
      val response: HttpResponse = client.get("$BASE_URL/dica")
      Log.d("ola", response.body<Any>().toString())
      when (response.status.value) {
        200 -> {
          val result = response.body<TipResponse>()
          Log.d("ola", result.toString())
          return Result.success(result)
        }
        422 -> {
          return Result.failure(Exception(response.body<Msg>().msg))
        }

        401 -> {
          return Result.failure(Exception("Acesso não autorizado"))
        }

        else -> {
          return Result.failure(Exception("Não foi possível encontrar um dica"))
        }
      }

    } catch (e: Exception) {
      return Result.failure(Exception("Erro desconhecido"))


    }
  }

}