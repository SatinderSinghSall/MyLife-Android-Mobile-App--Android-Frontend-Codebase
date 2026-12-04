package com.mylife.app.feature.finance

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.FolderOff
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Wallet
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mylife.app.feature.finance.data.model.CategoryCreateRequest
import com.mylife.app.feature.finance.data.model.FinanceCategoryDto

private val categoryColorOptions = listOf(
    "#6750A4", "#16845B", "#D65353", "#2878C8", "#E58A24",
    "#B34E9A", "#008F95", "#65717E", "#8C6B45", "#C04444"
)

private val categoryIconOptions = listOf(
    "🍔", "🛒", "🚗", "🏠", "💊", "🎓", "🎮", "✈️",
    "💰", "💼", "🎁", "📱", "⚡", "👕", "🐾", "📦"
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CategoryManagementScreen(
    viewModel: FinanceViewModel,
    onBackClick: () -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    var selectedType by rememberSaveable { mutableStateOf("expense") }
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var showCategoryDialog by remember { mutableStateOf(false) }
    var editingCategory by remember { mutableStateOf<FinanceCategoryDto?>(null) }
    var categoryToDelete by remember { mutableStateOf<FinanceCategoryDto?>(null) }
    var mainError by remember { mutableStateOf<String?>(null) }

    val snackbarHostState = remember { SnackbarHostState() }
    val isBusy = state.isSaving
    val isInitialLoading = state.isLoading && state.categories.isEmpty()

    val visibleCategories = remember(state.categories, selectedType, searchQuery) {
        state.categories
            .filter { it.type.equals(selectedType, ignoreCase = true) && !it.isArchived }
            .filter { it.name.contains(searchQuery.trim(), ignoreCase = true) }
            .sortedBy { it.name.lowercase() }
    }

    LaunchedEffect(state.actionMessage) {
        val message = state.actionMessage
        if (!message.isNullOrBlank()) {
            snackbarHostState.showSnackbar(message)
            viewModel.clearMessage()
        }
    }

    LaunchedEffect(state.error) {
        if (!state.error.isNullOrBlank()) mainError = state.error
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            Surface(color = MaterialTheme.colorScheme.background) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .windowInsetsPadding(WindowInsets.statusBars)
                        .height(64.dp)
                        .padding(horizontal = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onBackClick, enabled = !isBusy) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(1.dp)) {
                        Text("Categories", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        Text(
                            "Organize your income and expenses",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Surface(shape = CircleShape, color = MaterialTheme.colorScheme.primaryContainer) {
                        Icon(
                            Icons.Default.Category,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(10.dp).size(22.dp)
                        )
                    }
                }
            }
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = {
                    if (!isBusy && !isInitialLoading) {
                        editingCategory = null
                        showCategoryDialog = true
                    }
                },
                expanded = true,
                icon = { Icon(Icons.Default.Add, contentDescription = null) },
                text = { Text("Add category", fontWeight = FontWeight.SemiBold) },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 18.dp)
                    .padding(top = 12.dp, bottom = 8.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                CategorySummaryCard(
                    incomeCount = state.categories.count { it.type == "income" && !it.isArchived },
                    expenseCount = state.categories.count { it.type == "expense" && !it.isArchived },
                    isLoading = isInitialLoading
                )

                AnimatedVisibility(visible = mainError != null && state.categories.isEmpty()) {
                    CategoryErrorBanner(
                        message = mainError ?: "Unable to load categories.",
                        onRetry = {
                            mainError = null
                            viewModel.refresh()
                        },
                        onDismiss = { mainError = null }
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    CategoryTypeTab(
                        text = "Expenses",
                        selected = selectedType == "expense",
                        count = state.categories.count { it.type == "expense" && !it.isArchived },
                        modifier = Modifier.weight(1f),
                        enabled = !isBusy,
                        onClick = { selectedType = "expense" }
                    )
                    CategoryTypeTab(
                        text = "Income",
                        selected = selectedType == "income",
                        count = state.categories.count { it.type == "income" && !it.isArchived },
                        modifier = Modifier.weight(1f),
                        enabled = !isBusy,
                        onClick = { selectedType = "income" }
                    )
                }

                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !isBusy && !isInitialLoading,
                    singleLine = true,
                    placeholder = { Text("Search categories") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { searchQuery = "" }, enabled = !isBusy) {
                                Icon(Icons.Default.Close, contentDescription = "Clear search")
                            }
                        }
                    },
                    shape = RoundedCornerShape(16.dp)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            if (selectedType == "expense") "Expense categories" else "Income categories",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            if (searchQuery.isBlank()) "Manage your categories" else "Search results",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Text(
                        "${visibleCategories.size} ${if (visibleCategories.size == 1) "category" else "categories"}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                when {
                    isInitialLoading -> CategoryLoadingState()
                    state.error != null && state.categories.isEmpty() -> CategoryErrorState(
                        message = mainError ?: state.error ?: "Unable to load categories.",
                        onRetry = {
                            mainError = null
                            viewModel.refresh()
                        }
                    )
                    visibleCategories.isEmpty() -> CategoryEmptyState(
                        type = selectedType,
                        isSearching = searchQuery.isNotBlank(),
                        onClearSearch = { searchQuery = "" },
                        onAddClick = {
                            editingCategory = null
                            showCategoryDialog = true
                        }
                    )
                    else -> {
                        if (state.error != null && state.categories.isNotEmpty()) {
                            CategoryErrorBanner(
                                message = mainError ?: state.error.orEmpty(),
                                onRetry = {
                                    mainError = null
                                    viewModel.refresh()
                                },
                                onDismiss = { mainError = null }
                            )
                        }
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(top = 2.dp, bottom = 88.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            items(visibleCategories, key = { it.id }) { category ->
                                CategoryItem(
                                    category = category,
                                    enabled = !isBusy,
                                    onEditClick = {
                                        editingCategory = category
                                        showCategoryDialog = true
                                    },
                                    onDeleteClick = { categoryToDelete = category }
                                )
                            }
                        }
                    }
                }
            }

            if (state.isRefreshing && state.categories.isNotEmpty()) {
                LinearProgressIndicator(
                    modifier = Modifier.fillMaxWidth().align(Alignment.TopCenter)
                )
            }

            if (isBusy) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.30f))
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = {}
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = MaterialTheme.colorScheme.surface,
                        shadowElevation = 10.dp
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 28.dp, vertical = 22.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            CircularProgressIndicator(strokeWidth = 3.dp)
                            Text("Saving category…", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                            Text("Please wait while your changes are saved.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        }
    }

    if (showCategoryDialog) {
        CategoryEditorDialog(
            category = editingCategory,
            selectedType = selectedType,
            isSaving = state.isSaving,
            onDismiss = {
                if (!state.isSaving) {
                    showCategoryDialog = false
                    editingCategory = null
                }
            },
            onSave = { name, type, icon, color ->
                val request = CategoryCreateRequest(name = name, type = type, icon = icon, color = color)
                mainError = null
                if (editingCategory == null) {
                    viewModel.createCategory(request = request, onSuccess = {
                        showCategoryDialog = false
                        editingCategory = null
                    })
                } else {
                    viewModel.updateCategory(id = editingCategory!!.id, request = request, onSuccess = {
                        showCategoryDialog = false
                        editingCategory = null
                    })
                }
            }
        )
    }

    categoryToDelete?.let { category ->
        AlertDialog(
            onDismissRequest = { if (!state.isSaving) categoryToDelete = null },
            icon = { Icon(Icons.Default.DeleteOutline, contentDescription = null, tint = MaterialTheme.colorScheme.error) },
            title = { Text("Delete category?", fontWeight = FontWeight.Bold) },
            text = { Text("Are you sure you want to delete “${category.name}”? This action cannot be undone.") },
            confirmButton = {
                Button(
                    enabled = !state.isSaving,
                    onClick = {
                        viewModel.deleteCategory(category)
                        categoryToDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) { Text("Delete") }
            },
            dismissButton = {
                TextButton(enabled = !state.isSaving, onClick = { categoryToDelete = null }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun CategorySummaryCard(
    incomeCount: Int,
    expenseCount: Int,
    isLoading: Boolean
) {
    Card(
        modifier = Modifier.fillMaxWidth().animateContentSize(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 17.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("Your categories", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onPrimaryContainer)
                Text("Keep your finances organized", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.75f))
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("$expenseCount expenses", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f))
                    Text("$incomeCount income", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f))
                }
            }
            Column(horizontalAlignment = Alignment.End) {
                if (isLoading) {
                    CircularProgressIndicator(modifier = Modifier.size(28.dp), strokeWidth = 2.dp, color = MaterialTheme.colorScheme.onPrimaryContainer)
                } else {
                    Text("${incomeCount + expenseCount}", style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onPrimaryContainer)
                    Text("Total", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onPrimaryContainer)
                }
            }
        }
    }
}

@Composable
private fun CategoryTypeTab(
    text: String,
    selected: Boolean,
    count: Int,
    modifier: Modifier = Modifier,
    enabled: Boolean,
    onClick: () -> Unit
) {
    Surface(
        modifier = modifier.height(48.dp),
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(15.dp),
        color = if (selected) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surfaceContainerLow,
        border = if (selected) null else androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Text(text, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold, color = if (selected) MaterialTheme.colorScheme.onSecondaryContainer else MaterialTheme.colorScheme.onSurface)
            Spacer(Modifier.width(7.dp))
            Surface(shape = CircleShape, color = if (selected) MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.12f) else MaterialTheme.colorScheme.surfaceContainerHighest) {
                Text("$count", modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp), style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun CategoryItem(
    category: FinanceCategoryDto,
    enabled: Boolean,
    onEditClick: () -> Unit,
    onDeleteClick: () -> Unit
) {
    val categoryColor = parseCategoryColor(category.color)
    Card(
        modifier = Modifier.fillMaxWidth().animateContentSize(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 13.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier.size(48.dp).clip(RoundedCornerShape(15.dp)).background(categoryColor.copy(alpha = 0.13f)),
                contentAlignment = Alignment.Center
            ) {
                Text(category.icon.ifBlank { "📁" }, style = MaterialTheme.typography.titleLarge)
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(category.name, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(if (category.isDefault) "Default category" else "Custom category", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            IconButton(onClick = onEditClick, enabled = enabled) {
                Icon(Icons.Default.Edit, contentDescription = "Edit ${category.name}", tint = MaterialTheme.colorScheme.primary)
            }
            IconButton(onClick = onDeleteClick, enabled = enabled) {
                Icon(Icons.Default.DeleteOutline, contentDescription = "Delete ${category.name}", tint = MaterialTheme.colorScheme.error)
            }
        }
    }
}

@Composable
private fun CategoryEditorDialog(
    category: FinanceCategoryDto?,
    selectedType: String,
    isSaving: Boolean,
    onDismiss: () -> Unit,
    onSave: (name: String, type: String, icon: String, color: String) -> Unit
) {
    var name by remember(category?.id) { mutableStateOf(category?.name.orEmpty()) }
    var type by remember(category?.id, selectedType) { mutableStateOf(category?.type ?: selectedType) }
    var icon by remember(category?.id) { mutableStateOf(category?.icon?.takeIf { it.isNotBlank() } ?: "📁") }
    var color by remember(category?.id) { mutableStateOf(category?.color?.takeIf { it.isNotBlank() } ?: categoryColorOptions.first()) }
    var nameTouched by remember { mutableStateOf(false) }
    val nameError = when {
        !nameTouched -> null
        name.isBlank() -> "Category name is required."
        name.trim().length > 60 -> "Use 60 characters or fewer."
        else -> null
    }

    AlertDialog(
        onDismissRequest = { if (!isSaving) onDismiss() },
        title = {
            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(if (category == null) "New category" else "Edit category", fontWeight = FontWeight.Bold)
                Text("Personalize how you organize money.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        },
        text = {
            Column(
                modifier = Modifier.heightIn(max = 500.dp).verticalScroll(androidx.compose.foundation.rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(13.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it.take(60); nameTouched = true },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !isSaving,
                    isError = nameError != null,
                    label = { Text("Category name *") },
                    placeholder = { Text("e.g. Groceries") },
                    singleLine = true,
                    supportingText = {
                        Text(nameError ?: "${name.length}/60", color = if (nameError != null) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant)
                    },
                    shape = RoundedCornerShape(14.dp)
                )

                Text("Category type", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(selected = type == "expense", onClick = { type = "expense" }, enabled = !isSaving, label = { Text("Expense") })
                    FilterChip(selected = type == "income", onClick = { type = "income" }, enabled = !isSaving, label = { Text("Income") })
                }

                Text("Choose an icon", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                    items(categoryIconOptions) { option ->
                        Surface(
                            modifier = Modifier.size(42.dp).clip(RoundedCornerShape(12.dp)).clickable(enabled = !isSaving) { icon = option },
                            color = if (icon == option) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surfaceContainer,
                            shape = RoundedCornerShape(12.dp),
                            border = if (icon == option) androidx.compose.foundation.BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary) else null
                        ) {
                            Box(contentAlignment = Alignment.Center) { Text(option, style = MaterialTheme.typography.titleLarge) }
                        }
                    }
                }

                Text("Choose a color", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(11.dp)) {
                    items(categoryColorOptions) { option ->
                        val optionColor = parseCategoryColor(option)
                        Box(
                            modifier = Modifier.size(36.dp).clip(CircleShape).background(optionColor).clickable(enabled = !isSaving) { color = option },
                            contentAlignment = Alignment.Center
                        ) {
                            if (color.equals(option, ignoreCase = true)) Icon(Icons.Default.Check, contentDescription = "Selected", tint = Color.White, modifier = Modifier.size(19.dp))
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                enabled = name.isNotBlank() && name.trim().length <= 60 && !isSaving,
                onClick = { onSave(name.trim(), type, icon, color) }
            ) {
                if (isSaving) {
                    CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp, color = MaterialTheme.colorScheme.onPrimary)
                    Spacer(Modifier.width(8.dp))
                    Text("Saving…")
                } else {
                    Text(if (category == null) "Create category" else "Save changes")
                }
            }
        },
        dismissButton = {
            TextButton(enabled = !isSaving, onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
private fun CategoryEmptyState(
    type: String,
    isSearching: Boolean,
    onClearSearch: () -> Unit,
    onAddClick: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth().padding(vertical = 30.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(9.dp)
    ) {
        Surface(shape = CircleShape, color = MaterialTheme.colorScheme.secondaryContainer) {
            Icon(
                if (isSearching) Icons.Default.Search else Icons.Default.FolderOff,
                contentDescription = null,
                modifier = Modifier.padding(19.dp).size(32.dp),
                tint = MaterialTheme.colorScheme.onSecondaryContainer
            )
        }
        Text(
            if (isSearching) "No matching categories" else "Nothing here yet",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )
        Text(
            if (isSearching) "Try another name or clear your search."
            else "Create your first ${if (type == "expense") "expense" else "income"} category to keep things organized.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
        if (isSearching) {
            OutlinedButton(onClick = onClearSearch) { Text("Clear search") }
        } else {
            Button(onClick = onAddClick) {
                Icon(Icons.Default.Add, contentDescription = null)
                Spacer(Modifier.width(7.dp))
                Text("Add category")
            }
        }
    }
}

@Composable
private fun CategoryLoadingState() {
    Column(
        modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
        verticalArrangement = Arrangement.spacedBy(11.dp)
    ) {
        repeat(4) {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)
            ) {
                Row(
                    Modifier.fillMaxWidth().padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(Modifier.size(46.dp).clip(RoundedCornerShape(14.dp)).background(MaterialTheme.colorScheme.surfaceContainerHighest))
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Box(Modifier.fillMaxWidth(0.52f).height(13.dp).clip(CircleShape).background(MaterialTheme.colorScheme.surfaceContainerHighest))
                        Box(Modifier.fillMaxWidth(0.32f).height(10.dp).clip(CircleShape).background(MaterialTheme.colorScheme.surfaceContainerHighest))
                    }
                    Box(Modifier.width(54.dp).height(30.dp).clip(RoundedCornerShape(10.dp)).background(MaterialTheme.colorScheme.surfaceContainerHighest))
                }
            }
        }
        Row(Modifier.fillMaxWidth().padding(top = 5.dp), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
            CircularProgressIndicator(modifier = Modifier.size(17.dp), strokeWidth = 2.dp)
            Spacer(Modifier.width(9.dp))
            Text("Loading your categories…", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun CategoryErrorState(
    message: String,
    onRetry: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
        shape = RoundedCornerShape(20.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(9.dp)
        ) {
            Icon(Icons.Default.ErrorOutline, contentDescription = null, tint = MaterialTheme.colorScheme.onErrorContainer, modifier = Modifier.size(32.dp))
            Text("Couldn't load categories", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onErrorContainer)
            Text(message, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onErrorContainer, textAlign = TextAlign.Center)
            Button(onClick = onRetry) {
                Icon(Icons.Default.Add, contentDescription = null)
                Spacer(Modifier.width(7.dp))
                Text("Try again")
            }
        }
    }
}

@Composable
private fun CategoryErrorBanner(
    message: String,
    onRetry: () -> Unit,
    onDismiss: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
        shape = RoundedCornerShape(15.dp)
    ) {
        Row(
            Modifier.fillMaxWidth().padding(start = 12.dp, end = 4.dp, top = 9.dp, bottom = 9.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Default.ErrorOutline, contentDescription = null, tint = MaterialTheme.colorScheme.onErrorContainer)
            Spacer(Modifier.width(9.dp))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text("Couldn't refresh categories", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onErrorContainer)
                Text(message, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onErrorContainer, maxLines = 2, overflow = TextOverflow.Ellipsis)
            }
            TextButton(onClick = onRetry) { Text("Retry", color = MaterialTheme.colorScheme.onErrorContainer) }
            IconButton(onClick = onDismiss) { Icon(Icons.Default.Close, contentDescription = "Dismiss", tint = MaterialTheme.colorScheme.onErrorContainer) }
        }
    }
}

private fun parseCategoryColor(value: String): Color {
    return try {
        Color(android.graphics.Color.parseColor(value))
    } catch (_: Exception) {
        Color(0xFF6750A4)
    }
}
