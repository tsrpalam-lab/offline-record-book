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

private const val STOCK_SHEET_LINES = 500
private const val GAP_KEY = "__GAP__"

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
            StockPaperSheetScreen(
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

    Column(modifier = Modifier.fillMaxSize().background(T3Theme.BgWhite)) {
        RegisterTopBar(
            title = "Stock Book",
            subtitle = "Categories",
            onBack = null,
            trailing = {
                Button(
                    onClick = { newCategoryName = ""; showAddDialog = true },
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(containerColor = T3Theme.BrandTeal, contentColor = Color.White),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Category", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(categories, key = { it.id }) { cat ->
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = T3Theme.CardSoft,
                    border = BorderStroke(1.dp, T3Theme.BorderSoft),
                    modifier = Modifier.fillMaxWidth().clickable { onSelectCategory(cat) }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 15.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(cat.name, fontSize = 17.sp, fontWeight = FontWeight.Bold, color = T3Theme.BrandDark)
                            Spacer(Modifier.height(2.dp))
                            Text("${cat.products.size} products", fontSize = 12.sp, color = T3Theme.InkMuted)
                        }
                        IconButton(onClick = { categoryToDelete = cat }, modifier = Modifier.size(32.dp)) {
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
            dismissButton = { TextButton(onClick = { showAddDialog = false }) { Text("Cancel") } }
        )
    }

    categoryToDelete?.let { target ->
        AlertDialog(
            onDismissRequest = { categoryToDelete = null },
            title = { Text("Delete ${target.name}?") },
            text = { Text("This removes ${target.name} and all products inside it.") },
            confirmButton = {
                Button(
                    colors = ButtonDefaults.buttonColors(containerColor = T3Theme.DueRed),
                    onClick = {
                        onUpdateCategories(categories.filterNot { it.id == target.id })
                        categoryToDelete = null
                    }
                ) { Text("Delete") }
            },
            dismissButton = { TextButton(onClick = { categoryToDelete = null }) { Text("Cancel") } }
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

    Column(modifier = Modifier.fillMaxSize().background(T3Theme.BgWhite)) {
        RegisterTopBar(
            title = category.name,
            subtitle = "${category.products.size} products",
            onBack = onBack,
            trailing = {
                Button(
                    onClick = { newProductName = ""; showAddDialog = true },
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(containerColor = T3Theme.BrandTeal, contentColor = Color.White),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp)
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Product", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        )

        OutlinedTextField(
            value = search,
            onValueChange = { search = it },
            placeholder = { Text("Search product...", color = T3Theme.InkMuted) },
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
                Text("No products yet. Tap + Product to add.", color = T3Theme.InkMuted)
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(filtered, key = { it.id }) { prod ->
                    val lastRealRow = prod.rows.lastOrNull { it.dateKey != GAP_KEY }
                    val left = lastRealRow?.left ?: 0
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = T3Theme.CardSoft,
                        border = BorderStroke(1.dp, T3Theme.BorderSoft),
                        modifier = Modifier.fillMaxWidth().clickable { onSelectProduct(prod) }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 13.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(prod.name, fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = T3Theme.BrandDark, modifier = Modifier.weight(1f))
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = if (left > 0) T3Theme.ActivePill else Color(0xFFFDECEA)
                            ) {
                                Text(
                                    "Left: $left",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (left > 0) T3Theme.BrandTeal else T3Theme.DueRed,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                            Spacer(Modifier.width(4.dp))
                            IconButton(onClick = { productToDelete = prod }, modifier = Modifier.size(30.dp)) {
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
            dismissButton = { TextButton(onClick = { showAddDialog = false }) { Text("Cancel") } }
        )
    }

    productToDelete?.let { target ->
        AlertDialog(
            onDismissRequest = { productToDelete = null },
            title = { Text("Delete ${target.name}?") },
            text = { Text("This deletes the product and its stock sheet.") },
            confirmButton = {
                Button(
                    colors = ButtonDefaults.buttonColors(containerColor = T3Theme.DueRed),
                    onClick = {
                        onUpdateCategory(category.copy(products = category.products.filterNot { it.id == target.id }))
                        productToDelete = null
                    }
                ) { Text("Delete") }
            },
            dismissButton = { TextButton(onClick = { productToDelete = null }) { Text("Cancel") } }
        )
    }
}

@Composable
private fun StockPaperSheetScreen(
    categoryName: String,
    product: StockProduct,
    onBack: () -> Unit,
    onUpdateProduct: (StockProduct) -> Unit
) {
    val totalLines = maxOf(STOCK_SHEET_LINES, product.rows.size + 50)
    val lastRealRow = product.rows.lastOrNull { it.dateKey != GAP_KEY }
    val latestLeft = lastRealRow?.left ?: 0

    // Save cell edits straight to the sheet; inserts a 2-line gap automatically on a new day
    val updateLine: (Int, Int?, Int?, Int?) -> Unit = { lineIndex, newStock, newAdded, newSold ->
        val mutable = product.rows.toMutableList()

        if (lineIndex < mutable.size && mutable[lineIndex].dateKey != GAP_KEY) {
            val cur = mutable[lineIndex]
            mutable[lineIndex] = cur.copy(
                stock = newStock ?: cur.stock,
                added = newAdded ?: cur.added,
                sold = newSold ?: cur.sold
            )
            onUpdateProduct(product.copy(rows = mutable))
        } else {
            val prevReal = mutable.lastOrNull { it.dateKey != GAP_KEY }
            val today = todayDateKey()
            // Insert 2 blank lines if starting a new day
            if (prevReal != null && prevReal.dateKey != today) {
                repeat(2) {
                    mutable.add(StockRow(dateKey = GAP_KEY, dateLabel = "", timeLabel = "", stock = 0, added = 0, sold = 0))
                }
            }
            val carryStock = newStock ?: (prevReal?.left ?: 0)
            mutable.add(
                StockRow(
                    dateKey = today,
                    dateLabel = todayShortDate(),
                    timeLabel = nowTimeLabel(),
                    stock = carryStock,
                    added = newAdded ?: 0,
                    sold = newSold ?: 0
                )
            )
            onUpdateProduct(product.copy(rows = mutable))
        }
    }

    Column(modifier = Modifier.fillMaxSize().background(Color.White)) {
        RegisterTopBar(
            title = product.name,
            subtitle = "$categoryName • Left: $latestLeft • 500-line sheet",
            onBack = onBack
        )

        // Full-Screen Column Header Strip (clean T3 look)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min)
                .background(Color(0xFFE9F3F9)),
            verticalAlignment = Alignment.CenterVertically
        ) {
            SheetHeader("#", Modifier.width(34.dp))
            PaperVRule(T3Theme.MarginRed, 1.2.dp)
            SheetHeader("Date / Time", Modifier.weight(1.3f), TextAlign.Start)
            PaperVRule(T3Theme.PaperColRule)
            SheetHeader("Stock", Modifier.weight(0.85f))
            PaperVRule(T3Theme.PaperColRule)
            SheetHeader("Added", Modifier.weight(0.8f))
            PaperVRule(T3Theme.PaperColRule)
            SheetHeader("Sold", Modifier.weight(0.8f))
            PaperVRule(T3Theme.PaperColRule)
            SheetHeader("Left", Modifier.weight(0.85f))
        }
        HorizontalDivider(color = T3Theme.BrandTeal, thickness = 1.dp)

        // Full-Screen Edge-to-Edge Lined Paper Sheet (500 Lines)
        LazyColumn(
            modifier = Modifier.weight(1f).fillMaxWidth().background(Color.White)
        ) {
            items(totalLines) { idx ->
                val row = product.rows.getOrNull(idx)
                val isGap = row?.dateKey == GAP_KEY
                val isFilled = row != null && !isGap
                val isNextEntrySlot = row == null && idx == product.rows.size
                val prevLeft = lastRealRow?.left ?: 0

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(34.dp),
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

                    // Date / Time cell
                    Box(
                        modifier = Modifier.weight(1.3f).fillMaxHeight().padding(horizontal = 5.dp),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        if (isFilled && row != null) {
                            Column {
                                Text(row.dateLabel, fontSize = 10.sp, fontWeight = FontWeight.SemiBold, color = T3Theme.InkText, lineHeight = 11.sp)
                                Text(row.timeLabel, fontSize = 8.5.sp, color = T3Theme.InkMuted, lineHeight = 10.sp)
                            }
                        }
                    }
                    PaperVRule(T3Theme.PaperColRule)

                    if (isGap) {
                        Box(modifier = Modifier.weight(0.85f).fillMaxHeight())
                        PaperVRule(T3Theme.PaperColRule)
                        Box(modifier = Modifier.weight(0.8f).fillMaxHeight())
                        PaperVRule(T3Theme.PaperColRule)
                        Box(modifier = Modifier.weight(0.8f).fillMaxHeight())
                        PaperVRule(T3Theme.PaperColRule)
                        Box(modifier = Modifier.weight(0.85f).fillMaxHeight())
                    } else {
                        // Stock
                        PaperNumberCell(
                            textValue = if (isFilled && row != null && row.stock != 0) row.stock.toString() else "",
                            hint = if (isNextEntrySlot && lastRealRow != null) "$prevLeft" else "",
                            color = T3Theme.InkText,
                            modifier = Modifier.weight(0.85f),
                            onCommit = { v -> updateLine(idx, v, null, null) }
                        )
                        PaperVRule(T3Theme.PaperColRule)
                        // Added
                        PaperNumberCell(
                            textValue = if (isFilled && row != null && row.added != 0) row.added.toString() else "",
                            hint = "",
                            color = T3Theme.PaidGreen,
                            modifier = Modifier.weight(0.8f),
                            onCommit = { v -> updateLine(idx, null, v, null) }
                        )
                        PaperVRule(T3Theme.PaperColRule)
                        // Sold
                        PaperNumberCell(
                            textValue = if (isFilled && row != null && row.sold != 0) row.sold.toString() else "",
                            hint = "",
                            color = T3Theme.DueRed,
                            modifier = Modifier.weight(0.8f),
                            onCommit = { v -> updateLine(idx, null, null, v) }
                        )
                        PaperVRule(T3Theme.PaperColRule)
                        // Left (auto calculated)
                        Box(
                            modifier = Modifier.weight(0.85f).fillMaxHeight(),
                            contentAlignment = Alignment.Center
                        ) {
                            if (isFilled && row != null) {
                                Text(
                                    "${row.left}",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = T3Theme.BrandTeal,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                }
                HorizontalDivider(color = T3Theme.PaperRule, thickness = 0.8.dp)
            }
        }
    }
}

@Composable
private fun PaperNumberCell(
    textValue: String,
    hint: String,
    color: Color,
    modifier: Modifier,
    onCommit: (Int) -> Unit
) {
    var text by remember(textValue) { mutableStateOf(textValue) }
    Box(
        modifier = modifier.fillMaxHeight().padding(horizontal = 2.dp),
        contentAlignment = Alignment.Center
    ) {
        BasicTextField(
            value = text,
            onValueChange = { raw ->
                val cleaned = raw.filter { it.isDigit() }
                text = cleaned
                if (cleaned.isNotEmpty()) {
                    onCommit(cleaned.toIntOrNull() ?: 0)
                }
            },
            singleLine = true,
            cursorBrush = SolidColor(T3Theme.BrandTeal),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            textStyle = TextStyle(
                color = color,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                textAlign = TextAlign.Center
            ),
            decorationBox = { inner ->
                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    if (text.isEmpty() && hint.isNotEmpty()) {
                        Text(hint, fontSize = 12.sp, color = Color(0xFFB5C9D8))
                    }
                    inner()
                }
            },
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
