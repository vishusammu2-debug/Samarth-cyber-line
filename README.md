# SAMARTH — AI-Powered Cybersecurity Education

**SAMARTH** (*Made in India* | *Learn. Defend. Protect.*) is a native Android application built with **Kotlin**, **Jetpack Compose**, **Material 3**, **Firebase Auth & Cloud Firestore**, and **Firebase AI Logic (Gemini)**.

## Features
- **Dynamic Student Identity**: Authenticates students with Google Sign-In via Jetpack Credential Manager, retrieves their profile from Firebase Auth / Firestore, greets them dynamically (`Welcome Back, [Name]!` or `Welcome, Student!`), and synchronizes edits across the Dashboard, AI Chat, 4D Tutors, Progress, and Certificates.
- **SAMARTH AI & 4D Cyber Tutors**: Streaming AI cybersecurity mentoring (`SAMARTH AI`, `Kavach 4D`, `Drishti 4D`, `Astra 4D`) powered by Firebase AI Logic (`gemini-4-hydrogen` with `gemini-3.5-flash-lite` failover) and App Check.
- **Video Theory, Challenges & AI Quizzes**: Structured cybersecurity curriculum + Gemini-generated adaptive quizzes + Firestore score persistence.
- **Practical Cyber Labs**: Interactive simulations for Phishing/UPI inspection, Password Entropy calculation, Firewall Port hardening, URL verification, SQL Injection sanitization, and Wi-Fi auditing.
- **Verified Certificates**: Dynamic certificate generation bound to the student's verified profile display name with Android Share Sheet export.
- **Language & Offline Mode**: English, Hindi, and Hinglish support with Firestore offline persistence.
