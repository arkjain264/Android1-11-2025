# TLS 1.3 + Certificate Pinning - Part 2: Core Implementation Files

## 📋 Table of Contents

1. [NetworkModule.kt - Core Networking Configuration](#networkmodulekt)
2. [CertificatePinningConfig.kt - Pinning Configuration](#certificatepinningconfigkt)
3. [CertificatePinningInterceptor.kt - Error Interceptor](#certificatepinninginterceptorkt)
4. [CertificatePinningErrorHandler.kt - Error Handler](#certificatepinningerrorhandlerkt)
5. [CertificatePinRotationManager.kt - Rotation Manager](#certificatepinrotationmanagerkt)
6. [PinRotationConfig.kt - Secure Storage](#pinrotationconfigkt)
7. [Repository Files - Error Handling Integration](#repository-files)

---

## NetworkModule.kt - Core Networking Configuration

### File Location
```
app/src/main/java/com/example/byosync_merchant/common/NetworkModule.kt
```

### Purpose
This is the **central networking module** that configures OkHttpClient with:
- ✅ TLS 1.3 enforcement
- ✅ Certificate pinning
- ✅ Error handling interceptors
- ✅ Environment-aware configuration (debug vs release)

### Why This File?
OkHttpClient is the HTTP client used by Retrofit for all API calls. This module configures it once at app startup, and all network requests use this secure configuration.

### Code Explanation

#### 1. TLS 1.3 Connection Spec

```kotlin
/**
 * TLS 1.3 Connection Spec for enforcing TLS 1.3 only
 * 
 * SECURITY ENFORCEMENT:
 * - ✅ TLS 1.3: ALLOWED (only protocol version)
 * - ❌ TLS 1.2: BLOCKED
 * - ❌ TLS 1.1: BLOCKED (explicitly disabled)
 * - ❌ TLS 1.0: BLOCKED (explicitly disabled)
 */
private val tls13ConnectionSpec = ConnectionSpec.Builder(ConnectionSpec.MODERN_TLS)
    .tlsVersions(TlsVersion.TLS_1_3)
    .build()
```

**What This Does**:
- Creates a `ConnectionSpec` that **only allows TLS 1.3**
- Blocks all older TLS versions (1.0, 1.1, 1.2)
- Any connection attempting older TLS will fail

**Why TLS 1.3 Only?**
- TLS 1.3 is the most secure version
- Older versions have known vulnerabilities
- By enforcing TLS 1.3 only, we guarantee maximum security

**Technical Details**:
- `ConnectionSpec.MODERN_TLS`: Base spec with modern security features
- `.tlsVersions(TlsVersion.TLS_1_3)`: Restricts to TLS 1.3 only
- `.build()`: Creates immutable ConnectionSpec

---

#### 2. Certificate Pinning Configuration

```kotlin
val isDebugMode = (context.applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE) != 0

// Initialize certificate pin rotation manager (loads stored pin configurations)
if (CertificatePinningConfig.shouldEnablePinning(isDebugMode)) {
    CertificatePinRotationManager.initialize(context)
}

// Configure certificate pinning based on environment
val certificatePinner = if (CertificatePinningConfig.shouldEnablePinning(isDebugMode)) {
    // ✅ SECURITY: Fail securely in production - do not fall back to no pinning
    try {
        CertificatePinningConfig.createProductionPinner()
    } catch (e: IllegalStateException) {
        // In production, fail securely instead of falling back to insecure configuration
        android.util.Log.e("NetworkModule", "🚨 CRITICAL SECURITY ERROR: Certificate pinning not configured in production!")
        throw IllegalStateException(
            "Certificate pinning is required but not configured in production. " +
            "Please configure SPKI hashes before releasing.",
            e
        )
    }
} else {
    // Debug mode: Allow no pinning for local development
    CertificatePinningConfig.createDevelopmentPinner()
}
```

**What This Does**:
1. **Detects Build Type**: Checks if app is in debug or release mode
2. **Initializes Rotation Manager**: Loads dynamic pin configurations from secure storage
3. **Creates CertificatePinner**: 
   - **Production**: Uses production pinner with SPKI hashes (throws exception if not configured)
   - **Debug**: Uses development pinner (no pinning, allows local dev servers)

**Why Fail-Secure?**
- If certificate pinning is misconfigured in production, the app **refuses to start**
- This prevents accidentally shipping an insecure app
- Better to fail during startup than allow insecure connections

**Error Flow**:
```
Production App Start
    ↓
Certificate Pinning Not Configured?
    ↓ YES
Throw IllegalStateException
    ↓
App Crashes on Startup
    ↓
Developer fixes configuration
    ↓
App starts securely
```

---

#### 3. Certificate Pinning Interceptor

```kotlin
// Certificate pinning interceptor for graceful error handling
val pinningInterceptor = CertificatePinningInterceptor()
```

**What This Does**:
- Adds an interceptor that catches certificate pinning failures
- Logs security violations
- Sanitizes error messages (prevents information leakage)
- Allows repositories to handle errors gracefully

**Why Needed?**
- Without interceptor: App crashes on pinning failure
- With interceptor: Errors are logged and handled gracefully

---

#### 4. OkHttpClient Configuration

```kotlin
return OkHttpClient.Builder()
    .addInterceptor(loggingInterceptor)
    .addInterceptor(pinningInterceptor) // Handle pinning failures gracefully
    .cookieJar(PersistentCookieJar(context))
    .certificatePinner(certificatePinner) // SPKI hash-based pinning
    .connectionSpecs(listOf(tls13ConnectionSpec)) // TLS 1.3 only
    .connectTimeout(30, TimeUnit.SECONDS)
    .readTimeout(30, TimeUnit.SECONDS)
    .writeTimeout(30, TimeUnit.SECONDS)
    .build()
```

**Complete Configuration**:
1. **Interceptors**:
   - `loggingInterceptor`: Logs HTTP requests/responses (debug only)
   - `pinningInterceptor`: Handles certificate pinning errors

2. **Cookie Jar**: Persistent cookie storage for authentication

3. **Certificate Pinner**: SPKI hash-based certificate validation

4. **Connection Specs**: TLS 1.3 only enforcement

5. **Timeouts**: 30-second timeouts for all operations

---

### Key Security Features

✅ **TLS 1.3 Only**: Older versions cannot be used  
✅ **Certificate Pinning**: Only trusted certificates accepted  
✅ **Fail-Secure**: App refuses to start if pinning misconfigured  
✅ **Error Handling**: Graceful failure handling  
✅ **Environment-Aware**: Different config for debug/release  

---

## CertificatePinningConfig.kt - Pinning Configuration

### File Location
```
app/src/main/java/com/example/byosync_merchant/common/utils/CertificatePinningConfig.kt
```

### Purpose
**Central configuration** for certificate pinning:
- Stores SPKI hashes
- Creates CertificatePinner instances
- Validates configuration
- Integrates with rotation manager

### Why This File?
Instead of hardcoding pinning logic in NetworkModule, this file centralizes all pinning configuration. Makes it easier to:
- Update SPKI hashes
- Add rotation support
- Test configuration
- Validate setup

### Code Explanation

#### 1. SPKI Hash Constants

```kotlin
/**
 * SPKI hashes for production server
 * Replace these with your actual SPKI hashes generated using generate_spki_hash.py
 */
private const val PRODUCTION_SPKI_HASH_1 = "YOUR_PRODUCTION_SPKI_HASH_HERE"
private const val PRODUCTION_SPKI_HASH_2 = "YOUR_BACKUP_SPKI_HASH_HERE"

/**
 * Production server domain
 */
const val PRODUCTION_DOMAIN = "api.byosync.com"
```

**What This Does**:
- Defines placeholders for SPKI hashes
- **You must replace** these with actual hashes before production
- Primary hash (HASH_1) and backup hash (HASH_2) for rotation

**Example After Configuration**:
```kotlin
private const val PRODUCTION_SPKI_HASH_1 = "AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA="
private const val PRODUCTION_SPKI_HASH_2 = "BBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBB="
```

**Why Two Hashes?**
- **HASH_1**: Current active certificate
- **HASH_2**: Backup for rotation (or future certificate)
- Allows smooth certificate rotation without breaking existing users

---

#### 2. Hash Validation

```kotlin
fun areHashesConfigured(): Boolean {
    val isHash1Configured = PRODUCTION_SPKI_HASH_1.isNotBlank() &&
                             PRODUCTION_SPKI_HASH_1 != "YOUR_PRODUCTION_SPKI_HASH_HERE" &&
                             PRODUCTION_SPKI_HASH_1.length >= 43 // Base64 SHA-256 hash is 44 chars
    
    val isHash2Configured = PRODUCTION_SPKI_HASH_2.isNotBlank() &&
                              PRODUCTION_SPKI_HASH_2 != "YOUR_BACKUP_SPKI_HASH_HERE" &&
                              PRODUCTION_SPKI_HASH_2.length >= 43
    
    if (!isHash1Configured) {
        Log.w(TAG, "⚠️ WARNING: Primary SPKI hash not configured")
        Log.w(TAG, "⚠️ Certificate pinning will FAIL in production!")
    }
    
    if (isHash1Configured && !isHash2Configured) {
        Log.w(TAG, "⚠️ WARNING: Backup SPKI hash not configured")
        Log.w(TAG, "⚠️ Certificate rotation will be difficult without backup hash")
    }
    
    return isHash1Configured
}
```

**What This Does**:
1. **Checks Hash 1**:
   - Not blank
   - Not placeholder value
   - At least 43 characters (base64 SHA-256 hash length)

2. **Checks Hash 2**:
   - Same validation as Hash 1
   - Optional (backup for rotation)

3. **Logs Warnings**: Alerts developer if hashes not configured

4. **Returns**: `true` if at least hash 1 is configured

**Why This Validation?**
- Prevents shipping app with placeholder hashes
- Ensures hashes are proper format
- Warns about missing backup hash (for rotation)

---

#### 3. Production Pinner Creation

```kotlin
fun createProductionPinner(useRotationManager: Boolean = true): CertificatePinner {
    // Try to use rotation manager first (for dynamic pin management)
    if (useRotationManager) {
        try {
            val rotationPinner = CertificatePinRotationManager.createPinnerWithRotation(PRODUCTION_DOMAIN)
            val activePins = CertificatePinRotationManager.getActivePins(PRODUCTION_DOMAIN)
            
            if (activePins.isNotEmpty()) {
                Log.i(TAG, "✅ Using rotation manager: ${activePins.size} active pin(s)")
                return rotationPinner
            } else {
                Log.d(TAG, "No active pins in rotation manager, falling back to static configuration")
            }
        } catch (e: Exception) {
            Log.w(TAG, "Rotation manager not available, using static configuration", e)
        }
    }
    
    // Fall back to static configuration (original behavior)
    if (!areHashesConfigured()) {
        val error = "SPKI hashes not configured..."
        Log.e(TAG, error)
        throw IllegalStateException(error)
    }
    
    val builder = CertificatePinner.Builder()
        .add(PRODUCTION_DOMAIN, "sha256/$PRODUCTION_SPKI_HASH_1")
    
    // Add backup hash if available
    if (PRODUCTION_SPKI_HASH_2.isNotBlank() && 
        PRODUCTION_SPKI_HASH_2 != "YOUR_BACKUP_SPKI_HASH_HERE" &&
        PRODUCTION_SPKI_HASH_2.length > 20) {
        builder.add(PRODUCTION_DOMAIN, "sha256/$PRODUCTION_SPKI_HASH_2")
    }
    
    val pinner = builder.build()
    Log.i(TAG, "Certificate pinning enabled for domain: $PRODUCTION_DOMAIN")
    return pinner
}
```

**What This Does**:

**Step 1: Try Rotation Manager**
- Checks if rotation manager has active pins
- If yes, uses dynamic pins (for rotation)
- Allows certificate rotation without app update

**Step 2: Fall Back to Static**
- If no dynamic pins, uses static configuration
- Validates hashes are configured
- Throws exception if not configured (fail-secure)

**Step 3: Build CertificatePinner**
- Adds primary hash to pinner
- Adds backup hash if available
- Creates immutable CertificatePinner instance

**Why Two Approaches?**
- **Static**: Simple, works immediately (no storage needed)
- **Dynamic**: Enables rotation without app update (requires secure storage)

---

#### 4. Development Pinner

```kotlin
fun createDevelopmentPinner(enablePinning: Boolean = false): CertificatePinner {
    return if (enablePinning) {
        // If dev environment has its own certificate, configure it here
        CertificatePinner.Builder()
            .build()
    } else {
        // Return empty pinner (no pinning) for development
        CertificatePinner.DEFAULT
    }
}
```

**What This Does**:
- Returns `CertificatePinner.DEFAULT` (no pinning)
- Allows local development servers without certificates
- Can be enabled if dev environment has certificates

**Why No Pinning in Debug?**
- Local dev servers often use self-signed certificates
- Pinning would break local development
- Only production needs strict pinning

---

#### 5. Pinning Enablement Check

```kotlin
fun shouldEnablePinning(isDebugMode: Boolean): Boolean {
    // Enable pinning in release builds, disable in debug for easier development
    return !isDebugMode
}
```

**What This Does**:
- Returns `true` for release builds (pinning enabled)
- Returns `false` for debug builds (pinning disabled)

**Why This Check?**
- Different behavior for debug vs release
- Debug: Easy development (no pinning)
- Release: Maximum security (pinning enforced)

---

## CertificatePinningInterceptor.kt - Error Interceptor

### File Location
```
app/src/main/java/com/example/byosync_merchant/common/utils/CertificatePinningInterceptor.kt
```

### Purpose
**OkHttp Interceptor** that catches certificate pinning failures and handles them gracefully.

### Why This File?
OkHttp interceptors run for every HTTP request. This interceptor:
- Catches pinning failures before they reach repositories
- Logs security violations
- Sanitizes error messages
- Prevents information leakage

### Code Explanation

#### 1. Intercept Method

```kotlin
override fun intercept(chain: Interceptor.Chain): Response {
    return try {
        chain.proceed(chain.request())
    } catch (e: SSLPeerUnverifiedException) {
        // This is the exception thrown by OkHttp CertificatePinner when pinning fails
        handleCertificatePinningFailure(e)
        throw e
    } catch (e: IOException) {
        // Check if this is a certificate pinning related failure
        val message = e.message ?: ""
        if (isCertificatePinningFailure(e, message)) {
            handleCertificatePinningFailure(e)
        }
        throw e
    }
}
```

**What This Does**:
1. **Tries Request**: Attempts to proceed with HTTP request
2. **Catches SSLPeerUnverifiedException**: Direct pinning failure (from CertificatePinner)
3. **Catches IOException**: Wrapped pinning failures
4. **Handles Error**: Logs security violation and sanitizes message
5. **Re-throws**: Exception propagates to repository for user handling

**Flow**:
```
HTTP Request
    ↓
Certificate Pinning Check
    ↓
Pinning Fails? → SSLPeerUnverifiedException
    ↓
Interceptor catches it
    ↓
Logs security alert
    ↓
Re-throws exception
    ↓
Repository catches it
    ↓
User sees friendly error message
```

---

#### 2. Failure Detection

```kotlin
private fun isCertificatePinningFailure(e: IOException, message: String): Boolean {
    return e is SSLPeerUnverifiedException ||
           message.contains("Certificate pinning", ignoreCase = true) ||
           message.contains("CertificatePinner", ignoreCase = true) ||
           message.contains("PINNING", ignoreCase = true) ||
           message.contains("pinned", ignoreCase = true) ||
           message.contains("certificate", ignoreCase = true) && 
           (message.contains("match", ignoreCase = true) || 
            message.contains("verify", ignoreCase = true))
}
```

**What This Does**:
- Checks if exception is SSLPeerUnverifiedException (direct pinning failure)
- Checks error message for pinning-related keywords
- Returns `true` if it's a pinning failure

**Why Multiple Checks?**
- Sometimes pinning failures are wrapped in IOException
- Error messages vary by OkHttp version
- Comprehensive detection ensures no pinning failures are missed

---

#### 3. Error Handling

```kotlin
private fun handleCertificatePinningFailure(e: Throwable) {
    val exceptionType = e.javaClass.simpleName
    val sanitizedMessage = sanitizeErrorMessage(e.message)
    
    // Log security alert without exposing sensitive details
    AppLogger.e(tag, "🚨 SECURITY ALERT: Certificate pinning failure detected")
    AppLogger.e(tag, "Certificate presented by server does not match pinned SPKI hash. " +
                "Possible causes: MITM attack, certificate mismatch, or certificate rotation without hash update. " +
                "Connection blocked for security.")
    AppLogger.e(tag, "Exception type: $exceptionType | Sanitized message: $sanitizedMessage")
}
```

**What This Does**:
1. **Extracts Info**: Gets exception type and message
2. **Sanitizes**: Removes sensitive details from message
3. **Logs Security Alert**: Records security violation
4. **Explains Causes**: Documents possible reasons for failure

**Security Alert Logs**:
- Helps security team detect attacks
- Provides context for debugging
- Doesn't expose sensitive certificate details

---

#### 4. Message Sanitization

```kotlin
private fun sanitizeErrorMessage(message: String?): String {
    if (message == null) return "No error message"
    
    var sanitized = message
        // Remove certificate fingerprints/hashes (base64-like strings)
        .replace(Regex("[A-Za-z0-9+/]{20,}={0,2}"), "[REDACTED_HASH]")
        // Remove hostnames/IPs
        .replace(Regex("\\b([0-9]{1,3}\\.){3}[0-9]{1,3}\\b"), "[REDACTED_IP]")
        .replace(Regex("\\b[a-z0-9.-]+\\.[a-z]{2,}\\b"), "[REDACTED_HOST]")
        .take(200) // Limit message length
    
    if (sanitized.contains("[REDACTED")) {
        return "Certificate validation failed - details redacted for security"
    }
    
    return sanitized
}
```

**What This Does**:
1. **Redacts Hashes**: Replaces base64-like strings with `[REDACTED_HASH]`
2. **Redacts IPs**: Replaces IP addresses with `[REDACTED_IP]`
3. **Redacts Hostnames**: Replaces domain names with `[REDACTED_HOST]`
4. **Limits Length**: Truncates to 200 characters
5. **Generic Message**: If heavily redacted, returns generic message

**Why Sanitization?**
- Prevents information leakage in logs
- Protects certificate details from being exposed
- Maintains security while enabling debugging

**Example**:
```
Before: "Certificate pinning failed: sha256/AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA= for api.byosync.com"
After:  "Certificate validation failed - details redacted for security"
```

---

## CertificatePinningErrorHandler.kt - Error Handler

### File Location
```
app/src/main/java/com/example/byosync_merchant/common/utils/CertificatePinningErrorHandler.kt
```

### Purpose
**Utility object** that provides:
- Certificate pinning failure detection
- User-friendly error messages
- Security logging

### Why This File?
Repositories need to detect and handle pinning failures. This file provides:
- Consistent error detection across all repositories
- Standard user-friendly messages
- Centralized security logging

### Code Explanation

#### 1. User Error Message Constant

```kotlin
/**
 * User-friendly error message for certificate pinning failures
 */
const val USER_ERROR_MESSAGE = "Unable to connect due to an insecure certificate."
```

**What This Does**:
- Defines the **exact error message** shown to users
- Consistent across all repositories
- No technical jargon (user-friendly)

**Why This Message?**
- Clear and understandable
- Doesn't expose technical details
- Indicates security concern without scaring users

---

#### 2. Failure Detection

```kotlin
fun isCertificatePinningFailure(exception: Throwable): Boolean {
    return when (exception) {
        is SSLPeerUnverifiedException -> {
            // SSLPeerUnverifiedException is thrown by OkHttp CertificatePinner
            true
        }
        is IOException -> {
            val message = exception.message ?: ""
            message.contains("Certificate pinning", ignoreCase = true) ||
            message.contains("CertificatePinner", ignoreCase = true) ||
            message.contains("PINNING", ignoreCase = true) ||
            message.contains("pinned", ignoreCase = true) ||
            (message.contains("certificate", ignoreCase = true) && 
             (message.contains("match", ignoreCase = true) || 
              message.contains("verify", ignoreCase = true)))
        }
        else -> false
    }
}
```

**What This Does**:
- **Direct Check**: SSLPeerUnverifiedException is always a pinning failure
- **Message Check**: For IOException, checks message for pinning keywords
- **Returns**: `true` if pinning failure, `false` otherwise

**Why This Logic?**
- Not all exceptions are pinning failures (could be network timeout, etc.)
- Need to distinguish pinning failures from other errors
- Ensures users get correct error message

---

#### 3. Error Handling

```kotlin
fun handleCertificatePinningFailure(
    exception: Throwable,
    contextTag: String = "Unknown"
): String {
    AppLogger.e(TAG, "[$contextTag] Certificate pinning failure detected", exception)
    AppLogger.e(TAG, "[$contextTag] Certificate presented by server does not match pinned SPKI hash. " +
                "Connection blocked for security. Possible causes: " +
                "MITM attack, certificate mismatch, or certificate rotation without hash update.")
    
    // Return user-friendly message
    return USER_ERROR_MESSAGE
}
```

**What This Does**:
1. **Logs Security Violation**: Records detailed security alert
2. **Explains Context**: Documents possible causes
3. **Returns User Message**: Returns friendly message for UI

**Logging Context**:
- `contextTag`: Which repository/method detected the failure
- Helps trace where pinning failures occur
- Useful for debugging and security monitoring

---

#### 4. Extension Function

```kotlin
fun Throwable.getUserFriendlyErrorMessage(contextTag: String = "Unknown"): String {
    return when {
        CertificatePinningErrorHandler.isCertificatePinningFailure(this) -> {
            CertificatePinningErrorHandler.handleCertificatePinningFailure(this, contextTag)
        }
        this is IOException -> {
            "Network error: Please check your connection."
        }
        this is javax.net.ssl.SSLException -> {
            CertificatePinningErrorHandler.USER_ERROR_MESSAGE
        }
        else -> {
            CertificatePinningErrorHandler.getErrorMessage(this, contextTag)
        }
    }
}
```

**What This Does**:
- Extension function on `Throwable`
- Convenient way to get user-friendly messages
- Handles different exception types

**Usage Example**:
```kotlin
catch (e: Exception) {
    val errorMessage = e.getUserFriendlyErrorMessage("LoginRepo")
    Result.failure(Exception(errorMessage))
}
```

**Why Extension Function?**
- Cleaner code in repositories
- Consistent error handling
- Easy to use

---

## CertificatePinRotationManager.kt - Rotation Manager

### File Location
```
app/src/main/java/com/example/byosync_merchant/common/utils/CertificatePinRotationManager.kt
```

### Purpose
**Manages certificate pin rotation lifecycle**:
- Adding new pins
- Deprecating old pins
- Removing old pins
- Tracking pin states

### Why This File?
Certificates expire regularly. Without rotation support:
- App breaks when certificate changes
- All users need immediate update
- No graceful transition

With rotation manager:
- Smooth certificate updates
- Zero downtime
- Backward compatibility

### Code Explanation

#### 1. Pin States

```kotlin
enum class PinState {
    ACTIVE,      // Pin is currently active and required
    DEPRECATED,  // Pin is deprecated but still accepted (during transition)
    REMOVED      // Pin has been removed (no longer accepted)
}
```

**What This Means**:
- **ACTIVE**: Pin is actively used (current certificate)
- **DEPRECATED**: Pin is being phased out but still accepted (old certificate during rotation)
- **REMOVED**: Pin is removed and no longer accepted

**Lifecycle**:
```
ACTIVE → DEPRECATED → REMOVED
   ↑         ↓           ↓
   └─────────┴───────────┘
    (Never reused once removed)
```

---

#### 2. Pin Configuration

```kotlin
data class PinConfiguration(
    val hash: String,
    val state: PinState,
    val addedDate: Long = System.currentTimeMillis(),
    val deprecationDate: Long? = null,
    val removalDate: Long? = null
) {
    fun shouldInclude(): Boolean {
        return state == PinState.ACTIVE || state == PinState.DEPRECATED
    }
    
    fun isExpired(gracePeriodDays: Int = 30): Boolean {
        return when {
            state == PinState.REMOVED -> true
            removalDate != null -> System.currentTimeMillis() > removalDate
            deprecationDate != null -> {
                val gracePeriod = TimeUnit.DAYS.toMillis(gracePeriodDays.toLong())
                System.currentTimeMillis() > (deprecationDate + gracePeriod)
            }
            else -> false
        }
    }
}
```

**What This Does**:
- Stores pin information (hash, state, dates)
- `shouldInclude()`: Returns `true` if pin should be in CertificatePinner
- `isExpired()`: Checks if pin has exceeded grace period

**Why These Dates?**
- **addedDate**: When pin was added (for tracking)
- **deprecationDate**: When pin was deprecated (for grace period calculation)
- **removalDate**: When pin was removed (for cleanup)

---

#### 3. Add New Pin

```kotlin
fun addNewPin(
    newPinHash: String,
    domain: String = CertificatePinningConfig.PRODUCTION_DOMAIN,
    context: Context? = null
): Boolean {
    return try {
        if (newPinHash.isBlank() || newPinHash.length < 43) {
            Log.e(TAG, "Invalid pin hash provided: length=${newPinHash.length}")
            return false
        }
        
        // Check if pin already exists
        if (pinConfigurations.values.any { it.hash == newPinHash }) {
            Log.w(TAG, "Pin hash already exists, skipping add")
            return false
        }
        
        val newPinConfig = PinConfiguration(
            hash = newPinHash,
            state = PinState.ACTIVE,
            addedDate = System.currentTimeMillis()
        )
        
        pinConfigurations[newPinHash] = newPinConfig
        
        // Persist to secure storage if context provided
        context?.let { persist(it) }
        
        Log.i(TAG, "✅ New pin added for rotation: ${newPinHash.take(10)}...")
        return true
    } catch (e: Exception) {
        Log.e(TAG, "Failed to add new pin", e)
        false
    }
}
```

**What This Does**:
1. **Validates Hash**: Checks length and format
2. **Checks Duplicates**: Prevents adding same hash twice
3. **Creates Configuration**: New pin with ACTIVE state
4. **Stores**: Adds to in-memory map
5. **Persists**: Saves to secure storage if context provided
6. **Logs**: Confirms pin was added

**Usage**:
```kotlin
CertificatePinRotationManager.addNewPin(newHash, context = context)
```

**When to Use**:
- Phase 1 of rotation: Before deploying new certificate
- Add new pin alongside existing pin
- Both pins will be active simultaneously

---

#### 4. Deprecate Pin

```kotlin
fun deprecatePin(
    oldPinHash: String,
    gracePeriodDays: Int = 30,
    context: Context? = null
): Boolean {
    return try {
        val pinConfig = pinConfigurations[oldPinHash]
            ?: return false.also { Log.w(TAG, "Pin not found for deprecation") }
        
        if (pinConfig.state == PinState.REMOVED) {
            Log.w(TAG, "Pin already removed")
            return false
        }
        
        val deprecationDate = System.currentTimeMillis()
        val removalDate = deprecationDate + TimeUnit.DAYS.toMillis(gracePeriodDays.toLong())
        
        pinConfigurations[oldPinHash] = pinConfig.copy(
            state = PinState.DEPRECATED,
            deprecationDate = deprecationDate,
            removalDate = removalDate
        )
        
        context?.let { persist(it) }
        
        Log.i(TAG, "⚠️ Pin deprecated: ${oldPinHash.take(10)}...")
        Log.i(TAG, "📅 Removal scheduled: ${gracePeriodDays} days from now")
        return true
    } catch (e: Exception) {
        Log.e(TAG, "Failed to deprecate pin", e)
        false
    }
}
```

**What This Does**:
1. **Finds Pin**: Looks up pin by hash
2. **Checks State**: Ensures pin isn't already removed
3. **Updates State**: Changes to DEPRECATED
4. **Sets Dates**: Records deprecation date and scheduled removal date
5. **Persists**: Saves updated configuration

**Grace Period**:
- Default: 30 days
- Pin remains active during grace period
- Allows time for all users to update app
- After grace period, pin can be safely removed

**Usage**:
```kotlin
CertificatePinRotationManager.deprecatePin(oldHash, gracePeriodDays = 30, context = context)
```

**When to Use**:
- Phase 3 of rotation: After new certificate is validated
- Old pin still accepted but marked for removal
- Both old and new certificates work

---

#### 5. Remove Pin

```kotlin
fun removePin(oldPinHash: String, context: Context? = null): Boolean {
    return try {
        val pinConfig = pinConfigurations[oldPinHash]
            ?: return false.also { Log.w(TAG, "Pin not found for removal") }
        
        pinConfigurations[oldPinHash] = pinConfig.copy(
            state = PinState.REMOVED,
            removalDate = System.currentTimeMillis()
        )
        
        context?.let { persist(it) }
        
        Log.i(TAG, "🗑️ Pin removed: ${oldPinHash.take(10)}...")
        return true
    } catch (e: Exception) {
        Log.e(TAG, "Failed to remove pin", e)
        false
    }
}
```

**What This Does**:
1. **Finds Pin**: Looks up pin by hash
2. **Updates State**: Changes to REMOVED
3. **Sets Removal Date**: Records when pin was removed
4. **Persists**: Saves updated configuration

**After Removal**:
- Pin is no longer included in CertificatePinner
- Only new certificate is accepted
- Old certificate connections will fail

**Usage**:
```kotlin
CertificatePinRotationManager.removePin(oldHash, context = context)
```

**When to Use**:
- Phase 4 of rotation: After grace period
- Old certificate no longer used
- Only new certificate should work

---

#### 6. Get Active Pins

```kotlin
fun getActivePins(domain: String = CertificatePinningConfig.PRODUCTION_DOMAIN): List<String> {
    val activePins = pinConfigurations.values
        .filter { it.shouldInclude() && !it.isExpired() }
        .map { it.hash }
    
    // If no dynamic pins configured, fall back to static config
    if (activePins.isEmpty()) {
        Log.d(TAG, "No dynamic pins configured, using static configuration")
        return getStaticPins()
    }
    
    return activePins
}
```

**What This Does**:
1. **Filters Pins**: Gets pins that should be included (ACTIVE or DEPRECATED, not expired)
2. **Extracts Hashes**: Returns list of pin hashes
3. **Fallback**: If no dynamic pins, returns static pins

**Returns**:
- List of active pin hashes
- Used to create CertificatePinner
- Multiple pins allow certificate rotation

---

#### 7. Create Pinner with Rotation

```kotlin
fun createPinnerWithRotation(domain: String = CertificatePinningConfig.PRODUCTION_DOMAIN): CertificatePinner {
    val builder = CertificatePinner.Builder()
    val activePins = getActivePins(domain)
    
    if (activePins.isEmpty()) {
        Log.w(TAG, "No active pins available, falling back to static configuration")
        return CertificatePinningConfig.createProductionPinner()
    }
    
    activePins.forEach { hash ->
        builder.add(domain, "sha256/$hash")
        Log.d(TAG, "Added pin to CertificatePinner: ${hash.take(10)}...")
    }
    
    val pinner = builder.build()
    Log.i(TAG, "✅ CertificatePinner created with ${activePins.size} active pin(s)")
    return pinner
}
```

**What This Does**:
1. **Gets Active Pins**: Retrieves all active pin hashes
2. **Creates Builder**: Starts CertificatePinner.Builder
3. **Adds Pins**: Adds each active pin hash to pinner
4. **Builds Pinner**: Creates immutable CertificatePinner

**Why This Method?**
- Integrates rotation manager with CertificatePinner
- Supports multiple active pins simultaneously
- Falls back to static config if no dynamic pins

---

## PinRotationConfig.kt - Secure Storage

### File Location
```
app/src/main/java/com/example/byosync_merchant/common/utils/PinRotationConfig.kt
```

### Purpose
**Securely stores pin rotation configurations** using EncryptedSharedPreferences.

### Why This File?
Pin configurations need to persist across app restarts. This file:
- Uses encrypted storage (prevents tampering)
- Serializes/deserializes pin configurations
- Provides secure key management

### Code Explanation

#### 1. Encrypted Preferences

```kotlin
private fun getEncryptedPrefs(context: Context): SharedPreferences {
    return try {
        val masterKey = MasterKey.Builder(context)
            .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
            .build()
        
        EncryptedSharedPreferences.create(
            context,
            PREFS_NAME,
            masterKey,
            EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
            EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
        )
    } catch (e: Exception) {
        Log.e(TAG, "Failed to create EncryptedSharedPreferences", e)
        throw RuntimeException("Cannot store pin rotation config securely", e)
    }
}
```

**What This Does**:
1. **Creates Master Key**: Generates AES256_GCM master key (uses Android Keystore)
2. **Creates Encrypted Preferences**: EncryptedSharedPreferences instance
3. **Encryption Schemes**:
   - **AES256_SIV**: Encrypts keys (deterministic)
   - **AES256_GCM**: Encrypts values (authenticated encryption)

**Why Encrypted Storage?**
- Pin hashes are sensitive security data
- Prevents tampering by attackers
- Uses Android Keystore (hardware-backed if available)

---

#### 2. Save Configurations

```kotlin
fun savePinConfigurations(
    context: Context,
    pinConfigs: Map<String, CertificatePinRotationManager.PinConfiguration>
) {
    try {
        val prefs = getEncryptedPrefs(context)
        val json = gson.toJson(pinConfigs)
        prefs.edit().putString(KEY_PIN_CONFIGS, json).apply()
        Log.d(TAG, "✅ Saved ${pinConfigs.size} pin configuration(s) to secure storage")
    } catch (e: Exception) {
        Log.e(TAG, "Failed to save pin configurations", e)
    }
}
```

**What This Does**:
1. **Gets Encrypted Prefs**: Retrieves encrypted preferences instance
2. **Serializes**: Converts pin configurations map to JSON
3. **Stores**: Saves JSON string to encrypted preferences
4. **Logs**: Confirms save operation

**Storage Format**:
```json
{
  "hash1": {
    "hash": "AAAAA...",
    "state": "ACTIVE",
    "addedDate": 1234567890,
    "deprecationDate": null,
    "removalDate": null
  },
  "hash2": {
    "hash": "BBBBB...",
    "state": "DEPRECATED",
    "addedDate": 1234567890,
    "deprecationDate": 1234568000,
    "removalDate": 1237390400
  }
}
```

---

#### 3. Load Configurations

```kotlin
fun loadPinConfigurations(context: Context): Map<String, CertificatePinRotationManager.PinConfiguration> {
    return try {
        val prefs = getEncryptedPrefs(context)
        val json = prefs.getString(KEY_PIN_CONFIGS, null)
        
        if (json.isNullOrBlank()) {
            Log.d(TAG, "No pin configurations found in storage")
            return emptyMap()
        }
        
        val type = object : TypeToken<Map<String, CertificatePinRotationManager.PinConfiguration>>() {}.type
        val configs = gson.fromJson<Map<String, CertificatePinRotationManager.PinConfiguration>>(json, type)
        
        Log.d(TAG, "✅ Loaded ${configs.size} pin configuration(s) from secure storage")
        configs ?: emptyMap()
    } catch (e: Exception) {
        Log.e(TAG, "Failed to load pin configurations", e)
        emptyMap()
    }
}
```

**What This Does**:
1. **Gets Encrypted Prefs**: Retrieves encrypted preferences
2. **Loads JSON**: Reads stored JSON string
3. **Deserializes**: Converts JSON back to pin configurations map
4. **Returns**: Map of pin configurations or empty map

**Error Handling**:
- Returns empty map on error (fail-safe)
- Logs errors for debugging
- App falls back to static configuration if load fails

---

## Repository Files - Error Handling Integration

### Files Modified

1. **LoginRepository.kt**
2. **PhoneOtpRepository.kt**
3. **LogoutRepository.kt**

### Purpose

All repository files were updated to handle certificate pinning failures gracefully.

### Code Pattern

All repositories follow this pattern:

```kotlin
suspend fun someApiCall(): Result<ResponseType> {
    return try {
        // API call
        val response = apiService.someEndpoint()
        Result.success(response)
    } catch (e: SSLPeerUnverifiedException) {
        // Certificate pinning failure
        val errorMessage = CertificatePinningErrorHandler.handleCertificatePinningFailure(e, tag)
        Result.failure(Exception(errorMessage))
    } catch (e: IOException) {
        // Check if it's a certificate pinning error
        if (CertificatePinningErrorHandler.isCertificatePinningFailure(e)) {
            val errorMessage = CertificatePinningErrorHandler.handleCertificatePinningFailure(e, tag)
            Result.failure(Exception(errorMessage))
        } else {
            // Regular network error
            Result.failure(Exception("Network error: Please check your connection."))
        }
    } catch (e: Exception) {
        // Check generic exceptions too
        if (CertificatePinningErrorHandler.isCertificatePinningFailure(e)) {
            val errorMessage = CertificatePinningErrorHandler.handleCertificatePinningFailure(e, tag)
            Result.failure(Exception(errorMessage))
        } else {
            Result.failure(e) // Other errors
        }
    }
}
```

### Why This Pattern?

1. **Specific Catch for SSLPeerUnverifiedException**: Direct pinning failures
2. **Check IOException**: Wrapped pinning failures
3. **Check Generic Exception**: Catch-all for any pinning-related errors
4. **User-Friendly Message**: Returns "Unable to connect due to an insecure certificate."
5. **Preserves Other Errors**: Non-pinning errors handled normally

### Example: LoginRepository.kt

**Before** (Task 3):
```kotlin
catch (e: IOException) {
    AppLogger.e(tag, "Network error", e)
    Result.failure(Exception("Network error: Please check your connection."))
}
```

**After** (Task 3):
```kotlin
catch (e: SSLPeerUnverifiedException) {
    // Certificate pinning failure
    val errorMessage = CertificatePinningErrorHandler.handleCertificatePinningFailure(e, tag)
    Result.failure(Exception(errorMessage))
} catch (e: IOException) {
    // Check if it's a certificate pinning error
    if (CertificatePinningErrorHandler.isCertificatePinningFailure(e)) {
        val errorMessage = CertificatePinningErrorHandler.handleCertificatePinningFailure(e, tag)
        Result.failure(Exception(errorMessage))
    } else {
        AppLogger.e(tag, "Network error", e)
        Result.failure(Exception("Network error: Please check your connection."))
    }
}
```

**What Changed**:
- Added SSLPeerUnverifiedException catch block
- Added pinning failure detection in IOException catch
- Returns user-friendly error message for pinning failures
- Preserves original error handling for other errors

---

## Summary of Core Implementation

### Files Overview

| File | Purpose | Key Features |
|------|---------|--------------|
| **NetworkModule.kt** | Core networking configuration | TLS 1.3, Certificate Pinning, Interceptors |
| **CertificatePinningConfig.kt** | Pinning configuration | Hash storage, Pinner creation, Validation |
| **CertificatePinningInterceptor.kt** | Error interceptor | Failure detection, Logging, Sanitization |
| **CertificatePinningErrorHandler.kt** | Error handler utility | Failure detection, User messages |
| **CertificatePinRotationManager.kt** | Rotation management | Pin lifecycle, State management |
| **PinRotationConfig.kt** | Secure storage | Encrypted storage, Serialization |
| **Repositories** | Error handling integration | User-friendly error messages |

### Data Flow

```
HTTP Request
    ↓
NetworkModule (OkHttpClient)
    ├── TLS 1.3 Connection Spec (enforces TLS 1.3)
    ├── Certificate Pinner (validates SPKI hash)
    └── Certificate Pinning Interceptor (catches failures)
            ↓
    Pinning Fails?
        ↓ YES
    SSLPeerUnverifiedException
        ↓
    Certificate Pinning Interceptor
        ├── Logs security alert
        ├── Sanitizes error message
        └── Re-throws exception
            ↓
    Repository (LoginRepository, etc.)
        ├── Catches SSLPeerUnverifiedException
        ├── Uses Certificate Pinning Error Handler
        └── Returns user-friendly message
            ↓
    ViewModel
        ↓
    UI
        ↓
    User sees: "Unable to connect due to an insecure certificate."
```

---

## Next Steps

Continue to:
- **README_PART3_CONFIGURATION_AND_SCRIPTS.md** - Configuration files and Python/bash scripts
- **README_PART4_TESTING_AND_SECURITY.md** - Testing and security audit
- **README_PART5_USAGE_AND_BEST_PRACTICES.md** - Usage guide and best practices

---

**Part 2 Complete** ✅  
**Next**: Part 3 - Configuration Files and Scripts


