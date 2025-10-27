package com.example.byosync_merchant.user.presentation



import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.example.byosync_merchant.user.navigation.Screen_User


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UserConsentScreen(navController: NavController) {
    var isConsentGiven by remember { mutableStateOf(false) }
    var isTermsAccepted by remember { mutableStateOf(false) }
    var selectedLanguage by remember { mutableStateOf("English") }
    var showAlert by remember { mutableStateOf(false) }

    val languages = listOf("English", "हिन्दी", "Bengali", "Tamil", "Marathi", "Malayalam")
    val scrollState = rememberScrollState()

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        "ByoSync – User Registration Consent & Terms",
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp
                    )
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .verticalScroll(scrollState)
                .background(Color.White)
                .padding(horizontal = 20.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.Start
        ) {
            // Welcome Section
            Text("Welcome to ByoSync", fontSize = 20.sp, fontWeight = FontWeight.SemiBold)
            Text("Your trusted app for secure face-based UPI payments.", color = Color.Gray)

            Spacer(modifier = Modifier.height(12.dp))

            // Language Picker
            Text("Language", fontWeight = FontWeight.Bold, fontSize = 16.sp)
            DropdownMenuLanguage(selectedLanguage, languages) { selectedLanguage = it }

            Divider(modifier = Modifier.padding(vertical = 10.dp))

            // Main content
            ConsentSection(
                title = "Before You Begin",
                content = "Please review and accept our Terms of Service and Data Consent to continue."
            )

            ConsentSection(
                title = "Eligibility",
                content = "You confirm that you are 18 years or older and legally competent to use ByoSync."
            )

            ConsentSection(
                title = "What You Agree To",
                content = """
                • We collect and process your name, mobile number, UPI ID, bank details, and device information to enable payments.
                • We may collect transaction history, device metadata, IP address, and geolocation for fraud prevention and service improvement.
                • If you enable face recognition, we process your biometric data for verification and payment authorization.
                • We may share data with banks, NPCI, payment providers, and verified KYC partners for compliance.
                • Your data is encrypted in transit and at rest, and stored only in India per RBI, NPCI, and government policies.
                • We do not transfer personal data outside India.
            """.trimIndent()
            )

            ConsentSection(
                title = "Identity Verification (KYC / Aadhaar)",
                content = "Verification is performed via CKYC, Video-KYC, PAN validation, or UIDAI-approved flows. Aadhaar numbers or biometrics are not stored."
            )

            ConsentSection(
                title = "What We Need to Provide the Service",
                content = """
                To enable face-based payments and banking-grade security, ByoSync must process:
                • Your biometric data (face template)
                • Your KYC data (PAN/ID)
                • Your device and transaction data
                Without this processing, we cannot provide the service.
            """.trimIndent()
            )

            // ✅ Consent Checkbox
            CheckboxRow(
                text = "I am 18 years or older and I give explicit consent to ByoSync to process my biometric and KYC data for identity verification, compliance, and fraud prevention.",
                checked = isConsentGiven,
                onCheckedChange = { isConsentGiven = it }
            )

            ConsentSection(
                title = "Your Rights & Data Storage",
                content = """
                • You can access, correct, or delete your data anytime.
                • You can withdraw consent anytime, but doing so will deactivate your account.
                • Legally required data will be retained for 7 years before deletion or anonymization.
            """.trimIndent()
            )

            ConsentSection(
                title = "Security & Breach Notice",
                content = """
                We use end-to-end encryption, device binding, and audit logs to protect your data.
                Any data breach will be reported per CERT-In/RBI/NPCI guidelines.
            """.trimIndent()
            )

            ConsentSection(
                title = "Data Localization",
                content = """
                All payment, KYC, and biometric data are stored and processed only in India.
                Any third-party processors are India-based and DPDP Act compliant.
            """.trimIndent()
            )

            ConsentSection(
                title = "Roles & Contacts",
                content = """
                Data Fiduciary: Kavion Intelligence Pvt. Ltd. (“ByoSync”)
                Grievance Officer: info@byosync.com
                Address: 55, NRI Complex, GK-VI, Delhi 110048
                Response within 15 days. Escalate unresolved complaints to the Data Protection Board of India.
            """.trimIndent()
            )

            ConsentSection(
                title = "Quick Summary",
                content = """
                • We process your biometrics and KYC to enable secure face-based UPI payments.
                • Your data stays in India.
                • You can view, correct, or delete it anytime.
                • Withdrawing consent disables your account.
                Help: privacy@byosync.com
            """.trimIndent()
            )

            // ✅ Terms Checkbox
            CheckboxRow(
                text = "I confirm that I am 18 years or older and have read, understood, and agree to the ByoSync Terms & Conditions and Consent to Data Processing.",
                checked = isTermsAccepted,
                onCheckedChange = { isTermsAccepted = it }
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                TextButton(onClick = { showAlert = true }) {
                    Text("Decline", color = Color.Red)
                }

                Button(
                    onClick = {
                        if (isConsentGiven && isTermsAccepted) {
                            navController.navigate(Screen_User.Home.route)
                        } else {
                            showAlert = true
                        }
                    },
                    enabled = isConsentGiven && isTermsAccepted,
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF7D6AFD))
                ) {
                    Text("Accept & Continue", color = Color.White)
                }
            }

            Spacer(modifier = Modifier.height(20.dp))
        }

        if (showAlert) {
            AlertDialog(
                onDismissRequest = { showAlert = false },
                title = { Text("Consent Required") },
                text = { Text("You must provide both consents to continue using ByoSync.") },
                confirmButton = {
                    TextButton(onClick = { showAlert = false }) {
                        Text("OK")
                    }
                }
            )
        }
    }
}


@Composable
fun ConsentSection(title: String, content: String) {
    Text(title, fontWeight = FontWeight.SemiBold, fontSize = 17.sp, color = Color.Black)
    Text(content, fontSize = 14.sp, color = Color.DarkGray)
    Spacer(modifier = Modifier.height(12.dp))
}

@Composable
fun CheckboxRow(text: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(
        verticalAlignment = Alignment.Top,
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
            .toggleable(value = checked, onValueChange = onCheckedChange)
    ) {
        Checkbox(checked = checked, onCheckedChange = null)
        Spacer(modifier = Modifier.width(6.dp))
        Text(text, fontSize = 13.sp)
    }
}

@Composable
fun DropdownMenuLanguage(selected: String, options: List<String>, onSelect: (String) -> Unit) {
    var expanded by remember { mutableStateOf(false) }

    Box {
        OutlinedButton(
            onClick = { expanded = true },
            shape = RoundedCornerShape(8.dp)
        ) {
            Text(selected)
        }

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            options.forEach { language ->
                DropdownMenuItem(
                    text = { Text(language) },
                    onClick = {
                        onSelect(language)
                        expanded = false
                    }
                )
            }
        }
    }
}


@Preview(showBackground = true, showSystemUi = true)
@Composable
fun UserConsentScreenPreview() {
    val navController = rememberNavController()
    UserConsentScreen(navController = navController)
}
