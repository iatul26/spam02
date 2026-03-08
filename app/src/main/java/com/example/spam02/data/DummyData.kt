package com.artex.droidaudit.data

val dummySmsList = listOf(
    SmsLog(
        sender = "Amazon",
        message = "Your package is out for delivery",
        threatLevel = ThreatLevel.SAFE,
        timestamp = System.currentTimeMillis()
    ),
    SmsLog(
        sender = "Unknown",
        message = "Click this link to win ₹10,000",
        threatLevel = ThreatLevel.PHISHING,
        timestamp = System.currentTimeMillis()
    ),
    SmsLog(
        sender = "Bank",
        message = "Your OTP is 458921",
        threatLevel = ThreatLevel.SPAM,
        timestamp = System.currentTimeMillis()
    )
)