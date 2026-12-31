package com.example.data

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.util.Log
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialException
import androidx.credentials.exceptions.GetCredentialProviderConfigurationException
import androidx.credentials.exceptions.GetCredentialUnsupportedException
import androidx.credentials.exceptions.NoCredentialException
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential.Companion.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.FirebaseException
import com.google.firebase.auth.FirebaseAuthException
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.OAuthProvider
import com.google.firebase.auth.PhoneAuthCredential
import com.google.firebase.auth.PhoneAuthOptions
import com.google.firebase.auth.PhoneAuthProvider
import com.google.firebase.auth.auth
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import java.util.concurrent.TimeUnit

tailrec fun Context?.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

private fun resolveWebClientId(context: Context): String? {
    val resId = context.resources.getIdentifier("default_web_client_id", "string", context.packageName)
    if (resId == 0) return null
    return runCatching { context.getString(resId) }.getOrNull()?.takeIf { it.isNotBlank() }
}

private fun isFirebaseConfigured(context: Context): Boolean {
    if (FirebaseApp.getApps(context).isNotEmpty()) return true
    return runCatching { FirebaseApp.initializeApp(context) != null }.getOrDefault(false)
}

private fun isProviderDisabledError(error: Exception): Boolean {
    val code = (error as? FirebaseAuthException)?.errorCode.orEmpty()
    val msg = error.message.orEmpty().lowercase()
    return code == "ERROR_OPERATION_NOT_ALLOWED"
        || code == "ERROR_ADMIN_RESTRICTED_OPERATION"
        || msg.contains("operation is not allowed")
        || msg.contains("provider is disabled")
}

private fun formatCredentialError(e: GetCredentialException): String {
    val detail = e.errorMessage?.toString().orEmpty()
    val lower = detail.lowercase()
    return when {
        e is GetCredentialProviderConfigurationException -> {
            "Google Play Services / Credential Manager is unavailable or outdated on this device. Update Google Play Services and retry."
        }
        e is GetCredentialUnsupportedException -> {
            "Credential Manager sign-in is not supported on this device. Update Google Play Services or try Phone OTP."
        }
        e is NoCredentialException -> {
            "No Google account found on this device. Add a Google account in device Settings and retry."
        }
        lower.contains("developer console") || lower.contains("28444") || lower.contains("developer_error") || lower.contains("reauth") -> {
            "Google Sign-In SHA-1 mismatch (code 28444). Add this APK's SHA-1 fingerprint for com.aistudio.startok.vxqrmk in Firebase Console → Project Settings."
        }
        lower.contains("network") -> {
            "Network error during Google Sign-In. Check your internet connection and retry."
        }
        detail.isNotBlank() -> "Google Sign-In failed (${e.type}): $detail"
        else -> "Google Sign-In failed (${e.type}). Please try again."
    }
}

private fun formatFirebaseAuthError(provider: String, e: Exception): String {
    val code = (e as? FirebaseAuthException)?.errorCode.orEmpty()
    val msg = e.localizedMessage ?: e.message.orEmpty()
    return when {
        code == "ERROR_NETWORK_REQUEST_FAILED" || msg.contains("network", ignoreCase = true) -> {
            "Network error during $provider sign-in. Check your internet connection and retry."
        }
        code == "ERROR_APP_NOT_AUTHORIZED" || msg.contains("not authorized", ignoreCase = true) -> {
            "This APK's SHA-1 fingerprint is not authorized in Firebase Console for com.aistudio.startok.vxqrmk."
        }
        code == "ERROR_INVALID_CREDENTIAL" -> {
            "Invalid or expired credential for $provider sign-in. Please retry."
        }
        code == "ERROR_ACCOUNT_EXISTS_WITH_DIFFERENT_CREDENTIAL" -> {
            "An account already exists with this email using a different sign-in provider. Try Google Sign-In."
        }
        code.isNotBlank() -> "$provider sign-in failed [$code]: $msg"
        msg.isNotBlank() -> "$provider sign-in failed: $msg"
        else -> "$provider sign-in failed. Please try again."
    }
}

fun attemptAutoSignIn(
    context: Context,
    credentialManager: CredentialManager,
    scope: CoroutineScope,
    onAuthSuccess: () -> Unit,
    onUnauthenticated: () -> Unit,
) {
    if (!isFirebaseConfigured(context)) {
        onUnauthenticated()
        return
    }
    if (runCatching { Firebase.auth.currentUser }.getOrNull() != null) {
        onAuthSuccess()
        return
    }
    val activity = context.findActivity() ?: run {
        onUnauthenticated()
        return
    }
    val clientId = resolveWebClientId(context) ?: run {
        onUnauthenticated()
        return
    }
    val googleIdOption = GetGoogleIdOption.Builder()
        .setFilterByAuthorizedAccounts(true)
        .setServerClientId(clientId)
        .setAutoSelectEnabled(true)
        .build()
    val request = GetCredentialRequest.Builder()
        .addCredentialOption(googleIdOption)
        .build()
    scope.launch {
        try {
            val cred = credentialManager.getCredential(activity, request).credential
            if (cred is CustomCredential && cred.type == TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                val token = GoogleIdTokenCredential.createFrom(cred.data).idToken
                Firebase.auth.signInWithCredential(GoogleAuthProvider.getCredential(token, null)).await()
                onAuthSuccess()
            } else {
                onUnauthenticated()
            }
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            onUnauthenticated()
        }
    }
}

fun onGoogleSignInClicked(
    context: Context,
    credentialManager: CredentialManager,
    scope: CoroutineScope,
    onAuthSuccess: () -> Unit,
    onAuthError: (String) -> Unit,
    onAuthCancelled: () -> Unit = {},
) {
    val activity = context.findActivity() ?: run {
        onAuthError("Unable to launch Google Sign-In without an Activity context.")
        return
    }
    if (!isFirebaseConfigured(context)) {
        onAuthError("Firebase is not configured in this APK. Add app/google-services.json (or GOOGLE_SERVICES_JSON_BASE64 secret) and rebuild.")
        return
    }
    if (runCatching { Firebase.auth.currentUser }.getOrNull() != null) {
        onAuthSuccess()
        return
    }
    val clientId = resolveWebClientId(context) ?: run {
        onAuthError("Google Sign-In configuration missing: default_web_client_id not found. Add app/google-services.json and rebuild.")
        return
    }
    val signInOption = GetSignInWithGoogleOption.Builder(serverClientId = clientId).build()
    val request = GetCredentialRequest.Builder()
        .addCredentialOption(signInOption)
        .build()
    scope.launch {
        try {
            val cred = credentialManager.getCredential(activity, request).credential
            if (cred is CustomCredential && cred.type == TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                val token = GoogleIdTokenCredential.createFrom(cred.data).idToken
                Firebase.auth.signInWithCredential(GoogleAuthProvider.getCredential(token, null)).await()
                onAuthSuccess()
            } else {
                onAuthError("Unexpected credential type returned.")
            }
        } catch (e: GetCredentialCancellationException) {
            val detail = e.errorMessage?.toString().orEmpty()
            Log.w("Auth", "Google Sign-In flow cancelled or dismissed: $detail", e)
            val lower = detail.lowercase()
            if (lower.contains("developer console") || lower.contains("28444") || lower.contains("reauth")) {
                onAuthError(formatCredentialError(e))
            } else {
                onAuthCancelled()
            }
        } catch (e: GetCredentialException) {
            Log.w("Auth", "Credential Manager error (${e.type}): ${e.errorMessage}", e)
            onAuthError(formatCredentialError(e))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e("Auth", "Google Sign-In failed", e)
            onAuthError(formatFirebaseAuthError("Google", e))
        }
    }
}

fun onFacebookSignInClicked(
    context: Context,
    scope: CoroutineScope,
    onAuthSuccess: () -> Unit,
    onAuthError: (String) -> Unit,
    onAuthCancelled: () -> Unit = {},
) {
    val activity = context.findActivity() ?: run {
        onAuthError("Unable to launch Facebook Sign-In without an Activity context.")
        return
    }
    if (!isFirebaseConfigured(context)) {
        onAuthError("Firebase is not configured in this APK. Add app/google-services.json (or GOOGLE_SERVICES_JSON_BASE64 secret) and rebuild.")
        return
    }
    val firebaseAuth = runCatching { Firebase.auth }.getOrElse {
        onAuthError("Firebase Auth is unavailable in this build.")
        return
    }
    val provider = OAuthProvider.newBuilder("facebook.com")
        .setScopes(listOf("email", "public_profile"))
        .build()
    scope.launch {
        try {
            val pending = firebaseAuth.pendingAuthResult
            if (pending != null) {
                pending.await()
            } else {
                firebaseAuth.startActivityForSignInWithProvider(activity, provider).await()
            }
            onAuthSuccess()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            val msg = e.message.orEmpty()
            Log.w("Auth", "Facebook OAuth sign-in failed: $msg", e)
            when {
                isProviderDisabledError(e) -> onAuthError(
                    "Facebook Sign-In is not enabled in Firebase Console yet. Enable Authentication → Sign-in method → Facebook (connect your Meta App ID & Secret)."
                )
                msg.contains("canceled", ignoreCase = true) || msg.contains("cancelled", ignoreCase = true) -> {
                    onAuthCancelled()
                }
                else -> onAuthError(formatFirebaseAuthError("Facebook", e))
            }
        }
    }
}

fun startPhoneVerification(
    context: Context,
    rawPhoneNumber: String,
    scope: CoroutineScope,
    onCodeSent: (String) -> Unit,
    onAuthSuccess: () -> Unit,
    onError: (String) -> Unit,
) {
    val activity = context.findActivity() ?: run {
        onError("Unable to verify phone number without an Activity context.")
        return
    }
    if (!isFirebaseConfigured(context)) {
        onError("Firebase is not configured in this APK. Add app/google-services.json (or GOOGLE_SERVICES_JSON_BASE64 secret) and rebuild.")
        return
    }
    val normalized = rawPhoneNumber.replace(Regex("[\\s\\-()]"), "")
    if (!Regex("^\\+[1-9]\\d{6,14}$").matches(normalized)) {
        onError("Enter a valid phone number with country code (example: +923001234567).")
        return
    }
    val firebaseAuth = runCatching { Firebase.auth }.getOrElse {
        onError("Firebase Auth is unavailable in this build.")
        return
    }

    val callbacks = object : PhoneAuthProvider.OnVerificationStateChangedCallbacks() {
        override fun onVerificationCompleted(credential: PhoneAuthCredential) {
            scope.launch {
                try {
                    firebaseAuth.signInWithCredential(credential).await()
                    onAuthSuccess()
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    Log.e("Auth", "Auto phone credential sign-in failed", e)
                    onError(e.localizedMessage ?: "Phone verification failed.")
                }
            }
        }

        override fun onVerificationFailed(e: FirebaseException) {
            Log.w("Auth", "Phone verification failed: ${e.message}", e)
            when {
                isProviderDisabledError(e) -> onError(
                    "Phone OTP is not enabled in Firebase Console yet. Enable Authentication → Sign-in method → Phone (project: gen-lang-client-0164071479)."
                )
                (e as? FirebaseAuthException)?.errorCode == "ERROR_INVALID_PHONE_NUMBER" -> {
                    onError("Invalid phone number format. Include country code (e.g. +923001234567).")
                }
                else -> onError(formatFirebaseAuthError("Phone OTP", e))
            }
        }

        override fun onCodeSent(
            verificationId: String,
            token: PhoneAuthProvider.ForceResendingToken,
        ) {
            onCodeSent(verificationId)
        }
    }

    val options = PhoneAuthOptions.newBuilder(firebaseAuth)
        .setPhoneNumber(normalized)
        .setTimeout(60L, TimeUnit.SECONDS)
        .setActivity(activity)
        .setCallbacks(callbacks)
        .build()

    runCatching {
        PhoneAuthProvider.verifyPhoneNumber(options)
    }.onFailure { e ->
        onError(e.localizedMessage ?: "Could not start phone verification.")
    }
}

fun verifyPhoneOtpCode(
    context: Context,
    verificationId: String,
    smsCode: String,
    scope: CoroutineScope,
    onAuthSuccess: () -> Unit,
    onAuthError: (String) -> Unit,
) {
    if (!isFirebaseConfigured(context)) {
        onAuthError("Firebase is not configured in this APK. Add app/google-services.json and rebuild.")
        return
    }
    val code = smsCode.trim()
    if (!Regex("^\\d{6}$").matches(code)) {
        onAuthError("Enter the 6-digit OTP code sent to your phone.")
        return
    }
    val firebaseAuth = runCatching { Firebase.auth }.getOrElse {
        onAuthError("Firebase Auth is unavailable in this build.")
        return
    }
    scope.launch {
        try {
            val credential = PhoneAuthProvider.getCredential(verificationId, code)
            firebaseAuth.signInWithCredential(credential).await()
            onAuthSuccess()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.w("Auth", "Phone OTP sign-in failed: ${e.message}", e)
            onAuthError(formatFirebaseAuthError("Phone OTP", e))
        }
    }
}

fun signOutUser(
    credentialManager: CredentialManager,
    scope: CoroutineScope,
    onSignOutComplete: () -> Unit = {},
) {
    scope.launch {
        withContext(NonCancellable) {
            try {
                credentialManager.clearCredentialState(ClearCredentialStateRequest())
            } catch (e: Exception) {
                Log.w("Auth", "Failed to clear credential state: ${e.message}")
            } finally {
                runCatching { Firebase.auth.signOut() }
                onSignOutComplete()
            }
        }
    }
}
