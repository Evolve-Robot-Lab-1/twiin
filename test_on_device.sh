#!/bin/bash
# Test on Real Android Device

echo "📱 Testing on Real Device..."

# Check if device is connected
if ! adb devices | grep -q "device$"; then
    echo "❌ No device connected!"
    echo "📝 To connect your device:"
    echo "   1. Enable Developer Options (tap Build Number 7 times)"
    echo "   2. Enable USB Debugging in Developer Options"
    echo "   3. Connect via USB"
    echo "   4. Accept USB debugging prompt on phone"
    exit 1
fi

echo "✅ Device detected!"
adb devices

# Build debug APK
echo "🔨 Building debug APK..."
./gradlew assembleDebug

# Install on device
echo "📲 Installing on device..."
adb install -r app/build/outputs/apk/debug/app-debug.apk

# Launch app
echo "🚀 Launching app..."
adb shell am start -n com.evolve.twiin/.MainActivity

echo "✅ App installed and launched!"
echo ""
echo "📝 Testing Checklist:"
echo "   ☐ Open app, go through setup"
echo "   ☐ Settings → Language & Input → Keyboard"
echo "   ☐ Enable 'Twiin AI Keyboard'"
echo "   ☐ Open WhatsApp or any messaging app"
echo "   ☐ Long-press space bar → Select Twiin"
echo "   ☐ Start typing → Check for AI suggestions"
echo "   ☐ Tap ✨ Smart Reply → Verify it generates reply"
echo "   ☐ Enable accessibility service (optional)"
echo "   ☐ Check Settings → Statistics"
