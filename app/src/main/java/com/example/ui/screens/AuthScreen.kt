package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AlternateEmail
import androidx.compose.material.icons.rounded.ChatBubble
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.model.UserProfile
import com.example.ui.components.AvatarArtwork
import com.example.ui.theme.CharcoalSurface
import com.example.ui.theme.CyberBlue
import com.example.ui.theme.CyberBlueContainer
import com.example.ui.theme.DeepObsidian
import com.example.ui.theme.ElevatedCard
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.InkTertiary
import com.example.ui.theme.MatteBlack
import com.example.ui.theme.SnapCrimson
import com.example.ui.theme.SubtleBorder

@Composable
fun AuthScreen(
    existingUsers: List<UserProfile>,
    errorMessage: String?,
    onClearError: () -> Unit,
    onSignUp: (name: String, username: String, email: String, password: String) -> Unit,
    onSignIn: (identifier: String, password: String) -> Unit,
    onQuickSwitch: (String) -> Unit
) {
    var isSignUp by remember { mutableStateOf(existingUsers.isEmpty()) }
    var name by remember { mutableStateOf("") }
    var username by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = CyberBlue,
        unfocusedBorderColor = SubtleBorder,
        focusedContainerColor = DeepObsidian,
        unfocusedContainerColor = DeepObsidian,
        focusedTextColor = InkPrimary,
        unfocusedTextColor = InkPrimary,
        focusedLeadingIconColor = CyberBlue,
        unfocusedLeadingIconColor = InkTertiary,
        cursorColor = CyberBlue
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MatteBlack)
            .statusBarsPadding()
            .imePadding(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 440.dp)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Friendly warm brand mark
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(CyberBlueContainer)
                    .border(1.dp, CyberBlue.copy(alpha = 0.4f), RoundedCornerShape(20.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.ChatBubble,
                    contentDescription = "Textit",
                    tint = CyberBlue,
                    modifier = Modifier.size(30.dp)
                )
            }
            Spacer(Modifier.height(14.dp))
            Text(
                text = "Textit",
                style = MaterialTheme.typography.displaySmall,
                color = InkPrimary
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = if (isSignUp) "Create your account to start snapping with friends." else "Sign back in to catch up with your circle.",
                style = MaterialTheme.typography.bodyMedium,
                color = InkSecondary,
                textAlign = TextAlign.Center
            )

            Spacer(Modifier.height(24.dp))

            // Sign In / Create Account segmented toggle
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(CharcoalSurface)
                    .border(1.dp, SubtleBorder, RoundedCornerShape(14.dp))
                    .padding(4.dp)
            ) {
                listOf(true to "Create Account", false to "Sign In").forEach { (tabIsSignUp, label) ->
                    val active = isSignUp == tabIsSignUp
                    Box(
                        modifier = Modifier
                            .testTag(if (tabIsSignUp) "auth_tab_signup" else "auth_tab_signin")
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (active) ElevatedCard else MatteBlack.copy(alpha = 0f))
                            .clickable {
                                isSignUp = tabIsSignUp
                                onClearError()
                            }
                            .padding(vertical = 11.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelLarge,
                            color = if (active) InkPrimary else InkSecondary
                        )
                    }
                }
            }

            Spacer(Modifier.height(18.dp))

            // Form card
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .background(CharcoalSurface)
                    .border(1.dp, SubtleBorder, RoundedCornerShape(22.dp))
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                AnimatedVisibility(visible = isSignUp) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        OutlinedTextField(
                            value = name,
                            onValueChange = { name = it; onClearError() },
                            label = { Text("Name") },
                            placeholder = { Text("Your name") },
                            singleLine = true,
                            leadingIcon = { Icon(Icons.Rounded.Person, contentDescription = null) },
                            shape = RoundedCornerShape(14.dp),
                            colors = fieldColors,
                            modifier = Modifier.fillMaxWidth().testTag("auth_name_input")
                        )
                        OutlinedTextField(
                            value = username,
                            onValueChange = { username = it; onClearError() },
                            label = { Text("Username") },
                            placeholder = { Text("alex.morgan") },
                            singleLine = true,
                            leadingIcon = { Icon(Icons.Rounded.AlternateEmail, contentDescription = null) },
                            shape = RoundedCornerShape(14.dp),
                            colors = fieldColors,
                            modifier = Modifier.fillMaxWidth().testTag("auth_username_input")
                        )
                    }
                }

                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it; onClearError() },
                    label = { Text(if (isSignUp) "Email" else "Email or Username") },
                    placeholder = { Text(if (isSignUp) "you@example.com" else "Email or @username") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                    leadingIcon = { Icon(Icons.Rounded.Email, contentDescription = null) },
                    shape = RoundedCornerShape(14.dp),
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth().testTag("auth_email_input")
                )

                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it; onClearError() },
                    label = { Text("Password") },
                    placeholder = { Text(if (isSignUp) "At least 6 characters" else "Enter password") },
                    singleLine = true,
                    visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    leadingIcon = { Icon(Icons.Rounded.Lock, contentDescription = null) },
                    trailingIcon = {
                        IconButton(onClick = { passwordVisible = !passwordVisible }) {
                            Icon(
                                if (passwordVisible) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                contentDescription = if (passwordVisible) "Hide password" else "Show password",
                                tint = InkSecondary
                            )
                        }
                    },
                    shape = RoundedCornerShape(14.dp),
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth().testTag("auth_password_input")
                )

                if (!errorMessage.isNullOrBlank()) {
                    Text(
                        text = errorMessage,
                        style = MaterialTheme.typography.bodySmall,
                        color = SnapCrimson,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(SnapCrimson.copy(alpha = 0.12f))
                            .padding(horizontal = 12.dp, vertical = 8.dp)
                    )
                }

                Spacer(Modifier.height(2.dp))

                Button(
                    onClick = {
                        if (isSignUp) onSignUp(name, username, email, password)
                        else onSignIn(email, password)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CyberBlue, contentColor = MatteBlack),
                    shape = RoundedCornerShape(14.dp),
                    contentPadding = PaddingValues(vertical = 14.dp),
                    modifier = Modifier.fillMaxWidth().testTag("auth_submit_button")
                ) {
                    Text(
                        text = if (isSignUp) "Create Account" else "Sign In",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                    )
                }
            }

            // Saved accounts on this device (for quick switching)
            if (existingUsers.isNotEmpty()) {
                Spacer(Modifier.height(24.dp))
                Text(
                    text = "Saved on this device",
                    style = MaterialTheme.typography.labelMedium,
                    color = InkTertiary
                )
                Spacer(Modifier.height(10.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(existingUsers, key = { it.id }) { u ->
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .clip(RoundedCornerShape(16.dp))
                                .background(CharcoalSurface)
                                .border(1.dp, SubtleBorder, RoundedCornerShape(16.dp))
                                .clickable { onQuickSwitch(u.id) }
                                .padding(horizontal = 14.dp, vertical = 10.dp)
                        ) {
                            AvatarArtwork(
                                config = u.avatar,
                                modifier = Modifier.size(44.dp).border(1.dp, SubtleBorder, CircleShape)
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(u.name.substringBefore(" "), style = MaterialTheme.typography.labelMedium, color = InkPrimary)
                            Text(u.username, style = MaterialTheme.typography.labelSmall, color = InkTertiary)
                        }
                    }
                }
            }

            Spacer(Modifier.height(18.dp))
            Text(
                text = "Accounts are stored privately on this device.",
                style = MaterialTheme.typography.bodySmall,
                color = InkTertiary
            )
        }
    }
}
