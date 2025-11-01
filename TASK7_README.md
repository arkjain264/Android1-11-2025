# Task 7: Automated Certificate Rotation with Validation and Failover

## Overview

**Task Goal**: Create a script that automates certificate rotation and ensures that the app correctly handles the transition from an old certificate to a new one with no downtime. The implementation ensures both certificate validation and proper pinning failover.

## Implementation Status

✅ **Task 7 Complete**

## What Was Implemented

### 1. Automated Certificate Rotation Script

**Location**: `scripts/automate_certificate_rotation.py` 

**Purpose**: Comprehensive automation script that guides and validates the complete certificate rotation process.

**Features**:
- **Hash Generation**: Automatically generates SPKI hashes from certificate files or live servers
- **Hash Validation**: Validates SPKI hash format and ensures old/new hashes are different
- **Rotation Plan Generation**: Creates detailed 4-phase rotation plan with timelines
- **Code Snippets Generation**: Provides ready-to-use code snippets for each rotation phase
- **Validation Checklist**: Generates comprehensive checklist for validating each phase
- **Failover Test Scenarios**: Documents 6 critical test scenarios for validation
- **Rotation Report**: Generates complete rotation report with all details

**Key Capabilities**:
- Validates SPKI hashes before rotation
- Generates step-by-step rotation plan
- Provides code snippets for Kotlin/XML updates
- Creates validation checklists for each phase
- Documents failover test scenarios
- Saves rotation log and report for audit trail

**Usage**:
```bash
# Generate hashes from certificate files
python scripts/automate_certificate_rotation.py \
    --old-cert old_cert.pem \
    --new-cert new_cert.pem

# Generate hashes from server hostnames
python scripts/automate_certificate_rotation.py \
    --old-host api-old.byosync.com \
    --new-host api-new.byosync.com

# Use existing hashes
python scripts/automate_certificate_rotation.py \
    --old-hash OLD_HASH \
    --new-hash NEW_HASH
```

**Output Files**:
- `certificate_rotation_log.json`: JSON log of rotation process
- `certificate_rotation_report.txt`: Comprehensive text report with all details

### 2. Instrumented Tests for Certificate Rotation

**Location**: `app/src/androidTest/java/com/example/byosync_merchant/CertificateRotationTest.kt`

**Purpose**: Comprehensive Android instrumented tests that validate certificate rotation with zero downtime and proper failover.

**Test Scenarios**:

#### Scenario 1: Both Certificates Active (Phase 1-2)
- **Test**: `testBothCertificatesActive_DuringRotation()`
- **Purpose**: Verifies that during rotation, both old and new certificates work simultaneously
- **Validation**: 
  - Old certificate connects successfully ✅
  - New certificate connects successfully ✅
  - No SSLPeerUnverifiedException thrown
  - Both pins accepted by CertificatePinner

#### Scenario 2: Old Certificate Only (Phase 1)
- **Test**: `testOldCertificateOnly_Phase1()`
- **Purpose**: Verifies old certificate works before new certificate is deployed
- **Validation**: Connection succeeds with old certificate

#### Scenario 3: New Certificate Only (After Phase 2)
- **Test**: `testNewCertificateOnly_AfterPhase2()`
- **Purpose**: Verifies new certificate works after deployment
- **Validation**: Connection succeeds with new certificate

#### Scenario 4: Invalid Certificate Rejected
- **Test**: `testInvalidCertificateRejected()`
- **Purpose**: Verifies that certificates not in the pin set are properly rejected
- **Validation**: 
  - Invalid certificate rejected ❌
  - SSLPeerUnverifiedException thrown
  - Error handler detects pinning failure

#### Scenario 5: Failover to New Certificate (After Phase 4)
- **Test**: `testFailover_OldRejectedNewAccepted()`
- **Purpose**: Verifies that after old pin removal, old certificate fails and new certificate works
- **Validation**:
  - Old certificate rejected ❌
  - New certificate accepted ✅
  - Failover works correctly

#### Scenario 6: Zero Downtime Transition
- **Test**: `testZeroDowntimeTransition()`
- **Purpose**: Verifies seamless transition from old to new certificate without downtime
- **Validation**:
  - Connection with old certificate succeeds
  - Connection with new certificate succeeds
  - No connection errors during transition
  - Seamless certificate switch

#### Scenario 7: Certificate Validation
- **Test**: `testCertificateValidation()`
- **Purpose**: Verifies that certificate validation (beyond just pinning) works correctly
- **Validation**:
  - Certificate chain is valid
  - Handshake certificates are validated
  - Connection succeeds with proper validation

**Testing Features**:
- Uses MockWebServer for controlled testing environment
- Creates test certificates (old, new, invalid) for rotation scenarios
- Validates SPKI hash calculation for certificates
- Tests TLS 1.3 enforcement
- Verifies CertificatePinner configuration
- Validates error handling and user messages

### 3. Unit Tests for Rotation Manager

**Location**: `app/src/test/java/com/example/byosync_merchant/CertificateRotationManagerTest.kt`

**Purpose**: Unit tests for `CertificatePinRotationManager` failover scenarios and lifecycle management.

**Test Coverage**:

1. **Pin Addition (Phase 1)**
   - `testAddNewPin_Phase1()`: Verifies new pin can be added alongside old pin
   - Both pins remain active simultaneously

2. **Pin Deprecation (Phase 3)**
   - `testDeprecatePin_Phase3()`: Verifies old pin can be deprecated while remaining active
   - Deprecated pins still accepted during grace period

3. **Pin Removal (Phase 4)**
   - `testRemovePin_Phase4()`: Verifies old pin can be removed after grace period
   - Only new pin remains active

4. **Failover Testing**
   - `testFailover_OldRejectedNewWorks()`: Verifies failover works correctly
   - Old pin removed, only new pin accepted

5. **Complete Rotation Cycle**
   - `testCompleteRotationCycle()`: Tests full rotation: add → deprecate → remove
   - Verifies rotation complete detection

6. **Multiple Pins Simultaneously**
   - `testMultiplePinsSimultaneously()`: Verifies multiple pins work during transition
   - CertificatePinner accepts multiple active pins

7. **Invalid Pin Rejection**
   - `testInvalidPinRejected()`: Verifies pins not in active set are excluded

8. **Duplicate Pin Prevention**
   - `testDuplicatePinNotAdded()`: Verifies duplicate pins are not added

9. **Status Tracking**
   - `testRotationStatusTracking()`: Verifies rotation status correctly tracks pin states
   - `testRotationCompleteDetection()`: Verifies rotation complete detection logic

## Zero Downtime Guarantee

The implementation ensures zero downtime during certificate rotation through:

1. **Phased Approach**: 4-phase rotation process with validation at each step
2. **Dual Pin Support**: Both old and new pins active simultaneously during transition
3. **Graceful Failover**: Old pin remains active during grace period even after deprecation
4. **Backward Compatibility**: App accepts both certificates during transition period
5. **Seamless Validation**: Certificate validation works for both old and new certificates
6. **Automatic Testing**: Comprehensive tests validate zero downtime scenarios

## Certificate Validation & Pinning Failover

### Certificate Validation

The implementation ensures proper certificate validation through:

1. **TLS 1.3 Enforcement**: Only TLS 1.3 connections allowed (programmatic enforcement)
2. **SPKI Hash Validation**: Server certificate SPKI hash must match pinned hash
3. **Certificate Chain Validation**: Full certificate chain validated by Android
4. **Handshake Validation**: SSL/TLS handshake validated for both certificates

### Pinning Failover

The implementation ensures proper pinning failover through:

1. **Multiple Active Pins**: CertificatePinner accepts multiple SPKI hashes simultaneously
2. **State Management**: Pin states (ACTIVE, DEPRECATED, REMOVED) tracked correctly
3. **Grace Period**: Deprecated pins remain active during grace period (30 days)
4. **Automatic Exclusion**: Removed pins automatically excluded from CertificatePinner
5. **Error Handling**: Invalid certificates properly rejected with user-friendly messages

## Rotation Process

### Phase 1: Add New Pin (Pre-Deployment)
- **Duration**: 7-14 days (app update propagation)
- **Actions**:
  1. Update `CertificatePinningConfig.kt` with new hash in `PRODUCTION_SPKI_HASH_2`
  2. Update `network_security_config.xml` with new pin
  3. Deploy app update (both pins active)
  4. Wait for app update propagation

- **Validation**:
  - ✅ App connects with old certificate
  - ✅ Both pins active in rotation manager
  - ✅ No certificate pinning errors

### Phase 2: Deploy New Certificate & Validate
- **Duration**: 7-14 days (validation period)
- **Actions**:
  1. Deploy new certificate to server
  2. Verify server serves new certificate
  3. Verify app connects with new certificate
  4. Monitor error logs
  5. Wait validation period

- **Validation**:
  - ✅ App connects with new certificate
  - ✅ Both old and new pins accepted
  - ✅ No certificate pinning failures
  - ✅ Zero downtime during certificate switch

### Phase 3: Deprecate Old Pin
- **Duration**: 30 days (grace period)
- **Actions**:
  1. Use `CertificatePinRotationManager.deprecatePin()` in app
  2. Old pin marked as deprecated but still accepted
  3. Monitor for connection issues
  4. Both certificates still work

- **Validation**:
  - ✅ App connects with old certificate
  - ✅ App connects with new certificate
  - ✅ No connection failures
  - ✅ Grace period active

### Phase 4: Remove Old Pin
- **Duration**: Final deployment
- **Actions**:
  1. Remove old pin via `CertificatePinRotationManager.removePin()`
  2. Update `CertificatePinningConfig.kt`: Move new hash to `PRODUCTION_SPKI_HASH_1`
  3. Update `network_security_config.xml`: Remove old pin
  4. Deploy final app update (new pin only)

- **Validation**:
  - ✅ App connects only with new certificate
  - ✅ App rejects old certificate (failover works)
  - ✅ Certificate validation working correctly
  - ✅ Rotation complete

## Files Created/Modified

### Created Files

1. **`scripts/automate_certificate_rotation.py`** (NEW)
   - Comprehensive automation script for certificate rotation
   - Hash generation, validation, and rotation planning
   - Code snippets, checklists, and test scenarios
   - Rotation report generation

2. **`app/src/androidTest/java/com/example/byosync_merchant/CertificateRotationTest.kt`** (NEW)
   - Instrumented tests for certificate rotation
   - 7 test scenarios covering all rotation phases
   - Zero downtime validation
   - Failover testing

3. **`app/src/test/java/com/example/byosync_merchant/CertificateRotationManagerTest.kt`** (NEW)
   - Unit tests for rotation manager
   - Failover scenario testing
   - Pin lifecycle management testing
   - 9 test cases covering all scenarios

4. **`TASK7_README.md`** (NEW)
   - Comprehensive documentation for Task 7
   - Implementation details, usage instructions, and validation

### Output Files (Generated)

1. **`certificate_rotation_log.json`**: JSON log of rotation process
2. **`certificate_rotation_report.txt`**: Comprehensive text report

## Usage Instructions

### Running the Automation Script

```bash
# Basic usage: Generate hashes from certificate files
python scripts/automate_certificate_rotation.py \
    --old-cert old_cert.pem \
    --new-cert new_cert.pem

# Generate hashes from server hostnames
python scripts/automate_certificate_rotation.py \
    --old-host api-old.byosync.com \
    --new-host api-new.byosync.com

# Use existing hashes
python scripts/automate_certificate_rotation.py \
    --old-hash OLD_HASH \
    --new-hash NEW_HASH \
    --host api.byosync.com
```

### Running Tests

#### Instrumented Tests (Android)
```bash
# Run all certificate rotation tests
./gradlew connectedAndroidTest --tests "*CertificateRotationTest*"

# Run specific test
./gradlew connectedAndroidTest --tests "*CertificateRotationTest.testZeroDowntimeTransition"
```

#### Unit Tests
```bash
# Run all rotation manager unit tests
./gradlew test --tests "*CertificateRotationManagerTest*"

# Run specific test
./gradlew test --tests "*CertificateRotationManagerTest.testCompleteRotationCycle"
```

## Validation & Testing

### Automated Validation

The automation script validates:
- ✅ SPKI hash format and length
- ✅ Old and new hashes are different
- ✅ Rotation plan completeness
- ✅ Code snippets correctness

### Test Coverage

**Instrumented Tests** (7 scenarios):
- Both certificates active during rotation
- Old certificate only (Phase 1)
- New certificate only (Phase 2)
- Invalid certificate rejected
- Failover (old rejected, new accepted)
- Zero downtime transition
- Certificate validation

**Unit Tests** (9 scenarios):
- Pin addition (Phase 1)
- Pin deprecation (Phase 3)
- Pin removal (Phase 4)
- Complete rotation cycle
- Multiple pins simultaneously
- Invalid pin rejected
- Duplicate pin prevention
- Rotation status tracking
- Rotation complete detection

### Manual Validation Checklist

Use the validation checklist generated by the automation script:
- Phase 1: Hash configuration, app deployment, connection with old certificate
- Phase 2: New certificate deployment, connection with new certificate, error monitoring
- Phase 3: Pin deprecation, connection with both certificates, grace period
- Phase 4: Pin removal, connection only with new certificate, failover validation

## Security Features

1. **Zero Downtime**: App continues functioning during entire rotation process
2. **Backward Compatibility**: Old certificate works during transition period
3. **Forward Compatibility**: New certificate works immediately after deployment
4. **Security Maintained**: Invalid certificates properly rejected
5. **Failover Protection**: Old certificate rejected after Phase 4, preventing security issues
6. **Certificate Validation**: Full certificate chain validation maintained
7. **Error Handling**: User-friendly error messages for certificate failures

## Important Notes

⚠️ **Never remove old pin before new pin is validated**
⚠️ **Monitor error logs during each rotation phase**
⚠️ **Test failover scenarios before production deployment**
✅ **Maintain zero downtime during rotation**
✅ **Ensure backward compatibility during transition**
✅ **Keep backup hash for seamless future rotations**

## Dependencies

- Python 3.9+ (for automation script)
- `cryptography` Python package (for hash generation)
- `okhttp3` (for certificate pinning)
- `okhttp3-tls` (for test certificates)
- `mockwebserver` (for testing)
- AndroidX Test libraries (for instrumented tests)

## Troubleshooting

### Automation Script Issues

**Issue**: "Python not found"
- **Solution**: Ensure Python 3.9+ is installed and in PATH

**Issue**: "Module 'cryptography' not found"
- **Solution**: Install cryptography: `pip install cryptography`

**Issue**: "Hash validation failed"
- **Solution**: Verify certificate files are valid PEM/DER format, or hostname is correct

### Test Failures

**Issue**: "SSLPeerUnverifiedException not thrown"
- **Solution**: Verify certificate hash mismatch in test configuration

**Issue**: "Connection timeout"
- **Solution**: Increase timeout in test configuration, check MockWebServer setup

**Issue**: "Pin not added"
- **Solution**: Verify hash format (must be 43+ characters, base64-encoded)

## Next Steps

1. Review the rotation plan generated by the automation script
2. Follow Phase 1 steps to add new pin to app configuration
3. Run validation tests to ensure zero downtime
4. Deploy following the phased approach (Phase 1 → 2 → 3 → 4)
5. Monitor error logs during each phase
6. Complete rotation after validation period

## Related Documentation

- `TASK6_README.md`: Certificate pin rotation system documentation
- `CERTIFICATE_ROTATION_SOP.md`: Standard Operating Procedure for rotation
- `scripts/rotate_certificate_pin.py`: Manual rotation assistance script
- `scripts/README_CERTIFICATE_PINNING.md`: SPKI hash generation guide

---

**Task 7 Complete** ✅

All requirements met:
- ✅ Automated certificate rotation script created
- ✅ Zero downtime transition validated
- ✅ Certificate validation working correctly
- ✅ Pinning failover implemented and tested
- ✅ Comprehensive test coverage (instrumented + unit tests)
- ✅ Documentation and usage instructions provided


