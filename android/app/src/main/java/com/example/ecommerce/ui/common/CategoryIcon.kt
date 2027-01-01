package com.example.ecommerce.ui.common

import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.example.ecommerce.data.model.Category

@Composable
fun CategoryIcon(category: Category, color: Color, modifier: Modifier = Modifier) {
    AsyncImage(
        model = category.image,
        contentDescription = null,
        modifier = modifier.size(24.dp),
        // The icons are black lines, so they take the color of the theme
        colorFilter = ColorFilter.tint(color),
    )
}
