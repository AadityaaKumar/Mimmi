package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.SavingsGoal
import com.example.data.model.Transaction
import com.example.ui.theme.*
import com.example.ui.viewmodel.MomCareViewModel
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun FinanceScreen(viewModel: MomCareViewModel) {
    val transactions by viewModel.transactions.collectAsState()
    val savingsGoals by viewModel.savingsGoals.collectAsState()

    var selectedTab by remember { mutableIntStateOf(0) } // 0 = Cashbook, 1 = Analysis, 2 = Savings
    var showAddTxDialog by remember { mutableStateOf(false) }
    var showAddGoalDialog by remember { mutableStateOf(false) }

    // Computations
    val totalIncome = transactions.filter { it.isIncome }.sumOf { it.amount }
    val totalExpense = transactions.filter { !it.isIncome }.sumOf { it.amount }
    val balance = totalIncome - totalExpense

    Scaffold(
        floatingActionButton = {
            when (selectedTab) {
                2 -> {
                    FloatingActionButton(
                        onClick = { showAddGoalDialog = true },
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = Color.White
                    ) {
                        Icon(Icons.Default.TrendingUp, contentDescription = "Add Goal")
                    }
                }
                else -> {
                    FloatingActionButton(
                        onClick = { showAddTxDialog = true },
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = Color.White,
                        modifier = Modifier.testTag("add_finance_fab")
                    ) {
                        Icon(Icons.Default.Add, contentDescription = "Add Transaction")
                    }
                }
            }
        },
        modifier = Modifier.fillMaxSize().testTag("finance_screen"),
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .padding(horizontal = 16.dp, vertical = 8.dp)
        ) {
            // Header
            Text(
                text = "Household Expenses",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = "Elegant overview of ledger accounts and savings goals.",
                style = MaterialTheme.typography.bodyMedium,
                color = Color.Gray
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Sub tabs
            TabRow(selectedTabIndex = selectedTab, containerColor = Color.Transparent, divider = {}) {
                Tab(selected = selectedTab == 0, onClick = { selectedTab = 0 }) {
                    Text("Cashbook", modifier = Modifier.padding(vertical = 12.dp), fontWeight = FontWeight.Bold)
                }
                Tab(selected = selectedTab == 1, onClick = { selectedTab = 1 }) {
                    Text("📈 Analysis", modifier = Modifier.padding(vertical = 12.dp), fontWeight = FontWeight.Bold)
                }
                Tab(selected = selectedTab == 2, onClick = { selectedTab = 2 }) {
                    Text("💎 Savings", modifier = Modifier.padding(vertical = 12.dp), fontWeight = FontWeight.Bold)
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            when (selectedTab) {
                1 -> {
                    AnalysisSection(transactions = transactions, totalIncome = totalIncome, totalExpense = totalExpense)
                }
                2 -> {
                    SavingsSection(viewModel = viewModel, savingsGoals = savingsGoals)
                }
                else -> {
                    CashbookSection(
                        transactions = transactions,
                        totalIncome = totalIncome,
                        totalExpense = totalExpense,
                        balance = balance,
                        onDeleteTx = { viewModel.deleteTransaction(it) }
                    )
                }
            }
        }
    }

    // Modal adding transaction
    if (showAddTxDialog) {
        var txTitle by remember { mutableStateOf("") }
        var txAmount by remember { mutableStateOf("") }
        var isIncome by remember { mutableStateOf(false) }
        var category by remember { mutableStateOf("Groceries") }
        var description by remember { mutableStateOf("") }

        val expenseCategories = listOf("Groceries", "Teaching Supplies", "Utilities", "Leisure", "Others")
        val incomeCategories = listOf("Salary", "Private Tuition", "Other Income")

        AlertDialog(
            onDismissRequest = { showAddTxDialog = false },
            title = { Text("Log Financial Ledger Entry", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = { isIncome = false; category = "Groceries" },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (!isIncome) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                                contentColor = if (!isIncome) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                            ),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Expense")
                        }
                        Button(
                            onClick = { isIncome = true; category = "Salary" },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isIncome) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                                contentColor = if (isIncome) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                            ),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Income")
                        }
                    }

                    OutlinedTextField(
                        value = txTitle,
                        onValueChange = { txTitle = it },
                        label = { Text("Description") },
                        placeholder = { Text("e.g. Science books purchase") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("add_tx_desc_input")
                    )

                    OutlinedTextField(
                        value = txAmount,
                        onValueChange = { txAmount = it },
                        label = { Text("Amount ($)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("add_tx_amount_input")
                    )

                    Column {
                        Text("Ledger Category", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(4.dp))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            val activeCats = if (isIncome) incomeCategories else expenseCategories
                            activeCats.forEach { cat ->
                                FilterChip(
                                    selected = category == cat,
                                    onClick = { category = cat },
                                    label = { Text(cat) }
                                )
                            }
                        }
                    }

                    OutlinedTextField(
                        value = description,
                        onValueChange = { description = it },
                        label = { Text("Additional Notes (Optional)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val parsedAmount = txAmount.toDoubleOrNull()
                        if (txTitle.isNotBlank() && parsedAmount != null) {
                            viewModel.addTransaction(
                                title = txTitle,
                                amount = parsedAmount,
                                isIncome = isIncome,
                                category = category,
                                notes = description
                            )
                            showAddTxDialog = false
                        }
                    },
                    modifier = Modifier.testTag("submit_tx_button")
                ) {
                    Text("Save Entry")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddTxDialog = false }) {
                    Text("Discard")
                }
            }
        )
    }

    // Modal adding savings goal
    if (showAddGoalDialog) {
        var goalName by remember { mutableStateOf("") }
        var targetAmt by remember { mutableStateOf("") }
        var currentAmt by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { showAddGoalDialog = false },
            title = { Text("Activate New Savings Target", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = goalName,
                        onValueChange = { goalName = it },
                        label = { Text("Goal/Target Name") },
                        placeholder = { Text("e.g. Family Summer Outing") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = targetAmt,
                        onValueChange = { targetAmt = it },
                        label = { Text("Target Amount Goal ($)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = currentAmt,
                        onValueChange = { currentAmt = it },
                        label = { Text("Initial Saved Amount ($)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    val parsedTarget = targetAmt.toDoubleOrNull()
                    val parsedCurrent = currentAmt.toDoubleOrNull() ?: 0.0
                    if (goalName.isNotBlank() && parsedTarget != null) {
                        viewModel.addSavingsGoal(
                            name = goalName,
                            targetAmount = parsedTarget,
                            currentAmount = parsedCurrent,
                            dueDate = System.currentTimeMillis() + 90L * 86400000L
                        )
                        showAddGoalDialog = false
                    }
                }) {
                    Text("Activate")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddGoalDialog = false }) {
                    Text("Discard")
                }
            }
        )
    }
}

@Composable
fun CashbookSection(
    transactions: List<Transaction>,
    totalIncome: Double,
    totalExpense: Double,
    balance: Double,
    onDeleteTx: (Transaction) -> Unit
) {
    Column {
        // Summary Card
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("CASHBOOK BALANCE", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.secondary)
                Text(
                    text = String.format("$%.2f", balance),
                    style = MaterialTheme.typography.headlineLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color = if (balance >= 0) MaterialTheme.colorScheme.primary else Color(0xFFEF5350)
                )

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text("Total Income", fontSize = 11.sp, color = Color.Gray)
                        Text(String.format("$%.2f", totalIncome), fontWeight = FontWeight.Bold, color = Color(0xFF4CAF50))
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text("Total Spending", fontSize = 11.sp, color = Color.Gray)
                        Text(String.format("$%.2f", totalExpense), fontWeight = FontWeight.Bold, color = PinkAccent)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        Text("Ledger History", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)

        Spacer(modifier = Modifier.height(8.dp))

        if (transactions.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 40.dp),
                contentAlignment = Alignment.Center
            ) {
                Text("No cashbook transactions yet.", color = Color.Gray)
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.weight(1f)
            ) {
                items(transactions) { tx ->
                    val sdf = SimpleDateFormat("MMM d, yyyy", Locale.getDefault()).format(Date(tx.date))
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(1.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(
                                        if (tx.isIncome) Color(0xFFE8F5E9) else Color(0xFFFFEBEE)
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = if (tx.isIncome) Icons.Default.ArrowUpward else Icons.Default.ArrowDownward,
                                    contentDescription = null,
                                    tint = if (tx.isIncome) Color(0xFF4CAF50) else Color(0xFFE51C23),
                                    modifier = Modifier.size(16.dp)
                                )
                            }

                            Spacer(modifier = Modifier.width(12.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Text(tx.title, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                Text("${tx.category} • $sdf", fontSize = 10.sp, color = Color.Gray)
                            }

                            Spacer(modifier = Modifier.width(6.dp))

                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = String.format("${if (tx.isIncome) "+" else "-"}$%.2f", tx.amount),
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    color = if (tx.isIncome) Color(0xFF4CAF50) else PinkAccent
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Icon(
                                    imageVector = Icons.Default.Delete,
                                    contentDescription = "Remove",
                                    tint = Color.LightGray,
                                    modifier = Modifier
                                        .size(16.dp)
                                        .clickable { onDeleteTx(tx) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AnalysisSection(transactions: List<Transaction>, totalIncome: Double, totalExpense: Double) {
    val expenseTxs = transactions.filter { !it.isIncome }
    val aggregated = expenseTxs.groupBy { it.category }
        .mapValues { key -> key.value.sumOf { it.amount } }

    val sortedCategories = aggregated.toList().sortedByDescending { it.second }

    // Hardcoded pastel palette for Canvas Pie Drawing
    val colorPalette = listOf(
        PinkAccent,
        PastelBlue,
        LavenderPrimary,
        Color(0xFFFFB74D),
        Color(0xFF81C784),
        Color(0xFF4DB6AC)
    )

    Column(modifier = Modifier.fillMaxSize()) {
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("DYNAMIC CATEGORY SPENDING PIE", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleSmall)
                Spacer(modifier = Modifier.height(16.dp))

                if (expenseTxs.isEmpty()) {
                    Box(modifier = Modifier.height(150.dp), contentAlignment = Alignment.Center) {
                        Text("No expenses logged to review.", color = Color.Gray)
                    }
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceAround
                    ) {
                        // Drawing Pie Canvas (Zero library needed, extremely strong & lightweight!)
                        Canvas(modifier = Modifier.size(130.dp)) {
                            var currentStartAngle = -90f
                            val totalVal = aggregated.values.sum()

                            sortedCategories.forEachIndexed { index, pair ->
                                val sweep = ((pair.second / totalVal) * 360f).toFloat()
                                val color = colorPalette[index % colorPalette.size]
                                drawArc(
                                    color = color,
                                    startAngle = currentStartAngle,
                                    sweepAngle = sweep,
                                    useCenter = true,
                                    size = Size(size.width, size.height)
                                )
                                currentStartAngle += sweep
                            }
                        }

                        // Legends Block
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            sortedCategories.take(4).forEachIndexed { idx, pair ->
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(10.dp)
                                            .clip(RoundedCornerShape(2.dp))
                                            .background(colorPalette[idx % colorPalette.size])
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("${pair.first}: $${pair.second.toInt()}", fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                                }
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text("Distribution Rank", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(8.dp))

        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(sortedCategories) { item ->
                val ratio = if (totalExpense > 0) item.second / totalExpense else 0.0
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(item.first, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            Text(String.format("$%.2f (%.1f%%)", item.second, ratio * 100), fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        LinearProgressIndicator(
                            progress = ratio.toFloat(),
                            modifier = Modifier.fillMaxWidth(),
                            color = MaterialTheme.colorScheme.primary,
                            trackColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun SavingsSection(viewModel: MomCareViewModel, savingsGoals: List<SavingsGoal>) {
    var showDepositDialog by remember { mutableStateOf<SavingsGoal?>(null) }

    Column(modifier = Modifier.fillMaxSize()) {
        if (savingsGoals.isEmpty()) {
            Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                Text("No active savings targets. Create one by tapping '+'", color = Color.Gray)
            }
        } else {
            LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                items(savingsGoals) { goal ->
                    val ratio = if (goal.targetAmount > 0) goal.currentAmount / goal.targetAmount else 0.0
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.Stars, contentDescription = null, tint = PinkAccent)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(goal.name, fontWeight = FontWeight.ExtraBold, fontSize = 15.sp)
                                }
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(PinkAccent.copy(alpha = 0.12f))
                                        .clickable { showDepositDialog = goal }
                                        .padding(horizontal = 10.dp, vertical = 6.dp)
                                ) {
                                    Text("+ Top-up", color = PinkAccent, fontSize = 11.sp, fontWeight = FontWeight.ExtraBold)
                                }
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = String.format("Saved $%.1f of $%.1f", goal.currentAmount, goal.targetAmount),
                                    fontSize = 12.sp,
                                    color = Color.Gray
                                )
                                Text(
                                    text = String.format("%.1f%%", ratio * 100),
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }

                            Spacer(modifier = Modifier.height(6.dp))

                            LinearProgressIndicator(
                                progress = ratio.toFloat(),
                                color = PinkAccent,
                                trackColor = PinkAccent.copy(alpha = 0.12f),
                                modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp))
                            )

                            Spacer(modifier = Modifier.height(8.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.AccessTime, contentDescription = null, tint = Color.LightGray, modifier = Modifier.size(12.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Deadline upcoming • Keep going Mom!", fontSize = 10.sp, color = Color.Gray)
                            }
                        }
                    }
                }
            }
        }
    }

    if (showDepositDialog != null) {
        val targetGoal = showDepositDialog!!
        var depositAmount by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { showDepositDialog = null },
            title = { Text("Top-up Savings [${targetGoal.name}]", fontWeight = FontWeight.Bold, fontSize = 16.sp) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Enter amount to add to this goal. Mom is doing great!", fontSize = 12.sp, color = Color.Gray)
                    OutlinedTextField(
                        value = depositAmount,
                        onValueChange = { depositAmount = it },
                        label = { Text("Top-up Amount ($)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    val doubleAmt = depositAmount.toDoubleOrNull()
                    if (doubleAmt != null && doubleAmt > 0) {
                        viewModel.depositToSavingsGoal(targetGoal, doubleAmt)
                        showDepositDialog = null
                    }
                }) {
                    Text("Deposit")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDepositDialog = null }) {
                    Text("Discard")
                }
            }
        )
    }
}
