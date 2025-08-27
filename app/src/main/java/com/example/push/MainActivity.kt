package com.example.push

import android.content.Context
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.core.app.ActivityCompat
import androidx.lifecycle.ViewModelProvider
import com.example.push.ui.theme.PushTheme
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

class MainActivity : ComponentActivity() {
    private lateinit var smsReceiverViewModel: SmsReceiverViewModel
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        requestSmsPermission()
        smsReceiverViewModel = ViewModelProvider(this)[SmsReceiverViewModel::class.java]
        enableEdgeToEdge()
        setContent {
            PushTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    SmsForwarderApp(
                        context = this,
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }

    private fun requestSmsPermission() {
        val permissions = arrayOf(
            android.Manifest.permission.RECEIVE_SMS,
            android.Manifest.permission.READ_SMS
        )
        val requestCode = 123
        ActivityCompat.requestPermissions(this, permissions, requestCode)
    }

}

@Composable
fun SmsForwarderApp(
    context: Context,
    modifier: Modifier = Modifier
) {
    val baseUrlManager = remember { BaseUrlManager(context) }

    var baseUrl by remember { mutableStateOf(baseUrlManager.getBaseUrl()) }
    var sender by remember { mutableStateOf(baseUrlManager.getSender()) }
    var status by remember { mutableStateOf("👀 Kutmoqda...") }

    Column(
        modifier = modifier
            .padding(16.dp)
            .fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        OutlinedTextField(
            value = baseUrl,
            onValueChange = { baseUrl = it },
            label = { Text("Base URL") },
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = sender,
            onValueChange = { sender = it },
            label = { Text("Target Sender (raqam)") },
            modifier = Modifier.fillMaxWidth()
        )

        Button(
            onClick = {
                baseUrlManager.saveBaseUrl(baseUrl)
                baseUrlManager.saveSender(sender)
                Log.d("SmsForwarderApp", "Base URL: $baseUrl , Sender: $sender")
                status = "💾 Sozlamalar saqlandi!"
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Saqlash")
        }

        Button(
            onClick = {
                CoroutineScope(Dispatchers.IO).launch {
                    val apiService = RetrofitProvider.createService(
                        baseUrlManager.getBaseUrl(),
                        SmsApiService::class.java
                    )

                    status = try {
                        var testSmsMessage = "Salom bu OTP code kod: 123456 bilan kiring androiddan"
                        val formatter = DateTimeFormatter.ofPattern("yyyy-MM.dd HH:mm:ss")
                        var dateTime = LocalDateTime.now().format(formatter)
                        Log.d(
                            "SEND_TEST_SMS_MESSAGE",
                            "TestMsg: ${testSmsMessage}, " +
                                    "DateTime: ${dateTime}"
                        )
                        val testOtp = OtpPayload(
                            smsMessage = testSmsMessage,
                            dateTime = "${dateTime}"
                        )
                        val response = apiService.sendOtp(testOtp)
                        if (response.isSuccessful) {
                            "✅ Test OTP yuborildi"
                        } else {
                            "❌ Xatolik: ${response.code()}"
                        }
                    } catch (e: Exception) {
                        "❌ Exception: ${e.message}"
                    }
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Test OTP Yuborish")
        }

        Text(
            text = status,
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.padding(top = 16.dp)
        )
    }
}
