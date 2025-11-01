#!/bin/bash
# Verify HTTP is disabled in production builds
# This script checks that production builds use HTTPS only

set -e

echo "🔒 Verifying HTTP is disabled in production..."

ERRORS=0

# Check build.gradle.kts for production URL
BUILD_FILE="app/build.gradle.kts"

if ! grep -q "BASE_URL_PROD.*https://" "$BUILD_FILE"; then
    echo "❌ ERROR: Production BASE_URL_PROD does not use HTTPS"
    ERRORS=$((ERRORS + 1))
fi

# Check that production URL is not HTTP
if grep -q "BASE_URL_PROD.*http://" "$BUILD_FILE"; then
    echo "❌ ERROR: Production BASE_URL_PROD uses HTTP (insecure)"
    ERRORS=$((ERRORS + 1))
fi

# Check NetworkModule.kt uses BuildConfig for URL selection
NETWORK_MODULE="app/src/main/java/com/example/byosync_merchant/common/NetworkModule.kt"

if ! grep -q "BuildConfig.BASE_URL_PROD" "$NETWORK_MODULE"; then
    echo "❌ ERROR: NetworkModule does not use BuildConfig.BASE_URL_PROD"
    ERRORS=$((ERRORS + 1))
fi

if ! grep -q "BuildConfig.DEBUG" "$NETWORK_MODULE"; then
    echo "❌ ERROR: NetworkModule does not check BuildConfig.DEBUG for URL selection"
    ERRORS=$((ERRORS + 1))
fi

# Check AndroidManifest.xml uses manifestPlaceholders
MANIFEST="app/src/main/AndroidManifest.xml"

if ! grep -q 'android:usesCleartextTraffic="\${useCleartextTraffic}"' "$MANIFEST"; then
    echo "❌ ERROR: AndroidManifest usesCleartextTraffic not using manifestPlaceholders"
    ERRORS=$((ERRORS + 1))
fi

# Check build.gradle.kts sets useCleartextTraffic to false in release
if ! grep -q 'manifestPlaceholders\["useCleartextTraffic"\] = "false"' "$BUILD_FILE"; then
    echo "❌ ERROR: Release build does not disable cleartext traffic"
    ERRORS=$((ERRORS + 1))
fi

# Check network_security_config.xml disables cleartext for production domain
NS_CONFIG="app/src/main/res/xml/network_security_config.xml"

if ! grep -q 'cleartextTrafficPermitted="false"' "$NS_CONFIG"; then
    echo "❌ ERROR: network_security_config.xml does not disable cleartext traffic"
    ERRORS=$((ERRORS + 1))
fi

if [ $ERRORS -eq 0 ]; then
    echo "✅ HTTP is properly disabled in production builds"
    exit 0
else
    echo "❌ HTTP verification failed with $ERRORS error(s)"
    exit 1
fi


