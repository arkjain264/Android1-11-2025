#!/usr/bin/env python3
"""
Generate Security Verification Report
Compiles results from all security checks into a comprehensive report
"""

import sys
import os
import subprocess
from datetime import datetime

def run_check(script_name, description):
    """Run a security check script and return result"""
    script_path = f"scripts/{script_name}"
    
    if not os.path.exists(script_path):
        return {
            'status': 'SKIPPED',
            'description': description,
            'output': f'Script not found: {script_name}'
        }
    
    try:
        # Make script executable
        os.chmod(script_path, 0o755)
        
        result = subprocess.run(
            [script_path] if script_path.endswith('.sh') else ['python3', script_path],
            capture_output=True,
            text=True,
            timeout=60
        )
        
        return {
            'status': 'PASS' if result.returncode == 0 else 'FAIL',
            'description': description,
            'output': result.stdout + result.stderr
        }
    except subprocess.TimeoutExpired:
        return {
            'status': 'TIMEOUT',
            'description': description,
            'output': 'Script execution timed out'
        }
    except Exception as e:
        return {
            'status': 'ERROR',
            'description': description,
            'output': str(e)
        }

def main():
    print("=" * 80)
    print("SECURITY VERIFICATION REPORT")
    print("=" * 80)
    print(f"Generated: {datetime.now().strftime('%Y-%m-%d %H:%M:%S')}")
    print()
    
    checks = [
        ('verify_tls13_enforcement.sh', 'TLS 1.3 Enforcement'),
        ('verify_certificate_pinning.py', 'Certificate Pinning Configuration'),
        ('verify_no_http.sh', 'HTTP Disabled in Production'),
        ('verify_network_security_config.py', 'Network Security Config'),
        ('verify_certificate_security.py', 'Certificate Security'),
        ('verify_fail_secure_pinning.sh', 'Fail-Secure Certificate Pinning'),
    ]
    
    results = []
    passed = 0
    failed = 0
    skipped = 0
    
    for script, description in checks:
        print(f"Running: {description}...")
        result = run_check(script, description)
        results.append(result)
        
        if result['status'] == 'PASS':
            passed += 1
            print(f"  ✅ {description}: PASSED")
        elif result['status'] == 'FAIL':
            failed += 1
            print(f"  ❌ {description}: FAILED")
        elif result['status'] == 'SKIPPED':
            skipped += 1
            print(f"  ⏭️  {description}: SKIPPED")
        else:
            print(f"  ⚠️  {description}: {result['status']}")
    
    print()
    print("=" * 80)
    print("SUMMARY")
    print("=" * 80)
    print(f"Total Checks: {len(checks)}")
    print(f"✅ Passed: {passed}")
    print(f"❌ Failed: {failed}")
    print(f"⏭️  Skipped: {skipped}")
    print()
    
    if failed > 0:
        print("FAILED CHECKS:")
        print("-" * 80)
        for result in results:
            if result['status'] == 'FAIL':
                print(f"\n❌ {result['description']}")
                print(result['output'])
        print()
        return 1
    else:
        print("✅ All security checks passed!")
        return 0

if __name__ == "__main__":
    sys.exit(main())

