package com.example.byosync_merchant.user.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import coil.compose.AsyncImage
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun TransactionHistoryScreen(navController: NavController) {
    var query by remember { mutableStateOf("") }
    var selectedFilter by remember { mutableStateOf(TxFilter.ALL) }

    val filteredData = remember(query, selectedFilter) {
        sampleTx.filter {
            val matchesFilter = when (selectedFilter) {
                TxFilter.ALL -> true
                TxFilter.INCOMING -> it.amount > 0
                TxFilter.OUTGOING -> it.amount < 0
            }
            val matchesQuery = query.isEmpty() ||
                    it.title.contains(query, true) ||
                    it.subtitle.contains(query, true)
            matchesFilter && matchesQuery
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        // Background color
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFF4B548D))
        )

        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Top
        ) {
            Spacer(modifier = Modifier.height(18.dp))
            // Top bar
            Text(
                text = "Transactions",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    color = Color.White.copy(alpha = 0.7f)
                ),
                modifier = Modifier.padding(horizontal = 16.dp)
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Summary cards
            Row(
                modifier = Modifier
                    .padding(horizontal = 16.dp)
                    .fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                SummaryCard(title = "Balance", value = "$1,240")
                SummaryCard(title = "This Month", value = "-$260", negative = true)
            }

            Spacer(modifier = Modifier.height(18.dp))

            // White sheet
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp))
                    .background(Color.White)
            ) {
                Column(modifier = Modifier.fillMaxSize()) {
                    // Filters
                    Row(
                        modifier = Modifier
                            .horizontalScroll(rememberScrollState())
                            .padding(top = 16.dp, start = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        TxFilter.values().forEach { filter ->
                            FilterChip(
                                title = filter.title,
                                isSelected = selectedFilter == filter
                            ) { selectedFilter = filter }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Search bar
                    OutlinedTextField(
                        value = query,
                        onValueChange = { query = it },
                        placeholder = { Text("Search transactions") },
                        modifier = Modifier
                            .padding(horizontal = 16.dp)
                            .fillMaxWidth(),
                        singleLine = true,
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.ArrowDownward,
                                contentDescription = null,
                                tint = Color.Black.copy(alpha = 0.3f)
                            )
                        },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = Color.Black.copy(alpha = 0.04f),
                            unfocusedContainerColor = Color.Black.copy(alpha = 0.04f),
                            unfocusedBorderColor = Color.Transparent,
                            focusedBorderColor = Color.Transparent
                        ),
                        shape = RoundedCornerShape(12.dp)
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // Transaction list
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(filteredData) { tx ->
                            TransactionRow(tx)
                        }
                        item { Spacer(modifier = Modifier.height(24.dp)) }
                    }
                }
            }
        }
    }
}

// ---------------- COMPONENTS ---------------- //

@Composable
fun SummaryCard(
    title: String,
    value: String,
    negative: Boolean = false,
    modifier: Modifier = Modifier
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(6.dp),
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .background(Color.White.copy(alpha = 0.9f))
            .padding(vertical = 14.dp, horizontal = 12.dp)
    ) {
        Text(
            text = title,
            fontSize = MaterialTheme.typography.labelSmall.fontSize,
            color = Color.Black.copy(alpha = 0.6f)
        )
        Text(
            text = value,
            fontWeight = FontWeight.Bold,
            color = if (negative) Color.Red else Color.Black
        )
    }
}


@Composable
fun FilterChip(
    title: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val chipBrush: Brush =
        if (isSelected) {
            Brush.horizontalGradient(
                listOf(Color(0xFF4B548D), Color(0xFF6A7FF7))
            )
        } else {
            SolidColor(Color.Black.copy(alpha = 0.05f))
        }

    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(chipBrush) // <-- always Brush
            .clickable(onClick = onClick) // <-- needs foundation.clickable import
            .padding(horizontal = 14.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.bodySmall.copy(
                fontWeight = FontWeight.SemiBold,
                color = if (isSelected) Color.White else Color.Black.copy(alpha = 0.8f)
            )
        )
    }
}


@Composable
fun TransactionRow(tx: TxItem) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(Color.White)
            .padding(12.dp)
    ) {
        // Avatar or icon
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .background(Color.Gray.copy(alpha = 0.12f)),
            contentAlignment = Alignment.Center
        ) {
            if (tx.imageName != null) {
                AsyncImage(
                    model = tx.imageName,
                    contentDescription = null,
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape),
                    contentScale = ContentScale.Crop
                )
            } else {
                val icon = if (tx.amount > 0) Icons.Default.ArrowDownward else Icons.Default.ArrowUpward
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = Color.Black.copy(alpha = 0.7f)
                )
            }
        }

        Spacer(modifier = Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = tx.title,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black
                )
                Spacer(modifier = Modifier.weight(1f))
                Text(
                    text = tx.amount.formattedCurrency(),
                    fontWeight = FontWeight.Bold,
                    color = if (tx.amount > 0) Color(0xFF1EB980) else Color.Red
                )
            }

            Spacer(modifier = Modifier.height(2.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = tx.subtitle,
                    fontSize = MaterialTheme.typography.labelSmall.fontSize,
                    color = Color.Black.copy(alpha = 0.5f)
                )
                Text(
                    text = " • ",
                    color = Color.Black.copy(alpha = 0.3f)
                )
                Text(
                    text = tx.dateString,
                    fontSize = MaterialTheme.typography.labelSmall.fontSize,
                    color = Color.Black.copy(alpha = 0.5f)
                )
            }
        }
    }
}

// ---------------- DATA ---------------- //

enum class TxFilter(val title: String) {
    ALL("All"),
    INCOMING("Incoming"),
    OUTGOING("Outgoing")
}

data class TxItem(
    val title: String,
    val subtitle: String,
    val amount: Double,
    val date: Date,
    val imageName: String? = null
) {
    val dateString: String
        get() = SimpleDateFormat("MMM d", Locale.getDefault()).format(date)
}

private val sampleTx = listOf(
    TxItem("Spotify", "Subscription", -9.99, Date(System.currentTimeMillis() - 86400000L), null),
    TxItem("Lana Del Ray", "Payment", -25.00, Date(System.currentTimeMillis() - 86400000L * 2), null),
    TxItem("Refund • Apple", "Wallet", 5.00, Date(System.currentTimeMillis() - 86400000L * 3), null),
    TxItem("Weekend", "Payment", -12.40, Date(System.currentTimeMillis() - 86400000L * 6), null),
    TxItem("Salary", "Incoming", 1200.00, Date(System.currentTimeMillis() - 86400000L * 8), null),
)

fun Double.formattedCurrency(): String {
    val nf = NumberFormat.getCurrencyInstance(Locale.US)
    nf.maximumFractionDigits = 2
    return nf.format(this)
}

@Preview(showBackground = true)
@Composable
fun TransactionScreenPreview() {
    val navController = rememberNavController()
    TransactionHistoryScreen(navController = navController)
}
