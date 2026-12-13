package com.kipon.app.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddAPhoto
import androidx.compose.material.icons.rounded.Animation
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.FileDownload
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextFieldColors
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.kipon.app.data.engine.AuthSecurity
import com.kipon.app.data.model.UserAccount
import com.kipon.app.ui.KiponUiState
import com.kipon.app.ui.components.KiponGlassPanel
import com.kipon.app.ui.components.SeasonalPrimaryButton
import com.kipon.app.ui.theme.KiponMonoStyles
import com.kipon.app.ui.theme.LocalKiponPalette
import java.io.File

@Composable
fun ProfileHeroAndEditorSection(
    state: KiponUiState,
    fieldColors: TextFieldColors,
    onOpenAccountAuth: () -> Unit,
    onLogout: () -> Unit,
    onUpdateProfile: (
        fullName: String,
        bio: String,
        schoolOrCity: String,
        avatarUri: Uri?,
        onResult: (Result<UserAccount>) -> Unit
    ) -> Unit,
    onChangePassword: (
        currentPassword: String,
        newPassword: String,
        onResult: (Result<Unit>) -> Unit
    ) -> Unit,
    onUpdateSecurityQuestion: (
        question: String,
        answer: String,
        onResult: (Result<Unit>) -> Unit
    ) -> Unit,
    onToggleSpotVerified: (String) -> Unit,
    onDeleteSpot: (String) -> Unit
) {
    val palette = LocalKiponPalette.current
    val user = state.currentUser

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        if (user == null) {
            // Guest Profile Card
            KiponGlassPanel(isHero = true, modifier = Modifier.fillMaxWidth()) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .clip(CircleShape)
                            .background(palette.primarySoft)
                            .border(1.dp, palette.primarySoftBorder, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Rounded.Person, null, tint = palette.primary, modifier = Modifier.size(28.dp))
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Guest Profile", style = MaterialTheme.typography.titleLarge, color = palette.heading)
                        Text(
                            "Sign in or create an account to edit your profile, upload an avatar, post Saver Spots with photos, and comment.",
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.muted
                        )
                    }
                }
                Spacer(Modifier.height(14.dp))
                SeasonalPrimaryButton(
                    onClick = onOpenAccountAuth,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Sign In / Create Account",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = palette.primaryText
                    )
                }
            }
        } else {
            // Signed-in Profile Hero + Avatar Picker
            var pendingAvatarUri by remember(user.id) { mutableStateOf<Uri?>(null) }
            var fullNameDraft by remember(user.id, user.fullName) { mutableStateOf(user.fullName) }
            var schoolDraft by remember(user.id, user.schoolOrCity) { mutableStateOf(user.schoolOrCity) }
            var bioDraft by remember(user.id, user.bio) { mutableStateOf(user.bio) }
            var profileFeedback by remember { mutableStateOf<String?>(null) }

            val avatarPicker = rememberLauncherForActivityResult(
                contract = ActivityResultContracts.PickVisualMedia()
            ) { uri ->
                if (uri != null) {
                    pendingAvatarUri = uri
                    onUpdateProfile(fullNameDraft, bioDraft, schoolDraft, uri) { res ->
                        profileFeedback = res.fold(
                            onSuccess = { "Profile photo updated!" },
                            onFailure = { it.message ?: "Could not update photo." }
                        )
                    }
                }
            }

            val mySpotsCount = remember(state.saverSpots, user.id) {
                state.saverSpots.count { it.authorUserId == user.id }
            }
            val myCommentsCount = remember(state.spotComments, user.id) {
                state.spotComments.count { it.authorUserId == user.id }
            }

            val savedAvatarFile = remember(user.avatarPhotoPath) {
                user.avatarPhotoPath?.takeIf { it.isNotBlank() }?.let { File(it) }?.takeIf { it.exists() }
            }

            val initials = remember(user.fullName) {
                user.fullName.trim().split(Regex("\\s+"))
                    .filter { it.isNotBlank() }
                    .take(2)
                    .joinToString("") { it.first().uppercase() }
                    .ifBlank { "KP" }
            }

            KiponGlassPanel(isHero = true, modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // Tappable Avatar with Camera Badge
                    Box(
                        modifier = Modifier
                            .size(68.dp)
                            .clickable(role = Role.Button) {
                                avatarPicker.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            }
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(CircleShape)
                                .background(palette.primarySoft)
                                .border(1.5.dp, palette.primary, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            when {
                                pendingAvatarUri != null -> AsyncImage(
                                    model = pendingAvatarUri,
                                    contentDescription = "Profile photo",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                                savedAvatarFile != null -> AsyncImage(
                                    model = savedAvatarFile,
                                    contentDescription = "Profile photo",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                                else -> Text(
                                    text = initials,
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = palette.primary
                                )
                            }
                        }
                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .size(24.dp)
                                .clip(CircleShape)
                                .background(palette.primary)
                                .border(1.5.dp, palette.cardEnd, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AddAPhoto,
                                contentDescription = "Change avatar",
                                tint = palette.primaryText,
                                modifier = Modifier.size(13.dp)
                            )
                        }
                    }

                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = user.fullName,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = palette.heading,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f, fill = false)
                            )
                            val badgeColor = if (user.isAdmin) Color(0xFFF59E0B) else Color(0xFF10B981)
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(7.dp))
                                    .background(badgeColor.copy(alpha = 0.16f))
                                    .padding(horizontal = 7.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = if (user.isAdmin) "ADMIN" else "Member",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = badgeColor
                                )
                            }
                        }
                        Text(
                            text = user.email,
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.muted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (user.schoolOrCity.isNotBlank()) {
                            Text(
                                text = user.schoolOrCity,
                                style = MaterialTheme.typography.labelSmall,
                                color = palette.primary,
                                maxLines = 1
                            )
                        }
                    }
                }

                Spacer(Modifier.height(14.dp))
                HorizontalDivider(color = palette.divider, thickness = 0.8.dp)
                Spacer(Modifier.height(10.dp))

                // Personal Activity Stats Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text("Spots posted", style = MaterialTheme.typography.labelSmall, color = palette.muted)
                        Text("$mySpotsCount", style = KiponMonoStyles.metricMedium, color = palette.heading)
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Comments", style = MaterialTheme.typography.labelSmall, color = palette.muted)
                        Text("$myCommentsCount", style = KiponMonoStyles.metricMedium, color = palette.heading)
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text("Expenses logged", style = MaterialTheme.typography.labelSmall, color = palette.muted)
                        Text("${state.expenses.size}", style = KiponMonoStyles.metricMedium, color = palette.primary)
                    }
                }

                Spacer(Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 42.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(palette.cardSubtle)
                            .border(0.8.dp, palette.border, RoundedCornerShape(12.dp))
                            .clickable(role = Role.Button, onClick = onOpenAccountAuth)
                            .padding(horizontal = 10.dp, vertical = 9.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("Switch Account", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold, color = palette.heading)
                    }
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 42.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xFFF43F5E).copy(alpha = 0.13f))
                            .border(0.8.dp, Color(0xFFF43F5E).copy(alpha = 0.35f), RoundedCornerShape(12.dp))
                            .clickable(role = Role.Button, onClick = onLogout)
                            .padding(horizontal = 10.dp, vertical = 9.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("Sign Out", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = Color(0xFFF43F5E))
                    }
                }
            }

            // Edit Profile Information Card
            KiponGlassPanel(modifier = Modifier.fillMaxWidth()) {
                Text("Edit Profile Details", style = MaterialTheme.typography.titleMedium, color = palette.heading)
                Text(
                    "Update your display name, campus/city, and short bio shown on your account.",
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.muted
                )
                Spacer(Modifier.height(10.dp))

                OutlinedTextField(
                    value = fullNameDraft,
                    onValueChange = { fullNameDraft = it; profileFeedback = null },
                    label = { Text("Display name") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = schoolDraft,
                    onValueChange = { schoolDraft = it; profileFeedback = null },
                    label = { Text("School / campus / city") },
                    placeholder = { Text("e.g. DOrSU · Mati City") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = bioDraft,
                    onValueChange = { bioDraft = it; profileFeedback = null },
                    label = { Text("Short bio") },
                    placeholder = { Text("e.g. Hunting cheap student meals & saving for finals") },
                    minLines = 2,
                    maxLines = 3,
                    shape = RoundedCornerShape(12.dp),
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth()
                )

                profileFeedback?.let { msg ->
                    Spacer(Modifier.height(8.dp))
                    Text(msg, style = MaterialTheme.typography.labelSmall, color = Color(0xFF10B981), fontWeight = FontWeight.SemiBold)
                }

                Spacer(Modifier.height(12.dp))
                SeasonalPrimaryButton(
                    onClick = {
                        onUpdateProfile(fullNameDraft, bioDraft, schoolDraft, null) { res ->
                            profileFeedback = res.fold(
                                onSuccess = { "Profile details saved!" },
                                onFailure = { it.message ?: "Unable to save profile." }
                            )
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Save Profile", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = palette.primaryText)
                }
            }

            // Password & Recovery Security Card
            ProfileSecurityCard(
                user = user,
                fieldColors = fieldColors,
                onChangePassword = onChangePassword,
                onUpdateSecurityQuestion = onUpdateSecurityQuestion
            )

            // Admin Control Panel (Visible ONLY to Admin account)
            if (user.isAdmin) {
                AdminControlPanelCard(
                    state = state,
                    onToggleSpotVerified = onToggleSpotVerified,
                    onDeleteSpot = onDeleteSpot
                )
            }
        }
    }
}

@Composable
private fun ProfileSecurityCard(
    user: UserAccount,
    fieldColors: TextFieldColors,
    onChangePassword: (String, String, (Result<Unit>) -> Unit) -> Unit,
    onUpdateSecurityQuestion: (String, String, (Result<Unit>) -> Unit) -> Unit
) {
    val palette = LocalKiponPalette.current
    var currentPw by remember { mutableStateOf("") }
    var newPw by remember { mutableStateOf("") }
    var confirmPw by remember { mutableStateOf("") }
    var showPw by remember { mutableStateOf(false) }
    var pwMessage by remember { mutableStateOf<Pair<Boolean, String>?>(null) }

    var selectedQ by remember(user.securityQuestion) { mutableStateOf(user.securityQuestion) }
    var answerDraft by remember { mutableStateOf("") }
    var qMessage by remember { mutableStateOf<Pair<Boolean, String>?>(null) }

    KiponGlassPanel(modifier = Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(palette.primarySoft)
                    .border(0.8.dp, palette.primarySoftBorder, RoundedCornerShape(10.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Rounded.Lock, null, tint = palette.primary, modifier = Modifier.size(16.dp))
            }
            Column {
                Text("Password & Recovery Security", style = MaterialTheme.typography.titleMedium, color = palette.heading)
                Text("Protected with salted SHA-256 hashing on-device.", style = MaterialTheme.typography.bodySmall, color = palette.muted)
            }
        }

        Spacer(Modifier.height(12.dp))
        Text("Change Password", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold, color = palette.heading)
        Spacer(Modifier.height(6.dp))

        OutlinedTextField(
            value = currentPw,
            onValueChange = { currentPw = it; pwMessage = null },
            label = { Text("Current password") },
            singleLine = true,
            visualTransformation = if (showPw) VisualTransformation.None else PasswordVisualTransformation(),
            trailingIcon = {
                IconButton(onClick = { showPw = !showPw }) {
                    Icon(if (showPw) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility, null, tint = palette.muted)
                }
            },
            shape = RoundedCornerShape(12.dp),
            colors = fieldColors,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(
            value = newPw,
            onValueChange = { newPw = it; pwMessage = null },
            label = { Text("New password (min 6 chars)") },
            singleLine = true,
            visualTransformation = if (showPw) VisualTransformation.None else PasswordVisualTransformation(),
            shape = RoundedCornerShape(12.dp),
            colors = fieldColors,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(
            value = confirmPw,
            onValueChange = { confirmPw = it; pwMessage = null },
            label = { Text("Confirm new password") },
            singleLine = true,
            visualTransformation = if (showPw) VisualTransformation.None else PasswordVisualTransformation(),
            shape = RoundedCornerShape(12.dp),
            colors = fieldColors,
            modifier = Modifier.fillMaxWidth()
        )

        pwMessage?.let { (ok, text) ->
            Spacer(Modifier.height(6.dp))
            Text(text, style = MaterialTheme.typography.labelSmall, color = if (ok) Color(0xFF10B981) else Color(0xFFF43F5E), fontWeight = FontWeight.Medium)
        }

        Spacer(Modifier.height(10.dp))
        SeasonalPrimaryButton(
            onClick = {
                if (newPw != confirmPw) {
                    pwMessage = false to "New passwords do not match."
                    return@SeasonalPrimaryButton
                }
                onChangePassword(currentPw, newPw) { res ->
                    res.onSuccess {
                        currentPw = ""
                        newPw = ""
                        confirmPw = ""
                        pwMessage = true to "Password updated!"
                    }.onFailure {
                        pwMessage = false to (it.message ?: "Unable to update password.")
                    }
                }
            },
            enabled = currentPw.isNotBlank() && newPw.length >= 6,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Update Password", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = palette.primaryText)
        }

        Spacer(Modifier.height(14.dp))
        HorizontalDivider(color = palette.divider)
        Spacer(Modifier.height(12.dp))

        Text("Forgot-Password Recovery Question", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold, color = palette.heading)
        Spacer(Modifier.height(6.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            AuthSecurity.SECURITY_QUESTIONS.forEachIndexed { idx, q ->
                val active = selectedQ == q
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (active) palette.primarySoft else palette.cardSubtle)
                        .border(0.8.dp, if (active) palette.primary else palette.border, RoundedCornerShape(10.dp))
                        .clickable { selectedQ = q }
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Text("Q${idx + 1}", style = MaterialTheme.typography.labelSmall, fontWeight = if (active) FontWeight.Bold else FontWeight.Medium, color = if (active) palette.primary else palette.muted)
                }
            }
        }
        Spacer(Modifier.height(5.dp))
        Text(selectedQ, style = MaterialTheme.typography.bodySmall, color = palette.primary)
        Spacer(Modifier.height(6.dp))
        OutlinedTextField(
            value = answerDraft,
            onValueChange = { answerDraft = it; qMessage = null },
            label = { Text("New recovery answer") },
            placeholder = { Text("Enter answer to save") },
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            colors = fieldColors,
            modifier = Modifier.fillMaxWidth()
        )
        qMessage?.let { (ok, text) ->
            Spacer(Modifier.height(6.dp))
            Text(text, style = MaterialTheme.typography.labelSmall, color = if (ok) Color(0xFF10B981) else Color(0xFFF43F5E), fontWeight = FontWeight.Medium)
        }
        Spacer(Modifier.height(8.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = 44.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(palette.cardSubtle)
                .border(0.8.dp, palette.border, RoundedCornerShape(12.dp))
                .clickable(enabled = answerDraft.trim().length >= 2) {
                    onUpdateSecurityQuestion(selectedQ, answerDraft) { res ->
                        res.onSuccess {
                            answerDraft = ""
                            qMessage = true to "Security question & answer updated!"
                        }.onFailure {
                            qMessage = false to (it.message ?: "Unable to update question.")
                        }
                    }
                }
                .padding(vertical = 10.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "Save Recovery Question",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = if (answerDraft.trim().length >= 2) palette.heading else palette.muted
            )
        }
    }
}

@Composable
fun AdminControlPanelCard(
    state: KiponUiState,
    onToggleSpotVerified: (String) -> Unit,
    onDeleteSpot: (String) -> Unit
) {
    val palette = LocalKiponPalette.current
    KiponGlassPanel(modifier = Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color(0xFFF59E0B).copy(alpha = 0.16f))
                    .border(0.8.dp, Color(0xFFF59E0B).copy(alpha = 0.4f), RoundedCornerShape(10.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Rounded.Shield, null, tint = Color(0xFFF59E0B), modifier = Modifier.size(18.dp))
            }
            Column {
                Text("Admin Control Panel", style = MaterialTheme.typography.titleMedium, color = palette.heading)
                Text(
                    "${state.registeredUsers.size} accounts · ${state.saverSpots.size} spots · ${state.spotComments.size} comments",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color(0xFFF59E0B),
                    fontWeight = FontWeight.SemiBold
                )
            }
        }

        Spacer(Modifier.height(12.dp))
        Text("Registered Accounts", style = MaterialTheme.typography.labelMedium, color = palette.muted)
        Spacer(Modifier.height(6.dp))

        state.registeredUsers.forEachIndexed { idx, acct ->
            if (idx > 0) HorizontalDivider(color = palette.divider, thickness = 0.6.dp)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 7.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(acct.fullName, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold, color = palette.heading)
                    Text(acct.email, style = MaterialTheme.typography.labelSmall, color = palette.muted)
                }
                val c = if (acct.isAdmin) Color(0xFFF59E0B) else palette.muted
                Text(
                    text = if (acct.isAdmin) "ADMIN" else "Member",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = c
                )
            }
        }

        Spacer(Modifier.height(10.dp))
        HorizontalDivider(color = palette.divider)
        Spacer(Modifier.height(10.dp))
        Text("Saver Spots Moderation", style = MaterialTheme.typography.labelMedium, color = palette.muted)
        Spacer(Modifier.height(6.dp))

        state.saverSpots.forEachIndexed { idx, spot ->
            if (idx > 0) HorizontalDivider(color = palette.divider, thickness = 0.6.dp)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 7.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                    Text(spot.title, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold, color = palette.heading, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text("By ${spot.authorName} · ${spot.locationLabel}", style = MaterialTheme.typography.labelSmall, color = palette.muted, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = { onToggleSpotVerified(spot.id) }, modifier = Modifier.size(36.dp)) {
                        Icon(
                            imageVector = Icons.Rounded.Verified,
                            contentDescription = "Toggle verify",
                            tint = if (spot.isVerifiedDeal) Color(0xFF10B981) else palette.muted,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    IconButton(onClick = { onDeleteSpot(spot.id) }, modifier = Modifier.size(36.dp)) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteOutline,
                            contentDescription = "Delete spot",
                            tint = Color(0xFFF43F5E),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun AppPreferencesAndDataCards(
    state: KiponUiState,
    onSetReducedMotion: (Boolean) -> Unit,
    onSetHideBalances: (Boolean) -> Unit,
    onExportCsv: () -> String,
    onClearChat: () -> Unit,
    onResetDemoData: () -> Unit
) {
    val palette = LocalKiponPalette.current
    val context = LocalContext.current

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // Motion & Privacy Preferences
        KiponGlassPanel(modifier = Modifier.fillMaxWidth()) {
            Text("Experience & Privacy", style = MaterialTheme.typography.titleMedium, color = palette.heading)
            Text("Customize animation comfort and on-screen balance visibility.", style = MaterialTheme.typography.bodySmall, color = palette.muted)
            Spacer(Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f).padding(end = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(Icons.Rounded.Animation, null, tint = palette.primary, modifier = Modifier.size(20.dp))
                    Column {
                        Text("Reduced Motion", style = MaterialTheme.typography.titleSmall, color = palette.heading)
                        Text("Pauses floating seasonal particles to save battery.", style = MaterialTheme.typography.bodySmall, color = palette.muted)
                    }
                }
                Switch(
                    checked = state.reducedMotion,
                    onCheckedChange = onSetReducedMotion,
                    colors = SwitchDefaults.colors(checkedThumbColor = palette.primaryText, checkedTrackColor = palette.primary)
                )
            }

            Spacer(Modifier.height(10.dp))
            HorizontalDivider(color = palette.divider)
            Spacer(Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f).padding(end = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = if (state.hideBalances) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                        contentDescription = null,
                        tint = palette.primary,
                        modifier = Modifier.size(20.dp)
                    )
                    Column {
                        Text("Privacy Mode (Hide Balances)", style = MaterialTheme.typography.titleSmall, color = palette.heading)
                        Text("Masks your Safe-to-Spend vault amount in public.", style = MaterialTheme.typography.bodySmall, color = palette.muted)
                    }
                }
                Switch(
                    checked = state.hideBalances,
                    onCheckedChange = onSetHideBalances,
                    colors = SwitchDefaults.colors(checkedThumbColor = palette.primaryText, checkedTrackColor = palette.primary)
                )
            }
        }

        // Data, Export & Storage Card
        KiponGlassPanel(modifier = Modifier.fillMaxWidth()) {
            Text("Data & Storage", style = MaterialTheme.typography.titleMedium, color = palette.heading)
            Text(
                "All budget entries, splits, accounts, and Saver Spots are stored privately on your device.",
                style = MaterialTheme.typography.bodySmall,
                color = palette.muted
            )
            Spacer(Modifier.height(12.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 46.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(palette.primarySoft)
                    .border(0.8.dp, palette.primarySoftBorder, RoundedCornerShape(12.dp))
                    .clickable(role = Role.Button) {
                        val csv = onExportCsv()
                        val share = Intent(Intent.ACTION_SEND).apply {
                            type = "text/csv"
                            putExtra(Intent.EXTRA_SUBJECT, "Kipon Expense Export")
                            putExtra(Intent.EXTRA_TEXT, csv)
                        }
                        runCatching { context.startActivity(Intent.createChooser(share, "Export Kipon CSV")) }
                    }
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                    Icon(Icons.Rounded.FileDownload, null, tint = palette.primary, modifier = Modifier.size(18.dp))
                    Column {
                        Text("Export Expenses to CSV", style = MaterialTheme.typography.labelLarge, color = palette.heading)
                        Text("${state.expenses.size} transactions ready to share", style = MaterialTheme.typography.labelSmall, color = palette.muted)
                    }
                }
                Text("Share →", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = palette.primary)
            }

            Spacer(Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = 44.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(palette.cardSubtle)
                        .border(0.8.dp, palette.border, RoundedCornerShape(12.dp))
                        .clickable(role = Role.Button, onClick = onClearChat)
                        .padding(horizontal = 10.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(Icons.Rounded.DeleteSweep, null, tint = palette.muted, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(5.dp))
                    Text("Clear AI Chat", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.SemiBold, color = palette.heading)
                }

                Row(
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = 44.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(palette.cardSubtle)
                        .border(0.8.dp, palette.border, RoundedCornerShape(12.dp))
                        .clickable(role = Role.Button, onClick = onResetDemoData)
                        .padding(horizontal = 10.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(Icons.Rounded.Refresh, null, tint = palette.muted, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(5.dp))
                    Text("Reset Sample", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.SemiBold, color = palette.heading)
                }
            }
        }

        // About Kipon Card
        KiponGlassPanel(modifier = Modifier.fillMaxWidth()) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Rounded.Info, null, tint = palette.primary, modifier = Modifier.size(18.dp))
                Text("About Kipon", style = MaterialTheme.typography.titleMedium, color = palette.heading)
            }
            Spacer(Modifier.height(8.dp))
            AboutRow("App Version", "1.0.0 (Native Android)")
            HorizontalDivider(color = palette.divider, thickness = 0.6.dp)
            AboutRow("Active Season Engine", "${state.seasonId.displayName} (Automatic)")
            HorizontalDivider(color = palette.divider, thickness = 0.6.dp)
            AboutRow("Local Database", "Room SQLite v5 + DataStore")
            HorizontalDivider(color = palette.divider, thickness = 0.6.dp)
            AboutRow("AI Status", if (state.isLiveAiActive) "Live Gemini Connected" else "Offline Demo Mode")
        }
    }
}

@Composable
private fun AboutRow(label: String, value: String) {
    val palette = LocalKiponPalette.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 7.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, style = MaterialTheme.typography.bodySmall, color = palette.muted)
        Text(value, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold, color = palette.heading)
    }
}
