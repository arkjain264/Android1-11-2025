# TLS 1.3 + Certificate Pinning - Part 5: Usage Guide & Best Practices

## 📋 Table of Contents

1. [Initial Setup Guide](#initial-setup-guide)
2. [Generating and Configuring SPKI Hashes](#generating-and-configuring-spki-hashes)
3. [Daily Development Workflow](#daily-development-workflow)
4. [Certificate Rotation Guide](#certificate-rotation-guide)
5. [Troubleshooting Common Issues](#troubleshooting-common-issues)
6. [Security Best Practices](#security-best-practices)
7. [Monitoring and Maintenance](#monitoring-and-maintenance)
8. [FAQ](#faq)

---

## Initial Setup Guide

### Step-by-Step Setup for New Developers

#### Prerequisites

1. **Python 3.9+** installed
   ```bash
   python --version  # Should show 3.9 or higher
   ```

2. **Python cryptography library** installed
   ```bash
   pip install cryptography
   ```

3. **Android Studio** with:
   - JDK 17 configured
   - Android SDK (API 24+)
   - Gradle synced

4. **Git** repository cloned

---

### Step 1: Generate SPKI Hash for Production Server

**This is the FIRST thing you must do before deploying to production.**

```bash
# Connect to production server and generate hash
python scripts/generate_spki_hash.py --host api.byosync.com
```

**Expected Output**:
```
============================================================
SPKI Hash (SHA-256, Base64):
============================================================
AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA=
============================================================
```

**⚠️ CRITICAL**: Copy this hash - you'll need it in the next steps!

---

### Step 2: Configure Certificate Pinning

#### A. Update CertificatePinningConfig.kt

**File**: `app/src/main/java/com/example/byosync_merchant/common/utils/CertificatePinningConfig.kt`

**Find**:
```kotlin
private const val PRODUCTION_SPKI_HASH_1 = "YOUR_PRODUCTION_SPKI_HASH_HERE"
private const val PRODUCTION_SPKI_HASH_2 = "YOUR_BACKUP_SPKI_HASH_HERE"
```

**Replace**:
```kotlin
private const val PRODUCTION_SPKI_HASH_1 = "AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA="  // Your actual hash
private const val PRODUCTION_SPKI_HASH_2 = "BBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBB="  // Backup hash (optional for now)
```

**Why Two Hashes?**
- **HASH_1**: Current active certificate
- **HASH_2**: Backup for rotation (you can use same as HASH_1 initially, or leave as placeholder)

**⚠️ IMPORTANT**: 
- Never commit actual hashes to public repositories
- Use environment variables or BuildConfig for sensitive values
- Consider using `local.properties` (gitignored) for local development

---

#### B. Update network_security_config.xml

**File**: `app/src/main/res/xml/network_security_config.xml`

**Find**:
```xml
<pin digest="SHA-256">YOUR_PRODUCTION_SPKI_HASH_HERE</pin>
<pin digest="SHA-256">YOUR_BACKUP_SPKI_HASH_HERE</pin>
```

**Replace**:
```xml
<pin digest="SHA-256">AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA=</pin>  <!-- Your actual hash -->
<pin digest="SHA-256">BBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBB=</pin>  <!-- Backup hash -->
```

**Update Expiration Date**:
```xml
<pin-set expiration="2025-12-31">  <!-- Update to match your certificate expiration -->
```

**How to Find Certificate Expiration?**
```bash
# Using OpenSSL
openssl s_client -connect api.byosync.com:443 -servername api.byosync.com </dev/null 2>/dev/null | openssl x509 -noout -dates

# Or check with the Python script
python scripts/generate_spki_hash.py --host api.byosync.com --verbose
```

---

### Step 3: Verify Configuration

```bash
# Verify certificate pinning is configured correctly
python scripts/verify_certificate_pinning.py

# Expected output:
# ✅ Certificate pinning configuration verified
```

**If you see warnings about placeholder hashes**, go back to Step 2 and update the hashes.

---

### Step 4: Build and Test

```bash
# Build release APK
./gradlew assembleRelease

# Run security tests
bash scripts/run_security_tests.sh
```

**Expected Result**: All tests should pass.

---

### Step 5: Deploy to Production

1. **Verify Release Build**:
   ```bash
   ./gradlew assembleRelease
   ```

2. **Check APK**:
   - APK should build successfully
   - No errors about certificate pinning

3. **Deploy**:
   - Upload to Play Store
   - Monitor for certificate pinning failures
   - Review error logs

---

## Generating and Configuring SPKI Hashes

### Method 1: From Live Server (Recommended)

**Best for**: Production deployment

```bash
# Generate hash from production server
python scripts/generate_spki_hash.py --host api.byosync.com

# With custom port (if not 443)
python scripts/generate_spki_hash.py --host api.byosync.com --port 8443
```

**Advantages**:
- ✅ Gets hash directly from live server
- ✅ Most reliable method
- ✅ Ensures hash matches actual certificate

**When to Use**:
- Initial setup
- After certificate rotation
- Verification before deployment

---

### Method 2: From Certificate File

**Best for**: Offline setup or testing

#### Extract Certificate from Server

```bash
# Extract certificate using OpenSSL
openssl s_client -showcerts -connect api.byosync.com:443 < /dev/null 2>/dev/null | \
  openssl x509 -outform PEM > server_cert.pem
```

#### Generate Hash from File

```bash
python scripts/generate_spki_hash.py server_cert.pem
```

**Advantages**:
- ✅ Can work offline
- ✅ Good for testing
- ✅ Can save certificate for records

**When to Use**:
- Development/testing
- Certificate provided by server admin
- Backup verification

---

### Method 3: From Certificate Chain

**If server provides certificate chain**:

```bash
# Save full chain
openssl s_client -showcerts -connect api.byosync.com:443 < /dev/null > chain.pem

# Extract first certificate (server certificate)
sed -n '/-----BEGIN CERTIFICATE-----/,/-----END CERTIFICATE-----/p' chain.pem | head -n 25 > server_cert.pem

# Generate hash
python scripts/generate_spki_hash.py server_cert.pem
```

**Note**: Always use the **server certificate** (first in chain), not CA certificates.

---

### Hash Format Validation

**Valid Hash Format**:
- **Length**: 43-44 characters (Base64 SHA-256)
- **Characters**: A-Z, a-z, 0-9, +, /, = (padding)
- **Example**: `AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA=`

**Invalid Hash Examples**:
- ❌ `AAAA` (too short)
- ❌ `AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA=invalid` (too long)
- ❌ `AAAA-AAAA-AAAA` (wrong format, contains dashes)

**Validation Script**:
```python
# Quick validation
hash = "YOUR_HASH_HERE"
if len(hash) >= 43 and hash.replace('+', '').replace('/', '').replace('=', '').isalnum():
    print("✅ Valid hash format")
else:
    print("❌ Invalid hash format")
```

---

## Daily Development Workflow

### Debug Build (No Pinning)

**In debug builds, certificate pinning is DISABLED** for easier development.

**What This Means**:
- ✅ Local dev servers work (HTTP allowed)
- ✅ Self-signed certificates work
- ✅ No pinning failures during development

**Workflow**:
```bash
# Run debug build
./gradlew installDebug

# App runs without certificate pinning
# Local servers work normally
```

**When Pinning is Disabled**:
- `BuildConfig.DEBUG == true`
- App is debuggable (`ApplicationInfo.FLAG_DEBUGGABLE`)

---

### Testing Certificate Pinning

**To test pinning in development**:

1. **Create Test Certificate**:
   ```bash
   # Generate test certificate (self-signed)
   openssl req -x509 -newkey rsa:2048 -keyout test_key.pem -out test_cert.pem -days 365 -nodes
   ```

2. **Generate Test Hash**:
   ```bash
   python scripts/generate_spki_hash.py test_cert.pem
   ```

3. **Configure Test Hash**:
   - Temporarily update `CertificatePinningConfig.kt` with test hash
   - Configure local server with test certificate
   - Test pinning behavior

4. **Revert Changes**:
   - Restore production hash before committing

---

### Testing TLS 1.3

**To verify TLS 1.3 is enforced**:

1. **Check Server Supports TLS 1.3**:
   ```bash
   openssl s_client -connect api.byosync.com:443 -tls1_3
   ```

2. **Test in App**:
   - Make API call
   - Check logs for TLS version
   - Verify connection succeeds (TLS 1.3 only)

3. **Test TLS 1.2 Rejection** (if server supports both):
   - Temporarily allow TLS 1.2 in ConnectionSpec
   - Verify connection fails (should use TLS 1.3)

---

## Certificate Rotation Guide

### When to Rotate Certificates

**Typical Scenarios**:
1. **Certificate Expiration**: Before certificate expires (30-60 days before)
2. **Certificate Compromise**: Immediately if certificate is compromised
3. **Key Rotation**: When rotating private keys
4. **CA Change**: When changing certificate authority

**Recommended Timeline**:
- Start rotation: **60 days before expiration**
- Complete rotation: **30 days after new certificate deployment**

---

### Complete Rotation Process

#### Phase 1: Preparation (Week 1)

**Day 1: Generate New Certificate Hash**

```bash
# Get new certificate hash from staging/preview server
python scripts/generate_spki_hash.py --host staging.byosync.com

# Or if you have the new certificate file
python scripts/generate_spki_hash.py new_certificate.pem
```

**Expected Output**:
```
============================================================
SPKI Hash (SHA-256, Base64):
============================================================
BBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBB=
============================================================
```

**Day 2-3: Update App Configuration**

**A. Update CertificatePinningConfig.kt**:

**Before**:
```kotlin
private const val PRODUCTION_SPKI_HASH_1 = "AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA="  // Old hash
private const val PRODUCTION_SPKI_HASH_2 = "YOUR_BACKUP_SPKI_HASH_HERE"
```

**After** (Phase 1):
```kotlin
private const val PRODUCTION_SPKI_HASH_1 = "AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA="  // Old hash (keep)
private const val PRODUCTION_SPKI_HASH_2 = "BBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBB="  // New hash (add)
```

**B. Update network_security_config.xml**:

**Before**:
```xml
<pin digest="SHA-256">AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA=</pin>  <!-- Old -->
<pin digest="SHA-256">YOUR_BACKUP_SPKI_HASH_HERE</pin>
```

**After** (Phase 1):
```xml
<pin digest="SHA-256">AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA=</pin>  <!-- Old (keep) -->
<pin digest="SHA-256">BBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBB=</pin>  <!-- New (add) -->
```

**Day 4-7: Deploy App Update**

1. **Build Release APK**:
   ```bash
   ./gradlew assembleRelease
   ```

2. **Test Thoroughly**:
   ```bash
   # Run all security tests
   bash scripts/run_security_tests.sh
   
   # Test with current certificate (should work)
   # Test rotation scenarios
   ```

3. **Deploy to Play Store**:
   - Upload APK/AAB
   - Staged rollout (recommended: 10% → 50% → 100%)
   - Monitor for pinning failures

**Phase 1 Complete When**:
- ✅ App update deployed
- ✅ Both pins active in configuration
- ✅ App connects successfully with old certificate
- ✅ No certificate pinning errors in logs

---

#### Phase 2: Certificate Deployment (Week 2-3)

**Day 14: Deploy New Certificate to Server**

1. **Server Admin Deploys New Certificate**:
   - Install new certificate on server
   - Verify server serves new certificate
   - Test server connectivity

2. **Verify New Certificate Works**:
   ```bash
   # Check new certificate is served
   openssl s_client -connect api.byosync.com:443 -servername api.byosync.com </dev/null 2>/dev/null | \
     openssl x509 -noout -subject -dates
   
   # Verify hash matches
   python scripts/generate_spki_hash.py --host api.byosync.com
   # Should output: BBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBB=
   ```

3. **Test App with New Certificate**:
   - App should connect successfully (both pins active)
   - No certificate pinning errors
   - All API calls work

**Day 15-21: Validation Period**

- **Monitor Error Logs**: Watch for certificate pinning failures
- **User Reports**: Monitor user complaints about connection issues
- **Analytics**: Check connection success rates

**Phase 2 Complete When**:
- ✅ New certificate deployed to server
- ✅ App connects successfully with new certificate
- ✅ Validation period completed (7-14 days)
- ✅ No pinning failures in logs

---

#### Phase 3: Deprecate Old Pin (Week 4)

**Day 28: Deprecate Old Pin (Optional - for Dynamic Rotation)**

**If using dynamic rotation manager**:

```kotlin
// In app code (or via remote config)
CertificatePinRotationManager.deprecatePin(
    oldPinHash = "AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA=",
    gracePeriodDays = 30,
    context = context
)
```

**If using static configuration**:
- Skip this phase (both pins remain active)
- Proceed to Phase 4

**Phase 3 Complete When**:
- ✅ Old pin marked as deprecated (if using dynamic rotation)
- ✅ Both certificates still work
- ✅ Grace period started (30 days)

---

#### Phase 4: Remove Old Pin (Week 8+)

**Day 60: Remove Old Pin**

**A. Update CertificatePinningConfig.kt**:

**Before** (Phase 1-3):
```kotlin
private const val PRODUCTION_SPKI_HASH_1 = "AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA="  // Old
private const val PRODUCTION_SPKI_HASH_2 = "BBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBB="  // New
```

**After** (Phase 4):
```kotlin
private const val PRODUCTION_SPKI_HASH_1 = "BBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBB="  // New (move to primary)
private const val PRODUCTION_SPKI_HASH_2 = "CCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCC="  // Next rotation backup (or placeholder)
```

**B. Update network_security_config.xml**:

**Before** (Phase 1-3):
```xml
<pin digest="SHA-256">AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA=</pin>  <!-- Old -->
<pin digest="SHA-256">BBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBB=</pin>  <!-- New -->
```

**After** (Phase 4):
```xml
<pin digest="SHA-256">BBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBB=</pin>  <!-- New (primary) -->
<pin digest="SHA-256">CCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCC=</pin>  <!-- Backup for next rotation -->
```

**C. Update Expiration Date**:
```xml
<pin-set expiration="2026-12-31">  <!-- Update to new certificate expiration -->
```

**D. Deploy Final App Update**:

1. **Build and Test**:
   ```bash
   ./gradlew assembleRelease
   bash scripts/run_security_tests.sh
   ```

2. **Verify Old Certificate Rejected**:
   - Test with old certificate (should fail)
   - Test with new certificate (should work)

3. **Deploy**:
   - Upload to Play Store
   - Monitor for pinning failures

**Phase 4 Complete When**:
- ✅ Old pin removed from configuration
- ✅ Only new pin active
- ✅ App rejects old certificate
- ✅ App accepts new certificate
- ✅ Rotation complete

---

### Using Automation Script

**For automated rotation planning**:

```bash
python scripts/automate_certificate_rotation.py \
    --old-cert old_cert.pem \
    --new-cert new_cert.pem
```

**What This Does**:
- Generates SPKI hashes for old and new certificates
- Creates detailed rotation plan
- Provides code snippets
- Generates validation checklist
- Creates rotation report

**Output Files**:
- `certificate_rotation_log.json`: JSON log
- `certificate_rotation_report.txt`: Comprehensive report

---

## Troubleshooting Common Issues

### Issue 1: "Certificate pinning will FAIL in production!"

**Symptoms**:
- Warning log: "⚠️ WARNING: Primary SPKI hash not configured"
- App may crash on startup in release build

**Cause**:
- SPKI hash still using placeholder value
- Hash not configured in `CertificatePinningConfig.kt`

**Solution**:
1. Generate actual SPKI hash:
   ```bash
   python scripts/generate_spki_hash.py --host api.byosync.com
   ```

2. Update `CertificatePinningConfig.kt`:
   ```kotlin
   private const val PRODUCTION_SPKI_HASH_1 = "YOUR_ACTUAL_HASH_HERE"
   ```

3. Verify:
   ```bash
   python scripts/verify_certificate_pinning.py
   ```

---

### Issue 2: "SSLPeerUnverifiedException: Certificate pinning verification failed"

**Symptoms**:
- App fails to connect to server
- Error log shows pinning failure
- User sees: "Unable to connect due to an insecure certificate."

**Possible Causes**:
1. **Certificate Changed**: Server certificate doesn't match pinned hash
2. **Wrong Hash**: SPKI hash in configuration is incorrect
3. **MITM Attack**: Attacker intercepting connection (security working!)
4. **Certificate Rotation**: New certificate deployed without updating hash

**Solution Steps**:

**Step 1: Verify Current Certificate Hash**
```bash
# Get current hash from server
python scripts/generate_spki_hash.py --host api.byosync.com

# Compare with configured hash in CertificatePinningConfig.kt
```

**Step 2: Check if Certificate Rotated**
- Contact server admin
- Check if new certificate was deployed
- Verify certificate expiration date

**Step 3: Update Hash if Certificate Changed**
```kotlin
// Update with new hash
private const val PRODUCTION_SPKI_HASH_1 = "NEW_HASH_HERE"
```

**Step 4: Test**
```bash
# Verify new hash matches
python scripts/verify_certificate_pinning.py

# Test connection
# App should connect successfully
```

**Step 5: If MITM Attack (Hash Still Matches)**
- ✅ Security is working correctly!
- Document the incident
- Investigate network security
- Report to security team

---

### Issue 3: "Connection fails with TLS 1.3 enforcement"

**Symptoms**:
- Connection fails with TLS error
- Server supports TLS 1.2 but not TLS 1.3

**Cause**:
- Server doesn't support TLS 1.3
- TLS 1.3 enforcement too strict

**Solution**:

**Option 1: Update Server (Recommended)**
- Configure server to support TLS 1.3
- Test TLS 1.3 connectivity:
  ```bash
  openssl s_client -connect api.byosync.com:443 -tls1_3
  ```

**Option 2: Temporarily Allow TLS 1.2 (Not Recommended)**
```kotlin
// In NetworkModule.kt - ONLY for transition period
private val tlsConnectionSpec = ConnectionSpec.Builder(ConnectionSpec.MODERN_TLS)
    .tlsVersions(TlsVersion.TLS_1_2, TlsVersion.TLS_1_3)  // Allow both
    .build()
```

**⚠️ WARNING**: Only use Option 2 as temporary measure. Plan to enforce TLS 1.3 only.

---

### Issue 4: "App works in debug but fails in release"

**Symptoms**:
- Debug build: Works fine
- Release build: Certificate pinning failures

**Cause**:
- Pinning disabled in debug mode (expected)
- Pinning enabled in release mode (expected)
- Hash not configured for release

**Solution**:
1. **Verify Hash Configuration**:
   ```kotlin
   // Check CertificatePinningConfig.kt
   private const val PRODUCTION_SPKI_HASH_1 = "ACTUAL_HASH_NOT_PLACEHOLDER"
   ```

2. **Test Release Build**:
   ```bash
   ./gradlew assembleRelease
   # Install and test
   ```

3. **Check Logs**:
   - Look for "Certificate pinning not configured" errors
   - Verify hash is loaded correctly

---

### Issue 5: "Certificate rotation breaks app for some users"

**Symptoms**:
- Some users can't connect after certificate rotation
- Pinning failures in logs
- User complaints

**Cause**:
- Old pin removed too early
- Not all users updated app
- Certificate rotation not following proper phases

**Solution**:

**Immediate Fix (Emergency)**:
1. **Keep Both Pins Active**:
   ```kotlin
   // Add old pin back if removed
   private const val PRODUCTION_SPKI_HASH_1 = "OLD_HASH"
   private const val PRODUCTION_SPKI_HASH_2 = "NEW_HASH"
   ```

2. **Emergency App Update**:
   - Deploy update with both pins
   - Staged rollout (priority users first)

**Prevention**:
1. **Follow Rotation Phases**:
   - Phase 1: Add new pin (7-14 days)
   - Phase 2: Validate new certificate (7-14 days)
   - Phase 3: Deprecate old pin (30 days grace)
   - Phase 4: Remove old pin (after validation)

2. **Monitor Update Adoption**:
   - Check Play Store update percentage
   - Wait for 80%+ users to update before Phase 4

3. **Gradual Rollout**:
   - Use staged rollout (10% → 50% → 100%)
   - Monitor error rates at each stage

---

### Issue 6: "Python script fails: ModuleNotFoundError: No module named 'cryptography'"

**Symptoms**:
- `python scripts/generate_spki_hash.py` fails
- Error: `ModuleNotFoundError: No module named 'cryptography'`

**Solution**:
```bash
# Install cryptography library
pip install cryptography

# Or with pip3
pip3 install cryptography

# Verify installation
python -c "import cryptography; print('✅ Installed')"
```

---

### Issue 7: "Security tests fail in CI/CD"

**Symptoms**:
- CI/CD pipeline fails
- Security verification scripts fail

**Common Causes**:
1. **Placeholder Hashes**: Still using placeholder values
2. **Script Permissions**: Scripts not executable
3. **Python Not Found**: Python not in PATH
4. **Dependencies Missing**: cryptography library not installed

**Solution**:

**Check Script Permissions**:
```bash
# Make scripts executable (Linux/Mac)
chmod +x scripts/*.sh

# Or on Windows (Git Bash)
# Scripts should have shebang (#!/bin/bash)
```

**Check Python Setup**:
```yaml
# In .github/workflows/security-checks.yml
- name: Set up Python
  uses: actions/setup-python@v5
  with:
    python-version: '3.9'
    
- name: Install dependencies
  run: pip install cryptography
```

**Check Placeholder Hashes**:
```bash
# Run verification
python scripts/verify_certificate_pinning.py

# If warnings about placeholders, update hashes
```

---

## Security Best Practices

### 1. Hash Management

**✅ DO**:
- Store hashes securely (use BuildConfig or environment variables)
- Use different hashes for dev/staging/production
- Keep backup hash for rotation
- Document hash sources and dates

**❌ DON'T**:
- Commit actual hashes to public repositories
- Share hashes in insecure channels
- Use same hash for all environments
- Remove backup hash (always keep for rotation)

---

### 2. Certificate Rotation

**✅ DO**:
- Start rotation 60 days before expiration
- Follow 4-phase rotation process
- Monitor error logs during rotation
- Test thoroughly before each phase
- Use staged rollout for app updates

**❌ DON'T**:
- Remove old pin before new pin validated
- Rush rotation process
- Skip validation periods
- Deploy without testing

---

### 3. Error Handling

**✅ DO**:
- Log security violations (for monitoring)
- Show user-friendly error messages
- Sanitize error messages (prevent information leakage)
- Monitor pinning failure rates

**❌ DON'T**:
- Expose certificate details in error messages
- Ignore pinning failures
- Show technical details to users
- Log full exception stack traces

---

### 4. Testing

**✅ DO**:
- Run security tests before every release
- Test certificate rotation in staging
- Test with invalid certificates (should fail)
- Test with valid certificates (should work)
- Include tests in CI/CD pipeline

**❌ DON'T**:
- Skip security tests
- Test only with valid certificates
- Ignore test failures
- Deploy without testing

---

### 5. Monitoring

**✅ DO**:
- Monitor certificate pinning failure rates
- Alert on unexpected failures
- Track certificate expiration dates
- Review security logs regularly
- Document rotation history

**❌ DON'T**:
- Ignore pinning failures
- Wait until expiration to rotate
- Skip log reviews
- Forget to update expiration dates

---

## Monitoring and Maintenance

### Key Metrics to Monitor

#### 1. Certificate Pinning Failure Rate

**What to Monitor**:
- Number of pinning failures per day
- Percentage of requests failing due to pinning
- User complaints about connection issues

**Tools**:
- Firebase Crashlytics
- Custom analytics events
- Error logging

**Alert Threshold**:
- **Normal**: < 0.1% of requests
- **Warning**: 0.1% - 1% of requests
- **Critical**: > 1% of requests

---

#### 2. Certificate Expiration

**What to Monitor**:
- Days until certificate expiration
- Certificate expiration dates
- Rotation schedule

**Tools**:
- Calendar reminders
- Automated monitoring scripts
- Certificate monitoring services

**Action Items**:
- **60 days before**: Start rotation planning
- **30 days before**: Begin Phase 1 (add new pin)
- **14 days before**: Deploy new certificate
- **7 days before**: Complete rotation

---

#### 3. TLS Version Usage

**What to Monitor**:
- TLS 1.3 connection percentage
- TLS 1.2 fallback usage (if allowed)
- Connection failures due to TLS version

**Tools**:
- Network logs
- Server logs
- Analytics

**Goal**:
- **100% TLS 1.3** connections (ideal)
- **0% TLS 1.2** connections (if TLS 1.3 only enforced)

---

### Maintenance Tasks

#### Weekly

1. **Review Error Logs**:
   - Check for certificate pinning failures
   - Investigate any anomalies
   - Document issues

2. **Check CI/CD Status**:
   - Verify security checks are passing
   - Review security reports
   - Address any failures

#### Monthly

1. **Security Audit**:
   ```bash
   python scripts/security_audit_certificate_pinning.py
   ```

2. **Review Rotation Status**:
   - Check certificate expiration dates
   - Plan upcoming rotations
   - Update rotation schedule

#### Quarterly

1. **Comprehensive Security Review**:
   - Full security audit
   - Test all security features
   - Review and update documentation

2. **Certificate Rotation Planning**:
   - Plan next 6 months rotations
   - Generate backup hashes
   - Update rotation procedures

---

## FAQ

### Q1: Why do I need certificate pinning if I'm using HTTPS?

**Answer**:
HTTPS protects against passive eavesdropping, but certificate pinning protects against:
- **MITM attacks**: Even if attacker has valid certificate (from compromised CA)
- **Network attacks**: Public Wi-Fi interception
- **CA compromise**: If certificate authority is compromised

**Analogy**:
- **HTTPS**: Lock on your door (good security)
- **Certificate Pinning**: Knowing exactly who has the key (better security)

---

### Q2: What happens if I forget to rotate certificates before expiration?

**Answer**:
- **Before Expiration**: Start rotation immediately (emergency rotation)
- **During Expiration**: App will fail to connect until hash is updated
- **After Expiration**: Certificate is invalid, rotation required immediately

**Prevention**:
- Set calendar reminders
- Use certificate monitoring services
- Plan rotation 60 days in advance

---

### Q3: Can I disable certificate pinning for debugging?

**Answer**:
**Yes** - Pinning is automatically disabled in debug builds.

**How It Works**:
```kotlin
// In CertificatePinningConfig.kt
fun shouldEnablePinning(isDebugMode: Boolean): Boolean {
    return !isDebugMode  // Disabled in debug, enabled in release
}
```

**Debug Build**:
- ✅ Pinning disabled
- ✅ Local dev servers work
- ✅ Self-signed certificates work

**Release Build**:
- ✅ Pinning enabled
- ✅ Only pinned certificates accepted
- ✅ Maximum security

---

### Q4: How do I know if certificate pinning is working?

**Answer**:

**Method 1: Check Logs**
```kotlin
// Look for these log messages:
// ✅ "Certificate pinning enabled for domain: api.byosync.com"
// ✅ "CertificatePinner created with X active pin(s)"
```

**Method 2: Test with Invalid Certificate**
- Temporarily use wrong hash
- App should reject connection
- User sees: "Unable to connect due to an insecure certificate."

**Method 3: Run Security Tests**
```bash
./gradlew connectedAndroidTest --tests "*CertificatePinningFailureTest*"
```

---

### Q5: What's the difference between programmatic and declarative pinning?

**Answer**:

**Programmatic Pinning** (OkHttp CertificatePinner):
- Configured in code (`NetworkModule.kt`)
- Works for OkHttp/Retrofit requests
- More flexible (environment-aware)

**Declarative Pinning** (network_security_config.xml):
- Configured in XML
- Works for all HTTP clients (system-level)
- Additional security layer

**Why Both?**
- **Defense in depth**: Multiple layers of security
- **System-level enforcement**: Works even if code is bypassed
- **Backup**: If one fails, other still protects

---

### Q6: Can I use certificate pinning with multiple servers?

**Answer**:
**Yes** - Configure different pins for different domains:

```kotlin
val pinner = CertificatePinner.Builder()
    .add("api.byosync.com", "sha256/HASH1")
    .add("cdn.byosync.com", "sha256/HASH2")
    .add("auth.byosync.com", "sha256/HASH3")
    .build()
```

**Or in XML**:
```xml
<domain-config>
    <domain>api.byosync.com</domain>
    <pin-set>
        <pin digest="SHA-256">HASH1</pin>
    </pin-set>
</domain-config>

<domain-config>
    <domain>cdn.byosync.com</domain>
    <pin-set>
        <pin digest="SHA-256">HASH2</pin>
    </pin-set>
</domain-config>
```

---

### Q7: What if I need to rotate certificates quickly (emergency)?

**Answer**:

**Emergency Rotation Process**:

1. **Generate New Hash** (immediately):
   ```bash
   python scripts/generate_spki_hash.py --host api.byosync.com
   ```

2. **Update Configuration** (if new pin not already added):
   ```kotlin
   // Add new pin alongside old pin
   private const val PRODUCTION_SPKI_HASH_2 = "NEW_HASH"
   ```

3. **Emergency App Update** (if needed):
   - Deploy update with both pins
   - Use staged rollout (10% → 50% → 100%)
   - Monitor closely

4. **Deploy New Certificate**:
   - Server admin deploys new certificate
   - Monitor for pinning failures

5. **Remove Old Pin** (after validation):
   - Wait 7-14 days for validation
   - Update configuration to remove old pin
   - Deploy final update

**Timeline**: Can be done in 1-2 weeks (faster than normal 60-day rotation)

---

### Q8: How do I test certificate pinning locally?

**Answer**:

**Option 1: Use MockWebServer** (recommended for automated tests)
```kotlin
// In test code
val mockServer = MockWebServer()
val certificate = HeldCertificate.Builder().build()
mockServer.useHttps(certificate.sslSocketFactory(), false)
// Test pinning with mock server
```

**Option 2: Use Local HTTPS Server**
```bash
# Create self-signed certificate
openssl req -x509 -newkey rsa:2048 -keyout key.pem -out cert.pem -days 365

# Generate hash
python scripts/generate_spki_hash.py cert.pem

# Configure local server with certificate
# Update CertificatePinningConfig.kt with hash
# Test app connection
```

---

### Q9: What if my server uses a CDN or load balancer with multiple certificates?

**Answer**:

**If Same Public Key**:
- ✅ SPKI hash will be the same
- ✅ Single pin works for all certificates
- ✅ No changes needed

**If Different Public Keys**:
- Add multiple pins (one for each certificate):
  ```kotlin
  val pinner = CertificatePinner.Builder()
      .add("api.byosync.com", "sha256/HASH1")  // Certificate 1
      .add("api.byosync.com", "sha256/HASH2")  // Certificate 2
      .add("api.byosync.com", "sha256/HASH3")  // Certificate 3
      .build()
  ```
- App accepts any of the pinned certificates
- Useful for certificate rotation across multiple servers

---

### Q10: Can certificate pinning be bypassed?

**Answer**:

**Legitimate Bypass**:
- ❌ **Not possible in release builds** (by design)
- ✅ **Bypassed in debug builds** (for development)

**Malicious Bypass**:
- **Rooted devices**: Possible but requires device compromise
- **Reverse engineering**: Possible but difficult (code obfuscation helps)
- **App modification**: Possible but requires repackaging app

**Protection**:
- Code obfuscation (ProGuard/R8)
- Root detection (can warn users)
- App integrity checks
- Certificate pinning is still effective for most attacks

---

## Quick Reference Commands

### Generate SPKI Hash
```bash
# From server
python scripts/generate_spki_hash.py --host api.byosync.com

# From file
python scripts/generate_spki_hash.py certificate.pem
```

### Verify Configuration
```bash
# Certificate pinning
python scripts/verify_certificate_pinning.py

# TLS 1.3 enforcement
bash scripts/verify_tls13_enforcement.sh

# HTTP disabled
bash scripts/verify_no_http.sh

# Complete security report
python scripts/generate_security_report.py
```

### Run Tests
```bash
# Unit tests
./gradlew test --tests "*CertificateRotationManagerTest*"

# Instrumented tests
./gradlew connectedAndroidTest --tests "*CertificatePinningFailureTest*"

# All security tests
bash scripts/run_security_tests.sh
```

### Security Audit
```bash
# Run security audit
python scripts/security_audit_certificate_pinning.py

# View report
cat security_audit_report.txt
```

### Certificate Rotation
```bash
# Automated rotation planning
python scripts/automate_certificate_rotation.py --old-cert old.pem --new-cert new.pem

# Rotation instructions
python scripts/rotate_certificate_pin.py --host api.byosync.com --old-hash OLD_HASH

# Validate rotation
python scripts/validate_pin_rotation.py
```

---

## Summary

This comprehensive guide covers:

✅ **Initial Setup**: Step-by-step setup for new developers  
✅ **Hash Generation**: Multiple methods to generate SPKI hashes  
✅ **Daily Workflow**: Development and testing practices  
✅ **Certificate Rotation**: Complete 4-phase rotation process  
✅ **Troubleshooting**: Solutions to common issues  
✅ **Best Practices**: Security best practices  
✅ **Monitoring**: Metrics and maintenance tasks  
✅ **FAQ**: Answers to common questions  

---

## Documentation Index

- **Part 1**: [README_PART1_OVERVIEW_AND_INTRODUCTION.md](README_PART1_OVERVIEW_AND_INTRODUCTION.md) - Overview and introduction
- **Part 2**: [README_PART2_CORE_IMPLEMENTATION.md](README_PART2_CORE_IMPLEMENTATION.md) - Core implementation files
- **Part 3**: [README_PART3_CONFIGURATION_AND_SCRIPTS.md](README_PART3_CONFIGURATION_AND_SCRIPTS.md) - Configuration and scripts
- **Part 4**: [README_PART4_TESTING_AND_SECURITY.md](README_PART4_TESTING_AND_SECURITY.md) - Testing and security
- **Part 5**: [README_PART5_USAGE_AND_BEST_PRACTICES.md](README_PART5_USAGE_AND_BEST_PRACTICES.md) - This file (usage guide)

---

**All 5 Parts Complete** ✅  
**Documentation Status**: Comprehensive  
**Last Updated**: 2024

---

**For Questions or Issues**:
- Review relevant part of documentation
- Check troubleshooting section
- Review test logs
- Consult security team


