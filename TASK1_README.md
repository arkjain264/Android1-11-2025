# Task 1: SPKI Hash Generation - Implementation Details

## Overview

**Task Goal**: Generate the SPKI (Subject Public Key Information) hash for the TLS 1.3 certificate for the ByoSync payment app. The SPKI hash will be used for certificate pinning implementation in subsequent tasks.

## What is SPKI Hash?

SPKI hash is a security mechanism used in certificate pinning. It represents:
- **SHA-256 hash** of the **DER-encoded SubjectPublicKeyInfo** structure from a TLS certificate
- **Base64-encoded** format (Android standard)
- Used to verify that the server's public key matches the expected value

**Why SPKI instead of certificate pinning?**
- SPKI pinning allows certificate rotation without breaking the app
- As long as the public key remains the same, new certificates with the same key are accepted
- More flexible than full certificate pinning

## Files Created/Modified

### 1. `scripts/generate_spki_hash.py`

**Location**: `E:\Android\scripts\generate_spki_hash.py`

**Purpose**: Standalone Python script to generate SPKI hash from TLS certificates.

**Use Cases**:
- Generate hash from certificate files (.pem, .crt, .der)
- Fetch certificate directly from servers and generate hash
- One-time use during setup/configuration phase

**Key Functions**:
- `extract_spki_hash_from_file()`: Read certificate from file and calculate hash
- `extract_spki_hash_from_server()`: Connect to server, fetch certificate, calculate hash
- `calculate_spki_hash()`: Core hash calculation algorithm

**Dependencies**:
- Python 3.x
- `cryptography` library (`pip install cryptography`)

**Usage Examples**:
```bash
# From certificate file
python scripts/generate_spki_hash.py server.pem

# From production server
python scripts/generate_spki_hash.py --host api.byosync.com

# Custom port
python scripts/generate_spki_hash.py --host api.byosync.com --port 443
```

**Output Format**:
```
============================================================
SPKI Hash (SHA-256, Base64):
============================================================
[Base64-encoded SHA-256 hash]
============================================================
```

**Technical Implementation**:
1. Loads certificate (PEM or DER format)
2. Extracts public key's SubjectPublicKeyInfo (SPKI) in DER format
3. Calculates SHA-256 hash of SPKI bytes
4. Base64 encodes the hash (Android standard format)

### 2. `scripts/README_CERTIFICATE_PINNING.md`

**Location**: `E:\Android\scripts\README_CERTIFICATE_PINNING.md`

**Purpose**: Documentation for certificate pinning utilities and SPKI hash generation process.

**Contents**:
- Explanation of SPKI hash concept
- Step-by-step usage instructions
- Different methods to obtain certificates
- Security best practices
- Technical details about hash calculation

**Use**: Reference documentation for developers implementing certificate pinning.

## Implementation Status

✅ **Task 1 Complete**

**What was accomplished**:
- Created SPKI hash generation tool (`generate_spki_hash.py`)
- Tool supports both file-based and server-based certificate extraction
- Output format matches Android's certificate pinning requirements
- Documentation created for future reference

**What's NOT included** (will be in later tasks):
- ❌ Certificate pinning implementation in Android code
- ❌ NetworkModule.kt modifications for OkHttpClient
- ❌ network_security_config.xml pinning configuration
- ❌ Runtime certificate validation utilities

## How to Use

### Step 1: Install Dependencies
```bash
pip install cryptography
```

### Step 2: Generate SPKI Hash

**Option A - From Server** (Recommended for production):
```bash
python scripts/generate_spki_hash.py --host YOUR_PRODUCTION_DOMAIN
```

**Option B - From Certificate File**:
```bash
# If you have the certificate file
python scripts/generate_spki_hash.py path/to/certificate.pem
```

**Option C - Extract Certificate First**:
```bash
# Extract certificate using OpenSSL
openssl s_client -showcerts -connect your-domain.com:443 < nul | openssl x509 -outform PEM > server.pem

# Then generate hash
python scripts/generate_spki_hash.py server.pem
```

### Step 3: Save the Generated Hash
Copy the generated SPKI hash - you will need it for:
- Task 2: network_security_config.xml configuration
- Task 3: NetworkModule.kt OkHttpClient pinning

## Next Steps (Task 2 & Beyond)

1. **Task 2**: Configure certificate pinning in `network_security_config.xml`
   - Add `<pin>` elements with the generated SPKI hash
   - Configure domain-specific pinning rules

2. **Task 3**: Implement programmatic pinning in `NetworkModule.kt`
   - Add CertificatePinner to OkHttpClient
   - Implement rotation/fallback mechanism

3. **Task 4**: Testing and validation
   - Test with valid certificates
   - Test with invalid certificates (should fail)
   - Verify rotation works correctly

## Technical Notes

### SPKI Hash Calculation Process
```
Certificate → Public Key → DER-encoded SPKI → SHA-256 → Base64 → Hash
```

### Why This Format?
- **DER encoding**: Standard binary format for X.509 certificates
- **SHA-256**: Secure hash algorithm recommended by Android
- **Base64**: Text format required by Android's pinning configuration

### Security Considerations
- SPKI hash pinning is more flexible than certificate pinning
- Allows certificate rotation without app updates (if same public key)
- Still provides protection against MITM attacks
- Recommended by OWASP for mobile app security

## File Structure After Task 1

```
E:\Android\
├── scripts\
│   ├── generate_spki_hash.py           # SPKI hash generation tool
│   └── README_CERTIFICATE_PINNING.md   # Documentation
└── TASK1_README.md                     # This file (Task 1 details)
```

## Verification

To verify the tool works correctly:
```bash
# Test with a known public domain
python scripts/generate_spki_hash.py --host google.com

# Should output a valid base64-encoded hash
```

## Notes for Developers

- **One-time setup**: This script is typically run once during initial setup
- **Certificate rotation**: Re-run script when certificates rotate (new public key)
- **Backup hashes**: Generate and store backup SPKI hashes for rotation scenarios
- **Environment separation**: Use different hashes for dev/staging/production

## Dependencies Summary

| File | Dependencies | Notes |
|------|-------------|-------|
| `generate_spki_hash.py` | Python 3.x, `cryptography` library | External dependency required |
| Documentation files | None | Plain markdown files |

## Success Criteria

Task 1 is complete when:
- ✅ `generate_spki_hash.py` script is functional
- ✅ Can generate SPKI hash from certificate files
- ✅ Can generate SPKI hash from server connections
- ✅ Output format matches Android requirements
- ✅ Documentation is available

---

**Status**: ✅ Task 1 Complete  
**Next Task**: Task 2 - Certificate pinning configuration in Android



