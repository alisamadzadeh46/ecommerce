package com.example.ecommerce.ui.account

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.ecommerce.R
import com.example.ecommerce.data.model.Comment
import com.example.ecommerce.data.repository.AccountRepository
import com.example.ecommerce.ui.common.AppCard
import com.example.ecommerce.ui.common.AppScaffold
import com.example.ecommerce.ui.common.LoadContent
import com.example.ecommerce.ui.common.LoadViewModel
import com.example.ecommerce.ui.common.MessageBox
import com.example.ecommerce.ui.common.PageList
import com.example.ecommerce.ui.common.Stars
import com.example.ecommerce.ui.common.Tag
import com.example.ecommerce.ui.common.toDisplayDate
import org.koin.androidx.compose.koinViewModel

class MyCommentsViewModel(private val repository: AccountRepository) : LoadViewModel<List<Comment>>() {

    init {
        load()
    }

    override suspend fun fetch(): Result<List<Comment>> = repository.comments()
}

@Composable
fun MyCommentsScreen(onBack: () -> Unit, onProduct: (Int) -> Unit, viewModel: MyCommentsViewModel = koinViewModel()) {
    AppScaffold(stringResource(R.string.my_comments), onBack = onBack, viewModel = viewModel) { padding ->
        LoadContent(viewModel, Modifier.padding(padding)) { comments ->
            if (comments.isEmpty()) {
                MessageBox(stringResource(R.string.my_comments_empty), R.drawable.ic_comment)
            } else {
                PageList {
                    items(comments, key = { it.id }) { MyCommentCard(it, onClick = { onProduct(it.product) }) }
                }
            }
        }
    }
}

@Composable
private fun MyCommentCard(comment: Comment, onClick: () -> Unit) {
    AppCard(onClick = onClick, spacing = 8.dp) {
        Text(comment.productTitle, style = MaterialTheme.typography.titleSmall)
        Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween, Alignment.CenterVertically) {
            Stars(comment.score)
            Text(
                comment.date.toDisplayDate(),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.labelMedium,
            )
        }
        Text(comment.text, style = MaterialTheme.typography.bodyMedium)
        if (!comment.approved) Tag(stringResource(R.string.waiting_approval))
    }
}
