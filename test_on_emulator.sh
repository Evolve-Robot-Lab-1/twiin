#!/bin/bash
# Test on Android Emulator

echo "📱 Starting Android Emulator Test..."

# Build debug APK
echo "🔨 Building debug APK..."
./gradlew assembleDebug

# Check if emulator is running
if ! adb devices | grep -q emulator; then
    echo "⚠️  No emulator detected. Starting emulator..."
    echo "Please start an emulator from Android Studio first!"
    exit 1
fi

# Install on emulator
echo "📲 Installing on emulator..."
adb install -r app/build/outputs/apk/debug/app-debug.apk

# Launch app
echo "🚀 Launching app..."
adb shell am start -n com.evolve.twiin/.MainActivity

echo "✅ App launched on emulator!"
echo "📝 Now test the following:"
echo "   1. Enable Twiin keyboard in Android settings"
echo "   2. Configure OpenAI API key"
echo "   3. Test typing in messaging apps"
echo "   4. Check AI suggestions"
