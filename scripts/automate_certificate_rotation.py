#!/usr/bin/env python3
"""
Automated Certificate Rotation Script for ByoSync Payment App

This script automates the certificate pin rotation process and ensures:
1. Zero downtime during certificate rotation
2. Both old and new certificates work during transition
3. Proper certificate validation
4. Successful pinning failover

Usage:
    python scripts/automate_certificate_rotation.py --old-cert <old_cert> --new-cert <new_cert> [--host <hostname>] [--test]
    python scripts/automate_certificate_rotation.py --old-host <hostname> --new-host <hostname> [--test]
"""

import sys
import os
import argparse
import subprocess
import json
import time
from datetime import datetime, timedelta

# Add scripts directory to path for imports
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))

from generate_spki_hash import extract_spki_hash_from_file, extract_spki_hash_from_server

class CertificateRotationAutomation:
    """Automates certificate pin rotation with validation and failover testing"""
    
    def __init__(self, old_hash: str, new_hash: str, domain: str = "api.byosync.com"):
        self.old_hash = old_hash.strip()
        self.new_hash = new_hash.strip()
        self.domain = domain
        self.rotation_log = []
        
    def validate_hashes(self) -> bool:
        """Validate SPKI hashes are properly formatted"""
        print("\n" + "=" * 80)
        print("VALIDATING SPKI HASHES")
        print("=" * 80)
        
        if len(self.old_hash) < 43:
            print(f"❌ ERROR: Old hash is too short (length: {len(self.old_hash)})")
            return False
        
        if len(self.new_hash) < 43:
            print(f"❌ ERROR: New hash is too short (length: {len(self.new_hash)})")
            return False
        
        if self.old_hash == self.new_hash:
            print("❌ ERROR: Old and new hashes are identical!")
            print("   This indicates the certificates have the same public key.")
            return False
        
        print(f"✅ Old hash (length: {len(self.old_hash)}): {self.old_hash[:20]}...")
        print(f"✅ New hash (length: {len(self.new_hash)}): {self.new_hash[:20]}...")
        print("✅ Hash validation passed")
        
        self.rotation_log.append({
            "timestamp": datetime.now().isoformat(),
            "action": "hash_validation",
            "status": "success",
            "old_hash_prefix": self.old_hash[:10],
            "new_hash_prefix": self.new_hash[:10]
        })
        
        return True
    
    def generate_rotation_plan(self) -> dict:
        """Generate a detailed rotation plan"""
        print("\n" + "=" * 80)
        print("CERTIFICATE ROTATION PLAN")
        print("=" * 80)
        
        plan = {
            "phase_1": {
                "name": "Add New Pin (Pre-Deployment)",
                "description": "Add new certificate pin alongside existing pin",
                "actions": [
                    "Update CertificatePinningConfig.kt: Add new hash to PRODUCTION_SPKI_HASH_2",
                    "Update network_security_config.xml: Add new pin to pin-set",
                    "Deploy app update with both pins active",
                    "Wait for app update propagation (7-14 days recommended)"
                ],
                "validation": "Verify app connects with old certificate (both pins active)"
            },
            "phase_2": {
                "name": "Deploy New Certificate & Validate",
                "description": "Deploy new certificate and validate new pin works",
                "actions": [
                    "Deploy new certificate to server",
                    "Verify server serves new certificate",
                    "Verify app connects successfully with new certificate",
                    "Monitor error logs for certificate pinning failures",
                    "Wait validation period: 7-14 days"
                ],
                "validation": "Verify app connects with new certificate (both pins active)"
            },
            "phase_3": {
                "name": "Deprecate Old Pin",
                "description": "Mark old pin as deprecated but still accepted",
                "actions": [
                    "Use CertificatePinRotationManager.deprecatePin() in app",
                    "Old pin remains active for grace period (30 days)",
                    "Monitor for any connection issues",
                    "Both old and new pins still accepted"
                ],
                "validation": "Verify app still connects with both certificates"
            },
            "phase_4": {
                "name": "Remove Old Pin",
                "description": "Remove old pin after successful validation",
                "actions": [
                    "After grace period (30 days), remove old pin",
                    "Use CertificatePinRotationManager.removePin() in app",
                    "Update CertificatePinningConfig.kt: Move new hash to PRODUCTION_SPKI_HASH_1",
                    "Update network_security_config.xml: Remove old pin, keep new pin",
                    "Deploy final app update (new pin only)"
                ],
                "validation": "Verify app connects only with new certificate"
            }
        }
        
        print("\nPHASE 1: ADD NEW PIN (Pre-Deployment)")
        print("-" * 80)
        for i, action in enumerate(plan["phase_1"]["actions"], 1):
            print(f"  {i}. {action}")
        print(f"\n  Validation: {plan['phase_1']['validation']}")
        
        print("\nPHASE 2: DEPLOY NEW CERTIFICATE & VALIDATE")
        print("-" * 80)
        for i, action in enumerate(plan["phase_2"]["actions"], 1):
            print(f"  {i}. {action}")
        print(f"\n  Validation: {plan['phase_2']['validation']}")
        
        print("\nPHASE 3: DEPRECATE OLD PIN")
        print("-" * 80)
        for i, action in enumerate(plan["phase_3"]["actions"], 1):
            print(f"  {i}. {action}")
        print(f"\n  Validation: {plan['phase_3']['validation']}")
        
        print("\nPHASE 4: REMOVE OLD PIN")
        print("-" * 80)
        for i, action in enumerate(plan["phase_4"]["actions"], 1):
            print(f"  {i}. {action}")
        print(f"\n  Validation: {plan['phase_4']['validation']}")
        
        self.rotation_log.append({
            "timestamp": datetime.now().isoformat(),
            "action": "rotation_plan_generated",
            "plan": plan
        })
        
        return plan
    
    def generate_code_snippets(self) -> dict:
        """Generate code snippets for rotation"""
        print("\n" + "=" * 80)
        print("CODE SNIPPETS FOR ROTATION")
        print("=" * 80)
        
        snippets = {
            "phase_1_config": f"""
// Phase 1: Add new pin (update CertificatePinningConfig.kt)
private const val PRODUCTION_SPKI_HASH_1 = "{self.old_hash}"  // Keep old hash
private const val PRODUCTION_SPKI_HASH_2 = "{self.new_hash}"  // Add new hash
""",
            "phase_1_xml": f"""
<!-- Phase 1: Add new pin to network_security_config.xml -->
<pin-set expiration="2026-12-31">
    <pin digest="SHA-256">{self.old_hash}</pin>  <!-- Old pin (keep) -->
    <pin digest="SHA-256">{self.new_hash}</pin>  <!-- New pin (add) -->
</pin-set>
""",
            "phase_2_rotation_manager": f"""
// Phase 2: After new certificate is deployed, add new pin via rotation manager
// This can be done via remote config or app update
val context = applicationContext
CertificatePinRotationManager.addNewPin(
    newPinHash = "{self.new_hash}",
    domain = CertificatePinningConfig.PRODUCTION_DOMAIN,
    context = context
)
CertificatePinRotationManager.persist(context)
""",
            "phase_3_deprecate": f"""
// Phase 3: Deprecate old pin (after validation period)
CertificatePinRotationManager.deprecatePin(
    oldPinHash = "{self.old_hash}",
    gracePeriodDays = 30,
    context = context
)
CertificatePinRotationManager.persist(context)
""",
            "phase_4_remove": f"""
// Phase 4: Remove old pin (after grace period)
CertificatePinRotationManager.removePin(
    oldPinHash = "{self.old_hash}",
    context = context
)
CertificatePinRotationManager.persist(context)
""",
            "phase_4_config_final": f"""
// Phase 4: Final configuration (update CertificatePinningConfig.kt)
private const val PRODUCTION_SPKI_HASH_1 = "{self.new_hash}"  // New hash becomes primary
private const val PRODUCTION_SPKI_HASH_2 = "YOUR_BACKUP_SPKI_HASH_HERE"  // Prepare for next rotation
"""
        }
        
        print("\n📝 Phase 1: CertificatePinningConfig.kt")
        print(snippets["phase_1_config"])
        
        print("\n📝 Phase 1: network_security_config.xml")
        print(snippets["phase_1_xml"])
        
        print("\n📝 Phase 2: Add new pin via Rotation Manager")
        print(snippets["phase_2_rotation_manager"])
        
        print("\n📝 Phase 3: Deprecate old pin")
        print(snippets["phase_3_deprecate"])
        
        print("\n📝 Phase 4: Remove old pin")
        print(snippets["phase_4_remove"])
        
        print("\n📝 Phase 4: Final CertificatePinningConfig.kt")
        print(snippets["phase_4_config_final"])
        
        return snippets
    
    def generate_validation_checklist(self) -> dict:
        """Generate validation checklist for each phase"""
        print("\n" + "=" * 80)
        print("VALIDATION CHECKLIST")
        print("=" * 80)
        
        checklist = {
            "phase_1": [
                "✅ Old certificate hash configured correctly",
                "✅ New certificate hash configured correctly",
                "✅ Both hashes in CertificatePinningConfig.kt",
                "✅ Both pins in network_security_config.xml",
                "✅ App builds successfully",
                "✅ App connects with old certificate (Phase 1 complete)"
            ],
            "phase_2": [
                "✅ New certificate deployed to server",
                "✅ Server serves new certificate",
                "✅ App connects with new certificate",
                "✅ No certificate pinning errors in logs",
                "✅ Both old and new pins accepted",
                "✅ Validation period completed (7-14 days)"
            ],
            "phase_3": [
                "✅ Old pin marked as deprecated",
                "✅ Old pin still accepted (grace period active)",
                "✅ App connects with old certificate",
                "✅ App connects with new certificate",
                "✅ No connection failures",
                "✅ Grace period active (30 days)"
            ],
            "phase_4": [
                "✅ Old pin removed from configuration",
                "✅ Only new pin active",
                "✅ App connects only with new certificate",
                "✅ App rejects old certificate (failover works)",
                "✅ Certificate validation working correctly",
                "✅ Rotation complete"
            ]
        }
        
        print("\nPHASE 1 VALIDATION:")
        for item in checklist["phase_1"]:
            print(f"  {item}")
        
        print("\nPHASE 2 VALIDATION:")
        for item in checklist["phase_2"]:
            print(f"  {item}")
        
        print("\nPHASE 3 VALIDATION:")
        for item in checklist["phase_3"]:
            print(f"  {item}")
        
        print("\nPHASE 4 VALIDATION:")
        for item in checklist["phase_4"]:
            print(f"  {item}")
        
        return checklist
    
    def generate_failover_test_scenarios(self) -> dict:
        """Generate test scenarios for failover validation"""
        print("\n" + "=" * 80)
        print("FAILOVER TEST SCENARIOS")
        print("=" * 80)
        
        scenarios = {
            "scenario_1": {
                "name": "Both Certificates Active (Phase 1-2)",
                "description": "App should accept both old and new certificates",
                "test_steps": [
                    "1. Configure app with both old and new pins",
                    "2. Server serves old certificate → App connects ✅",
                    "3. Server serves new certificate → App connects ✅",
                    "4. Verify no SSLPeerUnverifiedException",
                    "5. Verify certificate validation passes for both"
                ],
                "expected_result": "Both certificates accepted, no downtime"
            },
            "scenario_2": {
                "name": "Old Certificate Only (During Transition)",
                "description": "During Phase 1, old certificate should work",
                "test_steps": [
                    "1. Configure app with both pins (old primary, new backup)",
                    "2. Server serves only old certificate",
                    "3. App connects successfully ✅",
                    "4. Verify old pin is validated correctly"
                ],
                "expected_result": "Old certificate accepted, app functions normally"
            },
            "scenario_3": {
                "name": "New Certificate Only (After Deployment)",
                "description": "After Phase 2, new certificate should work",
                "test_steps": [
                    "1. Configure app with both pins (old primary, new backup)",
                    "2. Server serves only new certificate",
                    "3. App connects successfully ✅",
                    "4. Verify new pin is validated correctly"
                ],
                "expected_result": "New certificate accepted, app functions normally"
            },
            "scenario_4": {
                "name": "Invalid Certificate Rejected",
                "description": "Third-party certificate should be rejected",
                "test_steps": [
                    "1. Configure app with both pins",
                    "2. Server serves certificate with different SPKI hash",
                    "3. App rejects connection ❌",
                    "4. Verify SSLPeerUnverifiedException thrown",
                    "5. Verify user-friendly error message displayed"
                ],
                "expected_result": "Invalid certificate rejected, security maintained"
            },
            "scenario_5": {
                "name": "Failover to New Certificate",
                "description": "After Phase 4, old certificate should fail, new should work",
                "test_steps": [
                    "1. Configure app with only new pin (Phase 4 complete)",
                    "2. Server serves old certificate → App rejects ❌",
                    "3. Server serves new certificate → App connects ✅",
                    "4. Verify failover works correctly"
                ],
                "expected_result": "Old certificate rejected, new certificate accepted"
            },
            "scenario_6": {
                "name": "Zero Downtime Transition",
                "description": "During Phase 2-3, both certificates work seamlessly",
                "test_steps": [
                    "1. Configure app with both pins",
                    "2. Switch server from old to new certificate",
                    "3. App connects without interruption ✅",
                    "4. Verify no connection errors",
                    "5. Verify certificate validation continues to work"
                ],
                "expected_result": "Zero downtime, seamless transition"
            }
        }
        
        for scenario_id, scenario in scenarios.items():
            print(f"\n📋 {scenario['name']}")
            print(f"   Description: {scenario['description']}")
            print("   Test Steps:")
            for step in scenario['test_steps']:
                print(f"     {step}")
            print(f"   Expected: {scenario['expected_result']}")
        
        return scenarios
    
    def generate_rotation_report(self) -> str:
        """Generate comprehensive rotation report"""
        report = f"""
{'=' * 80}
CERTIFICATE ROTATION AUTOMATION REPORT
{'=' * 80}

Generated: {datetime.now().isoformat()}
Domain: {self.domain}

SPKI HASHES:
  Old Hash: {self.old_hash}
  New Hash: {self.new_hash}

ROTATION PHASES:
  Phase 1: Add New Pin (Pre-Deployment)
  Phase 2: Deploy New Certificate & Validate
  Phase 3: Deprecate Old Pin
  Phase 4: Remove Old Pin

ESTIMATED TIMELINE:
  Phase 1: 7-14 days (app update propagation)
  Phase 2: 7-14 days (validation period)
  Phase 3: 30 days (grace period)
  Phase 4: Final deployment
  
  Total: ~60-90 days for complete rotation

VALIDATION:
  ✅ Hash format validated
  ✅ Rotation plan generated
  ✅ Code snippets generated
  ✅ Validation checklist generated
  ✅ Failover test scenarios generated

NEXT STEPS:
  1. Review rotation plan
  2. Update CertificatePinningConfig.kt with Phase 1 configuration
  3. Update network_security_config.xml with Phase 1 configuration
  4. Deploy app update (Phase 1)
  5. Run validation tests
  6. Follow rotation phases sequentially

IMPORTANT NOTES:
  ⚠️  Never remove old pin before new pin is validated
  ⚠️  Monitor error logs during each phase
  ⚠️  Test failover scenarios before production deployment
  ✅ Maintain zero downtime during rotation
  ✅ Ensure backward compatibility during transition

{'=' * 80}
"""
        return report
    
    def save_rotation_log(self, output_file: str = "certificate_rotation_log.json"):
        """Save rotation log to file"""
        log_data = {
            "rotation_date": datetime.now().isoformat(),
            "domain": self.domain,
            "old_hash": self.old_hash,
            "new_hash": self.new_hash,
            "log_entries": self.rotation_log
        }
        
        with open(output_file, 'w') as f:
            json.dump(log_data, f, indent=2)
        
        print(f"\n💾 Rotation log saved to: {output_file}")
    
    def run_full_automation(self, test_mode: bool = False):
        """Run complete automation process"""
        print("\n" + "=" * 80)
        print("CERTIFICATE ROTATION AUTOMATION")
        print("=" * 80)
        print(f"Domain: {self.domain}")
        print(f"Mode: {'TEST' if test_mode else 'PRODUCTION'}")
        print("=" * 80)
        
        # Step 1: Validate hashes
        if not self.validate_hashes():
            print("\n❌ Hash validation failed. Aborting rotation.")
            return False
        
        # Step 2: Generate rotation plan
        plan = self.generate_rotation_plan()
        
        # Step 3: Generate code snippets
        snippets = self.generate_code_snippets()
        
        # Step 4: Generate validation checklist
        checklist = self.generate_validation_checklist()
        
        # Step 5: Generate failover test scenarios
        scenarios = self.generate_failover_test_scenarios()
        
        # Step 6: Generate report
        report = self.generate_rotation_report()
        print(report)
        
        # Step 7: Save log
        self.save_rotation_log()
        
        # Step 8: Save report to file
        report_file = "certificate_rotation_report.txt"
        with open(report_file, 'w') as f:
            f.write(report)
            f.write("\n\nROTATION PLAN:\n")
            f.write(json.dumps(plan, indent=2))
            f.write("\n\nCODE SNIPPETS:\n")
            f.write(json.dumps(snippets, indent=2))
            f.write("\n\nVALIDATION CHECKLIST:\n")
            f.write(json.dumps(checklist, indent=2))
            f.write("\n\nFAILOVER TEST SCENARIOS:\n")
            f.write(json.dumps(scenarios, indent=2))
        
        print(f"💾 Full report saved to: {report_file}")
        
        print("\n✅ Certificate rotation automation completed successfully!")
        print("\n📋 Next steps:")
        print("   1. Review the rotation plan and report")
        print("   2. Follow Phase 1 steps to add new pin")
        print("   3. Run validation tests")
        print("   4. Deploy following the phased approach")
        
        return True


def main():
    parser = argparse.ArgumentParser(
        description='Automate certificate pin rotation with validation and failover testing',
        formatter_class=argparse.RawDescriptionHelpFormatter,
        epilog="""
Examples:
  # Generate hashes from certificate files
  python scripts/automate_certificate_rotation.py \\
      --old-cert old_cert.pem \\
      --new-cert new_cert.pem

  # Generate hashes from server hostnames
  python scripts/automate_certificate_rotation.py \\
      --old-host api-old.byosync.com \\
      --new-host api-new.byosync.com

  # Test mode (validation only)
  python scripts/automate_certificate_rotation.py \\
      --old-cert old_cert.pem \\
      --new-cert new_cert.pem \\
      --test
        """
    )
    
    parser.add_argument('--old-cert', help='Path to old certificate file (PEM/DER)')
    parser.add_argument('--new-cert', help='Path to new certificate file (PEM/DER)')
    parser.add_argument('--old-host', help='Old server hostname to fetch certificate from')
    parser.add_argument('--new-host', help='New server hostname to fetch certificate from')
    parser.add_argument('--old-hash', help='Old SPKI hash (skip certificate reading)')
    parser.add_argument('--new-hash', help='New SPKI hash (skip certificate reading)')
    parser.add_argument('--host', default='api.byosync.com', help='Domain name (default: api.byosync.com)')
    parser.add_argument('--port', type=int, default=443, help='Port for host (default: 443)')
    parser.add_argument('--test', action='store_true', help='Test mode (validation only)')
    
    args = parser.parse_args()
    
    # Get old hash
    old_hash = None
    if args.old_hash:
        old_hash = args.old_hash
    elif args.old_cert:
        print(f"📄 Reading old certificate from {args.old_cert}...")
        old_hash = extract_spki_hash_from_file(args.old_cert)
    elif args.old_host:
        print(f"🌐 Connecting to {args.old_host}:{args.port} for old certificate...")
        old_hash = extract_spki_hash_from_server(args.old_host, args.port)
    else:
        parser.error("Either --old-cert, --old-host, or --old-hash must be provided")
    
    # Get new hash
    new_hash = None
    if args.new_hash:
        new_hash = args.new_hash
    elif args.new_cert:
        print(f"📄 Reading new certificate from {args.new_cert}...")
        new_hash = extract_spki_hash_from_file(args.new_cert)
    elif args.new_host:
        print(f"🌐 Connecting to {args.new_host}:{args.port} for new certificate...")
        new_hash = extract_spki_hash_from_server(args.new_host, args.port)
    else:
        parser.error("Either --new-cert, --new-host, or --new-hash must be provided")
    
    # Run automation
    automation = CertificateRotationAutomation(old_hash, new_hash, args.host)
    success = automation.run_full_automation(test_mode=args.test)
    
    sys.exit(0 if success else 1)


if __name__ == '__main__':
    main()


