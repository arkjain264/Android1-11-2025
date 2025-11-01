#!/usr/bin/env python3
"""
Certificate Pin Rotation Script
Assists with rotating certificate pins for the ByoSync payment app.

This script helps prepare for certificate rotation by:
1. Generating new SPKI hash from new certificate
2. Providing rotation instructions
3. Validating pin configuration

Usage:
    python scripts/rotate_certificate_pin.py --new-cert <cert_file> [--old-hash <old_hash>]
    python scripts/rotate_certificate_pin.py --host <hostname> [--old-hash <old_hash>]
"""

import sys
import os
import argparse

# Add scripts directory to path for imports
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))

from generate_spki_hash import extract_spki_hash_from_file, extract_spki_hash_from_server

def print_rotation_instructions(new_hash: str, old_hash: str = None):
    """Print step-by-step rotation instructions"""
    print("\n" + "=" * 80)
    print("CERTIFICATE PIN ROTATION INSTRUCTIONS")
    print("=" * 80)
    print()
    
    print("📌 NEW CERTIFICATE SPKI HASH:")
    print(f"   {new_hash}")
    print()
    
    if old_hash:
        print("📌 OLD CERTIFICATE SPKI HASH:")
        print(f"   {old_hash}")
        print()
    
    print("=" * 80)
    print("ROTATION PHASES")
    print("=" * 80)
    print()
    
    print("PHASE 1: ADD NEW PIN (Before Certificate Deployment)")
    print("-" * 80)
    print("1. Update CertificatePinningConfig.kt:")
    print("   - Keep PRODUCTION_SPKI_HASH_1 = current hash")
    print("   - Update PRODUCTION_SPKI_HASH_2 = new hash")
    print(f"   PRODUCTION_SPKI_HASH_2 = \"{new_hash}\"")
    print()
    print("2. Update network_security_config.xml:")
    print("   - Keep first <pin> tag with current hash")
    print("   - Add/update second <pin> tag with new hash")
    print(f"   <pin digest=\"SHA-256\">{new_hash}</pin>")
    print()
    print("3. Deploy app update (both old and new pins will be active)")
    print()
    print("4. Wait for app update to propagate (7-14 days recommended)")
    print()
    
    print("PHASE 2: VALIDATE NEW PIN (After Certificate Deployment)")
    print("-" * 80)
    print("1. Deploy new certificate to server")
    print("2. Verify app connects successfully with new certificate")
    print("3. Monitor error logs for certificate pinning failures")
    print("4. Wait validation period: 7-14 days")
    print()
    
    print("PHASE 3: REMOVE OLD PIN (After Validation Period)")
    print("-" * 80)
    print("1. Update CertificatePinningConfig.kt:")
    print("   - Update PRODUCTION_SPKI_HASH_1 = new hash (from backup)")
    print("   - Remove or keep PRODUCTION_SPKI_HASH_2 for next rotation")
    print(f"   PRODUCTION_SPKI_HASH_1 = \"{new_hash}\"")
    print()
    print("2. Update network_security_config.xml:")
    print("   - Update first <pin> tag with new hash")
    print("   - Keep second <pin> tag for backup")
    print(f"   <pin digest=\"SHA-256\">{new_hash}</pin>")
    print()
    print("3. Deploy app update (old pin removed, new pin active)")
    print()
    print("4. Wait grace period: 30 days before next rotation")
    print()
    
    print("=" * 80)
    print("IMPORTANT NOTES")
    print("=" * 80)
    print("⚠️  During rotation, both old and new pins MUST be active simultaneously")
    print("⚠️  Never remove old pin before new pin is deployed and validated")
    print("⚠️  Monitor certificate pinning failures during rotation")
    print("⚠️  Keep backup hash for seamless future rotations")
    print("✅ This ensures zero downtime and backward compatibility")
    print()

def main():
    parser = argparse.ArgumentParser(
        description='Generate SPKI hash for certificate pin rotation',
        formatter_class=argparse.RawDescriptionHelpFormatter,
        epilog="""
Examples:
  # Generate hash from certificate file
  python scripts/rotate_certificate_pin.py --new-cert server_new.crt --old-hash OLD_HASH

  # Generate hash from server
  python scripts/rotate_certificate_pin.py --host api.byosync.com --old-hash OLD_HASH
  
  # Just generate new hash
  python scripts/rotate_certificate_pin.py --host api.byosync.com
        """
    )
    
    parser.add_argument(
        '--new-cert',
        help='Path to new certificate file (PEM or DER format)'
    )
    parser.add_argument(
        '--host',
        help='Server hostname to fetch new certificate from'
    )
    parser.add_argument(
        '--port',
        type=int,
        default=443,
        help='Server port (default: 443)'
    )
    parser.add_argument(
        '--old-hash',
        help='Old SPKI hash (optional, for rotation instructions)'
    )
    
    args = parser.parse_args()
    
    if not args.new_cert and not args.host:
        parser.print_help()
        sys.exit(1)
    
    try:
        # Generate new SPKI hash
        if args.new_cert:
            print(f"📄 Reading certificate from {args.new_cert}...")
            new_hash = extract_spki_hash_from_file(args.new_cert)
        else:
            print(f"🌐 Connecting to {args.host}:{args.port}...")
            new_hash = extract_spki_hash_from_server(args.host, args.port)
        
        print("\n" + "=" * 80)
        print("NEW CERTIFICATE SPKI HASH")
        print("=" * 80)
        print(new_hash)
        print("=" * 80)
        
        # Print rotation instructions
        print_rotation_instructions(new_hash, args.old_hash)
        
        print("✅ Rotation hash generated successfully!")
        print()
        print("💡 Next steps:")
        print("   1. Follow the rotation phases above")
        print("   2. Update CertificatePinningConfig.kt with new hash")
        print("   3. Update network_security_config.xml with new hash")
        print("   4. Test thoroughly before production deployment")
        
    except Exception as e:
        print(f"❌ Error: {e}", file=sys.stderr)
        sys.exit(1)

if __name__ == '__main__':
    main()

