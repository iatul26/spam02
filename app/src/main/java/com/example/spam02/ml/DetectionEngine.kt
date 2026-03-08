package com.artex.droidaudit.ml

import android.content.Context
import com.artex.droidaudit.data.ThreatLevel

class DetectionEngine(context: Context) {

    private val mlClassifier = SpamModelRunner(context)
    // Keywords commonly used in scams
    private val phishingKeywords = listOf("password", "urgent", "account locked", "verify identity")
    private val spamKeywords = listOf("winner", "lottery", "click here", "cash prize", "opt out")

    // Regex for common URL shorteners used by scammers
    private val suspiciousLinkRegex = Regex("(?i)\\b(bit\\.ly|tinyurl\\.com|ow\\.ly|t\\.co)\\b")

    fun analyzeMessage(message: String): ThreatLevel {
        val lowerCaseMsg = message.lowercase()

        // --- LAYER 1: HEURISTICS ---

        // 1. Check for Phishing (High severity)
        if (suspiciousLinkRegex.containsMatchIn(lowerCaseMsg)) {
            return ThreatLevel.PHISHING
        }
        if (phishingKeywords.any { lowerCaseMsg.contains(it) }) {
            return ThreatLevel.PHISHING
        }

        // 2. Check for obvious Spam
        if (spamKeywords.any { lowerCaseMsg.contains(it) }) {
            return ThreatLevel.SPAM
        }

        // --- LAYER 2: MACHINE LEARNING ---

        // If it passes the rules, let the AI decide the context
        return mlClassifier.classifyText(message)
    }
}