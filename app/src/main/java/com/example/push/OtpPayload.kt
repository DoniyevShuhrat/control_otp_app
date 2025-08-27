package com.example.push

data class OtpPayload(
    val smsMessage: String,
    val dateTime: String
)
