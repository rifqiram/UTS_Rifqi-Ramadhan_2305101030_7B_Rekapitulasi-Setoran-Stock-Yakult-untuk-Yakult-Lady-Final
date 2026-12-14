package com.example.yakult.ui.screens

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.yakult.R
import com.example.yakult.ui.theme.*
import com.example.yakult.utils.PdfGenerator
import com.example.yakult.viewmodel.YakultViewModel
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun CetakPdfScreen(
    viewModel: YakultViewModel = viewModel()
) {
    val context = LocalContext.current
    val dbReceipts by viewModel.allReceipts.collectAsState()
    val totalBottlesSum by viewModel.totalBottlesSum.collectAsState()
    val receiptCount by viewModel.receiptCount.collectAsState()

    val localeId = Locale.forLanguageTag("id-ID")
    val symbols = DecimalFormatSymbols(localeId).apply { groupingSeparator = '.' }
    val decimalFormat = DecimalFormat("#,###", symbols)

    val displayTotal = totalBottlesSum
    val displayCount = receiptCount
    val totalFormatted = decimalFormat.format(displayTotal.toLong())

    val receiptsToPrint = dbReceipts
    val isEnabled = receiptsToPrint.isNotEmpty()

    val reportYear = remember(dbReceipts) {
        if (dbReceipts.isNotEmpty()) {
            val oldest = dbReceipts.last()
            val regex = Regex("\\d{4}")
            regex.find(oldest.date)?.value ?: SimpleDateFormat("yyyy", Locale.getDefault()).format(Date())
        } else {
            SimpleDateFormat("yyyy", Locale.getDefault()).format(Date())
        }
    }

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
            Text(
                text = "Cetak Riwayat PDF",
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "Unduh laporan rekapitulasi penerimaan stok",
                fontSize = 14.sp,
                color = TextSecondary
            )

            Spacer(modifier = Modifier.height(20.dp))

            // Summary Preview Card
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = SurfaceLight),
                border = BorderStroke(1.dp, BorderColor),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(text = "Ringkasan Laporan", fontSize = 14.sp, color = TextSecondary)
                        Text(text = reportYear, fontSize = 14.sp, color = TextSecondary, fontWeight = FontWeight.Medium)
                    }

                    Spacer(modifier = Modifier.height(12.dp))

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
                            text = "$displayCount Total Kali Penerimaan",
                            fontSize = 14.sp,
                            color = TextPrimary,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Print Button
            Button(
                onClick = {
                    if (isEnabled) {
                        PdfGenerator.generateReceiptPdf(context, receiptsToPrint)
                    } else {
                        Toast.makeText(context, "Belum ada data penerimaan untuk dicetak", Toast.LENGTH_SHORT).show()
                    }
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = PrimaryRed,
                    disabledContainerColor = PrimaryRed.copy(alpha = 0.5f)
                ),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_clipboard),
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Cetak & Unduh PDF",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }

            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "File PDF akan disimpan ke folder Dokumen perangkat Anda.",
                fontSize = 13.sp,
                color = TextSecondary
            )
        }
    }
}
