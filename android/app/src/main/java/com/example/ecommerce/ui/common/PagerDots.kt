package com.example.ecommerce.ui.common

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Composable
fun PagerDots(state: PagerState, modifier: Modifier = Modifier) {
    if (state.pageCount < 2) return
    Row(
        // Dark background, because the photos under the dots are light or dark
        modifier.background(Color.Black.copy(alpha = 0.45f), CircleShape).padding(6.dp),
        Arrangement.spacedBy(6.dp),
    ) {
        repeat(state.pageCount) { page ->
            val alpha = if (page == state.currentPage) 1f else 0.45f
            Box(Modifier.size(7.dp).background(Color.White.copy(alpha = alpha), CircleShape))
        }
    }
}
