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
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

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

/**
 * Keeps every day's "1. previous due" line automatically synced with the day right above it.
 */
private fun syncCarryForward(bills: List<CreditBill>): List<CreditBill> {
    if (bills.isEmpty()) return bills
    val result = mutableListOf<CreditBill>()
    for (i in bills.indices) {
        val bill = bills[i]
        val prevDue = result.lastOrNull()?.balance?.coerceAtLeast(0.0) ?: 0.0
        val itemLines = bill.lines.filterNot { it.isCarryForward }
        val updatedLines = if (i > 0 && prevDue > 0.0) {
            listOf(
                CreditLine(
                    id = bill.lines.firstOrNull { it.isCarryForward }?.id ?: "carry_${bill.id}",
                    product = "previous due",
                    quantity = "",
                    amount = prevDue,
                    isCarryForward = true
                )
            ) + itemLines
        } else {
            itemLines
        }
        result.add(bill.copy(lines = updatedLines))
    }
    return result
}

@Composable
private fun CreditPaperSheetScreen(
    placeName: String,
    customer: Customer,
    onBack: () -> Unit,
    onUpdateCustomer: (Customer) -> Unit
) {
    var showDeleteAllDialog by remember { mutableStateOf(false) }

    // Start with today's block automatically if empty, or start a fresh block if calendar date changed
    val bills = remember(customer.bills) {
        if (customer.bills.isEmpty()) {
            listOf(
                CreditBill(
                    dateKey = todayDateKey(),
                    dateTimeLabel = todayShortDate(),
                    lines = listOf(CreditLine(product = "", quantity = "", amount = 0.0)),
                    paid = 0.0
                )
            )
        } else {
            syncCarryForward(customer.bills)
        }
    }

    val saveBills: (List<CreditBill>) -> Unit = { rawList ->
        onUpdateCustomer(customer.copy(bills = syncCarryForward(rawList)))
    }

    val startNewDay: () -> Unit = {
        val prevDue = bills.lastOrNull()?.balance?.coerceAtLeast(0.0) ?: 0.0
        val newBillLines = mutableListOf<CreditLine>()
        if (prevDue > 0.0) {
            newBillLines.add(
                CreditLine(
                    product = "previous due",
                    quantity = "",
                    amount = prevDue,
                    isCarryForward = true
                )
            )
        }
        newBillLines.add(CreditLine(product = "", quantity = "", amount = 0.0))
        saveBills(
            bills + CreditBill(
                dateKey = todayDateKey(),
                dateTimeLabel = todayShortDate(),
                lines = newBillLines,
                paid = 0.0
            )
        )
    }

    // Auto-start a new day block when opening on a new calendar date
    LaunchedEffect(customer.id) {
        val last = customer.bills.lastOrNull()
        if (last != null && last.dateKey != todayDateKey()) {
            startNewDay()
        }
    }

    val currentDue = bills.lastOrNull()?.balance ?: 0.0

    Column(modifier = Modifier.fillMaxSize().background(Color.White)) {
        RegisterTopBar(
            title = customer.name,
            subtitle = "$placeName • Due ${formatMoney(currentDue)}",
            onBack = onBack,
            trailing = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    TextButton(
                        onClick = startNewDay,
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text("+ Day", color = T3Theme.BrandTeal, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                    if (customer.bills.isNotEmpty()) {
                        TextButton(
                            onClick = { showDeleteAllDialog = true },
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text("Delete All", color = T3Theme.DueRed, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        }
                    }
                }
            }
        )

        // Subtle column header strip
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min)
                .background(Color(0xFFE9F3F9)),
            verticalAlignment = Alignment.CenterVertically
        ) {
            SheetHeader("#", Modifier.width(34.dp))
            PaperVRule(T3Theme.MarginRed, 1.2.dp)
            SheetHeader("Product", Modifier.weight(1.9f), TextAlign.Start)
            PaperVRule(T3Theme.PaperColRule)
            SheetHeader("Qty", Modifier.weight(0.75f))
            PaperVRule(T3Theme.PaperColRule)
            SheetHeader("Amount", Modifier.weight(0.95f), TextAlign.End)
        }
        HorizontalDivider(color = T3Theme.BrandTeal, thickness = 1.dp)

        // Continuous Ruled Paper Sheet with Dated Day Blocks
        LazyColumn(
            modifier = Modifier.weight(1f).fillMaxWidth().background(Color.White)
        ) {
            bills.forEachIndexed { billIdx, bill ->
                // Exactly 1 blank ruled line gap between days
                if (billIdx > 0) {
                    item(key = "gap_${bill.id}") {
                        BlankRuledLine()
                    }
     
