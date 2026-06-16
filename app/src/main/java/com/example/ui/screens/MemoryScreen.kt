package com.example.ui.screens

import androidx.compose.animation.*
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.FamilyMemory
import com.example.ui.theme.*
import com.example.ui.viewmodel.MomCareViewModel
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MemoryScreen(viewModel: MomCareViewModel) {
    val memories by viewModel.memories.collectAsState()

    var showAddMemoryDialog by remember { mutableStateOf(false) }
    var selectedTab by remember { mutableIntStateOf(0) } // 0 = Timeline, 1 = Favorites, 2 = Anniversaries

    val filteredMemories = when (selectedTab) {
        1 -> memories.filter { it.isFavorite }
        else -> memories
    }

    Scaffold(
        floatingActionButton = {
            if (selectedTab != 2) {
                FloatingActionButton(
                    onClick = { showAddMemoryDialog = true },
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = Color.White,
                    modifier = Modifier.testTag("add_memory_fab")
                ) {
                    Icon(Icons.Default.AddPhotoAlternate, contentDescription = "Add Memory")
                }
            }
        },
        modifier = Modifier.fillMaxSize().testTag("memory_screen"),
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
                text = "Family Precious Vault",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = "Warm moments and special occasions from home.",
                style = MaterialTheme.typography.bodyMedium,
                color = Color.Gray
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Tab bar
            TabRow(
                selectedTabIndex = selectedTab,
                containerColor = Color.Transparent,
                divider = {}
            ) {
                Tab(selected = selectedTab == 0, onClick = { selectedTab = 0 }) {
                    Text("Timeline", modifier = Modifier.padding(vertical = 12.dp), fontWeight = FontWeight.Bold)
                }
                Tab(selected = selectedTab == 1, onClick = { selectedTab = 1 }) {
                    Text("❤️ Favorites", modifier = Modifier.padding(vertical = 12.dp), fontWeight = FontWeight.Bold)
                }
                Tab(selected = selectedTab == 2, onClick = { selectedTab = 2 }) {
                    Text("🎉 Milestones", modifier = Modifier.padding(vertical = 12.dp), fontWeight = FontWeight.Bold)
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            when (selectedTab) {
                2 -> {
                    // Predefined core family dates
                    MilestonesSection()
                }
                else -> {
                    if (filteredMemories.isEmpty()) {
                        Box(
                            modifier = Modifier.weight(1f).fillMaxWidth(),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(
                                    Icons.Default.FavoriteBorder,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.5f),
                                    modifier = Modifier.size(64.dp)
                                )
                                Spacer(modifier = Modifier.height(12.dp))
                                Text(
                                    text = "Your album is waiting!",
                                    style = MaterialTheme.typography.bodyLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
                                )
                                Text(
                                    text = "Tap the bottom-right image button to record a new Sunday story.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.Gray
                                )
                            }
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(filteredMemories, key = { it.id }) { memory ->
                                MemoryItemCard(
                                    memory = memory,
                                    onToggleFav = { viewModel.toggleMemoryFavorite(memory) },
                                    onDelete = { viewModel.deleteMemory(memory) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // Modal dialogue
    if (showAddMemoryDialog) {
        var caption by remember { mutableStateOf("") }
        var description by remember { mutableStateOf("") }
        var category by remember { mutableStateOf("General") }
        var isFavorite by remember { mutableStateOf(false) }

        AlertDialog(
            onDismissRequest = { showAddMemoryDialog = false },
            title = { Text("Log Family Memory", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = caption,
                        onValueChange = { caption = it },
                        label = { Text("What happened?") },
                        placeholder = { Text("e.g. Baking peach pies with Mom") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("add_memory_caption_input")
                    )

                    OutlinedTextField(
                        value = description,
                        onValueChange = { description = it },
                        label = { Text("Tell the story") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Column {
                        Text("Moments Tag", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(4.dp))
                        listOf("General", "Trip", "Birthday", "School", "Anniversary").forEach { cat ->
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { category = cat }
                            ) {
                                RadioButton(selected = category == cat, onClick = { category = cat })
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(cat, fontSize = 14.sp)
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(checked = isFavorite, onCheckedChange = { isFavorite = it })
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Add to Favorite Memories collection", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (caption.isNotBlank()) {
                            viewModel.addMemory(caption, description, category, isFavorite)
                            showAddMemoryDialog = false
                        }
                    },
                    modifier = Modifier.testTag("submit_memory_button")
                ) {
                    Text("Pin Memory")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddMemoryDialog = false }) {
                    Text("Discard")
                }
            }
        )
    }
}

@Composable
fun MemoryItemCard(
    memory: FamilyMemory,
    onToggleFav: () -> Unit,
    onDelete: () -> Unit
) {
    val dateStr = SimpleDateFormat("MMMM dd, yyyy", Locale.getDefault()).format(Date(memory.date))

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(2.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("memory_item_${memory.id}")
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Category Chip
                val badgeColor = when (memory.category.lowercase()) {
                    "birthday" -> PinkAccent
                    "trip" -> PastelBlue
                    "anniversary" -> LavenderPrimary
                    else -> Color.DarkGray
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(badgeColor.copy(alpha = 0.12f))
                        .padding(horizontal = 8.dp, vertical = 2.dp)
                ) {
                    Text(memory.category.uppercase(), color = badgeColor, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onToggleFav) {
                        Icon(
                            imageVector = if (memory.isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                            contentDescription = "Fav",
                            tint = if (memory.isFavorite) PinkAccent else Color.LightGray
                        )
                    }
                    IconButton(onClick = onDelete) {
                        Icon(
                            imageVector = Icons.Default.DeleteOutline,
                            contentDescription = "Delete",
                            tint = Color.LightGray
                        )
                    }
                }
            }

            // Beautiful Polaroid-feeling Box
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(115.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                MaterialTheme.colorScheme.primary.copy(alpha = 0.08f),
                                MaterialTheme.colorScheme.secondary.copy(alpha = 0.15f)
                            )
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Default.PhotoLibrary, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(32.dp))
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("Precious Snapshot Box", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = memory.caption,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 17.sp,
                color = MaterialTheme.colorScheme.onSurface
            )

            if (memory.desc.isNotBlank()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = memory.desc,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f),
                    maxLines = 4,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Divider(color = Color.LightGray.copy(alpha = 0.3f))

            Spacer(modifier = Modifier.height(6.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.CalendarToday, contentDescription = null, tint = Color.LightGray, modifier = Modifier.size(12.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(text = "Logged by Aadityaa on $dateStr", fontSize = 10.sp, color = Color.Gray, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun MilestonesSection() {
    val milestones = listOf(
        MilestoneItem("Mom's Sweet 42nd Birthday", "June 25", "A warm family get-gathering with peach pies and homemade gifts.", BirthdayType.MOM),
        MilestoneItem("Parent Teacher Association Seminar", "June 18", "Main auditorium discussion about student results.", BirthdayType.SCHOOL),
        MilestoneItem("Mom & Dad's Anniversary", "December 14", "Celebrating lifelong guidance and friendship.", BirthdayType.FAMILY),
        MilestoneItem("Aadityaa's Graduation Anniversary", "May 22", "The day Aadityaa walked the stage and saw Mom's proud smile.", BirthdayType.FAMILY)
    )

    LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        items(milestones) { item ->
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(12.dp)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(
                                when (item.type) {
                                    BirthdayType.MOM -> WarmRoseCard
                                    BirthdayType.SCHOOL -> IceBlueCard
                                    else -> SoftLavenderCard
                                }
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = when (item.type) {
                                BirthdayType.MOM -> Icons.Default.Cake
                                BirthdayType.SCHOOL -> Icons.Default.School
                                else -> Icons.Default.Favorite
                            },
                            contentDescription = null,
                            tint = when (item.type) {
                                BirthdayType.MOM -> PinkAccent
                                BirthdayType.SCHOOL -> PastelBlue
                                else -> LavenderPrimary
                            }
                        )
                    }

                    Spacer(modifier = Modifier.width(14.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(item.title, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Text(item.desc, fontSize = 11.sp, color = Color.Gray)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("📅 Date: ${item.date}", fontSize = 10.sp, color = MaterialTheme.colorScheme.secondary, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

data class MilestoneItem(val title: String, val date: String, val desc: String, val type: BirthdayType)
enum class BirthdayType { MOM, SCHOOL, FAMILY }
