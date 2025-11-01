# Certificate Pin Rotation Standard Operating Procedure (SOP)
## ByoSync Payment App

**Document Version**: 1.0  
**Last Updated**: [Current Date]  
**Owner**: Security Team

---

## Purpose

This SOP provides step-by-step procedures for rotating certificate pins in the ByoSync payment app to ensure:
- Zero downtime during certificate rotation
- Backward compatibility for all users
- Secure and smooth transition
- Proper validation and monitoring

---

## Prerequisites

- Access to production certificate files or server
- SPKI hash generation script (`scripts/generate_spki_hash.py`)
- Certificate rotation script (`scripts/rotate_certificate_pin.py`)
- Access to update app configuration files
- App deployment permissions

---

## Rotation Phases Overview

### Timeline Summary

```
Phase 1 (Add):     Day 0-14   - Add new pin, deploy app update
Phase 2 (Validate): Day 14-30  - Deploy certificate, validate
Phase 3 (Remove):  Day 30-45  - Remove old pin, complete rotation
```

### Key Principles

1. **Always maintain 2+ pins** during rotation
2. **Add before removing** - Never remove old pin before new pin is validated
3. **Validate thoroughly** - Test new certificate before removing old
4. **Monitor closely** - Watch for pinning failures during transition
5. **Plan ahead** - Start rotation 30-60 days before expiration

---

## Phase 1: Add New Pin (Before Certificate Deployment)

### Objective
Add new certificate pin to configuration while keeping old pin active.

### Timeline
**Start**: 30-60 days before certificate expiration  
**Duration**: 7-14 days (app update propagation)

### Steps

#### Step 1.1: Generate New Certificate SPKI Hash

```bash
# Option 1: From certificate file
python scripts/generate_spki_hash.py server_new.crt

# Option 2: From live server (if new certificate is already deployed)
python scripts/generate_spki_hash.py --host api.byosync.com

# Option 3: Using rotation script (includes full instructions)
python scripts/rotate_certificate_pin.py --host api.byosync.com --old-hash CURRENT_HASH
```

**Output**: New SPKI hash (Base64-encoded SHA-256, 44 characters)

**Record**: Save hash securely for documentation

#### Step 1.2: Update CertificatePinningConfig.kt

**File**: `app/src/main/java/com/example/byosync_merchant/common/utils/CertificatePinningConfig.kt`

**Before**:
```kotlin
private const val PRODUCTION_SPKI_HASH_1 = "current_certificate_hash"
private const val PRODUCTION_SPKI_HASH_2 = "YOUR_BACKUP_SPKI_HASH_HERE"
```

**After**:
```kotlin
private const val PRODUCTION_SPKI_HASH_1 = "current_certificate_hash"  // Keep current
private const val PRODUCTION_SPKI_HASH_2 = "new_certificate_hash"      // Add new
```

**Important**:
- Keep PRODUCTION_SPKI_HASH_1 as current certificate
- Add new hash to PRODUCTION_SPKI_HASH_2
- Both pins will be active after update

#### Step 1.3: Update network_security_config.xml

**File**: `app/src/main/res/xml/network_security_config.xml`

**Before**:
```xml
<pin-set expiration="2025-12-31">
    <pin digest="SHA-256">current_certificate_hash</pin>
    <pin digest="SHA-256">YOUR_BACKUP_SPKI_HASH_HERE</pin>
</pin-set>
```

**After**:
```xml
<pin-set expiration="2025-12-31">
    <pin digest="SHA-256">current_certificate_hash</pin>  <!-- Keep current -->
    <pin digest="SHA-256">new_certificate_hash</pin>     <!-- Add new -->
</pin-set>
```

**Important**:
- Keep first pin as current certificate
- Add new pin as second entry
- Both pins must be active

#### Step 1.4: Validate Configuration

```bash
# Validate rotation configuration
python scripts/validate_pin_rotation.py

# Expected output:
# ✅ Found 2 unique pin(s) - rotation supported
# ✅ No duplicates found
```

#### Step 1.5: Build and Test

```bash
# Build release APK
./gradlew assembleRelease

# Test thoroughly:
# - Verify app connects with current certificate (should work)
# - Verify app connects with new certificate (if available)
# - Check for compilation errors
# - Run security tests
```

#### Step 1.6: Deploy App Update

1. **Code Review**: Get approval for configuration changes
2. **Deploy to Staging**: Test in staging environment first
3. **Deploy to Production**: Release app update
4. **Monitor Deployment**: Track update propagation

**Expected Result**:
- Both old and new certificates are accepted
- No user disruption
- App update propagates to users (7-14 days)

### Verification Checklist

- [ ] New SPKI hash generated
- [ ] CertificatePinningConfig.kt updated
- [ ] network_security_config.xml updated
- [ ] Configuration validated (no duplicates)
- [ ] App builds successfully
- [ ] Tests pass
- [ ] Staging deployment successful
- [ ] Production deployment initiated
- [ ] Monitoring dashboard set up

---

## Phase 2: Validate New Pin (After Certificate Deployment)

### Objective
Validate new certificate works correctly before removing old pin.

### Timeline
**Start**: After app update propagation (7-14 days)  
**Duration**: 7-14 days (validation period)

### Steps

#### Step 2.1: Deploy New Certificate to Server

1. Deploy new certificate to production server
2. Verify certificate is valid and properly configured
3. Test server connectivity with new certificate

#### Step 2.2: Verify App Connectivity

1. **Test with Updated App**:
   - App should connect successfully with new certificate
   - No certificate pinning errors

2. **Monitor Error Logs**:
   - Watch for SSLPeerUnverifiedException
   - Monitor certificate pinning failure logs
   - Check user reports for connection issues

3. **Track Metrics**:
   - Connection success rate
   - Certificate pinning failure rate
   - User impact metrics

#### Step 2.3: Validation Period

**Duration**: 7-14 days

**During this period**:
- Monitor error logs daily
- Track connection metrics
- Review user feedback
- Ensure no increase in pinning failures

**Success Criteria**:
- No increase in certificate pinning failures
- Connection success rate maintained
- No user complaints about connectivity
- New certificate validates successfully

### Verification Checklist

- [ ] New certificate deployed to server
- [ ] App connects successfully with new certificate
- [ ] No certificate pinning errors in logs
- [ ] Connection success rate maintained
- [ ] Validation period completed (7-14 days)
- [ ] No issues reported

---

## Phase 3: Remove Old Pin (After Validation Period)

### Objective
Remove old certificate pin after successful validation.

### Timeline
**Start**: After validation period (7-14 days after certificate deployment)  
**Duration**: 30+ days (grace period before next rotation)

### Steps

#### Step 3.1: Update CertificatePinningConfig.kt

**File**: `app/src/main/java/com/example/byosync_merchant/common/utils/CertificatePinningConfig.kt`

**Before**:
```kotlin
private const val PRODUCTION_SPKI_HASH_1 = "current_certificate_hash"  // Old
private const val PRODUCTION_SPKI_HASH_2 = "new_certificate_hash"      // New
```

**After**:
```kotlin
private const val PRODUCTION_SPKI_HASH_1 = "new_certificate_hash"      // New (primary)
private const val PRODUCTION_SPKI_HASH_2 = "backup_for_next_rotation" // Backup
```

**Important**:
- Move new hash to PRODUCTION_SPKI_HASH_1 (primary position)
- Remove or keep old hash depending on backup strategy
- Always maintain backup hash for next rotation

#### Step 3.2: Update network_security_config.xml

**File**: `app/src/main/res/xml/network_security_config.xml`

**Before**:
```xml
<pin-set expiration="2025-12-31">
    <pin digest="SHA-256">current_certificate_hash</pin>  <!-- Old -->
    <pin digest="SHA-256">new_certificate_hash</pin>     <!-- New -->
</pin-set>
```

**After**:
```xml
<pin-set expiration="2025-12-31">
    <pin digest="SHA-256">new_certificate_hash</pin>     <!-- New (primary) -->
    <pin digest="SHA-256">backup_for_next_rotation</pin> <!-- Backup -->
</pin-set>
```

**Important**:
- Update first pin with new hash (now primary)
- Keep backup pin for future rotation
- Remove old pin from configuration

#### Step 3.3: Validate Configuration

```bash
# Validate rotation configuration
python scripts/validate_pin_rotation.py

# Should show:
# ✅ Found 2 unique pin(s) - rotation supported
# ✅ No duplicates found
```

#### Step 3.4: Build and Test

```bash
# Build release APK
./gradlew assembleRelease

# Test thoroughly:
# - Verify app connects with new certificate (should work)
# - Verify app rejects old certificate (if still deployed)
# - Check for compilation errors
# - Run security tests
```

#### Step 3.5: Deploy App Update

1. **Code Review**: Get approval for configuration changes
2. **Deploy to Staging**: Test in staging environment first
3. **Deploy to Production**: Release app update
4. **Monitor Deployment**: Track update propagation

**Expected Result**:
- Only new certificate is accepted
- Old certificate (if still deployed) is rejected
- Rotation complete

### Verification Checklist

- [ ] CertificatePinningConfig.kt updated
- [ ] network_security_config.xml updated
- [ ] Old pin removed from configuration
- [ ] Configuration validated
- [ ] App builds successfully
- [ ] Tests pass
- [ ] Staging deployment successful
- [ ] Production deployment initiated
- [ ] Rotation complete

---

## Emergency Rotation Procedure

### When to Use
- Certificate compromised
- Certificate expired unexpectedly
- Security incident requiring immediate rotation

### Steps

1. **Generate New Certificate SPKI Hash**
   ```bash
   python scripts/generate_spki_hash.py --host api.byosync.com
   ```

2. **Emergency App Update** (if new pin not already added):
   - Update configuration with new pin
   - Fast-track app update deployment
   - Deploy within 24-48 hours if possible

3. **Deploy New Certificate Immediately**
   - Deploy to server as soon as possible
   - Monitor for issues

4. **Monitor Closely**
   - Watch error logs continuously
   - Track connection failures
   - Be ready to rollback if needed

5. **Complete Rotation**
   - Follow standard Phase 3 after stabilization
   - Document emergency rotation details

---

## Rollback Procedure

### When to Rollback

- Increased certificate pinning failures
- Connection issues for users
- Security concerns with new certificate
- Validation failures

### Steps

1. **Immediate Actions**:
   - Revert to previous certificate if server-side
   - Keep old pin in app configuration

2. **Revert Configuration**:
   - Restore previous pin configuration
   - Remove new pin if issues occur

3. **Emergency Update** (if needed):
   - Fast-track app update with reverted config
   - Deploy as emergency fix

4. **Investigation**:
   - Analyze root cause
   - Fix issues
   - Plan new rotation attempt

### Rollback Configuration

**Restore Previous Configuration**:
```kotlin
// CertificatePinningConfig.kt
private const val PRODUCTION_SPKI_HASH_1 = "previous_certificate_hash"
private const val PRODUCTION_SPKI_HASH_2 = "previous_backup_hash"
```

---

## Monitoring and Metrics

### Key Metrics to Track

1. **Certificate Pinning Failures**:
   - SSLPeerUnverifiedException count
   - Certificate pinning error rate
   - User impact metrics

2. **Connection Success Rate**:
   - API call success rate
   - Connection timeouts
   - Network errors

3. **Rotation Status**:
   - Active pins count
   - Pin state distribution
   - Rotation completion status

### Monitoring Tools

- App error logs (Logcat, crash reporting)
- Analytics dashboard
- Certificate pinning failure alerts
- User feedback channels

### Alert Thresholds

- **Warning**: Certificate pinning failure rate > 0.1%
- **Critical**: Certificate pinning failure rate > 1%
- **Action Required**: Connection success rate drops > 5%

---

## Documentation and Records

### Required Documentation

1. **Rotation Log**:
   - Rotation start date
   - SPKI hashes (old and new)
   - Certificate deployment date
   - App update deployment dates
   - Completion date
   - Issues encountered

2. **Configuration Changes**:
   - Git commits with rotation changes
   - Code review approvals
   - Deployment records

3. **Validation Results**:
   - Test results
   - Validation period metrics
   - Success/failure reports

### Record Template

```markdown
## Certificate Pin Rotation Record

**Rotation ID**: ROT-YYYY-MM-DD
**Start Date**: YYYY-MM-DD
**Completion Date**: YYYY-MM-DD

### Phase 1: Add New Pin
- New SPKI Hash: [hash]
- App Update Deployed: YYYY-MM-DD
- Propagation Complete: YYYY-MM-DD

### Phase 2: Validate New Pin
- Certificate Deployed: YYYY-MM-DD
- Validation Period: YYYY-MM-DD to YYYY-MM-DD
- Validation Result: [Pass/Fail]

### Phase 3: Remove Old Pin
- Old Pin Removed: YYYY-MM-DD
- App Update Deployed: YYYY-MM-DD
- Rotation Complete: YYYY-MM-DD

### Issues Encountered
[Any issues and resolutions]

### Notes
[Additional notes]
```

---

## Best Practices

### Planning

1. **Start Early**: Begin rotation 30-60 days before expiration
2. **Schedule Rotations**: Plan regular rotation cycles
3. **Coordinate Teams**: Align with server team for certificate deployment
4. **Test First**: Always test in staging before production

### Execution

1. **Follow Phases**: Complete each phase before moving to next
2. **Monitor Continuously**: Watch metrics during entire rotation
3. **Document Everything**: Keep detailed rotation records
4. **Communicate**: Notify team of rotation status

### Security

1. **Secure Storage**: Keep SPKI hashes in secure location
2. **Access Control**: Limit who can modify pin configuration
3. **Audit Trail**: Track all configuration changes
4. **Regular Reviews**: Review rotation procedures periodically

---

## Troubleshooting

### Common Issues

#### Issue: App Rejects New Certificate

**Symptoms**: SSLPeerUnverifiedException after rotation

**Possible Causes**:
- SPKI hash incorrect
- New pin not added to configuration
- App update not deployed

**Resolution**:
1. Verify SPKI hash is correct
2. Check configuration files for new pin
3. Verify app update was deployed
4. Check pin state in rotation manager

#### Issue: Users Can't Connect After Old Pin Removal

**Symptoms**: Connection failures after Phase 3

**Possible Causes**:
- Old pin removed too early
- Not all users updated app
- Validation period too short

**Resolution**:
1. Re-add old pin immediately
2. Extend grace period
3. Monitor app update propagation
4. Wait longer before removing old pin

#### Issue: Configuration Not Persisting

**Symptoms**: Pin configurations reset on app restart

**Possible Causes**:
- EncryptedSharedPreferences initialization failed
- Context not passed to rotation methods
- Storage permissions issue

**Resolution**:
1. Check EncryptedSharedPreferences initialization
2. Verify context is passed correctly
3. Check secure storage permissions
4. Review rotation manager initialization

---

## Appendix

### Quick Reference: Rotation Commands

```bash
# Generate new SPKI hash
python scripts/generate_spki_hash.py --host api.byosync.com

# Generate hash with rotation instructions
python scripts/rotate_certificate_pin.py --host api.byosync.com --old-hash OLD_HASH

# Validate rotation configuration
python scripts/validate_pin_rotation.py
```

### Configuration File Locations

- **Programmatic Pinning**: `app/src/main/java/com/example/byosync_merchant/common/utils/CertificatePinningConfig.kt`
- **Declarative Pinning**: `app/src/main/res/xml/network_security_config.xml`
- **Rotation Manager**: `app/src/main/java/com/example/byosync_merchant/common/utils/CertificatePinRotationManager.kt`

### Contact Information

- **Security Team**: [Contact Info]
- **DevOps Team**: [Contact Info]
- **On-Call**: [Contact Info]

---

**SOP Version**: 1.0  
**Effective Date**: [Current Date]  
**Review Date**: [Next Review Date]


