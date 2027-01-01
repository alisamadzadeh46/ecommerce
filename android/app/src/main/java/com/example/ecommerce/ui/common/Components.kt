package com.example.ecommerce.ui.common

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import com.example.ecommerce.R
import com.example.ecommerce.ui.theme.StarColor

/** The frame of every page: top bar, snackbar and content. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppScaffold(
    title: String,
    modifier: Modifier = Modifier,
    onBack: (() -> Unit)? = null,
    viewModel: BaseViewModel? = null,
    actions: @Composable RowScope.() -> Unit = {},
    bottomBar: @Composable () -> Unit = {},
    content: @Composable (PaddingValues) -> Unit,
) {
    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text(title, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                navigationIcon = { if (onBack != null) BackButton(onBack) },
                actions = actions,
            )
        },
        bottomBar = bottomBar,
        snackbarHost = { if (viewModel != null) MessageHost(viewModel) },
        content = content,
    )
}

@Composable
fun BackButton(onClick: () -> Unit) {
    AppIconButton(R.drawable.ic_back, stringResource(R.string.back), onClick)
}

@Composable
fun AppIconButton(
    @DrawableRes icon: Int,
    description: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    tint: Color = Color.Unspecified,
) {
    IconButton(onClick, modifier, enabled) {
        if (tint == Color.Unspecified) {
            Icon(painterResource(icon), description)
        } else {
            Icon(painterResource(icon), description, tint = tint)
        }
    }
}

@Composable
fun MessageHost(viewModel: BaseViewModel) {
    val hostState = remember { SnackbarHostState() }
    val resources = LocalResources.current
    LaunchedEffect(viewModel) {
        viewModel.messages.collect { message ->
            hostState.showSnackbar(
                when (message) {
                    is UiText.Resource -> resources.getString(message.id)
                    is UiText.Raw -> message.text
                },
            )
        }
    }
    SnackbarHost(hostState)
}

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
            text = state.message.asString(),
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

@Composable
fun LoadingBox(modifier: Modifier = Modifier) {
    val description = stringResource(R.string.loading)
    Box(modifier.fillMaxSize(), Alignment.Center) {
        CircularProgressIndicator(Modifier.semantics { contentDescription = description })
    }
}

/** An error or an empty list. */
@Composable
fun MessageBox(
    text: String,
    @DrawableRes icon: Int,
    modifier: Modifier = Modifier,
    button: String? = null,
    onClick: () -> Unit = {},
) {
    Column(
        // Scrollable, so pull to refresh also works here
        modifier = modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(32.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Icon(
            painterResource(icon),
            contentDescription = null,
            modifier = Modifier.size(48.dp),
            tint = MaterialTheme.colorScheme.outline,
        )
        Text(text, style = MaterialTheme.typography.bodyLarge, textAlign = TextAlign.Center)
        if (button != null) Button(onClick) { Text(button) }
    }
}

/** Product photos have a white background, so the box around them is white in the dark theme too. */
@Composable
fun ProductPhoto(url: String?, modifier: Modifier = Modifier, description: String? = null, padding: Dp = 8.dp) {
    Box(modifier.background(Color.White), Alignment.Center) {
        AsyncImage(
            model = url,
            contentDescription = description,
            modifier = Modifier.fillMaxSize().padding(padding),
            contentScale = ContentScale.Fit,
        )
    }
}

@Composable
fun DiscountBadge(percent: Int, modifier: Modifier = Modifier) {
    Surface(modifier, shape = MaterialTheme.shapes.small, color = MaterialTheme.colorScheme.primary) {
        Text(
            text = stringResource(R.string.percent, percent),
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
            style = MaterialTheme.typography.labelMedium,
        )
    }
}

@Composable
fun OldPrice(price: Int, modifier: Modifier = Modifier) {
    Text(
        text = price.toPrice(),
        modifier = modifier,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textDecoration = TextDecoration.LineThrough,
    )
}

@Composable
fun Score(score: Float, modifier: Modifier = Modifier) {
    Row(modifier, Arrangement.spacedBy(4.dp), Alignment.CenterVertically) {
        Icon(painterResource(R.drawable.ic_star), null, Modifier.size(16.dp), tint = StarColor)
        Text(score.toScore(), style = MaterialTheme.typography.labelLarge)
    }
}

@Composable
fun Stars(score: Int, modifier: Modifier = Modifier) {
    val description = stringResource(R.string.score_of, score)
    Row(modifier.semantics { contentDescription = description }) {
        repeat(5) { index ->
            Icon(
                painterResource(R.drawable.ic_star),
                contentDescription = null,
                modifier = Modifier.size(16.dp),
                tint = if (index < score) StarColor else MaterialTheme.colorScheme.outlineVariant,
            )
        }
    }
}

/** A line with a label at the start and a value at the end. */
@Composable
fun LabelRow(label: String, value: String, modifier: Modifier = Modifier, strong: Boolean = false) {
    val style = if (strong) MaterialTheme.typography.titleMedium else MaterialTheme.typography.bodyMedium
    Row(modifier.fillMaxWidth().padding(vertical = 6.dp), Arrangement.SpaceBetween) {
        Text(label, style = style, color = if (strong) Color.Unspecified else MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = style, textAlign = TextAlign.End, modifier = Modifier.padding(start = 16.dp))
    }
}

@Composable
fun SectionTitle(text: String, modifier: Modifier = Modifier) {
    Text(text, modifier, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
}

/** The main button of a page, fixed to the bottom. */
@Composable
fun BottomAction(content: @Composable RowScope.() -> Unit) {
    Surface(Modifier.imePadding()) {
        Column {
            HorizontalDivider()
            Row(
                modifier = Modifier.fillMaxWidth().navigationBarsPadding().padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                content = content,
            )
        }
    }
}

@Composable
fun BusyButton(text: String, busy: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true) {
    Button(onClick, modifier.height(48.dp), enabled = enabled && !busy) {
        if (busy) {
            CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp)
            Spacer(Modifier.size(12.dp))
        }
        Text(text)
    }
}
