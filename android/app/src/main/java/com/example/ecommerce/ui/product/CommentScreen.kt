package com.example.ecommerce.ui.product

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.datastore.preferences.core.edit
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.toRoute
import com.example.ecommerce.R
import com.example.ecommerce.data.model.Product
import com.example.ecommerce.data.repository.CatalogRepository
import com.example.ecommerce.ui.common.AppCard
import com.example.ecommerce.ui.common.AppScaffold
import com.example.ecommerce.ui.common.BottomAction
import com.example.ecommerce.ui.common.FormContent
import com.example.ecommerce.ui.common.FormError
import com.example.ecommerce.ui.common.FormField
import com.example.ecommerce.ui.common.FormViewModel
import com.example.ecommerce.ui.common.MessageBox
import com.example.ecommerce.ui.common.ProductRow
import com.example.ecommerce.ui.common.SubmitButton
import com.example.ecommerce.ui.common.formWidth
import com.example.ecommerce.ui.navigation.CommentRoute
import com.example.ecommerce.ui.theme.appColors
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import org.koin.androidx.compose.koinViewModel
import org.koin.androidx.viewmodel.ext.android.viewModel

data class CommentForm(val product: Product, val text: String = "", val score: Int = 0) {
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

    override suspend fun fetch(): Result<CommentForm> =
        repository.product(productId).map { CommentForm(it.products.first()) }

    fun send() = submit { repository.addComment(productId, it.text.trim(), it.score) }
}

@Composable
fun CommentScreen(onBack: () -> Unit, viewModel: CommentViewModel = koinViewModel()) {
    val done by viewModel.done.collectAsStateWithLifecycle()
    AppScaffold(
        title = stringResource(R.string.write_comment),
        onBack = onBack,
        bottomBar = {
            if (!done) {
                BottomAction {
                    SubmitButton(
                        viewModel,
                        stringResource(R.string.send),
                        viewModel::send,
                        Modifier.weight(1f),
                    ) { it.isComplete }
                }
            }
        },
    ) { padding ->
        if (done) {
            MessageBox(
                title = stringResource(R.string.comment_sent),
                icon = R.drawable.ic_comment,
                modifier = Modifier.padding(padding),
                button = stringResource(R.string.back_to_product),
                onClick = onBack,
            )
        } else {
            FormContent(viewModel, onDone = {}, padding) { form ->
                ProductRow(form.product, Modifier.formWidth(), photoSize = 60.dp) { }
                ScoreCard(form.score, onScore = { viewModel.edit { copy(score = it) } }, Modifier.formWidth())
                FormField(
                    value = form.text,
                    onValueChange = { viewModel.edit { copy(text = it) } },
                    label = stringResource(R.string.your_comment),
                    minLines = 5,
                )
                Text(
                    stringResource(R.string.comment_note),
                    Modifier.formWidth(),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.labelMedium,
                )
                FormError(viewModel)
            }
        }
    }
}

@Composable
private fun ScoreCard(score: Int, onScore: (Int) -> Unit, modifier: Modifier = Modifier) {
    AppCard(modifier, spacing = 8.dp) {
        Text(
            stringResource(R.string.your_score),
            Modifier.fillMaxWidth(),
            textAlign = TextAlign.Center,
            style = MaterialTheme.typography.titleSmall,
        )
        Row(Modifier.fillMaxWidth().selectableGroup(), Arrangement.Center) {
            for (star in 1..5) Star(star, score, onClick = { onScore(star) })
        }
        Text(
            // The empty line keeps the height of the card
            if (score > 0) stringResource(R.string.score_of, score) else "",
            Modifier.fillMaxWidth().clearAndSetSemantics { },
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            style = MaterialTheme.typography.bodyMedium,
        )
    }
}

@Composable
private fun Star(star: Int, score: Int, onClick: () -> Unit) {
    Box(
        Modifier.size(48.dp).clip(CircleShape).selectable(star == score, role = Role.RadioButton, onClick = onClick),
        Alignment.Center,
    ) {
        Icon(
            painterResource(R.drawable.ic_star),
            contentDescription = stringResource(R.string.score_of, star),
            modifier = Modifier.size(36.dp),
            tint = if (star <= score) MaterialTheme.appColors.star else MaterialTheme.colorScheme.surfaceVariant,
        )
    }
}
