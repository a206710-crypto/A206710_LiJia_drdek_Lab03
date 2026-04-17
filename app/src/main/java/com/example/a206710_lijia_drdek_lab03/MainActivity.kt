package com.example.a206710_lijia_drdek_lab03

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.*
import androidx.compose.animation.core.spring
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.text.SimpleDateFormat
import java.util.*

// ==================== 颜色定义 ====================
val Primary = Color(0xFF2E7D32)      // 主色：绿色
val Secondary = Color(0xFFFFB300)    // 辅色：橙色
val Error = Color(0xFFD32F2F)        // 错误色：红色
val LightGreen = Color(0xFFE8F5E9)   // 浅绿色背景

val LightGray = Color(0xFFF6F3F3)

// ==================== 主题 ====================
private val LightColors = lightColorScheme(
    primary = Primary,
    secondary = Secondary,
    error = Error,
    surfaceVariant = LightGreen
)

@Composable
fun AppTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = LightColors,
        shapes = Shapes(medium = RoundedCornerShape(12.dp)),
        content = content
    )
}

// ==================== MainActivity ====================
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            AppTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    ShoppingListApp()
                }
            }
        }
    }
}

// ==================== 主界面 ====================
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShoppingListApp() {
    var itemName by remember { mutableStateOf("") }
    var items by remember { mutableStateOf(listOf<ShoppingItem>()) }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Eco Shopping List", fontSize = 22.sp, fontWeight = FontWeight.Bold) }

            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // 统计卡片
            StatsCard(items)

            // 输入卡片
            Card(
                modifier = Modifier.fillMaxWidth(),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                colors = CardDefaults.cardColors(
                    containerColor = LightGray
                )
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedTextField(
                        value = itemName,
                        onValueChange = { itemName = it },
                        label = { Text("Add item name") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = {
                                if (itemName.isNotBlank()) {
                                    items = items + ShoppingItem(name = itemName.trim())
                                    itemName = ""
                                }
                            },
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(containerColor = Primary)
                        ) {
                            Text("Add")
                        }
                        OutlinedButton(
                            onClick = { items = emptyList() },
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = Error)
                        ) {
                            Text("Clear")
                        }
                    }
                }
            }

            // 列表头部
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Your List", fontSize = 16.sp, fontWeight = FontWeight.Medium)
                if (items.isNotEmpty()) {
                    Text(
                        "${items.count { it.isPurchased }}/${items.size} done",
                        color = Primary
                    )
                }
            }

            // 列表
            if (items.isEmpty()) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(32.dp),
                    colors = CardDefaults.cardColors(containerColor = LightGreen.copy(alpha = 0.5f))
                ) {
                    Text(
                        "List is empty. Add items!",
                        modifier = Modifier
                            .padding(32.dp)
                            .align(Alignment.CenterHorizontally)
                    )
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    items(items) { item ->
                        ItemCard(
                            item = item,
                            onToggle = {
                                items = items.map {
                                    if (it.id == item.id) it.copy(isPurchased = !it.isPurchased)
                                    else it
                                }
                            },
                            onDelete = {
                                items = items.filter { it.id != item.id }
                            }
                        )
                    }
                }
            }
        }
    }
}

// ==================== 统计卡片 ====================
@Composable
fun StatsCard(items: List<ShoppingItem>) {
    val total = items.size
    val done = items.count { it.isPurchased }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = LightGreen)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            Stat("Total", total)
            Stat("Done", done)
            Stat("Undone", total - done)
        }
    }
}

@Composable
fun Stat(label: String, value: Int) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text("$value", fontSize = 24.sp, fontWeight = FontWeight.Bold)
        Text(label, fontSize = 12.sp)
    }
}

// ==================== 数据类 ====================
data class ShoppingItem(
    val id: Int = (System.currentTimeMillis() % 1000000).toInt(),
    val name: String,
    val isPurchased: Boolean = false,
    val addedTime: Long = System.currentTimeMillis()
)

// ==================== 商品卡片（带动画） ====================
@Composable
fun ItemCard(
    item: ShoppingItem,
    onToggle: () -> Unit,
    onDelete: () -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .animateContentSize(spring())
            .clickable { expanded = !expanded },
        colors = CardDefaults.cardColors(
            containerColor = if (item.isPurchased) LightGreen.copy(alpha = 0.5f)
            else MaterialTheme.colorScheme.surface
        )
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(
                        checked = item.isPurchased,
                        onCheckedChange = { onToggle() }
                    )
                    Text(
                        item.name,
                        modifier = Modifier.padding(start = 8.dp),
                        textDecoration = if (item.isPurchased) TextDecoration.LineThrough
                        else TextDecoration.None,
                        color = if (item.isPurchased) Color.Gray else Color.Black
                    )
                }
                Row {
                    IconButton(onClick = { expanded = !expanded }) {
                        Icon(
                            if (expanded) Icons.Filled.KeyboardArrowUp
                            else Icons.Filled.KeyboardArrowDown,
                            contentDescription = null
                        )
                    }
                    IconButton(onClick = onDelete) {
                        Icon(
                            Icons.Filled.Delete,
                            contentDescription = null,
                            tint = Error
                        )
                    }
                }
            }

            AnimatedVisibility(
                visible = expanded,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(LightGreen.copy(alpha = 0.2f))
                        .padding(16.dp)
                ) {
                    Text("Status: ${if (item.isPurchased) "Done" else "Pending"}")
                    Text("Added: ${SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(item.addedTime))}")
                }
            }
        }
    }
}