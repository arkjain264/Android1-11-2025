#!/usr/bin/env python3
"""
Verify Network Security Configuration
Checks that network_security_config.xml has proper security settings
"""

import sys
import xml.etree.ElementTree as ET
import os

def verify_network_security_config():
    """Verify network_security_config.xml has proper security configuration"""
    config_file = "app/src/main/res/xml/network_security_config.xml"
    
    if not os.path.exists(config_file):
        print(f"❌ ERROR: network_security_config.xml not found")
        return False
    
    try:
        tree = ET.parse(config_file)
        root = tree.getroot()
    except ET.ParseError as e:
        print(f"❌ ERROR: Failed to parse network_security_config.xml: {e}")
        return False
    
    errors = []
    warnings = []
    
    # Check for production domain configuration
    production_domains = root.findall(".//domain-config[@cleartextTrafficPermitted='false']")
    if not production_domains:
        errors.append("❌ ERROR: No domain-config with cleartextTrafficPermitted='false' found")
    
    # Check for pin-set configuration
    pin_sets = root.findall(".//pin-set")
    if not pin_sets:
        warnings.append("⚠️  WARNING: No pin-set found in network_security_config.xml")
    else:
        for pin_set in pin_sets:
            pins = pin_set.findall(".//pin")
            if not pins:
                warnings.append("⚠️  WARNING: pin-set found but no pins defined")
            else:
                for pin in pins:
                    digest = pin.get('digest', '')
                    if digest != 'SHA-256':
                        errors.append(f"❌ ERROR: Pin uses digest '{digest}' instead of SHA-256")
                    
                    pin_value = pin.text
                    if not pin_value or 'YOUR_PRODUCTION_SPKI_HASH_HERE' in pin_value:
                        warnings.append("⚠️  WARNING: Pin still using placeholder value")
    
    # Check base-config disables cleartext
    base_config = root.find(".//base-config[@cleartextTrafficPermitted='false']")
    if base_config is None:
        errors.append("❌ ERROR: base-config does not disable cleartext traffic")
    
    # Check trust-anchors
    trust_anchors = root.findall(".//trust-anchors")
    if not trust_anchors:
        errors.append("❌ ERROR: No trust-anchors configured")
    else:
        for ta in trust_anchors:
            certificates = ta.findall(".//certificates[@src='system']")
            if not certificates:
                errors.append("❌ ERROR: trust-anchors does not use system certificates")
    
    # Print results
    if errors:
        for error in errors:
            print(error)
        return False
    
    if warnings:
        for warning in warnings:
            print(warning)
        print("⚠️  Network security configuration has warnings")
    
    if not errors and not warnings:
        print("✅ Network security configuration verified")
        return True
    
    return True  # Warnings don't fail the check

def main():
    print("🔒 Verifying network security configuration...")
    
    if verify_network_security_config():
        print("✅ Network security configuration check passed")
        return 0
    else:
        print("❌ Network security configuration verification failed")
        return 1

if __name__ == "__main__":
    sys.exit(main())


