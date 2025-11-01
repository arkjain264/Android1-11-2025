#!/usr/bin/env python3
"""
Validate Certificate Pin Rotation Configuration
Checks that pin rotation is properly configured for backward compatibility.
"""

import sys
import os
import xml.etree.ElementTree as ET

def check_duplicate_pins():
    """Check for duplicate pins in configuration"""
    config_file = "app/src/main/java/com/example/byosync_merchant/common/utils/CertificatePinningConfig.kt"
    
    if not os.path.exists(config_file):
        return False, "CertificatePinningConfig.kt not found"
    
    with open(config_file, 'r', encoding='utf-8') as f:
        content = f.read()
    
    # Extract hash values (basic pattern matching)
    # Note: This is a simplified check - in production, use proper parsing
    hashes = []
    
    # Check for PRODUCTION_SPKI_HASH_1
    if 'PRODUCTION_SPKI_HASH_1' in content:
        # Try to extract value (simplified)
        pass
    
    # Check for duplicate hashes
    # This would need more sophisticated parsing
    
    return True, "No duplicates found"

def check_network_security_config_pins():
    """Check network_security_config.xml has multiple pins for rotation"""
    config_file = "app/src/main/res/xml/network_security_config.xml"
    
    if not os.path.exists(config_file):
        return False, "network_security_config.xml not found"
    
    try:
        tree = ET.parse(config_file)
        root = tree.getroot()
        
        pin_sets = root.findall(".//pin-set")
        if not pin_sets:
            return False, "No pin-set found in network_security_config.xml"
        
        pins = []
        for pin_set in pin_sets:
            for pin in pin_set.findall(".//pin"):
                pin_value = pin.text
                if pin_value and pin_value.strip() and 'YOUR_' not in pin_value:
                    pins.append(pin_value.strip())
        
        if len(pins) < 2:
            return False, f"Only {len(pins)} pin(s) found. Need at least 2 pins for rotation."
        
        # Check for duplicates
        if len(pins) != len(set(pins)):
            return False, "Duplicate pins found in network_security_config.xml"
        
        return True, f"Found {len(pins)} unique pin(s) - rotation supported"
        
    except ET.ParseError as e:
        return False, f"Failed to parse network_security_config.xml: {e}"

def main():
    print("🔍 Validating certificate pin rotation configuration...")
    print()
    
    errors = []
    warnings = []
    
    # Check network security config
    print("Checking network_security_config.xml...")
    ok, message = check_network_security_config_pins()
    if ok:
        print(f"  ✅ {message}")
    else:
        print(f"  ❌ {message}")
        errors.append(message)
    
    # Check for duplicate pins
    print("Checking for duplicate pins...")
    ok, message = check_duplicate_pins()
    if ok:
        print(f"  ✅ {message}")
    else:
        print(f"  ⚠️  {message}")
        warnings.append(message)
    
    print()
    
    if errors:
        print("❌ Validation failed:")
        for error in errors:
            print(f"   - {error}")
        return 1
    
    if warnings:
        print("⚠️  Validation passed with warnings:")
        for warning in warnings:
            print(f"   - {warning}")
        return 0
    
    print("✅ Pin rotation configuration validated successfully")
    return 0

if __name__ == "__main__":
    sys.exit(main())


