package com.mylife.app.feature.finance

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Analytics
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Divider
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mylife.app.feature.finance.data.model.CategoryBreakdownItemDto
import com.mylife.app.feature.finance.data.model.MonthlyFinanceItemDto
import com.mylife.app.feature.finance.data.model.FinanceTrendEntryDto
import java.text.NumberFormat
import java.time.Month
import java.util.Locale

private val FinanceGreen = Color(0xFF16865B)
private val FinanceRed = Color(0xFFD94F57)
private val FinanceBlue = Color(0xFF4778D0)
private val FinanceMuted = Color(0xFF9299A8)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FinanceAnalyticsScreen(
    viewModel: FinanceAnalyticsViewModel,
    onBackClick: () -> Unit
) {
    val state by viewModel.uiState.collectAsState()

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            Surface(color = MaterialTheme.colorScheme.background) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .windowInsetsPadding(WindowInsets.statusBars)
                        .height(60.dp)
                        .padding(start = 4.dp, end = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(1.dp)) {
                        Text(
                            "Financial analytics",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            "A clearer view of your money",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    FilledTonalIconButton(
                        onClick = viewModel::refresh,
                        enabled = !state.isLoading
                    ) {
                        if (state.isLoading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(19.dp),
                                strokeWidth = 2.dp
                            )
                        } else {
                            Icon(Icons.Rounded.Refresh, contentDescription = "Refresh analytics")
                        }
                    }
                }
            }
        }
    ) { padding ->
        when {
            state.isLoading && state.summary == null -> {
                AnalyticsLoading(
                    modifier = Modifier.fillMaxSize().padding(padding)
                )
            }

            state.error != null && state.summary == null -> {
                AnalyticsError(
                    message = state.error ?: "Unable to load analytics.",
                    onRetry = viewModel::refresh,
                    modifier = Modifier.fillMaxSize().padding(padding)
                )
            }

            else -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize().padding(padding),
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(
                        start = 16.dp,
                        end = 16.dp,
                        top = 8.dp,
                        bottom = 12.dp
                    ),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    if (state.error != null) {
                        item {
                            AnalyticsInlineError(
                                message = state.error.orEmpty(),
                                onRetry = viewModel::refresh
                            )
                        }
                    }

                    state.summary?.let { summary ->
                        item {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                        Text(
                                            "This month",
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            "Your income and spending at a glance",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = MaterialTheme.colorScheme.secondaryContainer
                                    ) {
                                        Text(
                                            "${summary.totalTransactions} records",
                                            modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    AnalyticsSummaryCard(
                                        title = "Income",
                                        amount = summary.income,
                                        color = FinanceGreen,
                                        icon = {
                                            Icon(
                                                Icons.Rounded.ArrowDownward,
                                                contentDescription = null,
                                                tint = FinanceGreen
                                            )
                                        },
                                        modifier = Modifier.weight(1f)
                                    )
                                    AnalyticsSummaryCard(
                                        title = "Expenses",
                                        amount = summary.expense,
                                        color = FinanceRed,
                                        icon = {
                                            Icon(
                                                Icons.Rounded.ArrowUpward,
                                                contentDescription = null,
                                                tint = FinanceRed
                                            )
                                        },
                                        modifier = Modifier.weight(1f)
                                    )
                                }

                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(24.dp),
                                    colors = CardDefaults.cardColors(
                                        containerColor = MaterialTheme.colorScheme.primaryContainer
                                    )
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth().padding(19.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                                            Text(
                                                "Net balance",
                                                style = MaterialTheme.typography.labelLarge,
                                                color = MaterialTheme.colorScheme.onPrimaryContainer
                                            )
                                            Text(
                                                formatAnalyticsMoney(summary.balance),
                                                style = MaterialTheme.typography.headlineMedium,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = MaterialTheme.colorScheme.onPrimaryContainer
                                            )
                                            Text(
                                                "${summary.incomeCount} income · ${summary.expenseCount} expenses",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.78f)
                                            )
                                        }
                                        Box(
                                            modifier = Modifier.size(48.dp)
                                                .background(
                                                    MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.09f),
                                                    CircleShape
                                                ),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                Icons.Rounded.TrendingUp,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                                modifier = Modifier.size(25.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    item {
                        AnalyticsSectionTitle(
                            title = "Monthly overview",
                            subtitle = "Track how your money moves across the year"
                        )
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(22.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                            )
                        ) {
                            Column(
                                Modifier.padding(horizontal = 15.dp, vertical = 13.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(Modifier.weight(1f)) {
                                        Text(
                                            "Yearly report",
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            "12-month comparison",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = MaterialTheme.colorScheme.surface
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            IconButton(
                                                onClick = { viewModel.selectYear(state.selectedYear - 1) },
                                                enabled = !state.isLoading
                                            ) { Text("‹", fontSize = 25.sp) }
                                            Text(
                                                state.selectedYear.toString(),
                                                fontWeight = FontWeight.Bold,
                                                style = MaterialTheme.typography.titleSmall
                                            )
                                            IconButton(
                                                onClick = { viewModel.selectYear(state.selectedYear + 1) },
                                                enabled = !state.isLoading
                                            ) { Text("›", fontSize = 25.sp) }
                                        }
                                    }
                                }

                                state.monthlyReport?.let { report ->
                                    MonthlyBarChart(months = report.months)
                                    Row(horizontalArrangement = Arrangement.spacedBy(18.dp)) {
                                        ChartLegend("Income", FinanceGreen)
                                        ChartLegend("Expense", FinanceRed)
                                    }
                                    report.totals?.let { totals ->
                                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f))
                                        AnalyticsValueRow("Total income", totals.income, FinanceGreen)
                                        AnalyticsValueRow("Total expenses", totals.expense, FinanceRed)
                                        AnalyticsValueRow("Net balance", totals.balance, MaterialTheme.colorScheme.onSurface)
                                    }
                                } ?: AnalyticsInlineLoading()
                            }
                        }
                    }

                    item {
                        AnalyticsSectionTitle(
                            title = "Expense categories",
                            subtitle = "See which areas account for your spending"
                        )
                        CategoryBreakdownCard(
                            categories = state.expenseBreakdown?.categories.orEmpty(),
                            total = state.expenseBreakdown?.total ?: 0.0,
                            emptyText = "No expense data for this period yet."
                        )
                    }

                    item {
                        AnalyticsSectionTitle(
                            title = "Income categories",
                            subtitle = "Understand where your income comes from"
                        )
                        CategoryBreakdownCard(
                            categories = state.incomeBreakdown?.categories.orEmpty(),
                            total = state.incomeBreakdown?.total ?: 0.0,
                            emptyText = "No income data for this period yet."
                        )
                    }

                    item {
                        AnalyticsSectionTitle(
                            title = "Daily trend",
                            subtitle = "Your transaction activity this month"
                        )
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(22.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                            )
                        ) {
                            Column(
                                Modifier.padding(15.dp),
                                verticalArrangement = Arrangement.spacedBy(13.dp)
                            ) {
                                Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                                    listOf(
                                        "All" to null,
                                        "Income" to "income",
                                        "Expense" to "expense"
                                    ).forEach { (label, value) ->
                                        FilterChip(
                                            selected = state.selectedTrendType == value,
                                            onClick = { viewModel.selectTrendType(value) },
                                            label = { Text(label) },
                                            enabled = !state.isLoading
                                        )
                                    }
                                }
                                state.trend?.let { trend ->
                                    if (trend.entries.isEmpty()) {
                                        AnalyticsEmptyText("No transactions recorded in this period.")
                                    } else {
                                        TrendChart(entries = trend.entries)
                                    }
                                } ?: AnalyticsInlineLoading()
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AnalyticsSummaryCard(
    title: String,
    amount: Double,
    color: Color,
    icon: @Composable () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(30.dp)
                        .background(color.copy(alpha = 0.12f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    icon()
                }
                Spacer(Modifier.width(8.dp))
                Text(
                    title,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.labelMedium
                )
            }
            Text(
                formatAnalyticsMoney(amount),
                color = color,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                softWrap = false
            )
        }
    }
}

@Composable
private fun AnalyticsSectionTitle(
    title: String,
    subtitle: String
) {
    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Text(
            title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )
        Text(
            subtitle,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun MonthlyBarChart(
    months: List<MonthlyFinanceItemDto>
) {
    val incomeColor = FinanceGreen
    val expenseColor = FinanceRed
    val maxValue = (months.maxOfOrNull {
        maxOf(it.income, it.expense)
    } ?: 0.0).coerceAtLeast(1.0)

    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(190.dp)
    ) {
        val count = 12
        val groupWidth = size.width / count
        val barWidth = (groupWidth * 0.27f).coerceAtLeast(3f)
        val chartHeight = size.height - 25.dp.toPx()

        drawLine(
            color = Color.Gray.copy(alpha = 0.20f),
            start = Offset(0f, chartHeight),
            end = Offset(size.width, chartHeight),
            strokeWidth = 1.dp.toPx()
        )

        for (index in 0 until count) {
            val month = months.firstOrNull { it.month == index + 1 }
            val income = month?.income ?: 0.0
            val expense = month?.expense ?: 0.0

            val centerX = groupWidth * index + groupWidth / 2f
            val incomeHeight = (income / maxValue * chartHeight).toFloat()
            val expenseHeight = (expense / maxValue * chartHeight).toFloat()

            drawRoundRect(
                color = incomeColor,
                topLeft = Offset(
                    centerX - barWidth - 2.dp.toPx(),
                    chartHeight - incomeHeight
                ),
                size = Size(barWidth, incomeHeight),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(4.dp.toPx())
            )

            drawRoundRect(
                color = expenseColor,
                topLeft = Offset(
                    centerX + 2.dp.toPx(),
                    chartHeight - expenseHeight
                ),
                size = Size(barWidth, expenseHeight),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(4.dp.toPx())
            )
        }
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        listOf("J", "F", "M", "A", "M", "J", "J", "A", "S", "O", "N", "D")
            .forEach {
                Text(
                    it,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
    }
}

@Composable
private fun CategoryBreakdownCard(
    categories: List<CategoryBreakdownItemDto>,
    total: Double,
    emptyText: String
) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        if (categories.isEmpty()) {
            AnalyticsEmptyText(
                emptyText,
                Modifier.padding(22.dp)
            )
        } else {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier.size(112.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CategoryDonutChart(categories)
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                "Total",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                formatCompactMoney(total),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Spacer(Modifier.width(16.dp))

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(9.dp)
                    ) {
                        categories.take(4).forEach { category ->
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Box(
                                    Modifier
                                        .size(9.dp)
                                        .background(
                                            parseFinanceColor(category.color),
                                            CircleShape
                                        )
                                )
                                Text(
                                    category.name,
                                    modifier = Modifier.weight(1f),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    style = MaterialTheme.typography.labelMedium
                                )
                                Text(
                                    "${category.percentage.toInt()}%",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                }

                Divider(color = MaterialTheme.colorScheme.outlineVariant)

                categories.forEach { category ->
                    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                category.name,
                                style = MaterialTheme.typography.bodyMedium
                            )
                            Text(
                                formatAnalyticsMoney(category.amount),
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                        }

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .background(
                                    MaterialTheme.colorScheme.surfaceVariant,
                                    CircleShape
                                )
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(
                                        (category.percentage / 100.0)
                                            .toFloat()
                                            .coerceIn(0f, 1f)
                                    )
                                    .height(6.dp)
                                    .background(
                                        parseFinanceColor(category.color),
                                        CircleShape
                                    )
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CategoryDonutChart(
    categories: List<CategoryBreakdownItemDto>
) {
    Canvas(Modifier.fillMaxSize()) {
        var startAngle = -90f

        categories.forEach { category ->
            val sweep = (category.percentage / 100.0 * 360.0)
                .toFloat()
                .coerceAtLeast(0f)

            drawArc(
                color = parseFinanceColor(category.color),
                startAngle = startAngle,
                sweepAngle = sweep,
                useCenter = false,
                topLeft = Offset(7.dp.toPx(), 7.dp.toPx()),
                size = Size(
                    size.width - 14.dp.toPx(),
                    size.height - 14.dp.toPx()
                ),
                style = Stroke(width = 13.dp.toPx())
            )
            startAngle += sweep
        }
    }
}

@Composable
private fun TrendChart(
    entries: List<FinanceTrendEntryDto>
) {
    val income = entries.filter { it.type == "income" }
    val expense = entries.filter { it.type == "expense" }

    val maxValue = (entries.maxOfOrNull { it.amount } ?: 0.0)
        .coerceAtLeast(1.0)

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            ChartLegend("Income", FinanceGreen)
            ChartLegend("Expense", FinanceRed)
        }

        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(155.dp)
        ) {
            val points = entries.size.coerceAtLeast(1)
            val step = size.width / points
            val barWidth = (step * 0.32f).coerceAtLeast(2f)
            val chartHeight = size.height - 5.dp.toPx()

            entries.forEachIndexed { index, entry ->
                val barHeight = (entry.amount / maxValue * chartHeight).toFloat()
                val color = if (entry.type == "income") {
                    FinanceGreen
                } else {
                    FinanceRed
                }

                val x = step * index + (step - barWidth) / 2f

                drawRoundRect(
                    color = color,
                    topLeft = Offset(x, chartHeight - barHeight),
                    size = Size(barWidth, barHeight),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(3.dp.toPx())
                )
            }
        }

        Text(
            "${income.size} income entries • ${expense.size} expense entries",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun ChartLegend(
    label: String,
    color: Color
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(
            Modifier
                .size(9.dp)
                .background(color, CircleShape)
        )
        Text(
            label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun AnalyticsValueRow(
    label: String,
    amount: Double,
    color: Color
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 5.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            label,
            style = MaterialTheme.typography.bodyMedium
        )
        Text(
            formatAnalyticsMoney(amount),
            color = color,
            fontWeight = FontWeight.SemiBold,
            style = MaterialTheme.typography.bodyMedium
        )
    }
}

@Composable
private fun AnalyticsEmptyText(
    text: String,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.fillMaxWidth(),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.bodyMedium
        )
    }
}

@Composable
private fun AnalyticsInlineLoading() {
    Box(
        Modifier
            .fillMaxWidth()
            .height(100.dp),
        contentAlignment = Alignment.Center
    ) {
        CircularProgressIndicator(
            modifier = Modifier.size(26.dp),
            strokeWidth = 2.dp
        )
    }
}

@Composable
private fun AnalyticsLoading(
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .verticalScroll(androidx.compose.foundation.rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(13.dp)
    ) {
        AnalyticsSkeletonBlock(Modifier.fillMaxWidth().height(22.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            AnalyticsSkeletonBlock(Modifier.weight(1f).height(92.dp))
            AnalyticsSkeletonBlock(Modifier.weight(1f).height(92.dp))
        }
        AnalyticsSkeletonBlock(Modifier.fillMaxWidth().height(112.dp))
        AnalyticsSkeletonBlock(Modifier.fillMaxWidth().height(250.dp))
        AnalyticsSkeletonBlock(Modifier.fillMaxWidth().height(170.dp))
        Row(
            modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            CircularProgressIndicator(Modifier.size(17.dp), strokeWidth = 2.dp)
            Spacer(Modifier.width(9.dp))
            Text(
                "Preparing your financial overview…",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun AnalyticsSkeletonBlock(modifier: Modifier = Modifier) {
    Box(
        modifier
            .background(
                MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.65f),
                RoundedCornerShape(21.dp)
            )
    )
}

@Composable
private fun AnalyticsError(
    message: String,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.padding(horizontal = 26.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier.size(78.dp)
                .background(MaterialTheme.colorScheme.errorContainer, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                Icons.Rounded.Analytics,
                contentDescription = null,
                modifier = Modifier.size(38.dp),
                tint = MaterialTheme.colorScheme.onErrorContainer
            )
        }
        Spacer(Modifier.height(17.dp))
        Text(
            "Analytics couldn't load",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold
        )
        Spacer(Modifier.height(7.dp))
        Text(
            message,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.bodyMedium,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center
        )
        Spacer(Modifier.height(20.dp))
        Button(
            onClick = onRetry,
            shape = RoundedCornerShape(15.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(Icons.Rounded.Refresh, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text("Try again")
        }
    }
}

@Composable
private fun AnalyticsInlineError(
    message: String,
    onRetry: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(17.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.errorContainer
        )
    ) {
        Column(
            Modifier.padding(horizontal = 14.dp, vertical = 11.dp),
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    Icons.Rounded.Analytics,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onErrorContainer
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    "Some analytics couldn't refresh",
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onErrorContainer
                )
                TextButton(onClick = onRetry) {
                    Text("Retry", color = MaterialTheme.colorScheme.onErrorContainer)
                }
            }
            Text(
                message,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onErrorContainer
            )
        }
    }
}

private fun formatAnalyticsMoney(value: Double): String {
    val formatter = NumberFormat.getCurrencyInstance(
        Locale.Builder()
            .setLanguage("en")
            .setRegion("IN")
            .build()
    )
    return formatter.format(value)
}

private fun formatCompactMoney(value: Double): String {
    return when {
        value >= 10_000_000 -> "₹${"%.1f".format(value / 10_000_000)}Cr"
        value >= 100_000 -> "₹${"%.1f".format(value / 100_000)}L"
        value >= 1_000 -> "₹${"%.1f".format(value / 1_000)}K"
        else -> "₹${value.toLong()}"
    }
}

private fun parseFinanceColor(hex: String): Color {
    return try {
        Color(android.graphics.Color.parseColor(hex))
    } catch (_: Exception) {
        FinanceBlue
    }
}
