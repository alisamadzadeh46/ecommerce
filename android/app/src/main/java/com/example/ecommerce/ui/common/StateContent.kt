package com.example.ecommerce.ui.common

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ecommerce.R
import org.koin.androidx.viewmodel.ext.android.viewModel

/** Shows the progress, the error with a retry button, or the content. */
@Composable
fun <T> StateContent(
    state: UiState<T>,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable (T) -> Unit,
) {
    when (state) {
        UiState.Loading -> LoadingBox(modifier)
        is UiState.Error -> MessageBox(
            title = state.message.asString(),
            icon = R.drawable.ic_info,
            modifier = modifier,
            button = stringResource(R.string.retry),
            onClick = onRetry,
        )
        is UiState.Success -> content(state.data)
    }
}

/** [StateContent] of a [LoadViewModel] with pull to refresh. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun <T> LoadContent(
    viewModel: LoadViewModel<T>,
    modifier: Modifier = Modifier,
    content: @Composable (T) -> Unit,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val refreshing by viewModel.refreshing.collectAsStateWithLifecycle()
    PullToRefreshBox(refreshing, onRefresh = { viewModel.load(byUser = true) }, modifier = modifier.fillMaxSize()) {
        StateContent(state, onRetry = { viewModel.load() }, content = content)
    }
}

/** Loads the page again when the user comes back to it, because another page may have changed it. */
@Composable
fun LoadOnResume(viewModel: LoadViewModel<*>) {
    LifecycleResumeEffect(viewModel) {
        viewModel.load()
        onPauseOrDispose { }
    }
}

@Composable
fun LoadingBox(modifier: Modifier = Modifier) {
    val description = stringResource(R.string.loading)
    Box(modifier.fillMaxSize(), Alignment.Center) {
        CircularProgressIndicator(Modifier.semantics { contentDescription = description })
    }
}

/** An error, an empty list or the end of a task. */
@Composable
fun MessageBox(
    title: String,
    @DrawableRes icon: Int,
    modifier: Modifier = Modifier,
    text: String? = null,
    button: String? = null,
    onClick: () -> Unit = {},
) {
    Column(
        // Scrollable, so pull to refresh also works here
        modifier = modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(32.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            Modifier
                .padding(bottom = 16.dp)
                .size(120.dp)
                .background(MaterialTheme.colorScheme.primaryContainer, CircleShape),
            Alignment.Center,
        ) {
            Icon(
                painterResource(icon),
                contentDescription = null,
                modifier = Modifier.size(48.dp),
                tint = MaterialTheme.colorScheme.onPrimaryContainer,
            )
        }
        Text(title, textAlign = TextAlign.Center, style = MaterialTheme.typography.headlineSmall)
        if (text != null) {
            Text(
                text,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.bodyMedium,
            )
        }
        if (button != null) AppButton(button, onClick, Modifier.padding(top = 16.dp))
    }
}
