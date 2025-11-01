#!/bin/bash
# Verify TLS 1.3 Enforcement in NetworkModule.kt
# This script checks that TLS 1.3 is enforced and old TLS versions are blocked

set -e

echo "🔒 Verifying TLS 1.3 enforcement..."

NETWORK_MODULE="app/src/main/java/com/example/byosync_merchant/common/NetworkModule.kt"
ERRORS=0

# Check for TLS 1.3 ConnectionSpec
if ! grep -q "TlsVersion.TLS_1_3" "$NETWORK_MODULE"; then
    echo "❌ ERROR: TLS 1.3 not found in NetworkModule.kt"
    ERRORS=$((ERRORS + 1))
fi

# Check for ConnectionSpec configuration
if ! grep -q "ConnectionSpec.Builder" "$NETWORK_MODULE"; then
    echo "❌ ERROR: ConnectionSpec not configured"
    ERRORS=$((ERRORS + 1))
fi

# Check for connectionSpecs in OkHttpClient
if ! grep -q "connectionSpecs" "$NETWORK_MODULE"; then
    echo "❌ ERROR: connectionSpecs not applied to OkHttpClient"
    ERRORS=$((ERRORS + 1))
fi

# Verify TLS 1.3 is the only allowed version (no TLS 1.2, 1.1, 1.0)
if grep -q "TlsVersion.TLS_1_2\|TlsVersion.TLS_1_1\|TlsVersion.TLS_1_0" "$NETWORK_MODULE"; then
    echo "❌ ERROR: Old TLS versions (1.0, 1.1, 1.2) are still allowed"
    ERRORS=$((ERRORS + 1))
fi

if [ $ERRORS -eq 0 ]; then
    echo "✅ TLS 1.3 enforcement verified"
    exit 0
else
    echo "❌ TLS 1.3 enforcement verification failed with $ERRORS error(s)"
    exit 1
fi


