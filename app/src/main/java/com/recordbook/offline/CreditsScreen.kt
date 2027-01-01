package com.recordbook.offline

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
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
            CustomerRegisterScreen(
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

    Column(modifier = Modifier.fillMaxSize()) {
        RegisterTopBar(
            title = "Credit Book",
            subtitle = "Places",
            onBack = null,
            trailing = {
                FilledTonalButton(onClick = { newPlaceName = ""; showAddDialog = true }) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Place")
                }
            }
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(places, key = { it.id }) { place ->
                val placeUnpaid = place.customers.sumOf { it.currentUnpaid.coerceAtLeast(0.0) }
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = Color.White,
                    border = BorderStroke(1.dp, Color(0xFFD5DCE4)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onSelectPlace(place) }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(place.name, fontSize = 18.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF1A2332))
                            Spacer(Modifier.height(2.dp))
                            Text(
                                "${place.customers.size} people • Due ${formatMoney(placeUnpaid)}",
                                fontSize = 13.sp,
                                color = if (placeUnpaid > 0) Color(0xFFC62828) else Color(0xFF5D6B7A)
                            )
                        }
                        IconButton(onClick = { placeToDelete = place }) {
                            Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Color(0xFF9AA5B1))
                        }
                        Icon(
                            Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            contentDescription = "Open",
                            tint = Color(0xFF1A2332)
                        )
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
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) { Text("Cancel") }
            }
        )
    }

    placeToDelete?.let { target ->
        AlertDialog(
            onDismissRequest = { placeToDelete = null },
            title = { Text("Delete ${target.name}?") },
            text = { Text("This removes ${target.name} and all its customers from the Credit Book.") },
            confirmButton = {
                Button(
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFC62828)),
                    onClick = {
                        onUpdatePlaces(places.filterNot { it.id == target.id })
                        placeToDelete = null
                    }
                ) { Text("Delete") }
            },
            dismissButton = {
                TextButton(onClick = { placeToDelete = null }) { Text("Cancel") }
            }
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

    Column(modifier = Modifier.fillMaxSize()) {
        RegisterTopBar(
            title = place.name,
            subtitle = "${place.customers.size} customers",
            onBack = onBack,
            trailing = {
                FilledTonalButton(onClick = { newCustomerName = ""; showAddDialog = true }) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Name")
                }
            }
        )

        OutlinedTextField(
            value = search,
            onValueChange = { search = it },
            placeholder = { Text("Search customer name...") },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
            singleLine = true,
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp)
        )

        if (filtered.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("No customers yet. Tap + Name to add.", color = Color(0xFF6B7785))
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
                        shape = RoundedCornerShape(10.dp),
                        color = Color.White,
                        border = BorderStroke(1.dp, Color(0xFFD5DCE4)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onSelectCustomer(cust) }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                cust.name,
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Medium,
                                color = Color(0xFF1A2332),
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                if (unpaid > 0) formatMoney(unpaid) else "₹0",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (unpaid > 0) Color(0xFFC62828) else Color(0xFF2E7D32)
                            )
                            Spacer(Modifier.width(4.dp))
                            IconButton(onClick = { customerToDelete = cust }, modifier = Modifier.size(32.dp)) {
                                Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Color(0xFF9AA5B1), modifier = Modifier.size(18.dp))
                            }
                            Icon(
                                Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                contentDescription = "Open",
                                tint = Color(0xFF1A2332)
                            )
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
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) { Text("Cancel") }
            }
        )
    }

    customerToDelete?.let { target ->
        AlertDialog(
            onDismissRequest = { customerToDelete = null },
            title = { Text("Remove ${target.name}?") },
            text = { Text("This deletes the customer name and all their bills.") },
            confirmButton = {
                Button(
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFC62828)),
                    onClick = {
                        onUpdatePlace(place.copy(customers = place.customers.filterNot { it.id == target.id }))
                        customerToDelete = null
                    }
                ) { Text("Remove") }
            },
            dismissButton = {
                TextButton(onClick = { customerToDelete = null }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun CustomerRegisterScreen(
    placeName: String,
    customer: Customer,
    onBack: () -> Unit,
    onUpdateCustomer: (Customer) -> Unit
) {
    var showDeleteAllDialog by remember { mutableStateOf(false) }
    var activeBillIdForAdd by remember { mutableStateOf<String?>(null) }
    var editingLine by remember { mutableStateOf<Pair<String, CreditLine>?>(null) }
    var editingPaidBill by remember { mutableStateOf<CreditBill?>(null) }

    val createNewBill: () -> Unit = {
        val lastBalance = customer.bills.lastOrNull()?.balance ?: 0.0
        val carryLines = if (lastBalance > 0.0) {
            listOf(
                CreditLine(
                    product = "Unpaid amount",
                    quantity = "-",
                    amount = lastBalance,
                    isCarryForward = true
                )
            )
        } else {
            emptyList()
        }
        val newBill = CreditBill(
            dateKey = todayDateKey(),
            dateTimeLabel = nowDateTimeLabel(),
            lines = carryLines,
            paid = 0.0
        )
        onUpdateCustomer(customer.copy(bills = customer.bills + newBill))
    }

    Column(modifier = Modifier.fillMaxSize()) {
        RegisterTopBar(
            title = customer.name,
            subtitle = "$placeName • Due ${formatMoney(customer.currentUnpaid)}",
            onBack = onBack,
            trailing = {
                if (customer.bills.isNotEmpty()) {
                    TextButton(
                        onClick = { showDeleteAllDialog = true },
                        colors = ButtonDefaults.textButtonColors(contentColor = Color(0xFFC62828))
                    ) {
                        Text("Delete All", fontWeight = FontWeight.Bold)
                    }
                }
            }
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Button(
                onClick = createNewBill,
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(10.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text(
                    if (customer.currentUnpaid > 0) "New Day (Carry Due)" else "New Bill"
                )
            }
        }

        if (customer.bills.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("No bills yet. Tap New Bill to start.", color = Color(0xFF6B7785))
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                items(customer.bills.reversed(), key = { it.id }) { bill ->
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = Color.White,
                        border = BorderStroke(1.dp, Color(0xFFC8D1DC)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    bill.dateTimeLabel,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF334E68),
                                    modifier = Modifier.weight(1f)
                                )
                                TextButton(onClick = { activeBillIdForAdd = bill.id }) {
                                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(2.dp))
                                    Text("Item")
                                }
                            }

                            HorizontalDivider(color = Color(0xFFE2E8F0))

                            if (bill.lines.isEmpty()) {
                                Text(
                                    "No items added yet.",
                                    fontSize = 13.sp,
                                    color = Color(0xFF7B8794),
                                    modifier = Modifier.padding(vertical = 10.dp)
                                )
                            } else {
                                bill.lines.forEachIndexed { idx, line ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable { editingLine = bill.id to line }
                                            .padding(vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            "${idx + 1}.",
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color(0xFF486581),
                                            modifier = Modifier.width(26.dp)
                                        )
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                line.product,
                                                fontSize = 15.sp,
                                                fontWeight = if (line.isCarryForward) FontWeight.Bold else FontWeight.Normal,
                                                color = if (line.isCarryForward) Color(0xFFC62828) else Color(0xFF1A2332)
                                            )
                                            if (line.quantity.isNotBlank() && line.quantity != "-") {
                                                Text("Qty: ${line.quantity}", fontSize = 12.sp, color = Color(0xFF627D98))
                                            }
                                        }
                                        Text(
                                            formatMoney(line.amount),
                                            fontSize = 15.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = Color(0xFF1A2332)
                                        )
                                        Spacer(Modifier.width(4.dp))
                                        Icon(
                                            Icons.Default.Edit,
                                            contentDescription = "Edit",
                                            tint = Color(0xFF9FB3C8),
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                    HorizontalDivider(color = Color(0xFFF0F4F8))
                                }
                            }

                            Spacer(Modifier.height(8.dp))
                            SummaryRow("Total", formatMoney(bill.total), Color(0xFF1A2332))
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { editingPaidBill = bill }
                                    .padding(vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Paid (tap to edit)", fontSize = 14.sp, color = Color(0xFF2E7D32), modifier = Modifier.weight(1f))
                                Text(formatMoney(bill.paid), fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF2E7D32))
                            }
                            HorizontalDivider(color = Color(0xFFC8D1DC), modifier = Modifier.padding(vertical = 4.dp))
                            SummaryRow(
                                "Balance (Total - Paid)",
                                formatMoney(bill.balance),
                                if (bill.balance > 0) Color(0xFFC62828) else Color(0xFF2E7D32),
                                bold = true
                            )
                        }
                    }
                }
            }
        }
    }

    if (showDeleteAllDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteAllDialog = false },
            title = { Text("Delete all bills?") },
            text = { Text("All old records for ${customer.name} will be wiped and they will start fresh at ₹0.") },
            confirmButton = {
                Button(
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFC62828)),
                    onClick = {
                        onUpdateCustomer(customer.copy(bills = emptyList()))
                        showDeleteAllDialog = false
                    }
                ) { Text("Delete All") }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteAllDialog = false }) { Text("Cancel") }
            }
        )
    }

    activeBillIdForAdd?.let { billId ->
        LineEditorDialog(
            title = "Add Item",
            initial = null,
            onDismiss = { activeBillIdForAdd = null },
            onSave = { product, qty, amount ->
                val newLine = CreditLine(product = product, quantity = qty, amount = amount)
                val updatedBills = customer.bills.map { b ->
                    if (b.id == billId) b.copy(lines = b.lines + newLine) else b
                }
                onUpdateCustomer(customer.copy(bills = updatedBills))
                activeBillIdForAdd = null
            },
            onDelete = null
        )
    }

    editingLine?.let { (billId, line) ->
        LineEditorDialog(
            title = "Edit Item",
            initial = line,
            onDismiss = { editingLine = null },
            onSave = { product, qty, amount ->
                val updatedBills = customer.bills.map { b ->
                    if (b.id == billId) {
                        b.copy(lines = b.lines.map { if (it.id == line.id) it.copy(product = product, quantity = qty, amount = amount) else it })
                    } else b
                }
                onUpdateCustomer(customer.copy(bills = updatedBills))
                editingLine = null
            },
            onDelete = {
                val updatedBills = customer.bills.map { b ->
                    if (b.id == billId) b.copy(lines = b.lines.filterNot { it.id == line.id }) else b
                }
                onUpdateCustomer(customer.copy(bills = updatedBills))
                editingLine = null
            }
        )
    }

    editingPaidBill?.let { bill ->
        var paidText by remember(bill.id) {
            mutableStateOf(if (bill.paid == 0.0) "" else if (bill.paid % 1.0 == 0.0) bill.paid.toLong().toString() else bill.paid.toString())
        }
        AlertDialog(
            onDismissRequest = { editingPaidBill = null },
            title = { Text("Amount Paid") },
            text = {
                OutlinedTextField(
                    value = paidText,
                    onValueChange = { paidText = it },
                    label = { Text("Paid (₹)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true
                )
            },
            confirmButton = {
                Button(onClick = {
                    val value = paidText.toDoubleOrNull() ?: 0.0
                    val updatedBills = customer.bills.map { if (it.id == bill.id) it.copy(paid = value) else it }
                    onUpdateCustomer(customer.copy(bills = updatedBills))
                    editingPaidBill = null
                }) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = { editingPaidBill = null }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun LineEditorDialog(
    title: String,
    initial: CreditLine?,
    onDismiss: () -> Unit,
    onSave: (String, String, Double) -> Unit,
    onDelete: (() -> Unit)?
) {
    var product by remember { mutableStateOf(initial?.product ?: "") }
    var qty by remember { mutableStateOf(initial?.quantity ?: "") }
    var amountText by remember {
        mutableStateOf(
            initial?.amount?.let {
                if (it == 0.0) "" else if (it % 1.0 == 0.0) it.toLong().toString() else it.toString()
            } ?: ""
        )
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = product,
                    onValueChange = { product = it },
                    label = { Text("Product") },
                    singleLine = true
                )
                OutlinedTextField(
                    value = qty,
                    onValueChange = { qty = it },
                    label = { Text("Quantity (e.g. 2 box)") },
                    singleLine = true
                )
                OutlinedTextField(
                    value = amountText,
                    onValueChange = { amountText = it },
                    label = { Text("Amount (₹)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true
                )
            }
        },
        confirmButton = {
            Button(onClick = {
                val p = product.trim()
                if (p.isNotEmpty()) {
                    onSave(p, qty.trim(), amountText.toDoubleOrNull() ?: 0.0)
                }
            }) { Text("Save") }
        },
        dismissButton = {
            Row {
                if (onDelete != null) {
                    TextButton(
                        onClick = onDelete,
                        colors = ButtonDefaults.textButtonColors(contentColor = Color(0xFFC62828))
                    ) { Text("Delete") }
                }
                TextButton(onClick = onDismiss) { Text("Cancel") }
            }
        }
    )
}

@Composable
fun SummaryRow(label: String, value: String, color: Color, bold: Boolean = false) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            label,
            fontSize = if (bold) 15.sp else 14.sp,
            fontWeight = if (bold) FontWeight.Bold else FontWeight.Normal,
            color = color,
            modifier = Modifier.weight(1f)
        )
        Text(
            value,
            fontSize = if (bold) 17.sp else 15.sp,
            fontWeight = if (bold) FontWeight.Bold else FontWeight.SemiBold,
            color = color
        )
    }
}

@Composable
fun RegisterTopBar(
    title: String,
    subtitle: String,
    onBack: (() -> Unit)?,
    trailing: @Composable () -> Unit = {}
) {
    Surface(
        color = Color.White,
        shadowElevation = 2.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (onBack != null) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color(0xFF1A2332))
                }
            } else {
                Spacer(Modifier.width(6.dp))
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(title, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1A2332))
                Text(subtitle, fontSize = 12.sp, color = Color(0xFF627D98))
            }
            trailing()
        }
    }
}
