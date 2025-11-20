# 🚀 Twiin App - Quick Start Guide

## Three-Step Testing

### Step 1: Connect Your Android Device

```bash
# Enable Developer Options on your phone:
# 1. Go to Settings → About Phone
# 2. Tap "Build Number" 7 times
# 3. Go back to Settings → Developer Options
# 4. Enable "USB Debugging"
# 5. Connect phone via USB
```

### Step 2: Run the Magic Command

```bash
cd /home/user/twiin
./twiin.sh quick
```

This will:
- ✅ Build the debug APK
- ✅ Install on your device
- ✅ Launch the app automatically

### Step 3: Configure & Test

On your phone:
1. Open Twiin app
2. Tap "Enable Twiin Keyboard"
3. Turn on the keyboard in Android settings
4. Enter your OpenAI API key
5. Open WhatsApp (or any messaging app)
6. Long-press spacebar → Select "Twiin AI Keyboard"
7. Start typing → See AI suggestions! 🎉

---

## Alternative: Interactive Menu

```bash
./twiin.sh
```

This shows a menu with all options:
- Test on device
- Test on emulator
- Build release APK
- And more!

---

## Building Release APK for Distribution

```bash
# One-time setup: Generate signing key
./generate_keystore.sh

# Build signed APK
./build_release.sh
```

Your APK will be in: `release_apks/twiin-v1.0.0-TIMESTAMP.apk`

---

## Manual Testing in Android Studio

1. **Open Project**
   ```bash
   # In Android Studio: File → Open
   # Select: /home/user/twiin
   ```

2. **Wait for Gradle Sync** (first time takes 2-5 minutes)

3. **Click Run** (green play button) or press `Shift+F10`

4. **Select Device** from dropdown

5. **App installs and launches!**

---

## Common Issues

### "SDK not found"
- Edit `local.properties`
- Set: `sdk.dir=/path/to/your/Android/Sdk`

### "Device not detected"
- Check USB debugging is enabled
- Run: `adb devices` to verify connection
- Try different USB cable/port

### "Gradle sync failed"
- Check internet connection (needs to download dependencies)
- Try: Tools → Gradle → Sync Project with Gradle Files

### "Build failed"
- Check Java/Kotlin versions
- Android Studio should auto-download required SDK versions
- Check build errors in Build tab

---

## Testing Checklist

After installing, test these features:

### Basic (5 minutes)
- [ ] App opens without crash
- [ ] Enable keyboard in settings
- [ ] Keyboard appears when typing
- [ ] Basic typing works

### AI Features (10 minutes)
- [ ] Configure API key
- [ ] Type a message, see suggestions
- [ ] Accept a suggestion
- [ ] Try "Smart Reply" button

### Advanced (15 minutes)
- [ ] Set up personality profile
- [ ] Type 10+ messages
- [ ] Check statistics
- [ ] Enable accessibility service
- [ ] Test context-aware replies

See `TESTING_GUIDE.md` for comprehensive testing.

---

## File Locations

After building:
- **Debug APK**: `app/build/outputs/apk/debug/app-debug.apk`
- **Release APK**: `app/build/outputs/apk/release/app-release.apk`
- **Copied Release**: `release_apks/twiin-v1.0.0-TIMESTAMP.apk`

---

## Distribution Options

### Option 1: Direct Install (Testing)
```bash
# Share APK file via:
# - USB transfer
# - Email
# - Cloud storage (Dropbox, Google Drive)
# - Messaging app

# On receiving device:
# 1. Enable "Install from Unknown Sources"
# 2. Open APK file
# 3. Tap "Install"
```

### Option 2: Google Play Store (Production)
1. Create Google Play Developer account ($25 one-time fee)
2. Go to: https://play.google.com/console
3. Create new app
4. Upload signed APK
5. Fill in store listing
6. Submit for review

### Option 3: Self-Hosted
1. Upload APK to your website
2. Share download link
3. Users download and install

---

## Quick Commands Reference

```bash
# Build & install in one command
./twiin.sh quick

# Interactive menu
./twiin.sh

# Build release APK
./build_release.sh

# Test on device
./test_on_device.sh

# Clean build
./gradlew clean

# View logs
adb logcat | grep Twiin
```

---

## Performance Expectations

| Action | Expected Time |
|--------|---------------|
| First Gradle sync | 2-5 minutes |
| Build debug APK | 30-60 seconds |
| Build release APK | 1-2 minutes |
| Install on device | 5-10 seconds |
| App launch | 1-2 seconds |
| AI suggestion | 1-2 seconds |

---

## Need Help?

- **Detailed Testing**: See `TESTING_GUIDE.md`
- **Full Documentation**: See `README.md`
- **Build Logs**: Check Android Studio Build tab
- **Runtime Logs**: Run `adb logcat`

---

## Ready for Production?

✅ Checklist:
- [ ] All tests pass (see TESTING_GUIDE.md)
- [ ] Tested on multiple devices
- [ ] Tested on different Android versions
- [ ] No crashes during 1 hour of use
- [ ] Release APK built and signed
- [ ] APK tested on fresh device
- [ ] Privacy policy prepared
- [ ] Store listing ready (if using Play Store)

---

## Next Steps

1. **Test thoroughly** - Use TESTING_GUIDE.md
2. **Fix any bugs** found during testing
3. **Gather feedback** from beta testers
4. **Iterate** on design and features
5. **Publish** to Play Store or distribute directly

**Good luck! 🚀**
