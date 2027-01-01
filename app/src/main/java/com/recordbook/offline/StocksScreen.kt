package com.recordbook.offline

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.KeyboardReturn
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun StocksTab(
    categories: List<StockCategory>,
    onUpdateCategories: (List<StockCategory>) -> Unit
) {
    var selectedCategoryId by remember { mutableStateOf<String?>(null) }
    var selectedProductId by remember { mutableStateOf<String?>(null) }

    val selectedCategory = categories.find { it.id == selectedCategoryId }
    val selectedProduct = selectedCategory?.products?.find { it.id == selectedProductId }

    when {
        selectedCategory != null && selectedProduct != null -> {
            ProductStockRegisterScreen(
                categoryName = selectedCategory.name,
                product = selectedProduct,
                onBack = { selectedProductId = null },
                onUpdateProduct = { updated ->
                    val newCategories = categories.map { cat ->
                        if (cat.id == selectedCategory.id) {
                            cat.copy(products = cat.products.map { p -> if (p.id == updated.id) updated else p })
                        } else cat
                    }
                    onUpdateCategories(newCategories)
                }
            )
        }

        selectedCategory != null -> {
            ProductsListScreen(
                category = selectedCategory,
                onBack = { selectedCategoryId = null },
                onSelectProduct = { selectedProductId = it.id },
                onUpdateCategory = { updated ->
                    onUpdateCategories(categories.map { if (it.id == updated.id) updated else it })
                }
            )
        }

        else -> {
            CategoriesListScreen(
                categories = categories,
                onSelectCategory = { selectedCategoryId = it.id },
                onUpdateCategories = onUpdateCategories
            )
        }
    }
}

@Composable
private fun CategoriesListScreen(
    categories: List<StockCategory>,
    onSelectCategory: (StockCategory) -> Unit,
    onUpdateCategories: (List<StockCategory>) -> Unit
) {
    var showAddDialog by remember { mutableStateOf(false) }
    var newCategoryName by remember { mutableStateOf("") }
    var categoryToDelete by remember { mutableStateOf<StockCategory?>(null) }

    Column(modifier = Modifier.fillMaxSize().background(RegisterTheme.SkyTint)) {
        RegisterTopBar(
            title = "Stock Book",
            subtitle = "Categories Register",
            onBack = null,
            trailing = {
                Button(
                    onClick = { newCategoryName = ""; showAddDialog = true },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFD4E6F2),
                        contentColor = RegisterTheme.DeepBlue
                    ),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Category", fontWeight = FontWeight.Bold)
                }
            }
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(categories, key = { it.id }) { cat ->
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = RegisterTheme.PaperWhite,
                    border = BorderStroke(1.dp, RegisterTheme.GridLine),
                    shadowElevation = 2.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onSelectCategory(cat) }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(IntrinsicSize.Min),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Book binding spine strip
                        Box(
                            modifier = Modifier
                                .width(10.dp)
                                .fillMaxHeight()
                                .background(RegisterTheme.DeepBlue)
                        )
                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .padding(horizontal = 14.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(cat.name, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = RegisterTheme.InkDark)
                                Spacer(Modifier.height(2.dp))
                                Text("${cat.products.size} products", fontSize = 13.sp, color = RegisterTheme.InkMuted)
                            }
                            IconButton(onClick = { categoryToDelete = cat }) {
                                Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Color(0xFF8CA5B8))
                            }
                            Icon(
                                Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                contentDescription = "Open",
                                tint = RegisterTheme.DeepBlue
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
            title = { Text("Add Category") },
            text = {
                OutlinedTextField(
                    value = newCategoryName,
                    onValueChange = { newCategoryName = it },
                    label = { Text("Category name (e.g. Drinks)") },
                    singleLine = true
                )
            },
            confirmButton = {
                Button(onClick = {
                    val trimmed = newCategoryName.trim()
                    if (trimmed.isNotEmpty()) {
                        onUpdateCategories(categories + StockCategory(name = trimmed))
                        showAddDialog = false
                    }
                }) { Text("Add") }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) { Text("Cancel") }
            }
        )
    }

    categoryToDelete?.let { target ->
        AlertDialog(
            onDismissRequest = { categoryToDelete = null },
            title = { Text("Delete ${target.name}?") },
            text = { Text("This removes ${target.name} and all products inside it.") },
            confirmButton = {
                Button(
                    colors = ButtonDefaults.buttonColors(containerColor = RegisterTheme.DueRed),
                    onClick = {
                        onUpdateCategories(categories.filterNot { it.id == target.id })
                        categoryToDelete = null
                    }
                ) { Text("Delete") }
            },
            dismissButton = {
                TextButton(onClick = { categoryToDelete = null }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun ProductsListScreen(
    category: StockCategory,
    onBack: () -> Unit,
    onSelectProduct: (StockProduct) -> Unit,
    onUpdateCategory: (StockCategory) -> Unit
) {
    var search by remember { mutableStateOf("") }
    var showAddDialog by remember { mutableStateOf(false) }
    var newProductName by remember { mutableStateOf("") }
    var productToDelete by remember { mutableStateOf<StockProduct?>(null) }

    val filtered = remember(category.products, search) {
        if (search.isBlank()) category.products
        else category.products.filter { it.name.contains(search.trim(), ignoreCase = true) }
    }

    Column(modifier = Modifier.fillMaxSize().background(RegisterTheme.SkyTint)) {
        RegisterTopBar(
            title = category.name,
            subtitle = "${category.products.size} products",
            onBack = onBack,
            trailing = {
                Button(
                    onClick = { newProductName = ""; showAddDialog = true },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFD4E6F2),
                        contentColor = RegisterTheme.DeepBlue
                    ),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Product", fontWeight = FontWeight.Bold)
                }
            }
        )

        OutlinedTextField(
            value = search,
            onValueChange = { search = it },
            placeholder = { Text("Search product name...") },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = RegisterTheme.DeepBlue) },
            singleLine = true,
            shape = RoundedCornerShape(10.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = RegisterTheme.PaperWhite,
                unfocusedContainerColor = RegisterTheme.PaperWhite,
                focusedBorderColor = RegisterTheme.OceanBlue,
                unfocusedBorderColor = RegisterTheme.GridLine
            ),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp)
        )

        if (filtered.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("No products yet. Tap + Product to add.", color = RegisterTheme.InkMuted)
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(filtered, key = { it.id }) { prod ->
                    val left = prod.latestLeft
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = RegisterTheme.PaperWhite,
                        border = BorderStroke(1.dp, RegisterTheme.GridLine),
                        shadowElevation = 1.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onSelectProduct(prod) }
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(IntrinsicSize.Min),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .width(7.dp)
                                    .fillMaxHeight()
                                    .background(RegisterTheme.OceanBlue)
                            )
                            Row(
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(horizontal = 12.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    prod.name,
                                    fontSize = 17.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = RegisterTheme.InkDark,
                                    modifier = Modifier.weight(1f)
                                )
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = if (left > 0) Color(0xFFDCEBF6) else Color(0xFFFDECEA)
                                ) {
                                    Text(
                                        "Left: $left",
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (left > 0) RegisterTheme.DeepBlue else RegisterTheme.DueRed,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                                Spacer(Modifier.width(4.dp))
                                IconButton(onClick = { productToDelete = prod }, modifier = Modifier.size(32.dp)) {
                                    Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Color(0xFF8CA5B8), modifier = Modifier.size(18.dp))
                                }
                                Icon(
                                    Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                    contentDescription = "Open",
                                    tint = RegisterTheme.DeepBlue
                                )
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
            title = { Text("Add Product") },
            text = {
                OutlinedTextField(
                    value = newProductName,
                    onValueChange = { newProductName = it },
                    label = { Text("Product name") },
                    singleLine = true
                )
            },
            confirmButton = {
                Button(onClick = {
                    val trimmed = newProductName.trim()
                    if (trimmed.isNotEmpty()) {
                        onUpdateCategory(category.copy(products = category.products + StockProduct(name = trimmed)))
                        showAddDialog = false
                    }
                }) { Text("Add") }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) { Text("Cancel") }
            }
        )
    }

    productToDelete?.let { target ->
        AlertDialog(
            onDismissRequest = { productToDelete = null },
            title = { Text("Delete ${target.name}?") },
            text = { Text("This deletes the product and all its stock pages.") },
            confirmButton = {
                Button(
                    colors = ButtonDefaults.buttonColors(containerColor = RegisterTheme.DueRed),
                    onClick = {
                        onUpdateCategory(category.copy(products = category.products.filterNot { it.id == target.id }))
                        productToDelete = null
                    }
                ) { Text("Delete") }
            },
            dismissButton = {
                TextButton(onClick = { productToDelete = null }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun ProductStockRegisterScreen(
    categoryName: String,
    product: StockProduct,
    onBack: () -> Unit,
    onUpdateProduct: (StockProduct) -> Unit
) {
    val totalPages = ((product.rows.size - 1).coerceAtLeast(0) / ROWS_PER_PAGE) + 1
    var currentPage by remember(product.id) { mutableIntStateOf(totalPages - 1) }

    LaunchedEffect(totalPages) {
        if (currentPage >= totalPages) currentPage = (totalPages - 1).coerceAtLeast(0)
    }

    var editingRow by remember { mutableStateOf<StockRow?>(null) }
    var showNextRowDialog by remember { mutableStateOf(false) }

    val startIdx = currentPage * ROWS_PER_PAGE
    val pageRows = product.rows.drop(startIdx).take(ROWS_PER_PAGE)
    val isPageFull = pageRows.size >= ROWS_PER_PAGE
    val isLastPage = currentPage == totalPages - 1

    Column(modifier = Modifier.fillMaxSize().background(RegisterTheme.SkyTint)) {
        RegisterTopBar(
            title = product.name,
            subtitle = "$categoryName • Page ${currentPage + 1} of $totalPages • Left: ${product.latestLeft}",
            onBack = onBack,
            trailing = {
                if (totalPages > 1) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = { if (currentPage > 0) currentPage-- },
                            enabled = currentPage > 0
                        ) {
                            Icon(
                                Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                                contentDescription = "Previous Page",
                                tint = Color.White
                            )
                        }
                        Text("${currentPage + 1}/$totalPages", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        IconButton(
                            onClick = { if (currentPage < totalPages - 1) currentPage++ },
                            enabled = currentPage < totalPages - 1
                        ) {
                            Icon(
                                Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                contentDescription = "Next Page",
                                tint = Color.White
                            )
                        }
                    }
                }
            }
        )

        // Book Page Container with Spine + Full Grid Table
        Surface(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 10.dp),
            shape = RoundedCornerShape(8.dp),
            color = RegisterTheme.PaperWhite,
            border = BorderStroke(1.5.dp, RegisterTheme.DeepBlue),
            shadowElevation = 4.dp
        ) {
            Row(modifier = Modifier.fillMaxSize()) {
                // Physical Book Binding Spine Edge
                Box(
                    modifier = Modifier
                        .width(6.dp)
                        .fillMaxHeight()
                        .background(RegisterTheme.DeepBlue)
                )

                Column(modifier = Modifier.weight(1f).fillMaxHeight()) {
                    // Register Grid Header (Full Vertical + Horizontal Borders)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(IntrinsicSize.Min)
                            .background(RegisterTheme.OceanBlue),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        HeaderCell("#", Modifier.width(30.dp))
                        VerticalRule(Color(0xFFE99696), 1.5.dp) // Classic red margin line
                        HeaderCell("Date / Time", Modifier.weight(1.35f), TextAlign.Start)
                        VerticalRule(Color(0xFF6BA0C4))
                        HeaderCell("Stock", Modifier.weight(0.8f))
                        VerticalRule(Color(0xFF6BA0C4))
                        HeaderCell("Added", Modifier.weight(0.8f))
                        VerticalRule(Color(0xFF6BA0C4))
                        HeaderCell("Sold", Modifier.weight(0.8f))
                        VerticalRule(Color(0xFF6BA0C4))
                        HeaderCell("Left", Modifier.weight(0.85f))
                    }
                    HorizontalDivider(color = RegisterTheme.DeepBlue, thickness = 1.5.dp)

                    // Register Grid Rows
                    LazyColumn(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .background(RegisterTheme.PaperWhite)
                    ) {
                        if (pageRows.isEmpty()) {
                            item {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 48.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text("Tap Next below to start line 1.", color = RegisterTheme.InkMuted)
                                }
                            }
                        } else {
                            itemsIndexed(pageRows, key = { _, r -> r.id }) { index, row ->
                                val lineNumber = index + 1
                                val rowBg = if (index % 2 == 0) RegisterTheme.PaperWhite else RegisterTheme.RowAlt
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(IntrinsicSize.Min)
                                        .background(rowBg)
                                        .clickable { editingRow = row },
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        "$lineNumber",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = RegisterTheme.InkMuted,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier
                                            .width(30.dp)
                                            .padding(vertical = 10.dp)
                                    )
                                    VerticalRule(RegisterTheme.MarginLine, 1.5.dp) // Red book margin line
                                    Column(
                                        modifier = Modifier
                                            .weight(1.35f)
                                            .padding(horizontal = 6.dp, vertical = 6.dp)
                                    ) {
                                        Text(row.dateLabel, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = RegisterTheme.InkDark)
                                        Text(row.timeLabel, fontSize = 10.sp, color = RegisterTheme.InkMuted)
                                    }
                                    VerticalRule(RegisterTheme.GridLine)
                                    DataCell("${row.stock}", Modifier.weight(0.8f), RegisterTheme.InkDark)
                                    VerticalRule(RegisterTheme.GridLine)
                                    DataCell(
                                        if (row.added > 0) "+${row.added}" else "0",
                                        Modifier.weight(0.8f),
                                        if (row.added > 0) RegisterTheme.PaidGreen else Color(0xFF8CA5B8)
                                    )
                                    VerticalRule(RegisterTheme.GridLine)
                                    DataCell(
                                        if (row.sold > 0) "-${row.sold}" else "0",
                                        Modifier.weight(0.8f),
                                        if (row.sold > 0) RegisterTheme.DueRed else Color(0xFF8CA5B8)
                                    )
                                    VerticalRule(RegisterTheme.GridLine)
                                    DataCell(
                                        "${row.left}",
                                        Modifier.weight(0.85f),
                                        RegisterTheme.OceanBlue,
                                        bold = true
                                    )
                                }
                                HorizontalDivider(color = RegisterTheme.GridLine, thickness = 1.dp)
                            }
                        }
                    }
                }
            }
        }

        // Bottom Action Bar
        Surface(
            color = RegisterTheme.SkyTint,
            shadowElevation = 2.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Box(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
                if (isPageFull && isLastPage) {
                    Button(
                        onClick = {
                            currentPage = totalPages
                            showNextRowDialog = true
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(58.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = RegisterTheme.OceanBlue)
                    ) {
                        Icon(
                            Icons.AutoMirrored.Filled.KeyboardReturn,
                            contentDescription = "Next Page",
                            modifier = Modifier.size(30.dp)
                        )
                        Spacer(Modifier.width(10.dp))
                        Text(
                            "NEXT PAGE  (Page ${totalPages + 1})",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                } else {
                    Button(
                        onClick = {
                            currentPage = totalPages - 1
                            showNextRowDialog = true
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp),
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = RegisterTheme.DeepBlue)
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(
                            if (product.rows.isEmpty()) "Start Line 1"
                            else "Next  (Carry Left: ${product.latestLeft})",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }

    if (showNextRowDialog) {
        val lastRow = product.rows.lastOrNull()
        val carryStock = lastRow?.left ?: 0
        val todayKey = todayDateKey()
        val dateLabelToUse = if (lastRow != null && lastRow.dateKey == todayKey) lastRow.dateLabel else todayShortDate()
        val timeLabelToUse = nowTimeLabel()

        StockRowDialog(
            title = if (product.rows.isEmpty()) "Line 1" else "Next Line ($dateLabelToUse, $timeLabelToUse)",
            initialStock = carryStock,
            initialAdded = 0,
            initialSold = 0,
            stockLockedHint = lastRow != null,
            onDismiss = { showNextRowDialog = false },
            onSave = { stock, added, sold ->
                val newRow = StockRow(
                    dateKey = todayKey,
                    dateLabel = dateLabelToUse,
                    timeLabel = timeLabelToUse,
                    stock = stock,
                    added = added,
                    sold = sold
                )
                val updatedRows = product.rows + newRow
                onUpdateProduct(product.copy(rows = updatedRows))
                val newTotalPages = ((updatedRows.size - 1) / ROWS_PER_PAGE) + 1
                currentPage = newTotalPages - 1
                showNextRowDialog = false
            },
            onDelete = null
        )
    }

    editingRow?.let { row ->
        StockRowDialog(
            title = "Edit Line (${row.dateLabel}, ${row.timeLabel})",
            initialStock = row.stock,
            initialAdded = row.added,
            initialSold = row.sold,
            stockLockedHint = false,
            onDismiss = { editingRow = null },
            onSave = { stock, added, sold ->
                val updated = product.rows.map {
                    if (it.id == row.id) it.copy(stock = stock, added = added, sold = sold) else it
                }
                onUpdateProduct(product.copy(rows = updated))
                editingRow = null
            },
            onDelete = {
                onUpdateProduct(product.copy(rows = product.rows.filterNot { it.id == row.id }))
                editingRow = null
            }
        )
    }
}

@Composable
private fun VerticalRule(color: Color, width: androidx.compose.ui.unit.Dp = 1.dp) {
    Box(
        modifier = Modifier
            .width(width)
            .fillMaxHeight()
            .background(color)
    )
}

@Composable
private fun HeaderCell(text: String, modifier: Modifier, align: TextAlign = TextAlign.Center) {
    Text(
        text = text,
        fontSize = 12.sp,
        fontWeight = FontWeight.Bold,
        color = Color.White,
        textAlign = align,
        modifier = modifier.padding(horizontal = 4.dp, vertical = 10.dp)
    )
}

@Composable
private fun DataCell(text: String, modifier: Modifier, color: Color, bold: Boolean = false) {
    Text(
        text = text,
        fontSize = 14.sp,
        fontWeight = if (bold) FontWeight.ExtraBold else FontWeight.Medium,
        color = color,
        textAlign = TextAlign.Center,
        modifier = modifier.padding(horizontal = 2.dp, vertical = 10.dp)
    )
}

@Composable
private fun StockRowDialog(
    title: String,
    initialStock: Int,
    initialAdded: Int,
    initialSold: Int,
    stockLockedHint: Boolean,
    onDismiss: () -> Unit,
    onSave: (Int, Int, Int) -> Unit,
    onDelete: (() -> Unit)?
) {
    var stockText by remember { mutableStateOf(if (initialStock == 0 && !stockLockedHint) "" else initialStock.toString()) }
    var addedText by remember { mutableStateOf(if (initialAdded == 0) "" else initialAdded.toString()) }
    var soldText by remember { mutableStateOf(if (initialSold == 0) "" else initialSold.toString()) }

    val previewLeft = (stockText.toIntOrNull() ?: 0) + (addedText.toIntOrNull() ?: 0) - (soldText.toIntOrNull() ?: 0)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title, fontSize = 17.sp) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = stockText,
                    onValueChange = { stockText = it.filter { ch -> ch.isDigit() || ch == '-' } },
                    label = { Text(if (stockLockedHint) "Stock (carried from Left)" else "Stock") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true
                )
                OutlinedTextField(
                    value = addedText,
                    onValueChange = { addedText = it.filter { ch -> ch.isDigit() } },
                    label = { Text("Added (+)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true
                )
                OutlinedTextField(
                    value = soldText,
                    onValueChange = { soldText = it.filter { ch -> ch.isDigit() } },
                    label = { Text("Sold (-)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true
                )
                Text(
                    "Left Stock: $previewLeft",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = RegisterTheme.OceanBlue,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
        },
        confirmButton = {
            Button(onClick = {
                onSave(
                    stockText.toIntOrNull() ?: 0,
                    addedText.toIntOrNull() ?: 0,
                    soldText.toIntOrNull() ?: 0
                )
            }) { Text("Save") }
        },
        dismissButton = {
            Row {
                if (onDelete != null) {
                    TextButton(
                        onClick = onDelete,
                        colors = ButtonDefaults.textButtonColors(contentColor = RegisterTheme.DueRed)
                    ) { Text("Delete") }
                }
                TextButton(onClick = onDismiss) { Text("Cancel") }
            }
        }
    )
}
