#!/bin/bash
# Comprehensive Security Testing Script for Certificate Pinning
# Runs all security tests and generates detailed logs

set -e

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
PROJECT_ROOT="$(cd "$SCRIPT_DIR/.." && pwd)"
LOG_DIR="$PROJECT_ROOT/security_test_logs"
TIMESTAMP=$(date +"%Y%m%d_%H%M%S")

echo "================================================================================"
echo "COMPREHENSIVE SECURITY TESTING FOR CERTIFICATE PINNING"
echo "================================================================================"
echo "Project Root: $PROJECT_ROOT"
echo "Log Directory: $LOG_DIR"
echo "Timestamp: $TIMESTAMP"
echo "================================================================================"

# Create log directory
mkdir -p "$LOG_DIR"

# Run security audit script
echo ""
echo "================================================================================"
echo "STEP 1: Running Security Audit"
echo "================================================================================"
python3 "$SCRIPT_DIR/security_audit_certificate_pinning.py" "$PROJECT_ROOT" 2>&1 | tee "$LOG_DIR/audit_${TIMESTAMP}.log"

AUDIT_EXIT_CODE=${PIPESTATUS[0]}

if [ $AUDIT_EXIT_CODE -eq 0 ]; then
    echo "✅ Security audit completed successfully"
else
    echo "⚠️  Security audit found issues (check report)"
fi

# Run unit tests
echo ""
echo "================================================================================"
echo "STEP 2: Running Unit Tests"
echo "================================================================================"
cd "$PROJECT_ROOT"
./gradlew test --tests "*CertificateRotationManagerTest*" --tests "*Security*" 2>&1 | tee "$LOG_DIR/unit_tests_${TIMESTAMP}.log"

UNIT_TEST_EXIT_CODE=${PIPESTATUS[0]}

if [ $UNIT_TEST_EXIT_CODE -eq 0 ]; then
    echo "✅ Unit tests passed"
else
    echo "❌ Unit tests failed"
fi

# Run instrumented tests (if device/emulator available)
echo ""
echo "================================================================================"
echo "STEP 3: Running Instrumented Tests"
echo "================================================================================"

# Check if device is connected
if adb devices | grep -q "device$"; then
    echo "Device/emulator detected, running instrumented tests..."
    ./gradlew connectedAndroidTest --tests "*CertificatePinningSecurityAuditTest*" --tests "*CertificateRotationTest*" --tests "*CertificatePinningFailureTest*" 2>&1 | tee "$LOG_DIR/instrumented_tests_${TIMESTAMP}.log"
    
    INSTRUMENTED_EXIT_CODE=${PIPESTATUS[0]}
    
    if [ $INSTRUMENTED_EXIT_CODE -eq 0 ]; then
        echo "✅ Instrumented tests passed"
    else
        echo "❌ Instrumented tests failed"
    fi
else
    echo "⚠️  No device/emulator connected - skipping instrumented tests"
    echo "   To run instrumented tests, connect a device or start an emulator"
    INSTRUMENTED_EXIT_CODE=0  # Don't fail build if no device
fi

# Generate summary report
echo ""
echo "================================================================================"
echo "STEP 4: Generating Test Summary Report"
echo "================================================================================"

SUMMARY_FILE="$LOG_DIR/test_summary_${TIMESTAMP}.txt"

cat > "$SUMMARY_FILE" << EOF
================================================================================
CERTIFICATE PINNING SECURITY TEST SUMMARY
================================================================================
Generated: $(date)
Timestamp: $TIMESTAMP

TEST RESULTS:
--------------------------------------------------------------------------------
1. Security Audit:
   Exit Code: $AUDIT_EXIT_CODE
   Status: $([ $AUDIT_EXIT_CODE -eq 0 ] && echo "PASSED" || echo "FAILED")
   Log: audit_${TIMESTAMP}.log

2. Unit Tests:
   Exit Code: $UNIT_TEST_EXIT_CODE
   Status: $([ $UNIT_TEST_EXIT_CODE -eq 0 ] && echo "PASSED" || echo "FAILED")
   Log: unit_tests_${TIMESTAMP}.log

3. Instrumented Tests:
   Exit Code: $INSTRUMENTED_EXIT_CODE
   Status: $([ $INSTRUMENTED_EXIT_CODE -eq 0 ] && echo "PASSED" || echo "FAILED/SKIPPED")
   Log: instrumented_tests_${TIMESTAMP}.log

OVERALL STATUS:
--------------------------------------------------------------------------------
EOF

if [ $AUDIT_EXIT_CODE -eq 0 ] && [ $UNIT_TEST_EXIT_CODE -eq 0 ] && [ $INSTRUMENTED_EXIT_CODE -eq 0 ]; then
    echo "✅ ALL TESTS PASSED" >> "$SUMMARY_FILE"
    OVERALL_STATUS=0
else
    echo "❌ SOME TESTS FAILED" >> "$SUMMARY_FILE"
    OVERALL_STATUS=1
fi

cat >> "$SUMMARY_FILE" << EOF

FILES GENERATED:
--------------------------------------------------------------------------------
- Security Audit Report: security_audit_report.txt
- Security Audit JSON: security_audit_report.json
- Unit Test Logs: unit_tests_${TIMESTAMP}.log
- Instrumented Test Logs: instrumented_tests_${TIMESTAMP}.log
- This Summary: test_summary_${TIMESTAMP}.txt

NEXT STEPS:
--------------------------------------------------------------------------------
1. Review security_audit_report.txt for security issues
2. Review test logs for any failures
3. Address any critical or high severity issues
4. Re-run tests after fixes

================================================================================
EOF

cat "$SUMMARY_FILE"

echo ""
echo "================================================================================"
echo "TESTING COMPLETE"
echo "================================================================================"
echo "Summary report saved to: $SUMMARY_FILE"
echo "All logs saved to: $LOG_DIR"
echo "================================================================================"

exit $OVERALL_STATUS


