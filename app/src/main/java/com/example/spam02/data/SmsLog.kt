package com.artex.droidaudit.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.TypeConverter

@Entity(tableName = "sms_logs")
data class SmsLog(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val sender: String,
    val message: String,
    val threatLevel: ThreatLevel,
    val timestamp: Long // Unix timestamp for easier sorting
)

enum class ThreatLevel {
    SAFE, SPAM, PHISHING
}

// Room doesn't know how to save Enums by default, so we convert them to Strings
class Converters {
    @TypeConverter
    fun toThreatLevel(value: String) = enumValueOf<ThreatLevel>(value)

    @TypeConverter
    fun fromThreatLevel(value: ThreatLevel) = value.name
}