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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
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

    Column(modifier = Modifier.fillMaxSize().background(RegisterTheme.SkyTint)) {
        RegisterTopBar(
            title = "Credit Book",
            subtitle = "Places Register",
            onBack = null,
            trailing = {
                Button(
                    onClick = { newPlaceName = ""; showAddDialog = true },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFD4E6F2),
                        contentColor = RegisterTheme.DeepBlue
                    ),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Place", fontWeight = FontWeight.Bold)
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
                    color = RegisterTheme.PaperWhite,
                    border = BorderStroke(1.dp, RegisterTheme.GridLine),
                    shadowElevation = 2.dp,
                    modifier = Modifier.fillMaxWidth().clickable { onSelectPlace(place) }
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(modifier = Modifier.width(10.dp).fillMaxHeight().background(RegisterTheme.DeepBlue))
                        Row(
                            modifier = Modifier.weight(1f).padding(horizontal = 14.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(place.name, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = RegisterTheme.InkDark)
                                Spacer(Modifier.height(2.dp))
                                Text(
                                    "${place.customers.size} people • Due ${formatMoney(placeUnpaid)}",
                                    fontSize = 13.sp,
                                    color = if (placeUnpaid > 0) RegisterTheme.DueRed else RegisterTheme.InkMuted
                                )
                            }
                            IconButton(onClick = { placeToDelete = place }) {
                                Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Color(0xFF8CA5B8))
                            }
                            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = "Open", tint = RegisterTheme.DeepBlue)
                        }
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
            text = { Text("This removes ${target.name} and all its customers from the Credit Book.") },
            confirmButton = {
                Button(
                    colors = ButtonDefaults.buttonColors(containerColor = RegisterTheme.DueRed),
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

    Column(modifier = Modifier.fillMaxSize().background(RegisterTheme.SkyTint)) {
        RegisterTopBar(
            title = place.name,
            subtitle = "${place.customers.size} customers",
            onBack = onBack,
            trailing = {
                Button(
                    onClick = { newCustomerName = ""; showAddDialog = true },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFD4E6F2),
                        contentColor = RegisterTheme.DeepBlue
                    ),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Name", fontWeight = FontWeight.Bold)
                }
            }
        )

        OutlinedTextField(
            value = search,
            onValueChange = { search = it },
            placeholder = { Text("Search customer name...") },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = RegisterTheme.DeepBlue) },
            singleLine = true,
            shape = RoundedCornerShape(10.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = RegisterTheme.PaperWhite,
                unfocusedContainerColor = RegisterTheme.PaperWhite,
                focusedBorderColor = RegisterTheme.OceanBlue,
                unfocusedBorderColor = RegisterTheme.GridLine
            ),
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp)
        )

        if (filtered.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("No customers yet. Tap + Name to add.", color = RegisterTheme.InkMuted)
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
                        color = RegisterTheme.PaperWhite,
                        border = BorderStroke(1.dp, RegisterTheme.GridLine),
                        shadowElevation = 1.dp,
                        modifier = Modifier.fillMaxWidth().clickable { onSelectCustomer(cust) }
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .width(7.dp)
                                    .fillMaxHeight()
                                    .background(if (unpaid > 0) RegisterTheme.DueRed else RegisterTheme.OceanBlue)
                            )
                            Row(
                                modifier = Modifier.weight(1f).padding(horizontal = 12.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(cust.name, fontSize = 17.sp, fontWeight = FontWeight.SemiBold, color = RegisterTheme.InkDark, modifier = Modifier.weight(1f))
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = if (unpaid > 0) Color(0xFFFDECEA) else Color(0xFFE8F5E9)
                                ) {
                                    Text(
                                        if (unpaid > 0) formatMoney(unpaid) else "₹0",
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (unpaid > 0) RegisterTheme.DueRed else RegisterTheme.PaidGreen,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                                Spacer(Modifier.width(4.dp))
                                IconButton(onClick = { customerToDelete = cust }, modifier = Modifier.size(32.dp)) {
                                    Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Color(0xFF8CA5B8), modifier = Modifier.size(18.dp))
                                }
                                Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = "Open", tint = RegisterTheme.DeepBlue)
                            }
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
            text = { Text("This deletes the customer name and all their bills.") },
            confirmButton = {
                Button(
                    colors = ButtonDefaults.buttonColors(containerColor = RegisterTheme.DueRed),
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
private fun CustomerRegisterScreen(
    placeName: String,
    customer: Customer,
    onBack: () -> Unit,
    onUpdateCustomer: (Customer) -> Unit
) {
    var showDeleteAllDialog by remember { mutableStateOf(false) }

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
        val starterRow = listOf(CreditLine(product = "", quantity = "", amount = 0.0))
        val newBill = CreditBill(
            dateKey = todayDateKey(),
            dateTimeLabel = nowDateTimeLabel(),
            lines = carryLines + starterRow,
            paid = 0.0
        )
        onUpdateCustomer(customer.copy(bills = customer.bills + newBill))
    }

    Column(modifier = Modifier.fillMaxSize().background(RegisterTheme.SkyTint)) {
        RegisterTopBar(
            title = customer.name,
            subtitle = "$placeName • Due ${formatMoney(customer.currentUnpaid)}",
            onBack = onBack,
            trailing = {
                if (customer.bills.isNotEmpty()) {
                    TextButton(
                        onClick = { showDeleteAllDialog = true },
                        colors = ButtonDefaults.textButtonColors(contentColor = Color(0xFFFFB4AB))
                    ) {
                        Text("Delete All", fontWeight = FontWeight.Bold)
                    }
                }
            }
        )

        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Button(
                onClick = createNewBill,
                modifier = Modifier.weight(1f).height(46.dp),
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(containerColor = RegisterTheme.DeepBlue)
            ) {
                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text(
                    if (customer.currentUnpaid > 0) "New Day (Carry Due)" else "New Bill",
                    fontWeight = FontWeight.Bold
                )
            }
        }

        if (customer.bills.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("No bills yet. Tap New Bill to start typing.", color = RegisterTheme.InkMuted)
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                items(customer.bills.reversed(), key = { it.id }) { bill ->
                    val updateBill: (CreditBill) -> Unit = { updated ->
                        onUpdateCustomer(
                            customer.copy(bills = customer.bills.map { if (it.id == bill.id) updated else it })
                        )
                    }

                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = RegisterTheme.PaperWhite,
                        border = BorderStroke(1.5.dp, RegisterTheme.DeepBlue),
                        shadowElevation = 3.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min)) {
                            Box(modifier = Modifier.width(6.dp).fillMaxHeight().background(RegisterTheme.DeepBlue))

                            Column(modifier = Modifier.weight(1f)) {
                                // Date/Time Header Bar
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(Color(0xFFDCEBF6))
                                        .padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        bill.dateTimeLabel,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = RegisterTheme.DeepBlue,
                                        modifier = Modifier.weight(1f)
                                    )
                                    TextButton(
                                        onClick = {
                                            updateBill(bill.copy(lines = bill.lines + CreditLine(product = "", quantity = "", amount = 0.0)))
                                        },
                                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                                    ) {
                                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp), tint = RegisterTheme.DeepBlue)
                                        Spacer(Modifier.width(2.dp))
                                        Text("Row", fontWeight = FontWeight.Bold, color = RegisterTheme.DeepBlue)
                                    }
                                }

                                // Excel-Style Header Row
                                Row(
                                    modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min).background(RegisterTheme.OceanBlue),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    BillHeaderCell("#", Modifier.width(26.dp))
                                    BillVRule(Color(0xFFE99696), 1.5.dp)
                                    BillHeaderCell("Product", Modifier.weight(1.85f), TextAlign.Start)
                                    BillVRule(Color(0xFF6BA0C4))
                                    BillHeaderCell("Qty", Modifier.weight(0.75f))
                                    BillVRule(Color(0xFF6BA0C4))
                                    BillHeaderCell("Amount", Modifier.weight(1.0f), TextAlign.End)
                                }
                                HorizontalDivider(color = RegisterTheme.DeepBlue, thickness = 1.dp)

                                // Direct Inline Editable Rows
                                bill.lines.forEachIndexed { idx, line ->
                                    val rowBg = if (idx % 2 == 0) RegisterTheme.PaperWhite else RegisterTheme.RowAlt
                                    val updateLine: (CreditLine) -> Unit = { edited ->
                                        updateBill(bill.copy(lines = bill.lines.map { if (it.id == line.id) edited else it }))
                                    }
                                    Row(
                                        modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min).background(rowBg),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .width(26.dp)
                                                .fillMaxHeight()
                                                .clickable {
                                                    updateBill(bill.copy(lines = bill.lines.filterNot { it.id == line.id }))
                                                },
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text("${idx + 1}", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = RegisterTheme.InkMuted)
                                        }
                                        BillVRule(RegisterTheme.MarginLine, 1.5.dp)
                                        ExcelTextCell(
                                            value = line.product,
                                            placeholder = "Item name",
                                            textColor = if (line.isCarryForward) RegisterTheme.DueRed else RegisterTheme.InkDark,
                                            bold = line.isCarryForward,
                                            align = TextAlign.Start,
                                            modifier = Modifier.weight(1.85f),
                                            onChange = { updateLine(line.copy(product = it)) }
                                        )
                                        BillVRule(RegisterTheme.GridLine)
                                        ExcelTextCell(
                                            value = line.quantity,
                                            placeholder = "-",
                                            textColor = RegisterTheme.InkMuted,
                                            bold = false,
                                            align = TextAlign.Center,
                                            modifier = Modifier.weight(0.75f),
                                            onChange = { updateLine(line.copy(quantity = it)) }
                                        )
                                        BillVRule(RegisterTheme.GridLine)
                                        ExcelMoneyCell(
                                            value = line.amount,
                                            textColor = if (line.isCarryForward) RegisterTheme.DueRed else RegisterTheme.InkDark,
                                            align = TextAlign.End,
                                            modifier = Modifier.weight(1.0f),
                                            onChange = { updateLine(line.copy(amount = it)) }
                                        )
                                    }
                                    HorizontalDivider(color = RegisterTheme.GridLine, thickness = 1.dp)
                                }

                                // Live Summary Box with Inline Paid Field
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(Color(0xFFF3F8FC))
                                        .padding(horizontal = 10.dp, vertical = 8.dp)
                                ) {
                                    SummaryRow("Total", formatMoney(bill.total), RegisterTheme.InkDark)
                                    Row(
                                        modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text("Paid (₹)", fontSize = 14.sp, color = RegisterTheme.PaidGreen, modifier = Modifier.weight(1f))
                                        Box(
                                            modifier = Modifier
                                                .width(110.dp)
                                                .background(Color.White, RoundedCornerShape(6.dp))
                                                .padding(horizontal = 6.dp, vertical = 4.dp)
                                        ) {
                                            ExcelMoneyCell(
                                                value = bill.paid,
                                                textColor = RegisterTheme.PaidGreen,
                                                align = TextAlign.End,
                                                modifier = Modifier.fillMaxWidth(),
                                                onChange = { updateBill(bill.copy(paid = it)) }
                                            )
                                        }
                                    }
                                    HorizontalDivider(color = RegisterTheme.GridLine, modifier = Modifier.padding(vertical = 4.dp))
                                    SummaryRow(
                                        "Balance (Total - Paid)",
                                        formatMoney(bill.balance),
                                        if (bill.balance > 0) RegisterTheme.DueRed else RegisterTheme.PaidGreen,
                                        bold = true
                                    )
                                }
                            }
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
                    colors = ButtonDefaults.buttonColors(containerColor = RegisterTheme.DueRed),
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
private fun ExcelTextCell(
    value: String,
    placeholder: String,
    textColor: Color,
    bold: Boolean,
    align: TextAlign,
    modifier: Modifier,
    onChange: (String) -> Unit
) {
    Box(
        modifier = modifier.fillMaxHeight().padding(horizontal = 5.dp, vertical = 8.dp),
        contentAlignment = if (align == TextAlign.Start) Alignment.CenterStart else Alignment.Center
    ) {
        BasicTextField(
            value = value,
            onValueChange = onChange,
            singleLine = true,
            cursorBrush = SolidColor(RegisterTheme.OceanBlue),
            textStyle = TextStyle(
                color = textColor,
                fontSize = 13.sp,
                fontWeight = if (bold) FontWeight.Bold else FontWeight.Medium,
                textAlign = align
            ),
            decorationBox = { inner ->
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = if (align == TextAlign.Start) Alignment.CenterStart else Alignment.Center
                ) {
                    if (value.isEmpty()) {
                        Text(placeholder, fontSize = 12.sp, color = Color(0xFFAEC2D2), textAlign = align)
                    }
                    inner()
                }
            },
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun ExcelMoneyCell(
    value: Double,
    textColor: Color,
    align: TextAlign,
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
        modifier = modifier.fillMaxHeight().padding(horizontal = 5.dp, vertical = 8.dp),
        contentAlignment = if (align == TextAlign.End) Alignment.CenterEnd else Alignment.Center
    ) {
        BasicTextField(
            value = text,
            onValueChange = { raw ->
                val cleaned = raw.filter { it.isDigit() || it == '.' }
                text = cleaned
                onChange(cleaned.toDoubleOrNull() ?: 0.0)
            },
            singleLine = true,
            cursorBrush = SolidColor(RegisterTheme.OceanBlue),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            textStyle = TextStyle(
                color = textColor,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                textAlign = align
            ),
            decorationBox = { inner ->
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = if (align == TextAlign.End) Alignment.CenterEnd else Alignment.Center
                ) {
                    if (text.isEmpty()) {
                        Text("0", fontSize = 12.sp, color = Color(0xFFAEC2D2), textAlign = align)
                    }
                    inner()
                }
            },
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun BillVRule(color: Color, width: Dp = 1.dp) {
    Box(modifier = Modifier.width(width).fillMaxHeight().background(color))
}

@Composable
private fun BillHeaderCell(text: String, modifier: Modifier, align: TextAlign = TextAlign.Center) {
    Text(
        text = text,
        fontSize = 11.sp,
        fontWeight = FontWeight.Bold,
        color = Color.White,
        textAlign = align,
        modifier = modifier.padding(horizontal = 4.dp, vertical = 7.dp)
    )
}

@Composable
fun SummaryRow(label: String, value: String, color: Color, bold: Boolean = false) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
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
        color = RegisterTheme.DeepBlue,
        shadowElevation = 4.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (onBack != null) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
                }
            } else {
                Spacer(Modifier.width(6.dp))
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(title, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color.White)
                Text(subtitle, fontSize = 12.sp, color = Color(0xFFB5CEE0))
            }
            trailing()
        }
    }
}
