package com.example.push

import android.annotation.SuppressLint
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.provider.Telephony
import android.util.Log
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class SmsReceiver : BroadcastReceiver() {

    @SuppressLint("SimpleDateFormat")
    override fun onReceive(context: Context?, intent: Intent?) {
        if (intent?.action == Telephony.Sms.Intents.SMS_RECEIVED_ACTION) {
            val smsMessages = Telephony.Sms.Intents.getMessagesFromIntent(intent)
            for (sms in smsMessages) {
                val sender = sms.originatingAddress ?: ""
                val message = sms.messageBody ?: ""
                val timestamp = sms.timestampMillis

                Log.d("SmsReceiver", "📩 SMS keldi: $sender - $message")

                // Faqat belgilangan raqamdan bo‘lsa
                val prefs = context?.getSharedPreferences("settings", Context.MODE_PRIVATE)
                val targetSender = prefs?.getString("sender", "") ?: ""

                if (sender.contains(targetSender)) {
                    val dateTime = java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss")
                        .format(java.util.Date(timestamp))

                    // OTP kodni ajratib ol (raqamlarni)
                    val otp = Regex("\\d{4,8}").find(message)?.value?.toIntOrNull()

                    if (otp != null) {
                        // Networking - Coroutine
                        CoroutineScope(Dispatchers.IO).launch {
                            try {
                                val baseUrl = prefs?.getString("base_url", "") ?: return@launch
                                val apiService = RetrofitProvider.createService(
                                    baseUrl,
                                    SmsApiService::class.java
                                )

                                val payload = OtpPayload(otp = otp, dateTime = dateTime)
                                val response = apiService.sendOtp(payload)

                                if (response.isSuccessful) {
                                    Log.d("SmsReceiver", "✅ OTP yuborildi: $otp")
                                } else {
                                    Log.e(
                                        "SmsReceiver",
                                        "❌ OTP yuborishda xatolik: ${response.code()}"
                                    )
                                }
                            } catch (e: Exception) {
                                Log.e("SmsReceiver", "❌ Exception: ${e.message}")
                            }
                        }
                    }
                }
            }
        }
    }
}
