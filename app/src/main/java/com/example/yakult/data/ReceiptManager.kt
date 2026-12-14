package com.example.yakult.data

import android.content.Context
import android.content.SharedPreferences
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

data class ReceiptItem(
    val id: Long,
    val date: String,
    val original: Int,
    val mangga: Int,
    val lessSugar: Int,
    val strawberry: Int,
    val totalBottles: Int
)

class ReceiptManager private constructor(context: Context) {
    private val prefs: SharedPreferences = context.applicationContext.getSharedPreferences("yakult_receipts_prefs", Context.MODE_PRIVATE)
    private val gson = Gson()

    private val _receiptsFlow = MutableStateFlow<List<ReceiptItem>>(loadReceipts())
    val receiptsFlow: Flow<List<ReceiptItem>> = _receiptsFlow.asStateFlow()

    private fun loadReceipts(): List<ReceiptItem> {
        val json = prefs.getString("receipts_key", null) ?: return emptyList()
        val type = object : TypeToken<List<ReceiptItem>>() {}.type
        return try {
            gson.fromJson(json, type) ?: emptyList()
        } catch (e: Exception) {
            emptyList()
        }
    }

    fun saveReceipt(date: String, original: Int, mangga: Int, lessSugar: Int, strawberry: Int) {
        val total = original + mangga + lessSugar + strawberry
        val currentList = loadReceipts().toMutableList()
        val newItem = ReceiptItem(
            id = System.currentTimeMillis(),
            date = date,
            original = original,
            mangga = mangga,
            lessSugar = lessSugar,
            strawberry = strawberry,
            totalBottles = total
        )
        currentList.add(0, newItem)
        val json = gson.toJson(currentList)
        prefs.edit().putString("receipts_key", json).apply()
        _receiptsFlow.value = currentList
    }

    fun deleteReceipt(id: Long) {
        val currentList = loadReceipts().toMutableList()
        currentList.removeAll { it.id == id }
        val json = gson.toJson(currentList)
        prefs.edit().putString("receipts_key", json).apply()
        _receiptsFlow.value = currentList
    }

    companion object {
        @Volatile
        private var INSTANCE: ReceiptManager? = null

        fun getInstance(context: Context): ReceiptManager {
            return INSTANCE ?: synchronized(this) {
                val instance = ReceiptManager(context)
                INSTANCE = instance
                instance
            }
        }
    }
}
