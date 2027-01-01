package com.recordbook.offline

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

const val ROWS_PER_PAGE = 100

data class CreditLine(
    val id: String = UUID.randomUUID().toString(),
    val product: String,
    val quantity: String = "",
    val amount: Double = 0.0,
    val isCarryForward: Boolean = false
)

data class CreditBill(
    val id: String = UUID.randomUUID().toString(),
    val dateKey: String = todayDateKey(),
    val dateTimeLabel: String = nowDateTimeLabel(),
    val lines: List<CreditLine> = emptyList(),
    val paid: Double = 0.0
) {
    val total: Double get() = lines.filterNot { it.isCarryForward }.sumOf { it.amount }
    val balance: Double get() = total - paid
}

data class Customer(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val bills: List<CreditBill> = emptyList()
) {
    val currentUnpaid: Double
        get() = bills.lastOrNull()?.balance ?: 0.0
}

data class Place(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val customers: List<Customer> = emptyList()
)

data class StockRow(
    val id: String = UUID.randomUUID().toString(),
    val dateKey: String = todayDateKey(),
    val dateLabel: String = todayShortDate(),
    val timeLabel: String = nowTimeLabel(),
    val stock: Int = 0,
    val added: Int = 0,
    val sold: Int = 0
) {
    val left: Int get() = stock + added - sold
}

data class StockProduct(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val rows: List<StockRow> = emptyList()
) {
    val latestLeft: Int get() = rows.lastOrNull { it.dateKey != "__GAP__" }?.left ?: 0
}

data class StockCategory(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val products: List<StockProduct> = emptyList()
)

data class AppData(
    val places: List<Place> = emptyList(),
    val categories: List<StockCategory> = emptyList()
)

fun todayDateKey(): String =
    SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())

fun todayShortDate(): String =
    SimpleDateFormat("dd MMM yy", Locale.getDefault()).format(Date())

fun nowTimeLabel(): String =
    SimpleDateFormat("hh:mm a", Locale.getDefault()).format(Date())

fun nowDateTimeLabel(): String =
    SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault()).format(Date())

fun formatMoney(amount: Double): String {
    return if (amount % 1.0 == 0.0) {
        "₹${amount.toLong()}"
    } else {
        "₹${String.format(Locale.getDefault(), "%.2f", amount)}"
    }
}
