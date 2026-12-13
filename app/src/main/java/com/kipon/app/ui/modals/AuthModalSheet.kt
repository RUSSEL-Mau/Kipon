package com.kipon.app.ui.modals

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.LockReset
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.kipon.app.data.engine.AuthSecurity
import com.kipon.app.data.model.RecoveryAccountInfo
import com.kipon.app.data.model.UserAccount
import com.kipon.app.ui.components.SeasonalPrimaryButton
import com.kipon.app.ui.theme.KiponMonoStyles
import com.kipon.app.ui.theme.LocalKiponPalette

private enum class AuthSheetMode {
    LOGIN,
    SIGN_UP,
    FORGOT_PASSWORD
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AuthModalSheet(
    reasonSubtitle: String = "Sign in to post cheap spots with photos and manage your listings.",
    onDismiss: () -> Unit,
    onAuthenticated: () -> Unit,
    onLogin: (email: String, password: String, onResult: (Result<UserAccount>) -> Unit) -> Unit,
    onRegister: (
        fullName: String,
        email: String,
        password: String,
        securityQuestion: String,
        securityAnswer: String,
        onResult: (Result<UserAccount>) -> Unit
    ) -> Unit,
    onLookupRecovery: (email: String, onResult: (Result<RecoveryAccountInfo>) -> Unit) -> Unit,
    onVerifyAnswer: (email: String, answer: String, onResult: (Boolean) -> Unit) -> Unit,
    onResetPassword: (email: String, newPassword: String, onResult: (Result<UserAccount>) -> Unit) -> Unit
) {
    val palette = LocalKiponPalette.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var mode by remember { mutableStateOf(AuthSheetMode.LOGIN) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var infoMessage by remember { mutableStateOf<String?>(null) }

    // Login state
    var loginEmail by remember { mutableStateOf("") }
    var loginPassword by remember { mutableStateOf("") }
    var showLoginPassword by remember { mutableStateOf(false) }

    // Sign Up state
    var regName by remember { mutableStateOf("") }
    var regEmail by remember { mutableStateOf("") }
    var regPassword by remember { mutableStateOf("") }
    var regConfirmPassword by remember { mutableStateOf("") }
    var showRegPassword by remember { mutableStateOf(false) }
    var regQuestion by remember { mutableStateOf(AuthSecurity.SECURITY_QUESTIONS.first()) }
    var regAnswer by remember { mutableStateOf("") }

    // Forgot Password state (1 = enter email, 2 = verify security Q or 6-digit code, 3 = set new password)
    var forgotStep by remember { mutableIntStateOf(1) }
    var forgotEmail by remember { mutableStateOf("") }
    var recoveryAccount by remember { mutableStateOf<RecoveryAccountInfo?>(null) }
    var answerInput by remember { mutableStateOf("") }
    var generatedCode by remember { mutableStateOf<String?>(null) }
    var codeInput by remember { mutableStateOf("") }
    var newPassword by remember { mutableStateOf("") }
    var confirmNewPassword by remember { mutableStateOf("") }
    var showNewPassword by remember { mutableStateOf(false) }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = palette.primary,
        unfocusedBorderColor = palette.border,
        focusedTextColor = palette.heading,
        unfocusedTextColor = palette.heading,
        cursorColor = palette.primary
    )

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = palette.cardEnd,
        contentColor = palette.body,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .navigationBarsPadding()
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    if (mode == AuthSheetMode.FORGOT_PASSWORD) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(palette.cardSubtle)
                                .border(0.8.dp, palette.border, CircleShape)
                                .clickable {
                                    mode = AuthSheetMode.LOGIN
                                    forgotStep = 1
                                    errorMessage = null
                                    infoMessage = null
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = "Back to sign in",
                                tint = palette.heading,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    } else {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(palette.primarySoft)
                                .border(0.8.dp, palette.primarySoftBorder, RoundedCornerShape(12.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Person,
                                contentDescription = null,
                                tint = palette.primary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    Column {
                        Text(
                            text = when (mode) {
                                AuthSheetMode.LOGIN -> "Sign in to Kipon"
                                AuthSheetMode.SIGN_UP -> "Create Kipon Account"
                                AuthSheetMode.FORGOT_PASSWORD -> "Reset Password"
                            },
                            style = MaterialTheme.typography.titleLarge,
                            color = palette.heading
                        )
                        Text(
                            text = when (mode) {
                                AuthSheetMode.LOGIN -> reasonSubtitle
                                AuthSheetMode.SIGN_UP -> "Post cheap spots with photos and save your profile."
                                AuthSheetMode.FORGOT_PASSWORD -> "Step $forgotStep of 3 · Recover your Kipon account"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.muted
                        )
                    }
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Rounded.Close, contentDescription = "Close", tint = palette.muted)
                }
            }

            // Segmented Switcher for Login / Sign Up
            if (mode != AuthSheetMode.FORGOT_PASSWORD) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(palette.cardSubtle)
                        .border(0.8.dp, palette.border, RoundedCornerShape(14.dp))
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    listOf(
                        AuthSheetMode.LOGIN to "Sign In",
                        AuthSheetMode.SIGN_UP to "Create Account"
                    ).forEach { (tabMode, label) ->
                        val active = mode == tabMode
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (active) palette.primary else Color.Transparent)
                                .clickable(role = Role.Tab) {
                                    mode = tabMode
                                    errorMessage = null
                                    infoMessage = null
                                }
                                .padding(vertical = 9.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                                color = if (active) palette.primaryText else palette.muted
                            )
                        }
                    }
                }
            }

            // Error or Info Banner
            errorMessage?.let { err ->
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFFF43F5E).copy(alpha = 0.14f))
                        .border(0.8.dp, Color(0xFFF43F5E).copy(alpha = 0.35f), RoundedCornerShape(12.dp))
                        .padding(horizontal = 12.dp, vertical = 9.dp)
                ) {
                    Text(
                        text = err,
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFFF43F5E),
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            infoMessage?.let { info ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFF10B981).copy(alpha = 0.14f))
                        .border(0.8.dp, Color(0xFF10B981).copy(alpha = 0.35f), RoundedCornerShape(12.dp))
                        .padding(horizontal = 12.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = null,
                        tint = Color(0xFF10B981),
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = info,
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFF10B981),
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            when (mode) {
                AuthSheetMode.LOGIN -> {
                    OutlinedTextField(
                        value = loginEmail,
                        onValueChange = {
                            loginEmail = it
                            errorMessage = null
                        },
                        label = { Text("Email address") },
                        placeholder = { Text("you@example.com") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        shape = RoundedCornerShape(14.dp),
                        colors = fieldColors,
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = loginPassword,
                        onValueChange = {
                            loginPassword = it
                            errorMessage = null
                        },
                        label = { Text("Password") },
                        singleLine = true,
                        visualTransformation = if (showLoginPassword) VisualTransformation.None else PasswordVisualTransformation(),
                        trailingIcon = {
                            IconButton(onClick = { showLoginPassword = !showLoginPassword }) {
                                Icon(
                                    imageVector = if (showLoginPassword) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                    contentDescription = "Toggle password",
                                    tint = palette.muted
                                )
                            }
                        },
                        shape = RoundedCornerShape(14.dp),
                        colors = fieldColors,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Use demo student account",
                            style = MaterialTheme.typography.labelSmall,
                            color = palette.muted,
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable {
                                    loginEmail = "student@kipon.app"
                                    loginPassword = "kipon2026"
                                    errorMessage = null
                                }
                                .padding(vertical = 4.dp)
                        )

                        Text(
                            text = "Forgot password?",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = palette.primary,
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable {
                                    forgotEmail = loginEmail
                                    forgotStep = 1
                                    recoveryAccount = null
                                    generatedCode = null
                                    codeInput = ""
                                    answerInput = ""
                                    errorMessage = null
                                    infoMessage = null
                                    mode = AuthSheetMode.FORGOT_PASSWORD
                                }
                                .padding(horizontal = 4.dp, vertical = 4.dp)
                        )
                    }

                    SeasonalPrimaryButton(
                        onClick = {
                            onLogin(loginEmail, loginPassword) { res ->
                                res.onSuccess {
                                    onAuthenticated()
                                    onDismiss()
                                }.onFailure {
                                    errorMessage = it.message ?: "Unable to sign in."
                                }
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "Sign In",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = palette.primaryText
                        )
                    }

                    // Helpful demo hint card
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(palette.cardSubtle)
                            .border(0.8.dp, palette.border, RoundedCornerShape(12.dp))
                            .padding(horizontal = 12.dp, vertical = 9.dp)
                    ) {
                        Text(
                            text = "Demo account: student@kipon.app · Password: kipon2026 (or switch to Create Account to register your own).",
                            style = MaterialTheme.typography.labelSmall,
                            color = palette.muted
                        )
                    }
                }

                AuthSheetMode.SIGN_UP -> {
                    OutlinedTextField(
                        value = regName,
                        onValueChange = { regName = it; errorMessage = null },
                        label = { Text("Full name") },
                        placeholder = { Text("e.g. Russel Mau") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        colors = fieldColors,
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = regEmail,
                        onValueChange = { regEmail = it; errorMessage = null },
                        label = { Text("Email address") },
                        placeholder = { Text("you@dorsu.edu.ph") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        shape = RoundedCornerShape(14.dp),
                        colors = fieldColors,
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = regPassword,
                        onValueChange = { regPassword = it; errorMessage = null },
                        label = { Text("Password (min 6 characters)") },
                        singleLine = true,
                        visualTransformation = if (showRegPassword) VisualTransformation.None else PasswordVisualTransformation(),
                        trailingIcon = {
                            IconButton(onClick = { showRegPassword = !showRegPassword }) {
                                Icon(
                                    imageVector = if (showRegPassword) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                    contentDescription = "Toggle password",
                                    tint = palette.muted
                                )
                            }
                        },
                        shape = RoundedCornerShape(14.dp),
                        colors = fieldColors,
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = regConfirmPassword,
                        onValueChange = { regConfirmPassword = it; errorMessage = null },
                        label = { Text("Confirm password") },
                        singleLine = true,
                        visualTransformation = if (showRegPassword) VisualTransformation.None else PasswordVisualTransformation(),
                        shape = RoundedCornerShape(14.dp),
                        colors = fieldColors,
                        modifier = Modifier.fillMaxWidth()
                    )

                    HorizontalDivider(color = palette.divider, thickness = 0.8.dp)

                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "Security question (for Forgot Password recovery)",
                            style = MaterialTheme.typography.labelMedium,
                            color = palette.heading
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(7.dp)
                        ) {
                            AuthSecurity.SECURITY_QUESTIONS.forEachIndexed { idx, q ->
                                val active = regQuestion == q
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(if (active) palette.primarySoft else palette.cardSubtle)
                                        .border(
                                            0.8.dp,
                                            if (active) palette.primary else palette.border,
                                            RoundedCornerShape(10.dp)
                                        )
                                        .clickable { regQuestion = q }
                                        .padding(horizontal = 10.dp, vertical = 7.dp)
                                ) {
                                    Text(
                                        text = "Q${idx + 1}: ${q.take(26)}…",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                                        color = if (active) palette.primary else palette.muted
                                    )
                                }
                            }
                        }
                        Text(
                            text = regQuestion,
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.primary,
                            fontWeight = FontWeight.Medium
                        )
                    }

                    OutlinedTextField(
                        value = regAnswer,
                        onValueChange = { regAnswer = it; errorMessage = null },
                        label = { Text("Your recovery answer") },
                        placeholder = { Text("e.g. Tapsilog") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        colors = fieldColors,
                        modifier = Modifier.fillMaxWidth()
                    )

                    SeasonalPrimaryButton(
                        onClick = {
                            if (regPassword != regConfirmPassword) {
                                errorMessage = "Passwords do not match."
                                return@SeasonalPrimaryButton
                            }
                            onRegister(regName, regEmail, regPassword, regQuestion, regAnswer) { res ->
                                res.onSuccess {
                                    onAuthenticated()
                                    onDismiss()
                                }.onFailure {
                                    errorMessage = it.message ?: "Could not create account."
                                }
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "Create Account & Sign In",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = palette.primaryText
                        )
                    }
                }

                AuthSheetMode.FORGOT_PASSWORD -> {
                    when (forgotStep) {
                        1 -> {
                            Text(
                                text = "Enter the email linked to your Kipon account so we can verify your identity.",
                                style = MaterialTheme.typography.bodySmall,
                                color = palette.body
                            )
                            OutlinedTextField(
                                value = forgotEmail,
                                onValueChange = { forgotEmail = it; errorMessage = null },
                                label = { Text("Registered email address") },
                                placeholder = { Text("student@kipon.app") },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                                shape = RoundedCornerShape(14.dp),
                                colors = fieldColors,
                                modifier = Modifier.fillMaxWidth()
                            )
                            SeasonalPrimaryButton(
                                onClick = {
                                    onLookupRecovery(forgotEmail) { res ->
                                        res.onSuccess { acct ->
                                            recoveryAccount = acct
                                            forgotStep = 2
                                            errorMessage = null
                                            infoMessage = null
                                        }.onFailure {
                                            errorMessage = it.message ?: "Account not found."
                                        }
                                    }
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(Icons.Rounded.LockReset, null, tint = palette.primaryText, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(7.dp))
                                Text(
                                    text = "Find Account",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = palette.primaryText
                                )
                            }
                        }

                        2 -> {
                            val acct = recoveryAccount
                            if (acct != null) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(palette.cardSubtle)
                                        .border(0.8.dp, palette.border, RoundedCornerShape(14.dp))
                                        .padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    Text(
                                        text = "Account found: ${acct.fullName}",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = palette.heading
                                    )
                                    Text(
                                        text = acct.email,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = palette.muted
                                    )
                                }

                                // Option A: Security Question
                                Text(
                                    text = "Option 1 · Answer your security question",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = palette.heading
                                )
                                Text(
                                    text = acct.securityQuestion,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = palette.primary
                                )
                                OutlinedTextField(
                                    value = answerInput,
                                    onValueChange = { answerInput = it; errorMessage = null },
                                    label = { Text("Security answer") },
                                    singleLine = true,
                                    shape = RoundedCornerShape(14.dp),
                                    colors = fieldColors,
                                    modifier = Modifier.fillMaxWidth()
                                )

                                SeasonalPrimaryButton(
                                    onClick = {
                                        onVerifyAnswer(acct.email, answerInput) { ok ->
                                            if (ok) {
                                                forgotStep = 3
                                                errorMessage = null
                                                infoMessage = "Identity verified! Set your new password below."
                                            } else {
                                                errorMessage = "That answer didn't match. Try again or use a 6-digit recovery code below."
                                            }
                                        }
                                    },
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = "Verify Security Answer",
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = palette.primaryText
                                    )
                                }

                                HorizontalDivider(color = palette.divider, thickness = 0.8.dp)

                                // Option B: Local 6-Digit Recovery Code
                                Text(
                                    text = "Option 2 · Forgot your security answer?",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = palette.heading
                                )

                                if (generatedCode == null) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(palette.cardSubtle)
                                            .border(0.8.dp, palette.border, RoundedCornerShape(12.dp))
                                            .clickable {
                                                val code = AuthSecurity.generateRecoveryCode()
                                                generatedCode = code
                                                errorMessage = null
                                                infoMessage = "Your on-device recovery code is $code"
                                            }
                                            .padding(vertical = 12.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Icon(Icons.Rounded.Key, null, tint = palette.primary, modifier = Modifier.size(16.dp))
                                            Text(
                                                text = "Generate 6-Digit Recovery Code",
                                                style = MaterialTheme.typography.labelMedium,
                                                fontWeight = FontWeight.SemiBold,
                                                color = palette.heading
                                            )
                                        }
                                    }
                                } else {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        OutlinedTextField(
                                            value = codeInput,
                                            onValueChange = { if (it.length <= 6) codeInput = it; errorMessage = null },
                                            label = { Text("Enter 6-digit code") },
                                            singleLine = true,
                                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                            textStyle = KiponMonoStyles.metricMedium.copy(color = palette.heading),
                                            shape = RoundedCornerShape(14.dp),
                                            colors = fieldColors,
                                            modifier = Modifier.weight(1f)
                                        )
                                        SeasonalPrimaryButton(
                                            onClick = {
                                                if (codeInput.trim() == generatedCode) {
                                                    forgotStep = 3
                                                    errorMessage = null
                                                    infoMessage = "Recovery code verified! Choose a new password."
                                                } else {
                                                    errorMessage = "Incorrect 6-digit code."
                                                }
                                            },
                                            minHeight = 52.dp
                                        ) {
                                            Text("Verify", color = palette.primaryText, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }
                        }

                        3 -> {
                            val acct = recoveryAccount
                            OutlinedTextField(
                                value = newPassword,
                                onValueChange = { newPassword = it; errorMessage = null },
                                label = { Text("New password (min 6 characters)") },
                                singleLine = true,
                                visualTransformation = if (showNewPassword) VisualTransformation.None else PasswordVisualTransformation(),
                                trailingIcon = {
                                    IconButton(onClick = { showNewPassword = !showNewPassword }) {
                                        Icon(
                                            imageVector = if (showNewPassword) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                            contentDescription = "Toggle password",
                                            tint = palette.muted
                                        )
                                    }
                                },
                                shape = RoundedCornerShape(14.dp),
                                colors = fieldColors,
                                modifier = Modifier.fillMaxWidth()
                            )

                            OutlinedTextField(
                                value = confirmNewPassword,
                                onValueChange = { confirmNewPassword = it; errorMessage = null },
                                label = { Text("Confirm new password") },
                                singleLine = true,
                                visualTransformation = if (showNewPassword) VisualTransformation.None else PasswordVisualTransformation(),
                                shape = RoundedCornerShape(14.dp),
                                colors = fieldColors,
                                modifier = Modifier.fillMaxWidth()
                            )

                            SeasonalPrimaryButton(
                                onClick = {
                                    if (newPassword.length < 6) {
                                        errorMessage = "New password must be at least 6 characters."
                                        return@SeasonalPrimaryButton
                                    }
                                    if (newPassword != confirmNewPassword) {
                                        errorMessage = "Passwords do not match."
                                        return@SeasonalPrimaryButton
                                    }
                                    val targetEmail = acct?.email ?: forgotEmail
                                    onResetPassword(targetEmail, newPassword) { res ->
                                        res.onSuccess {
                                            onAuthenticated()
                                            onDismiss()
                                        }.onFailure {
                                            errorMessage = it.message ?: "Could not update password."
                                        }
                                    }
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "Update Password & Sign In",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = palette.primaryText
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
