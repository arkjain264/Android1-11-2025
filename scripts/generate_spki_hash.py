#!/usr/bin/env python3
"""
SPKI Hash Generator for TLS Certificate Pinning

This script generates the SHA-256 hash of the Subject Public Key Information (SPKI)
from a TLS certificate. The hash is used for certificate pinning in Android.

Usage:
    python generate_spki_hash.py <certificate_file>              # From certificate file
    python generate_spki_hash.py --host <hostname> [--port <port>]  # From server

Output format: Base64-encoded SHA-256 hash of DER-encoded SPKI
"""

import sys
import ssl
import socket
import hashlib
import base64
import argparse
from cryptography import x509
from cryptography.hazmat.primitives import serialization
from cryptography.hazmat.backends import default_backend


def extract_spki_hash_from_file(cert_path: str) -> str:
    """Extract SPKI hash from a certificate file (PEM or DER format)."""
    try:
        with open(cert_path, 'rb') as f:
            cert_data = f.read()
        
        # Try PEM format first
        try:
            if cert_path.endswith('.pem') or b'BEGIN CERTIFICATE' in cert_data:
                cert = x509.load_pem_x509_certificate(cert_data, default_backend())
            else:
                # Try DER format
                cert = x509.load_der_x509_certificate(cert_data, default_backend())
        except Exception:
            # Fallback: try DER if PEM fails
            cert = x509.load_der_x509_certificate(cert_data, default_backend())
        
        return calculate_spki_hash(cert)
    
    except FileNotFoundError:
        raise FileNotFoundError(f"Certificate file not found: {cert_path}")
    except Exception as e:
        raise ValueError(f"Failed to parse certificate file: {e}")


def extract_spki_hash_from_server(host: str, port: int = 443) -> str:
    """Extract SPKI hash from a remote server's certificate."""
    try:
        context = ssl.create_default_context()
        with socket.create_connection((host, port), timeout=10) as sock:
            with context.wrap_socket(sock, server_hostname=host) as ssock:
                der_cert = ssock.getpeercert(binary_form=True)
                cert = x509.load_der_x509_certificate(der_cert, default_backend())
                return calculate_spki_hash(cert)
    except Exception as e:
        raise ConnectionError(f"Failed to connect to {host}:{port}: {e}")


def calculate_spki_hash(cert: x509.Certificate) -> str:
    """Calculate SHA-256 hash of the certificate's SPKI."""
    # Extract the public key's SubjectPublicKeyInfo (SPKI) in DER format
    spki_bytes = cert.public_key().public_bytes(
        encoding=serialization.Encoding.DER,
        format=serialization.PublicFormat.SubjectPublicKeyInfo
    )
    
    # Calculate SHA-256 hash
    sha256_hash = hashlib.sha256(spki_bytes).digest()
    
    # Base64 encode (Android format)
    base64_hash = base64.b64encode(sha256_hash).decode('utf-8')
    
    return base64_hash


def main():
    parser = argparse.ArgumentParser(
        description='Generate SPKI hash for TLS certificate pinning in Android',
        formatter_class=argparse.RawDescriptionHelpFormatter,
        epilog="""
Examples:
  python generate_spki_hash.py server.crt
  python generate_spki_hash.py server.pem
  python generate_spki_hash.py --host api.byosync.com
  python generate_spki_hash.py --host api.byosync.com --port 443
        """
    )
    
    parser.add_argument(
        'cert_file',
        nargs='?',
        help='Path to certificate file (PEM or DER format)'
    )
    parser.add_argument(
        '--host',
        help='Server hostname to fetch certificate from'
    )
    parser.add_argument(
        '--port',
        type=int,
        default=443,
        help='Server port (default: 443)'
    )
    
    args = parser.parse_args()
    
    try:
        if args.host:
            print(f"Connecting to {args.host}:{args.port}...")
            spki_hash = extract_spki_hash_from_server(args.host, args.port)
        elif args.cert_file:
            print(f"Reading certificate from {args.cert_file}...")
            spki_hash = extract_spki_hash_from_file(args.cert_file)
        else:
            parser.print_help()
            sys.exit(1)
        
        print("\n" + "=" * 60)
        print("SPKI Hash (SHA-256, Base64):")
        print("=" * 60)
        print(spki_hash)
        print("=" * 60)
        print("\n✅ Successfully generated SPKI hash for certificate pinning")
        print("\n💡 Use this hash in your Android network_security_config.xml:")
        print(f'   <pin digest="SHA-256">{spki_hash}</pin>')
        
    except Exception as e:
        print(f"❌ Error: {e}", file=sys.stderr)
        sys.exit(1)


if __name__ == '__main__':
    main()


