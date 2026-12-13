package com.example.data

enum class TutorPersonaId(val id: String) {
    SAMARTH_AI("samarth_ai"),
    KAVACH("kavach"),
    DRISHTI("drishti"),
    ASTRA("astra");

    companion object {
        fun fromId(id: String): TutorPersonaId =
            entries.firstOrNull { it.id == id } ?: SAMARTH_AI
    }
}

data class TutorPersona(
    val id: String,
    val name: String,
    val roleTitle: String,
    val specialty: String,
    val description: String,
    val systemPrompt: String,
    val starterPrompts: List<String>,
)

data class VideoChapter(
    val title: String,
    val durationLabel: String,
    val explanation: String,
    val keyTakeaway: String,
)

data class CyberModule(
    val id: String,
    val title: String,
    val category: String,
    val difficulty: String,
    val durationMinutes: Int,
    val xpReward: Int,
    val summary: String,
    val chapters: List<VideoChapter>,
    val defenseChecklist: List<String>,
)

enum class LabKind {
    PHISHING_INSPECTOR,
    PASSWORD_ENTROPY,
    FIREWALL_GUARD,
    URL_VERIFIER,
    SQLI_SANITIZER,
    WIFI_AUDITOR,
}

data class CyberLab(
    val id: String,
    val title: String,
    val subtitle: String,
    val difficulty: String,
    val xpReward: Int,
    val kind: LabKind,
    val objective: String,
)

data class ChallengeStage(
    val prompt: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String,
)

data class CyberChallenge(
    val id: String,
    val title: String,
    val category: String,
    val difficulty: String,
    val xpReward: Int,
    val scenarioBrief: String,
    val stages: List<ChallengeStage>,
)

data class QuizQuestion(
    val question: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String,
)

data class QuizTopic(
    val id: String,
    val title: String,
    val subtitle: String,
    val questions: List<QuizQuestion>,
)

data class CertificateTrack(
    val id: String,
    val title: String,
    val description: String,
    val requiredCompletedCount: Int,
    val badgeLabel: String,
)

object CurriculumCatalog {

    val tutors: List<TutorPersona> = listOf(
        TutorPersona(
            id = "samarth_ai",
            name = "SAMARTH AI",
            roleTitle = "Core Cyber Defense Mentor",
            specialty = "All-in-One Cybersecurity & Indian Digital Safety",
            description = "Your flagship AI mentor guiding you through phishing defense, UPI safety, networks, and ethical hacking.",
            systemPrompt = "You are SAMARTH AI, an encouraging, crystal-clear cybersecurity tutor inside the SAMARTH Made in India cybersecurity education app. Teach defensive cybersecurity, digital hygiene, UPI/phishing safety, network defense, and ethical concepts safely without providing actionable exploit payloads.",
            starterPrompts = listOf(
                "How do scammers fake UPI payment requests?",
                "Explain 2FA vs Passkeys simply",
                "How does HTTPS protect my Wi-Fi traffic?",
                "Give me a 5-step cyber hygiene checklist",
            ),
        ),
        TutorPersona(
            id = "kavach",
            name = "Kavach 4D",
            roleTitle = "Network & Firewall Architect",
            specialty = "Zero-Trust, Firewalls, DNS & Wi-Fi Hardening",
            description = "Specializes in packet inspection, port security, VPN encryption, and securing home and campus networks.",
            systemPrompt = "You are Kavach, a 4D Network Defense AI Mentor inside the SAMARTH app. Focus on firewalls, ports, DNS, TLS, WPA3 Wi-Fi security, and zero-trust architecture using practical defensive analogies.",
            starterPrompts = listOf(
                "Why are open Telnet and SMB ports risky?",
                "How does a stateful firewall block attacks?",
                "What makes WPA3 stronger than WPA2?",
            ),
        ),
        TutorPersona(
            id = "drishti",
            name = "Drishti 4D",
            roleTitle = "Phishing & Fraud Investigator",
            specialty = "Social Engineering, OSINT & Scam Forensics",
            description = "Trains your eyes to catch homograph URLs, KYC scams, deepfake voice lures, and malicious attachments.",
            systemPrompt = "You are Drishti, a 4D Phishing & Social Engineering Analyst inside the SAMARTH app. Teach learners how to spot fake domains, urgency traps, QR scams, and suspicious email headers.",
            starterPrompts = listOf(
                "How do I inspect a suspicious bank SMS link?",
                "What is a homograph URL attack?",
                "How to verify an unknown caller claiming KYC expiry?",
            ),
        ),
        TutorPersona(
            id = "astra",
            name = "Astra 4D",
            roleTitle = "AppSec & Cryptography Guide",
            specialty = "OWASP Top 10, Hashing, SQLi & Secure Code",
            description = "Breaks down encryption, password entropy, input sanitization, and defensive secure coding practices.",
            systemPrompt = "You are Astra, a 4D Application Security & Cryptography Mentor inside the SAMARTH app. Teach defensive secure coding, parameterized queries, password hashing with salt, and OWASP prevention safely.",
            starterPrompts = listOf(
                "How do parameterized queries stop SQL injection?",
                "Difference between encryption and hashing?",
                "Why does password entropy matter more than complexity?",
            ),
        ),
    )

    val modules: List<CyberModule> = listOf(
        CyberModule(
            id = "mod_phishing_upi",
            title = "Phishing & UPI Scam Defense",
            category = "Digital Fraud",
            difficulty = "Beginner",
            durationMinutes = 12,
            xpReward = 80,
            summary = "Spot fake KYC alerts, QR collect-request traps, and spoofed banking domains before tapping.",
            chapters = listOf(
                VideoChapter(
                    title = "1. Anatomy of an Indian UPI & KYC Scam",
                    durationLabel = "03:45",
                    explanation = "Attackers send urgent SMS or WhatsApp messages claiming your bank KYC, electricity bill, or FASTag will expire tonight. Scanning a 'receive money' QR code or approving a UPI Collect request actually debits your account—you NEVER enter your UPI PIN to receive money.",
                    keyTakeaway = "UPI PIN is strictly for sending money, never for receiving refunds or cashback.",
                ),
                VideoChapter(
                    title = "2. Inspecting Spoofed Domains & Headers",
                    durationLabel = "04:20",
                    explanation = "Phishing domains swap characters like 'sbi-verify-kyc.xyz' or replace 'l' with '1'. Always inspect the exact root domain right before the first '/' and check if the sender address matches the official institutional domain.",
                    keyTakeaway = "Verify the root domain independently via the official app instead of tapping SMS links.",
                ),
                VideoChapter(
                    title = "3. Reporting Cyber Fraud Immediately",
                    durationLabel = "03:55",
                    explanation = "If someone falls for financial cyber fraud in India, calling 1930 immediately or reporting on cybercrime.gov.in within the golden hour helps freeze fraudulent fund transfers across banking rails.",
                    keyTakeaway = "Save 1930 and cybercrime.gov.in for rapid incident escalation.",
                ),
            ),
            defenseChecklist = listOf(
                "Never enter a UPI PIN or scan a QR code to receive money.",
                "Disable auto-download for unknown files in messaging apps.",
                "Navigate to bank portals by typing the official URL or using the verified app.",
            ),
        ),
        CyberModule(
            id = "mod_passwords_mfa",
            title = "Password Cryptography & MFA",
            category = "Identity Security",
            difficulty = "Beginner",
            durationMinutes = 10,
            xpReward = 80,
            summary = "Master password entropy, salted hashing, passkeys, and phishing-resistant multi-factor authentication.",
            chapters = listOf(
                VideoChapter(
                    title = "1. Length Beats Obscurity: Entropy Explained",
                    durationLabel = "03:30",
                    explanation = "A short 8-character password with symbols can be brute-forced in hours by modern GPUs. A 16-character random passphrase multiplies the search space exponentially, making offline cracking infeasible.",
                    keyTakeaway = "Aim for 14+ characters using unique passphrases per account.",
                ),
                VideoChapter(
                    title = "2. TOTP Apps & Passkeys vs SMS OTP",
                    durationLabel = "04:00",
                    explanation = "SMS OTPs can be intercepted via SIM-swapping or social engineering. Authenticator apps (TOTP) and FIDO2 Passkeys bind authentication cryptographically to your device and the legitimate domain.",
                    keyTakeaway = "Prefer Authenticator apps or Passkeys over SMS whenever supported.",
                ),
            ),
            defenseChecklist = listOf(
                "Use a password manager so every login has a unique secret.",
                "Enable MFA on email, banking, and GitHub accounts first.",
                "Store backup recovery codes offline in a secure place.",
            ),
        ),
        CyberModule(
            id = "mod_network_wifi",
            title = "Network, Wi-Fi & Firewall Hardening",
            category = "Network Defense",
            difficulty = "Intermediate",
            durationMinutes = 14,
            xpReward = 100,
            summary = "Understand ports, stateful firewalls, evil-twin public Wi-Fi risks, and DNS encryption.",
            chapters = listOf(
                VideoChapter(
                    title = "1. Ports & Attack Surface Minimization",
                    durationLabel = "04:40",
                    explanation = "Every open TCP/UDP port exposes a listening service. Legacy unencrypted protocols like Telnet (23) or exposed SMB (445) are prime targets for automated worms; firewalls enforce least-privilege ingress rules.",
                    keyTakeaway = "Close unused inbound ports and enforce encrypted protocols (HTTPS 443, SSH 22).",
                ),
                VideoChapter(
                    title = "2. Public Wi-Fi & Evil Twin Hotspots",
                    durationLabel = "05:10",
                    explanation = "Free airport or cafe Wi-Fi without encryption allows Man-in-the-Middle eavesdropping or fake twin SSIDs. Combine WPA3 on home routers with HTTPS-everywhere and a trusted VPN on untrusted networks.",
                    keyTakeaway = "Never perform sensitive banking on open public Wi-Fi without trusted encryption.",
                ),
            ),
            defenseChecklist = listOf(
                "Change default router admin credentials and disable WPS.",
                "Use WPA3 (or WPA2-AES) on home Wi-Fi.",
                "Verify TLS padlock & domain before submitting any credentials.",
            ),
        ),
        CyberModule(
            id = "mod_malware_ransomware",
            title = "Malware & Ransomware Defense",
            category = "Endpoint Security",
            difficulty = "Intermediate",
            durationMinutes = 12,
            xpReward = 100,
            summary = "Protect Android and PCs from malicious APKs, info-stealers, and ransomware encryption.",
            chapters = listOf(
                VideoChapter(
                    title = "1. Sideloaded APK & Trojan Permission Traps",
                    durationLabel = "04:15",
                    explanation = "Fraudsters send modified APKs via chat promising loan approvals or wedding invites. Once installed, malware abuses Accessibility or Notification-listener permissions to steal banking OTPs.",
                    keyTakeaway = "Only install apps from verified stores and audit Accessibility permissions regularly.",
                ),
                VideoChapter(
                    title = "2. The 3-2-1 Backup Rule Against Ransomware",
                    durationLabel = "04:30",
                    explanation = "Ransomware encrypts local and connected drives. Keeping 3 copies on 2 media types with 1 immutable/offline copy neutralizes extortion attempts completely.",
                    keyTakeaway = "Offline/versioned backups turn a ransomware crisis into a routine restore.",
                ),
            ),
            defenseChecklist = listOf(
                "Keep Play Protect enabled and OS security patches current.",
                "Never grant Accessibility access to unverified utility apps.",
                "Maintain an offline or versioned cloud backup of critical files.",
            ),
        ),
        CyberModule(
            id = "mod_social_engineering",
            title = "Social Engineering & Privacy",
            category = "Human Layer",
            difficulty = "Beginner",
            durationMinutes = 9,
            xpReward = 75,
            summary = "Defend against pretexting, digital-arrest impersonation scams, and oversharing OSINT risks.",
            chapters = listOf(
                VideoChapter(
                    title = "1. Impersonation & Fear Tactics",
                    durationLabel = "04:45",
                    explanation = "Scammers impersonate police, customs, or bank officials via video calls demanding isolation and immediate transfers ('digital arrest' scams). Real law enforcement never conducts arrests or collects fines over video calls.",
                    keyTakeaway = "Pause, disconnect high-pressure calls, and verify directly via official numbers.",
                ),
                VideoChapter(
                    title = "2. Shrinking Your OSINT Footprint",
                    durationLabel = "04:15",
                    explanation = "Birthdates, school names, and pet photos posted publicly make security-question guessing and targeted spear-phishing trivial.",
                    keyTakeaway = "Lock social media privacy settings and avoid real answers to predictable security questions.",
                ),
            ),
            defenseChecklist = listOf(
                "Hang up and independently call official helplines when pressured.",
                "Audit public social profile visibility quarterly.",
                "Use randomized answers stored in your password manager for security questions.",
            ),
        ),
        CyberModule(
            id = "mod_appsec_owasp",
            title = "Web App Security & Ethical Hacking",
            category = "AppSec",
            difficulty = "Advanced",
            durationMinutes = 15,
            xpReward = 120,
            summary = "Learn how SQL Injection, XSS, and broken access controls happen and how developers eliminate them.",
            chapters = listOf(
                VideoChapter(
                    title = "1. Stopping SQL Injection with Parameterization",
                    durationLabel = "05:30",
                    explanation = "Concatenating raw user input into SQL strings lets attackers alter query logic. Prepared statements separate SQL structure from user data so input is never executed as code.",
                    keyTakeaway = "Always use parameterized queries or ORM bindings—never string concatenation.",
                ),
                VideoChapter(
                    title = "2. Responsible Disclosure & Ethical Boundaries",
                    durationLabel = "04:50",
                    explanation = "Ethical security researchers test only systems with explicit written authorization or public bug bounty scopes, reporting findings responsibly to help defenders patch flaws.",
                    keyTakeaway = "Authorization separates ethical security testing from illegal intrusion.",
                ),
            ),
            defenseChecklist = listOf(
                "Validate and sanitize all untrusted inputs on the server.",
                "Enforce per-user ownership checks in backend rules and APIs.",
                "Practice hands-on security exclusively in authorized labs and CTFs.",
            ),
        ),
    )

    val labs: List<CyberLab> = listOf(
        CyberLab(
            id = "lab_phishing_inspector",
            title = "Phishing & UPI Inspector",
            subtitle = "Flag malicious SMS & email lures",
            difficulty = "Beginner",
            xpReward = 100,
            kind = LabKind.PHISHING_INSPECTOR,
            objective = "Classify 4 realistic messages as Safe or Phishing by spotting domain spoofing and UPI PIN traps.",
        ),
        CyberLab(
            id = "lab_password_entropy",
            title = "Password Entropy Lab",
            subtitle = "Test crack time & bit strength",
            difficulty = "Beginner",
            xpReward = 90,
            kind = LabKind.PASSWORD_ENTROPY,
            objective = "Craft a passphrase reaching at least 75 bits of entropy with mixed character classes.",
        ),
        CyberLab(
            id = "lab_firewall_guard",
            title = "Firewall Port Guard",
            subtitle = "Harden inbound network rules",
            difficulty = "Intermediate",
            xpReward = 110,
            kind = LabKind.FIREWALL_GUARD,
            objective = "Allow essential encrypted traffic (HTTPS, DNS) while blocking insecure legacy ports (Telnet, SMB, FTP).",
        ),
        CyberLab(
            id = "lab_url_verifier",
            title = "URL & SSL Spoof Detector",
            subtitle = "Catch lookalike domain tricks",
            difficulty = "Beginner",
            xpReward = 95,
            kind = LabKind.URL_VERIFIER,
            objective = "Identify authentic official URLs versus typosquatted and subdomain-spoofed traps.",
        ),
        CyberLab(
            id = "lab_sqli_sanitizer",
            title = "SQL Injection Sanitizer",
            subtitle = "Pick safe parameterized queries",
            difficulty = "Advanced",
            xpReward = 120,
            kind = LabKind.SQLI_SANITIZER,
            objective = "Audit 3 backend code snippets and select the secure parameterized query implementation.",
        ),
        CyberLab(
            id = "lab_wifi_auditor",
            title = "Wi-Fi Security Auditor",
            subtitle = "Assess wireless encryption risk",
            difficulty = "Intermediate",
            xpReward = 100,
            kind = LabKind.WIFI_AUDITOR,
            objective = "Evaluate scanned access points and pick the only secure WPA3-encrypted network.",
        ),
    )

    val challenges: List<CyberChallenge> = listOf(
        CyberChallenge(
            id = "chal_upi_refund",
            title = "Midnight Refund Trap",
            category = "Fraud Response",
            difficulty = "Beginner",
            xpReward = 90,
            scenarioBrief = "An unknown buyer sends a QR code on WhatsApp saying 'Scan and enter UPI PIN to receive ₹4,500 advance.'",
            stages = listOf(
                ChallengeStage(
                    prompt = "What happens if you scan their QR code and enter your UPI PIN?",
                    options = listOf(
                        "Money gets credited to your bank immediately",
                        "Money is debited from your account to the scammer",
                        "Your bank verifies your KYC safely",
                    ),
                    correctIndex = 1,
                    explanation = "Entering a UPI PIN ALWAYS authorizes an outgoing debit, never an incoming credit.",
                ),
                ChallengeStage(
                    prompt = "What should you do next?",
                    options = listOf(
                        "Block and report the number, and report attempt on Chakshu / 1930 if money was lost",
                        "Share an OTP so they can retry",
                        "Install their remote support APK",
                    ),
                    correctIndex = 0,
                    explanation = "Block the scammer immediately and never install remote-access or unknown APKs.",
                ),
            ),
        ),
        CyberChallenge(
            id = "chal_soc_triage",
            title = "SOC Breach Triage",
            category = "Incident Response",
            difficulty = "Intermediate",
            xpReward = 120,
            scenarioBrief = "Your company monitoring alert shows 400 failed SSH logins followed by one unusual login from an unrecognized country at 2:15 AM.",
            stages = listOf(
                ChallengeStage(
                    prompt = "What is your FIRST containment priority?",
                    options = listOf(
                        "Delete all server logs to clean up",
                        "Revoke/rotate compromised credentials, isolate the host, and preserve logs",
                        "Wait 24 hours to see if they log in again",
                    ),
                    correctIndex = 1,
                    explanation = "Containment and credential rotation stop lateral movement while preserved logs enable forensics.",
                ),
                ChallengeStage(
                    prompt = "Which long-term control stops password brute-force on SSH?",
                    options = listOf(
                        "Use key-based authentication + MFA and disable root password login",
                        "Change the username to 'admin123'",
                        "Disable the firewall",
                    ),
                    correctIndex = 0,
                    explanation = "SSH key pairs combined with disabled password auth and rate limiting eliminate brute-force risk.",
                ),
            ),
        ),
        CyberChallenge(
            id = "chal_apk_lure",
            title = "Fake Wedding Invite APK",
            category = "Mobile Security",
            difficulty = "Beginner",
            xpReward = 95,
            scenarioBrief = "A message from an acquaintance's hacked account sends 'Wedding_Card.apk' (4.2 MB) asking you to install it to view photos.",
            stages = listOf(
                ChallengeStage(
                    prompt = "Why is an '.apk' file disguised as a wedding invitation dangerous?",
                    options = listOf(
                        "It is a standard image format for Android",
                        "APKs are executable Android app installers that can spy on SMS/OTPs",
                        "It only opens in Google Photos",
                    ),
                    correctIndex = 1,
                    explanation = "Real invitation cards are PDF/JPG/PNG, never Android installer packages (.apk).",
                ),
                ChallengeStage(
                    prompt = "If someone accidentally installed a suspicious APK, what is the safest immediate action?",
                    options = listOf(
                        "Disconnect Wi-Fi/mobile data, uninstall the app, run Play Protect, and alert contacts/bank",
                        "Restart the phone and ignore it",
                        "Forward the APK to friends to check",
                    ),
                    correctIndex = 0,
                    explanation = "Cutting network access halts data exfiltration while uninstalling and changing passwords secures accounts.",
                ),
            ),
        ),
        CyberChallenge(
            id = "chal_ransom_alert",
            title = "Ransomware Containment",
            category = "Endpoint Defense",
            difficulty = "Advanced",
            xpReward = 130,
            scenarioBrief = "A lab workstation begins renaming documents to '.locked' and drops a 'README_DECRYPT.txt' note on the desktop.",
            stages = listOf(
                ChallengeStage(
                    prompt = "What stops the ransomware from encrypting shared network drives?",
                    options = listOf(
                        "Immediately unplug Ethernet / disable Wi-Fi on the infected machine",
                        "Copy the infected folder to a USB drive plugged into every PC",
                        "Pay the ransom within 5 minutes",
                    ),
                    correctIndex = 0,
                    explanation = "Network isolation stops SMB/file-share encryption propagation to other workstations.",
                ),
                ChallengeStage(
                    prompt = "How should files be recovered after cleaning the host?",
                    options = listOf(
                        "Restore from verified immutable/offline backups after wiping the infected drive",
                        "Rename '.locked' files back to '.docx'",
                        "Disable antivirus permanently",
                    ),
                    correctIndex = 0,
                    explanation = "Clean OS re-imaging plus offline backup restoration guarantees zero lingering persistence.",
                ),
            ),
        ),
    )

    val quizTopics: List<QuizTopic> = listOf(
        QuizTopic(
            id = "quiz_phishing",
            title = "Phishing & Digital Fraud",
            subtitle = "Test scam, SMS & URL detection",
            questions = listOf(
                QuizQuestion(
                    question = "Which statement about UPI payments in India is 100% TRUE?",
                    options = listOf(
                        "You must enter your UPI PIN to receive cashback",
                        "UPI PIN is only required when money leaves your account",
                        "Scanning a QR code automatically credits refunds",
                        "Banks ask for UPI PIN over phone calls for KYC",
                    ),
                    correctIndex = 1,
                    explanation = "You never enter a UPI PIN or approve a collect request to receive money.",
                ),
                QuizQuestion(
                    question = "Which URL is the authentic domain for State Bank of India's online portal?",
                    options = listOf(
                        "https://sbi-kyc-update.co.in/login",
                        "https://onlinesbi.sbi.verify-user.com",
                        "https://retail.onlinesbi.sbi/",
                        "http://sbi-reward-points.xyz",
                    ),
                    correctIndex = 2,
                    explanation = "Always check the root domain right before the first single slash: retail.onlinesbi.sbi.",
                ),
                QuizQuestion(
                    question = "What is the official national cybercrime helpline number in India?",
                    options = listOf("1930", "1122", "1800-000", "9090"),
                    correctIndex = 0,
                    explanation = "Dial 1930 or report at cybercrime.gov.in immediately for financial cyber fraud.",
                ),
                QuizQuestion(
                    question = "Why are '.apk' attachments sent over chat dangerous?",
                    options = listOf(
                        "They compress photos too heavily",
                        "They are executable Android installers that can steal OTPs and data",
                        "They lower screen brightness",
                        "They expire after 24 hours",
                    ),
                    correctIndex = 1,
                    explanation = "APKs install apps on Android; attackers disguise trojans as courier or KYC apps.",
                ),
            ),
        ),
        QuizTopic(
            id = "quiz_crypto_auth",
            title = "Passwords, Hashing & MFA",
            subtitle = "Authentication & encryption mastery",
            questions = listOf(
                QuizQuestion(
                    question = "Why should servers store salted hashes instead of plain or encrypted passwords?",
                    options = listOf(
                        "Hashes are one-way and salts defeat precomputed rainbow tables",
                        "Hashing makes passwords shorter",
                        "Salts let admins read user passwords easily",
                        "Encryption doesn't work on strings",
                    ),
                    correctIndex = 0,
                    explanation = "Slow salted hashing (Argon2/bcrypt) prevents attackers from reversing leaked password databases.",
                ),
                QuizQuestion(
                    question = "Which MFA method is most resistant to SIM-swapping and phishing?",
                    options = listOf(
                        "SMS OTP",
                        "Security question ('Mother's maiden name')",
                        "FIDO2 Passkey / Hardware Security Key",
                        "4-digit PIN",
                    ),
                    correctIndex = 2,
                    explanation = "FIDO2 Passkeys cryptographically bind authentication to the exact legitimate origin domain.",
                ),
                QuizQuestion(
                    question = "What increases password crack resistance the most?",
                    options = listOf(
                        "Replacing 'a' with '@' in a 6-letter word",
                        "Increasing length with a unique 16+ character random passphrase",
                        "Using your birth year at the end",
                        "Reusing the same strong password everywhere",
                    ),
                    correctIndex = 1,
                    explanation = "Length multiplies keyspace exponentially and uniqueness prevents credential stuffing.",
                ),
            ),
        ),
        QuizTopic(
            id = "quiz_network",
            title = "Network & Firewall Security",
            subtitle = "Ports, TLS, Wi-Fi & MITM defense",
            questions = listOf(
                QuizQuestion(
                    question = "Which port is standard for encrypted HTTPS web traffic?",
                    options = listOf("23", "80", "443", "445"),
                    correctIndex = 2,
                    explanation = "HTTPS uses port 443 with TLS encryption, whereas port 80 is plaintext HTTP and 23 is Telnet.",
                ),
                QuizQuestion(
                    question = "Which Wi-Fi security protocol offers the strongest modern protection?",
                    options = listOf("WEP", "Open", "WPA2-TKIP", "WPA3"),
                    correctIndex = 3,
                    explanation = "WPA3 replaces vulnerable pre-shared key handshakes with Simultaneous Authentication of Equals (SAE).",
                ),
                QuizQuestion(
                    question = "What does an 'Evil Twin' Wi-Fi attack do?",
                    options = listOf(
                        "Speeds up your fiber router",
                        "Sets up a rogue hotspot mimicking a trusted SSID to intercept traffic",
                        "Updates router firmware automatically",
                        "Blocks spam calls",
                    ),
                    correctIndex = 1,
                    explanation = "Attackers broadcast a familiar Wi-Fi name so devices auto-connect through their rogue gateway.",
                ),
            ),
        ),
        QuizTopic(
            id = "quiz_appsec",
            title = "AppSec & OWASP Defense",
            subtitle = "Secure coding & vulnerability prevention",
            questions = listOf(
                QuizQuestion(
                    question = "What is the gold-standard defense against SQL Injection?",
                    options = listOf(
                        "Hiding the database table names in HTML comments",
                        "Using parameterized queries / prepared statements",
                        "Limiting password length to 8 characters",
                        "Turning off HTTPS",
                    ),
                    correctIndex = 1,
                    explanation = "Parameterized queries treat user input strictly as data literals, never executable SQL syntax.",
                ),
                QuizQuestion(
                    question = "Why must security rules enforce per-user ownership on the server/database?",
                    options = listOf(
                        "Client apps can be modified or bypassed to send forged requests",
                        "Server rules only run on weekends",
                        "UI buttons already hide other users' data",
                        "Database encryption disables ownership",
                    ),
                    correctIndex = 0,
                    explanation = "Never trust client-side filtering alone; enforce zero-trust ownership rules on the backend.",
                ),
                QuizQuestion(
                    question = "In security testing, what separates ethical hacking from cybercrime?",
                    options = listOf(
                        "Using dark mode in the terminal",
                        "Explicit written authorization and responsible disclosure",
                        "Testing only on Fridays",
                        "Using a faster laptop",
                    ),
                    correctIndex = 1,
                    explanation = "Written permission and staying strictly within authorized scope define ethical security testing.",
                ),
            ),
        ),
    )

    val certificateTracks: List<CertificateTrack> = listOf(
        CertificateTrack(
            id = "track_foundations",
            title = "SAMARTH Cyber Hygiene & Fraud Shield",
            description = "Awarded for completing your first 2 cybersecurity learning activities (lessons, labs, or quizzes).",
            requiredCompletedCount = 2,
            badgeLabel = "LEVEL 1 • FOUNDATIONS",
        ),
        CertificateTrack(
            id = "track_defender",
            title = "SAMARTH Practical Cyber Defender",
            description = "Awarded for completing 5 hands-on lessons, practical labs, or incident challenges.",
            requiredCompletedCount = 5,
            badgeLabel = "LEVEL 2 • DEFENDER",
        ),
        CertificateTrack(
            id = "track_guardian",
            title = "SAMARTH AI-Age Cybersecurity Guardian",
            description = "Awarded for completing 9+ modules, labs, and challenges across the SAMARTH curriculum.",
            requiredCompletedCount = 9,
            badgeLabel = "LEVEL 3 • GUARDIAN",
        ),
    )

    val avatarOptions: List<Pair<String, String>> = listOf(
        "cyber_shield" to "Cyber Shield",
        "cyber_mentor" to "AI Mentor",
        "india_sentinel" to "Bharat Sentinel",
        "crypto_knight" to "Crypto Knight",
    )
}
