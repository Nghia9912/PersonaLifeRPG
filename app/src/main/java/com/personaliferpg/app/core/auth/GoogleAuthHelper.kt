package com.personaliferpg.app.core.auth

import android.content.Context
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialException
import androidx.credentials.exceptions.NoCredentialException
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.libraries.identity.googleid.GoogleIdTokenParsingException

sealed interface GoogleSignInResult {
    data class Success(
        val email: String,
        val displayName: String
    ) : GoogleSignInResult

    data object Cancelled : GoogleSignInResult
    data object NeedsWebClientId : GoogleSignInResult
    data class Error(val message: String) : GoogleSignInResult
}

/**
 * Tích hợp Credential Manager cho Google Sign-In chuẩn Android hiện đại.
 * Khi bạn tạo OAuth Web Client ID trên Google Cloud Console, chỉ cần điền vào
 * strings.xml (key: google_web_client_id) để kích hoạt đăng nhập Google thật.
 */
class GoogleAuthHelper {

    suspend fun signIn(context: Context, webClientId: String): GoogleSignInResult {
        if (webClientId.isBlank() || webClientId.startsWith("YOUR_")) {
            return GoogleSignInResult.NeedsWebClientId
        }

        return try {
            val credentialManager = CredentialManager.create(context)
            val googleIdOption = GetGoogleIdOption.Builder()
                .setFilterByAuthorizedAccounts(false)
                .setServerClientId(webClientId)
                .setAutoSelectEnabled(false)
                .build()

            val request = GetCredentialRequest.Builder()
                .addCredentialOption(googleIdOption)
                .build()

            val response = credentialManager.getCredential(
                context = context,
                request = request
            )

            val credential = response.credential
            if (credential is CustomCredential &&
                credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
            ) {
                val googleIdTokenCredential = GoogleIdTokenCredential.createFrom(credential.data)
                GoogleSignInResult.Success(
                    email = googleIdTokenCredential.id,
                    displayName = googleIdTokenCredential.displayName
                        ?: googleIdTokenCredential.id.substringBefore("@")
                )
            } else {
                GoogleSignInResult.Error("Định dạng thông tin Google không hợp lệ.")
            }
        } catch (_: GetCredentialCancellationException) {
            GoogleSignInResult.Cancelled
        } catch (_: NoCredentialException) {
            GoogleSignInResult.Error(
                "Không tìm thấy tài khoản Google khả dụng trên thiết bị này. Hãy thử Email hoặc Local Offline."
            )
        } catch (e: GoogleIdTokenParsingException) {
            GoogleSignInResult.Error("Không đọc được Google ID Token: ${e.localizedMessage ?: ""}")
        } catch (e: GetCredentialException) {
            GoogleSignInResult.Error(e.localizedMessage ?: "Đăng nhập Google thất bại.")
        }
    }
}
