# Certificate Pinning - SPKI Hash Generation

This directory contains utilities to generate SPKI (Subject Public Key Information) hashes for TLS certificate pinning in the ByoSync payment app.

## What is SPKI Hash?

SPKI hash is the SHA-256 hash of the DER-encoded SubjectPublicKeyInfo structure from a TLS certificate, base64-encoded. It's used for certificate pinning to ensure the app only connects to servers with the expected public key.

## Tools

### Python Script: `generate_spki_hash.py`

**Purpose**: Generate SPKI hash from TLS certificates for certificate pinning configuration.

**Features**:
- Extract SPKI hash from certificate files (PEM or DER format)
- Fetch certificate directly from servers via TLS handshake
- Output base64-encoded SHA-256 hash ready for Android pinning
- Cross-platform support (Windows, Linux, Mac)

**Prerequisites**:
```bash
pip install cryptography
```

**Usage**:
```bash
# From certificate file (PEM or DER format)
python scripts/generate_spki_hash.py server.crt
python scripts/generate_spki_hash.py server.pem

# From server (fetches certificate automatically)
python scripts/generate_spki_hash.py --host api.byosync.com
python scripts/generate_spki_hash.py --host api.byosync.com --port 443
```

**Example Output**:
```
============================================================
SPKI Hash (SHA-256, Base64):
============================================================
AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA=
============================================================

✅ Successfully generated SPKI hash for certificate pinning

💡 Use this hash in your Android network_security_config.xml:
   <pin digest="SHA-256">AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA=</pin>
```

## Getting Your Certificate

### Option 1: From Server (Production)
If your production server is accessible:
```bash
python scripts/generate_spki_hash.py --host your-production-domain.com
```

### Option 2: From Certificate File
If you have the certificate file:
```bash
# PEM format
python scripts/generate_spki_hash.py server.pem

# DER format
python scripts/generate_spki_hash.py server.der
```

### Option 3: Extract from Server Manually

**Windows (PowerShell/CMD):**
```cmd
openssl s_client -showcerts -connect your-domain.com:443 < nul | openssl x509 -outform PEM > server.pem
python scripts\generate_spki_hash.py server.pem
```

**Linux/Mac:**
```bash
openssl s_client -showcerts -connect your-domain.com:443 < /dev/null | \
  openssl x509 -outform PEM > server.pem
python scripts/generate_spki_hash.py server.pem
```

## Next Steps

After generating the SPKI hash:

1. **Save the hash** - Keep it securely, you'll need it for the next steps
2. **Update network_security_config.xml** - Add pinning configuration (Task 2)
3. **Update NetworkModule.kt** - Implement certificate pinning in OkHttpClient (Task 3)
4. **Test thoroughly** - Ensure the app works with pinned certificates

## Important Notes

- **Backup Hash**: Always maintain a backup/fallback hash for certificate rotation
- **Certificate Rotation**: Plan for certificate expiration and rotation
- **Development vs Production**: Use different pinning configurations for dev/prod
- **Multiple Pins**: It's recommended to pin at least 2 certificates (current + backup)

## Security Considerations

- Never commit the actual certificate files to the repository
- Store SPKI hashes securely
- Rotate certificates before expiration
- Test certificate pinning in staging before production rollout

## File Structure

```
scripts/
└── generate_spki_hash.py     # SPKI hash generation tool
```

## Technical Details

The SPKI hash calculation process:
1. Extract the public key from the X.509 certificate
2. Get the DER-encoded SubjectPublicKeyInfo structure
3. Calculate SHA-256 hash of the SPKI bytes
4. Base64 encode the hash (Android format)

This hash is then used in Android's certificate pinning configuration to ensure only certificates with matching public keys are accepted.



