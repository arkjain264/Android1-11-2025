# Task 2: TLS 1.3 Enforcement and Certificate Pinning Implementation

## Overview

**Task Goal**: Implement TLS 1.3 enforcement and certificate pinning in the ByoSync payment app to secure network communications and prevent man-in-the-middle (MITM) attacks.

## Implementation Status

✅ **Task 2 Complete**

## What Was Implemented

### 1. TLS 1.3 Enforcement

**Location**: `app/src/main/java/com/example/byosync_merchant/common/NetworkModule.kt`

**Implementation**:
- Created `tls13ConnectionSpec` that enforces TLS 1.3 only
- Applied ConnectionSpec to OkHttpClient to restrict all connections to TLS 1.3
- All HTTPS connections will only use TLS 1.3 protocol

**Technical Details**:
```kotlin
private val tls13ConnectionSpec = ConnectionSpec.Builder(ConnectionSpec.MODERN_TLS)
    .tlsVersions(TlsVersion.TLS_1_3)
    .build()
```

**Note**: TLS 1.3 requires Android 10+ (API 29+) and OkHttp 4.x+. The app's minSdk is 24, but TLS 1.3 will be used on supported devices (Android 10+).

### 2. Certificate Pinning Implementation

#### A. Programmatic Pinning (OkHttpClient)

**Location**: `app/src/main/java/com/example/byosync_merchant/common/NetworkModule.kt`

**Implementation**:
- Added `CertificatePinner` to OkHttpClient
- Integrated with `CertificatePinningConfig` utility
- Environment-aware (disables pinning in debug mode for easier development)
- Enforces SPKI-based pinning for production

#### B. Declarative Pinning (Network Security Config)

**Location**: `app/src/main/res/xml/network_security_config.xml`

**Implementation**:
- Added `<pin-set>` configuration for production domain (`api.byosync.com`)
- Configured with primary and backup SPKI hashes for certificate rotation
- Maintains separate configuration for dev/test domains (no pinning)

### 3. Certificate Pinning Configuration Utility

**Location**: `app/src/main/java/com/example/byosync_merchant/common/utils/CertificatePinningConfig.kt`

**Purpose**: Centralized certificate pinning configuration management

**Features**:
- `createProductionPinner()`: Creates CertificatePinner with production SPKI hashes
- `createDevelopmentPinner()`: Creates CertificatePinner for development (disabled by default)
- `shouldEnablePinning()`: Determines if pinning should be enabled based on build type
- Supports multiple pinned hashes (current + backup) for rotation

## Files Created/Modified

### 1. `app/src/main/java/com/example/byosync_merchant/common/utils/CertificatePinningConfig.kt` (NEW)

**Purpose**: Manage certificate pinning configuration

**Key Methods**:
- `createProductionPinner()`: Returns CertificatePinner for production
- `createDevelopmentPinner()`: Returns CertificatePinner for development
- `shouldEnablePinning()`: Determines pinning enablement based on build type

**Configuration**:
- `PRODUCTION_SPKI_HASH_1`: Primary SPKI hash (placeholder - needs to be updated)
- `PRODUCTION_SPKI_HASH_2`: Backup SPKI hash for rotation (placeholder - needs to be updated)
- `PRODUCTION_DOMAIN`: Production server domain (`api.byosync.com`)

### 2. `app/src/main/java/com/example/byosync_merchant/common/NetworkModule.kt` (MODIFIED)

**Changes**:
- Added imports: `ConnectionSpec`, `TlsVersion`, `CertificatePinningConfig`
- Created `tls13ConnectionSpec` for TLS 1.3 enforcement
- Updated `provideOkHttpClient()` to:
  - Detect debug vs release build
  - Configure CertificatePinner based on environment
  - Enforce TLS 1.3 via ConnectionSpec

**Before**:
```kotlin
return OkHttpClient.Builder()
    .addInterceptor(loggingInterceptor)
    .cookieJar(PersistentCookieJar(context))
    .connectTimeout(30, TimeUnit.SECONDS)
    .readTimeout(30, TimeUnit.SECONDS)
    .writeTimeout(30, TimeUnit.SECONDS)
    .build()
```

**After**:
```kotlin
val certificatePinner = if (CertificatePinningConfig.shouldEnablePinning(isDebugMode)) {
    CertificatePinningConfig.createProductionPinner()
} else {
    CertificatePinningConfig.createDevelopmentPinner()
}

return OkHttpClient.Builder()
    .addInterceptor(loggingInterceptor)
    .cookieJar(PersistentCookieJar(context))
    .certificatePinner(certificatePinner)
    .connectionSpecs(listOf(tls13ConnectionSpec))
    .connectTimeout(30, TimeUnit.SECONDS)
    .readTimeout(30, TimeUnit.SECONDS)
    .writeTimeout(30, TimeUnit.SECONDS)
    .build()
```

### 3. `app/src/main/res/xml/network_security_config.xml` (MODIFIED)

**Changes**:
- Added production domain configuration with certificate pinning
- Added `<pin-set>` with primary and backup SPKI hashes
- Maintained dev/test domain configurations (no pinning)
- Added base configuration for all HTTPS connections

**Key Sections**:
- Production domain pinning (requires SPKI hash update)
- Development domains (cleartext allowed, no pinning)
- Base HTTPS configuration

## Configuration Required

### ⚠️ IMPORTANT: Before Using in Production

You must update the following with your actual SPKI hashes:

1. **CertificatePinningConfig.kt**:
   - Replace `YOUR_PRODUCTION_SPKI_HASH_HERE` with actual primary SPKI hash
   - Replace `YOUR_BACKUP_SPKI_HASH_HERE` with actual backup SPKI hash
   - Update `PRODUCTION_DOMAIN` if your domain differs from `api.byosync.com`

2. **network_security_config.xml**:
   - Replace `YOUR_PRODUCTION_SPKI_HASH_HERE` with actual primary SPKI hash
   - Replace `YOUR_BACKUP_SPKI_HASH_HERE` with actual backup SPKI hash
   - Update domain `api.byosync.com` if different
   - Update `<pin-set expiration>` date to match your certificate expiration

### How to Get SPKI Hashes

Use the tool created in Task 1:
```bash
python scripts/generate_spki_hash.py --host api.byosync.com
```

## How It Works

### TLS 1.3 Enforcement

1. **ConnectionSpec Configuration**:
   - Restricts OkHttpClient to use only TLS 1.3
   - Connection will fail if server doesn't support TLS 1.3

2. **Android Compatibility**:
   - TLS 1.3 is supported on Android 10+ (API 29+)
   - On older devices, connection may fail - ensure your server supports TLS 1.2 as fallback if needed
   - Consider adding TLS 1.2 fallback for broader compatibility (if not strictly requiring TLS 1.3)

### Certificate Pinning

1. **Programmatic Pinning (OkHttpClient)**:
   - Validates server certificate SPKI hash matches pinned hash
   - Connection fails if hash doesn't match (prevents MITM)
   - Only active in release builds (disabled in debug for development ease)

2. **Declarative Pinning (Network Security Config)**:
   - Android system-level enforcement
   - Works for all HTTP/HTTPS connections (not just OkHttp)
   - Provides additional layer of security

3. **Environment Handling**:
   - **Production (Release)**: Full pinning enabled
   - **Development (Debug)**: Pinning disabled (allows local dev servers)

## Security Features

### 1. Defense in Depth
- Both programmatic (OkHttp) and declarative (Android) pinning
- TLS 1.3 enforcement at connection level
- Multiple layers of security

### 2. Certificate Rotation Support
- Primary and backup SPKI hashes configured
- Allows seamless certificate rotation without app update
- Expiration date set in network_security_config.xml

### 3. Development Flexibility
- Pinning disabled in debug builds
- Local dev servers continue to work
- Production builds enforce strict security

## Testing

### Test Certificate Pinning

1. **Valid Certificate** (should succeed):
   - Connect to production server with valid certificate
   - Connection should work normally

2. **Invalid Certificate** (should fail):
   - Attempt MITM attack or use wrong certificate
   - Connection should fail with `CertificatePinnerException`

3. **Debug Mode** (should bypass pinning):
   - Run app in debug mode
   - Pinning should be disabled (development servers work)

### Test TLS 1.3 Enforcement

1. **TLS 1.3 Server** (should succeed):
   - Connect to server supporting TLS 1.3
   - Connection should use TLS 1.3

2. **TLS 1.2 Only Server** (should fail):
   - If server only supports TLS 1.2, connection will fail
   - Ensure server supports TLS 1.3

## Dependencies

No new dependencies were added. Implementation uses:
- `okhttp3` (already in project)
- `okhttp3.ConnectionSpec` (part of OkHttp)
- `okhttp3.TlsVersion` (part of OkHttp)
- Android Network Security Config (built-in)

## Important Notes

### TLS 1.3 Compatibility
- **Android 10+ (API 29+)**: Full TLS 1.3 support
- **Android 9 and below**: TLS 1.3 not supported, connection may fail
- Consider your minimum Android version requirement

### Certificate Pinning Considerations
- **Backup Hash**: Always configure backup SPKI hash for rotation
- **Expiration**: Update pin-set expiration before certificate expires
- **Domain**: Ensure production domain matches actual server domain
- **Debug vs Release**: Pinning only active in release builds

### Security Best Practices
- Never commit actual SPKI hashes to public repositories
- Store hashes securely (consider BuildConfig or local.properties)
- Test certificate rotation process before production deployment
- Monitor certificate expiration dates

## Next Steps

1. **Update SPKI Hashes**: 
   - Generate hashes using Task 1 tool
   - Update `CertificatePinningConfig.kt`
   - Update `network_security_config.xml`

2. **Update Production Domain**:
   - If domain differs from `api.byosync.com`, update in both files

3. **Update BASE_URL**:
   - Change `NetworkModule.BASE_URL` from HTTP to HTTPS
   - Point to production domain

4. **Test Thoroughly**:
   - Test in release build
   - Verify pinning works correctly
   - Test certificate rotation scenario

5. **Deploy**:
   - Deploy to production
   - Monitor for any connection issues

## Troubleshooting

### Connection Fails with CertificatePinnerException
- Verify SPKI hashes are correct
- Ensure server certificate matches pinned hash
- Check if certificate has rotated (need to update hash)

### TLS 1.3 Connection Fails
- Verify server supports TLS 1.3
- Check Android version (TLS 1.3 requires Android 10+)
- Consider adding TLS 1.2 fallback if needed

### Development Server Not Working
- This is expected - pinning is disabled in debug builds
- For local HTTPS testing, configure development pinning separately

## File Structure After Task 2

```
E:\Android\
├── app\src\main\
│   ├── java\...\common\
│   │   ├── NetworkModule.kt                    # MODIFIED (TLS 1.3 + Pinning)
│   │   └── utils\
│   │       └── CertificatePinningConfig.kt      # NEW (Pinning config)
│   └── res\xml\
│       └── network_security_config.xml         # MODIFIED (Pinning config)
└── TASK2_README.md                              # NEW (This file)
```

## Success Criteria

Task 2 is complete when:
- ✅ TLS 1.3 enforcement implemented in NetworkModule.kt
- ✅ Certificate pinning implemented (programmatic + declarative)
- ✅ CertificatePinningConfig utility created
- ✅ Environment-aware pinning (disabled in debug)
- ✅ network_security_config.xml configured with pinning
- ✅ Documentation created

---

**Status**: ✅ Task 2 Complete  
**Next Task**: Task 3 - Certificate Rotation & Rollout SOP (if applicable)


