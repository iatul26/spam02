# 📱 SpamShield

An Android application that detects and classifies incoming SMS messages as **Safe**, **Spam**, or **Phishing** using a hybrid approach of **rule-based heuristics** and **on-device machine learning (TensorFlow Lite)**.

---
## 🚀 Features
- 📩 **Real-time SMS interception**
    
    - Listens to incoming SMS using a `BroadcastReceiver`
        
- 🧠 **Hybrid Detection Engine**
    
    - Rule-based filtering (keywords, suspicious links)
        
    - ML-based classification using TensorFlow Lite
        
- ⚠️ **Threat Classification**
    
    - `SAFE`
        
    - `SPAM`
        
    - `PHISHING`
        
- 🔔 **Instant Alerts**
    
    - Notifies users when spam or phishing messages are detected
        
- 🗂️ **Local SMS Log Storage**
    
    - Stores all processed messages using Room Database
        
- 📊 **Dashboard & History UI**
    
    - View scanned messages and threat statistics
        
---
## 🏗️ Architecture Overview
```
Incoming SMS
     ↓
SmsReceiver (BroadcastReceiver)
     ↓
DetectionEngine
  ├── Heuristics (keywords, regex)
  └── ML मॉडल (TensorFlow Lite)
     ↓
Threat Classification
     ↓
Room Database (SmsLog)
     ↓
UI (Jetpack Compose)
     ↓
Notification (if threat detected)
```
---
## 🧠 Detection Strategy

### 1. Heuristic Layer (Fast Rules)

- Detects:
    
    - Suspicious links (e.g. bit.ly, tinyurl)
        
    - Phishing keywords: `password`, `verify`, `urgent`
        
    - Spam keywords: `lottery`, `winner`, `cash prize`
        

### 2. Machine Learning Layer

- TensorFlow Lite model (`spam_classifier.tflite`)
    
- Uses:
    
    - Tokenization + vocabulary mapping
        
    - Fixed-length input (100 tokens)
        
- Outputs a spam probability score
    
---
## 📦 Tech Stack

- **Language:** Kotlin
    
- **UI:** Jetpack Compose
    
- **Database:** Room (SQLite)
    
- **ML:** TensorFlow Lite
    
- **Architecture:** MVVM (with ViewModel)
    
- **Async:** Kotlin Coroutines + Flow
    
---
## 🔐 Permissions Used

- `RECEIVE_SMS` – Listen for incoming messages
    
- `READ_SMS` – Read SMS content
    
- `POST_NOTIFICATIONS` – Show alerts (Android 13+)
    
---
## 📁 Project Structure
```
com.artex.droidaudit
│
├── data/
│   ├── SmsLog.kt
│   ├── SmsDao.kt
│   ├── AppDatabase.kt
│   └── Converters.kt
│
├── ml/
│   ├── DetectionEngine.kt
│   └── SpamModelRunner.kt
│
├── receiver/
│   ├── SmsReceiver.kt
│   └── NotificationHelper.kt
│
├── ui/
│   ├── HomeScreen.kt
│   ├── HistoryScreen.kt
│   └── SpamViewModel.kt
│
└── MainActivity.kt
```
---
## ⚙️ How It Works
1. **SMS Received**
    
    - `SmsReceiver` is triggered by Android system
        
2. **Message Processing**
    
    - Extract sender + message body
        
3. **Threat Analysis**
    
    - Passed to `DetectionEngine`
        
    - Heuristics → ML fallback
        
4. **Storage**
    
    - Saved in Room database (`SmsLog`)
        
5. **User Alert**
    
    - Notification shown if spam/phishing
        
6. **UI Update**
    
    - Live updates using Kotlin Flow
        
---
## 🧪 Sample Data

The app includes dummy SMS examples like:

- "Your package is out for delivery" → ✅ Safe
    
- "Click this link to win ₹10,000" → 🚨 Phishing
    
- "Your OTP is 458921" → ⚠️ Spam
    
---
## ⚠️ Limitations

- Requires SMS permissions (restricted on Play Store)
    
- ML model accuracy depends on training data
    
- Does not block SMS (only detects & alerts)
    
---
## 🔮 Possible Improvements

- 🚫 Auto-blocking spam messages
    
- ☁️ Cloud-based model updates
    
- 🌍 Multilingual support
    
- 📈 Better ML model (transformers / NLP)
    
- 🔍 Sender reputation analysis
