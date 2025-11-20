#!/bin/bash
# Generate Android Signing Keystore

echo "🔐 Generating Android Keystore for Release Signing..."
echo ""
echo "This will create a keystore file to sign your release APK."
echo ""

# Set keystore name
KEYSTORE_FILE="twiin-release.keystore"
KEY_ALIAS="twiin-key"

# Check if keystore already exists
if [ -f "$KEYSTORE_FILE" ]; then
    echo "⚠️  Keystore already exists: $KEYSTORE_FILE"
    read -p "Do you want to overwrite it? (y/N): " -n 1 -r
    echo
    if [[ ! $REPLY =~ ^[Yy]$ ]]; then
        echo "❌ Aborted."
        exit 1
    fi
    rm "$KEYSTORE_FILE"
fi

# Generate keystore
echo "📝 Please answer the following questions:"
echo ""

keytool -genkey -v \
    -keystore "$KEYSTORE_FILE" \
    -alias "$KEY_ALIAS" \
    -keyalg RSA \
    -keysize 2048 \
    -validity 10000 \
    -storepass android \
    -keypass android

if [ $? -eq 0 ]; then
    echo ""
    echo "✅ Keystore generated successfully!"
    echo "📁 Location: $(pwd)/$KEYSTORE_FILE"
    echo "🔑 Alias: $KEY_ALIAS"
    echo ""
    echo "⚠️  IMPORTANT: Backup this file securely!"
    echo "   Without it, you cannot update your app in the future."
    echo ""
    echo "📝 Keystore details saved to: keystore.properties"

    # Create keystore.properties file
    cat > keystore.properties << EOF
storePassword=android
keyPassword=android
keyAlias=$KEY_ALIAS
storeFile=$KEYSTORE_FILE
EOF

    echo "✅ Ready to build release APK!"
else
    echo "❌ Failed to generate keystore"
    exit 1
fi
