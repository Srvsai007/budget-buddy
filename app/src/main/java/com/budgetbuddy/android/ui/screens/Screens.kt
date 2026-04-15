package com.budgetbuddy.android.ui.screens

import android.app.DatePickerDialog
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Flight
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.budgetbuddy.android.R
import com.budgetbuddy.android.data.model.CreatePaymentRequest
import com.budgetbuddy.android.data.model.PaymentRecordResponse
import com.budgetbuddy.android.data.model.SignupRequest
import com.budgetbuddy.android.data.model.UpdatePaymentRequest
import com.budgetbuddy.android.data.model.UpdateUserRequest
import com.budgetbuddy.android.data.repository.AppRepository
import com.budgetbuddy.android.session.SessionManager
import kotlinx.coroutines.launch
import java.math.BigDecimal
import java.time.LocalDate
import java.time.Year
import java.time.YearMonth
import java.time.format.TextStyle
import java.util.Locale

private val paymentModes = listOf("UPI", "Credit Card", "Debit Card", "Cash", "Net Banking")
private val itemTypes = listOf(
    "Vegetables", "Apparel", "Clothing", "Food", "Fruits", "Groceries",
    "Beverages", "Dining", "Snacks", "Dairy", "Personal Care", "Stationery",
    "Bakery", "Books", "Home Decor", "Insurance", "Accessories", "Shopping",
    "Electronics", "Transport", "Utilities", "Fuel", "Entertainment",
    "Medicines", "Fitness", "Sports", "Education", "Travel", "Rent", "Bills"
)
private val monthNames = listOf(
    "January", "February", "March", "April", "May", "June",
    "July", "August", "September", "October", "November", "December"
)

private data class CategoryVisual(
    val icon: ImageVector,
    val tint: Color,
)

private fun resolveCategoryVisual(itemType: String): CategoryVisual {
    val normalized = itemType.lowercase(Locale.ENGLISH)
    return when {
        normalized in setOf("food", "fruits", "vegetables", "groceries", "beverages", "dining", "snacks", "dairy", "bakery") -> {
            CategoryVisual(Icons.Default.Restaurant, Color(0xFFE07A5F))
        }
        normalized in setOf("shopping", "apparel", "clothing", "accessories", "electronics", "books", "stationery", "home decor") -> {
            CategoryVisual(Icons.Default.ShoppingBag, Color(0xFF8D6E63))
        }
        normalized in setOf("transport", "fuel") -> {
            CategoryVisual(Icons.Default.DirectionsCar, Color(0xFF577590))
        }
        normalized in setOf("rent", "bills", "utilities", "insurance") -> {
            CategoryVisual(Icons.Default.Home, Color(0xFF6D597A))
        }
        normalized in setOf("medicines", "personal care") -> {
            CategoryVisual(Icons.Default.LocalHospital, Color(0xFFBC4749))
        }
        normalized in setOf("fitness", "sports") -> {
            CategoryVisual(Icons.Default.FitnessCenter, Color(0xFF4D908E))
        }
        normalized == "education" -> CategoryVisual(Icons.Default.School, Color(0xFF7B6D8D))
        normalized == "travel" -> CategoryVisual(Icons.Default.Flight, Color(0xFF277DA1))
        else -> CategoryVisual(Icons.Default.AccountBalanceWallet, Color(0xFF8A7E72))
    }
}

@Composable
private fun AppBackground(content: @Composable () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(
                        MaterialTheme.colorScheme.primaryContainer,
                        MaterialTheme.colorScheme.surfaceContainerHighest,
                        MaterialTheme.colorScheme.background,
                    )
                )
            )
    ) {
        Box(
            modifier = Modifier
                .align(Alignment.TopStart)
                .size(220.dp)
                .alpha(0.35f)
                .background(
                    Brush.radialGradient(
                        listOf(
                            MaterialTheme.colorScheme.tertiary.copy(alpha = 0.35f),
                            Color.Transparent,
                        )
                    ),
                    RoundedCornerShape(bottomEnd = 120.dp),
                )
        )
        Box(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .size(260.dp)
                .alpha(0.25f)
                .background(
                    Brush.radialGradient(
                        listOf(
                            MaterialTheme.colorScheme.secondary.copy(alpha = 0.35f),
                            Color.Transparent,
                        )
                    ),
                    RoundedCornerShape(topStart = 140.dp),
                )
        )
        content()
    }
}

@Composable
private fun CenteredFormContainer(content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 560.dp),
            shape = RoundedCornerShape(30.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.96f)),
            elevation = CardDefaults.cardElevation(defaultElevation = 14.dp),
        ) {
            Column(
                modifier = Modifier
                    .animateContentSize(spring())
                    .padding(20.dp)
                    .border(
                        width = 1.dp,
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                        shape = RoundedCornerShape(22.dp),
                    )
                    .padding(16.dp),
                content = content,
            )
        }
    }
}

@Composable
private fun ThemeToggleChip(
    isDarkTheme: Boolean,
    onToggleTheme: () -> Unit,
    modifier: Modifier = Modifier,
) {
    AssistChip(
        onClick = onToggleTheme,
        modifier = modifier,
        label = { Text(if (isDarkTheme) "Light mode" else "Dark mode") },
        leadingIcon = {
            Icon(
                imageVector = if (isDarkTheme) Icons.Default.LightMode else Icons.Default.DarkMode,
                contentDescription = if (isDarkTheme) "Switch to light mode" else "Switch to dark mode",
            )
        },
        colors = AssistChipDefaults.assistChipColors(
            containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.9f),
            labelColor = MaterialTheme.colorScheme.onSurface,
            leadingIconContentColor = MaterialTheme.colorScheme.primary,
        ),
        border = AssistChipDefaults.assistChipBorder(
            enabled = true,
            borderColor = MaterialTheme.colorScheme.surfaceVariant,
        ),
    )
}

@Composable
private fun ThemeToggleAction(
    isDarkTheme: Boolean,
    onToggleTheme: () -> Unit,
) {
    IconButton(onClick = onToggleTheme) {
        Icon(
            imageVector = if (isDarkTheme) Icons.Default.LightMode else Icons.Default.DarkMode,
            contentDescription = if (isDarkTheme) "Switch to light mode" else "Switch to dark mode",
        )
    }
}

@Composable
private fun MetricCard(
    title: String,
    value: String,
    subtitle: String,
    icon: ImageVector,
    accent: Color,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier.animateContentSize(spring()),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.95f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(title, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Box(
                    modifier = Modifier
                        .background(accent.copy(alpha = 0.14f), RoundedCornerShape(12.dp))
                        .padding(8.dp),
                ) {
                    Icon(icon, contentDescription = null, tint = accent)
                }
            }
            Text(value, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun PaymentCategoryChip(itemType: String) {
    val visual = resolveCategoryVisual(itemType)
    AssistChip(
        onClick = {},
        enabled = false,
        label = { Text(itemType) },
        leadingIcon = { Icon(visual.icon, contentDescription = null, tint = visual.tint) },
        colors = AssistChipDefaults.assistChipColors(
            disabledContainerColor = visual.tint.copy(alpha = 0.12f),
            disabledLabelColor = MaterialTheme.colorScheme.onSurface,
            disabledLeadingIconContentColor = visual.tint,
        ),
        border = AssistChipDefaults.assistChipBorder(
            enabled = false,
            borderColor = visual.tint.copy(alpha = 0.25f),
        ),
    )
}

@Composable
private fun EmptyStateCard(
    title: String,
    message: String,
    icon: ImageVector,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f)),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Box(
                modifier = Modifier
                    .background(MaterialTheme.colorScheme.primaryContainer, RoundedCornerShape(18.dp))
                    .padding(14.dp),
            ) {
                Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            }
            Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            Text(message, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun AppLogo(size: Int = 68) {
    val painter = runCatching { painterResource(id = R.drawable.logo) }.getOrNull()
    if (painter != null) {
        Image(
            painter = painter,
            contentDescription = "Budget Buddy logo",
            modifier = Modifier
                .size(size.dp)
                .clip(RoundedCornerShape(14.dp)),
            contentScale = ContentScale.Crop,
        )
    } else {
        Box(
            modifier = Modifier
                .size(size.dp)
                .background(
                    brush = Brush.linearGradient(
                        listOf(MaterialTheme.colorScheme.primary, MaterialTheme.colorScheme.tertiary)
                    ),
                    shape = RoundedCornerShape(14.dp),
                ),
            contentAlignment = Alignment.Center,
        ) {
            Text("BB", color = Color.White, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun PasswordField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
) {
    var reveal by remember { mutableStateOf(false) }
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier,
        label = { Text(label) },
        visualTransformation = if (reveal) VisualTransformation.None else PasswordVisualTransformation(),
        trailingIcon = {
            IconButton(onClick = { reveal = !reveal }) {
                Icon(
                    imageVector = if (reveal) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                    contentDescription = if (reveal) "Hide password" else "Show password",
                )
            }
        },
        singleLine = true,
    )
}

@Composable
private fun DropdownField(
    label: String,
    value: String,
    options: List<String>,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    var showDialog by remember { mutableStateOf(false) }

    OutlinedButton(
        onClick = { showDialog = true },
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = value,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }
            Spacer(Modifier.weight(1f))
            Icon(
                imageVector = Icons.Default.ArrowDropDown,
                contentDescription = "Expand $label",
            )
        }
    }

    if (showDialog) {
        AlertDialog(
            onDismissRequest = { showDialog = false },
            title = { Text("Select $label") },
            text = {
                LazyColumn(modifier = Modifier.heightIn(max = 320.dp)) {
                    items(options) { option ->
                        DropdownMenuItem(
                            text = { Text(option) },
                            onClick = {
                                onSelect(option)
                                showDialog = false
                            },
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showDialog = false }) { Text("Close") }
            }
        )
    }
}

@Composable
private fun DatePickerField(
    label: String,
    value: String,
    onDateSelected: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val openDatePicker = {
        val current = runCatching { LocalDate.parse(value) }.getOrElse { LocalDate.now() }
        DatePickerDialog(
            context,
            { _, y, m, d ->
                onDateSelected(String.format(Locale.US, "%04d-%02d-%02d", y, m + 1, d))
            },
            current.year,
            current.monthValue - 1,
            current.dayOfMonth,
        ).show()
    }

    OutlinedButton(
        onClick = { openDatePicker() },
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = value,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }
            Spacer(Modifier.weight(1f))
            Icon(Icons.Default.DateRange, contentDescription = "Pick date")
        }
    }
}

@Composable
private fun EditPaymentDialog(
    payment: PaymentRecordResponse,
    onDismiss: () -> Unit,
    onDone: (transactionDate: String, paymentMode: String, itemName: String, itemType: String, amount: BigDecimal) -> Unit,
) {
    var transactionDate by remember(payment.id) { mutableStateOf(payment.transactionDate) }
    var paymentMode by remember(payment.id) { mutableStateOf(payment.paymentMode) }
    var itemName by remember(payment.id) { mutableStateOf(payment.itemName) }
    var itemType by remember(payment.id) { mutableStateOf(payment.itemType) }
    var amountText by remember(payment.id) { mutableStateOf(payment.amount.toString()) }
    var validationError by remember(payment.id) { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Edit Payment") },
        text = {
            Column(
                modifier = Modifier
                    .heightIn(max = 460.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                DatePickerField(
                    label = "Transaction Date",
                    value = transactionDate,
                    onDateSelected = {
                        transactionDate = it
                        validationError = null
                    },
                )
                DropdownField(
                    label = "Payment Mode",
                    value = paymentMode,
                    options = paymentModes,
                    onSelect = {
                        paymentMode = it
                        validationError = null
                    },
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = itemName,
                    onValueChange = {
                        itemName = it
                        validationError = null
                    },
                    label = { Text("Item Name") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                )
                DropdownField(
                    label = "Item Type",
                    value = itemType,
                    options = itemTypes,
                    onSelect = {
                        itemType = it
                        validationError = null
                    },
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = amountText,
                    onValueChange = {
                        amountText = it
                        validationError = null
                    },
                    label = { Text("Amount") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                )
                validationError?.let {
                    Text(it, color = MaterialTheme.colorScheme.error)
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val parsedAmount = amountText.toBigDecimalOrNull()
                    val validDate = runCatching { LocalDate.parse(transactionDate) }.isSuccess
                    when {
                        !validDate -> validationError = "Please pick a valid date"
                        itemName.isBlank() -> validationError = "Item name is required"
                        parsedAmount == null || parsedAmount < BigDecimal.ZERO -> {
                            validationError = "Enter a valid amount"
                        }
                        else -> onDone(
                            transactionDate,
                            paymentMode,
                            itemName.trim(),
                            itemType,
                            parsedAmount,
                        )
                    }
                }
            ) { Text("Done") }
        },
    )
}

@Composable
private fun ExpensePieChart(payments: List<PaymentRecordResponse>) {
    val grouped = payments
        .groupBy { it.itemType }
        .mapValues { (_, items) -> items.sumOf { if (it.amount.isFinite()) it.amount else 0.0 } }
        .toList()
        .filter { it.second > 0.0 && it.second.isFinite() }
        .sortedByDescending { it.second }

    val total = grouped.sumOf { it.second }
    val colors = listOf(
        Color(0xFF8B5E4A),
        Color(0xFF5C7A63),
        Color(0xFFC77E47),
        Color(0xFF6B8A9A),
        Color(0xFFB98A6C),
        Color(0xFF55724D),
        Color(0xFF4B5F7D),
    )

    if (grouped.isEmpty() || total <= 0.0 || !total.isFinite()) {
        EmptyStateCard(
            title = "No chart data yet",
            message = "Add a few expenses in this month to unlock category breakdowns.",
            icon = Icons.Default.AccountBalanceWallet,
        )
        return
    }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            Canvas(modifier = Modifier.size(220.dp)) {
                var startAngle = -90f
                grouped.forEachIndexed { index, entry ->
                    val sweep = ((entry.second / total) * 360.0).toFloat()
                    if (sweep.isFinite() && sweep > 0f) {
                        drawArc(
                            color = colors[index % colors.size],
                            startAngle = startAngle,
                            sweepAngle = sweep,
                            useCenter = false,
                            style = Stroke(width = 34.dp.toPx(), cap = StrokeCap.Round),
                        )
                        startAngle += sweep
                    }
                }
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("This month", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(
                    text = "₹${"%.0f".format(total)}",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                )
            }
        }

        grouped.forEachIndexed { index, entry ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Box(
                        modifier = Modifier
                            .size(12.dp)
                            .background(colors[index % colors.size], RoundedCornerShape(3.dp))
                    )
                    PaymentCategoryChip(entry.first)
                }
                Text("₹${"%.2f".format(entry.second)}", fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

@Composable
fun LoginScreen(
    repository: AppRepository,
    sessionManager: SessionManager,
    isDarkTheme: Boolean,
    onToggleTheme: () -> Unit,
    onNavigateSignup: () -> Unit,
    onNavigateForgotPassword: () -> Unit,
    onLoginSuccess: () -> Unit,
) {
    val scope = rememberCoroutineScope()
    val snackbar = remember { SnackbarHostState() }

    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var loading by remember { mutableStateOf(false) }

    Scaffold(snackbarHost = { SnackbarHost(snackbar) }) { padding ->
        AppBackground {
            LazyColumn(modifier = Modifier.padding(padding)) {
                item {
                    CenteredFormContainer {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                            ThemeToggleChip(isDarkTheme = isDarkTheme, onToggleTheme = onToggleTheme)
                        }
                        Spacer(Modifier.height(8.dp))
                        AppLogo()
                        Spacer(Modifier.height(12.dp))
                        Text("Budget Buddy", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                        Text("Smart budget tracking in your pocket", color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(Modifier.height(18.dp))

                        OutlinedTextField(
                            value = username,
                            onValueChange = { username = it },
                            modifier = Modifier.fillMaxWidth(),
                            label = { Text("Username") },
                            singleLine = true,
                        )
                        Spacer(Modifier.height(10.dp))
                        PasswordField(
                            value = password,
                            onValueChange = { password = it },
                            label = "Password",
                            modifier = Modifier.fillMaxWidth(),
                        )
                        Spacer(Modifier.height(16.dp))

                        Button(
                            onClick = {
                                if (username.isBlank() || password.isBlank()) {
                                    scope.launch { snackbar.showSnackbar("Username and password are required") }
                                    return@Button
                                }
                                loading = true
                                scope.launch {
                                    val result = repository.login(username.trim(), password.trim())
                                    loading = false
                                    result.onSuccess {
                                        sessionManager.saveSession(username.trim(), it.firstName, it.lastName)
                                        onLoginSuccess()
                                    }.onFailure {
                                        snackbar.showSnackbar("Login failed: ${it.message}")
                                    }
                                }
                            },
                            enabled = !loading,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            if (loading) CircularProgressIndicator(modifier = Modifier.width(20.dp), strokeWidth = 2.dp)
                            else Text("Login")
                        }

                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            TextButton(onClick = onNavigateSignup) { Text("Create account") }
                            TextButton(onClick = onNavigateForgotPassword) { Text("Forgot password") }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SignupScreen(
    repository: AppRepository,
    isDarkTheme: Boolean,
    onToggleTheme: () -> Unit,
    onBackToLogin: () -> Unit,
) {
    val scope = rememberCoroutineScope()
    val snackbar = remember { SnackbarHostState() }

    var firstName by remember { mutableStateOf("") }
    var lastName by remember { mutableStateOf("") }
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var salary by remember { mutableStateOf("") }
    var loading by remember { mutableStateOf(false) }

    Scaffold(snackbarHost = { SnackbarHost(snackbar) }) { padding ->
        AppBackground {
            LazyColumn(modifier = Modifier.padding(padding)) {
                item {
                    CenteredFormContainer {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                            ThemeToggleChip(isDarkTheme = isDarkTheme, onToggleTheme = onToggleTheme)
                        }
                        Spacer(Modifier.height(8.dp))
                        AppLogo(58)
                        Spacer(Modifier.height(10.dp))
                        Text("Create Account", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(14.dp))

                        OutlinedTextField(value = firstName, onValueChange = { firstName = it }, modifier = Modifier.fillMaxWidth(), label = { Text("First Name") }, singleLine = true)
                        Spacer(Modifier.height(8.dp))
                        OutlinedTextField(value = lastName, onValueChange = { lastName = it }, modifier = Modifier.fillMaxWidth(), label = { Text("Last Name") }, singleLine = true)
                        Spacer(Modifier.height(8.dp))
                        OutlinedTextField(value = username, onValueChange = { username = it }, modifier = Modifier.fillMaxWidth(), label = { Text("Username") }, singleLine = true)
                        Spacer(Modifier.height(8.dp))
                        PasswordField(value = password, onValueChange = { password = it }, label = "Password", modifier = Modifier.fillMaxWidth())
                        Spacer(Modifier.height(8.dp))
                        OutlinedTextField(value = salary, onValueChange = { salary = it }, modifier = Modifier.fillMaxWidth(), label = { Text("Monthly Salary") }, singleLine = true)
                        Spacer(Modifier.height(16.dp))

                        Button(
                            onClick = {
                                if (firstName.isBlank() || lastName.isBlank() || username.isBlank() || password.isBlank()) {
                                    scope.launch { snackbar.showSnackbar("All fields are required") }
                                    return@Button
                                }
                                val salaryValue = salary.toBigDecimalOrNull()
                                if (salaryValue == null || salaryValue < BigDecimal.ZERO) {
                                    scope.launch { snackbar.showSnackbar("Enter a valid salary") }
                                    return@Button
                                }

                                loading = true
                                scope.launch {
                                    val result = repository.signup(
                                        SignupRequest(
                                            firstName = firstName.trim(),
                                            lastName = lastName.trim(),
                                            username = username.trim(),
                                            password = password.trim(),
                                            salary = salaryValue,
                                        )
                                    )
                                    loading = false

                                    result.onSuccess {
                                        snackbar.showSnackbar("Signup successful")
                                        onBackToLogin()
                                    }.onFailure {
                                        snackbar.showSnackbar("Signup failed: ${it.message}")
                                    }
                                }
                            },
                            enabled = !loading,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            if (loading) CircularProgressIndicator(modifier = Modifier.width(20.dp), strokeWidth = 2.dp)
                            else Text("Sign Up")
                        }

                        TextButton(onClick = onBackToLogin, modifier = Modifier.align(Alignment.End)) {
                            Text("Back to login")
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ForgotPasswordScreen(
    repository: AppRepository,
    isDarkTheme: Boolean,
    onToggleTheme: () -> Unit,
    onBackToLogin: () -> Unit,
) {
    val scope = rememberCoroutineScope()
    val snackbar = remember { SnackbarHostState() }

    var step by remember { mutableIntStateOf(1) }
    var username by remember { mutableStateOf("") }
    var salary by remember { mutableStateOf("") }
    var newPassword by remember { mutableStateOf("") }
    var loading by remember { mutableStateOf(false) }

    Scaffold(snackbarHost = { SnackbarHost(snackbar) }) { padding ->
        AppBackground {
            LazyColumn(modifier = Modifier.padding(padding)) {
                item {
                    CenteredFormContainer {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                            ThemeToggleChip(isDarkTheme = isDarkTheme, onToggleTheme = onToggleTheme)
                        }
                        Spacer(Modifier.height(8.dp))
                        Text("Forgot Password", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(16.dp))

                        OutlinedTextField(
                            value = username,
                            onValueChange = { if (step == 1) username = it },
                            modifier = Modifier.fillMaxWidth(),
                            label = { Text("Username") },
                            enabled = step == 1,
                            singleLine = true,
                        )

                        if (step >= 2) {
                            Spacer(Modifier.height(8.dp))
                            OutlinedTextField(value = salary, onValueChange = { salary = it }, modifier = Modifier.fillMaxWidth(), label = { Text("Monthly Salary") }, singleLine = true)
                        }

                        if (step >= 3) {
                            Spacer(Modifier.height(8.dp))
                            PasswordField(value = newPassword, onValueChange = { newPassword = it }, label = "New Password", modifier = Modifier.fillMaxWidth())
                        }

                        Spacer(Modifier.height(16.dp))
                        Button(
                            onClick = {
                                if (username.isBlank()) {
                                    scope.launch { snackbar.showSnackbar("Username is required") }
                                    return@Button
                                }
                                loading = true
                                scope.launch {
                                    when (step) {
                                        1 -> repository.userExists(username.trim())
                                            .onSuccess {
                                                if (it.exists) {
                                                    step = 2
                                                    snackbar.showSnackbar("Username verified")
                                                } else {
                                                    snackbar.showSnackbar("Username does not exist")
                                                }
                                            }
                                            .onFailure { snackbar.showSnackbar("Check failed: ${it.message}") }

                                        2 -> {
                                            val salaryValue = salary.toBigDecimalOrNull()
                                            if (salaryValue == null || salaryValue < BigDecimal.ZERO) {
                                                snackbar.showSnackbar("Enter valid salary")
                                            } else {
                                                repository.validateDetails(username.trim(), salaryValue)
                                                    .onSuccess {
                                                        if (it.isValid) {
                                                            step = 3
                                                            snackbar.showSnackbar("Validation successful")
                                                        } else {
                                                            snackbar.showSnackbar("Validation failed: Details do not match")
                                                        }
                                                    }
                                                    .onFailure { snackbar.showSnackbar("Validation failed: ${it.message}") }
                                            }
                                        }

                                        else -> {
                                            if (newPassword.isBlank()) {
                                                snackbar.showSnackbar("New password is required")
                                            } else {
                                                repository.changePassword(username.trim(), newPassword.trim())
                                                    .onSuccess {
                                                        if (it.changed) {
                                                            snackbar.showSnackbar("Password changed")
                                                            onBackToLogin()
                                                        } else {
                                                            snackbar.showSnackbar("Password change failed")
                                                        }
                                                    }
                                                    .onFailure { snackbar.showSnackbar("Password reset failed: ${it.message}") }
                                            }
                                        }
                                    }
                                    loading = false
                                }
                            },
                            enabled = !loading,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            val buttonLabel = when (step) {
                                1 -> "Check Username"
                                2 -> "Validate Salary"
                                else -> "Change Password"
                            }
                            if (loading) CircularProgressIndicator(modifier = Modifier.width(20.dp), strokeWidth = 2.dp)
                            else Text(buttonLabel)
                        }

                        TextButton(onClick = onBackToLogin, modifier = Modifier.align(Alignment.End)) {
                            Text("Back to login")
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun DashboardScreen(
    repository: AppRepository,
    sessionManager: SessionManager,
    isDarkTheme: Boolean,
    onToggleTheme: () -> Unit,
    onLogout: () -> Unit,
    onOpenUploadBill: () -> Unit,
    onOpenUserDetails: () -> Unit,
) {
    val scope = rememberCoroutineScope()
    val snackbar = remember { SnackbarHostState() }

    val username = sessionManager.username()
    var month by remember {
        mutableStateOf(LocalDate.now().month.getDisplayName(TextStyle.FULL, Locale.ENGLISH))
    }
    var year by remember { mutableIntStateOf(Year.now().value) }
    var selectedDay by remember { mutableIntStateOf(LocalDate.now().dayOfMonth) }
    var editingPayment by remember { mutableStateOf<PaymentRecordResponse?>(null) }
    var salary by remember { mutableStateOf("--") }
    var weeklyBudget by remember { mutableStateOf(BigDecimal("3500")) }
    var weeklySpent by remember { mutableStateOf(BigDecimal.ZERO) }
    var insights by remember { mutableStateOf(listOf<String>()) }
    val payments = remember { mutableStateListOf<PaymentRecordResponse>() }
    var loading by remember { mutableStateOf(false) }

    val daysInMonth by remember(month, year) {
        derivedStateOf {
            val monthIndex = monthNames.indexOf(month) + 1
            if (monthIndex == 0) 30 else YearMonth.of(year, monthIndex).lengthOfMonth()
        }
    }

    val dayPayments by remember { derivedStateOf {
        val dayStr = selectedDay.toString().padStart(2, '0')
        payments.filter { it.transactionDate.endsWith("-$dayStr") }
    } }
    val monthlyTotal by remember { derivedStateOf { payments.sumOf { it.amount } } }

    fun refresh() {
        loading = true
        scope.launch {
            repository.monthlySalary(username).onSuccess { salary = it.salary.toPlainString() }
            repository.userDetails(username).onSuccess { weeklyBudget = it.weeklyBudget }
            repository.paymentsByMonth(username, month.lowercase(Locale.ENGLISH), year)
                .onSuccess {
                    payments.clear()
                    payments.addAll(it)
                }
                .onFailure { snackbar.showSnackbar("Could not load payments") }

            // Compute current week spending (Monday–Sunday)
            val now = LocalDate.now()
            val weekStart = now.with(java.time.DayOfWeek.MONDAY)
            val weekEnd = now.with(java.time.DayOfWeek.SUNDAY)
            val currentMonthName = now.month.getDisplayName(TextStyle.FULL, Locale.ENGLISH).lowercase(Locale.ENGLISH)
            val currentYear = now.year
            val sourcePayments = if (month.lowercase(Locale.ENGLISH) == currentMonthName && year == currentYear) {
                payments.toList()
            } else {
                var weekPaymentList = listOf<com.budgetbuddy.android.data.model.PaymentRecordResponse>()
                repository.paymentsByMonth(username, currentMonthName, currentYear)
                    .onSuccess { weekPaymentList = it }
                weekPaymentList
            }
            weeklySpent = sourcePayments
                .filter {
                    val d = LocalDate.parse(it.transactionDate)
                    !d.isBefore(weekStart) && !d.isAfter(weekEnd)
                }
                .fold(BigDecimal.ZERO) { acc, p -> acc + p.amount.toBigDecimal() }

            repository.spendingInsights(username, month.lowercase(Locale.ENGLISH), year)
                .onSuccess { insights = it.insights }
                .onFailure { insights = listOf("Unable to fetch insights right now") }

            loading = false
        }
    }

    LaunchedEffect(month, year) {
        val now = LocalDate.now()
        val nowMonthName = now.month.getDisplayName(TextStyle.FULL, Locale.ENGLISH)
        selectedDay = if (month == nowMonthName && year == now.year) now.dayOfMonth else 1
        refresh()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.9f),
                    titleContentColor = MaterialTheme.colorScheme.onSurface,
                ),
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        AppLogo(34)
                        Text("Hello, ${sessionManager.fullName()}")
                    }
                },
                actions = {
                    ThemeToggleAction(isDarkTheme = isDarkTheme, onToggleTheme = onToggleTheme)
                    TextButton(onClick = onOpenUserDetails) { Text("Profile") }
                    TextButton(onClick = onLogout) { Text("Logout") }
                },
            )
        },
        snackbarHost = { SnackbarHost(snackbar) },
    ) { padding ->
        AppBackground {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                item {
                    val budgetDouble = weeklyBudget.toDouble()
                    val spentDouble = weeklySpent.toDouble()
                    val fraction = if (budgetDouble > 0.0) (spentDouble / budgetDouble).coerceIn(0.0, 1.0).toFloat() else 0f
                    val animatedFraction by animateFloatAsState(
                        targetValue = fraction,
                        animationSpec = spring(dampingRatio = 0.85f, stiffness = 220f),
                        label = "weeklyBudgetProgress",
                    )
                    val pct = (animatedFraction * 100).toInt()
                    val barColor = when {
                        animatedFraction >= 0.9f -> Color(0xFFD32F2F)
                        animatedFraction >= 0.7f -> Color(0xFFF57C00)
                        else -> Color(0xFF388E3C)
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .animateContentSize(spring()),
                            shape = RoundedCornerShape(28.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.9f)
                            ),
                            elevation = CardDefaults.cardElevation(defaultElevation = 12.dp),
                        ) {
                            Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text("Your money snapshot", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                                Text(
                                    "A quick view of this week and this month's momentum.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Text("Spent: ₹${"%.2f".format(spentDouble)}", style = MaterialTheme.typography.bodyMedium)
                                    Text("Budget: ₹${"%.2f".format(budgetDouble)}", style = MaterialTheme.typography.bodyMedium)
                                }
                                LinearProgressIndicator(
                                    progress = { animatedFraction },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(12.dp)
                                        .clip(RoundedCornerShape(8.dp)),
                                    color = barColor,
                                    trackColor = MaterialTheme.colorScheme.surfaceVariant,
                                )
                                Text(
                                    "$pct% used this week",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = barColor,
                                    fontWeight = FontWeight.Medium,
                                )
                            }
                        }

                        FlowRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            MetricCard(
                                title = "Monthly Spend",
                                value = "₹${"%.2f".format(monthlyTotal)}",
                                subtitle = "For $month $year",
                                icon = Icons.Default.AccountBalanceWallet,
                                accent = Color(0xFFC77E47),
                                modifier = Modifier.weight(1f),
                            )
                            MetricCard(
                                title = "Transactions",
                                value = payments.size.toString(),
                                subtitle = "Captured this month",
                                icon = Icons.Default.AccountBalanceWallet,
                                accent = Color(0xFF5C7A63),
                                modifier = Modifier.weight(1f),
                            )
                            val remaining = weeklyBudget.subtract(weeklySpent)
                            MetricCard(
                                title = if (remaining >= BigDecimal.ZERO) "Remaining" else "Over Budget",
                                value = "₹${remaining.abs().toPlainString()}",
                                subtitle = if (remaining >= BigDecimal.ZERO) "Left for this week" else "Beyond weekly target",
                                icon = Icons.Default.AccountBalanceWallet,
                                accent = if (remaining >= BigDecimal.ZERO) Color(0xFF4D908E) else Color(0xFFBC4749),
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                }

                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.95f)),
                        elevation = CardDefaults.cardElevation(defaultElevation = 10.dp),
                    ) {
                        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("Monthly Salary: $salary", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                            DropdownField(
                                label = "Month",
                                value = month,
                                options = monthNames,
                                onSelect = { month = it },
                                modifier = Modifier.fillMaxWidth(),
                            )
                            DropdownField(
                                label = "Year",
                                value = year.toString(),
                                options = (Year.now().value - 10..Year.now().value + 1).map { it.toString() },
                                onSelect = { year = it.toInt() },
                                modifier = Modifier.fillMaxWidth(),
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(
                                    onClick = { refresh() },
                                    enabled = !loading,
                                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                                ) { Text("Refresh") }
                                Button(
                                    onClick = onOpenUploadBill,
                                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary),
                                ) { Text("Upload / Add") }
                            }
                        }
                    }
                }

                item {
                    Text("Spending Insights", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                }

                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.95f)),
                    ) {
                        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("Spending by Category", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                            ExpensePieChart(payments = payments)
                        }
                    }
                }

                items(insights) { insight ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.95f)),
                    ) {
                        Text(insight, modifier = Modifier.padding(12.dp))
                    }
                }

                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text("Payments", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                        DropdownField(
                            label = "Day",
                            value = selectedDay.toString(),
                            options = (1..daysInMonth).map { it.toString() },
                            onSelect = { selectedDay = it.toInt() },
                            modifier = Modifier.width(120.dp),
                        )
                    }
                }

                if (dayPayments.isEmpty()) {
                    item {
                        EmptyStateCard(
                            title = "No payments on this day",
                            message = "There are no expenses on day $selectedDay of $month $year.",
                            icon = Icons.Default.AccountBalanceWallet,
                        )
                    }
                } else {
                    items(dayPayments) { payment ->
                        val isCurrentDateItem = payment.transactionDate == LocalDate.now().toString()
                        val visual = resolveCategoryVisual(payment.itemType)
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .animateContentSize(spring()),
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.95f)),
                        ) {
                            Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Text(payment.itemName, fontWeight = FontWeight.Bold)
                                    TextButton(
                                        onClick = { editingPayment = payment },
                                        enabled = isCurrentDateItem,
                                    ) {
                                        Text("Edit")
                                    }
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    PaymentCategoryChip(payment.itemType)
                                    Text(
                                        payment.paymentMode,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        payment.transactionDate,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Box(
                                            modifier = Modifier
                                                .size(10.dp)
                                                .background(visual.tint, RoundedCornerShape(999.dp))
                                        )
                                        Text("₹${payment.amount}", fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            editingPayment?.let { selectedPayment ->
                EditPaymentDialog(
                    payment = selectedPayment,
                    onDismiss = { editingPayment = null },
                    onDone = { transactionDate, paymentMode, itemName, itemType, amount ->
                        loading = true
                        scope.launch {
                            repository.updatePayment(
                                UpdatePaymentRequest(
                                    id = selectedPayment.id,
                                    username = username,
                                    transactionDate = transactionDate,
                                    paymentMode = paymentMode,
                                    itemName = itemName,
                                    itemType = itemType,
                                    amount = amount,
                                )
                            ).onSuccess {
                                editingPayment = null
                                snackbar.showSnackbar("Payment updated")
                                refresh()
                            }.onFailure {
                                loading = false
                                snackbar.showSnackbar("Update failed: ${it.message}")
                            }
                        }
                    }
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun UploadBillScreen(
    repository: AppRepository,
    sessionManager: SessionManager,
    isDarkTheme: Boolean,
    onToggleTheme: () -> Unit,
    onBack: () -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbar = remember { SnackbarHostState() }

    var inputMode by remember { mutableStateOf("manual") }
    var date by remember { mutableStateOf(LocalDate.now().toString()) }
    var mode by remember { mutableStateOf("UPI") }
    var itemName by remember { mutableStateOf("") }
    var itemType by remember { mutableStateOf("Food") }
    var amount by remember { mutableStateOf("") }
    var selectedPdf by remember { mutableStateOf<Uri?>(null) }
    var loading by remember { mutableStateOf(false) }

    val pickPdfLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent(),
    ) { uri ->
        selectedPdf = uri
    }

    Scaffold(
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.9f),
                    titleContentColor = MaterialTheme.colorScheme.onSurface,
                ),
                title = { Text("Upload Or Add Expense") },
                navigationIcon = {
                    Text(
                        "Back",
                        modifier = Modifier
                            .padding(12.dp)
                            .clickable { onBack() },
                    )
                },
                actions = {
                    ThemeToggleAction(isDarkTheme = isDarkTheme, onToggleTheme = onToggleTheme)
                },
            )
        },
        snackbarHost = { SnackbarHost(snackbar) },
    ) { padding ->
        AppBackground {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.95f)),
                    ) {
                        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text("Expense Input Method", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(onClick = { inputMode = "manual" }, enabled = inputMode != "manual") { Text("Enter details manually") }
                                Button(onClick = { inputMode = "bill" }, enabled = inputMode != "bill") { Text("I have a bill (PDF)") }
                            }
                        }
                    }
                }

                item {
                    Crossfade(targetState = inputMode, label = "expenseInputMode") { currentMode ->
                        if (currentMode == "manual") {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(24.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.95f)),
                            ) {
                                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text("Manual Expense", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)

                                    DatePickerField(
                                        label = "Transaction Date",
                                        value = date,
                                        onDateSelected = { date = it },
                                    )
                                    DropdownField(
                                        label = "Payment Mode",
                                        value = mode,
                                        options = paymentModes,
                                        onSelect = { mode = it },
                                        modifier = Modifier.fillMaxWidth(),
                                    )
                                    OutlinedTextField(value = itemName, onValueChange = { itemName = it }, modifier = Modifier.fillMaxWidth(), label = { Text("Item Name") }, singleLine = true)
                                    DropdownField(
                                        label = "Item Type",
                                        value = itemType,
                                        options = itemTypes,
                                        onSelect = { itemType = it },
                                        modifier = Modifier.fillMaxWidth(),
                                    )
                                    OutlinedTextField(value = amount, onValueChange = { amount = it }, modifier = Modifier.fillMaxWidth(), label = { Text("Amount") }, singleLine = true)

                                    Button(
                                        onClick = {
                                            val amountValue = amount.toBigDecimalOrNull()
                                            if (itemName.isBlank() || amountValue == null || amountValue < BigDecimal.ZERO) {
                                                scope.launch { snackbar.showSnackbar("Enter valid manual expense details") }
                                                return@Button
                                            }
                                            loading = true
                                            scope.launch {
                                                repository.createPayment(
                                                    CreatePaymentRequest(
                                                        username = sessionManager.username(),
                                                        transactionDate = date,
                                                        paymentMode = mode,
                                                        itemName = itemName,
                                                        itemType = itemType,
                                                        amount = amountValue,
                                                    )
                                                ).onSuccess {
                                                    if (it.created) snackbar.showSnackbar("Expense saved")
                                                    else snackbar.showSnackbar("Failed to save expense")
                                                }.onFailure {
                                                    snackbar.showSnackbar("Failed to save expense: ${it.message}")
                                                }
                                                loading = false
                                            }
                                        },
                                        enabled = !loading,
                                        modifier = Modifier.fillMaxWidth(),
                                    ) {
                                        Text("Save Expense")
                                    }
                                }
                            }
                        } else {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(24.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.95f)),
                            ) {
                                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Text("PDF Bill Upload", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                                    Button(onClick = { pickPdfLauncher.launch("application/pdf") }, modifier = Modifier.fillMaxWidth()) {
                                        Text(if (selectedPdf == null) "Choose PDF" else "PDF selected")
                                    }

                                    Button(
                                        onClick = {
                                            val uri = selectedPdf
                                            if (uri == null) {
                                                scope.launch { snackbar.showSnackbar("Choose a PDF file first") }
                                                return@Button
                                            }

                                            loading = true
                                            scope.launch {
                                                val bytes = context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
                                                if (bytes == null || bytes.isEmpty()) {
                                                    snackbar.showSnackbar("Could not read selected file")
                                                    loading = false
                                                    return@launch
                                                }

                                                repository.uploadBill(
                                                    username = sessionManager.username(),
                                                    fileName = "upload.pdf",
                                                    bytes = bytes,
                                                ).onSuccess {
                                                    if (it.created) snackbar.showSnackbar("Bill processed and saved")
                                                    else snackbar.showSnackbar("Failed to process bill")
                                                }.onFailure {
                                                    snackbar.showSnackbar("Bill upload failed: ${it.message}")
                                                }

                                                loading = false
                                            }
                                        },
                                        enabled = !loading,
                                        modifier = Modifier.fillMaxWidth(),
                                    ) {
                                        if (loading) CircularProgressIndicator(modifier = Modifier.width(20.dp), strokeWidth = 2.dp)
                                        else Text("Process And Save Bill")
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UserDetailsScreen(
    repository: AppRepository,
    sessionManager: SessionManager,
    isDarkTheme: Boolean,
    onToggleTheme: () -> Unit,
    onBack: () -> Unit,
) {
    val scope = rememberCoroutineScope()
    val snackbar = remember { SnackbarHostState() }

    var firstName by remember { mutableStateOf("") }
    var lastName by remember { mutableStateOf("") }
    var username by remember { mutableStateOf(sessionManager.username()) }
    var monthlySalary by remember { mutableStateOf("0") }
    var weeklyBudget by remember { mutableStateOf("3500") }
    var currentPassword by remember { mutableStateOf("") }
    var newPassword by remember { mutableStateOf("") }
    var loading by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        repository.userDetails(username).onSuccess {
            firstName = it.firstName
            lastName = it.lastName
            username = it.username
            monthlySalary = it.salary.toPlainString()
            weeklyBudget = it.weeklyBudget.toPlainString()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.9f),
                    titleContentColor = MaterialTheme.colorScheme.onSurface,
                ),
                title = { Text("User Details") },
                navigationIcon = {
                    Text(
                        "Back",
                        modifier = Modifier
                            .padding(12.dp)
                            .clickable { onBack() },
                    )
                },
                actions = {
                    ThemeToggleAction(isDarkTheme = isDarkTheme, onToggleTheme = onToggleTheme)
                },
            )
        },
        snackbarHost = { SnackbarHost(snackbar) },
    ) { padding ->
        AppBackground {
            LazyColumn(modifier = Modifier.padding(padding)) {
                item {
                    CenteredFormContainer {
                        OutlinedTextField(value = firstName, onValueChange = { firstName = it }, modifier = Modifier.fillMaxWidth(), label = { Text("First Name") }, singleLine = true)
                        Spacer(Modifier.height(8.dp))
                        OutlinedTextField(value = lastName, onValueChange = { lastName = it }, modifier = Modifier.fillMaxWidth(), label = { Text("Last Name") }, singleLine = true)
                        Spacer(Modifier.height(8.dp))
                        OutlinedTextField(value = username, onValueChange = { username = it }, modifier = Modifier.fillMaxWidth(), label = { Text("Username") }, singleLine = true)
                        Spacer(Modifier.height(8.dp))
                        OutlinedTextField(value = monthlySalary, onValueChange = { monthlySalary = it }, modifier = Modifier.fillMaxWidth(), label = { Text("Monthly Salary") }, singleLine = true)
                        Spacer(Modifier.height(8.dp))
                        OutlinedTextField(value = weeklyBudget, onValueChange = { weeklyBudget = it }, modifier = Modifier.fillMaxWidth(), label = { Text("Budget per Week") }, singleLine = true)
                        Spacer(Modifier.height(8.dp))
                        PasswordField(value = currentPassword, onValueChange = { currentPassword = it }, label = "Current Password", modifier = Modifier.fillMaxWidth())
                        Spacer(Modifier.height(8.dp))
                        PasswordField(value = newPassword, onValueChange = { newPassword = it }, label = "New Password (optional)", modifier = Modifier.fillMaxWidth())

                        Spacer(Modifier.height(8.dp))
                        Button(
                            onClick = {
                                val salary = monthlySalary.toBigDecimalOrNull()
                                val budget = weeklyBudget.toBigDecimalOrNull()
                                if (firstName.isBlank() || lastName.isBlank() || username.isBlank() || currentPassword.isBlank() || salary == null || salary < BigDecimal.ZERO || budget == null || budget < BigDecimal.ZERO) {
                                    scope.launch { snackbar.showSnackbar("Fill all required fields correctly") }
                                    return@Button
                                }

                                loading = true
                                scope.launch {
                                    repository.updateUser(
                                        UpdateUserRequest(
                                            firstName = firstName.trim(),
                                            lastName = lastName.trim(),
                                            username = username.trim(),
                                            salary = salary,
                                            weeklyBudget = budget,
                                            currentPassword = currentPassword.trim(),
                                            newPassword = newPassword.takeIf { it.isNotBlank() }?.trim(),
                                        )
                                    ).onSuccess {
                                        if (it.updated) {
                                            sessionManager.saveSession(username.trim(), firstName.trim(), lastName.trim())
                                            snackbar.showSnackbar("Details updated")
                                        } else {
                                            snackbar.showSnackbar("Update failed")
                                        }
                                    }.onFailure {
                                        snackbar.showSnackbar("Update failed: ${it.message}")
                                    }
                                    loading = false
                                }
                            },
                            enabled = !loading,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            if (loading) CircularProgressIndicator(modifier = Modifier.width(20.dp), strokeWidth = 2.dp)
                            else Text("Save Details")
                        }
                    }
                }
            }
        }
    }
}
