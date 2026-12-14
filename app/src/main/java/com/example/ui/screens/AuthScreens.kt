package com.example.ui.screens

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.GTranslate
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PersonOutline
import androidx.compose.material.icons.filled.Policy
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.NoCredentialException
import com.example.R
import com.example.model.NoirBackdropTheme
import com.example.ui.components.DossierCaseFileCard
import com.example.ui.components.FingerprintLoadingSpinner
import com.example.ui.components.HomeNoirBackdrop
import com.example.ui.components.LocalNoirTapFeedback
import com.example.ui.components.NoirPrimaryButton
import com.example.ui.components.SherlockCaseCrackerLogo
import com.example.ui.theme.NoirAmber
import com.example.ui.theme.SpecialEliteFontFamily
import com.example.viewmodel.CloudLinkConflict
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.Firebase
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.auth
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

tailrec fun Context?.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

object GoogleSignInHelper {
    suspend fun signInInteractive(context: Context): Result<Unit> {
        val activity = context.findActivity()
            ?: return Result.failure(IllegalStateException("Activity context unavailable for Google Sign-In."))
        val webClientId = context.getString(R.string.default_web_client_id)
        if (webClientId.isBlank()) {
            return Result.failure(IllegalStateException("Missing default_web_client_id."))
        }
        return try {
            val credentialManager = CredentialManager.create(activity)
            val option = GetSignInWithGoogleOption.Builder(webClientId).build()
            val request = GetCredentialRequest.Builder()
                .addCredentialOption(option)
                .build()
            val result = credentialManager.getCredential(activity, request)
            val credential = result.credential
            if (credential is CustomCredential &&
                credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
            ) {
                val googleCred = GoogleIdTokenCredential.createFrom(credential.data)
                val firebaseCred = GoogleAuthProvider.getCredential(googleCred.idToken, null)
                Firebase.auth.signInWithCredential(firebaseCred).await()
                Result.success(Unit)
            } else {
                Result.failure(IllegalStateException("Unexpected credential type returned."))
            }
        } catch (e: GetCredentialCancellationException) {
            Result.failure(e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun attemptSilentSignIn(context: Context) {
        if (Firebase.auth.currentUser != null) return
        val activity = context.findActivity() ?: return
        val webClientId = context.getString(R.string.default_web_client_id)
        if (webClientId.isBlank()) return
        try {
            val credentialManager = CredentialManager.create(activity)
            val option = GetGoogleIdOption.Builder()
                .setServerClientId(webClientId)
                .setFilterByAuthorizedAccounts(true)
                .setAutoSelectEnabled(true)
                .build()
            val request = GetCredentialRequest.Builder()
                .addCredentialOption(option)
                .build()
            val result = credentialManager.getCredential(activity, request)
            val credential = result.credential
            if (credential is CustomCredential &&
                credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
            ) {
                val googleCred = GoogleIdTokenCredential.createFrom(credential.data)
                val firebaseCred = GoogleAuthProvider.getCredential(googleCred.idToken, null)
                Firebase.auth.signInWithCredential(firebaseCred).await()
            }
        } catch (_: NoCredentialException) {
            // No prior authorized account
        } catch (_: GetCredentialCancellationException) {
            // Ignored
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            // Silent check non-fatal
        }
    }

    suspend fun clearCredentialCache(context: Context) {
        try {
            CredentialManager.create(context).clearCredentialState(ClearCredentialStateRequest())
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            // Safe ignore on sign-out
        }
    }
}

@Composable
fun NoirLoginScreen(
    onContinueWithGuest: () -> Unit,
    onShowFacebookSetup: () -> Unit,
    onOpenPrivacyPolicy: () -> Unit,
    onOpenChallengeLink: () -> Unit,
    onSignInError: (String) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var isSigningIn by remember { mutableStateOf(false) }

    val infinite = rememberInfiniteTransition(label = "login_logo")
    val pulse by infinite.animateFloat(
        initialValue = 0.94f,
        targetValue = 1.06f,
        animationSpec = infiniteRepeatable(tween(2200), RepeatMode.Reverse),
        label = "pulse"
    )
    val sweep by infinite.animateFloat(
        initialValue = -14f,
        targetValue = 14f,
        animationSpec = infiniteRepeatable(tween(2800, easing = LinearEasing), RepeatMode.Reverse),
        label = "sweep"
    )

    Box(modifier = Modifier.fillMaxSize()) {
        HomeNoirBackdrop(backdropTheme = NoirBackdropTheme.CITY_RAIN)

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 24.dp)
                .widthIn(max = 520.dp)
                .align(Alignment.Center)
        ) {
            // Sherlock Detective Logo + Fingerprint Spinner below it
            SherlockCaseCrackerLogo(
                emblemSize = 132.dp,
                titleFontSize = 28.sp,
                fadeInSlowly = true
            )

            Spacer(Modifier.height(14.dp))
            FingerprintLoadingSpinner(sizeDp = 50.dp)
            Spacer(Modifier.height(10.dp))

            Text(
                text = "NOIR DETECTIVE BUREAU",
                fontFamily = SpecialEliteFontFamily,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.85f)
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = "Crack daily mysteries, eliminate suspects, and climb the global detective ranks.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )

            Spacer(Modifier.height(22.dp))

            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.90f)
                ),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                shape = MaterialTheme.shapes.large,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.padding(20.dp)
                ) {
                    NoirPrimaryButton(
                        text = if (isSigningIn) "Connecting to Bureau..." else "Continue with Google",
                        enabled = !isSigningIn,
                        testTag = "login_google_button",
                        modifier = Modifier.fillMaxWidth(),
                        leadingIcon = {
                            if (isSigningIn) {
                                CircularProgressIndicator(
                                    strokeWidth = 2.dp,
                                    color = MaterialTheme.colorScheme.onPrimary,
                                    modifier = Modifier.size(18.dp)
                                )
                            } else {
                                Icon(Icons.Default.AccountCircle, contentDescription = null)
                            }
                        },
                        onClick = {
                            isSigningIn = true
                            scope.launch {
                                val res = GoogleSignInHelper.signInInteractive(context)
                                isSigningIn = false
                                res.onFailure { err ->
                                    if (err !is GetCredentialCancellationException) {
                                        onSignInError(err.localizedMessage ?: "Google Sign-In failed.")
                                    }
                                }
                            }
                        }
                    )

                    Button(
                        onClick = onShowFacebookSetup,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF1877F2),
                            contentColor = Color.White
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("login_facebook_button")
                    ) {
                        Icon(Icons.Default.Shield, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Continue with Facebook", style = MaterialTheme.typography.titleMedium)
                    }

                    val tapFeedback = LocalNoirTapFeedback.current
                    OutlinedButton(
                        onClick = {
                            tapFeedback()
                            onContinueWithGuest()
                        },
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("login_guest_button")
                    ) {
                        Icon(Icons.Default.PersonOutline, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text("Play as Guest", style = MaterialTheme.typography.titleMedium)
                    }
                }
            }

            Spacer(Modifier.height(16.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TextButton(
                    onClick = onOpenPrivacyPolicy,
                    modifier = Modifier.testTag("login_privacy_policy_button")
                ) {
                    Icon(Icons.Default.Policy, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Privacy Policy")
                }
                TextButton(
                    onClick = onOpenChallengeLink,
                    modifier = Modifier.testTag("login_challenge_link_button")
                ) {
                    Text("Challenge Link")
                }
            }
        }
    }
}

@Composable
fun PrivacyPolicyScreen(
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 640.dp)
                .align(Alignment.TopCenter)
                .padding(16.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("privacy_back_button")) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                }
                Spacer(Modifier.width(6.dp))
                Text("Privacy Policy", style = MaterialTheme.typography.headlineMedium)
            }

            Spacer(Modifier.height(12.dp))

            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
            ) {
                PolicySection(
                    title = "1. Minimal Official Sign-In Data",
                    body = "Case Cracker uses official Google Identity Services via Jetpack Credential Manager. We never collect or store passwords. When you sign in, we only request your basic profile name, email, and user ID."
                )
                PolicySection(
                    title = "2. Guest Mode & Device Storage",
                    body = "Playing as a Guest stores your detective progress, coins, streaks, and settings locally on your device using Android DataStore. You can link a Google account anytime in Settings to back up your progress to the cloud."
                )
                PolicySection(
                    title = "3. Public Leaderboards & Safety",
                    body = "Only your detective codename, avatar, frame, rank, and game stats appear on public leaderboards. Your email address is never shared publicly. You can hide your region from your public profile in Profile settings."
                )
                PolicySection(
                    title = "4. Account Deletion",
                    body = "You have full control over your data. Open Profile or Settings and tap 'Delete My Account' to permanently erase your cloud profile, leaderboard entry, and local progress."
                )
                Spacer(Modifier.height(24.dp))
            }
        }
    }
}

@Composable
private fun PolicySection(title: String, body: String) {
    DossierCaseFileCard(
        showConfidentialStamp = false,
        showPaperClip = false,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(title, fontFamily = SpecialEliteFontFamily, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
            Spacer(Modifier.height(6.dp))
            Text(body, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
fun CloudLinkConflictDialog(
    conflict: CloudLinkConflict,
    onChooseCloud: () -> Unit,
    onChooseDevice: () -> Unit
) {
    AlertDialog(
        onDismissRequest = { /* Mandatory decision */ },
        title = { Text("Cloud Save Found", style = MaterialTheme.typography.headlineMedium) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    "Load saved progress or keep this device's progress?",
                    style = MaterialTheme.typography.bodyLarge
                )
                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text("Cloud Account", style = MaterialTheme.typography.labelLarge, color = NoirAmber)
                        Text(
                            "${conflict.cloudState.codename} • ${conflict.cloudState.fullRankTitle} • ${conflict.cloudState.totalSolved} Solved • ${conflict.cloudState.coins} Coins",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text("This Device (Guest)", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.secondary)
                        Text(
                            "${conflict.deviceState.codename} • ${conflict.deviceState.fullRankTitle} • ${conflict.deviceState.totalSolved} Solved • ${conflict.deviceState.coins} Coins",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onChooseCloud,
                modifier = Modifier.testTag("conflict_load_cloud_button")
            ) {
                Text("Load Cloud Save")
            }
        },
        dismissButton = {
            OutlinedButton(
                onClick = onChooseDevice,
                modifier = Modifier.testTag("conflict_keep_device_button")
            ) {
                Text("Keep Device")
            }
        }
    )
}

@Composable
fun FacebookSetupDialog(
    onDismiss: () -> Unit,
    onUseGoogleInstead: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = { Icon(Icons.Default.Lock, contentDescription = null, tint = NoirAmber) },
        title = { Text("Facebook Login Setup Required") },
        text = {
            Text(
                "Facebook Login requires adding your Meta App ID & App Secret in Firebase Console -> Authentication -> Sign-in method -> Facebook, plus the Facebook Android SDK. You can sign in immediately with Google or Play as Guest right now.",
                style = MaterialTheme.typography.bodyMedium
            )
        },
        confirmButton = {
            Button(onClick = {
                onDismiss()
                onUseGoogleInstead()
            }) {
                Text("Continue with Google")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Close")
            }
        }
    )
}
