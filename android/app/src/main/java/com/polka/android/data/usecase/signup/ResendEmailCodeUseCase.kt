package com.polka.android.data.usecase.signup

import com.polka.android.data.AuthRepository
import jakarta.inject.Inject

class ResendEmailCodeUseCase @Inject constructor(
    private val authRepository: AuthRepository
) {
    suspend operator fun invoke(verificationId: String): Result<Unit> =
        authRepository.resendEmailCode(verificationId)
}