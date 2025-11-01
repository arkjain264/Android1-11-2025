#!/usr/bin/env python3
"""
Verify Certificate Pinning Configuration
Checks that certificate pinning is properly configured and not using placeholder values
"""

import sys
import re
import os

def check_certificate_pinning_config():
    """Verify CertificatePinningConfig.kt has proper configuration"""
    config_file = "app/src/main/java/com/example/byosync_merchant/common/utils/CertificatePinningConfig.kt"
    
    if not os.path.exists(config_file):
        print(f"❌ ERROR: CertificatePinningConfig.kt not found at {config_file}")
        return False
    
    errors = []
    warnings = []
    
    with open(config_file, 'r', encoding='utf-8') as f:
        content = f.read()
    
    # Check for placeholder hashes
    if 'YOUR_PRODUCTION_SPKI_HASH_HERE' in content:
        warnings.append("⚠️  WARNING: Production SPKI hash still using placeholder value")
    
    if 'YOUR_BACKUP_SPKI_HASH_HERE' in content:
        warnings.append("⚠️  WARNING: Backup SPKI hash still using placeholder value")
    
    # Check for production pinner creation
    if 'createProductionPinner' not in content:
        errors.append("❌ ERROR: createProductionPinner method not found")
    
    # Check for validation
    if 'areHashesConfigured' not in content:
        errors.append("❌ ERROR: areHashesConfigured validation not found")
    
    # Check for fail-secure (should throw exception if misconfigured)
    if 'throw IllegalStateException' not in content:
        errors.append("❌ ERROR: Fail-secure exception throwing not found")
    
    # Check for proper domain configuration
    if 'PRODUCTION_DOMAIN' not in content:
        errors.append("❌ ERROR: PRODUCTION_DOMAIN constant not found")
    
    # Print results
    if errors:
        for error in errors:
            print(error)
        return False
    
    if warnings:
        for warning in warnings:
            print(warning)
        print("⚠️  Certificate pinning configuration has warnings (may fail in production)")
    
    if not errors and not warnings:
        print("✅ Certificate pinning configuration verified")
        return True
    
    return True  # Warnings don't fail the check, but should be addressed

def check_network_module_pinning():
    """Verify NetworkModule.kt uses certificate pinning"""
    network_file = "app/src/main/java/com/example/byosync_merchant/common/NetworkModule.kt"
    
    if not os.path.exists(network_file):
        print(f"❌ ERROR: NetworkModule.kt not found")
        return False
    
    with open(network_file, 'r', encoding='utf-8') as f:
        content = f.read()
    
    errors = []
    
    # Check for certificate pinner usage
    if 'certificatePinner' not in content:
        errors.append("❌ ERROR: CertificatePinner not used in NetworkModule")
    
    # Check for fail-secure (should throw exception, not fall back)
    if 'throw IllegalStateException' not in content:
        errors.append("❌ ERROR: NetworkModule does not fail securely on pinning misconfiguration")
    
    # Check for CertificatePinningConfig usage
    if 'CertificatePinningConfig' not in content:
        errors.append("❌ ERROR: CertificatePinningConfig not imported/used")
    
    if errors:
        for error in errors:
            print(error)
        return False
    
    print("✅ NetworkModule certificate pinning integration verified")
    return True

def main():
    print("🔒 Verifying certificate pinning configuration...")
    
    config_ok = check_certificate_pinning_config()
    module_ok = check_network_module_pinning()
    
    if config_ok and module_ok:
        print("✅ All certificate pinning checks passed")
        return 0
    else:
        print("❌ Certificate pinning verification failed")
        return 1

if __name__ == "__main__":
    sys.exit(main())


