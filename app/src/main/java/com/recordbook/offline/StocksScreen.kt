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

    Column(modifier = Modifier.fillMaxSize()) {
        RegisterTopBar(
            title = "Stock Book",
            subtitle = "Categories",
            onBack = null,
            trailing = {
                FilledTonalButton(onClick = { newCategoryName = ""; showAddDialog = true }) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Category")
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
                    color = Color.White,
                    border = BorderStroke(1.dp, Color(0xFFD5DCE4)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onSelectCategory(cat) }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(cat.name, fontSize = 18.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF1A2332))
                            Spacer(Modifier.height(2.dp))
                            Text("${cat.products.size} products", fontSize = 13.sp, color = Color(0xFF5D6B7A))
                        }
                        IconButton(onClick = { categoryToDelete = cat }) {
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
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFC62828)),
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

    Column(modifier = Modifier.fillMaxSize()) {
        RegisterTopBar(
            title = category.name,
            subtitle = "${category.products.size} products",
            onBack = onBack,
            trailing = {
                FilledTonalButton(onClick = { newProductName = ""; showAddDialog = true }) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Product")
                }
            }
        )

        OutlinedTextField(
            value = search,
            onValueChange = { search = it },
            placeholder = { Text("Search product name...") },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
            singleLine = true,
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp)
        )

        if (filtered.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("No products yet. Tap + Product to add.", color = Color(0xFF6B7785))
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
                        color = Color.White,
                        border = BorderStroke(1.dp, Color(0xFFD5DCE4)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onSelectProduct(prod) }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                prod.name,
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Medium,
                                color = Color(0xFF1A2332),
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                "Left: $left",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (left > 0) Color(0xFF1565C0) else Color(0xFFC62828)
                            )
                            Spacer(Modifier.width(4.dp))
                            IconButton(onClick = { productToDelete = prod }, modifier = Modifier.size(32.dp)) {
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
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFC62828)),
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

    val openNextEntry: () -> Unit = {
        showNextRowDialog = true
    }

    Column(modifier = Modifier.fillMaxSize()) {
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
                            Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = "Previous Page")
                        }
                        Text("${currentPage + 1}/$totalPages", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        IconButton(
                            onClick = { if (currentPage < totalPages - 1) currentPage++ },
                            enabled = currentPage < totalPages - 1
                        ) {
                            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = "Next Page")
                        }
                    }
                }
            }
        )

        // Register Table Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF1A2332))
                .padding(horizontal = 8.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            HeaderCell("#", Modifier.width(28.dp))
            HeaderCell("Date/Time", Modifier.weight(1.4f), TextAlign.Start)
            HeaderCell("Stock", Modifier.weight(0.8f))
            HeaderCell("Added", Modifier.weight(0.8f))
            HeaderCell("Sold", Modifier.weight(0.8f))
            HeaderCell("Left", Modifier.weight(0.85f))
        }

        // Register Rows
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .background(Color.White)
        ) {
            if (pageRows.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 48.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("Tap Next below to start line 1.", color = Color(0xFF6B7785))
                    }
                }
            } else {
                itemsIndexed(pageRows, key = { _, r -> r.id }) { index, row ->
                    val lineNumber = index + 1
                    val rowBg = if (index % 2 == 0) Color.White else Color(0xFFF6F8FA)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(rowBg)
                            .clickable { editingRow = row }
                            .padding(horizontal = 8.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "$lineNumber",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF627D98),
                            textAlign = TextAlign.Center,
                            modifier = Modifier.width(28.dp)
                        )
                        Column(modifier = Modifier.weight(1.4f)) {
                            Text(row.dateLabel, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF1A2332))
                            Text(row.timeLabel, fontSize = 10.sp, color = Color(0xFF627D98))
                        }
                        DataCell("${row.stock}", Modifier.weight(0.8f), Color(0xFF334E68))
                        DataCell(
                            if (row.added > 0) "+${row.added}" else "0",
                            Modifier.weight(0.8f),
                            if (row.added > 0) Color(0xFF2E7D32) else Color(0xFF7B8794)
                        )
                        DataCell(
                            if (row.sold > 0) "-${row.sold}" else "0",
                            Modifier.weight(0.8f),
                            if (row.sold > 0) Color(0xFFC62828) else Color(0xFF7B8794)
                        )
                        DataCell(
                            "${row.left}",
                            Modifier.weight(0.85f),
                            Color(0xFF1565C0),
                            bold = true
                        )
                    }
                    HorizontalDivider(color = Color(0xFFD9E2EC), thickness = 1.dp)
                }
            }
        }

        // Bottom Action Bar: Next Row or Big Bold Enter Arrow for Next Page after 100 lines
        Surface(
            color = Color(0xFFF0F4F8),
            shadowElevation = 4.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Box(modifier = Modifier.padding(12.dp)) {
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
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1565C0))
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
                            openNextEntry()
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp),
                        shape = RoundedCornerShape(10.dp)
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
private fun HeaderCell(text: String, modifier: Modifier, align: TextAlign = TextAlign.Center) {
    Text(
        text = text,
        fontSize = 12.sp,
        fontWeight = FontWeight.Bold,
        color = Color.White,
        textAlign = align,
        modifier = modifier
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
        modifier = modifier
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
                    color = Color(0xFF1565C0),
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
                        colors = ButtonDefaults.textButtonColors(contentColor = Color(0xFFC62828))
                    ) { Text("Delete") }
                }
                TextButton(onClick = onDismiss) { Text("Cancel") }
            }
        }
    )
}
