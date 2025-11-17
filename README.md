# Twiin - Digital Twin AI Keyboard

![Version](https://img.shields.io/badge/version-1.0.0-blue)
![Android](https://img.shields.io/badge/Android-8.0%2B-green)
![Kotlin](https://img.shields.io/badge/Kotlin-1.9.20-purple)

## 🚀 Overview

**Twiin** is an intelligent Android keyboard application that acts as your personal digital twin, learning your communication style and providing AI-powered suggestions in real-time. The app integrates seamlessly with messaging platforms like WhatsApp, Telegram, Instagram, and more.

### Key Features

#### 🎯 Core Features (v1.0)
- **AI-Powered Keyboard**: Custom InputMethodService with real-time AI suggestions
- **Smart Auto-Suggestions**: Context-aware text completions that match your style
- **Digital Twin Learning**: Learns from your typing patterns to personalize responses
- **Context Reading**: Optional accessibility service to read conversation context from messaging apps
- **Multi-Platform Support**: Works with WhatsApp, Telegram, Instagram, Facebook Messenger, and more

#### 🧠 AI & Personalization
- **Personality Engine**: Builds a profile of your communication style
- **Smart Reply**: Generate complete responses based on conversation context
- **Style Matching**: Suggestions match your tone (casual, formal, emoji usage, etc.)
- **Learning Mode**: Continuously improves from accepted suggestions

#### 🔒 Privacy & Security
- **Local-First**: All data stored locally on device
- **Encrypted Storage**: Sensitive data encrypted with Android Security Crypto
- **No Data Sharing**: Your typing data never leaves your device (unless you export it)
- **Optional AI API**: Choose to use OpenAI API or local models

## 📱 Architecture

### Tech Stack
- **Language**: Kotlin
- **UI Framework**: Jetpack Compose (Material 3)
- **Architecture**: MVVM with Repository pattern
- **Database**: Room (SQLite)
- **Dependency Injection**: Hilt/Dagger
- **Async**: Kotlin Coroutines + Flow
- **AI Integration**: OpenAI API (customizable)
- **Settings**: DataStore Preferences

### Project Structure

```
com.evolve.twiin/
├── accessibility/          # Context reading from messaging apps
│   └── TwiinAccessibilityService.kt
├── ai/                    # AI integration layer
│   ├── AIService.kt
│   └── OpenAIService.kt
├── data/
│   ├── local/            # Database
│   │   ├── TwiinDao.kt
│   │   └── TwiinDatabase.kt
│   ├── model/            # Data models
│   │   ├── Message.kt
│   │   ├── ConversationContext.kt
│   │   └── UserProfile.kt
│   ├── preferences/      # Settings management
│   │   └── SettingsManager.kt
│   └── repository/       # Data abstraction
│       └── TwiinRepository.kt
├── di/                   # Dependency injection
│   └── AppModule.kt
├── keyboard/             # Keyboard service
│   ├── TwiinKeyboardService.kt
│   ├── KeyboardViewModel.kt
│   └── KeyboardScreen.kt
├── personality/          # Digital twin engine
│   └── PersonalityEngine.kt
├── ui/                   # Main app UI
│   ├── MainViewModel.kt
│   └── theme/
└── MainActivity.kt
```

## 🛠️ Setup & Installation

### Prerequisites
- Android Studio Hedgehog (2023.1.1) or newer
- Android SDK 26+ (Android 8.0+)
- Kotlin 1.9.20+
- Gradle 8.2+

### Building the Project

1. **Clone the repository**
   ```bash
   git clone <repository-url>
   cd twiin
   ```

2. **Open in Android Studio**
   - Open Android Studio
   - Select "Open an existing project"
   - Navigate to the `twiin` directory

3. **Sync Gradle**
   - Android Studio will automatically sync Gradle
   - If not, go to File → Sync Project with Gradle Files

4. **Configure API Key (Optional)**
   - For AI features, you'll need an OpenAI API key
   - Get one from: https://platform.openai.com/api-keys
   - Enter it in the app settings after installation

5. **Build & Run**
   ```bash
   ./gradlew assembleDebug
   # Or use the Run button in Android Studio
   ```

### Installing on Device

1. **Enable Developer Options**
   - Go to Settings → About Phone
   - Tap "Build Number" 7 times
   - Go back to Settings → Developer Options
   - Enable "USB Debugging"

2. **Install APK**
   ```bash
   ./gradlew installDebug
   # Or use Android Studio's Run button
   ```

## 📖 User Guide

### First-Time Setup

1. **Open Twiin App**
   - Launch Twiin from your app drawer

2. **Enable Twiin Keyboard**
   - Tap "Enable Twiin Keyboard" button
   - This opens Android's input method settings
   - Enable "Twiin AI Keyboard"
   - Optionally set as default keyboard

3. **Configure AI (Recommended)**
   - Enter your OpenAI API key in the app
   - Or configure to use local models (future feature)

4. **Optional: Enable Context Reading**
   - Tap "Enable Context Reading" button
   - This opens Accessibility settings
   - Enable "Twiin Context Reader"
   - Grant permission to read screen content
   - This allows Twiin to understand conversation context

5. **Set Up Your Digital Twin**
   - Enter your name
   - Describe your personality and communication style
   - Example: "Friendly, casual, uses emojis often, tech enthusiast"

### Using the Keyboard

1. **Switch to Twiin**
   - When typing, long-press the space bar
   - Select "Twiin AI Keyboard"

2. **Auto-Suggestions**
   - Start typing
   - AI suggestions appear above the keyboard
   - Tap a suggestion to use it

3. **Smart Reply**
   - Tap "✨ Smart Reply" to generate a full response
   - Based on conversation context
   - Matches your communication style

4. **Learning Mode**
   - With learning enabled, Twiin learns from:
     - Messages you type
     - Suggestions you accept/reject
     - Your word choices and patterns

### Settings & Customization

#### AI Configuration
- **API Key**: Your OpenAI API key
- **AI Provider**: Choose between OpenAI, local models (future)

#### Preferences
- **Auto Suggestions**: Enable/disable real-time suggestions
- **Context Reading**: Read conversation context from apps
- **Learning Mode**: Allow Twiin to learn from your typing
- **Vibration**: Haptic feedback on key press
- **Suggestion Delay**: How long to wait before suggesting (default: 1s)
- **Max Suggestions**: Number of suggestions to show (1-5)

#### Digital Twin Profile
- **Name**: Your name
- **Personality**: Description of your communication style
- **Communication Style**: Auto-detected (casual, formal, emoji-heavy, etc.)
- **Common Phrases**: Learned from your typing

#### Data Management
- **Export Data**: Save your digital twin profile and typing history
- **Import Data**: Restore from backup
- **Clear Data**: Reset all learning (irreversible)

## 🔧 Development

### Running Tests
```bash
# Unit tests
./gradlew test

# Instrumented tests (requires device/emulator)
./gradlew connectedAndroidTest
```

### Building Release APK
```bash
./gradlew assembleRelease
```

The APK will be in: `app/build/outputs/apk/release/`

### Code Quality
```bash
# Lint checks
./gradlew lint

# Format code
./gradlew ktlintFormat
```

## 🔐 Privacy & Security

### Data Collection
- **Local Only**: All typing data stored locally on your device
- **No Telemetry**: No usage data sent to our servers
- **API Calls**: Only AI API calls (OpenAI) if configured
  - Only sends: current text + recent messages (for context)
  - Does not send: personal info, contacts, full conversations

### Data Storage
- **Room Database**: Encrypted at rest (Android Security Crypto)
- **DataStore**: Settings encrypted
- **Location**: `/data/data/com.evolve.twiin/` (app-private storage)

### Permissions
- **INTERNET**: Required for AI API calls
- **VIBRATE**: Haptic feedback
- **ACCESSIBILITY_SERVICE**: Optional, for reading conversation context
  - Only reads text from messaging apps you approve
  - Can be disabled anytime in Android settings

### Security Best Practices
- Never hardcode API keys in the app
- Use Android Keystore for sensitive data
- Regular security audits
- Open-source for transparency

## 🚧 Roadmap

### v1.1 (Next Release)
- [ ] Local AI models (TensorFlow Lite)
- [ ] Offline mode
- [ ] Multi-language support
- [ ] Voice input integration
- [ ] Clipboard manager

### v1.2
- [ ] Themes and customization
- [ ] Gesture typing
- [ ] GIF keyboard integration
- [ ] Productivity shortcuts
- [ ] Backup to cloud (encrypted)

### v2.0
- [ ] Multiple digital twin personas
- [ ] Smart scheduling from messages
- [ ] Integration with calendar/tasks
- [ ] Advanced NLP features
- [ ] Predictive text improvements

## 🤝 Contributing

Contributions are welcome! Please see [CONTRIBUTING.md](CONTRIBUTING.md) for guidelines.

### Development Setup
1. Fork the repository
2. Create a feature branch: `git checkout -b feature/amazing-feature`
3. Commit changes: `git commit -m 'Add amazing feature'`
4. Push to branch: `git push origin feature/amazing-feature`
5. Open a Pull Request

## 📄 License

This project is licensed under the MIT License - see [LICENSE](LICENSE) file for details.

## 🙏 Acknowledgments

- OpenAI for GPT API
- Android Jetpack team
- Jetpack Compose community
- All contributors

## 📞 Support

- **Issues**: [GitHub Issues](https://github.com/evolve-robot-lab/twiin/issues)
- **Discussions**: [GitHub Discussions](https://github.com/evolve-robot-lab/twiin/discussions)
- **Email**: support@twiin.app

## 🎯 Quick Start Checklist

- [ ] Build project in Android Studio
- [ ] Install on device
- [ ] Enable Twiin keyboard in Android settings
- [ ] Configure OpenAI API key
- [ ] (Optional) Enable accessibility service
- [ ] Set up digital twin profile
- [ ] Start typing and enjoy AI suggestions!

---

**Made with ❤️ by Evolve Robot Lab**
