package com.example.yakult.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.yakult.R
import com.example.yakult.data.ReceiptItem
import com.example.yakult.ui.theme.*
import com.example.yakult.viewmodel.YakultViewModel
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale

@Composable
fun RiwayatPenerimaanScreen(
    viewModel: YakultViewModel = viewModel(),
    onBerandaClick: () -> Unit,
    onBantuanClick: () -> Unit,
    onLihatDetailClick: (String) -> Unit
) {
    val dbReceipts by viewModel.allReceipts.collectAsState()
    val totalBottlesSum by viewModel.totalBottlesSum.collectAsState()
    val receiptCount by viewModel.receiptCount.collectAsState()

    val localeId = Locale.forLanguageTag("id-ID")
    val symbols = DecimalFormatSymbols(localeId).apply { groupingSeparator = '.' }
    val decimalFormat = DecimalFormat("#,###", symbols)

    val displayTotal = totalBottlesSum
    val displayCount = receiptCount

    val totalFormatted = decimalFormat.format(displayTotal.toLong())

    var expandedMap by remember { mutableStateOf(mapOf<Long, Boolean>()) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundLight)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            // Header
            Text(
                text = "Riwayat Penerimaan",
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "Daftar stok Yakult yang diterima",
                fontSize = 14.sp,
                color = TextSecondary
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Monthly Summary Card
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = SurfaceLight),
                border = BorderStroke(1.dp, BorderColor),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text(text = "Ringkasan Bulan Ini", fontSize = 14.sp, color = TextSecondary)
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = totalFormatted,
                            fontSize = 32.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(PillBackground)
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = "Botol",
                                color = PrimaryRed,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    HorizontalDivider(modifier = Modifier.padding(vertical = 14.dp), color = BorderColor)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_delivery_truck),
                            contentDescription = null,
                            tint = PrimaryRed,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "$displayCount Kali Penerimaan",
                            fontSize = 14.sp,
                            color = TextPrimary,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "Daftar Penerimaan",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )
            Spacer(modifier = Modifier.height(12.dp))

            if (dbReceipts.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 40.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Belum ada riwayat penerimaan stok",
                        fontSize = 14.sp,
                        color = TextSecondary
                    )
                }
            } else {
                dbReceipts.forEach { receipt ->
                    val isExpanded = expandedMap[receipt.id] ?: (receipt.id == dbReceipts.first().id)
                    ReceiptCardItem(
                        receipt = receipt,
                        isExpanded = isExpanded,
                        onToggleExpand = {
                            expandedMap = expandedMap.toMutableMap().apply {
                                this[receipt.id] = !isExpanded
                            }
                        },
                        onLihatDetail = {
                            onLihatDetailClick(receipt.date)
                        },
                        onDelete = {
                            viewModel.deleteReceipt(receipt.id)
                        }
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
fun ReceiptCardItem(
    receipt: ReceiptItem,
    isExpanded: Boolean,
    onToggleExpand: () -> Unit,
    onLihatDetail: () -> Unit,
    onDelete: () -> Unit
) {
    var showDeleteDialog by remember { mutableStateOf(false) }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text(text = "Hapus Riwayat", fontWeight = FontWeight.Bold) },
            text = { Text(text = "Apakah Anda yakin ingin menghapus data penerimaan tanggal ${receipt.date}?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteDialog = false
                        onDelete()
                    }
                ) {
                    Text(text = "Hapus", color = PrimaryRed, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text(text = "Batal", color = TextSecondary)
                }
            }
        )
    }

    val localeId = Locale.forLanguageTag("id-ID")
    val symbols = DecimalFormatSymbols(localeId).apply { groupingSeparator = '.' }
    val decimalFormat = DecimalFormat("#,###", symbols)

    val totalF = decimalFormat.format(receipt.totalBottles.toLong())
    val origF = decimalFormat.format(receipt.original.toLong())
    val manggaF = decimalFormat.format(receipt.mangga.toLong())
    val lessSugarF = decimalFormat.format(receipt.lessSugar.toLong())
    val strawberryF = decimalFormat.format(receipt.strawberry.toLong())

    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceLight),
        border = BorderStroke(1.dp, BorderColor),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onToggleExpand() }
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(text = receipt.date, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(text = "$totalF Botol", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = PrimaryRed)
                }
                Icon(
                    painter = painterResource(id = R.drawable.ic_arrow_back),
                    contentDescription = "Expand",
                    tint = TextSecondary,
                    modifier = Modifier
                        .size(24.dp)
                        .background(Color.Transparent)
                )
            }

            if (isExpanded) {
                Spacer(modifier = Modifier.height(12.dp))
                HorizontalDivider(color = BorderColor)
                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "Rincian Varian Produk:",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextSecondary
                )
                Spacer(modifier = Modifier.height(8.dp))

                VariantRow(name = "Yakult Original", qty = "$origF Botol")
                VariantRow(name = "Yakult Mangga", qty = "$manggaF Botol")
                VariantRow(name = "Yakult Less Sugar", qty = "$lessSugarF Botol")
                VariantRow(name = "Yakult Strawberry", qty = "$strawberryF Botol")

                Spacer(modifier = Modifier.height(14.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Lihat Detail",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = PrimaryRed,
                        modifier = Modifier.clickable { onLihatDetail() }
                    )

                    Text(
                        text = "Hapus",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = PrimaryRed,
                        modifier = Modifier.clickable { showDeleteDialog = true }
                    )
                }
            }
        }
    }
}

@Composable
fun VariantRow(name: String, qty: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = name, fontSize = 14.sp, color = TextSecondary)
        Text(text = qty, fontSize = 14.sp, color = TextPrimary, fontWeight = FontWeight.Medium)
    }
}
