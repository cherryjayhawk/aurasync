package com.example.aurasync.data.repository

import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.OtpType

suspend fun testVerify(client: SupabaseClient) {
    client.auth.verifyEmailOtp(
        type = OtpType.Email.SIGNUP,
        email = "test@test.com",
        token = "123456"
    )
}
