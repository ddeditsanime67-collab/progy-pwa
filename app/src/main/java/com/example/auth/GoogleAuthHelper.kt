package com.example.auth

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.NoCredentialException
import com.example.R
import com.example.ui.theme.PureWhite
import com.example.ui.theme.Saffron600
import com.example.ui.theme.Slate200
import com.example.ui.theme.Slate900
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.Firebase
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.auth
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

tailrec fun Context?.findActivity(): Activity? = when (this) {
  is Activity -> this
  is ContextWrapper -> baseContext.findActivity()
  else -> null
}

object GoogleAuthHelper {
  suspend fun attemptAutoSignIn(context: Context): Result<Unit> {
    if (Firebase.auth.currentUser != null) return Result.success(Unit)
    val activity = context.findActivity() ?: return Result.failure(IllegalStateException("Activity unavailable"))
    return try {
      val webClientId = context.getString(R.string.default_web_client_id)
      val option = GetGoogleIdOption.Builder()
        .setServerClientId(webClientId)
        .setFilterByAuthorizedAccounts(true)
        .setAutoSelectEnabled(true)
        .build()
      val request = GetCredentialRequest.Builder()
        .addCredentialOption(option)
        .build()
      val response = CredentialManager.create(activity).getCredential(activity, request)
      signInWithCredential(response.credential)
    } catch (_: NoCredentialException) {
      Result.failure(Exception("No saved Google session"))
    } catch (_: GetCredentialCancellationException) {
      Result.failure(Exception("Sign-in dismissed"))
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      Result.failure(e)
    }
  }

  suspend fun signInWithGoogle(context: Context): Result<Unit> {
    val activity = context.findActivity() ?: return Result.failure(IllegalStateException("Unable to open Google Sign-In"))
    return try {
      val webClientId = context.getString(R.string.default_web_client_id)
      val option = GetSignInWithGoogleOption.Builder(webClientId).build()
      val request = GetCredentialRequest.Builder()
        .addCredentialOption(option)
        .build()
      val response = CredentialManager.create(activity).getCredential(activity, request)
      signInWithCredential(response.credential)
    } catch (_: GetCredentialCancellationException) {
      Result.failure(Exception("Google Sign-In was cancelled"))
    } catch (_: NoCredentialException) {
      Result.failure(Exception("No Google account found on this device"))
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      Result.failure(Exception(e.localizedMessage ?: "Google Sign-In failed"))
    }
  }

  private suspend fun signInWithCredential(credential: androidx.credentials.Credential): Result<Unit> {
    return if (credential is CustomCredential &&
      credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
    ) {
      val googleCred = GoogleIdTokenCredential.createFrom(credential.data)
      val firebaseCred = GoogleAuthProvider.getCredential(googleCred.idToken, null)
      Firebase.auth.signInWithCredential(firebaseCred).await()
      Result.success(Unit)
    } else {
      Result.failure(Exception("Unsupported sign-in credential"))
    }
  }

  suspend fun signOut(context: Context) {
    withContext(NonCancellable) {
      runCatching {
        CredentialManager.create(context).clearCredentialState(ClearCredentialStateRequest())
      }
      Firebase.auth.signOut()
    }
  }
}

@Composable
fun GoogleSignInButton(
  isLoading: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  label: String = "Continue with Google",
) {
  OutlinedButton(
    onClick = onClick,
    enabled = !isLoading,
    shape = RoundedCornerShape(14.dp),
    border = BorderStroke(1.5.dp, Slate200),
    colors = ButtonDefaults.outlinedButtonColors(
      containerColor = PureWhite,
      contentColor = Slate900,
    ),
    modifier = modifier
      .fillMaxWidth()
      .height(54.dp)
      .testTag("google_sign_in_button"),
  ) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.Center,
    ) {
      if (isLoading) {
        CircularProgressIndicator(
          modifier = Modifier.size(20.dp),
          strokeWidth = 2.dp,
          color = Saffron600,
        )
        Spacer(Modifier.width(12.dp))
        Text(
          text = "Signing in…",
          style = MaterialTheme.typography.titleMedium,
          fontWeight = FontWeight.SemiBold,
        )
      } else {
        Icon(
          imageVector = Icons.Filled.AccountCircle,
          contentDescription = "Google account icon",
          tint = Saffron600,
          modifier = Modifier.size(22.dp),
        )
        Spacer(Modifier.width(10.dp))
        Text(
          text = label,
          style = MaterialTheme.typography.titleMedium,
          fontWeight = FontWeight.SemiBold,
        )
      }
    }
  }
}
