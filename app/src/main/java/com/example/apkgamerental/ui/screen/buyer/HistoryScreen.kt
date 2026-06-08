package com.example.apkgamerental.ui.screen.buyer

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.apkgamerental.ui.components.GlassCard
import com.example.apkgamerental.ui.components.NeonButton
import com.example.apkgamerental.ui.theme.DarkBackground
import com.example.apkgamerental.ui.theme.NeonBlue
import com.example.apkgamerental.ui.theme.SuccessGreen
import com.example.apkgamerental.ui.theme.TextPrimary
import com.example.apkgamerental.ui.theme.TextSecondary
import com.example.apkgamerental.ui.theme.WarningYellow
import com.example.apkgamerental.viewmodel.RentalViewModel
import java.text.SimpleDateFormat
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistoryScreen(
    userId: Int,
    rentalViewModel: RentalViewModel
) {
    val rentals by rentalViewModel.userRentals.collectAsState()

    LaunchedEffect(userId) {
        rentalViewModel.loadUserRentals(userId)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Riwayat Transaksi", fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = DarkBackground,
                    titleContentColor = TextPrimary
                )
            )
        },
        containerColor = DarkBackground
    ) { paddingValues ->
        if (rentals.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentAlignment = Alignment.Center
            ) {
                Text("Belum ada riwayat transaksi.", color = Color.Gray)
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                items(rentals) { rental ->
                    GlassCard {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = rental.productName,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = TextPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = rental.productPlatform.uppercase(),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = NeonBlue
                                )
                            }
                            
                            val statusColor = when(rental.status.lowercase()) {
                                "pending" -> WarningYellow
                                "active" -> SuccessGreen
                                else -> TextSecondary
                            }
                            
                            Box(
                                modifier = Modifier
                                    .background(statusColor.copy(alpha = 0.2f), RoundedCornerShape(8.dp))
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = rental.status.uppercase(),
                                    color = statusColor,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Pembayaran:", color = Color.Gray, style = MaterialTheme.typography.bodySmall)
                            Text(rental.paymentMethod, color = TextPrimary, style = MaterialTheme.typography.bodySmall)
                        }

                        if (rental.notes.isNotEmpty()) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Catatan:", color = Color.Gray, style = MaterialTheme.typography.bodySmall)
                                Text(rental.notes, color = TextPrimary, style = MaterialTheme.typography.bodySmall)
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))
                        
                        val dateFormat = SimpleDateFormat("dd MMM yyyy, HH:mm", Locale("id", "ID"))
                        Text(
                            text = dateFormat.format(rental.timestamp),
                            color = Color.Gray,
                            style = MaterialTheme.typography.labelSmall,
                            modifier = Modifier.align(Alignment.End)
                        )

                        if (rental.status.lowercase() == "active" && rental.productUrl.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(16.dp))
                            val context = LocalContext.current
                            NeonButton(
                                text = if (rental.productPlatform == "android") "BUKA DI GITHUB" else "MAINKAN DI ITCH.IO",
                                onClick = {
                                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(rental.productUrl))
                                    context.startActivity(intent)
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}
