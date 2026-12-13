package com.example.ui.screens

import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import com.example.data.CurriculumCatalog
import com.example.firebase.signOutUser
import com.example.model.AppLanguage
import com.example.model.UserProfile
import com.example.ui.components.CyberBeveledCard
import com.example.ui.components.StudentAvatar
import com.example.ui.theme.CyberBorderBlue
import com.example.ui.theme.CyberCoral
import com.example.ui.theme.CyberDeepNavy
import com.example.ui.theme.CyberElectricBlue
import com.example.ui.theme.CyberEmerald
import com.example.ui.theme.CyberGlowCyan
import com.example.ui.theme.CyberGold
import com.example.ui.theme.CyberPanelDark
import com.example.ui.theme.CyberSilver
import com.example.ui.theme.CyberVoid

@Composable
fun ProfileScreen(
    profile: UserProfile,
    earnedCertificatesCount: Int,
    onSaveIdentity: (displayName: String, phone: String, avatarId: String, photoUri: String?) -> Unit,
    onLanguageSelected: (AppLanguage) -> Unit,
    onOfflineModeToggled: (Boolean) -> Unit,
    onOpenCertificates: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    var editedName by rememberSaveable(profile.displayName) { mutableStateOf(profile.displayName) }
    var editedPhone by rememberSaveable(profile.phone) { mutableStateOf(profile.phone) }
    var editedAvatarId by rememberSaveable(profile.avatarId) { mutableStateOf(profile.avatarId) }
    var editedPhotoUri by rememberSaveable(profile.photoUri) { mutableStateOf(profile.photoUri) }

    // Zero-permission Android Photo Picker (Play Policy compliant)
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION,
                )
            }
            editedPhotoUri = uri.toString()
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Column(
            modifier = Modifier.widthIn(max = 760.dp).fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Text(
                text = "Student Profile & Identity",
                style = MaterialTheme.typography.headlineMedium,
                color = CyberGlowCyan,
            )

            // Current Identity Preview Card
            CyberBeveledCard(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(16.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    StudentAvatar(
                        avatarId = editedAvatarId,
                        photoUri = editedPhotoUri,
                        displayName = editedName,
                        size = 72.dp,
                    )
                    Spacer(modifier = Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (profile.resolvedStudentName().isNotEmpty()) {
                                profile.resolvedStudentName()
                            } else {
                                "Student"
                            },
                            style = MaterialTheme.typography.headlineSmall,
                            color = CyberSilver,
                        )
                        if (profile.email.isNotBlank()) {
                            Text(
                                text = profile.email,
                                style = MaterialTheme.typography.bodySmall,
                                color = CyberGlowCyan,
                            )
                        }
                        Text(
                            text = "${profile.learningLevel} • ${profile.xpPoints} XP • $earnedCertificatesCount Certificate(s)",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }

            // Edit Student Identity Card
            CyberBeveledCard(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(16.dp),
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = "Personalize Your Identity",
                        style = MaterialTheme.typography.titleMedium,
                        color = CyberSilver,
                    )
                    Text(
                        text = "Your profile name appears dynamically on your Dashboard greeting, AI Tutor sessions, and SAMARTH Certificates.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )

                    OutlinedTextField(
                        value = editedName,
                        onValueChange = { if (it.length <= 60) editedName = it },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("profile_display_name_input"),
                        label = { Text("Student Full Name") },
                        placeholder = { Text("Enter your name") },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = CyberGlowCyan,
                            unfocusedBorderColor = CyberBorderBlue,
                            focusedContainerColor = CyberDeepNavy,
                            unfocusedContainerColor = CyberDeepNavy,
                        ),
                    )

                    OutlinedTextField(
                        value = editedPhone,
                        onValueChange = { if (it.length <= 25) editedPhone = it },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("profile_phone_input"),
                        label = { Text("Phone Number (Optional)") },
                        placeholder = { Text("+91 ...") },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = CyberGlowCyan,
                            unfocusedBorderColor = CyberBorderBlue,
                            focusedContainerColor = CyberDeepNavy,
                            unfocusedContainerColor = CyberDeepNavy,
                        ),
                    )

                    Text(
                        text = "Avatar Style",
                        style = MaterialTheme.typography.labelLarge,
                        color = CyberGlowCyan,
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        CurriculumCatalog.avatarOptions.take(2).forEach { (id, label) ->
                            FilterChip(
                                selected = editedAvatarId == id && editedPhotoUri.isNullOrBlank(),
                                onClick = {
                                    editedAvatarId = id
                                    editedPhotoUri = null
                                },
                                label = { Text(label) },
                                modifier = Modifier.weight(1f),
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = CyberElectricBlue,
                                    selectedLabelColor = Color.White,
                                    containerColor = CyberPanelDark,
                                    labelColor = CyberSilver,
                                ),
                            )
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        CurriculumCatalog.avatarOptions.drop(2).forEach { (id, label) ->
                            FilterChip(
                                selected = editedAvatarId == id && editedPhotoUri.isNullOrBlank(),
                                onClick = {
                                    editedAvatarId = id
                                    editedPhotoUri = null
                                },
                                label = { Text(label) },
                                modifier = Modifier.weight(1f),
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = CyberElectricBlue,
                                    selectedLabelColor = Color.White,
                                    containerColor = CyberPanelDark,
                                    labelColor = CyberSilver,
                                ),
                            )
                        }
                    }

                    OutlinedButton(
                        onClick = {
                            photoPickerLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        modifier = Modifier.fillMaxWidth(),
                        border = BorderStroke(1.dp, CyberBorderBlue),
                    ) {
                        Icon(Icons.Filled.PhotoLibrary, contentDescription = null, tint = CyberGlowCyan)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Choose Photo from Device", color = CyberSilver)
                    }

                    Button(
                        onClick = {
                            onSaveIdentity(
                                editedName,
                                editedPhone,
                                editedAvatarId,
                                editedPhotoUri,
                            )
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("save_profile_button"),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = CyberGlowCyan,
                            contentColor = CyberVoid,
                        ),
                    ) {
                        Icon(Icons.Filled.Save, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Save Profile Changes", fontWeight = FontWeight.Bold)
                    }
                }
            }

            // Preferences & Certificates Card
            CyberBeveledCard(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(16.dp),
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = "Preferences & Achievements",
                        style = MaterialTheme.typography.titleMedium,
                        color = CyberSilver,
                    )
                    Text(
                        text = "Tutor & UI Language",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        AppLanguage.entries.forEach { lang ->
                            FilterChip(
                                selected = profile.currentLanguage() == lang,
                                onClick = { onLanguageSelected(lang) },
                                label = { Text(lang.nativeLabel) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = CyberElectricBlue,
                                    selectedLabelColor = Color.White,
                                    containerColor = CyberPanelDark,
                                    labelColor = CyberSilver,
                                ),
                            )
                        }
                    }

                    HorizontalDivider(color = CyberBorderBlue.copy(alpha = 0.5f))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Offline Cache Mode",
                                style = MaterialTheme.typography.titleSmall,
                                color = CyberSilver,
                            )
                            Text(
                                text = "Keep lessons, labs, and profile synced locally",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Switch(
                            checked = profile.offlineModeEnabled,
                            onCheckedChange = onOfflineModeToggled,
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = CyberVoid,
                                checkedTrackColor = CyberEmerald,
                            ),
                        )
                    }

                    OutlinedButton(
                        onClick = onOpenCertificates,
                        modifier = Modifier.fillMaxWidth(),
                        border = BorderStroke(1.dp, CyberGold.copy(alpha = 0.7f)),
                    ) {
                        Icon(Icons.Filled.WorkspacePremium, contentDescription = null, tint = CyberGold)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("View My SAMARTH Certificates", color = CyberGold)
                    }
                }
            }

            // Sign Out Card
            OutlinedButton(
                onClick = {
                    signOutUser(
                        credentialManager = credentialManager,
                        scope = scope,
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("sign_out_button"),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, CyberCoral.copy(alpha = 0.8f)),
            ) {
                Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null, tint = CyberCoral)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Sign Out", color = CyberCoral, fontWeight = FontWeight.Bold)
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}
