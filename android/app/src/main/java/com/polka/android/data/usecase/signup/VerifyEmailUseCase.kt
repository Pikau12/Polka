package com.polka.android.data.usecase.signup

import com.polka.android.data.AuthRepository
import com.polka.android.data.network.AuthException
import jakarta.inject.Inject

class VerifyEmailUseCase @Inject constructor(
    private val authRepository: AuthRepository
) {
    suspend operator fun invoke(verificationId: String, code: String): Result<Unit> {
        if (code.length != CODE_LENGTH || !code.all { it.isDigit() }) {
            return Result.failure(AuthException.InvalidVerificationCode())
        }
        return authRepository.verifyEmail(verificationId, code)
    }

    private companion object {
        const val CODE_LENGTH = 6
    }
}