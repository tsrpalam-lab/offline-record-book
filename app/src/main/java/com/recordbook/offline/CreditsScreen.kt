package com.recordbook.offline

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private const val CREDIT_SHEET_LINES = 500
private const val CREDIT_GAP_TAG = "__GAP__"

@Composable
fun CreditsTab(
    places: List<Place>,
    onUpdatePlaces: (List<Place>) -> Unit
) {
    var selectedPlaceId by remember { mutableStateOf<String?>(null) }
    var selectedCustomerId by remember { mutableStateOf<String?>(null) }

    val selectedPlace = places.find { it.id == selectedPlaceId }
    val selectedCustomer = selectedPlace?.customers?.find { it.id == selectedCustomerId }

    when {
        selectedPlace != null && selectedCustomer != null -> {
            CreditPaperSheetScreen(
                placeName = selectedPlace.name,
                customer = selectedCustomer,
                onBack = { selectedCustomerId = null },
                onUpdateCustomer = { updated ->
                    val newPlaces = places.map { p ->
                        if (p.id == selectedPlace.id) {
                            p.copy(customers = p.customers.map { c -> if (c.id == updated.id) updated else c })
                        } else p
                    }
                    onUpdatePlaces(newPlaces)
                }
            )
        }

        selectedPlace != null -> {
            CustomersListScreen(
                place = selectedPlace,
                onBack = { selectedPlaceId = null },
                onSelectCustomer = { selectedCustomerId = it.id },
                onUpdatePlace = { updated ->
                    onUpdatePlaces(places.map { if (it.id == updated.id) updated else it })
                }
            )
        }

        else -> {
            PlacesListScreen(
                places = places,
                onSelectPlace = { selectedPlaceId = it.id },
                onUpdatePlaces = onUpdatePlaces
            )
        }
    }
}

@Composable
private fun PlacesListScreen(
    places: List<Place>,
    onSelectPlace: (Place) -> Unit,
    onUpdatePlaces: (List<Place>) -> Unit
) {
    var showAddDialog by remember { mutableStateOf(false) }
    var newPlaceName by remember { mutableStateOf("") }
    var placeToDelete by remember { mutableStateOf<Place?>(null) }

    Column(modifier = Modifier.fillMaxSize().background(T3Theme.BgWhite)) {
        RegisterTopBar(
            title = "Credit Book",
            subtitle = "Places",
            onBack = null,
            trailing = {
                Button(
                    onClick = { newPlaceName = ""; showAddDialog = true },
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(containerColor = T3Theme.BrandTeal, contentColor = Color.White),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Place", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(places, key = { it.id }) { place ->
                val placeUnpaid = place.customers.sumOf { it.currentUnpaid.coerceAtLeast(0.0) }
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = T3Theme.CardSoft,
                    border = BorderStroke(1.dp, T3Theme.BorderSoft),
                    modifier = Modifier.fillMaxWidth().clickable { onSelectPlace(place) }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 15.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(place.name, fontSize = 17.sp, fontWeight = FontWeight.Bold, color = T3Theme.BrandDark)
                            Spacer(Modifier.height(2.dp))
                            Text(
                                "${place.customers.size} people • Due ${formatMoney(placeUnpaid)}",
                                fontSize = 12.sp,
                                color = if (placeUnpaid > 0) T3Theme.DueRed else T3Theme.InkMuted
                            )
                        }
                        IconButton(onClick = { placeToDelete = place }, modifier = Modifier.size(32.dp)) {
                            Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Color(0xFF9FB2C0), modifier = Modifier.size(18.dp))
                        }
                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = "Open", tint = T3Theme.BrandTeal)
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text("Add Place") },
            text = {
                OutlinedTextField(
                    value = newPlaceName,
                    onValueChange = { newPlaceName = it },
                    label = { Text("Place name") },
                    singleLine = true
                )
            },
            confirmButton = {
                Button(onClick = {
                    val trimmed = newPlaceName.trim()
                    if (trimmed.isNotEmpty()) {
                        onUpdatePlaces(places + Place(name = trimmed))
                        showAddDialog = false
                    }
                }) { Text("Add") }
            },
            dismissButton = { TextButton(onClick = { showAddDialog = false }) { Text("Cancel") } }
        )
    }

    placeToDelete?.let { target ->
        AlertDialog(
            onDismissRequest = { placeToDelete = null },
            title = { Text("Delete ${target.name}?") },
            text = { Text("This removes ${target.name} and all its customers.") },
            confirmButton = {
                Button(
                    colors = ButtonDefaults.buttonColors(containerColor = T3Theme.DueRed),
                    onClick = {
                        onUpdatePlaces(places.filterNot { it.id == target.id })
                        placeToDelete = null
                    }
                ) { Text("Delete") }
            },
            dismissButton = { TextButton(onClick = { placeToDelete = null }) { Text("Cancel") } }
        )
    }
}

@Composable
private fun CustomersListScreen(
    place: Place,
    onBack: () -> Unit,
    onSelectCustomer: (Customer) -> Unit,
    onUpdatePlace: (Place) -> Unit
) {
    var search by remember { mutableStateOf("") }
    var showAddDialog by remember { mutableStateOf(false) }
    var newCustomerName by remember { mutableStateOf("") }
    var customerToDelete by remember { mutableStateOf<Customer?>(null) }

    val filtered = remember(place.customers, search) {
        if (search.isBlank()) place.customers
        else place.customers.filter { it.name.contains(search.trim(), ignoreCase = true) }
    }

    Column(modifier = Modifier.fillMaxSize().background(T3Theme.BgWhite)) {
        RegisterTopBar(
            title = place.name,
            subtitle = "${place.customers.size} customers",
            onBack = onBack,
            trailing = {
                Button(
                    onClick = { newCustomerName = ""; showAddDialog = true },
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(containerColor = T3Theme.BrandTeal, contentColor = Color.White),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp)
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Name", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        )

        OutlinedTextField(
            value = search,
            onValueChange = { search = it },
            placeholder = { Text("Search customer name...", color = T3Theme.InkMuted) },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = T3Theme.BrandTeal) },
            singleLine = true,
            shape = RoundedCornerShape(50),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = Color.White,
                unfocusedContainerColor = T3Theme.CardSoft,
                focusedBorderColor = T3Theme.BrandTeal,
                unfocusedBorderColor = T3Theme.BorderSoft
            ),
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp)
        )

        if (filtered.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("No customers yet. Tap + Name to add.", color = T3Theme.InkMuted)
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(filtered, key = { it.id }) { cust ->
                    val unpaid = cust.currentUnpaid
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = T3Theme.CardSoft,
                        border = BorderStroke(1.dp, T3Theme.BorderSoft),
                        modifier = Modifier.fillMaxWidth().clickable { onSelectCustomer(cust) }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 13.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(cust.name, fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = T3Theme.BrandDark, modifier = Modifier.weight(1f))
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = if (unpaid > 0) Color(0xFFFDECEA) else Color(0xFFE8F5E9)
                            ) {
                                Text(
                                    if (unpaid > 0) formatMoney(unpaid) else "₹0",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (unpaid > 0) T3Theme.DueRed else T3Theme.PaidGreen,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                            Spacer(Modifier.width(4.dp))
                            IconButton(onClick = { customerToDelete = cust }, modifier = Modifier.size(30.dp)) {
                                Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Color(0xFF9FB2C0), modifier = Modifier.size(18.dp))
                            }
                            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = "Open", tint = T3Theme.BrandTeal)
                        }
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text("Add Customer") },
            text = {
                OutlinedTextField(
                    value = newCustomerName,
                    onValueChange = { newCustomerName = it },
                    label = { Text("Customer name") },
                    singleLine = true
                )
            },
            confirmButton = {
                Button(onClick = {
                    val trimmed = newCustomerName.trim()
                    if (trimmed.isNotEmpty()) {
                        onUpdatePlace(place.copy(customers = place.customers + Customer(name = trimmed)))
                        showAddDialog = false
                    }
                }) { Text("Add") }
            },
            dismissButton = { TextButton(onClick = { showAddDialog = false }) { Text("Cancel") } }
        )
    }

    customerToDelete?.let { target ->
        AlertDialog(
            onDismissRequest = { customerToDelete = null },
            title = { Text("Remove ${target.name}?") },
            text = { Text("This deletes the customer name and all their records.") },
            confirmButton = {
                Button(
                    colors = ButtonDefaults.buttonColors(containerColor = T3Theme.DueRed),
                    onClick = {
                        onUpdatePlace(place.copy(customers = place.customers.filterNot { it.id == target.id }))
                        customerToDelete = null
                    }
                ) { Text("Remove") }
            },
            dismissButton = { TextButton(onClick = { customerToDelete = null }) { Text("Cancel") } }
        )
    }
}

@Composable
private fun CreditPaperSheetScreen(
    placeName: String,
    customer: Customer,
    onBack: () -> Unit,
    onUpdateCustomer: (Customer) -> Unit
) {
    var showDeleteAllDialog by remember { mutableStateOf(false) }

    // Single continuous credit sheet stored as bills[0]; automatically inserts 2-line gap on a new day
    val activeBill = customer.bills.lastOrNull() ?: CreditBill(
        dateKey = todayDateKey(),
        dateTimeLabel = nowDateTimeLabel(),
        lines = emptyList(),
        paid = 0.0
    )

    val allLines = activeBill.lines
    val totalLines = maxOf(CREDIT_SHEET_LINES, allLines.size + 50)

    val saveBill: (CreditBill) -> Unit = { updated ->
        val newBills = if (customer.bills.isEmpty()) listOf(updated)
        else customer.bills.dropLast(1) + updated
        onUpdateCustomer(customer.copy(bills = newBills))
    }

    val updateLine: (Int, String?, String?, Double?) -> Unit = { idx, newProd, newQty, newAmt ->
        val mutable = allLines.toMutableList()
        if (idx < mutable.size && mutable[idx].quantity != CREDIT_GAP_TAG) {
            val cur = mutable[idx]
            mutable[idx] = cur.copy(
                product = newProd ?: cur.product,
                quantity = newQty ?: cur.quantity,
                amount = newAmt ?: cur.amount
            )
            saveBill(activeBill.copy(lines = mutable))
        } else {
            val today = todayDateKey()
            // New day gap of 2 blank lines + carry unpaid amount if any
            if (activeBill.dateKey != today && mutable.isNotEmpty()) {
                val carryDue = activeBill.balance
                repeat(2) {
                    mutable.add(CreditLine(product = "", quantity = CREDIT_GAP_TAG, amount = 0.0))
                }
                mutable.add(
                    CreditLine(
                        product = "— ${todayShortDate()}, ${nowTimeLabel()} —",
                        quantity = "",
                        amount = 0.0,
                        isCarryForward = false
                    )
                )
                if (carryDue > 0.0) {
                    mutable.add(
                        CreditLine(
                            product = "Unpaid amount",
                            quantity = "-",
                            amount = carryDue,
                            isCarryForward = true
                        )
                    )
                }
            }
            mutable.add(
                CreditLine(
                    product = newProd ?: "",
                    quantity = newQty ?: "",
                    amount = newAmt ?: 0.0
                )
            )
            saveBill(activeBill.copy(dateKey = today, dateTimeLabel = nowDateTimeLabel(), lines = mutable))
        }
    }

    Column(modifier = Modifier.fillMaxSize().background(Color.White)) {
        RegisterTopBar(
            title = customer.name,
            subtitle = "$placeName • Due ${formatMoney(activeBill.balance)}",
            onBack = onBack,
            trailing = {
                if (customer.bills.isNotEmpty()) {
                    TextButton(onClick = { showDeleteAllDialog = true }) {
                        Text("Delete All", color = T3Theme.DueRed, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                }
            }
        )

        // Full-Screen Header Row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min)
                .background(Color(0xFFE9F3F9)),
            verticalAlignment = Alignment.CenterVertically
        ) {
            SheetHeader("#", Modifier.width(34.dp))
            PaperVRule(T3Theme.MarginRed, 1.2.dp)
            SheetHeader("Product / Note", Modifier.weight(1.9f), TextAlign.Start)
            PaperVRule(T3Theme.PaperColRule)
            SheetHeader("Qty", Modifier.weight(0.75f))
            PaperVRule(T3Theme.PaperColRule)
            SheetHeader("Amount", Modifier.weight(0.95f), TextAlign.End)
        }
        HorizontalDivider(color = T3Theme.BrandTeal, thickness = 1.dp)

        // Full-Screen Edge-to-Edge 500-Line Ruled Paper Sheet
        LazyColumn(
            modifier = Modifier.weight(1f).fillMaxWidth().background(Color.White)
        ) {
            items(totalLines) { idx ->
                val line = allLines.getOrNull(idx)
                val isGap = line?.quantity == CREDIT_GAP_TAG
                val isDateLine = line != null && line.product.startsWith("— ") && line.product.endsWith(" —")

                Row(
                    modifier = Modifier.fillMaxWidth().height(34.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "${idx + 1}",
                        fontSize = 10.sp,
                        color = Color(0xFF9EB4C4),
                        textAlign = TextAlign.Center,
                        modifier = Modifier.width(34.dp)
                    )
                    PaperVRule(T3Theme.MarginRed, 1.2.dp)

                    if (isGap) {
                        Box(modifier = Modifier.weight(1.9f).fillMaxHeight())
                        PaperVRule(T3Theme.PaperColRule)
                        Box(modifier = Modifier.weight(0.75f).fillMaxHeight())
                        PaperVRule(T3Theme.PaperColRule)
                        Box(modifier = Modifier.weight(0.95f).fillMaxHeight())
                    } else if (isDateLine && line != null) {
                        Text(
                            line.product,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = T3Theme.BrandTeal,
                            modifier = Modifier.weight(3.6f).padding(horizontal = 8.dp)
                        )
                    } else {
                        PaperTextCell(
                            value = line?.product ?: "",
                            color = if (line?.isCarryForward == true) T3Theme.DueRed else T3Theme.InkText,
                            bold = line?.isCarryForward == true,
                            align = TextAlign.Start,
                            modifier = Modifier.weight(1.9f),
                            onChange = { updateLine(idx, it, null, null) }
                        )
                        PaperVRule(T3Theme.PaperColRule)
                        PaperTextCell(
                            value = line?.quantity ?: "",
                            color = T3Theme.InkMuted,
                            bold = false,
                            align = TextAlign.Center,
                            modifier = Modifier.weight(0.75f),
                            onChange = { updateLine(idx, null, it, null) }
                        )
                        PaperVRule(T3Theme.PaperColRule)
                        PaperMoneyCell(
                            value = line?.amount ?: 0.0,
                            color = if (line?.isCarryForward == true) T3Theme.DueRed else T3Theme.InkText,
                            modifier = Modifier.weight(0.95f),
                            onChange = { updateLine(idx, null, null, it) }
                        )
                    }
                }
                HorizontalDivider(color = T3Theme.PaperRule, thickness = 0.8.dp)
            }
        }

        // Clean Pinned Total / Paid / Balance Bar
        HorizontalDivider(color = T3Theme.BorderSoft, thickness = 1.dp)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFFF3F9FD))
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text("Total", fontSize = 10.sp, color = T3Theme.InkMuted)
                Text(formatMoney(activeBill.total), fontSize = 14.sp, fontWeight = FontWeight.Bold, color = T3Theme.BrandDark)
            }
            Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                Text("Paid (₹)", fontSize = 10.sp, color = T3Theme.PaidGreen)
                Box(
                    modifier = Modifier
                        .width(86.dp)
                        .height(28.dp)
                        .background(Color.White, RoundedCornerShape(6.dp))
                ) {
                    PaperMoneyCell(
                        value = activeBill.paid,
                        color = T3Theme.PaidGreen,
                        modifier = Modifier.fillMaxSize(),
                        onChange = { saveBill(activeBill.copy(paid = it)) }
                    )
                }
            }
            Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.End) {
                Text("Balance", fontSize = 10.sp, color = if (activeBill.balance > 0) T3Theme.DueRed else T3Theme.PaidGreen)
                Text(
                    formatMoney(activeBill.balance),
                    fontSize = 15.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = if (activeBill.balance > 0) T3Theme.DueRed else T3Theme.PaidGreen
                )
            }
        }
    }

    if (showDeleteAllDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteAllDialog = false },
            title = { Text("Delete all records?") },
            text = { Text("All entries for ${customer.name} will be wiped and their due will reset to ₹0.") },
            confirmButton = {
                Button(
                    colors = ButtonDefaults.buttonColors(containerColor = T3Theme.DueRed),
                    onClick = {
                        onUpdateCustomer(customer.copy(bills = emptyList()))
                        showDeleteAllDialog = false
                    }
                ) { Text("Delete All") }
            },
            dismissButton = { TextButton(onClick = { showDeleteAllDialog = false }) { Text("Cancel") } }
        )
    }
}

@Composable
private fun PaperTextCell(
    value: String,
    color: Color,
    bold: Boolean,
    align: TextAlign,
    modifier: Modifier,
    onChange: (String) -> Unit
) {
    var text by remember(value) { mutableStateOf(value) }
    Box(
        modifier = modifier.fillMaxHeight().padding(horizontal = 5.dp),
        contentAlignment = if (align == TextAlign.Start) Alignment.CenterStart else Alignment.Center
    ) {
        BasicTextField(
            value = text,
            onValueChange = {
                text = it
                onChange(it)
            },
            singleLine = true,
            cursorBrush = SolidColor(T3Theme.BrandTeal),
            textStyle = TextStyle(
                color = color,
                fontSize = 12.5.sp,
                fontWeight = if (bold) FontWeight.Bold else FontWeight.Normal,
                textAlign = align
            ),
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun PaperMoneyCell(
    value: Double,
    color: Color,
    modifier: Modifier,
    onChange: (Double) -> Unit
) {
    var text by remember(value) {
        mutableStateOf(
            if (value == 0.0) ""
            else if (value % 1.0 == 0.0) value.toLong().toString()
            else value.toString()
        )
    }
    Box(
        modifier = modifier.fillMaxHeight().padding(horizontal = 5.dp),
        contentAlignment = Alignment.CenterEnd
    ) {
        BasicTextField(
            value = text,
            onValueChange = { raw ->
                val cleaned = raw.filter { it.isDigit() || it == '.' }
                text = cleaned
                onChange(cleaned.toDoubleOrNull() ?: 0.0)
            },
            singleLine = true,
            cursorBrush = SolidColor(T3Theme.BrandTeal),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            textStyle = TextStyle(
                color = color,
                fontSize = 12.5.sp,
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.End
            ),
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun PaperVRule(color: Color, width: Dp = 0.8.dp) {
    Box(modifier = Modifier.width(width).fillMaxHeight().background(color))
}

@Composable
private fun SheetHeader(text: String, modifier: Modifier, align: TextAlign = TextAlign.Center) {
    Text(
        text = text,
        fontSize = 11.sp,
        fontWeight = FontWeight.Bold,
        color = T3Theme.BrandDark,
        textAlign = align,
        modifier = modifier.padding(horizontal = 4.dp, vertical = 9.dp)
    )
}

@Composable
fun RegisterTopBar(
    title: String,
    subtitle: String,
    onBack: (() -> Unit)?,
    trailing: @Composable () -> Unit = {}
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                Brush.verticalGradient(
                    colors = listOf(T3Theme.HeaderTop, T3Theme.HeaderBottom)
                )
            )
            .padding(horizontal = 12.dp, vertical = 12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (onBack != null) {
                IconButton(onClick = onBack, modifier = Modifier.size(36.dp)) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = T3Theme.BrandTeal)
                }
                Spacer(Modifier.width(4.dp))
            } else {
                Spacer(Modifier.width(4.dp))
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(title, fontSize = 21.sp, fontWeight = FontWeight.ExtraBold, color = T3Theme.BrandTeal)
                Text(subtitle, fontSize = 12.sp, color = T3Theme.InkMuted)
            }
            trailing()
        }
    }
}
