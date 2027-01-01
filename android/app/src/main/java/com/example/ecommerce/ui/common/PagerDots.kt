package com.example.ecommerce.ui.common

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

/** Shows which page is open. The dot of the open page is wider. */
@Composable
fun PagerDots(state: PagerState, modifier: Modifier = Modifier) {
    if (state.pageCount < 2) return
    Row(modifier, Arrangement.spacedBy(6.dp)) {
        repeat(state.pageCount) { page ->
            val selected = page == state.currentPage
            val color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
            Box(Modifier.size(if (selected) 20.dp else 6.dp, 6.dp).background(color, CircleShape))
        }
    }
}
