#!/bin/bash
# Twiin App - Master Build & Test Script
# One command to rule them all!

set -e

# Colors
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
RED='\033[0;31m'
BLUE='\033[0;34m'
NC='\033[0m'

# Banner
echo -e "${BLUE}"
cat << "EOF"
╔═══════════════════════════════════════╗
║                                       ║
║      Twiin AI Keyboard Builder       ║
║     Digital Twin Assistant v1.0      ║
║                                       ║
╚═══════════════════════════════════════╝
EOF
echo -e "${NC}"

# Show menu
show_menu() {
    echo ""
    echo -e "${GREEN}What would you like to do?${NC}"
    echo ""
    echo "  1) 🧪 Test on connected device (debug)"
    echo "  2) 📱 Test on emulator"
    echo "  3) 📦 Build release APK"
    echo "  4) 🔐 Generate keystore"
    echo "  5) 🧹 Clean build"
    echo "  6) 📊 Show build info"
    echo "  7) 📝 View testing guide"
    echo "  8) 🚀 Quick build & install"
    echo "  9) ❌ Exit"
    echo ""
    read -p "Select option (1-9): " choice
    echo ""
}

# Check if device is connected
check_device() {
    if ! adb devices | grep -q "device$"; then
        echo -e "${YELLOW}⚠️  No device connected!${NC}"
        echo ""
        echo "Please connect your Android device via USB and enable USB debugging."
        echo ""
        read -p "Press Enter when device is connected..."
        if ! adb devices | grep -q "device$"; then
            echo -e "${RED}❌ Still no device detected. Exiting.${NC}"
            exit 1
        fi
    fi
    echo -e "${GREEN}✅ Device connected!${NC}"
    adb devices
    echo ""
}

# Build debug APK
build_debug() {
    echo -e "${BLUE}🔨 Building debug APK...${NC}"
    ./gradlew assembleDebug
    if [ $? -eq 0 ]; then
        echo -e "${GREEN}✅ Debug APK built successfully!${NC}"
        return 0
    else
        echo -e "${RED}❌ Build failed!${NC}"
        return 1
    fi
}

# Install on device
install_on_device() {
    local apk_path=$1
    echo -e "${BLUE}📲 Installing on device...${NC}"
    adb install -r "$apk_path"
    if [ $? -eq 0 ]; then
        echo -e "${GREEN}✅ App installed successfully!${NC}"
        return 0
    else
        echo -e "${RED}❌ Installation failed!${NC}"
        return 1
    fi
}

# Launch app
launch_app() {
    echo -e "${BLUE}🚀 Launching app...${NC}"
    adb shell am start -n com.evolve.twiin/.MainActivity
    if [ $? -eq 0 ]; then
        echo -e "${GREEN}✅ App launched!${NC}"
    fi
}

# Main logic
case "${1:-menu}" in
    "menu")
        while true; do
            show_menu
            case $choice in
                1)
                    # Test on device
                    echo -e "${BLUE}=== Test on Device ===${NC}"
                    check_device
                    build_debug
                    install_on_device "app/build/outputs/apk/debug/app-debug.apk"
                    launch_app
                    echo ""
                    echo -e "${GREEN}📝 Testing Checklist:${NC}"
                    echo "  ☐ Enable keyboard in Android settings"
                    echo "  ☐ Configure OpenAI API key"
                    echo "  ☐ Test in WhatsApp or messaging app"
                    echo "  ☐ Try AI suggestions"
                    echo ""
                    read -p "Press Enter to continue..."
                    ;;
                2)
                    # Test on emulator
                    echo -e "${BLUE}=== Test on Emulator ===${NC}"
                    build_debug
                    echo ""
                    echo "📱 Make sure an emulator is running!"
                    echo "   (Start one from Android Studio → Device Manager)"
                    echo ""
                    read -p "Press Enter when emulator is ready..."
                    install_on_device "app/build/outputs/apk/debug/app-debug.apk"
                    launch_app
                    read -p "Press Enter to continue..."
                    ;;
                3)
                    # Build release
                    echo -e "${BLUE}=== Build Release APK ===${NC}"
                    bash build_release.sh
                    read -p "Press Enter to continue..."
                    ;;
                4)
                    # Generate keystore
                    echo -e "${BLUE}=== Generate Keystore ===${NC}"
                    bash generate_keystore.sh
                    read -p "Press Enter to continue..."
                    ;;
                5)
                    # Clean
                    echo -e "${BLUE}=== Clean Build ===${NC}"
                    ./gradlew clean
                    echo -e "${GREEN}✅ Build cleaned!${NC}"
                    read -p "Press Enter to continue..."
                    ;;
                6)
                    # Show info
                    echo -e "${BLUE}=== Build Info ===${NC}"
                    echo ""
                    echo "📦 App Name: Twiin AI Keyboard"
                    echo "📱 Package: com.evolve.twiin"
                    echo "🔢 Version: 1.0.0"
                    echo "🎯 Min SDK: 26 (Android 8.0)"
                    echo "🎯 Target SDK: 34 (Android 14)"
                    echo ""
                    if [ -f "app/build/outputs/apk/debug/app-debug.apk" ]; then
                        APK_SIZE=$(du -h "app/build/outputs/apk/debug/app-debug.apk" | cut -f1)
                        echo "📁 Debug APK Size: $APK_SIZE"
                    fi
                    if [ -f "app/build/outputs/apk/release/app-release.apk" ]; then
                        APK_SIZE=$(du -h "app/build/outputs/apk/release/app-release.apk" | cut -f1)
                        echo "📁 Release APK Size: $APK_SIZE"
                    fi
                    echo ""
                    read -p "Press Enter to continue..."
                    ;;
                7)
                    # Testing guide
                    echo -e "${BLUE}=== Testing Guide ===${NC}"
                    if [ -f "TESTING_GUIDE.md" ]; then
                        less TESTING_GUIDE.md || cat TESTING_GUIDE.md
                    else
                        echo "Testing guide not found!"
                    fi
                    read -p "Press Enter to continue..."
                    ;;
                8)
                    # Quick build & install
                    echo -e "${BLUE}=== Quick Build & Install ===${NC}"
                    check_device
                    build_debug && \
                    install_on_device "app/build/outputs/apk/debug/app-debug.apk" && \
                    launch_app
                    echo -e "${GREEN}✅ Done! App is running on your device.${NC}"
                    read -p "Press Enter to continue..."
                    ;;
                9)
                    echo -e "${GREEN}👋 Goodbye!${NC}"
                    exit 0
                    ;;
                *)
                    echo -e "${RED}Invalid option. Please try again.${NC}"
                    sleep 1
                    ;;
            esac
        done
        ;;
    "build")
        build_debug
        ;;
    "release")
        bash build_release.sh
        ;;
    "install")
        check_device
        install_on_device "app/build/outputs/apk/debug/app-debug.apk"
        ;;
    "quick")
        check_device
        build_debug && install_on_device "app/build/outputs/apk/debug/app-debug.apk" && launch_app
        ;;
    *)
        echo "Usage: $0 [menu|build|release|install|quick]"
        exit 1
        ;;
esac
