#!/bin/bash
# Verify Fail-Secure Certificate Pinning
# Checks that certificate pinning fails securely (throws exception) instead of falling back

set -e

echo "🔒 Verifying fail-secure certificate pinning..."

NETWORK_MODULE="app/src/main/java/com/example/byosync_merchant/common/NetworkModule.kt"
ERRORS=0

# Check that NetworkModule throws exception on pinning failure (not fallback)
if grep -q "createDevelopmentPinner()" "$NETWORK_MODULE" && \
   ! grep -A 5 "catch (e: IllegalStateException)" "$NETWORK_MODULE" | grep -q "throw IllegalStateException"; then
    echo "❌ ERROR: NetworkModule falls back to development pinner instead of failing securely"
    ERRORS=$((ERRORS + 1))
fi

# Verify exception is thrown in production
if ! grep -q "throw IllegalStateException" "$NETWORK_MODULE"; then
    echo "❌ ERROR: NetworkModule does not throw exception on pinning misconfiguration"
    ERRORS=$((ERRORS + 1))
fi

# Check CertificatePinningConfig throws exception if hashes not configured
CONFIG_FILE="app/src/main/java/com/example/byosync_merchant/common/utils/CertificatePinningConfig.kt"

if ! grep -q "throw IllegalStateException" "$CONFIG_FILE"; then
    echo "❌ ERROR: CertificatePinningConfig does not throw exception when misconfigured"
    ERRORS=$((ERRORS + 1))
fi

# Check that development pinner is only used in debug mode
if grep -B 5 "createDevelopmentPinner()" "$NETWORK_MODULE" | ! grep -q "isDebugMode"; then
    echo "⚠️  WARNING: Development pinner may be used in production (check BuildConfig.DEBUG)"
fi

if [ $ERRORS -eq 0 ]; then
    echo "✅ Fail-secure certificate pinning verified"
    exit 0
else
    echo "❌ Fail-secure certificate pinning verification failed with $ERRORS error(s)"
    exit 1
fi


