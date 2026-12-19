package com.example.ui.screens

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Face
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.model.AvatarMood
import com.example.model.UserProfile
import com.example.ui.components.AvatarArtwork
import com.example.ui.components.AvatarMoodSticker
import com.example.ui.components.TextitCodeCard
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
fun ProfileScreen(
    currentUser: UserProfile,
    otherAccounts: List<UserProfile>,
    friendsCount: Int,
    storiesCount: Int,
    savedMessagesCount: Int,
    onEditProfile: (name: String, bio: String) -> Unit,
    onOpenAvatarBuilder: () -> Unit,
    onSwitchAccount: (String) -> Unit,
    onSignOut: () -> Unit,
    onDeleteAccount: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showEditDialog by remember { mutableStateOf(false) }
    var showDeleteConfirm by remember { mutableStateOf(false) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(DeepObsidian),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
                .padding(top = 14.dp, bottom = 112.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text("Profile", style = MaterialTheme.typography.headlineMedium, color = InkPrimary)

            // Main profile hero card
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(CharcoalSurface)
                    .border(1.dp, SubtleBorder, RoundedCornerShape(24.dp))
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(96.dp)
                        .clickable(onClick = onOpenAvatarBuilder)
                ) {
                    AvatarArtwork(
                        config = currentUser.avatar,
                        modifier = Modifier
                            .fillMaxSize()
                            .border(2.dp, CyberBlue.copy(alpha = 0.6f), CircleShape)
                    )
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .size(30.dp)
                            .clip(CircleShape)
                            .background(CyberBlue)
                            .border(2.dp, CharcoalSurface, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Rounded.Face, contentDescription = "Customize avatar", tint = MatteBlack, modifier = Modifier.size(16.dp))
                    }
                }
                Spacer(Modifier.height(12.dp))
                Text(currentUser.name, style = MaterialTheme.typography.headlineSmall, color = InkPrimary)
                Text(currentUser.username, style = MaterialTheme.typography.labelLarge, color = CyberBlue)
                if (currentUser.email.isNotBlank()) {
                    Text(currentUser.email, style = MaterialTheme.typography.bodySmall, color = InkTertiary)
                }
                if (currentUser.bio.isNotBlank()) {
                    Spacer(Modifier.height(8.dp))
                    Text(currentUser.bio, style = MaterialTheme.typography.bodyMedium, color = InkSecondary)
                }

                Spacer(Modifier.height(16.dp))

                // Quick actions
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = { showEditDialog = true },
                        shape = RoundedCornerShape(14.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, SubtleBorder),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("edit_profile_button")
                    ) {
                        Icon(Icons.Rounded.Edit, contentDescription = null, tint = InkPrimary, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Edit Profile", color = InkPrimary)
                    }
                    Button(
                        onClick = onOpenAvatarBuilder,
                        colors = ButtonDefaults.buttonColors(containerColor = CyberBlue, contentColor = MatteBlack),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("open_avatar_builder_button")
                    ) {
                        Icon(Icons.Rounded.Face, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Edit Avatar", fontWeight = FontWeight.Bold)
                    }
                }
            }

            // Stats strip
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                StatTile("Friends", friendsCount.toString(), Modifier.weight(1f))
                StatTile("Score", "%,d".format(currentUser.snapScore), Modifier.weight(1f))
                StatTile("Stories", storiesCount.toString(), Modifier.weight(1f))
                StatTile("Saved", savedMessagesCount.toString(), Modifier.weight(1f))
            }

            // Shareable Textit Code
            TextitCodeCard(user = currentUser)

            // Mood stickers preview
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Your stickers", style = MaterialTheme.typography.titleSmall, color = InkSecondary)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(AvatarMood.entries) { mood ->
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            AvatarMoodSticker(config = currentUser.avatar, mood = mood, size = 74.dp)
                            Spacer(Modifier.height(4.dp))
                            Text(mood.label, style = MaterialTheme.typography.labelSmall, color = InkSecondary)
                        }
                    }
                }
            }

            // Accounts & Settings
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .background(CharcoalSurface)
                    .border(1.dp, SubtleBorder, RoundedCornerShape(22.dp))
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("Account", style = MaterialTheme.typography.titleSmall, color = InkSecondary, modifier = Modifier.padding(horizontal = 4.dp))

                otherAccounts.forEach { other ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(ElevatedCard)
                            .clickable { onSwitchAccount(other.id) }
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AvatarArtwork(config = other.avatar, modifier = Modifier.size(36.dp))
                        Spacer(Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(other.name, style = MaterialTheme.typography.titleSmall, color = InkPrimary)
                            Text(other.username, style = MaterialTheme.typography.labelSmall, color = InkTertiary)
                        }
                        Icon(Icons.Rounded.SwapHoriz, contentDescription = "Switch account", tint = CyberBlue)
                    }
                }

                Row(
                    modifier = Modifier
                        .testTag("sign_out_button")
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(ElevatedCard)
                        .clickable(onClick = onSignOut)
                        .padding(horizontal = 12.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Rounded.PersonAdd, contentDescription = null, tint = CyberBlue, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(12.dp))
                    Text("Log out or add another account", style = MaterialTheme.typography.bodyMedium, color = InkPrimary)
                    Spacer(Modifier.weight(1f))
                    Icon(Icons.AutoMirrored.Rounded.Logout, contentDescription = null, tint = InkSecondary, modifier = Modifier.size(18.dp))
                }

                Row(
                    modifier = Modifier
                        .testTag("delete_account_button")
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(SnapCrimson.copy(alpha = 0.1f))
                        .clickable { showDeleteConfirm = true }
                        .padding(horizontal = 12.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Rounded.DeleteOutline, contentDescription = null, tint = SnapCrimson, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(12.dp))
                    Text("Delete this account", style = MaterialTheme.typography.bodyMedium, color = SnapCrimson)
                }
            }
        }
    }

    if (showEditDialog) {
        EditProfileDialog(
            initialName = currentUser.name,
            initialBio = currentUser.bio,
            onDismiss = { showEditDialog = false },
            onSave = { newName, newBio ->
                onEditProfile(newName, newBio)
                showEditDialog = false
            }
        )
    }

    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            containerColor = CharcoalSurface,
            title = { Text("Delete account?", color = InkPrimary) },
            text = { Text("This removes your profile, stories, and direct chats from this device.", color = InkSecondary) },
            confirmButton = {
                TextButton(onClick = {
                    showDeleteConfirm = false
                    onDeleteAccount()
                }) {
                    Text("Delete", color = SnapCrimson, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) {
                    Text("Cancel", color = InkSecondary)
                }
            }
        )
    }
}

@Composable
private fun StatTile(label: String, value: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(CharcoalSurface)
            .border(1.dp, SubtleBorder, RoundedCornerShape(16.dp))
            .padding(vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(value, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = InkPrimary)
        Text(label, style = MaterialTheme.typography.labelSmall, color = InkSecondary)
    }
}

@Composable
private fun EditProfileDialog(
    initialName: String,
    initialBio: String,
    onDismiss: () -> Unit,
    onSave: (String, String) -> Unit
) {
    var name by remember { mutableStateOf(initialName) }
    var bio by remember { mutableStateOf(initialBio) }

    val colors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = CyberBlue,
        unfocusedBorderColor = SubtleBorder,
        focusedContainerColor = DeepObsidian,
        unfocusedContainerColor = DeepObsidian,
        focusedTextColor = InkPrimary,
        unfocusedTextColor = InkPrimary,
        cursorColor = CyberBlue
    )

    Dialog(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(22.dp))
                .background(CharcoalSurface)
                .border(1.dp, SubtleBorder, RoundedCornerShape(22.dp))
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("Edit Profile", style = MaterialTheme.typography.titleLarge, color = InkPrimary)
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Name") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = colors,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = bio,
                onValueChange = { bio = it.take(140) },
                label = { Text("Bio") },
                placeholder = { Text("Say something about yourself") },
                minLines = 2,
                maxLines = 4,
                shape = RoundedCornerShape(14.dp),
                colors = colors,
                modifier = Modifier.fillMaxWidth()
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                TextButton(onClick = onDismiss) {
                    Text("Cancel", color = InkSecondary)
                }
                Spacer(Modifier.width(6.dp))
                Button(
                    onClick = { onSave(name, bio) },
                    enabled = name.trim().length >= 2,
                    colors = ButtonDefaults.buttonColors(containerColor = CyberBlue, contentColor = MatteBlack),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Save", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
