#!/usr/bin/env python3
"""
Comprehensive Security Audit for Certificate Pinning Implementation

This script performs an in-depth security audit of the certificate pinning mechanism,
testing for vulnerabilities, insecure fallbacks, and implementation flaws.

Audit Areas:
1. Fallback mechanism security
2. Hash validation security
3. Error handling security
4. Information leakage
5. TLS enforcement
6. Rotation manager security
7. Storage security
8. Configuration validation
"""

import os
import sys
import re
import json
import subprocess
from datetime import datetime
from pathlib import Path
from typing import List, Dict, Tuple

class SecurityAudit:
    """Security audit for certificate pinning implementation"""
    
    def __init__(self, project_root: str):
        self.project_root = Path(project_root)
        self.issues = []
        self.warnings = []
        self.info = []
        self.test_results = []
        
    def log_issue(self, severity: str, component: str, issue: str, file: str = None, line: int = None, recommendation: str = None):
        """Log a security issue"""
        entry = {
            "severity": severity,
            "component": component,
            "issue": issue,
            "file": file,
            "line": line,
            "recommendation": recommendation,
            "timestamp": datetime.now().isoformat()
        }
        if severity == "CRITICAL" or severity == "HIGH":
            self.issues.append(entry)
        elif severity == "MEDIUM" or severity == "WARNING":
            self.warnings.append(entry)
        else:
            self.info.append(entry)
            
    def audit_network_module(self):
        """Audit NetworkModule.kt for security issues"""
        print("\n" + "="*80)
        print("AUDITING: NetworkModule.kt")
        print("="*80)
        
        file_path = self.project_root / "app/src/main/java/com/example/byosync_merchant/common/NetworkModule.kt"
        if not file_path.exists():
            self.log_issue("CRITICAL", "NetworkModule", "File not found", str(file_path))
            return
        
        content = file_path.read_text(encoding='utf-8')
        
        # Check 1: Fail-secure in production
        if "throw IllegalStateException" in content and "production" in content.lower():
            self.log_issue("INFO", "NetworkModule", "✅ Fail-secure mechanism found in production", str(file_path))
        else:
            self.log_issue("HIGH", "NetworkModule", "Fail-secure mechanism may be missing in production", str(file_path), 
                         recommendation="Ensure app throws exception instead of falling back to no pinning")
        
        # Check 2: Debug mode pinning bypass
        if "shouldEnablePinning" in content and "isDebugMode" in content:
            self.log_issue("INFO", "NetworkModule", "✅ Debug mode pinning bypass found (expected for development)", str(file_path))
        else:
            self.log_issue("MEDIUM", "NetworkModule", "Debug mode pinning check may be missing", str(file_path))
        
        # Check 3: TLS 1.3 enforcement
        if "TLS_1_3" in content and "TlsVersion" in content:
            self.log_issue("INFO", "NetworkModule", "✅ TLS 1.3 enforcement found", str(file_path))
        else:
            self.log_issue("HIGH", "NetworkModule", "TLS 1.3 enforcement may be missing", str(file_path))
        
        # Check 4: Certificate pinner configuration
        if "certificatePinner" in content and "CertificatePinningConfig" in content:
            self.log_issue("INFO", "NetworkModule", "✅ Certificate pinner configured", str(file_path))
        else:
            self.log_issue("CRITICAL", "NetworkModule", "Certificate pinner not configured", str(file_path))
        
        # Check 5: Insecure fallback patterns
        if "CertificatePinner.DEFAULT" in content:
            self.log_issue("HIGH", "NetworkModule", "CertificatePinner.DEFAULT found - may allow insecure fallback", str(file_path),
                         recommendation="Verify DEFAULT is only used in debug mode")
        
        # Check 6: Exception handling
        if "catch" in content and "IllegalStateException" in content:
            self.log_issue("INFO", "NetworkModule", "✅ Exception handling for misconfiguration found", str(file_path))
        else:
            self.log_issue("MEDIUM", "NetworkModule", "Exception handling may be missing", str(file_path))
    
    def audit_pinning_config(self):
        """Audit CertificatePinningConfig.kt for security issues"""
        print("\n" + "="*80)
        print("AUDITING: CertificatePinningConfig.kt")
        print("="*80)
        
        file_path = self.project_root / "app/src/main/java/com/example/byosync_merchant/common/utils/CertificatePinningConfig.kt"
        if not file_path.exists():
            self.log_issue("CRITICAL", "CertificatePinningConfig", "File not found", str(file_path))
            return
        
        content = file_path.read_text(encoding='utf-8')
        
        # Check 1: Hash validation
        if "areHashesConfigured" in content:
            # Check validation logic
            if "length >= 43" in content or "length >=" in content:
                self.log_issue("INFO", "CertificatePinningConfig", "✅ Hash length validation found", str(file_path))
            else:
                self.log_issue("MEDIUM", "CertificatePinningConfig", "Hash length validation may be insufficient", str(file_path))
            
            # Check placeholder detection
            if "YOUR_PRODUCTION_SPKI_HASH_HERE" in content and "!=" in content:
                self.log_issue("INFO", "CertificatePinningConfig", "✅ Placeholder detection found", str(file_path))
            else:
                self.log_issue("HIGH", "CertificatePinningConfig", "Placeholder detection may be missing", str(file_path))
        else:
            self.log_issue("CRITICAL", "CertificatePinningConfig", "Hash validation function missing", str(file_path))
        
        # Check 2: Static hash values
        if "PRODUCTION_SPKI_HASH_1" in content:
            # Check if placeholders still exist
            if '"YOUR_PRODUCTION_SPKI_HASH_HERE"' in content:
                self.log_issue("WARNING", "CertificatePinningConfig", "Placeholder hash still present (expected in test)", str(file_path),
                             recommendation="Replace with actual SPKI hash before production deployment")
            else:
                self.log_issue("INFO", "CertificatePinningConfig", "✅ Static hash configured (check if actual hash)", str(file_path))
        
        # Check 3: Exception throwing
        if "throw IllegalStateException" in content:
            self.log_issue("INFO", "CertificatePinningConfig", "✅ Exception thrown for misconfiguration", str(file_path))
        else:
            self.log_issue("HIGH", "CertificatePinningConfig", "Exception not thrown for misconfiguration", str(file_path))
        
        # Check 4: Rotation manager fallback
        if "createPinnerWithRotation" in content:
            if "catch" in content and "Exception" in content:
                self.log_issue("INFO", "CertificatePinningConfig", "✅ Exception handling for rotation manager found", str(file_path))
            else:
                self.log_issue("MEDIUM", "CertificatePinningConfig", "Exception handling for rotation manager may be missing", str(file_path))
        else:
            self.log_issue("INFO", "CertificatePinningConfig", "Rotation manager integration found", str(file_path))
        
        # Check 5: Development pinner
        if "createDevelopmentPinner" in content:
            if "CertificatePinner.DEFAULT" in content:
                self.log_issue("INFO", "CertificatePinningConfig", "✅ Development pinner uses DEFAULT (acceptable for dev)", str(file_path))
            else:
                self.log_issue("INFO", "CertificatePinningConfig", "Development pinner configured", str(file_path))
    
    def audit_pinning_interceptor(self):
        """Audit CertificatePinningInterceptor.kt for security issues"""
        print("\n" + "="*80)
        print("AUDITING: CertificatePinningInterceptor.kt")
        print("="*80)
        
        file_path = self.project_root / "app/src/main/java/com/example/byosync_merchant/common/utils/CertificatePinningInterceptor.kt"
        if not file_path.exists():
            self.log_issue("CRITICAL", "CertificatePinningInterceptor", "File not found", str(file_path))
            return
        
        content = file_path.read_text(encoding='utf-8')
        
        # Check 1: Exception detection
        if "SSLPeerUnverifiedException" in content:
            self.log_issue("INFO", "CertificatePinningInterceptor", "✅ SSLPeerUnverifiedException handling found", str(file_path))
        else:
            self.log_issue("HIGH", "CertificatePinningInterceptor", "SSLPeerUnverifiedException handling missing", str(file_path))
        
        # Check 2: Information leakage prevention
        if "sanitizeErrorMessage" in content:
            self.log_issue("INFO", "CertificatePinningInterceptor", "✅ Error message sanitization found", str(file_path))
            
            # Check sanitization patterns
            if "REDACTED" in content or "replace" in content.lower():
                self.log_issue("INFO", "CertificatePinningInterceptor", "✅ Error message redaction found", str(file_path))
            else:
                self.log_issue("MEDIUM", "CertificatePinningInterceptor", "Error message redaction may be insufficient", str(file_path))
        else:
            self.log_issue("HIGH", "CertificatePinningInterceptor", "Error message sanitization missing", str(file_path),
                         recommendation="Implement sanitization to prevent information leakage")
        
        # Check 3: Exception propagation
        if "throw e" in content or "throw" in content:
            self.log_issue("INFO", "CertificatePinningInterceptor", "✅ Exception propagation found", str(file_path))
        else:
            self.log_issue("MEDIUM", "CertificatePinningInterceptor", "Exception may not be properly propagated", str(file_path))
        
        # Check 4: Logging security
        if "AppLogger" in content:
            # Check if sensitive data is logged
            if "sanitize" in content.lower() or "REDACTED" in content:
                self.log_issue("INFO", "CertificatePinningInterceptor", "✅ Secure logging found", str(file_path))
            else:
                self.log_issue("MEDIUM", "CertificatePinningInterceptor", "Logging may expose sensitive data", str(file_path))
    
    def audit_error_handler(self):
        """Audit CertificatePinningErrorHandler.kt for security issues"""
        print("\n" + "="*80)
        print("AUDITING: CertificatePinningErrorHandler.kt")
        print("="*80)
        
        file_path = self.project_root / "app/src/main/java/com/example/byosync_merchant/common/utils/CertificatePinningErrorHandler.kt"
        if not file_path.exists():
            self.log_issue("CRITICAL", "CertificatePinningErrorHandler", "File not found", str(file_path))
            return
        
        content = file_path.read_text(encoding='utf-8')
        
        # Check 1: Exception detection
        if "isCertificatePinningFailure" in content:
            if "SSLPeerUnverifiedException" in content:
                self.log_issue("INFO", "CertificatePinningErrorHandler", "✅ Exception detection found", str(file_path))
            else:
                self.log_issue("MEDIUM", "CertificatePinningErrorHandler", "Exception detection may be incomplete", str(file_path))
        else:
            self.log_issue("HIGH", "CertificatePinningErrorHandler", "Exception detection function missing", str(file_path))
        
        # Check 2: User-friendly messages
        if "USER_ERROR_MESSAGE" in content:
            if "insecure certificate" in content.lower():
                self.log_issue("INFO", "CertificatePinningErrorHandler", "✅ User-friendly error message found", str(file_path))
            else:
                self.log_issue("INFO", "CertificatePinningErrorHandler", "User error message configured", str(file_path))
        else:
            self.log_issue("MEDIUM", "CertificatePinningErrorHandler", "User-friendly error message constant missing", str(file_path))
        
        # Check 3: Information leakage
        if "exception" in content.lower() and "message" in content.lower():
            # Check if full exception messages are exposed
            if "message ?: \"No error message\"" in content or "getMessage" in content:
                self.log_issue("MEDIUM", "CertificatePinningErrorHandler", "Exception messages may be exposed", str(file_path),
                             recommendation="Ensure exception messages are sanitized before user display")
    
    def audit_rotation_manager(self):
        """Audit CertificatePinRotationManager.kt for security issues"""
        print("\n" + "="*80)
        print("AUDITING: CertificatePinRotationManager.kt")
        print("="*80)
        
        file_path = self.project_root / "app/src/main/java/com/example/byosync_merchant/common/utils/CertificatePinRotationManager.kt"
        if not file_path.exists():
            self.log_issue("INFO", "CertificatePinRotationManager", "File not found (rotation may not be implemented)", str(file_path))
            return
        
        content = file_path.read_text(encoding='utf-8')
        
        # Check 1: Hash validation
        if "length < 43" in content or "length <=" in content:
            self.log_issue("INFO", "CertificatePinRotationManager", "✅ Hash length validation found", str(file_path))
        else:
            self.log_issue("MEDIUM", "CertificatePinRotationManager", "Hash length validation may be missing", str(file_path))
        
        # Check 2: Duplicate pin prevention
        if "any { it.hash == newPinHash }" in content or "duplicate" in content.lower():
            self.log_issue("INFO", "CertificatePinRotationManager", "✅ Duplicate pin prevention found", str(file_path))
        else:
            self.log_issue("MEDIUM", "CertificatePinRotationManager", "Duplicate pin prevention may be missing", str(file_path))
        
        # Check 3: State management
        if "PinState" in content and "ACTIVE" in content and "DEPRECATED" in content and "REMOVED" in content:
            self.log_issue("INFO", "CertificatePinRotationManager", "✅ Pin state management found", str(file_path))
        else:
            self.log_issue("HIGH", "CertificatePinRotationManager", "Pin state management may be incomplete", str(file_path))
        
        # Check 4: Expiration logic
        if "isExpired" in content:
            self.log_issue("INFO", "CertificatePinRotationManager", "✅ Pin expiration logic found", str(file_path))
        else:
            self.log_issue("MEDIUM", "CertificatePinRotationManager", "Pin expiration logic may be missing", str(file_path))
        
        # Check 5: Fallback to static config
        if "getStaticPins" in content or "static configuration" in content.lower():
            self.log_issue("INFO", "CertificatePinRotationManager", "✅ Fallback to static config found", str(file_path))
        else:
            self.log_issue("MEDIUM", "CertificatePinRotationManager", "Fallback mechanism may be missing", str(file_path))
    
    def audit_storage_security(self):
        """Audit PinRotationConfig.kt for storage security issues"""
        print("\n" + "="*80)
        print("AUDITING: PinRotationConfig.kt (Storage Security)")
        print("="*80)
        
        file_path = self.project_root / "app/src/main/java/com/example/byosync_merchant/common/utils/PinRotationConfig.kt"
        if not file_path.exists():
            self.log_issue("INFO", "PinRotationConfig", "File not found (rotation may not be implemented)", str(file_path))
            return
        
        content = file_path.read_text(encoding='utf-8')
        
        # Check 1: Encrypted storage
        if "EncryptedSharedPreferences" in content:
            self.log_issue("INFO", "PinRotationConfig", "✅ EncryptedSharedPreferences found", str(file_path))
        else:
            self.log_issue("CRITICAL", "PinRotationConfig", "Encrypted storage not used", str(file_path),
                         recommendation="Use EncryptedSharedPreferences for storing pin configurations")
        
        # Check 2: Master key scheme
        if "AES256_GCM" in content or "MasterKey" in content:
            self.log_issue("INFO", "PinRotationConfig", "✅ Strong encryption scheme found", str(file_path))
        else:
            self.log_issue("HIGH", "PinRotationConfig", "Encryption scheme may be weak", str(file_path))
        
        # Check 3: Error handling
        if "try" in content and "catch" in content:
            self.log_issue("INFO", "PinRotationConfig", "✅ Error handling found", str(file_path))
        else:
            self.log_issue("MEDIUM", "PinRotationConfig", "Error handling may be missing", str(file_path))
    
    def audit_network_security_config(self):
        """Audit network_security_config.xml for security issues"""
        print("\n" + "="*80)
        print("AUDITING: network_security_config.xml")
        print("="*80)
        
        file_path = self.project_root / "app/src/main/res/xml/network_security_config.xml"
        if not file_path.exists():
            self.log_issue("CRITICAL", "network_security_config", "File not found", str(file_path))
            return
        
        content = file_path.read_text(encoding='utf-8')
        
        # Check 1: Cleartext traffic disabled for production
        if 'cleartextTrafficPermitted="false"' in content and "api.byosync.com" in content:
            self.log_issue("INFO", "network_security_config", "✅ Cleartext disabled for production", str(file_path))
        else:
            self.log_issue("HIGH", "network_security_config", "Cleartext may be enabled for production", str(file_path))
        
        # Check 2: Pin set configured
        if "<pin-set" in content and "SHA-256" in content:
            self.log_issue("INFO", "network_security_config", "✅ Pin set configured", str(file_path))
            
            # Check for placeholder hashes
            if "YOUR_PRODUCTION_SPKI_HASH_HERE" in content:
                self.log_issue("WARNING", "network_security_config", "Placeholder hash still present", str(file_path),
                             recommendation="Replace placeholder with actual SPKI hash")
            else:
                self.log_issue("INFO", "network_security_config", "Pin set contains actual hashes (verify)", str(file_path))
        else:
            self.log_issue("CRITICAL", "network_security_config", "Pin set not configured", str(file_path))
        
        # Check 3: Trust anchors
        if "<trust-anchors>" in content and 'src="system"' in content:
            self.log_issue("INFO", "network_security_config", "✅ System trust anchors configured", str(file_path))
        else:
            self.log_issue("MEDIUM", "network_security_config", "Trust anchors may be misconfigured", str(file_path))
        
        # Check 4: Expiration date
        if 'expiration=' in content:
            self.log_issue("INFO", "network_security_config", "✅ Pin expiration configured", str(file_path))
        else:
            self.log_issue("MEDIUM", "network_security_config", "Pin expiration may be missing", str(file_path))
    
    def audit_repository_error_handling(self):
        """Audit repositories for proper error handling"""
        print("\n" + "="*80)
        print("AUDITING: Repository Error Handling")
        print("="*80)
        
        repositories = [
            "LoginRepository.kt",
            "PhoneOtpRepository.kt",
            "LogoutRepository.kt"
        ]
        
        repo_path = self.project_root / "app/src/main/java/com/example/byosync_merchant/common/repository"
        
        for repo_file in repositories:
            file_path = repo_path / repo_file
            if not file_path.exists():
                self.log_issue("WARNING", "Repository", f"File not found: {repo_file}", str(file_path))
                continue
            
            content = file_path.read_text(encoding='utf-8')
            
            # Check for SSLPeerUnverifiedException handling
            if "SSLPeerUnverifiedException" in content:
                self.log_issue("INFO", repo_file, "✅ SSLPeerUnverifiedException handling found", str(file_path))
            else:
                self.log_issue("HIGH", repo_file, "SSLPeerUnverifiedException handling missing", str(file_path))
            
            # Check for CertificatePinningErrorHandler usage
            if "CertificatePinningErrorHandler" in content:
                self.log_issue("INFO", repo_file, "✅ CertificatePinningErrorHandler used", str(file_path))
            else:
                self.log_issue("MEDIUM", repo_file, "CertificatePinningErrorHandler not used", str(file_path))
            
            # Check for user-friendly error messages
            if "handleCertificatePinningFailure" in content:
                self.log_issue("INFO", repo_file, "✅ User-friendly error handling found", str(file_path))
            else:
                self.log_issue("MEDIUM", repo_file, "User-friendly error handling may be missing", str(file_path))
    
    def generate_report(self) -> str:
        """Generate comprehensive security audit report"""
        report = []
        report.append("=" * 80)
        report.append("CERTIFICATE PINNING SECURITY AUDIT REPORT")
        report.append("=" * 80)
        report.append(f"Generated: {datetime.now().isoformat()}")
        report.append("")
        
        # Summary
        report.append("SUMMARY")
        report.append("-" * 80)
        report.append(f"Critical Issues: {len([i for i in self.issues if i['severity'] == 'CRITICAL'])}")
        report.append(f"High Issues: {len([i for i in self.issues if i['severity'] == 'HIGH'])}")
        report.append(f"Medium Issues: {len([i for i in self.warnings if i['severity'] == 'MEDIUM'])}")
        report.append(f"Warnings: {len([i for i in self.warnings if i['severity'] == 'WARNING'])}")
        report.append(f"Info: {len(self.info)}")
        report.append("")
        
        # Critical Issues
        critical = [i for i in self.issues if i['severity'] == 'CRITICAL']
        if critical:
            report.append("CRITICAL ISSUES")
            report.append("-" * 80)
            for issue in critical:
                report.append(f"[{issue['severity']}] {issue['component']}: {issue['issue']}")
                if issue['file']:
                    report.append(f"  File: {issue['file']}")
                if issue['recommendation']:
                    report.append(f"  Recommendation: {issue['recommendation']}")
                report.append("")
        
        # High Issues
        high = [i for i in self.issues if i['severity'] == 'HIGH']
        if high:
            report.append("HIGH ISSUES")
            report.append("-" * 80)
            for issue in high:
                report.append(f"[{issue['severity']}] {issue['component']}: {issue['issue']}")
                if issue['file']:
                    report.append(f"  File: {issue['file']}")
                if issue['recommendation']:
                    report.append(f"  Recommendation: {issue['recommendation']}")
                report.append("")
        
        # Medium Issues
        medium = [i for i in self.warnings if i['severity'] == 'MEDIUM']
        if medium:
            report.append("MEDIUM ISSUES")
            report.append("-" * 80)
            for issue in medium[:10]:  # Limit to first 10
                report.append(f"[{issue['severity']}] {issue['component']}: {issue['issue']}")
                if issue['file']:
                    report.append(f"  File: {issue['file']}")
                if issue['recommendation']:
                    report.append(f"  Recommendation: {issue['recommendation']}")
                report.append("")
            if len(medium) > 10:
                report.append(f"... and {len(medium) - 10} more medium issues")
                report.append("")
        
        # Warnings
        warnings = [i for i in self.warnings if i['severity'] == 'WARNING']
        if warnings:
            report.append("WARNINGS")
            report.append("-" * 80)
            for issue in warnings[:10]:  # Limit to first 10
                report.append(f"[{issue['severity']}] {issue['component']}: {issue['issue']}")
                if issue['file']:
                    report.append(f"  File: {issue['file']}")
                report.append("")
            if len(warnings) > 10:
                report.append(f"... and {len(warnings) - 10} more warnings")
                report.append("")
        
        # Positive findings
        positive = [i for i in self.info]
        if positive:
            report.append("POSITIVE FINDINGS")
            report.append("-" * 80)
            for issue in positive[:20]:  # Limit to first 20
                report.append(f"✅ {issue['component']}: {issue['issue']}")
            if len(positive) > 20:
                report.append(f"... and {len(positive) - 20} more positive findings")
            report.append("")
        
        report.append("=" * 80)
        report.append("END OF AUDIT REPORT")
        report.append("=" * 80)
        
        return "\n".join(report)
    
    def save_report(self, output_file: str = "security_audit_report.txt"):
        """Save audit report to file"""
        report = self.generate_report()
        with open(output_file, 'w', encoding='utf-8') as f:
            f.write(report)
        print(f"\n💾 Security audit report saved to: {output_file}")
        
        # Also save JSON for programmatic analysis
        json_file = output_file.replace('.txt', '.json')
        data = {
            "timestamp": datetime.now().isoformat(),
            "critical_issues": [i for i in self.issues if i['severity'] == 'CRITICAL'],
            "high_issues": [i for i in self.issues if i['severity'] == 'HIGH'],
            "medium_issues": [i for i in self.warnings if i['severity'] == 'MEDIUM'],
            "warnings": [i for i in self.warnings if i['severity'] == 'WARNING'],
            "positive_findings": self.info
        }
        with open(json_file, 'w', encoding='utf-8') as f:
            json.dump(data, f, indent=2)
        print(f"💾 JSON audit data saved to: {json_file}")
    
    def run_full_audit(self):
        """Run complete security audit"""
        print("\n" + "="*80)
        print("STARTING COMPREHENSIVE SECURITY AUDIT")
        print("="*80)
        print(f"Project Root: {self.project_root}")
        print(f"Timestamp: {datetime.now().isoformat()}")
        
        # Run all audits
        self.audit_network_module()
        self.audit_pinning_config()
        self.audit_pinning_interceptor()
        self.audit_error_handler()
        self.audit_rotation_manager()
        self.audit_storage_security()
        self.audit_network_security_config()
        self.audit_repository_error_handling()
        
        # Generate and save report
        report = self.generate_report()
        print("\n" + report)
        self.save_report()
        
        # Return summary
        critical_count = len([i for i in self.issues if i['severity'] == 'CRITICAL'])
        high_count = len([i for i in self.issues if i['severity'] == 'HIGH'])
        
        print("\n" + "="*80)
        print("AUDIT SUMMARY")
        print("="*80)
        print(f"✅ Critical Issues: {critical_count}")
        print(f"⚠️  High Issues: {high_count}")
        print(f"📋 Total Issues Found: {len(self.issues) + len(self.warnings)}")
        print(f"✅ Positive Findings: {len(self.info)}")
        print("="*80)
        
        return critical_count == 0 and high_count == 0


def main():
    """Main entry point"""
    if len(sys.argv) > 1:
        project_root = sys.argv[1]
    else:
        project_root = "."
    
    audit = SecurityAudit(project_root)
    success = audit.run_full_audit()
    
    sys.exit(0 if success else 1)


if __name__ == '__main__':
    main()


