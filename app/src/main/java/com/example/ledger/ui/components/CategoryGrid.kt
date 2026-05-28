package com.example.ledger.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.ledger.domain.model.Category
import com.example.ledger.ui.theme.parseCategoryColor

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
        contentPadding = PaddingValues(12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(categories, key = { it.id }) { category ->
            val isSelected = category.id == selectedId
            val primaryColor = MaterialTheme.colorScheme.primary
            val catColor = remember(category.color, primaryColor) {
                parseCategoryColor(category.color, primaryColor)
            }

            val bgColor by animateColorAsState(
                targetValue = if (isSelected) MaterialTheme.colorScheme.primaryContainer
                              else MaterialTheme.colorScheme.surfaceVariant,
                animationSpec = tween(200)
            )
            val txtColor by animateColorAsState(
                targetValue = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer
                              else MaterialTheme.colorScheme.onSurfaceVariant,
                animationSpec = tween(200)
            )
            val iconScale by animateFloatAsState(
                targetValue = if (isSelected) 1.1f else 1f,
                animationSpec = spring(dampingRatio = 0.6f)
            )

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .clickable { onSelect(category) }
                    .padding(4.dp)
            ) {
                Surface(
                    shape = MaterialTheme.shapes.extraSmall,
                    color = bgColor,
                    modifier = Modifier
                        .size(56.dp)
                        .then(
                            if (isSelected) Modifier.border(
                                2.dp, MaterialTheme.colorScheme.primary,
                                MaterialTheme.shapes.extraSmall
                            ) else Modifier
                        )
                        .scale(iconScale)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = iconMap[category.icon] ?: Icons.Filled.MoreHoriz,
                            contentDescription = category.name,
                            tint = catColor,
                            modifier = Modifier.size(32.dp)
                        )
                    }
                }
                Text(
                    text = category.name,
                    style = MaterialTheme.typography.labelSmall,
                    color = txtColor,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(top = 6.dp)
                )
            }
        }
    }
}
