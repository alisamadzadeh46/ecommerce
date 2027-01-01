package com.example.ecommerce.ui.account

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.HorizontalDivider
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
import com.example.ecommerce.ui.common.AppScaffold
import com.example.ecommerce.ui.common.LoadContent
import com.example.ecommerce.ui.common.LoadViewModel
import com.example.ecommerce.ui.common.MessageBox
import com.example.ecommerce.ui.common.Stars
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
                LazyColumn(Modifier.fillMaxSize()) {
                    items(comments, key = { it.id }) { comment ->
                        MyCommentRow(comment, Modifier.clickable { onProduct(comment.product) })
                        HorizontalDivider()
                    }
                }
            }
        }
    }
}

@Composable
private fun MyCommentRow(comment: Comment, modifier: Modifier = Modifier) {
    Column(modifier.fillMaxWidth().padding(16.dp), Arrangement.spacedBy(8.dp)) {
        Text(comment.productTitle, style = MaterialTheme.typography.titleSmall)
        Stars(comment.score)
        Text(comment.text, style = MaterialTheme.typography.bodyMedium)
        Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween, Alignment.CenterVertically) {
            Text(
                comment.date.toDisplayDate(),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            if (!comment.approved) {
                Text(
                    stringResource(R.string.waiting_approval),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
        }
    }
}
