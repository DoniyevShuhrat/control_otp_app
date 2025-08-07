package com.example.push

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel

class SmsReceiverViewModel : ViewModel() {
    private val _smsMessage = MutableLiveData<String>()
    val smsMessage: LiveData<String> get() = _smsMessage

    fun updateSms(message: String) {
        _smsMessage.value = message
    }
}
