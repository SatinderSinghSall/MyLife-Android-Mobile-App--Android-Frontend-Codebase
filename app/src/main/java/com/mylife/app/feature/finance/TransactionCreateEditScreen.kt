package com.mylife.app.feature.finance

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Sell
import androidx.compose.material.icons.filled.Tag
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mylife.app.feature.finance.data.model.FinanceTransactionDto
import com.mylife.app.feature.finance.data.model.TransactionCreateRequest
import java.math.BigDecimal
import java.math.RoundingMode
import java.time.LocalDate

private val financePaymentMethods = listOf(
    "cash" to "Cash",
    "upi" to "UPI",
    "card" to "Card",
    "bank_transfer" to "Bank transfer",
    "wallet" to "Wallet",
    "other" to "Other"
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TransactionCreateEditScreen(
    viewModel: FinanceViewModel,
    transaction: FinanceTransactionDto? = null,
    onBackClick: () -> Unit,
    onSaved: () -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val isEditing = transaction != null
    val isBusy = state.isSaving

    var type by rememberSaveable(transaction?.id) { mutableStateOf(transaction?.type ?: "expense") }
    var title by rememberSaveable(transaction?.id) { mutableStateOf(transaction?.title.orEmpty()) }
    var amount by rememberSaveable(transaction?.id) {
        mutableStateOf(transaction?.amountPaise?.let {
            BigDecimal.valueOf(it, 2).stripTrailingZeros().toPlainString()
        }.orEmpty())
    }
    var date by rememberSaveable(transaction?.id) {
        mutableStateOf(transaction?.date?.take(10) ?: LocalDate.now().toString())
    }
    var paymentMethod by rememberSaveable(transaction?.id) {
        mutableStateOf(transaction?.paymentMethod ?: "other")
    }
    var categoryId by rememberSaveable(transaction?.id) { mutableStateOf(transaction?.categoryId) }
    var note by rememberSaveable(transaction?.id) { mutableStateOf(transaction?.note.orEmpty()) }
    var tagsText by rememberSaveable(transaction?.id) {
        mutableStateOf(transaction?.tags?.joinToString(", ").orEmpty())
    }

    var categoryMenuExpanded by remember { mutableStateOf(false) }
    var paymentMenuExpanded by remember { mutableStateOf(false) }
    var amountTouched by remember { mutableStateOf(false) }
    var dateTouched by remember { mutableStateOf(false) }
    var localError by remember { mutableStateOf<String?>(null) }

    val availableCategories = state.categories.filter {
        it.type.equals(type, ignoreCase = true) && !it.isArchived
    }
    val selectedCategory = availableCategories.firstOrNull { it.id == categoryId }
    val selectedPaymentLabel = financePaymentMethods.firstOrNull { it.first == paymentMethod }?.second ?: "Other"

    val parsedPaise = remember(amount) {
        try {
            if (amount.isBlank()) null
            else BigDecimal(amount.trim())
                .movePointRight(2)
                .setScale(0, RoundingMode.HALF_UP)
                .longValueExact()
                .takeIf { it > 0L }
        } catch (_: Exception) {
            null
        }
    }
    val amountError = when {
        !amountTouched -> null
        amount.isBlank() -> "Enter an amount."
        parsedPaise == null -> "Enter a valid amount greater than ₹0."
        else -> null
    }
    val titleError = when {
        title.length > 150 -> "Title must be 150 characters or fewer."
        else -> null
    }
    val dateError = if (!dateTouched) null else try {
        LocalDate.parse(date.trim())
        null
    } catch (_: Exception) {
        "Enter a valid date in YYYY-MM-DD format."
    }

    LaunchedEffect(type, categoryId, availableCategories) {
        if (categoryId != null && selectedCategory == null) categoryId = null
    }

    fun submit() {
        amountTouched = true
        dateTouched = true
        val amountValue = parsedPaise
        val validDate = try {
            LocalDate.parse(date.trim())
            true
        } catch (_: Exception) {
            false
        }

        when {
            amountValue == null -> localError = "Please correct the amount before saving."
            !validDate -> localError = "Please enter a valid transaction date."
            titleError != null -> localError = titleError
            note.length > 2000 -> localError = "Note must be 2,000 characters or fewer."
            else -> {
                localError = null
                viewModel.clearMessage()
                val request = TransactionCreateRequest(
                    type = type,
                    title = title.trim(),
                    amountPaise = amountValue,
                    categoryId = categoryId,
                    date = date.trim(),
                    paymentMethod = paymentMethod,
                    note = note.trim(),
                    tags = tagsText.split(",").map { it.trim() }.filter { it.isNotBlank() }.distinct()
                )
                if (isEditing) {
                    viewModel.updateTransaction(
                        id = transaction!!.id,
                        request = request,
                        onSuccess = onSaved
                    )
                } else {
                    viewModel.createTransaction(request = request, onSuccess = onSaved)
                }
            }
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            Surface(color = MaterialTheme.colorScheme.background) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .windowInsetsPadding(WindowInsets.statusBars)
                        .height(60.dp)
                        .padding(horizontal = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onBackClick, enabled = !isBusy) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(1.dp)) {
                        Text(
                            if (isEditing) "Edit transaction" else "Add transaction",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            if (isEditing) "Update your money activity" else "Keep track of where your money goes",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Surface(shape = CircleShape, color = MaterialTheme.colorScheme.primaryContainer) {
                        Icon(
                            if (isEditing) Icons.Default.ReceiptLong else Icons.Default.AccountBalanceWallet,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(10.dp).size(22.dp)
                        )
                    }
                }
            }
        },
        bottomBar = {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 8.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .imePadding()
                        .padding(horizontal = 18.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(
                        onClick = onBackClick,
                        enabled = !isBusy,
                        modifier = Modifier.weight(0.85f).height(54.dp),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Text("Cancel")
                    }
                    Button(
                        onClick = ::submit,
                        enabled = !isBusy,
                        modifier = Modifier.weight(1.35f).height(54.dp),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        if (isBusy) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                strokeWidth = 2.dp,
                                color = MaterialTheme.colorScheme.onPrimary
                            )
                            Spacer(Modifier.width(9.dp))
                            Text("Saving…")
                        } else {
                            Icon(Icons.Default.Check, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text(
                                if (isEditing) "Save changes" else "Save transaction",
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 18.dp)
                    .padding(top = 14.dp, bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        if (isEditing) "Refine the details" else "Where did your money go?",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        "Add the details below to keep your finances organised.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                AnimatedVisibility(visible = localError != null || state.actionMessage != null) {
                    FinanceFormErrorCard(
                        message = localError ?: state.actionMessage.orEmpty(),
                        title = if (state.actionMessage != null && localError == null) {
                            "Couldn't save transaction"
                        } else {
                            "Check the details below"
                        },
                        onDismiss = {
                            localError = null
                            viewModel.clearMessage()
                        }
                    )
                }

                FormSectionFinance(
                    title = "Transaction details",
                    subtitle = "Choose the type and enter the amount."
                ) {
                    Text("Transaction type", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        FilterChip(
                            selected = type == "expense",
                            onClick = { if (!isBusy) type = "expense" },
                            enabled = !isBusy,
                            label = { Text("Expense") },
                            leadingIcon = if (type == "expense") {
                                { Icon(Icons.Default.Payments, contentDescription = null, modifier = Modifier.size(17.dp)) }
                            } else null
                        )
                        FilterChip(
                            selected = type == "income",
                            onClick = { if (!isBusy) type = "income" },
                            enabled = !isBusy,
                            label = { Text("Income") },
                            leadingIcon = if (type == "income") {
                                { Icon(Icons.Default.Payments, contentDescription = null, modifier = Modifier.size(17.dp)) }
                            } else null
                        )
                    }

                    OutlinedTextField(
                        value = amount,
                        onValueChange = {
                            amount = it.filter { char -> char.isDigit() || char == '.' }
                            amountTouched = true
                            localError = null
                            viewModel.clearMessage()
                        },
                        modifier = Modifier.fillMaxWidth(),
                        enabled = !isBusy,
                        isError = amountError != null,
                        label = { Text("Amount (₹) *") },
                        placeholder = { Text("0.00") },
                        leadingIcon = { Text("₹", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        supportingText = {
                            if (amountError != null) Text(amountError, color = MaterialTheme.colorScheme.error)
                            else Text("Enter the transaction amount")
                        },
                        shape = RoundedCornerShape(15.dp)
                    )

                    OutlinedTextField(
                        value = title,
                        onValueChange = {
                            title = it
                            localError = null
                            viewModel.clearMessage()
                        },
                        modifier = Modifier.fillMaxWidth(),
                        enabled = !isBusy,
                        isError = titleError != null,
                        label = { Text("Title") },
                        placeholder = { Text("e.g. Groceries, Salary") },
                        singleLine = true,
                        supportingText = {
                            Text(
                                titleError ?: "${title.length}/150",
                                color = if (titleError != null) MaterialTheme.colorScheme.error
                                else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        },
                        shape = RoundedCornerShape(15.dp)
                    )
                }

                FormSectionFinance(
                    title = "Category & payment",
                    subtitle = "Add context to make reports more useful."
                ) {
                    ExposedDropdownMenuBox(
                        expanded = categoryMenuExpanded && !isBusy,
                        onExpandedChange = { if (!isBusy) categoryMenuExpanded = !categoryMenuExpanded }
                    ) {
                        OutlinedTextField(
                            value = selectedCategory?.name ?: "No category",
                            onValueChange = {},
                            modifier = Modifier.fillMaxWidth().menuAnchor(),
                            readOnly = true,
                            enabled = !isBusy,
                            label = { Text("Category") },
                            leadingIcon = { Icon(Icons.Default.Category, contentDescription = null) },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = categoryMenuExpanded) },
                            shape = RoundedCornerShape(15.dp)
                        )
                        ExposedDropdownMenu(
                            expanded = categoryMenuExpanded && !isBusy,
                            onDismissRequest = { categoryMenuExpanded = false }
                        ) {
                            DropdownMenuItem(
                                text = { Text("No category") },
                                onClick = { categoryId = null; categoryMenuExpanded = false }
                            )
                            availableCategories.forEach { category ->
                                DropdownMenuItem(
                                    text = { Text(category.name) },
                                    onClick = { categoryId = category.id; categoryMenuExpanded = false }
                                )
                            }
                        }
                    }
                    if (availableCategories.isEmpty()) {
                        Surface(
                            color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f),
                            shape = RoundedCornerShape(13.dp)
                        ) {
                            Row(
                                Modifier.fillMaxWidth().padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Default.Category, contentDescription = null, tint = MaterialTheme.colorScheme.onSecondaryContainer)
                                Spacer(Modifier.width(9.dp))
                                Text(
                                    "No ${type} categories yet. You can add one from Manage Categories.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                            }
                        }
                    }

                    ExposedDropdownMenuBox(
                        expanded = paymentMenuExpanded && !isBusy,
                        onExpandedChange = { if (!isBusy) paymentMenuExpanded = !paymentMenuExpanded }
                    ) {
                        OutlinedTextField(
                            value = selectedPaymentLabel,
                            onValueChange = {},
                            modifier = Modifier.fillMaxWidth().menuAnchor(),
                            readOnly = true,
                            enabled = !isBusy,
                            label = { Text("Payment method") },
                            leadingIcon = { Icon(Icons.Default.Payments, contentDescription = null) },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = paymentMenuExpanded) },
                            shape = RoundedCornerShape(15.dp)
                        )
                        ExposedDropdownMenu(
                            expanded = paymentMenuExpanded && !isBusy,
                            onDismissRequest = { paymentMenuExpanded = false }
                        ) {
                            financePaymentMethods.forEach { method ->
                                DropdownMenuItem(
                                    text = { Text(method.second) },
                                    onClick = { paymentMethod = method.first; paymentMenuExpanded = false }
                                )
                            }
                        }
                    }
                }

                FormSectionFinance(
                    title = "Date & notes",
                    subtitle = "Keep a useful record for future reference."
                ) {
                    OutlinedTextField(
                        value = date,
                        onValueChange = {
                            date = it
                            dateTouched = true
                            localError = null
                            viewModel.clearMessage()
                        },
                        modifier = Modifier.fillMaxWidth(),
                        enabled = !isBusy,
                        isError = dateError != null,
                        label = { Text("Transaction date *") },
                        placeholder = { Text("YYYY-MM-DD") },
                        leadingIcon = { Icon(Icons.Default.CalendarMonth, contentDescription = null) },
                        singleLine = true,
                        supportingText = {
                            if (dateError != null) Text(dateError, color = MaterialTheme.colorScheme.error)
                            else Text("Format: YYYY-MM-DD")
                        },
                        shape = RoundedCornerShape(15.dp)
                    )

                    OutlinedTextField(
                        value = note,
                        onValueChange = { note = it; localError = null },
                        modifier = Modifier.fillMaxWidth(),
                        enabled = !isBusy,
                        label = { Text("Note (optional)") },
                        placeholder = { Text("Add any extra details…") },
                        minLines = 3,
                        maxLines = 5,
                        supportingText = { Text("${note.length}/2000") },
                        isError = note.length > 2000,
                        shape = RoundedCornerShape(15.dp)
                    )

                    OutlinedTextField(
                        value = tagsText,
                        onValueChange = { tagsText = it; localError = null },
                        modifier = Modifier.fillMaxWidth(),
                        enabled = !isBusy,
                        label = { Text("Tags (optional)") },
                        placeholder = { Text("home, monthly, important") },
                        leadingIcon = { Icon(Icons.Default.Tag, contentDescription = null) },
                        singleLine = true,
                        shape = RoundedCornerShape(15.dp)
                    )
                    if (note.length > 2000) {
                        Text("Note must be 2,000 characters or fewer.", color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                    }
                }

                Surface(
                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Row(Modifier.padding(14.dp), verticalAlignment = Alignment.Top) {
                        Icon(Icons.Default.ReceiptLong, contentDescription = null, tint = MaterialTheme.colorScheme.onSecondaryContainer)
                        Spacer(Modifier.width(10.dp))
                        Text(
                            "Your transaction is saved to your MyLife account and will be included in your finance overview.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    }
                }
            }

            if (isBusy) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.32f))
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
                            modifier = Modifier.padding(horizontal = 30.dp, vertical = 24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(13.dp)
                        ) {
                            CircularProgressIndicator(strokeWidth = 3.dp)
                            Text(
                                if (isEditing) "Updating transaction…" else "Saving transaction…",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                "Please wait while we securely save your changes.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FormSectionFinance(
    title: String,
    subtitle: String,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(11.dp)) {
        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Column(verticalArrangement = Arrangement.spacedBy(12.dp), content = content)
    }
}

@Composable
private fun FinanceFormErrorCard(
    message: String,
    title: String,
    onDismiss: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
        shape = RoundedCornerShape(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(start = 14.dp, end = 6.dp, top = 11.dp, bottom = 11.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                Icons.Default.ErrorOutline,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onErrorContainer,
                modifier = Modifier.size(22.dp)
            )
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(title, color = MaterialTheme.colorScheme.onErrorContainer, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                Text(message, color = MaterialTheme.colorScheme.onErrorContainer, style = MaterialTheme.typography.bodySmall)
            }
            IconButton(onClick = onDismiss) {
                Icon(Icons.Default.Close, contentDescription = "Dismiss error", tint = MaterialTheme.colorScheme.onErrorContainer)
            }
        }
    }
}
