package com.polka.android.data.model

data class RegisterResult(
    val verificationId: String,
    val emailSent: Boolean,
)