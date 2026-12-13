package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.CurriculumCatalog
import com.example.data.CyberLab
import com.example.data.LabKind
import com.example.model.UserProfile
import com.example.ui.components.CyberBeveledCard
import com.example.ui.theme.CyberBorderBlue
import com.example.ui.theme.CyberCoral
import com.example.ui.theme.CyberDeepNavy
import com.example.ui.theme.CyberElectricBlue
import com.example.ui.theme.CyberEmerald
import com.example.ui.theme.CyberGlowCyan
import com.example.ui.theme.CyberGold
import com.example.ui.theme.CyberPanelDark
import com.example.ui.theme.CyberPanelElevated
import com.example.ui.theme.CyberSilver
import com.example.ui.theme.CyberVoid
import kotlin.math.log2

@Composable
fun PracticalLabsScreen(
    profile: UserProfile,
    onLabPassed: (CyberLab) -> Unit,
    modifier: Modifier = Modifier,
) {
    var activeLab by remember { mutableStateOf<CyberLab?>(null) }

    if (activeLab != null) {
        BackHandler { activeLab = null }
        LabWorkspace(
            lab = activeLab!!,
            onPassed = {
                onLabPassed(activeLab!!)
                activeLab = null
            },
            onBack = { activeLab = null },
        )
        return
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
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = "Practical Cyber Labs",
                style = MaterialTheme.typography.headlineMedium,
                color = CyberGlowCyan,
            )
            Text(
                text = "Hands-on simulations for ${profile.tutorGreetingName()} • ${profile.completedLabIds.distinct().size}/${CurriculumCatalog.labs.size} completed",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            CurriculumCatalog.labs.forEach { lab ->
                val passed = lab.id in profile.completedLabIds
                CyberBeveledCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("lab_card_${lab.id}"),
                    onClick = { activeLab = lab },
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Filled.Science,
                                contentDescription = null,
                                tint = if (passed) CyberEmerald else CyberGlowCyan,
                                modifier = Modifier.size(28.dp),
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = lab.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = CyberSilver,
                                )
                                Text(
                                    text = "${lab.difficulty} • +${lab.xpReward} XP • ${lab.subtitle}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = CyberGlowCyan,
                                )
                            }
                            if (passed) {
                                Icon(
                                    imageVector = Icons.Filled.CheckCircle,
                                    contentDescription = "Lab passed",
                                    tint = CyberEmerald,
                                )
                            }
                        }
                        Text(
                            text = lab.objective,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(14.dp))
        }
    }
}

@Composable
private fun LabWorkspace(
    lab: CyberLab,
    onPassed: () -> Unit,
    onBack: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Column(
            modifier = Modifier.widthIn(max = 760.dp).fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack, modifier = Modifier.minimumInteractiveComponentSize()) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = CyberSilver)
                }
                Column {
                    Text(
                        text = lab.title,
                        style = MaterialTheme.typography.headlineSmall,
                        color = CyberGlowCyan,
                    )
                    Text(
                        text = lab.objective,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            when (lab.kind) {
                LabKind.PHISHING_INSPECTOR -> PhishingInspectorLab(onPassed = onPassed, xp = lab.xpReward)
                LabKind.PASSWORD_ENTROPY -> PasswordEntropyLab(onPassed = onPassed, xp = lab.xpReward)
                LabKind.FIREWALL_GUARD -> FirewallGuardLab(onPassed = onPassed, xp = lab.xpReward)
                LabKind.URL_VERIFIER -> UrlVerifierLab(onPassed = onPassed, xp = lab.xpReward)
                LabKind.SQLI_SANITIZER -> SqliSanitizerLab(onPassed = onPassed, xp = lab.xpReward)
                LabKind.WIFI_AUDITOR -> WifiAuditorLab(onPassed = onPassed, xp = lab.xpReward)
            }
        }
    }
}

private data class PhishSample(
    val sender: String,
    val message: String,
    val isPhishing: Boolean,
    val clue: String,
)

@Composable
private fun PhishingInspectorLab(onPassed: () -> Unit, xp: Int) {
    val samples = remember {
        listOf(
            PhishSample(
                sender = "VM-SBI-ALERT",
                message = "Urgent: Your KYC expired. Update immediately at http://sbi-kyc-help.xyz/login or account freezes tonight.",
                isPhishing = true,
                clue = "Fake '.xyz' domain + urgency threat.",
            ),
            PhishSample(
                sender = "Buyer_Olx99",
                message = "I sent ₹3,000 advance. Scan this QR code and enter your UPI PIN to receive funds in your account.",
                isPhishing = true,
                clue = "Entering a UPI PIN always sends money out, never receives.",
            ),
            PhishSample(
                sender = "AD-HDFCBK",
                message = "Rs.450.00 debited via UPI on 13-12-26. If not done by you, call 18002026161 or visit official app.",
                isPhishing = false,
                clue = "Informational alert with no suspicious link or PIN request.",
            ),
        )
    }
    var idx by rememberSaveable { mutableIntStateOf(0) }
    var score by rememberSaveable { mutableIntStateOf(0) }
    var verdictFeedback by rememberSaveable(idx) { mutableStateOf<String?>(null) }
    var answeredCorrectly by rememberSaveable(idx) { mutableStateOf(false) }

    val item = samples[idx]
    CyberBeveledCard(modifier = Modifier.fillMaxWidth()) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(
                text = "INSPECT MESSAGE ${idx + 1}/${samples.size}",
                style = MaterialTheme.typography.labelMedium,
                color = CyberGlowCyan,
            )
            Text(
                text = "From: ${item.sender}",
                style = MaterialTheme.typography.labelLarge,
                color = CyberGold,
            )
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = CyberVoid,
                border = BorderStroke(1.dp, CyberBorderBlue),
            ) {
                Text(
                    text = item.message,
                    style = MaterialTheme.typography.bodyLarge,
                    color = CyberSilver,
                    modifier = Modifier.padding(12.dp),
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                OutlinedButton(
                    onClick = {
                        val right = !item.isPhishing
                        if (right && verdictFeedback == null) score++
                        answeredCorrectly = right
                        verdictFeedback = if (right) "Correct! ${item.clue}" else "Watch out! ${item.clue}"
                    },
                    modifier = Modifier.weight(1f),
                    border = BorderStroke(1.dp, CyberEmerald),
                ) {
                    Text("Legitimate", color = CyberEmerald)
                }
                Button(
                    onClick = {
                        val right = item.isPhishing
                        if (right && verdictFeedback == null) score++
                        answeredCorrectly = right
                        verdictFeedback = if (right) "Correct! ${item.clue}" else "Incorrect! ${item.clue}"
                    },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(containerColor = CyberCoral, contentColor = CyberVoid),
                ) {
                    Text("Phishing Scam", fontWeight = FontWeight.Bold)
                }
            }
            if (verdictFeedback != null) {
                Text(
                    text = verdictFeedback.orEmpty(),
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (answeredCorrectly) CyberEmerald else CyberCoral,
                )
                Button(
                    onClick = {
                        if (idx < samples.lastIndex) {
                            idx++
                        } else {
                            onPassed()
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = CyberGlowCyan, contentColor = CyberVoid),
                ) {
                    Text(if (idx < samples.lastIndex) "Inspect Next" else "Complete Lab (+$xp XP)")
                }
            }
        }
    }
}

@Composable
private fun PasswordEntropyLab(onPassed: () -> Unit, xp: Int) {
    var password by rememberSaveable { mutableStateOf("") }

    var pool = 0
    if (password.any { it.isLowerCase() }) pool += 26
    if (password.any { it.isUpperCase() }) pool += 26
    if (password.any { it.isDigit() }) pool += 10
    if (password.any { !it.isLetterOrDigit() }) pool += 32

    val entropyBits = if (password.isNotEmpty() && pool > 0) {
        (password.length * log2(pool.toDouble())).toInt()
    } else {
        0
    }
    val passed = entropyBits >= 75
    val crackEstimate = when {
        entropyBits < 35 -> "Seconds (Very Weak)"
        entropyBits < 55 -> "Minutes to Days (Weak)"
        entropyBits < 75 -> "Years (Moderate)"
        else -> "Centuries+ (Strong Cyber Defense)"
    }

    CyberBeveledCard(modifier = Modifier.fillMaxWidth()) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(
                text = "Craft a test passphrase (never enter your real password!) reaching >= 75 bits of entropy.",
                style = MaterialTheme.typography.bodyMedium,
                color = CyberSilver,
            )
            OutlinedTextField(
                value = password,
                onValueChange = { password = it },
                modifier = Modifier.fillMaxWidth().testTag("lab_password_input"),
                label = { Text("Test Passphrase") },
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = CyberGlowCyan,
                    unfocusedBorderColor = CyberBorderBlue,
                    focusedContainerColor = CyberDeepNavy,
                    unfocusedContainerColor = CyberDeepNavy,
                ),
            )
            LinearProgressIndicator(
                progress = { (entropyBits / 100f).coerceIn(0f, 1f) },
                modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)),
                color = if (passed) CyberEmerald else CyberGold,
                trackColor = CyberBorderBlue.copy(alpha = 0.4f),
            )
            Text(
                text = "Entropy: $entropyBits bits • Est. Crack Time: $crackEstimate",
                style = MaterialTheme.typography.titleSmall,
                color = if (passed) CyberEmerald else CyberGlowCyan,
            )
            Button(
                onClick = onPassed,
                enabled = passed,
                modifier = Modifier.fillMaxWidth().height(48.dp),
                colors = ButtonDefaults.buttonColors(containerColor = CyberEmerald, contentColor = CyberVoid),
            ) {
                Text(if (passed) "Pass Lab & Claim +$xp XP" else "Reach 75+ Bits to Pass")
            }
        }
    }
}

@Composable
private fun FirewallGuardLab(onPassed: () -> Unit, xp: Int) {
    val rules = remember {
        mutableStateMapOf(
            22 to false,  // SSH
            23 to true,   // Telnet (insecure, should block!)
            53 to true,   // DNS
            80 to true,   // Unencrypted HTTP (should block!)
            443 to false, // HTTPS (should allow!)
            445 to true,  // SMB (ransomware risk, should block!)
        )
    }
    val descriptions = remember {
        mapOf(
            22 to "Port 22 (SSH) — Secure remote admin",
            23 to "Port 23 (Telnet) — Plaintext legacy shell",
            53 to "Port 53 (DNS) — Domain resolution",
            80 to "Port 80 (HTTP) — Unencrypted web traffic",
            443 to "Port 443 (HTTPS) — TLS encrypted web",
            445 to "Port 445 (SMB) — File share worm vector",
        )
    }
    val isHardened = rules[443] == true && rules[53] == true &&
        rules[23] == false && rules[80] == false && rules[445] == false

    CyberBeveledCard(modifier = Modifier.fillMaxWidth()) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(
                text = "Configure inbound firewall: ALLOW HTTPS (443) & DNS (53), and BLOCK insecure Telnet (23), HTTP (80), and SMB (445).",
                style = MaterialTheme.typography.bodyMedium,
                color = CyberSilver,
            )
            descriptions.forEach { (port, label) ->
                val allowed = rules[port] == true
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.bodyMedium,
                        color = CyberSilver,
                        modifier = Modifier.weight(1f),
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = if (allowed) "ALLOW" else "BLOCK",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (allowed) CyberGlowCyan else CyberGold,
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Switch(
                            checked = allowed,
                            onCheckedChange = { rules[port] = it },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = CyberVoid,
                                checkedTrackColor = CyberGlowCyan,
                            ),
                        )
                    }
                }
            }
            Button(
                onClick = onPassed,
                enabled = isHardened,
                modifier = Modifier.fillMaxWidth().height(48.dp),
                colors = ButtonDefaults.buttonColors(containerColor = CyberEmerald, contentColor = CyberVoid),
            ) {
                Text(if (isHardened) "Firewall Verified! Claim +$xp XP" else "Fix Rules to Harden Server")
            }
        }
    }
}

@Composable
private fun UrlVerifierLab(onPassed: () -> Unit, xp: Int) {
    val candidates = remember {
        listOf(
            "https://cybercrime.gov.in/" to true,
            "https://cybercrime-gov-in.helpdesk-verify.xyz/" to false,
            "https://parivahan.gov.in/" to true,
            "http://parivahan-challan-pay.co/pay" to false,
        )
    }
    var selectedIdx by rememberSaveable { mutableStateOf<Int?>(null) }
    val allSafePicked = selectedIdx == 0 || selectedIdx == 2

    CyberBeveledCard(modifier = Modifier.fillMaxWidth()) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(
                text = "Tap an authentic official Indian government HTTPS URL (avoid spoofed subdomains or '.xyz'/'.co' lookalikes).",
                style = MaterialTheme.typography.bodyMedium,
                color = CyberSilver,
            )
            candidates.forEachIndexed { idx, (url, authentic) ->
                val isSelected = selectedIdx == idx
                val border = when {
                    !isSelected -> CyberBorderBlue
                    authentic -> CyberEmerald
                    else -> CyberCoral
                }
                Surface(
                    onClick = { selectedIdx = idx },
                    shape = RoundedCornerShape(10.dp),
                    color = if (isSelected) CyberPanelElevated else CyberPanelDark,
                    border = BorderStroke(1.5.dp, border),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = url,
                        style = MaterialTheme.typography.labelMedium,
                        color = CyberSilver,
                        modifier = Modifier.padding(12.dp),
                    )
                }
            }
            if (selectedIdx != null) {
                Text(
                    text = if (allSafePicked) {
                        "Verified! '.gov.in' over HTTPS is the genuine institutional root domain."
                    } else {
                        "Spoofed lookalike! Notice the real root domain before the first '/' is NOT '.gov.in'."
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (allSafePicked) CyberEmerald else CyberCoral,
                )
            }
            Button(
                onClick = onPassed,
                enabled = allSafePicked,
                modifier = Modifier.fillMaxWidth().height(48.dp),
                colors = ButtonDefaults.buttonColors(containerColor = CyberEmerald, contentColor = CyberVoid),
            ) {
                Text(if (allSafePicked) "Complete Lab (+$xp XP)" else "Pick an Authentic URL")
            }
        }
    }
}

@Composable
private fun SqliSanitizerLab(onPassed: () -> Unit, xp: Int) {
    val snippets = remember {
        listOf(
            "val sql = \"SELECT * FROM users WHERE email = '\" + input + \"'\"\ndb.rawQuery(sql)" to false,
            "val stmt = conn.prepareStatement(\"SELECT * FROM users WHERE email = ?\")\nstmt.setString(1, input)" to true,
            "val sql = String.format(\"DELETE FROM logs WHERE id = %s\", userInput)\nstmt.execute(sql)" to false,
        )
    }
    var chosen by rememberSaveable { mutableStateOf<Int?>(null) }
    val isSafe = chosen == 1

    CyberBeveledCard(modifier = Modifier.fillMaxWidth()) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(
                text = "Select the ONLY SQL implementation immune to SQL Injection:",
                style = MaterialTheme.typography.bodyMedium,
                color = CyberSilver,
            )
            snippets.forEachIndexed { idx, (code, safe) ->
                val picked = chosen == idx
                Surface(
                    onClick = { chosen = idx },
                    shape = RoundedCornerShape(10.dp),
                    color = if (picked) CyberPanelElevated else CyberVoid,
                    border = BorderStroke(
                        1.5.dp,
                        when {
                            !picked -> CyberBorderBlue
                            safe -> CyberEmerald
                            else -> CyberCoral
                        },
                    ),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = code,
                        style = MaterialTheme.typography.labelSmall,
                        color = CyberSilver,
                        modifier = Modifier.padding(12.dp),
                    )
                }
            }
            if (chosen != null) {
                Text(
                    text = if (isSafe) {
                        "Correct! Prepared statements bind parameters separately from SQL syntax."
                    } else {
                        "Vulnerable! String concatenation lets attacker input rewrite query logic."
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (isSafe) CyberEmerald else CyberCoral,
                )
            }
            Button(
                onClick = onPassed,
                enabled = isSafe,
                modifier = Modifier.fillMaxWidth().height(48.dp),
                colors = ButtonDefaults.buttonColors(containerColor = CyberEmerald, contentColor = CyberVoid),
            ) {
                Text(if (isSafe) "Complete Lab (+$xp XP)" else "Select Secure Snippet")
            }
        }
    }
}

@Composable
private fun WifiAuditorLab(onPassed: () -> Unit, xp: Int) {
    val networks = remember {
        listOf(
            Triple("Free_Airport_VIP", "OPEN (No Encryption)", false),
            Triple("Cafe_Guest_2026", "WEP (Broken Legacy)", false),
            Triple("HomeFiber_Secure5G", "WPA3-SAE (Strong)", true),
            Triple("Railway_Free_WiFi_2", "OPEN (Captive Risk)", false),
        )
    }
    var selected by rememberSaveable { mutableStateOf<Int?>(null) }
    val passed = selected == 2

    CyberBeveledCard(modifier = Modifier.fillMaxWidth()) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(
                text = "Select the safest wireless network for sensitive banking or work:",
                style = MaterialTheme.typography.bodyMedium,
                color = CyberSilver,
            )
            networks.forEachIndexed { idx, (ssid, sec, safe) ->
                val isSel = selected == idx
                Surface(
                    onClick = { selected = idx },
                    shape = RoundedCornerShape(10.dp),
                    color = if (isSel) CyberPanelElevated else CyberPanelDark,
                    border = BorderStroke(
                        1.5.dp,
                        when {
                            !isSel -> CyberBorderBlue
                            safe -> CyberEmerald
                            else -> CyberCoral
                        },
                    ),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Wifi,
                            contentDescription = null,
                            tint = if (safe) CyberEmerald else CyberGold,
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(ssid, style = MaterialTheme.typography.titleSmall, color = CyberSilver)
                            Text(sec, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
            if (selected != null) {
                Text(
                    text = if (passed) {
                        "WPA3-SAE protects against offline dictionary and eavesdropping attacks."
                    } else {
                        "Unsafe! Open and WEP networks allow trivial packet interception."
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (passed) CyberEmerald else CyberCoral,
                )
            }
            Button(
                onClick = onPassed,
                enabled = passed,
                modifier = Modifier.fillMaxWidth().height(48.dp),
                colors = ButtonDefaults.buttonColors(containerColor = CyberEmerald, contentColor = CyberVoid),
            ) {
                Text(if (passed) "Complete Lab (+$xp XP)" else "Pick Secure WPA3 Network")
            }
        }
    }
}
