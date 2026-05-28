package com.example.ledger.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.ledger.domain.model.Category

val iconMap: Map<String, ImageVector> = mapOf(
    "restaurant" to Icons.Filled.Restaurant,
    "directions_bus" to Icons.Filled.DirectionsBus,
    "shopping_bag" to Icons.Filled.ShoppingBag,
    "movie" to Icons.Filled.Movie,
    "home" to Icons.Filled.Home,
    "local_hospital" to Icons.Filled.LocalHospital,
    "school" to Icons.Filled.School,
    "payments" to Icons.Filled.Payments,
    "more_horiz" to Icons.Filled.MoreHoriz
)

@Composable
fun CategoryGrid(
    categories: List<Category>,
    selectedId: Long?,
    onSelect: (Category) -> Unit
) {
    LazyVerticalGrid(
        columns = GridCells.Fixed(3),
        contentPadding = PaddingValues(8.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        items(categories) { category ->
            val isSelected = category.id == selectedId
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .clickable { onSelect(category) }
                    .padding(8.dp)
            ) {
                Surface(
                    shape = MaterialTheme.shapes.medium,
                    color = if (isSelected) MaterialTheme.colorScheme.primaryContainer
                            else MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier.size(56.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = iconMap[category.icon] ?: Icons.Filled.MoreHoriz,
                            contentDescription = category.name,
                            tint = try { Color(android.graphics.Color.parseColor(category.color)) }
                                   catch (_: Exception) { MaterialTheme.colorScheme.primary },
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }
                Text(
                    text = category.name,
                    style = MaterialTheme.typography.labelSmall,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
        }
    }
}
