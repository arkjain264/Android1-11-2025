# TLS 1.3 + Certificate Pinning - Part 3: Configuration Files & Scripts

## 📋 Table of Contents

1. [network_security_config.xml - Android Security Configuration](#network_security_configxml)
2. [Build Configuration - build.gradle.kts](#build-configuration)
3. [SPKI Hash Generation Script](#spki-hash-generation-script)
4. [Certificate Rotation Scripts](#certificate-rotation-scripts)
5. [Automation Scripts](#automation-scripts)
6. [CI/CD Verification Scripts](#cicd-verification-scripts)
7. [Security Audit Scripts](#security-audit-scripts)

---

## network_security_config.xml - Android Security Configuration

### File Location
```
app/src/main/res/xml/network_security_config.xml
```

### Purpose
**Android system-level network security configuration** that enforces:
- Certificate pinning (declarative)
- Cleartext traffic control
- Trust anchors configuration

### Why This File?
Android allows apps to declare network security policies in XML. This provides:
- **System-level enforcement**: Works for all HTTP clients (not just OkHttp)
- **Declarative configuration**: Easier to read and maintain
- **Defense in depth**: Additional layer beyond programmatic pinning

### Complete Code Explanation

```xml
<?xml version="1.0" encoding="utf-8"?>
<network-security-config>
    <!--
        ===================================================================
        TLS 1.3 ENFORCEMENT & CERTIFICATE PINNING CONFIGURATION
        ===================================================================
        
        IMPORTANT NOTES:
        1. TLS Protocol Version Enforcement:
           - TLS 1.3 is enforced programmatically in NetworkModule.kt via OkHttp ConnectionSpec
           - TLS 1.0 and TLS 1.1 are DISABLED (only TLS 1.3 allowed)
           - This XML file configures certificate pinning and trust anchors
           - Protocol version enforcement must be done programmatically (OkHttp level)
        
        2. Security Policies:
           - Cleartext HTTP is DISABLED for production domains
           - Only HTTPS connections are allowed for production
           - Certificate pinning is enforced for production domain
           - Older TLS versions (1.0, 1.1) are blocked via programmatic enforcement
    -->
```

**What This Comment Section Does**:
- Documents that TLS 1.3 enforcement is programmatic (not in XML)
- Explains security policies
- Provides context for future developers

---

#### Production Domain Configuration

```xml
<!-- ✅ Production Domain: TLS 1.3 + Certificate Pinning + HTTPS Only -->
<domain-config cleartextTrafficPermitted="false">
    <domain includeSubdomains="true">api.byosync.com</domain>
```

**What This Does**:
- **`cleartextTrafficPermitted="false"`**: Disables HTTP (only HTTPS allowed)
- **`includeSubdomains="true"`**: Applies to all subdomains (e.g., api.byosync.com, www.api.byosync.com)
- **Domain**: `api.byosync.com` (production server)

**Why `includeSubdomains="true"`?**
- Ensures all subdomains use same security policy
- Prevents accidentally allowing HTTP on subdomains
- Consistent security across all endpoints

---

#### Certificate Pin Set

```xml
<!-- Certificate Pinning: SPKI-based pinning for security -->
<!-- 
    ⚠️ IMPORTANT: Replace placeholder hashes with actual SPKI hashes before production deployment!
    Generate using: python scripts/generate_spki_hash.py --host api.byosync.com
    
    The app will FAIL to start in production if these hashes are not configured.
    See CertificatePinningConfig.kt for programmatic pinning configuration.
    
    CERTIFICATE PIN ROTATION:
    - Always maintain at least 2 pins (current + backup) for rotation
    - During rotation: Add new pin alongside existing pin (both active)
    - After validation: Remove old pin, keep new pin as primary
    - See TASK6_README.md for detailed rotation procedures
    - Use scripts/rotate_certificate_pin.py for rotation assistance
-->
<pin-set expiration="2025-12-31">
```

**What This Does**:
- **`<pin-set>`**: Defines set of pinned certificates
- **`expiration="2025-12-31"`**: Pin set expires on this date (must update before expiration)

**Why Expiration?**
- Forces periodic review of pin configuration
- Prevents using expired pins
- Ensures pins are updated when certificates rotate

**⚠️ Important**: Update expiration date before it expires!

---

#### Primary Pin

```xml
<!-- 
    Primary SPKI hash - Current active certificate
    Replace with your actual hash from generate_spki_hash.py
    Generate using: python scripts/generate_spki_hash.py --host api.byosync.com
    
    Expected format: Base64-encoded SHA-256 hash (44 characters including padding)
    Example: AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA=
    
    ROTATION: During rotation, this becomes the new certificate after old pin is removed
-->
<pin digest="SHA-256">YOUR_PRODUCTION_SPKI_HASH_HERE</pin>
```

**What This Does**:
- **`digest="SHA-256"`**: Uses SHA-256 hash algorithm
- **`<pin>`**: Defines one pinned certificate hash
- **Value**: Placeholder that must be replaced

**Format**:
- Base64-encoded SHA-256 hash
- Length: 44 characters (with padding) or 43 characters (without)
- Example: `AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA=`

**How to Get**:
```bash
python scripts/generate_spki_hash.py --host api.byosync.com
```

---

#### Backup Pin

```xml
<!-- 
    Backup SPKI hash for certificate rotation
    This allows certificate rotation without app update
    Recommended: Always configure backup hash for seamless certificate rotation
    
    ROTATION STRATEGY:
    1. Before rotation: Keep current certificate hash here
    2. During rotation: Add new certificate hash here (both pins active)
    3. After rotation: Old hash removed, new hash moved to primary position
    
    Always maintain backup hash for next rotation cycle
-->
<pin digest="SHA-256">YOUR_BACKUP_SPKI_HASH_HERE</pin>
</pin-set>
```

**What This Does**:
- **Backup Pin**: Second pinned hash for certificate rotation
- Allows both old and new certificates during rotation
- Prevents app breakage during certificate updates

**Why Two Pins?**
- **Phase 1**: Both pins active, new certificate can be deployed
- **Phase 2**: Both certificates work (old and new)
- **Phase 3**: Remove old pin after validation

---

#### Trust Anchors

```xml
<!-- 
    Trust Anchors: Only trust system certificates
    Combined with pinning, this ensures only valid pinned certificates are accepted
-->
<trust-anchors>
    <certificates src="system" />
</trust-anchors>
```

**What This Does**:
- **`src="system"`**: Trusts Android system certificate store
- Combined with pinning: Certificate must be in system store AND match pinned hash

**Why System Certificates?**
- System store contains trusted CA certificates
- Ensures certificate chain is valid
- Adds additional validation layer

---

#### Development Domains

```xml
<!-- ✅ Development/Testing Domains: Cleartext allowed for local testing -->
<domain-config cleartextTrafficPermitted="true">
    <domain includeSubdomains="true">192.168.1.10</domain>
    <domain includeSubdomains="true">192.168.0.0/16</domain>
    <domain includeSubdomains="true">localhost</domain>
    <domain includeSubdomains="true">10.0.2.2</domain>
    <domain includeSubdomains="true">127.0.0.1</domain>
</domain-config>
```

**What This Does**:
- **`cleartextTrafficPermitted="true"`**: Allows HTTP for these domains
- **Development IPs**: Local development server addresses
- **No Pinning**: These domains don't have pin-set (development only)

**Why Allow Cleartext for Dev?**
- Local dev servers often use HTTP
- Easier development workflow
- Production domains still require HTTPS

**Domains Configured**:
- `192.168.1.10`: Local network IP
- `192.168.0.0/16`: Local network range
- `localhost`: Local machine
- `10.0.2.2`: Android emulator host
- `127.0.0.1`: Loopback address

---

#### Base Configuration

```xml
<!-- ✅ Base Configuration: HTTPS Only for All Other Domains -->
<base-config cleartextTrafficPermitted="false">
    <trust-anchors>
        <!-- Trust Android system certificate store -->
        <certificates src="system" />
    </trust-anchors>
</base-config>
</network-security-config>
```

**What This Does**:
- **Base config**: Applies to all domains not explicitly configured
- **`cleartextTrafficPermitted="false"`**: HTTPS only for all other domains
- **Trust anchors**: System certificates for all domains

**Why Base Config?**
- Provides default security policy
- Any domain not listed requires HTTPS
- Prevents accidental HTTP usage

---

### Configuration Priority

Android applies configurations in this order:

1. **Domain-specific configs** (most specific, highest priority)
   - Production domain (`api.byosync.com`)
   - Development domains (local IPs)

2. **Base config** (least specific, lowest priority)
   - All other domains

**Example**:
- `api.byosync.com` → Uses production domain config (pinning + HTTPS)
- `192.168.1.10` → Uses development config (HTTP allowed)
- `google.com` → Uses base config (HTTPS only, no pinning)

---

## Build Configuration - build.gradle.kts

### File Location
```
app/build.gradle.kts
```

### Purpose
Configures build-time security settings:
- Base URL configuration (HTTPS for prod, HTTP for dev)
- Manifest placeholders (cleartext traffic, backup)
- ProGuard/R8 configuration (code obfuscation)
- Test dependencies

### Key Modifications

#### 1. Base URL Configuration

```kotlin
android {
    defaultConfig {
        // ... other config ...
        
        // ✅ SECURITY: Production uses HTTPS, Development uses HTTP
        buildConfigField("String", "BASE_URL_PROD", "\"https://api.byosync.com\"")
        buildConfigField("String", "BASE_URL_DEV", "\"http://192.168.1.10:7000\"")
    }
}
```

**What This Does**:
- **`BASE_URL_PROD`**: HTTPS URL for production builds
- **`BASE_URL_DEV`**: HTTP URL for development builds
- Accessed via `BuildConfig.BASE_URL_PROD` and `BuildConfig.BASE_URL_DEV`

**Usage in NetworkModule.kt**:
```kotlin
val BASE_URL: String = if (BuildConfig.DEBUG) {
    BuildConfig.BASE_URL_DEV  // HTTP for local dev
} else {
    BuildConfig.BASE_URL_PROD // HTTPS for production
}
```

**Why BuildConfig?**
- Compile-time constants (no runtime overhead)
- Different values for debug vs release
- Prevents accidental HTTP in production

---

#### 2. Manifest Placeholders

```kotlin
android {
    defaultConfig {
        // ... other config ...
        
        // ✅ SECURITY: Control cleartext traffic and backup via manifest placeholders
        manifestPlaceholders["useCleartextTraffic"] = "false"
        manifestPlaceholders["allowBackup"] = "false"
    }
    
    buildTypes {
        debug {
            // Development: Allow cleartext and backup for easier development
            manifestPlaceholders["useCleartextTraffic"] = "true"
            manifestPlaceholders["allowBackup"] = "true"
        }
        release {
            // Production: Disable cleartext and backup for security
            manifestPlaceholders["useCleartextTraffic"] = "false"
            manifestPlaceholders["allowBackup"] = "false"
        }
    }
}
```

**What This Does**:
- **`useCleartextTraffic`**: Controls HTTP traffic permission
- **`allowBackup`**: Controls app backup permission
- Different values for debug vs release

**Usage in AndroidManifest.xml**:
```xml
<application
    android:usesCleartextTraffic="${useCleartextTraffic}"
    android:allowBackup="${allowBackup}">
```

**Why Manifest Placeholders?**
- Different security policies for debug vs release
- Prevents accidental insecure configuration
- Easier to manage security settings

---

#### 3. Code Obfuscation

```kotlin
buildTypes {
    release {
        // ✅ SECURITY: Enable code obfuscation
        isMinifyEnabled = true
        isShrinkResources = true
        proguardFiles(
            getDefaultProguardFile("proguard-android-optimize.txt"),
            "proguard-rules.pro"
        )
    }
}
```

**What This Does**:
- **`isMinifyEnabled = true`**: Enables ProGuard/R8 code obfuscation
- **`isShrinkResources = true`**: Removes unused resources
- **ProGuard rules**: Custom obfuscation rules

**Why Code Obfuscation?**
- Makes reverse engineering harder
- Protects sensitive code (like pinning logic)
- Reduces APK size
- Required for production security

---

#### 4. Test Dependencies

```kotlin
dependencies {
    // ... other dependencies ...
    
    // Certificate pinning test dependencies
    androidTestImplementation(libs.mockwebserver)
    androidTestImplementation(libs.okhttp.tls)
}
```

**What This Does**:
- **`mockwebserver`**: Creates mock HTTPS servers for testing
- **`okhttp-tls`**: Generates test certificates

**Why Test Dependencies?**
- Enables testing certificate pinning
- Creates controlled test environment
- Validates pinning implementation

---

## SPKI Hash Generation Script

### File Location
```
scripts/generate_spki_hash.py
```

### Purpose
**Generates SPKI hash from TLS certificates** for certificate pinning configuration.

### Why This Script?
You need SPKI hashes to configure certificate pinning. This script automates the process of:
- Extracting certificate from server
- Calculating SPKI hash
- Outputting in Android-compatible format

### Complete Code Explanation

#### 1. Hash Calculation Function

```python
def calculate_spki_hash(cert: x509.Certificate) -> str:
    """Calculate SHA-256 hash of DER-encoded SubjectPublicKeyInfo (SPKI)."""
    try:
        # Get the public key
        public_key = cert.public_key()
        
        # Serialize public key to DER-encoded SubjectPublicKeyInfo
        spki_der = public_key.public_bytes(
            encoding=serialization.Encoding.DER,
            format=serialization.PublicFormat.SubjectPublicKeyInfo
        )
        
        # Calculate SHA-256 hash
        hash_bytes = hashlib.sha256(spki_der).digest()
        
        # Base64 encode (Android format)
        hash_b64 = base64.b64encode(hash_bytes).decode('utf-8')
        
        return hash_b64
    except Exception as e:
        raise ValueError(f"Failed to calculate SPKI hash: {e}")
```

**What This Does**:
1. **Gets Public Key**: Extracts public key from certificate
2. **DER Encodes SPKI**: Converts to DER-encoded SubjectPublicKeyInfo format
3. **SHA-256 Hash**: Calculates SHA-256 hash of SPKI bytes
4. **Base64 Encode**: Encodes hash in Base64 (Android standard)

**Why This Format?**
- **DER**: Standard binary format for certificates
- **SHA-256**: Secure hash algorithm (recommended by Android)
- **Base64**: Text format required by Android pinning configuration

**Output Format**:
```
AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA=
```

---

#### 2. Extract Hash from File

```python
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
```

**What This Does**:
1. **Reads File**: Opens certificate file in binary mode
2. **Detects Format**: Checks if PEM or DER format
3. **Parses Certificate**: Loads certificate using cryptography library
4. **Calculates Hash**: Calls `calculate_spki_hash()` function

**Supported Formats**:
- **PEM**: Text format with `-----BEGIN CERTIFICATE-----`
- **DER**: Binary format

**Why Both Formats?**
- Different servers/certificates use different formats
- Script handles both automatically
- Makes it easier to use

---

#### 3. Extract Hash from Server

```python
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
```

**What This Does**:
1. **Creates SSL Context**: Uses default SSL context (trusts system CAs)
2. **Connects to Server**: Creates TCP connection to host:port
3. **Performs TLS Handshake**: Wraps socket with SSL/TLS
4. **Gets Certificate**: Retrieves server's certificate
5. **Calculates Hash**: Calls `calculate_spki_hash()` function

**Why Connect Directly?**
- Gets certificate from live server
- Most reliable method (no file needed)
- Ensures hash matches actual production certificate

**Process**:
```
Python Script
    ↓
Connect to api.byosync.com:443
    ↓
TLS Handshake
    ↓
Server sends certificate
    ↓
Extract public key
    ↓
Calculate SPKI hash
    ↓
Output: AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA=
```

---

### Usage Examples

#### From Server (Recommended)
```bash
python scripts/generate_spki_hash.py --host api.byosync.com
```

**Output**:
```
============================================================
SPKI Hash (SHA-256, Base64):
============================================================
AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA=
============================================================
```

#### From Certificate File
```bash
python scripts/generate_spki_hash.py server_cert.pem
```

#### Custom Port
```bash
python scripts/generate_spki_hash.py --host api.byosync.com --port 8443
```

---

## Certificate Rotation Scripts

### 1. rotate_certificate_pin.py

#### File Location
```
scripts/rotate_certificate_pin.py
```

#### Purpose
**Assists with certificate pin rotation** by:
- Generating new SPKI hash
- Providing step-by-step rotation instructions
- Validating rotation configuration

#### Key Features

```python
def print_rotation_instructions(new_hash: str, old_hash: str = None):
    """Print step-by-step rotation instructions"""
    print("\n" + "=" * 80)
    print("CERTIFICATE PIN ROTATION INSTRUCTIONS")
    print("=" * 80)
    
    print("PHASE 1: ADD NEW PIN (Pre-Deployment)")
    print("-" * 80)
    print("1. Update CertificatePinningConfig.kt:")
    print("   - Keep PRODUCTION_SPKI_HASH_1 = current hash")
    print("   - Update PRODUCTION_SPKI_HASH_2 = new hash")
    print(f"   PRODUCTION_SPKI_HASH_2 = \"{new_hash}\"")
    
    print("2. Update network_security_config.xml:")
    print("   - Keep first <pin> tag with current hash")
    print("   - Add/update second <pin> tag with new hash")
    print(f"   <pin digest=\"SHA-256\">{new_hash}</pin>")
    
    # ... more phases ...
```

**What This Does**:
- Generates comprehensive rotation instructions
- Provides code snippets for each phase
- Explains validation steps
- Documents timeline

**Usage**:
```bash
python scripts/rotate_certificate_pin.py --host api.byosync.com --old-hash OLD_HASH
```

---

### 2. validate_pin_rotation.py

#### File Location
```
scripts/validate_pin_rotation.py
```

#### Purpose
**Validates certificate pin rotation configuration**:
- Checks for multiple pins
- Validates no duplicates
- Ensures backward compatibility

#### Key Features

```python
def validate_pin_configuration():
    """Validate pin rotation configuration"""
    # Read CertificatePinningConfig.kt
    # Check for multiple SPKI hashes
    # Validate hash format
    # Check for duplicates
    # Ensure rotation support
```

**What This Does**:
- Verifies rotation configuration is correct
- Prevents rotation issues
- Validates before deployment

**Usage**:
```bash
python scripts/validate_pin_rotation.py
```

---

## Automation Scripts

### 1. automate_certificate_rotation.py

#### File Location
```
scripts/automate_certificate_rotation.py
```

#### Purpose
**Comprehensive automation** for certificate rotation:
- Hash generation and validation
- Rotation plan generation
- Code snippets generation
- Validation checklist
- Failover test scenarios
- Rotation report generation

#### Key Classes

```python
class CertificateRotationAutomation:
    """Automates certificate pin rotation with validation and failover testing"""
    
    def __init__(self, old_hash: str, new_hash: str, domain: str = "api.byosync.com"):
        self.old_hash = old_hash.strip()
        self.new_hash = new_hash.strip()
        self.domain = domain
    
    def validate_hashes(self) -> bool:
        """Validate SPKI hashes are properly formatted"""
        # Checks length, format, uniqueness
    
    def generate_rotation_plan(self) -> dict:
        """Generate a detailed rotation plan"""
        # 4-phase rotation plan with timelines
    
    def generate_code_snippets(self) -> dict:
        """Generate code snippets for rotation"""
        # Ready-to-use code for each phase
    
    def generate_validation_checklist(self) -> dict:
        """Generate validation checklist for each phase"""
        # Comprehensive checklist
    
    def generate_failover_test_scenarios(self) -> dict:
        """Generate test scenarios for failover validation"""
        # 6 critical test scenarios
```

**Usage**:
```bash
python scripts/automate_certificate_rotation.py \
    --old-cert old_cert.pem \
    --new-cert new_cert.pem
```

**Output Files**:
- `certificate_rotation_log.json`: JSON log
- `certificate_rotation_report.txt`: Comprehensive report

---

## CI/CD Verification Scripts

### 1. verify_tls13_enforcement.sh

#### File Location
```
scripts/verify_tls13_enforcement.sh
```

#### Purpose
**Verifies TLS 1.3 enforcement** in NetworkModule.kt

#### What It Checks

```bash
#!/bin/bash
# Verifies TLS 1.3 enforcement in NetworkModule.kt

if grep -q "TlsVersion.TLS_1_3" "app/src/main/java/com/example/byosync_merchant/common/NetworkModule.kt"; then
    echo "✅ TLS 1.3 enforcement found"
else
    echo "❌ TLS 1.3 enforcement NOT found"
    exit 1
fi

if grep -q "connectionSpecs" "app/src/main/java/com/example/byosync_merchant/common/NetworkModule.kt"; then
    echo "✅ ConnectionSpec configured"
else
    echo "❌ ConnectionSpec NOT configured"
    exit 1
fi
```

**What This Does**:
- Searches for TLS 1.3 configuration
- Verifies ConnectionSpec is applied
- Exits with error code if not found

**Why Shell Script?**
- Fast execution
- Easy to integrate in CI/CD
- Clear pass/fail output

---

### 2. verify_certificate_pinning.py

#### File Location
```
scripts/verify_certificate_pinning.py
```

#### Purpose
**Verifies certificate pinning configuration**

#### What It Checks

```python
def verify_certificate_pinning():
    """Verify certificate pinning configuration"""
    # Check CertificatePinningConfig.kt
    # - createProductionPinner() method exists
    # - areHashesConfigured() validation exists
    # - Fail-secure exception throwing
    
    # Check NetworkModule.kt
    # - CertificatePinner configured
    # - Fail-secure behavior
    
    # Warns on placeholder hashes (doesn't fail)
```

**What This Does**:
- Validates pinning implementation
- Checks fail-secure behavior
- Warns on placeholders
- Fails if misconfigured

---

### 3. verify_no_http.sh

#### File Location
```
scripts/verify_no_http.sh
```

#### Purpose
**Verifies HTTP is disabled in production**

#### What It Checks

```bash
# Check BASE_URL_PROD uses HTTPS
if grep -q 'BASE_URL_PROD.*https://' "app/build.gradle.kts"; then
    echo "✅ Production URL uses HTTPS"
else
    echo "❌ Production URL does NOT use HTTPS"
    exit 1
fi

# Check NetworkModule uses BuildConfig.BASE_URL_PROD
if grep -q "BuildConfig.BASE_URL_PROD" "app/src/main/java/com/example/byosync_merchant/common/NetworkModule.kt"; then
    echo "✅ NetworkModule uses BuildConfig.BASE_URL_PROD"
else
    echo "❌ NetworkModule does NOT use BuildConfig.BASE_URL_PROD"
    exit 1
fi
```

**What This Does**:
- Verifies production uses HTTPS
- Checks BuildConfig configuration
- Validates NetworkModule uses correct URL

---

### 4. generate_security_report.py

#### File Location
```
scripts/generate_security_report.py
```

#### Purpose
**Generates comprehensive security report** by running all verification scripts

#### What It Does

```python
def generate_security_report():
    """Generate comprehensive security report"""
    checks = [
        ('verify_tls13_enforcement.sh', 'TLS 1.3 Enforcement'),
        ('verify_certificate_pinning.py', 'Certificate Pinning'),
        ('verify_no_http.sh', 'HTTP Disabled'),
        ('verify_network_security_config.py', 'Network Security Config'),
        ('verify_certificate_security.py', 'Certificate Security'),
        ('verify_fail_secure_pinning.sh', 'Fail-Secure Pinning'),
    ]
    
    results = {}
    for script, name in checks:
        try:
            result = subprocess.run(['bash', script] if script.endswith('.sh') else ['python', script],
                                  capture_output=True, text=True)
            results[name] = {
                'status': 'PASS' if result.returncode == 0 else 'FAIL',
                'output': result.stdout
            }
        except Exception as e:
            results[name] = {'status': 'ERROR', 'output': str(e)}
    
    # Generate report
    print("=" * 80)
    print("SECURITY VERIFICATION REPORT")
    print("=" * 80)
    for name, result in results.items():
        print(f"{name}: {result['status']}")
        if result['status'] == 'FAIL':
            print(result['output'])
    print("=" * 80)
```

**What This Does**:
- Runs all verification scripts
- Collects results
- Generates summary report
- Highlights failures

**Usage**:
```bash
python scripts/generate_security_report.py
```

**Output**:
```
================================================================================
SECURITY VERIFICATION REPORT
================================================================================
TLS 1.3 Enforcement: PASS
Certificate Pinning: PASS
HTTP Disabled: PASS
Network Security Config: PASS
Certificate Security: PASS
Fail-Secure Pinning: PASS
================================================================================
```

---

## Security Audit Scripts

### 1. security_audit_certificate_pinning.py

#### File Location
```
scripts/security_audit_certificate_pinning.py
```

#### Purpose
**Comprehensive security audit** of certificate pinning implementation

#### Audit Areas

```python
class SecurityAudit:
    def audit_network_module(self):
        """Audit NetworkModule.kt for security issues"""
        # Checks:
        # - Fail-secure mechanism
        # - Debug mode bypass
        # - TLS 1.3 enforcement
        # - Certificate pinner configuration
        # - Insecure fallback patterns
    
    def audit_pinning_config(self):
        """Audit CertificatePinningConfig.kt"""
        # Checks:
        # - Hash validation
        # - Placeholder detection
        # - Exception throwing
        # - Rotation manager fallback
    
    def audit_pinning_interceptor(self):
        """Audit CertificatePinningInterceptor.kt"""
        # Checks:
        # - Exception detection
        # - Information leakage prevention
        # - Error message sanitization
    
    # ... more audit methods ...
```

**What This Does**:
- Audits all certificate pinning files
- Checks for security vulnerabilities
- Validates fail-secure behavior
- Prevents information leakage
- Generates comprehensive report

**Output**:
- `security_audit_report.txt`: Human-readable report
- `security_audit_report.json`: JSON data for analysis

**Usage**:
```bash
python scripts/security_audit_certificate_pinning.py
```

---

### 2. run_security_tests.sh

#### File Location
```
scripts/run_security_tests.sh
```

#### Purpose
**Runs all security tests** with detailed logging

#### What It Does

```bash
#!/bin/bash
# Comprehensive Security Testing Script

# Step 1: Run security audit
python scripts/security_audit_certificate_pinning.py

# Step 2: Run unit tests
./gradlew test --tests "*CertificateRotationManagerTest*"

# Step 3: Run instrumented tests (if device available)
if adb devices | grep -q "device$"; then
    ./gradlew connectedAndroidTest --tests "*CertificatePinningSecurityAuditTest*"
fi

# Step 4: Generate summary report
# Creates test_summary_[timestamp].txt
```

**What This Does**:
- Runs security audit
- Runs unit tests
- Runs instrumented tests (if device connected)
- Generates comprehensive summary

**Output Files**:
- `security_test_logs/audit_[timestamp].log`
- `security_test_logs/unit_tests_[timestamp].log`
- `security_test_logs/instrumented_tests_[timestamp].log`
- `security_test_logs/test_summary_[timestamp].txt`

**Usage**:
```bash
bash scripts/run_security_tests.sh
```

---

## Summary of Configuration & Scripts

### Configuration Files

| File | Purpose | Key Features |
|------|---------|--------------|
| **network_security_config.xml** | Android security config | Declarative pinning, Cleartext control |
| **build.gradle.kts** | Build configuration | Base URLs, Manifest placeholders, ProGuard |

### Scripts Overview

| Script | Purpose | Output |
|--------|---------|--------|
| **generate_spki_hash.py** | Generate SPKI hash | Base64 hash |
| **rotate_certificate_pin.py** | Rotation instructions | Step-by-step guide |
| **validate_pin_rotation.py** | Validate rotation config | Validation results |
| **automate_certificate_rotation.py** | Full automation | Rotation plan, report |
| **verify_*.sh/.py** | CI/CD verification | Pass/fail status |
| **generate_security_report.py** | Security report | Comprehensive report |
| **security_audit_certificate_pinning.py** | Security audit | Audit report |
| **run_security_tests.sh** | Test runner | Test logs, summary |

---

## Next Steps

Continue to:
- **README_PART4_TESTING_AND_SECURITY.md** - Testing strategies and security audit
- **README_PART5_USAGE_AND_BEST_PRACTICES.md** - Usage guide and best practices

---

**Part 3 Complete** ✅  
**Next**: Part 4 - Testing and Security


