package com.example.push

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

interface SmsApiService {

    @POST("otpfull")
    suspend fun sendOtp(@Body payload: OtpPayload): Response<Unit>
}