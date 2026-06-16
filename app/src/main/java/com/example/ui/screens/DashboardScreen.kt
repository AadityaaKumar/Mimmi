package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.*
import com.example.ui.theme.*
import com.example.ui.viewmodel.MomCareViewModel
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    viewModel: MomCareViewModel,
    onNavigateToSection: (String) -> Unit
) {
    val tasks by viewModel.tasks.collectAsState()
    val classes by viewModel.classrooms.collectAsState()
    val events by viewModel.schoolEvents.collectAsState()
    val shopping by viewModel.shoppingItems.collectAsState()
    val transactions by viewModel.transactions.collectAsState()
    val memories by viewModel.memories.collectAsState()

    // Filter today's items
    val pendingTasks = tasks.filter { !it.isCompleted }.take(3)
    val unfinishedShopping = shopping.filter { !it.isPurchased }.take(3)
    val upcomingEvents = events.take(2)

    // Calculate budget summary
    val totalIncome = transactions.filter { it.isIncome }.sumOf { it.amount }
    val totalExpense = transactions.filter { !it.isIncome }.sumOf { it.amount }
    val netBalance = totalIncome - totalExpense

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .testTag("dashboard_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Welcome Header
        item {
            WelcomeHeaderSection()
        }

        // Animated Weather & Inspiration Widget
        item {
            WeatherInspirationWidget()
        }

        // Quick Access Row
        item {
            Text(
                text = "Quick Companion Tools",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )
            Spacer(modifier = Modifier.height(8.dp))
            QuickShortcutsRow(onNavigateToSection)
        }

        // Today's Focus Overview (Tasks & Classes)
        item {
            Text(
                text = "Today's Agenda",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )
            Spacer(modifier = Modifier.height(8.dp))
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(2.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    if (pendingTasks.isEmpty()) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(vertical = 4.dp)
                        ) {
                            Icon(Icons.Default.DoneAll, contentDescription = null, tint = Color(0xFF4CAF50))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Hooray! No pending planner tasks.", style = MaterialTheme.typography.bodyMedium)
                        }
                    } else {
                        Text("Top 3 Planner Items:", fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.secondary, fontSize = 14.sp)
                        Spacer(modifier = Modifier.height(6.dp))
                        pendingTasks.forEach { task ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                RadioButton(
                                    selected = false,
                                    onClick = { viewModel.toggleTaskCompletion(task) },
                                    modifier = Modifier.size(24.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = task.title,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    style = MaterialTheme.typography.bodyMedium,
                                    modifier = Modifier.weight(1f)
                                )
                                val priorityColor = when (task.priority.uppercase()) {
                                    "HIGH" -> MaterialTheme.colorScheme.tertiary
                                    "MEDIUM" -> MaterialTheme.colorScheme.secondary
                                    else -> PastelBlue
                                }
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(priorityColor.copy(alpha = 0.15f))
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                ) {
                                    Text(task.priority, color = priorityColor, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
        }

        // Upcoming Events & Smart Shopping
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // School Schedule / Event Highlight
                Card(
                    modifier = Modifier
                        .weight(1f)
                        .height(130.dp),
                    colors = CardDefaults.cardColors(containerColor = IceBlueCard)
                ) {
                    Column(
                        modifier = Modifier
                            .padding(12.dp)
                            .fillMaxSize(),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.School, contentDescription = null, tint = PastelBlue)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("School Events", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = PastelBlue)
                        }
                        if (upcomingEvents.isEmpty()) {
                            Text("No upcoming school schedule.", fontSize = 11.sp)
                        } else {
                            val nextEvent = upcomingEvents.first()
                            Column {
                                Text(nextEvent.title, fontSize = 12.sp, maxLines = 1, fontWeight = FontWeight.SemiBold, overflow = TextOverflow.Ellipsis)
                                val sdf = SimpleDateFormat("MMM d, h:mm a", Locale.getDefault())
                                Text(sdf.format(Date(nextEvent.date)), fontSize = 10.sp, color = Color.Gray)
                            }
                        }
                        Text(
                            "View Calendar ›",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = PastelBlue,
                            modifier = Modifier.clickable { onNavigateToSection("teacher") }
                        )
                    }
                }

                // Balance Tracker Card
                Card(
                    modifier = Modifier
                        .weight(1f)
                        .height(130.dp),
                    colors = CardDefaults.cardColors(containerColor = WarmRoseCard)
                ) {
                    Column(
                        modifier = Modifier
                            .padding(12.dp)
                            .fillMaxSize(),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.AttachMoney, contentDescription = null, tint = PinkAccent)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Monthly Budget", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = PinkAccent)
                        }
                        Column {
                            Text("Net Balance", fontSize = 11.sp, color = Color.Gray)
                            Text(String.format("$%.2f", netBalance), fontWeight = FontWeight.Bold, fontSize = 16.sp, color = PinkAccent)
                        }
                        Text(
                            "Analyze Ledger ›",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = PinkAccent,
                            modifier = Modifier.clickable { onNavigateToSection("expenses") }
                        )
                    }
                }
            }
        }

        // Recent Memories Highlight
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Family Precious Memories",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "See Timeline",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.clickable { onNavigateToSection("vault") }
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            if (memories.isEmpty()) {
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                ) {
                    Text(
                        "No memories created yet. Create some from Aadityaa's screen!",
                        fontSize = 12.sp,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            } else {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(memories) { memory ->
                        MemoryQuickCard(memory)
                    }
                }
            }
        }

        // Aadityaa Birthday Countdown or Quote
        item {
            GiftQuoteBanner { onNavigateToSection("aadityaa") }
        }
    }
}

@Composable
fun WelcomeHeaderSection() {
    val currentHour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
    val greeting = when (currentHour) {
        in 0..11 -> "Good Morning, Mom!"
        in 12..16 -> "Good Afternoon, Mom!"
        else -> "Good Evening, Mom!"
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text(
                text = greeting,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = "Welcome to your premium daily companion.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
            )
        }
        Icon(
            imageVector = Icons.Default.Favorite,
            contentDescription = "Love from Aadityaa",
            tint = PinkAccent,
            modifier = Modifier
                .size(36.dp)
                .animateContentSize()
        )
    }
}

@Composable
fun WeatherInspirationWidget() {
    val quotes = listOf(
        "\"To the world, you may be just a teacher. But to our family and your students, you are a Hero.\"",
        "\"Teaching is the greatest act of optimism.\"",
        "\"A mother's love is the fuel that enables a normal human being to do the impossible.\"",
        "\"Your dedication illuminates classroom tables and lights up our home.\""
    )
    val randomQuote = remember { quotes.random() }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(
                Brush.horizontalGradient(
                    colors = listOf(
                        MaterialTheme.colorScheme.primary.copy(alpha = 0.15f),
                        MaterialTheme.colorScheme.secondary.copy(alpha = 0.1f)
                    )
                )
            )
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "Nice & Sunny • 74°F",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = randomQuote,
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.8f)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            // Floating cloud visual
            Icon(
                Icons.Default.CloudQueue,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(40.dp)
            )
        }
    }
}

@Composable
fun QuickShortcutsRow(onNavigateToSection: (String) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        ShortcutIconItem(Icons.Default.DateRange, "Planner", SoftLavenderCard, LavenderPrimary) { onNavigateToSection("planner") }
        ShortcutIconItem(Icons.Default.ShoppingCart, "Shopping", IceBlueCard, PastelBlue) { onNavigateToSection("shopping") }
        ShortcutIconItem(Icons.Default.School, "Teacher Tool", SoftCreamBg, LavenderPrimary) { onNavigateToSection("teacher") }
        ShortcutIconItem(Icons.Default.TrendingUp, "Finances", WarmRoseCard, PinkAccent) { onNavigateToSection("expenses") }
    }
}

@Composable
fun RowScope.ShortcutIconItem(
    icon: ImageVector,
    label: String,
    bgColor: Color,
    tintColor: Color,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .weight(1f)
            .clickable(onClick = onClick)
            .padding(4.dp)
    ) {
        Box(
            modifier = Modifier
                .size(54.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(bgColor),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = label, tint = tintColor, modifier = Modifier.size(24.dp))
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = label,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground
        )
    }
}

@Composable
fun MemoryQuickCard(memory: FamilyMemory) {
    val dateStr = SimpleDateFormat("MMM d, yyyy", Locale.getDefault()).format(Date(memory.date))
    Card(
        modifier = Modifier
            .width(160.dp)
            .padding(end = 4.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = memory.category,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                if (memory.isFavorite) {
                    Icon(
                        Icons.Default.Favorite,
                        contentDescription = "Favorite",
                        tint = PinkAccent,
                        modifier = Modifier.size(10.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = memory.caption,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = memory.desc,
                fontSize = 10.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = dateStr,
                fontSize = 8.sp,
                color = Color.Gray
            )
        }
    }
}

@Composable
fun GiftQuoteBanner(onClick: () -> Unit) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                Icons.Default.CardGiftcard,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(28.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    "You have a Birthday message!",
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    "Click to see a message from Aadityaa ❤️",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.8f)
                )
            }
            Icon(
                Icons.Default.ChevronRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary
            )
        }
    }
}
