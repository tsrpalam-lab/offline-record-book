package com.recordbook.offline

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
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
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch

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
                        modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(modifier = Modifier.width(10.dp).fillMaxHeight().background(RegisterTheme.DeepBlue))
                        Row(
                            modifier = Modifier.weight(1f).padding(horizontal = 14.dp, vertical = 14.dp),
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
                    colors = ButtonDefaults.buttonColors(containerColor = RegisterTheme.DueRed),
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
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp)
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
                        modifier = Modifier.fillMaxWidth().clickable { onSelectProduct(prod) }
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(modifier = Modifier.width(7.dp).fillMaxHeight().background(RegisterTheme.OceanBlue))
                            Row(
                                modifier = Modifier.weight(1f).padding(horizontal = 12.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(prod.name, fontSize = 17.sp, fontWeight = FontWeight.SemiBold, color = RegisterTheme.InkDark, modifier = Modifier.weight(1f))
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
            dismissButton = { TextButton(onClick = { productToDelete = null }) { Text("Cancel") } }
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
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()

    LaunchedEffect(totalPages) {
        if (currentPage >= totalPages) currentPage = (totalPages - 1).coerceAtLeast(0)
    }

    val startIdx = currentPage * ROWS_PER_PAGE
    val pageRows = product.rows.drop(startIdx).take(ROWS_PER_PAGE)
    val isPageFull = pageRows.size >= ROWS_PER_PAGE
    val isLastPage = currentPage == totalPages - 1

    val addNextRow: () -> Unit = {
        val lastRow = product.rows.lastOrNull()
        val carryStock = lastRow?.left ?: 0
        val todayKey = todayDateKey()
        val dateLabelToUse = if (lastRow != null && lastRow.dateKey == todayKey) lastRow.dateLabel else todayShortDate()
        val newRow = StockRow(
            dateKey = todayKey,
            dateLabel = dateLabelToUse,
            timeLabel = nowTimeLabel(),
            stock = carryStock,
            added = 0,
            sold = 0
        )
        val updatedRows = product.rows + newRow
        onUpdateProduct(product.copy(rows = updatedRows))
        val newTotalPages = ((updatedRows.size - 1) / ROWS_PER_PAGE) + 1
        currentPage = newTotalPages - 1
        scope.launch {
            val idxOnPage = (updatedRows.size - 1) % ROWS_PER_PAGE
            listState.animateScrollToItem(idxOnPage)
        }
    }

    Column(modifier = Modifier.fillMaxSize().background(RegisterTheme.SkyTint)) {
        RegisterTopBar(
            title = product.name,
            subtitle = "$categoryName • Page ${currentPage + 1}/$totalPages • Left: ${product.latestLeft}",
            onBack = onBack,
            trailing = {
                if (totalPages > 1) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = { if (currentPage > 0) currentPage-- }, enabled = currentPage > 0) {
                            Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = "Prev", tint = Color.White)
                        }
                        Text("${currentPage + 1}/$totalPages", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        IconButton(onClick = { if (currentPage < totalPages - 1) currentPage++ }, enabled = currentPage < totalPages - 1) {
                            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = "Next", tint = Color.White)
                        }
                    }
                }
            }
        )

        // Excel-Style Full Grid Register Page
        Surface(
            modifier = Modifier.weight(1f).fillMaxWidth().padding(horizontal = 6.dp, vertical = 8.dp),
            shape = RoundedCornerShape(8.dp),
            color = RegisterTheme.PaperWhite,
            border = BorderStroke(1.5.dp, RegisterTheme.DeepBlue),
            shadowElevation = 4.dp
        ) {
            Row(modifier = Modifier.fillMaxSize()) {
                Box(modifier = Modifier.width(6.dp).fillMaxHeight().background(RegisterTheme.DeepBlue))

                Column(modifier = Modifier.weight(1f).fillMaxHeight()) {
                    // Header
                    Row(
                        modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min).background(RegisterTheme.OceanBlue),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        HeaderCell("#", Modifier.width(26.dp))
                        VerticalRule(Color(0xFFE99696), 1.5.dp)
                        HeaderCell("Date/Time", Modifier.weight(1.25f), TextAlign.Start)
                        VerticalRule(Color(0xFF6BA0C4))
                        HeaderCell("Stock", Modifier.weight(0.85f))
                        VerticalRule(Color(0xFF6BA0C4))
                        HeaderCell("Added", Modifier.weight(0.85f))
                        VerticalRule(Color(0xFF6BA0C4))
                        HeaderCell("Sold", Modifier.weight(0.85f))
                        VerticalRule(Color(0xFF6BA0C4))
                        HeaderCell("Left", Modifier.weight(0.85f))
                    }
                    HorizontalDivider(color = RegisterTheme.DeepBlue, thickness = 1.5.dp)

                    // Editable Excel Rows
                    LazyColumn(
                        state = listState,
                        modifier = Modifier.weight(1f).fillMaxWidth().background(RegisterTheme.PaperWhite)
                    ) {
                        if (pageRows.isEmpty()) {
                            item {
                                Box(
                                    modifier = Modifier.fillMaxWidth().padding(vertical = 48.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text("Tap + Next Row to start typing directly.", color = RegisterTheme.InkMuted)
                                }
                            }
                        } else {
                            itemsIndexed(pageRows, key = { _, r -> r.id }) { index, row ->
                                val lineNumber = index + 1
                                val rowBg = if (index % 2 == 0) RegisterTheme.PaperWhite else RegisterTheme.RowAlt
                                val updateRow: (StockRow) -> Unit = { edited ->
                                    onUpdateProduct(
                                        product.copy(rows = product.rows.map { if (it.id == row.id) edited else it })
                                    )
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
                                                // Tap line number to delete row if needed
                                                onUpdateProduct(product.copy(rows = product.rows.filterNot { it.id == row.id }))
                                            },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text("$lineNumber", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = RegisterTheme.InkMuted)
                                    }
                                    VerticalRule(RegisterTheme.MarginLine, 1.5.dp)
                                    Column(
                                        modifier = Modifier.weight(1.25f).padding(horizontal = 5.dp, vertical = 6.dp)
                                    ) {
                                        Text(row.dateLabel, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = RegisterTheme.InkDark)
                                        Text(row.timeLabel, fontSize = 9.sp, color = RegisterTheme.InkMuted)
                                    }
                                    VerticalRule(RegisterTheme.GridLine)
                                    ExcelNumberCell(
                                        value = row.stock,
                                        textColor = RegisterTheme.InkDark,
                                        allowEmptyAsZero = true,
                                        modifier = Modifier.weight(0.85f),
                                        onChange = { updateRow(row.copy(stock = it)) }
                                    )
                                    VerticalRule(RegisterTheme.GridLine)
                                    ExcelNumberCell(
                                        value = row.added,
                                        textColor = RegisterTheme.PaidGreen,
                                        allowEmptyAsZero = true,
                                        modifier = Modifier.weight(0.85f),
                                        onChange = { updateRow(row.copy(added = it)) }
                                    )
                                    VerticalRule(RegisterTheme.GridLine)
                                    ExcelNumberCell(
                                        value = row.sold,
                                        textColor = RegisterTheme.DueRed,
                                        allowEmptyAsZero = true,
                                        modifier = Modifier.weight(0.85f),
                                        onChange = { updateRow(row.copy(sold = it)) }
                                    )
                                    VerticalRule(RegisterTheme.GridLine)
                                    Text(
                                        "${row.left}",
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = RegisterTheme.OceanBlue,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.weight(0.85f).padding(vertical = 10.dp)
                                    )
                                }
                                HorizontalDivider(color = RegisterTheme.GridLine, thickness = 1.dp)
                            }
                        }
                    }
                }
            }
        }

        // Bottom Bar: Instant Next Row or Big Bold Enter Arrow for Next Page
        Surface(color = RegisterTheme.SkyTint, shadowElevation = 2.dp, modifier = Modifier.fillMaxWidth()) {
            Box(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
                if (isPageFull && isLastPage) {
                    Button(
                        onClick = addNextRow,
                        modifier = Modifier.fillMaxWidth().height(56.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = RegisterTheme.OceanBlue)
                    ) {
                        Icon(Icons.AutoMirrored.Filled.KeyboardReturn, contentDescription = "Next Page", modifier = Modifier.size(30.dp))
                        Spacer(Modifier.width(10.dp))
                        Text("NEXT PAGE  (Page ${totalPages + 1})", fontSize = 18.sp, fontWeight = FontWeight.ExtraBold)
                    }
                } else {
                    Button(
                        onClick = addNextRow,
                        modifier = Modifier.fillMaxWidth().height(48.dp),
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = RegisterTheme.DeepBlue)
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(
                            if (product.rows.isEmpty()) "Add Line 1"
                            else "Next Row  (Carry Left: ${product.latestLeft})",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ExcelNumberCell(
    value: Int,
    textColor: Color,
    allowEmptyAsZero: Boolean,
    modifier: Modifier,
    onChange: (Int) -> Unit
) {
    var text by remember(value) {
        mutableStateOf(if (value == 0 && allowEmptyAsZero) "" else value.toString())
    }
    Box(
        modifier = modifier.fillMaxHeight().padding(horizontal = 2.dp, vertical = 6.dp),
        contentAlignment = Alignment.Center
    ) {
        BasicTextField(
            value = text,
            onValueChange = { raw ->
                val cleaned = raw.filter { it.isDigit() }
                text = cleaned
                onChange(cleaned.toIntOrNull() ?: 0)
            },
            singleLine = true,
            cursorBrush = SolidColor(RegisterTheme.OceanBlue),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            textStyle = TextStyle(
                color = textColor,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.Center
            ),
            decorationBox = { inner ->
                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    if (text.isEmpty()) {
                        Text("0", fontSize = 13.sp, color = Color(0xFFB0C4D4))
                    }
                    inner()
                }
            },
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun VerticalRule(color: Color, width: Dp = 1.dp) {
    Box(modifier = Modifier.width(width).fillMaxHeight().background(color))
}

@Composable
private fun HeaderCell(text: String, modifier: Modifier, align: TextAlign = TextAlign.Center) {
    Text(
        text = text,
        fontSize = 11.sp,
        fontWeight = FontWeight.Bold,
        color = Color.White,
        textAlign = align,
        modifier = modifier.padding(horizontal = 3.dp, vertical = 9.dp)
    )
}
