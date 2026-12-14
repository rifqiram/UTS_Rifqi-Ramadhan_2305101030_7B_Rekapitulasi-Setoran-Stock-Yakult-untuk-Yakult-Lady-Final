package com.example.yakult.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.yakult.data.ReceiptItem
import com.example.yakult.data.ReceiptManager
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

class YakultViewModel(application: Application) : AndroidViewModel(application) {
    private val receiptManager = ReceiptManager.getInstance(application)

    val allReceipts: StateFlow<List<ReceiptItem>> = receiptManager.receiptsFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val totalBottlesSum: StateFlow<Int> = allReceipts.map { list ->
        list.sumOf { it.totalBottles }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = 0
    )

    val receiptCount: StateFlow<Int> = allReceipts.map { list ->
        list.size
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = 0
    )

    fun insertReceipt(date: String, original: Int, mangga: Int, lessSugar: Int, strawberry: Int) {
        receiptManager.saveReceipt(date, original, mangga, lessSugar, strawberry)
    }

    fun deleteReceipt(id: Long) {
        receiptManager.deleteReceipt(id)
    }
}
