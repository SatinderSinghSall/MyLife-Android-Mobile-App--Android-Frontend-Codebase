package com.mylife.app.data.remote.auth

import kotlinx.serialization.Serializable

// Registration
@Serializable
data class RegisterRequest(
    val name: String,
    val email: String,
    val password: String,
    val confirmPassword: String
)

// Email verification
@Serializable
data class VerifyEmailRequest(
    val email: String,
    val otp: String
)

@Serializable
data class ResendOtpRequest(
    val email: String
)

// Login
@Serializable
data class LoginRequest(
    val email: String,
    val password: String
)

// Token operations
@Serializable
data class RefreshTokenRequest(
    val refreshToken: String
)

@Serializable
data class LogoutRequest(
    val refreshToken: String
)

// Password reset
@Serializable
data class ForgotPasswordRequest(
    val email: String
)

@Serializable
data class ResetPasswordRequest(
    val email: String,
    val otp: String,
    val password: String,
    val confirmPassword: String
)

// User
@Serializable
data class AuthUser(
    val id: String,
    val name: String,
    val email: String,
    val profileImage: String? = null,
    val preferences: UserPreferences? = null,
    val isEmailVerified: Boolean? = null
)

@Serializable
data class UserPreferences(
    val theme: String = "system",
    val timezone: String = "Asia/Kolkata",
    val currency: String = "INR",
    val dateFormat: String = "dd-MM-yyyy"
)

// Token response
@Serializable
data class TokenResponse(
    val accessToken: String,
    val refreshToken: String,
    val tokenType: String,
    val expiresIn: String
)

// Registration response
@Serializable
data class RegisterResponse(
    val success: Boolean,
    val message: String,
    val email: String,
    val expiresInMinutes: Int
)

// Email verification response
@Serializable
data class VerifyEmailResponse(
    val success: Boolean,
    val message: String,
    val user: AuthUser
)

// Login response
@Serializable
data class LoginResponse(
    val success: Boolean,
    val message: String,
    val user: AuthUser,
    val accessToken: String,
    val refreshToken: String,
    val tokenType: String,
    val expiresIn: String
)

// Refresh response
@Serializable
data class RefreshResponse(
    val success: Boolean,
    val message: String,
    val accessToken: String,
    val refreshToken: String,
    val tokenType: String,
    val expiresIn: String
)

// Generic message response
@Serializable
data class MessageResponse(
    val success: Boolean,
    val message: String,
    val expiresInMinutes: Int? = null
)
