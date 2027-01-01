package com.example.ecommerce.ui.product

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.toRoute
import com.example.ecommerce.R
import com.example.ecommerce.data.repository.CatalogRepository
import com.example.ecommerce.ui.common.AppIconButton
import com.example.ecommerce.ui.common.AppScaffold
import com.example.ecommerce.ui.common.BusyButton
import com.example.ecommerce.ui.common.FormContent
import com.example.ecommerce.ui.common.FormError
import com.example.ecommerce.ui.common.FormField
import com.example.ecommerce.ui.common.FormViewModel
import com.example.ecommerce.ui.common.MessageBox
import com.example.ecommerce.ui.common.SectionTitle
import com.example.ecommerce.ui.common.formWidth
import com.example.ecommerce.ui.navigation.CommentRoute
import com.example.ecommerce.ui.theme.StarColor
import org.koin.androidx.compose.koinViewModel

data class CommentForm(val text: String = "", val score: Int = 0) {
    val isComplete: Boolean get() = text.isNotBlank() && score > 0
}

class CommentViewModel(
    savedStateHandle: SavedStateHandle,
    private val repository: CatalogRepository,
) : FormViewModel<CommentForm>() {

    private val productId = savedStateHandle.toRoute<CommentRoute>().productId

    init {
        load()
    }

    override suspend fun fetch(): Result<CommentForm> = Result.success(CommentForm())

    fun send() = submit { repository.addComment(productId, it.text.trim(), it.score) }
}

@Composable
fun CommentScreen(onBack: () -> Unit, viewModel: CommentViewModel = koinViewModel()) {
    val done by viewModel.done.collectAsStateWithLifecycle()
    AppScaffold(stringResource(R.string.write_comment), onBack = onBack) { padding ->
        if (done) {
            MessageBox(
                text = stringResource(R.string.comment_sent),
                icon = R.drawable.ic_comment,
                modifier = Modifier.padding(padding),
                button = stringResource(R.string.back_to_product),
                onClick = onBack,
            )
        } else {
            FormContent(viewModel, onDone = {}, Modifier.padding(padding)) { form, busy ->
                SectionTitle(stringResource(R.string.your_score), Modifier.formWidth())
                ScorePicker(form.score, onScore = { viewModel.edit { copy(score = it) } }, Modifier.formWidth())
                FormField(
                    value = form.text,
                    onValueChange = { viewModel.edit { copy(text = it) } },
                    label = stringResource(R.string.your_comment),
                    singleLine = false,
                )
                FormError(viewModel)
                BusyButton(stringResource(R.string.send), busy, viewModel::send, Modifier.formWidth(), form.isComplete)
            }
        }
    }
}

@Composable
private fun ScorePicker(score: Int, onScore: (Int) -> Unit, modifier: Modifier = Modifier) {
    Row(modifier) {
        for (star in 1..5) {
            AppIconButton(
                icon = R.drawable.ic_star,
                description = stringResource(R.string.score_of, star),
                onClick = { onScore(star) },
                modifier = Modifier.semantics { selected = star == score },
                tint = if (star <= score) StarColor else MaterialTheme.colorScheme.outlineVariant,
            )
        }
    }
}
