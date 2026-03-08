package com.artex.droidaudit.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.artex.droidaudit.data.AppDatabase
import com.artex.droidaudit.data.SmsLog
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn

// Using AndroidViewModel to easily get the application context for the database
class SpamViewModel(application: Application) : AndroidViewModel(application) {

    private val dao = AppDatabase.getDatabase(application).smsDao()

    // StateFlows expose the database streams to the UI
    val logs: StateFlow<List<SmsLog>> = dao.getAllLogs()
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    val scannedCount: StateFlow<Int> = dao.getTotalScanned()
        .stateIn(viewModelScope, SharingStarted.Lazily, 0)

    val blockedCount: StateFlow<Int> = dao.getThreatsBlocked()
        .stateIn(viewModelScope, SharingStarted.Lazily, 0)
}