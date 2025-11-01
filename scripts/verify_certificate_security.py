#!/usr/bin/env python3
"""
Verify Certificate Security
Checks that no insecure certificates or weak cryptographic algorithms are used
"""

import sys
import os
import re

def check_for_insecure_algorithms():
    """Check codebase for insecure cryptographic algorithms"""
    insecure_patterns = [
        (r'MD5', 'MD5 hash algorithm is insecure'),
        (r'SHA1', 'SHA-1 is deprecated and insecure'),
        (r'DES', 'DES encryption is insecure'),
        (r'RC4', 'RC4 encryption is insecure'),
        (r'SSL', 'SSL protocol is deprecated (should use TLS)'),
    ]
    
    errors = []
    
    # Search in common security-related files
    search_dirs = [
        'app/src/main/java/com/example/byosync_merchant/common',
        'app/src/main/java/com/example/byosync_merchant/merchant/utility',
    ]
    
    for search_dir in search_dirs:
        if not os.path.exists(search_dir):
            continue
            
        for root, dirs, files in os.walk(search_dir):
            for file in files:
                if file.endswith('.kt'):
                    file_path = os.path.join(root, file)
                    try:
                        with open(file_path, 'r', encoding='utf-8') as f:
                            content = f.read()
                            line_num = 0
                            for line in content.split('\n'):
                                line_num += 1
                                for pattern, message in insecure_patterns:
                                    if re.search(pattern, line, re.IGNORECASE):
                                        # Allow comments explaining why not to use
                                        if not line.strip().startswith('//'):
                                            errors.append(
                                                f"❌ ERROR: {file_path}:{line_num} - {message}\n"
                                                f"   {line.strip()}"
                                            )
                    except Exception as e:
                        pass  # Skip files that can't be read
    
    return errors

def check_tls_version_enforcement():
    """Verify TLS 1.3 is enforced and older versions blocked"""
    network_file = "app/src/main/java/com/example/byosync_merchant/common/NetworkModule.kt"
    
    if not os.path.exists(network_file):
        return ["❌ ERROR: NetworkModule.kt not found"]
    
    errors = []
    
    with open(network_file, 'r', encoding='utf-8') as f:
        content = f.read()
    
    # Check for TLS 1.3
    if 'TlsVersion.TLS_1_3' not in content:
        errors.append("❌ ERROR: TLS 1.3 not enforced")
    
    # Check that older TLS versions are not explicitly allowed
    old_versions = ['TLS_1_2', 'TLS_1_1', 'TLS_1_0']
    for version in old_versions:
        if f'TlsVersion.{version}' in content:
            errors.append(f"❌ ERROR: Old TLS version {version} is allowed (should be blocked)")
    
    return errors

def main():
    print("🔒 Verifying certificate security...")
    
    errors = []
    
    # Check for insecure algorithms
    print("  Checking for insecure cryptographic algorithms...")
    algo_errors = check_for_insecure_algorithms()
    errors.extend(algo_errors)
    
    # Check TLS version enforcement
    print("  Checking TLS version enforcement...")
    tls_errors = check_tls_version_enforcement()
    errors.extend(tls_errors)
    
    if errors:
        for error in errors:
            print(error)
        print("❌ Certificate security verification failed")
        return 1
    
    print("✅ Certificate security verified")
    return 0

if __name__ == "__main__":
    sys.exit(main())


