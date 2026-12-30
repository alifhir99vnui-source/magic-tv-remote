package com.aluqabi.cinema.ui.auth

import android.content.Context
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.credentials.CredentialManager
import androidx.credentials.GetCredentialRequest
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.aluqabi.cinema.config.AppConfig
import com.aluqabi.cinema.ui.i18n.AppStrings
import com.aluqabi.cinema.ui.theme.CinemaBackground
import com.aluqabi.cinema.ui.theme.CinemaInfoBlue
import com.aluqabi.cinema.ui.theme.CinemaRed
import com.aluqabi.cinema.ui.theme.CinemaSurface
import com.aluqabi.cinema.ui.theme.CinemaSurfaceBorder
import com.aluqabi.cinema.ui.theme.CinemaSurfaceElevated
import com.aluqabi.cinema.ui.theme.TextMuted
import com.aluqabi.cinema.ui.theme.TextPrimary
import com.aluqabi.cinema.ui.theme.TextSecondary
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import kotlinx.coroutines.launch

@Composable
fun AuthScreen(
    viewModel: AuthViewModel,
    strings: AppStrings,
    onToggleLanguage: () -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var showPassword by remember { mutableStateOf(false) }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    Box(modifier = Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color(0xFF1A0608), CinemaBackground, CinemaBackground)))) {
        Column(
            modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp, vertical = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                OutlinedButton(onClick = onToggleLanguage, border = BorderStroke(1.dp, CinemaSurfaceBorder), shape = RoundedCornerShape(20.dp)) {
                    Icon(Icons.Rounded.Public, contentDescription = null, tint = TextSecondary, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(if (strings.isArabic) "English" else "العربية", color = TextPrimary, fontSize = 12.sp)
                }
            }
            Spacer(Modifier.height(12.dp))
            Box(modifier = Modifier.size(64.dp).background(CinemaRed.copy(alpha = 0.16f), RoundedCornerShape(18.dp)), contentAlignment = Alignment.Center) {
                Icon(Icons.Rounded.Movie, contentDescription = null, tint = CinemaRed, modifier = Modifier.size(34.dp))
            }
            Spacer(Modifier.height(14.dp))
            Text(strings.appName, style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.ExtraBold, color = TextPrimary)
            Spacer(Modifier.height(6.dp))
            Text(strings.authSubtitle, style = MaterialTheme.typography.bodyMedium, color = TextSecondary, textAlign = TextAlign.Center)
            Spacer(Modifier.height(24.dp))

            Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = CinemaSurface), border = BorderStroke(1.dp, CinemaSurfaceBorder), shape = RoundedCornerShape(20.dp)) {
                Column(modifier = Modifier.padding(18.dp)) {
                    val tabs = listOf(AuthTab.SIGN_IN to strings.tabSignIn, AuthTab.SIGN_UP to strings.tabSignUp)
                    TabRow(
                        selectedTabIndex = tabs.indexOfFirst { it.first == state.activeTab },
                        containerColor = CinemaSurfaceElevated,
                        contentColor = TextPrimary,
                        indicator = { tabPositions ->
                            val idx = tabs.indexOfFirst { it.first == state.activeTab }
                            TabRowDefaults.SecondaryIndicator(Modifier.tabIndicatorOffset(tabPositions[idx]), color = CinemaRed)
                        }
                    ) {
                        tabs.forEach { (tab, label) ->
                            Tab(selected = state.activeTab == tab, onClick = { viewModel.selectTab(tab) }, text = { Text(label, fontSize = 13.sp, fontWeight = if (state.activeTab == tab) FontWeight.Bold else FontWeight.Medium, color = if (state.activeTab == tab) TextPrimary else TextSecondary) })
                        }
                    }
                    Spacer(Modifier.height(18.dp))

                    val errorMsg = if (strings.isArabic) state.errorAr else state.errorEn
                    if (!errorMsg.isNullOrBlank()) {
                        Box(Modifier.fillMaxWidth().background(CinemaRed.copy(alpha = 0.14f), RoundedCornerShape(10.dp)).padding(12.dp)) {
                            Text(errorMsg, color = Color(0xFFFF8A8A), fontSize = 13.sp, fontWeight = FontWeight.Medium)
                        }
                        Spacer(Modifier.height(12.dp))
                    }
                    val infoMsg = if (strings.isArabic) state.infoAr else state.infoEn
                    if (!infoMsg.isNullOrBlank()) {
                        Box(Modifier.fillMaxWidth().background(CinemaInfoBlue.copy(alpha = 0.14f), RoundedCornerShape(10.dp)).padding(12.dp)) {
                            Text(infoMsg, color = Color(0xFF93C5FD), fontSize = 13.sp, fontWeight = FontWeight.Medium)
                        }
                        Spacer(Modifier.height(12.dp))
                    }

                    when (state.activeTab) {
                        AuthTab.SIGN_IN -> {
                            AuthTextField(state.email, viewModel::updateEmail, strings.email, Icons.Rounded.Email, KeyboardType.Email)
                            Spacer(Modifier.height(12.dp))
                            AuthTextField(state.password, viewModel::updatePassword, strings.password, Icons.Rounded.Lock, isPassword = !showPassword, trailingIcon = {
                                IconButton(onClick = { showPassword = !showPassword }) { Icon(if (showPassword) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility, null, tint = TextSecondary) }
                            })
                            Spacer(Modifier.height(18.dp))
                            PrimaryAuthButton(strings.signInBtn, state.isLoading, viewModel::submitEmailSignIn)
                        }
                        AuthTab.SIGN_UP -> {
                            AuthTextField(state.name, viewModel::updateName, strings.fullName, Icons.Rounded.Person)
                            Spacer(Modifier.height(12.dp))
                            AuthTextField(state.email, viewModel::updateEmail, strings.email, Icons.Rounded.Email, KeyboardType.Email)
                            Spacer(Modifier.height(12.dp))
                            AuthTextField(state.password, viewModel::updatePassword, strings.password, Icons.Rounded.Lock, isPassword = !showPassword, trailingIcon = {
                                IconButton(onClick = { showPassword = !showPassword }) { Icon(if (showPassword) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility, null, tint = TextSecondary) }
                            })
                            Spacer(Modifier.height(4.dp))
                            Text(strings.passwordHint, color = TextMuted, fontSize = 11.sp)
                            Spacer(Modifier.height(12.dp))
                            AuthTextField(state.confirmPassword, viewModel::updateConfirmPassword, strings.confirmPassword, Icons.Rounded.Lock, isPassword = !showPassword)
                            Spacer(Modifier.height(18.dp))
                            PrimaryAuthButton(strings.createAccountBtn, state.isLoading, viewModel::submitEmailSignUp)
                        }
                    }

                    Spacer(Modifier.height(20.dp))
                    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        HorizontalDivider(modifier = Modifier.weight(1f), color = CinemaSurfaceBorder)
                        Text(strings.orContinueWith, color = TextMuted, fontSize = 12.sp, modifier = Modifier.padding(horizontal = 10.dp))
                        HorizontalDivider(modifier = Modifier.weight(1f), color = CinemaSurfaceBorder)
                    }
                    Spacer(Modifier.height(14.dp))
                    OutlinedButton(
                        onClick = { launchGoogleSignIn(context, viewModel, strings) { scope.launch { it() } } },
                        modifier = Modifier.fillMaxWidth().height(48.dp),
                        border = BorderStroke(1.dp, CinemaSurfaceBorder),
                        colors = ButtonDefaults.outlinedButtonColors(containerColor = CinemaSurfaceElevated),
                        shape = RoundedCornerShape(12.dp),
                        enabled = AppConfig.isGoogleSignInConfigured && !state.isLoading && !state.oauthPending
                    ) {
                        Icon(Icons.Rounded.AccountCircle, null, tint = Color(0xFFEA4335), modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(10.dp))
                        Text(strings.continueWithGoogle, color = TextPrimary, fontWeight = FontWeight.SemiBold)
                    }
                    Spacer(Modifier.height(10.dp))
                    OutlinedButton(
                        onClick = viewModel::signInWithFacebook,
                        modifier = Modifier.fillMaxWidth().height(48.dp),
                        border = BorderStroke(1.dp, Color(0xFF1877F2).copy(alpha = 0.55f)),
                        colors = ButtonDefaults.outlinedButtonColors(containerColor = Color(0xFF1877F2).copy(alpha = 0.14f)),
                        shape = RoundedCornerShape(12.dp),
                        enabled = AppConfig.isFacebookSignInConfigured && !state.isLoading && !state.oauthPending
                    ) {
                        Icon(Icons.Rounded.Public, null, tint = Color(0xFF60A5FA), modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(10.dp))
                        Text(strings.continueWithFacebook, color = TextPrimary, fontWeight = FontWeight.SemiBold)
                    }
                    if (state.oauthPending) {
                        Spacer(Modifier.height(12.dp))
                        Text(strings.oauthWaiting, color = TextMuted, fontSize = 12.sp, textAlign = TextAlign.Center)
                        Spacer(Modifier.height(8.dp))
                        OutlinedButton(
                            onClick = viewModel::cancelOAuth,
                            modifier = Modifier.fillMaxWidth().height(44.dp),
                            border = BorderStroke(1.dp, CinemaSurfaceBorder),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(strings.cancel, color = TextPrimary, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
        }
    }
}

private fun launchGoogleSignIn(context: Context, viewModel: AuthViewModel, strings: AppStrings, launch: (suspend () -> Unit) -> Unit) {
    if (!AppConfig.isGoogleSignInConfigured) {
        viewModel.reportError("لم يتم إعداد Google Web Client ID", "Google Web Client ID is not configured")
        return
    }
    launch {
        viewModel.beginGoogleSignIn()
        try {
            val credentialManager = CredentialManager.create(context)
            val googleIdOption = GetGoogleIdOption.Builder()
                .setFilterByAuthorizedAccounts(false)
                .setServerClientId(AppConfig.GOOGLE_WEB_CLIENT_ID)
                .build()
            val request = GetCredentialRequest.Builder().addCredentialOption(googleIdOption).build()
            val result = credentialManager.getCredential(context, request)
            val googleCred = GoogleIdTokenCredential.createFrom(result.credential.data)
            viewModel.signInWithGoogleIdToken(googleCred.idToken)
        } catch (e: Exception) {
            if (isGoogleSignInCancellation(e)) {
                viewModel.cancelGoogleSignIn()
                return@launch
            }
            val (arError, enError) = googleSignInError(e)
            viewModel.reportError(arError, enError)
        }
    }
}

private fun isGoogleSignInCancellation(e: Exception): Boolean {
    val raw = e.message.orEmpty()
    val typeName = e::class.java.simpleName
    return typeName.contains("Cancellation", ignoreCase = true) ||
        raw.contains("cancelled", ignoreCase = true) ||
        raw.contains("canceled", ignoreCase = true)
}

private fun googleSignInError(e: Exception): Pair<String, String> {
    val raw = e.message.orEmpty()
    val misconfigured = raw.contains("28444") ||
        raw.contains("DEVELOPER_ERROR", ignoreCase = true) ||
        raw.contains("Developer console", ignoreCase = true)
    return if (misconfigured) {
        "فشل تسجيل الدخول بجوجل: إعداد Google Cloud غير مكتمل. أضف الحزمة com.aluqabi.cinema وبصمة SHA-1 لمفتاح التوقيع كـ Android OAuth Client في نفس مشروع GOOGLE_WEB_CLIENT_ID، ثم أعد المحاولة." to
            "Google sign-in failed: Google Cloud is not configured. Add package com.aluqabi.cinema with the signing SHA-1 as an Android OAuth client in the same project as GOOGLE_WEB_CLIENT_ID, then retry."
    } else {
        "فشل تسجيل الدخول بجوجل: $raw" to "Google sign-in failed: $raw"
    }
}

@Composable
private fun AuthTextField(value: String, onValueChange: (String) -> Unit, label: String, leadingIcon: androidx.compose.ui.graphics.vector.ImageVector, keyboardType: KeyboardType = KeyboardType.Text, isPassword: Boolean = false, trailingIcon: (@Composable () -> Unit)? = null) {
    OutlinedTextField(
        value = value, onValueChange = onValueChange, label = { Text(label, fontSize = 13.sp) },
        leadingIcon = { Icon(leadingIcon, null, tint = TextSecondary) }, trailingIcon = trailingIcon, singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        visualTransformation = if (isPassword) PasswordVisualTransformation() else VisualTransformation.None,
        shape = RoundedCornerShape(12.dp),
        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = CinemaRed, unfocusedBorderColor = CinemaSurfaceBorder, focusedContainerColor = CinemaSurfaceElevated, unfocusedContainerColor = CinemaSurfaceElevated, focusedTextColor = TextPrimary, unfocusedTextColor = TextPrimary, focusedLabelColor = CinemaRed, unfocusedLabelColor = TextSecondary),
        modifier = Modifier.fillMaxWidth()
    )
}

@Composable
private fun PrimaryAuthButton(text: String, isLoading: Boolean, onClick: () -> Unit) {
    Button(onClick = onClick, enabled = !isLoading, colors = ButtonDefaults.buttonColors(containerColor = CinemaRed), shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth().height(50.dp)) {
        if (isLoading) CircularProgressIndicator(color = TextPrimary, strokeWidth = 2.dp, modifier = Modifier.size(22.dp))
        else Text(text, color = TextPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold)
    }
}
