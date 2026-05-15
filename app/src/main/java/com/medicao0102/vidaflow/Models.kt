package com.medicao0102.vidaflow
import kotlinx.serialization.Serializable

import kotlinx.serialization.SerialName

@Serializable
data class StatusResponse(
  @SerialName("message")
  val message: String,
  @SerialName("status")
  val status: String
)
@Serializable
data class ErrorResponse(
  @SerialName("message")
  val message: String,
  @SerialName("status")
  val status: String
)
