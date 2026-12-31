package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import coil.compose.AsyncImage
import com.example.R
import com.example.data.attemptAutoSignIn
import com.example.data.onFacebookSignInClicked
import com.example.data.onGoogleSignInClicked
import com.example.data.startPhoneVerification
import com.example.data.verifyPhoneOtpCode
import com.example.ui.theme.ElectricPurple
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonMagenta
import com.example.ui.theme.NeonRed
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.PlumSurface
import com.example.ui.theme.PlumSurfaceElevated
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun AuthScreen(
    onAuthSuccess: () -> Unit,
    autoAttemptSignIn: Boolean = false,
    insideShell: Boolean = false,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    var activeLoadingProvider by remember { mutableStateOf<String?>(null) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var showPhoneDialog by remember { mutableStateOf(false) }

    val isLoading = activeLoadingProvider != null

    if (autoAttemptSignIn) {
        LaunchedEffect(Unit) {
            attemptAutoSignIn(
                context = context,
                credentialManager = credentialManager,
                scope = scope,
                onAuthSuccess = onAuthSuccess,
                onUnauthenticated = {},
            )
        }
    }

    val previewBg = if (LocalInspectionMode.current) painterResource(R.drawable.img_startok_auth_bg) else null
    val previewEmblem = if (LocalInspectionMode.current) painterResource(R.drawable.img_startok_icon_fg) else null

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBlack),
    ) {
        AsyncImage(
            model = R.drawable.img_startok_auth_bg,
            contentDescription = null,
            placeholder = previewBg,
            error = previewBg,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            ObsidianBlack.copy(alpha = 0.55f),
                            ObsidianBlack.copy(alpha = 0.78f),
                            ObsidianBlack.copy(alpha = 0.96f),
                        )
                    )
                ),
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(if (insideShell) WindowInsets.statusBars else WindowInsets.safeDrawing)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 16.dp)
                .widthIn(max = 480.dp)
                .align(Alignment.TopCenter),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Top,
        ) {
            AsyncImage(
                model = R.drawable.img_startok_icon_fg,
                contentDescription = "StarTok emblem",
                placeholder = previewEmblem,
                error = previewEmblem,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(76.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .border(
                        width = 1.5.dp,
                        brush = Brush.linearGradient(listOf(ElectricPurple, NeonCyan, NeonMagenta)),
                        shape = RoundedCornerShape(22.dp),
                    ),
            )
            Spacer(Modifier.height(10.dp))
            Text(
                text = "StarTok",
                style = MaterialTheme.typography.displayLarge,
                color = TextPrimary,
                fontWeight = FontWeight.Bold,
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = "Create vertical stories, go LIVE with your community, and earn securely.",
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary,
                textAlign = TextAlign.Center,
            )

            Spacer(Modifier.height(18.dp))

            // Primary auth option: Google Sign-In via Credential Manager + Firebase Auth
            Button(
                onClick = {
                    errorMessage = null
                    activeLoadingProvider = "google"
                    onGoogleSignInClicked(
                        context = context,
                        credentialManager = credentialManager,
                        scope = scope,
                        onAuthSuccess = {
                            activeLoadingProvider = null
                            onAuthSuccess()
                        },
                        onAuthError = { msg ->
                            activeLoadingProvider = null
                            errorMessage = msg
                        },
                        onAuthCancelled = {
                            activeLoadingProvider = null
                            errorMessage = "Sign-in was cancelled. Tap Continue with Google to try again."
                        },
                    )
                },
                enabled = !isLoading,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("google_sign_in_button"),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.White,
                    contentColor = Color(0xFF100A1F),
                ),
            ) {
                if (activeLoadingProvider == "google") {
                    CircularProgressIndicator(
                        modifier = Modifier.size(22.dp),
                        color = ElectricPurple,
                        strokeWidth = 2.5.dp,
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .size(24.dp)
                            .clip(RoundedCornerShape(999.dp))
                            .background(ElectricPurple.copy(alpha = 0.14f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = "G",
                            style = MaterialTheme.typography.titleMedium,
                            color = ElectricPurple,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                    Spacer(Modifier.width(10.dp))
                    Text(
                        text = "Continue with Google",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }

            Spacer(Modifier.height(14.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                HorizontalDivider(modifier = Modifier.weight(1f), color = TextMuted.copy(alpha = 0.35f))
                Text(text = "OR", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                HorizontalDivider(modifier = Modifier.weight(1f), color = TextMuted.copy(alpha = 0.35f))
            }
            Spacer(Modifier.height(14.dp))

            // Facebook OAuth via Firebase Auth web OAuth flow (requires Facebook enabled in Firebase Console)
            Button(
                onClick = {
                    errorMessage = null
                    activeLoadingProvider = "facebook"
                    onFacebookSignInClicked(
                        context = context,
                        scope = scope,
                        onAuthSuccess = {
                            activeLoadingProvider = null
                            onAuthSuccess()
                        },
                        onAuthError = { msg ->
                            activeLoadingProvider = null
                            errorMessage = msg
                        },
                        onAuthCancelled = {
                            activeLoadingProvider = null
                            errorMessage = "Facebook sign-in was cancelled."
                        },
                    )
                },
                enabled = !isLoading,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("facebook_sign_in_button"),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF1877F2),
                    contentColor = Color.White,
                ),
            ) {
                if (activeLoadingProvider == "facebook") {
                    CircularProgressIndicator(
                        modifier = Modifier.size(22.dp),
                        color = Color.White,
                        strokeWidth = 2.5.dp,
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .size(24.dp)
                            .clip(RoundedCornerShape(999.dp))
                            .background(Color.White.copy(alpha = 0.22f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = "f",
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                    Spacer(Modifier.width(10.dp))
                    Text(
                        text = "Continue with Facebook",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }

            Spacer(Modifier.height(12.dp))

            // Phone Number OTP via Firebase Auth PhoneAuthProvider
            OutlinedButton(
                onClick = {
                    errorMessage = null
                    showPhoneDialog = true
                },
                enabled = !isLoading,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("phone_sign_in_button"),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.2.dp, NeonCyan.copy(alpha = 0.7f)),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = PlumSurfaceElevated.copy(alpha = 0.72f),
                    contentColor = TextPrimary,
                ),
            ) {
                Icon(
                    imageVector = Icons.Filled.Phone,
                    contentDescription = "Phone OTP sign-in",
                    tint = NeonCyan,
                    modifier = Modifier.size(20.dp),
                )
                Spacer(Modifier.width(10.dp))
                Text(
                    text = "Continue with Phone (OTP)",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                )
            }

            if (!errorMessage.isNullOrBlank()) {
                Spacer(Modifier.height(12.dp))
                Surface(
                    color = NeonRed.copy(alpha = 0.14f),
                    border = BorderStroke(1.dp, NeonRed.copy(alpha = 0.5f)),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    SelectionContainer {
                        Text(
                            text = errorMessage ?: "",
                            color = NeonRed,
                            style = MaterialTheme.typography.bodyMedium,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(14.dp),
                        )
                    }
                }
            }

            Spacer(Modifier.height(20.dp))

            var showOtherMethods by remember { mutableStateOf(false) }
            Surface(
                color = PlumSurface.copy(alpha = 0.86f),
                border = BorderStroke(1.dp, ElectricPurple.copy(alpha = 0.3f)),
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.weight(1f),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Shield,
                                contentDescription = null,
                                tint = NeonCyan,
                                modifier = Modifier.size(18.dp),
                            )
                            Text(
                                text = "Firebase & Provider Setup",
                                style = MaterialTheme.typography.labelLarge,
                                color = TextPrimary,
                            )
                        }
                        TextButton(
                            onClick = { showOtherMethods = !showOtherMethods },
                            modifier = Modifier.testTag("toggle_auth_setup_info"),
                        ) {
                            Text(
                                text = if (showOtherMethods) "Hide" else "Setup Info",
                                color = NeonCyan,
                                style = MaterialTheme.typography.labelLarge,
                            )
                        }
                    }

                    Text(
                        text = "Google Sign-In works immediately in AI Studio. Facebook & Phone OTP require enabling those providers in Firebase Console.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary,
                    )

                    if (showOtherMethods) {
                        ProviderSetupStep(
                            icon = Icons.Filled.Public,
                            name = "Facebook OAuth (Firebase)",
                            detail = "Create a Meta App, add Firebase's OAuth redirect URI, then enable Facebook in Firebase Console → Authentication → Sign-in method (gen-lang-client-0164071479).",
                        )
                        ProviderSetupStep(
                            icon = Icons.Filled.Phone,
                            name = "Phone OTP (Firebase)",
                            detail = "Enable Phone Auth in Firebase Console with Play Integrity / reCAPTCHA and ensure your signing SHA-1 & SHA-256 are registered.",
                        )
                        ProviderSetupStep(
                            icon = Icons.Filled.Email,
                            name = "Email & GitHub APK Config",
                            detail = "Package: com.aistudio.startok.vxqrmk. For GitHub APK builds, add GOOGLE_SERVICES_JSON_BASE64 and DEBUG_KEYSTORE_BASE64 in GitHub Secrets.",
                        )
                    }
                }
            }

            Spacer(Modifier.height(14.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Icon(
                    imageVector = Icons.Filled.Lock,
                    contentDescription = null,
                    tint = TextMuted,
                    modifier = Modifier.size(14.dp),
                )
                Text(
                    text = "Secured by Firebase Auth & Firestore rules",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextMuted,
                )
            }
        }
    }

    if (showPhoneDialog) {
        PhoneOtpAuthDialog(
            onDismiss = { showPhoneDialog = false },
            onAuthSuccess = {
                showPhoneDialog = false
                onAuthSuccess()
            },
        )
    }
}

@Composable
private fun PhoneOtpAuthDialog(
    onDismiss: () -> Unit,
    onAuthSuccess: () -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var phoneInput by remember { mutableStateOf("+92") }
    var otpInput by remember { mutableStateOf("") }
    var verificationId by remember { mutableStateOf<String?>(null) }
    var isBusy by remember { mutableStateOf(false) }
    var dialogError by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = { if (!isBusy) onDismiss() },
        containerColor = PlumSurface,
        titleContentColor = TextPrimary,
        textContentColor = TextSecondary,
        title = {
            Text(
                text = if (verificationId == null) "Phone Number Sign-In" else "Enter 6-Digit OTP",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                if (verificationId == null) {
                    Text(
                        text = "Include your country code (for example +923001234567). Firebase will send a real SMS verification code.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary,
                    )
                    OutlinedTextField(
                        value = phoneInput,
                        onValueChange = { phoneInput = it },
                        label = { Text("Phone number") },
                        placeholder = { Text("+923001234567") },
                        singleLine = true,
                        enabled = !isBusy,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = NeonCyan,
                            unfocusedBorderColor = ElectricPurple.copy(alpha = 0.45f),
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary,
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("phone_number_input"),
                    )
                } else {
                    Text(
                        text = "Enter the 6-digit code sent to $phoneInput.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary,
                    )
                    OutlinedTextField(
                        value = otpInput,
                        onValueChange = { value ->
                            otpInput = value.filter { it.isDigit() }.take(6)
                        },
                        label = { Text("OTP code") },
                        placeholder = { Text("123456") },
                        singleLine = true,
                        enabled = !isBusy,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = NeonCyan,
                            unfocusedBorderColor = ElectricPurple.copy(alpha = 0.45f),
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary,
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("phone_otp_input"),
                    )
                    TextButton(
                        onClick = {
                            verificationId = null
                            otpInput = ""
                            dialogError = null
                        },
                        enabled = !isBusy,
                        modifier = Modifier.testTag("change_phone_number_button"),
                    ) {
                        Text("Change phone number", color = NeonCyan)
                    }
                }

                if (!dialogError.isNullOrBlank()) {
                    Text(
                        text = dialogError ?: "",
                        color = NeonRed,
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    dialogError = null
                    isBusy = true
                    val activeVerificationId = verificationId
                    if (activeVerificationId == null) {
                        startPhoneVerification(
                            context = context,
                            rawPhoneNumber = phoneInput,
                            scope = scope,
                            onCodeSent = { vId ->
                                isBusy = false
                                verificationId = vId
                            },
                            onAuthSuccess = {
                                isBusy = false
                                onAuthSuccess()
                            },
                            onError = { msg ->
                                isBusy = false
                                dialogError = msg
                            },
                        )
                    } else {
                        verifyPhoneOtpCode(
                            context = context,
                            verificationId = activeVerificationId,
                            smsCode = otpInput,
                            scope = scope,
                            onAuthSuccess = {
                                isBusy = false
                                onAuthSuccess()
                            },
                            onAuthError = { msg ->
                                isBusy = false
                                dialogError = msg
                            },
                        )
                    }
                },
                enabled = !isBusy,
                colors = ButtonDefaults.buttonColors(
                    containerColor = ElectricPurple,
                    contentColor = Color.White,
                ),
                modifier = Modifier.testTag("phone_otp_submit_button"),
            ) {
                if (isBusy) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        color = Color.White,
                        strokeWidth = 2.dp,
                    )
                } else {
                    Text(if (verificationId == null) "Send OTP" else "Verify & Sign In")
                }
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                enabled = !isBusy,
                modifier = Modifier.testTag("phone_otp_cancel_button"),
            ) {
                Text("Cancel", color = TextSecondary)
            }
        },
    )
}

@Composable
private fun ProviderSetupStep(
    icon: ImageVector,
    name: String,
    detail: String,
) {
    Surface(
        color = PlumSurfaceElevated.copy(alpha = 0.72f),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = name,
                tint = ElectricPurple,
                modifier = Modifier.size(18.dp),
            )
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = name,
                    style = MaterialTheme.typography.labelLarge,
                    color = TextPrimary,
                )
                Text(
                    text = detail,
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary,
                )
            }
        }
    }
}
