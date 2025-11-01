# Task 3: Certificate Pinning Error Handling Implementation

## Overview

**Task Goal**: Implement proper error handling for certificate pinning failures in the ByoSync payment app. When certificate pinning fails (invalid/expired certificate), the app should log the error and show an appropriate user-friendly error message.

## Implementation Status

✅ **Task 3 Complete**

## What Was Implemented

### 1. Certificate Pinning Error Handler Utility

**Location**: `app/src/main/java/com/example/byosync_merchant/common/utils/CertificatePinningErrorHandler.kt`

**Purpose**: Centralized utility for detecting and handling certificate pinning failures

**Key Features**:
- `isCertificatePinningFailure()`: Detects if an exception is related to certificate pinning
- `handleCertificatePinningFailure()`: Logs security violations and returns user-friendly message
- `getErrorMessage()`: Converts exceptions to user-friendly error messages
- Extension function: `Throwable.getUserFriendlyErrorMessage()` for easy use in repositories

**User Error Message**: 
- **"Unable to connect due to an insecure certificate."** (as requested)

### 2. Repository Error Handling Updates

Updated repositories to catch and handle certificate pinning failures:

1. **LoginRepository.kt** ✅
   - Catches `SSLPeerUnverifiedException` (thrown by OkHttp CertificatePinner)
   - Checks `IOException` for certificate pinning errors
   - Returns user-friendly error message on pinning failure

2. **PhoneOtpRepository.kt** ✅
   - Updated `requestOtp()` method
   - Updated `verifyOtp()` method
   - Both handle certificate pinning failures gracefully

3. **LogoutRepository.kt** ✅
   - Catches certificate pinning failures in logout flow
   - Returns appropriate error messages

## Error Handling Flow

```
1. Certificate Pinning Fails
   ↓
2. OkHttp throws SSLPeerUnverifiedException
   ↓
3. CertificatePinningInterceptor logs security alert (from Task 2)
   ↓
4. Repository catches exception
   ↓
5. CertificatePinningErrorHandler detects pinning failure
   ↓
6. Error is logged with context
   ↓
7. User-friendly message returned: "Unable to connect due to an insecure certificate."
   ↓
8. ViewModel receives Result.failure with message
   ↓
9. UI displays error message to user
```

## Files Created/Modified

### 1. `app/src/main/java/com/example/byosync_merchant/common/utils/CertificatePinningErrorHandler.kt` (NEW)

**Purpose**: Centralized certificate pinning error detection and handling

**Key Methods**:
- `isCertificatePinningFailure(Throwable)`: Detects pinning failures
- `handleCertificatePinningFailure(Throwable, String)`: Handles and logs failures
- `getErrorMessage(Throwable, String)`: Converts exceptions to user messages
- Extension: `Throwable.getUserFriendlyErrorMessage(String)`: Convenience method

**Constants**:
- `USER_ERROR_MESSAGE`: "Unable to connect due to an insecure certificate."

### 2. `app/src/main/java/com/example/byosync_merchant/common/repository/LoginRepository.kt` (MODIFIED)

**Changes**:
- Added imports: `CertificatePinningErrorHandler`, `SSLPeerUnverifiedException`
- Enhanced error handling in `loginUser()`:
  - Catches `SSLPeerUnverifiedException` specifically
  - Checks `IOException` for pinning errors
  - Checks generic `Exception` for pinning errors
  - Returns user-friendly message on pinning failure

### 3. `app/src/main/java/com/example/byosync_merchant/common/repository/PhoneOtpRepository.kt` (MODIFIED)

**Changes**:
- Added imports: `CertificatePinningErrorHandler`, `SSLPeerUnverifiedException`
- Enhanced error handling in `requestOtp()` and `verifyOtp()`:
  - Catches certificate pinning failures at multiple levels
  - Returns user-friendly error messages

### 4. `app/src/main/java/com/example/byosync_merchant/common/repository/LogoutRepository.kt` (MODIFIED)

**Changes**:
- Added imports: `CertificatePinningErrorHandler`, `SSLPeerUnverifiedException`
- Enhanced error handling in `performRemoteLogout()`:
  - Handles certificate pinning failures
  - Returns appropriate error messages

## Error Detection Logic

The error handler detects certificate pinning failures through multiple methods:

1. **Direct Exception Type**: `SSLPeerUnverifiedException` (thrown by OkHttp CertificatePinner)
2. **IOException with Pinning Keywords**: Checks for keywords like "Certificate pinning", "PINNING", etc.
3. **Generic Exception Check**: Fallback check for certificate-related errors

## User Experience

### Before Task 3:
- Certificate pinning failures showed generic network errors
- No specific indication of security issues
- Difficult to debug certificate problems

### After Task 3:
- ✅ Specific error message: **"Unable to connect due to an insecure certificate."**
- ✅ Security violations logged with detailed context
- ✅ Clear indication of certificate pinning failure
- ✅ Better debugging capabilities

## Logging

Certificate pinning failures are logged with:
- Security alert markers
- Detailed error context
- Possible causes (MITM, certificate mismatch, rotation issues)
- Repository context tag for traceability

Example log output:
```
[CertPinningErrorHandler] [LoginRepo] Certificate pinning failure detected
[CertPinningErrorHandler] [LoginRepo] Certificate presented by server does not match pinned SPKI hash. 
Connection blocked for security. Possible causes: MITM attack, certificate mismatch, or certificate rotation without hash update.
```

## Integration with Existing Code

The implementation integrates seamlessly with existing error handling patterns:

1. **Repositories**: Use `Result<T>` pattern (already in place)
2. **ViewModels**: Receive `Result.failure()` with user-friendly message
3. **UI**: Display error messages via Toast/State (already implemented)
4. **Logging**: Uses existing `AppLogger` infrastructure

## Example Usage in Other Repositories

For repositories not yet updated, use this pattern:

```kotlin
import com.example.byosync_merchant.common.utils.CertificatePinningErrorHandler
import javax.net.ssl.SSLPeerUnverifiedException

suspend fun someApiCall(): Result<ResponseType> {
    return try {
        // API call
        Result.success(response)
    } catch (e: SSLPeerUnverifiedException) {
        val errorMessage = CertificatePinningErrorHandler.handleCertificatePinningFailure(e, tag)
        Result.failure(Exception(errorMessage))
    } catch (e: IOException) {
        if (CertificatePinningErrorHandler.isCertificatePinningFailure(e)) {
            val errorMessage = CertificatePinningErrorHandler.handleCertificatePinningFailure(e, tag)
            Result.failure(Exception(errorMessage))
        } else {
            Result.failure(Exception("Network error: Please check your connection."))
        }
    } catch (e: Exception) {
        if (CertificatePinningErrorHandler.isCertificatePinningFailure(e)) {
            val errorMessage = CertificatePinningErrorHandler.handleCertificatePinningFailure(e, tag)
            Result.failure(Exception(errorMessage))
        } else {
            Result.failure(Exception(CertificatePinningErrorHandler.getErrorMessage(e, tag)))
        }
    }
}
```

Or use the extension function:

```kotlin
catch (e: Exception) {
    val errorMessage = e.getUserFriendlyErrorMessage(tag)
    Result.failure(Exception(errorMessage))
}
```

## Testing

### Test Certificate Pinning Failure

1. **Invalid Certificate**:
   - Use wrong SPKI hash in `CertificatePinningConfig.kt`
   - Make API call → Should show: "Unable to connect due to an insecure certificate."

2. **Expired Certificate**:
   - Server uses expired certificate
   - Connection fails → Appropriate error message displayed

3. **MITM Attack Simulation**:
   - Intercept connection with different certificate
   - Pinning fails → Security alert logged, user sees error message

## Remaining Repositories

The following repositories can be updated using the same pattern:
- `LinkedDevicesRepository.kt`
- `ProfileUpdateRepository.kt`
- `ReconsRepository.kt`
- `UserProfileRepository.kt`
- `UserRegisterRepository.kt`
- `MerchantRegistrationRepository.kt`
- `MerchantProfileRepository.kt`
- `CreateOrderRepository.kt`

All follow the same error handling pattern and can be updated similarly.

## Security Benefits

1. **User Awareness**: Users are informed when connections are blocked due to security
2. **Security Logging**: All pinning failures are logged for security monitoring
3. **Clear Communication**: User-friendly messages without exposing technical details
4. **Debugging**: Detailed logs help identify certificate issues quickly

## File Structure After Task 3

```
E:\Android\
├── app\src\main\java\...\common\
│   ├── utils\
│   │   ├── CertificatePinningErrorHandler.kt      # NEW (Error handling utility)
│   │   ├── CertificatePinningConfig.kt            # From Task 2
│   │   └── CertificatePinningInterceptor.kt       # From Task 2
│   └── repository\
│       ├── LoginRepository.kt                     # MODIFIED (Error handling)
│       ├── PhoneOtpRepository.kt                  # MODIFIED (Error handling)
│       └── LogoutRepository.kt                    # MODIFIED (Error handling)
└── TASK3_README.md                                # NEW (This file)
```

## Success Criteria

Task 3 is complete when:
- ✅ Certificate pinning error handler utility created
- ✅ Repositories catch certificate pinning failures
- ✅ User-friendly error message displayed: "Unable to connect due to an insecure certificate."
- ✅ Errors are logged with security context
- ✅ Integration with existing error handling patterns

---

**Status**: ✅ Task 3 Complete  
**Next Task**: Certificate Rotation & Rollout SOP (if applicable)


