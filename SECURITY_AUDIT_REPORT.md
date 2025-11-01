# Security Audit Report - ByoSync Payment App
## TLS 1.3 + Certificate Pinning Implementation

**Audit Date**: [Current Date]  
**Auditor**: Security Analysis  
**Scope**: Complete repository security review for TLS 1.3 and certificate pinning implementation  
**Status**: ⚠️ **CRITICAL VULNERABILITIES FOUND**

---

## Executive Summary

A comprehensive security audit of the ByoSync payment app repository has revealed **7 critical and high-severity vulnerabilities** and several medium/low-severity issues. The most critical issues involve hardcoded cryptographic secrets that could compromise the entire security model of the application.

### Risk Summary

- 🔴 **CRITICAL**: 2 vulnerabilities
- 🟠 **HIGH**: 3 vulnerabilities  
- 🟡 **MEDIUM**: 4 vulnerabilities
- 🟢 **LOW**: 2 issues

---

## 🔴 CRITICAL VULNERABILITIES

### 1. Hardcoded HMAC Secret Key (CRITICAL)

**Location**: `app/src/main/java/com/example/byosync_merchant/user/utility/HMACGenerator.kt:7`

```kotlin
private const val SECRET = "ByoSyncPayWithFace"
```

**Issue**:  
HMAC secret key is hardcoded in source code. This secret is used for message authentication and can be extracted from the compiled APK by reverse engineering.

**Impact**:  
- Attackers can forge request signatures
- Man-in-the-middle attacks can inject/modify requests
- Complete compromise of API request authenticity
- **CVE Risk**: High (Authentication Bypass)

**Evidence**:
```kotlin
// Line 7 in HMACGenerator.kt
private const val SECRET = "ByoSyncPayWithFace"
fun generateHeaders(jsonBody: String): Map<String, String> {
    // ...
    val signature = hmacSha256(jsonBody, SECRET)  // Using hardcoded secret
    // ...
}
```

**Recommendation**:
1. Move secret to `local.properties` and use `BuildConfig` (like `merchant/utility/HmacUtils.kt` does correctly)
2. Use Android Keystore for secure storage
3. Consider server-side key derivation
4. **IMMEDIATE**: Remove hardcoded secret from source code

**Reference Implementation** (Correct pattern):
```kotlin
// app/src/main/java/com/example/byosync_merchant/merchant/utility/HmacUtils.kt:10
private const val SECRET = BuildConfig.HMAC_SECRET_KEY  // ✅ Correct approach
```

---

### 2. Hardcoded Encryption Password and Salt (CRITICAL)

**Location**: `app/src/main/java/com/example/byosync_merchant/merchant/utility/SecurityUtils.kt:15-16`

```kotlin
private const val PASSWORD = "ByoSyncPayWithFace"
private const val SALT = "ByoSync"
```

**Issue**:  
Encryption password and salt are hardcoded. These are used for PBKDF2 key derivation for AES encryption.

**Impact**:  
- Encrypted data can be decrypted by anyone who reverse engineers the app
- Sensitive user data stored encrypted becomes readable
- Security of encrypted storage is compromised
- **CVE Risk**: High (Information Disclosure)

**Evidence**:
```kotlin
// Lines 15-16 in SecurityUtils.kt
private const val PASSWORD = "ByoSyncPayWithFace"
private const val SALT = "ByoSync"

private fun generateKey(): SecretKeySpec {
    // ...
    val spec = PBEKeySpec(PASSWORD.toCharArray(), SALT.toByteArray(), 65536, 256)
    // ...
}
```

**Recommendation**:
1. Use Android Keystore for key generation and storage
2. Generate keys at runtime using `KeyGenerator` or `SecretKeyFactory`
3. Store keys in EncryptedSharedPreferences with MasterKey
4. Never hardcode cryptographic material
5. **IMMEDIATE**: Refactor to use secure key management

**Secure Implementation Pattern**:
```kotlin
// Use Android Keystore
val keyStore = KeyStore.getInstance("AndroidKeyStore")
keyStore.load(null)
val keyGenerator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, "AndroidKeyStore")
// ... proper key generation
```

---

## 🟠 HIGH SEVERITY VULNERABILITIES

### 3. HTTP Base URL in Production (HIGH)

**Location**: `app/src/main/java/com/example/byosync_merchant/common/NetworkModule.kt:30`

```kotlin
const val BASE_URL = "http://192.168.1.10:7000"
```

**Issue**:  
Base URL uses HTTP (not HTTPS) and points to a local IP address. This is a development URL that should not be used in production builds.

**Impact**:  
- All API communications are unencrypted
- TLS 1.3 enforcement is bypassed (HTTP doesn't use TLS)
- Certificate pinning is ineffective (no certificates in HTTP)
- Man-in-the-middle attacks can intercept all traffic
- **Defeats the entire purpose of TLS 1.3 + certificate pinning**

**Evidence**:
```kotlin
// Line 30 in NetworkModule.kt
const val BASE_URL = "http://192.168.1.10:7000"  // ❌ HTTP, local IP

// Line 92 - TLS 1.3 is enforced, but only for HTTPS
.connectionSpecs(listOf(tls13ConnectionSpec)) // TLS 1.3 only

// Line 106 - Retrofit uses this HTTP URL
.baseUrl(BASE_URL)  // ❌ Will use HTTP, bypassing all TLS security
```

**Recommendation**:
1. **IMMEDIATE**: Change to HTTPS production URL
   ```kotlin
   const val BASE_URL = "https://api.byosync.com"  // ✅ HTTPS
   ```
2. Use BuildConfig to differentiate dev/prod URLs
3. Validate URL scheme in production builds
4. Add build-time checks to prevent HTTP in release builds

**Fix Example**:
```kotlin
object NetworkModule {
    private val isReleaseBuild = BuildConfig.BUILD_TYPE == "release"
    const val BASE_URL = if (isReleaseBuild) {
        "https://api.byosync.com"  // Production HTTPS
    } else {
        "http://192.168.1.10:7000"  // Dev HTTP (allowed in dev)
    }
}
```

---

### 4. Cleartext Traffic Enabled Globally (HIGH)

**Location**: `app/src/main/AndroidManifest.xml:19`

```xml
android:usesCleartextTraffic="true"
```

**Issue**:  
Global cleartext (HTTP) traffic is enabled in AndroidManifest.xml. This conflicts with the network security configuration that attempts to disable cleartext for production.

**Impact**:  
- Allows HTTP connections even when network_security_config.xml disables it
- Bypasses certificate pinning and TLS enforcement
- Creates security configuration inconsistency
- Android may allow HTTP to non-configured domains

**Evidence**:
```xml
<!-- AndroidManifest.xml:19 -->
<application
    android:usesCleartextTraffic="true"  <!-- ❌ Global override -->
    android:networkSecurityConfig="@xml/network_security_config">
    <!-- network_security_config.xml disables cleartext for production -->
</application>
```

**Conflicting Configuration**:
```xml
<!-- network_security_config.xml:23 -->
<domain-config cleartextTrafficPermitted="false">  <!-- ✅ Disabled -->
    <domain includeSubdomains="true">api.byosync.com</domain>
</domain-config>
```

**Recommendation**:
1. **IMMEDIATE**: Set `android:usesCleartextTraffic="false"` in production
2. Use BuildConfig to enable cleartext only in debug builds
3. Remove global override; let network_security_config.xml handle it
4. Test that HTTP is blocked for production domains

**Fix**:
```xml
<application
    android:usesCleartextTraffic="${useCleartextTraffic}"  <!-- From build.gradle -->
    android:networkSecurityConfig="@xml/network_security_config">
```

Or in `build.gradle.kts`:
```kotlin
buildTypes {
    release {
        manifestPlaceholders["useCleartextTraffic"] = "false"
    }
    debug {
        manifestPlaceholders["useCleartextTraffic"] = "true"
    }
}
```

---

### 5. Application Backup Enabled (HIGH)

**Location**: `app/src/main/AndroidManifest.xml:20`

```xml
android:allowBackup="true"
```

**Issue**:  
Application backup is enabled, which allows users (and potentially attackers with device access) to backup and restore app data, including potentially sensitive information.

**Impact**:  
- Encrypted data can be backed up and restored to other devices
- Attackers with physical device access can extract app data
- Sensitive tokens, credentials may be recoverable from backups
- Violates defense-in-depth principle

**Recommendation**:
1. **IMMEDIATE**: Set `android:allowBackup="false"` for production
2. If backup is required, implement custom backup rules in `backup_rules.xml`
3. Exclude sensitive data from backups
4. Use encrypted backups if absolutely necessary

**Fix**:
```xml
<application
    android:allowBackup="false"  <!-- ✅ Disable for production -->
    android:fullBackupContent="@xml/backup_rules">  <!-- Custom rules if needed -->
```

---

## 🟡 MEDIUM SEVERITY ISSUES

### 6. Certificate Pinning Not Configured (MEDIUM)

**Location**: 
- `app/src/main/java/com/example/byosync_merchant/common/utils/CertificatePinningConfig.kt:31-32`
- `app/src/main/res/xml/network_security_config.xml:32,38`

**Issue**:  
SPKI hashes are still placeholder values (`YOUR_PRODUCTION_SPKI_HASH_HERE`). Certificate pinning will fail in production.

**Evidence**:
```kotlin
// CertificatePinningConfig.kt:31-32
private const val PRODUCTION_SPKI_HASH_1 = "YOUR_PRODUCTION_SPKI_HASH_HERE"
private const val PRODUCTION_SPKI_HASH_2 = "YOUR_BACKUP_SPKI_HASH_HERE"
```

```xml
<!-- network_security_config.xml:32,38 -->
<pin digest="SHA-256">YOUR_PRODUCTION_SPKI_HASH_HERE</pin>
<pin digest="SHA-256">YOUR_BACKUP_SPKI_HASH_HERE</pin>
```

**Impact**:  
- Certificate pinning is ineffective (placeholder hashes won't match)
- Fallback to development pinner (no pinning) occurs
- Production app runs without certificate pinning protection

**Recommendation**:
1. Generate SPKI hashes using `scripts/generate_spki_hash.py --host api.byosync.com`
2. Update both `CertificatePinningConfig.kt` and `network_security_config.xml`
3. Add backup hash for certificate rotation
4. Validate hashes are configured before production release

---

### 7. Code Obfuscation Disabled (MEDIUM)

**Location**: `app/build.gradle.kts:37`

```kotlin
isMinifyEnabled = false
```

**Issue**:  
Code minification (ProGuard/R8) is disabled in release builds. This makes reverse engineering easier and increases risk of secret extraction.

**Impact**:  
- Source code structure is preserved in APK
- Hardcoded secrets are easier to find
- Business logic is exposed
- Increases attack surface

**Recommendation**:
1. Enable R8/ProGuard for release builds
2. Configure ProGuard rules to protect sensitive code
3. Enable resource shrinking
4. Test thoroughly after enabling (common issue: reflection breaks)

**Fix**:
```kotlin
release {
    isMinifyEnabled = true  // ✅ Enable
    isShrinkResources = true  // ✅ Enable resource shrinking
    proguardFiles(
        getDefaultProguardFile("proguard-android-optimize.txt"),
        "proguard-rules.pro"
    )
}
```

---

### 8. Certificate Pinning Failure Fallback (MEDIUM)

**Location**: `app/src/main/java/com/example/byosync_merchant/common/NetworkModule.kt:74-78`

```kotlin
} catch (e: IllegalStateException) {
    android.util.Log.e("NetworkModule", "Certificate pinning configuration error: ${e.message}")
    android.util.Log.w("NetworkModule", "Continuing without pinning (INSECURE - fix configuration!)")
    CertificatePinningConfig.createDevelopmentPinner()  // ❌ Falls back to no pinning
}
```

**Issue**:  
When certificate pinning configuration fails, the app falls back to no pinning (development pinner) instead of failing securely.

**Impact**:  
- App continues without certificate pinning if misconfigured
- Silent security degradation
- Production app may run without protection if hashes are wrong

**Recommendation**:
1. Fail securely: throw exception or disable app in production
2. Add build-time validation
3. Crash app in production if pinning not configured (better than insecure)
4. Add runtime checks to ensure pinning is active

**Secure Fail-Fast Approach**:
```kotlin
if (CertificatePinningConfig.shouldEnablePinning(isDebugMode)) {
    val certificatePinner = CertificatePinningConfig.createProductionPinner()
    // No catch block - let it crash if misconfigured in production
}
```

---

### 9. Error Logging May Leak Information (MEDIUM)

**Location**: `app/src/main/java/com/example/byosync_merchant/common/utils/CertificatePinningInterceptor.kt:84`

```kotlin
AppLogger.e(tag, "Error details: $message")
```

**Issue**:  
Exception messages are logged in full, which may contain sensitive information about internal structure or certificate details.

**Impact**:  
- Logs may reveal certificate details
- Stack traces could expose internal structure
- Information leakage to attackers

**Recommendation**:
1. Sanitize log messages (remove sensitive data)
2. Use log levels appropriately
3. Don't log full exception messages in production
4. Consider using secure logging that redacts sensitive information

**Better Logging**:
```kotlin
AppLogger.e(tag, "Certificate pinning failure detected")
// Don't log full exception message with certificate details
```

---

## 🟢 LOW SEVERITY ISSUES

### 10. Debug Logging Present (LOW)

**Location**: Multiple files

**Issue**:  
Some debug logging statements are present (`Log.d()`) but appear to be appropriately gated by debug mode checks.

**Evidence**:
- `CertificatePinningConfig.kt:81` - Debug log for pinning configuration
- `LocaleManager.kt` - Debug logs for language preference

**Recommendation**:
- Ensure all debug logs are wrapped in debug mode checks
- Consider removing or converting to info level in production
- Review log levels for consistency

---

### 11. Network Security Config Expiration Date (LOW)

**Location**: `app/src/main/res/xml/network_security_config.xml:27`

```xml
<pin-set expiration="2025-12-31">
```

**Issue**:  
Certificate pin expiration date is set. Needs to be updated when certificates are rotated.

**Recommendation**:
1. Set expiration date to match certificate validity period
2. Update before expiration
3. Monitor and rotate certificates before expiration

---

## Positive Security Findings ✅

### Well-Implemented Security Features

1. **TLS 1.3 Enforcement**: ✅ Properly implemented with ConnectionSpec
2. **Certificate Pinning Architecture**: ✅ Good separation of concerns
3. **Error Handling**: ✅ User-friendly messages, proper logging
4. **Environment Awareness**: ✅ Debug/release differentiation
5. **Encrypted SharedPreferences**: ✅ Used for cookies (PersistentCookieJar)
6. **HMAC Implementation (Merchant)**: ✅ Uses BuildConfig for secret (correct approach)
7. **Network Security Config**: ✅ Proper XML configuration structure

---

## Recommendations Summary

### Immediate Actions (Before Production)

1. 🔴 **CRITICAL**: Remove hardcoded HMAC secret from `HMACGenerator.kt`
2. 🔴 **CRITICAL**: Remove hardcoded encryption password/salt from `SecurityUtils.kt`
3. 🟠 **HIGH**: Change BASE_URL to HTTPS production domain
4. 🟠 **HIGH**: Disable cleartext traffic globally (`usesCleartextTraffic="false"`)
5. 🟠 **HIGH**: Disable application backup (`allowBackup="false"`)
6. 🟡 **MEDIUM**: Configure certificate pinning SPKI hashes
7. 🟡 **MEDIUM**: Enable code obfuscation (R8/ProGuard)

### Short-Term Actions (Within 1-2 Weeks)

1. Implement secure key management (Android Keystore)
2. Add build-time validation for security configurations
3. Implement fail-secure certificate pinning (crash if misconfigured)
4. Review and sanitize error logging
5. Add automated security testing

### Long-Term Actions

1. Regular security audits
2. Dependency vulnerability scanning
3. Penetration testing
4. Security code review process
5. Incident response plan

---

## Testing Recommendations

### Security Testing Checklist

- [ ] Verify HTTP connections fail in production builds
- [ ] Verify certificate pinning rejects invalid certificates
- [ ] Verify certificate pinning accepts valid certificates
- [ ] Test with reverse-engineered APK to verify secrets are not extractable
- [ ] Test backup/restore to verify sensitive data is protected
- [ ] Test error handling doesn't leak sensitive information
- [ ] Verify TLS 1.3 enforcement on all HTTPS connections
- [ ] Test certificate rotation scenarios

---

## Compliance Considerations

### Security Standards

- **OWASP Mobile Top 10**: Multiple violations identified
  - M2: Insecure Data Storage (hardcoded secrets)
  - M3: Insecure Communication (HTTP, cleartext enabled)
  - M4: Insecure Authentication (hardcoded HMAC secret)
  - M7: Client Code Quality (no obfuscation)

- **PCI DSS**: Payment app security requirements
  - Hardcoded secrets violate PCI DSS 3.4
  - HTTP usage violates PCI DSS 4.1

### Regulatory Impact

- **GDPR**: Hardcoded encryption keys may violate data protection requirements
- **Financial Regulations**: Payment apps must meet higher security standards

---

## Appendix: File-Level Vulnerabilities

### Files Requiring Immediate Attention

| File | Severity | Issue | Action Required |
|------|----------|-------|----------------|
| `user/utility/HMACGenerator.kt` | 🔴 CRITICAL | Hardcoded secret | Remove hardcoded secret, use BuildConfig |
| `merchant/utility/SecurityUtils.kt` | 🔴 CRITICAL | Hardcoded password/salt | Use Android Keystore |
| `common/NetworkModule.kt` | 🟠 HIGH | HTTP base URL | Change to HTTPS |
| `AndroidManifest.xml` | 🟠 HIGH | Cleartext enabled | Disable globally |
| `AndroidManifest.xml` | 🟠 HIGH | Backup enabled | Disable for production |
| `CertificatePinningConfig.kt` | 🟡 MEDIUM | Placeholder hashes | Configure real hashes |
| `network_security_config.xml` | 🟡 MEDIUM | Placeholder hashes | Configure real hashes |
| `build.gradle.kts` | 🟡 MEDIUM | Obfuscation disabled | Enable R8/ProGuard |

---

## Conclusion

The TLS 1.3 and certificate pinning implementation architecture is sound, but **critical vulnerabilities in cryptographic key management and network configuration** must be addressed before production deployment. The hardcoded secrets represent the most severe risk and must be fixed immediately.

**Overall Security Rating**: ⚠️ **NEEDS IMMEDIATE ATTENTION**

**Production Readiness**: ❌ **NOT READY** - Critical vulnerabilities must be fixed first

---

**Report Generated**: [Current Date]  
**Next Review**: After implementing critical fixes  
**Status**: 🔴 **ACTION REQUIRED**

---

## Contact

For questions about this audit or assistance with remediation, please contact the security team.


