#!/bin/bash
# Build Release APK for Distribution

set -e  # Exit on error

echo "🚀 Building Twiin Release APK..."
echo ""

# Colors
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
RED='\033[0;31m'
NC='\033[0m' # No Color

# Check if keystore exists
if [ ! -f "keystore.properties" ]; then
    echo -e "${YELLOW}⚠️  No keystore found!${NC}"
    echo ""
    echo "To build a signed release APK, you need a keystore."
    echo ""
    read -p "Do you want to generate one now? (Y/n): " -n 1 -r
    echo
    if [[ $REPLY =~ ^[Yy]$ ]] || [[ -z $REPLY ]]; then
        bash generate_keystore.sh
    else
        echo -e "${RED}❌ Cannot build release APK without keystore${NC}"
        echo "Building unsigned release APK instead..."
    fi
fi

echo ""
echo "🧹 Cleaning previous builds..."
./gradlew clean

echo ""
echo "🔨 Building Release APK..."
./gradlew assembleRelease

# Check if build succeeded
if [ $? -eq 0 ]; then
    echo ""
    echo -e "${GREEN}✅ Release APK built successfully!${NC}"
    echo ""

    # Find the APK
    APK_PATH="app/build/outputs/apk/release/app-release.apk"

    if [ -f "$APK_PATH" ]; then
        # Get APK size
        APK_SIZE=$(du -h "$APK_PATH" | cut -f1)

        echo "📦 APK Details:"
        echo "   Location: $APK_PATH"
        echo "   Size: $APK_SIZE"
        echo ""

        # Get APK info
        echo "📱 App Info:"
        ./gradlew -q app:printVersionInfo 2>/dev/null || echo "   Version: 1.0.0"
        echo "   Package: com.evolve.twiin"
        echo "   Min SDK: 26 (Android 8.0)"
        echo "   Target SDK: 34 (Android 14)"
        echo ""

        # Copy to easy location
        OUTPUT_DIR="release_apks"
        mkdir -p "$OUTPUT_DIR"
        TIMESTAMP=$(date +%Y%m%d_%H%M%S)
        OUTPUT_APK="$OUTPUT_DIR/twiin-v1.0.0-$TIMESTAMP.apk"
        cp "$APK_PATH" "$OUTPUT_APK"

        echo -e "${GREEN}📁 APK copied to: $OUTPUT_APK${NC}"
        echo ""
        echo "📤 Distribution Options:"
        echo "   1. Direct Install: adb install -r $OUTPUT_APK"
        echo "   2. Share file via USB, email, or cloud storage"
        echo "   3. Host on website for download"
        echo "   4. Upload to Google Play Console (for Play Store)"
        echo ""
        echo -e "${YELLOW}⚠️  Security Note:${NC}"
        echo "   Users must enable 'Install from Unknown Sources' to install"
        echo "   Or distribute via Google Play Store"
        echo ""

    else
        echo -e "${RED}❌ APK file not found at expected location${NC}"
        exit 1
    fi
else
    echo -e "${RED}❌ Build failed!${NC}"
    echo "Check the error messages above for details."
    exit 1
fi
