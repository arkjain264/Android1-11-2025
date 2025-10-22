package com.example.byosync_merchant.merchant.models

data class Transaction(
    val id: String,
    val userName: String,
    val userIcon: String,
    val amount: Double,
    val timestamp: String // ISO 8601 format
)

// Mock data
val mockTransactions = listOf(
    Transaction("1", "Rajat Sharma", "RS", 40.00, "2024-07-20T10:30:00Z"),
    Transaction("2", "Aisha Khan", "AK", 150.50, "2024-07-20T11:05:00Z"),
    Transaction("3", "Vikram Singh", "VS", 75.00, "2024-07-20T12:15:00Z"),
    Transaction("4", "Priya Patel", "PP", 200.00, "2024-07-20T14:00:00Z"),
    Transaction("5", "Suresh Gupta", "SG", 50.25, "2024-07-19T09:45:00Z"),
    Transaction("6", "Neha Reddy", "NR", 300.00, "2024-07-19T15:20:00Z"),
    Transaction("7", "Karan Malhotra", "KM", 85.75, "2024-07-18T18:00:00Z")
)
