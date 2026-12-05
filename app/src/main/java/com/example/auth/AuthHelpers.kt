package com.example.auth

import android.annotation.SuppressLint
import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.util.Log
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Login
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialException
import androidx.credentials.exceptions.GetCredentialInterruptedException
import androidx.credentials.exceptions.GetCredentialProviderConfigurationException
import androidx.credentials.exceptions.GetCredentialUnsupportedException
import androidx.credentials.exceptions.NoCredentialException
import com.example.R
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential.Companion.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
import com.google.android.libraries.identity.googleid.GoogleIdTokenParsingException
import com.google.firebase.Firebase
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.auth.FirebaseAuthException
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.auth
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

private const val PLACEHOLDER_CLIENT_ID_PREFIX = "000000000000-placeholder"

fun attemptAutoSignIn(
    context: Context,
    credentialManager: CredentialManager,
    onAuthSuccess: () -> Unit,
    onUnauthenticated: () -> Unit,
    scope: CoroutineScope,
): Job {
    if (Firebase.auth.currentUser != null) {
        onAuthSuccess()
        return Job().apply { complete() }
    }
    val clientId = resolveDefaultWebClientId(context)
    if (clientId == null || clientId.startsWith(PLACEHOLDER_CLIENT_ID_PREFIX)) {
        onUnauthenticated()
        return Job().apply { complete() }
    }
    val googleIdOption = GetGoogleIdOption.Builder()
        .setFilterByAuthorizedAccounts(true)
        .setServerClientId(clientId)
        .setAutoSelectEnabled(true)
        .build()
    val request = GetCredentialRequest.Builder()
        .addCredentialOption(googleIdOption)
        .build()

    return scope.launch {
        try {
            val requestContext = context.findActivity() ?: context
            val cred = credentialManager.getCredential(requestContext, request).credential
            if (cred is CustomCredential && cred.type == TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                val token = GoogleIdTokenCredential.createFrom(cred.data).idToken
                if (token.isNotBlank()) {
                    val result = Firebase.auth
                        .signInWithCredential(GoogleAuthProvider.getCredential(token, null))
                        .await()
                    if (result.user != null || Firebase.auth.currentUser != null) {
                        onAuthSuccess()
                    } else {
                        onUnauthenticated()
                    }
                } else {
                    onUnauthenticated()
                }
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

@Composable
fun GoogleSignInButton(
    onAuthSuccess: () -> Unit,
    onAuthError: (String) -> Unit,
    modifier: Modifier = Modifier,
    onBeforeClick: () -> Unit = {},
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    var isLoading by remember { mutableStateOf(false) }

    Button(
        onClick = {
            onBeforeClick()
            isLoading = true
            onGoogleSignInClicked(
                context = context,
                credentialManager = credentialManager,
                onAuthSuccess = {
                    isLoading = false
                    onAuthSuccess()
                },
                onAuthError = { msg ->
                    isLoading = false
                    onAuthError(msg)
                },
                scope = scope,
                onAuthCancelled = { msg ->
                    isLoading = false
                    if (!msg.isNullOrBlank()) {
                        onAuthError(msg)
                    }
                },
            )
        },
        enabled = !isLoading,
        colors = ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
        ),
        modifier = modifier
            .fillMaxWidth()
            .height(54.dp)
            .testTag("google_sign_in_button"),
    ) {
        if (isLoading) {
            CircularProgressIndicator(
                modifier = Modifier.size(22.dp),
                color = MaterialTheme.colorScheme.onPrimary,
                strokeWidth = 2.5.dp,
            )
        } else {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.Login,
                contentDescription = null,
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = stringResource(R.string.btn_sign_in_google),
                style = MaterialTheme.typography.titleMedium,
            )
        }
    }
}

fun onGoogleSignInClicked(
    context: Context,
    credentialManager: CredentialManager,
    onAuthSuccess: () -> Unit,
    onAuthError: (String) -> Unit,
    scope: CoroutineScope,
    onAuthCancelled: (String?) -> Unit = {},
) {
    val clientId = resolveDefaultWebClientId(context)
    if (clientId == null) {
        onAuthError("Konfigurasi Google Sign-In (default_web_client_id) belum ditemukan.")
        return
    }
    if (clientId.startsWith(PLACEHOLDER_CLIENT_ID_PREFIX)) {
        onAuthError(
            "Build APK ini masih memakai konfigurasi Firebase placeholder. " +
                "Tambahkan app/google-services.json asli atau atur secret GOOGLE_SERVICES_JSON_BASE64 di GitHub sebelum build APK."
        )
        return
    }

    val signInOption = GetSignInWithGoogleOption.Builder(serverClientId = clientId).build()
    val request = GetCredentialRequest.Builder()
        .addCredentialOption(signInOption)
        .build()

    scope.launch {
        try {
            val activityContext = context.findActivity() ?: run {
                onAuthError("Konteks Activity tidak tersedia untuk membuka pemilihan akun Google.")
                return@launch
            }
            val cred = credentialManager.getCredential(activityContext, request).credential
            if (cred is CustomCredential && cred.type == TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                val token = GoogleIdTokenCredential.createFrom(cred.data).idToken
                if (token.isBlank()) {
                    onAuthError("Token ID Google kosong. Silakan coba pilih akun lagi.")
                    return@launch
                }
                val result = Firebase.auth
                    .signInWithCredential(GoogleAuthProvider.getCredential(token, null))
                    .await()
                if (result.user != null || Firebase.auth.currentUser != null) {
                    onAuthSuccess()
                } else {
                    onAuthError("Masuk berhasil di Google, tetapi sesi Firebase belum terbentuk. Silakan coba lagi.")
                }
            } else {
                Log.w("Auth", "Unexpected credential type: ${cred::class.java.simpleName} (${cred.type})")
                onAuthError("Tipe kredensial tidak didukung (${cred.type}).")
            }
        } catch (e: GetCredentialCancellationException) {
            Log.w("Auth", "Google Sign-In flow cancelled or dismissed: ${e.message}", e)
            onAuthCancelled(formatCancellationMessage(e))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e("Auth", "Google Sign-In failed", e)
            onAuthError(formatAuthErrorMessage(e))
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
                Firebase.auth.signOut()
                onSignOutComplete()
            }
        }
    }
}

private fun formatCancellationMessage(e: GetCredentialCancellationException): String {
    val raw = e.message.orEmpty()
    val lower = raw.lowercase()
    return when {
        lower.contains("28444") || lower.contains("developer") || lower.contains("sha") || lower.contains("config") ->
            "Otorisasi Google ditolak (konfigurasi OAuth / SHA-1 keystore tidak cocok dengan google-services.json)."
        lower.contains("16:") || lower.contains("reauth") || lower.contains("sync") || lower.contains("matching") ->
            "Akun Google gagal diverifikasi oleh Google Play Services ($raw). Pastikan SHA-1 APK cocok di Firebase dan koneksi internet aktif."
        lower.contains("network") ->
            "Koneksi internet bermasalah saat memverifikasi akun Google."
        else ->
            "Masuk dengan Google dibatalkan atau ditolak layanan Google Play. Jika Anda sudah memilih email tetapi gagal masuk, pastikan koneksi internet aktif dan SHA-1/google-services.json sesuai."
    }
}

private fun formatAuthErrorMessage(e: Exception): String {
    val raw = e.localizedMessage ?: e.message.orEmpty()
    return when (e) {
        is NoCredentialException ->
            "Tidak ada akun Google yang siap digunakan di perangkat ini. Pastikan Anda sudah login akun Google di perangkat dan SHA-1 APK terdaftar di Firebase."
        is GetCredentialProviderConfigurationException ->
            "Layanan Credential Manager Google Play belum tersedia atau konfigurasi provider belum lengkap."
        is GetCredentialUnsupportedException ->
            "Perangkat atau versi Google Play Services belum mendukung Credential Manager."
        is GetCredentialInterruptedException ->
            "Proses masuk terganggu. Silakan ketuk Masuk dengan Google lagi."
        is GoogleIdTokenParsingException ->
            "Gagal membaca token ID Google dari perangkat."
        is FirebaseNetworkException ->
            "Gagal terhubung ke server Firebase. Periksa koneksi internet Anda."
        is FirebaseAuthException ->
            "Autentikasi Firebase gagal (${e.errorCode}): ${e.localizedMessage ?: raw}"
        is GetCredentialException ->
            "Gagal mengambil kredensial Google: ${raw.ifBlank { e::class.java.simpleName }}"
        else ->
            raw.ifBlank { "Gagal masuk dengan Google. Silakan coba lagi." }
    }
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

@SuppressLint("DiscouragedApi")
private fun resolveDefaultWebClientId(context: Context): String? {
    val resId = context.resources.getIdentifier(
        "default_web_client_id",
        "string",
        context.packageName,
    )
    return if (resId != 0) context.getString(resId).takeIf { it.isNotBlank() } else null
}
