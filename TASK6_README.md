# Task 6: Certificate Pin Rotation System

## Overview

**Task Goal**: Create a method for rotating certificate pins in the ByoSync payment app. This includes updating the SPKI hash and deploying a new pinning set to ensure backward compatibility. The system provides a mechanism to gracefully add or remove pins during each certificate rotation cycle.

## Implementation Status

✅ **Task 6 Complete**

## What Was Implemented

### 1. Certificate Pin Rotation Manager

**Location**: `app/src/main/java/com/example/byosync_merchant/common/utils/CertificatePinRotationManager.kt`

**Purpose**: Manages the complete lifecycle of certificate pins during rotation cycles.

**Features**:
- **Pin Lifecycle Management**: ACTIVE → DEPRECATED → REMOVED states
- **Backward Compatibility**: Supports multiple active pins simultaneously
- **Secure Storage**: Uses EncryptedSharedPreferences for persistent pin configuration
- **Graceful Transitions**: Zero-downtime rotation with validation periods
- **Monitoring**: Rotation status tracking and validation

**Key Methods**:
- `addNewPin()` - Add new certificate pin before rotation
- `deprecatePin()` - Mark old pin as deprecated (still accepted)
- `removePin()` - Remove old pin after grace period
- `startRotationCycle()` - Convenience method for complete rotation
- `getActivePins()` - Get all currently active pins
- `createPinnerWithRotation()` - Create CertificatePinner with active pins

### 2. Pin Rotation Configuration Storage

**Location**: `app/src/main/java/com/example/byosync_merchant/common/utils/PinRotationConfig.kt`

**Purpose**: Securely stores pin rotation state using EncryptedSharedPreferences.

**Features**:
- Encrypted storage for pin configurations
- Persistent across app restarts
- Secure key management via Android Keystore
- JSON serialization of pin configurations

**Methods**:
- `savePinConfigurations()` - Save pin configs to secure storage
- `loadPinConfigurations()` - Load pin configs from secure storage
- `clearPinConfigurations()` - Clear stored configs (for testing)

### 3. Updated Certificate Pinning Config

**Location**: `app/src/main/java/com/example/byosync_merchant/common/utils/CertificatePinningConfig.kt`

**Changes**:
- Integrated with `CertificatePinRotationManager`
- `createProductionPinner()` now supports rotation manager
- Falls back to static configuration if no dynamic pins
- Backward compatible with existing static pin configuration

### 4. Updated Network Module

**Location**: `app/src/main/java/com/example/byosync_merchant/common/NetworkModule.kt`

**Changes**:
- Initializes `CertificatePinRotationManager` on app startup
- Loads stored pin configurations from secure storage
- Uses rotation-aware pinner creation

### 5. Certificate Pin Rotation Scripts

**Location**: `scripts/rotate_certificate_pin.py`

**Purpose**: Assists with certificate pin rotation by:
- Generating SPKI hash from new certificate
- Providing step-by-step rotation instructions
- Validating rotation configuration

**Usage**:
```bash
# Generate hash from certificate file
python scripts/rotate_certificate_pin.py --new-cert server_new.crt --old-hash OLD_HASH

# Generate hash from server
python scripts/rotate_certificate_pin.py --host api.byosync.com --old-hash OLD_HASH
```

**Location**: `scripts/validate_pin_rotation.py`

**Purpose**: Validates that pin rotation configuration is correct:
- Checks for multiple pins (rotation support)
- Validates no duplicate pins
- Ensures backward compatibility

### 6. Updated Network Security Config

**Location**: `app/src/main/res/xml/network_security_config.xml`

**Changes**:
- Enhanced documentation for certificate rotation
- Clear instructions on rotation strategy
- Multiple pin support for backward compatibility

## How Certificate Pin Rotation Works

### Rotation Strategy: Three-Phase Approach

The rotation system uses a three-phase approach to ensure zero downtime and backward compatibility:

#### **Phase 1: Add New Pin (Before Certificate Deployment)**

**Timeline**: 7-14 days before certificate expiration

**Steps**:
1. Generate SPKI hash for new certificate
2. Add new pin to configuration (alongside existing pin)
3. Deploy app update with both pins active
4. Wait for app update propagation (7-14 days)

**Result**: Both old and new certificates are accepted

#### **Phase 2: Validate New Pin (After Certificate Deployment)**

**Timeline**: Immediately after certificate deployment

**Steps**:
1. Deploy new certificate to server
2. Verify app connects successfully with new certificate
3. Monitor error logs for pinning failures
4. Wait validation period (7-14 days)

**Result**: New certificate is validated, old certificate still accepted

#### **Phase 3: Remove Old Pin (After Validation Period)**

**Timeline**: 30+ days after certificate deployment

**Steps**:
1. Update configuration to remove old pin
2. Keep new pin as primary
3. Deploy app update (old pin removed)
4. Wait grace period before next rotation

**Result**: Only new certificate is accepted, rotation complete

### Pin Lifecycle States

```
ACTIVE ──┐
         │ (addNewPin)
         ├──> Both pins active (during transition)
         │
DEPRECATED ──┐
             │ (deprecatePin)
             ├──> Old pin deprecated, still accepted
             │
REMOVED ────┘
             │ (removePin)
             └──> Old pin removed, only new pin active
```

### Backward Compatibility

The rotation system ensures backward compatibility by:

1. **Multiple Active Pins**: Both old and new pins are active during transition
2. **Gradual Migration**: Old pins remain active until all users update
3. **Grace Period**: 30-day grace period before pin removal
4. **Rollback Support**: Old pin can be reactivated if issues occur

## Usage Guide

### Preparing for Certificate Rotation

#### Step 1: Generate New Certificate SPKI Hash

```bash
# Option 1: From certificate file
python scripts/generate_spki_hash.py server_new.crt

# Option 2: From live server
python scripts/generate_spki_hash.py --host api.byosync.com

# Option 3: Using rotation script (includes instructions)
python scripts/rotate_certificate_pin.py --host api.byosync.com --old-hash OLD_HASH
```

#### Step 2: Update Configuration Files

**A. Update CertificatePinningConfig.kt**

```kotlin
// Keep primary hash as current
private const val PRODUCTION_SPKI_HASH_1 = "current_hash"

// Add new hash as backup
private const val PRODUCTION_SPKI_HASH_2 = "new_hash"
```

**B. Update network_security_config.xml**

```xml
<pin-set expiration="2025-12-31">
    <!-- Current certificate -->
    <pin digest="SHA-256">current_hash</pin>
    
    <!-- New certificate (added for rotation) -->
    <pin digest="SHA-256">new_hash</pin>
</pin-set>
```

#### Step 3: Deploy App Update

- Both pins will be active
- App accepts both old and new certificates
- No user disruption

#### Step 4: Deploy New Certificate

- Deploy new certificate to server
- Both old and new certificates work
- Monitor for pinning failures

#### Step 5: Validate and Complete Rotation

After validation period (7-14 days):

**Update CertificatePinningConfig.kt**:
```kotlin
// Move new hash to primary position
private const val PRODUCTION_SPKI_HASH_1 = "new_hash"

// Keep backup for next rotation or remove
private const val PRODUCTION_SPKI_HASH_2 = "backup_for_next_rotation"
```

**Update network_security_config.xml**:
```xml
<pin-set expiration="2025-12-31">
    <!-- New certificate (now primary) -->
    <pin digest="SHA-256">new_hash</pin>
    
    <!-- Backup for future rotation -->
    <pin digest="SHA-256">backup_for_next_rotation</pin>
</pin-set>
```

### Programmatic Rotation (Optional)

For dynamic rotation without app update, use the rotation manager:

```kotlin
// Initialize rotation manager (done automatically in NetworkModule)
CertificatePinRotationManager.initialize(context)

// Phase 1: Add new pin
CertificatePinRotationManager.addNewPin(newHash, context = context)

// Phase 2: Deprecate old pin (after validation)
CertificatePinRotationManager.deprecatePin(oldHash, gracePeriodDays = 30, context = context)

// Phase 3: Remove old pin (after grace period)
CertificatePinRotationManager.removePin(oldHash, context = context)

// Or use convenience method
CertificatePinRotationManager.startRotationCycle(newHash, oldHash, context = context)
```

**Note**: Programmatic rotation requires remote configuration or app update to persist changes.

## Rotation Timeline Example

### Standard Rotation Timeline

```
Day 0:  Generate new certificate SPKI hash
Day 0:  Update app configuration (add new pin)
Day 0:  Deploy app update
Day 7:  App update propagation complete (~80% users)
Day 14: Deploy new certificate to server
Day 14: Validate new certificate works
Day 21: Monitor for issues (validation period)
Day 45: Remove old pin (after 30-day grace period)
Day 45: Deploy app update (old pin removed)
Day 60: Rotation complete
```

### Emergency Rotation Timeline

```
Day 0:  Certificate compromised or expired
Day 0:  Generate new certificate SPKI hash
Day 0:  Emergency app update (if new pin not already added)
Day 0:  Deploy new certificate immediately
Day 1:  Monitor for pinning failures
Day 14: Remove old pin after validation
```

## Validation and Testing

### Pre-Rotation Validation

```bash
# Validate rotation configuration
python scripts/validate_pin_rotation.py

# Expected output:
# ✅ Found 2 unique pin(s) - rotation supported
# ✅ No duplicates found
```

### Testing Rotation

1. **Test with Mock Certificate**:
   - Generate test certificate and hash
   - Add to configuration
   - Verify both pins work

2. **Test Pin Removal**:
   - Remove old pin
   - Verify only new pin is accepted
   - Test rollback by re-adding old pin

3. **Test Error Handling**:
   - Verify graceful failure if pin misconfigured
   - Test fail-secure behavior

## Files Created/Modified

### Created Files

1. **`app/src/main/java/com/example/byosync_merchant/common/utils/CertificatePinRotationManager.kt`**
   - Complete pin rotation lifecycle management
   - ~400 lines of rotation logic

2. **`app/src/main/java/com/example/byosync_merchant/common/utils/PinRotationConfig.kt`**
   - Secure storage for pin configurations
   - ~80 lines

3. **`scripts/rotate_certificate_pin.py`**
   - Rotation assistance script
   - Generates hash and provides instructions

4. **`scripts/validate_pin_rotation.py`**
   - Rotation configuration validator

5. **`TASK6_README.md`**
   - This documentation file

### Modified Files

1. **`app/src/main/java/com/example/byosync_merchant/common/utils/CertificatePinningConfig.kt`**
   - Integrated rotation manager support
   - Added `useRotationManager` parameter

2. **`app/src/main/java/com/example/byosync_merchant/common/NetworkModule.kt`**
   - Initialize rotation manager on startup
   - Load stored pin configurations

3. **`app/src/main/res/xml/network_security_config.xml`**
   - Enhanced rotation documentation
   - Clear rotation strategy instructions

## Security Considerations

### Secure Storage

- Pin configurations stored in EncryptedSharedPreferences
- Uses Android Keystore for key management
- AES256_GCM encryption for data
- AES256_SIV encryption for keys

### Rotation Security

- **Backward Compatibility**: Old pins remain active during transition
- **Fail-Secure**: App fails if no valid pins configured
- **Validation Period**: 7-14 days to ensure new certificate works
- **Grace Period**: 30 days before removing old pin

### Best Practices

1. **Always maintain backup pin**: Keep at least 2 pins for rotation
2. **Validate before removing**: Test new certificate thoroughly
3. **Monitor during rotation**: Watch for pinning failures
4. **Plan ahead**: Start rotation 30-60 days before expiration
5. **Document rotation**: Keep records of rotation dates and hashes

## Integration with Previous Tasks

### Task 1 (SPKI Hash Generation)
- Uses `generate_spki_hash.py` for hash generation
- Rotation script uses same generation logic

### Task 2 (Certificate Pinning)
- Rotation manager integrates with existing pinning
- Backward compatible with static configuration

### Task 3 (Error Handling)
- Rotation errors handled gracefully
- User-friendly error messages maintained

### Task 4 (Testing)
- Rotation can be tested with existing test infrastructure
- CertificatePinningFailureTest validates pinning behavior

### Task 5 (CI/CD)
- CI/CD pipeline can validate rotation configuration
- Automated checks for multiple pins

## Troubleshooting

### Rotation Issues

**Problem**: Users can't connect after pin rotation

**Solution**:
1. Verify both old and new pins are active
2. Check that new certificate is deployed
3. Verify SPKI hash is correct
4. Rollback by keeping old pin active

**Problem**: Old pin won't remove

**Solution**:
1. Check pin state in rotation manager
2. Verify grace period has passed
3. Manually remove if necessary

**Problem**: Pin configuration not persisting

**Solution**:
1. Check EncryptedSharedPreferences access
2. Verify context is passed to rotation methods
3. Check secure storage permissions

## Monitoring and Metrics

### Rotation Status

```kotlin
// Get current rotation status
val status = CertificatePinRotationManager.getRotationStatus()

// Check if rotation is complete
val isComplete = CertificatePinRotationManager.isRotationComplete()
```

### Recommended Metrics

- Number of active pins
- Pin state distribution
- Certificate pinning failure rate
- Rotation completion time
- User impact metrics

## Rollback Procedure

If issues occur during rotation:

1. **Keep Old Pin Active**: Don't remove old pin yet
2. **Revert Certificate**: Deploy old certificate if needed
3. **Monitor Errors**: Track pinning failures
4. **Fix Issues**: Resolve problems before continuing
5. **Restart Rotation**: Begin rotation cycle again

## Best Practices

### Rotation Planning

1. **Start Early**: Begin rotation 30-60 days before expiration
2. **Test Thoroughly**: Validate new certificate in staging
3. **Monitor Closely**: Watch for issues during transition
4. **Document Everything**: Keep records of all rotation steps
5. **Have Backup Plan**: Prepare rollback procedure

### Configuration Management

1. **Version Control**: Track pin changes in git
2. **Security Review**: Review pin changes before deployment
3. **Automated Testing**: Validate rotation in CI/CD
4. **Gradual Rollout**: Use phased deployment if possible

## Summary

Task 6 successfully implements a comprehensive certificate pin rotation system that:

✅ **Manages pin lifecycle** (ACTIVE → DEPRECATED → REMOVED)  
✅ **Ensures backward compatibility** (multiple pins active during transition)  
✅ **Provides graceful transitions** (zero-downtime rotation)  
✅ **Secures pin storage** (EncryptedSharedPreferences)  
✅ **Offers rotation tools** (scripts and utilities)  
✅ **Integrates seamlessly** (with existing pinning infrastructure)  
✅ **Supports monitoring** (rotation status tracking)  

The rotation system allows seamless certificate updates without requiring all users to update immediately, ensuring a smooth transition for all users of the ByoSync payment app.

---

**Task 6 Status**: ✅ **COMPLETE**

**Next Steps**:
1. Generate actual SPKI hashes for current and backup certificates
2. Test rotation in staging environment
3. Document rotation schedule and procedures
4. Set up monitoring for rotation status
5. Plan first certificate rotation cycle


