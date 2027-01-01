package com.example.ecommerce.ui.common

import androidx.activity.compose.LocalActivity
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import com.example.ecommerce.R

/** The frame of a page: top bar, messages and content. The pages of the bottom bar have no back button. */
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
        topBar = { if (onBack == null) RootBar(title) else TopBar(title, onBack, actions = actions) },
        bottomBar = bottomBar,
        snackbarHost = { if (viewModel != null) MessageHost(viewModel) },
        contentWindowInsets = pageInsets,
        content = content,
    )
}

@Composable
private fun RootBar(title: String) {
    Text(
        text = title,
        modifier = Modifier
            .windowInsetsPadding(barInsets)
            .padding(start = 20.dp, top = 6.dp, end = 20.dp, bottom = 12.dp)
            .semantics { heading() },
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        style = MaterialTheme.typography.displaySmall,
    )
}

@Composable
fun TopBar(
    title: String,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    actions: @Composable RowScope.() -> Unit = {},
) {
    Row(
        modifier.fillMaxWidth().windowInsetsPadding(barInsets).padding(4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        AppIconButton(R.drawable.ic_back, stringResource(R.string.back), onBack)
        Text(
            text = title,
            modifier = Modifier.weight(1f).semantics { heading() },
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            style = MaterialTheme.typography.titleLarge,
        )
        actions()
    }
}

/** The system bars, and the camera at the side of a turned phone. */
val pageInsets: WindowInsets
    @Composable get() = WindowInsets.systemBars.union(WindowInsets.displayCutout)

/** The part of [pageInsets] around a top bar. */
val barInsets: WindowInsets
    @Composable get() = pageInsets.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal)

/** The main button of a page, fixed to the bottom. */
@Composable
fun BottomAction(content: @Composable RowScope.() -> Unit) {
    Surface(Modifier.imePadding()) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            HorizontalDivider()
            Row(
                modifier = Modifier
                    .windowInsetsPadding(pageInsets.only(WindowInsetsSides.Bottom + WindowInsetsSides.Horizontal))
                    .pageWidth()
                    .padding(vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                content = content,
            )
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
    SnackbarHost(hostState) { data ->
        Surface(
            modifier = Modifier.padding(16.dp).widthIn(max = 480.dp).fillMaxWidth(),
            shape = MaterialTheme.shapes.medium,
            color = MaterialTheme.colorScheme.inverseSurface,
            contentColor = MaterialTheme.colorScheme.inverseOnSurface,
        ) {
            Text(data.visuals.message, Modifier.padding(16.dp), style = MaterialTheme.typography.bodyMedium)
        }
    }
}

/** Chooses dark or light icons for the status bar while a page with its own color is open. */
@Composable
fun StatusBarIcons(dark: Boolean) {
    val view = LocalView.current
    val window = LocalActivity.current?.window ?: return
    DisposableEffect(window, dark) {
        val controller = WindowCompat.getInsetsController(window, view)
        val before = controller.isAppearanceLightStatusBars
        controller.isAppearanceLightStatusBars = dark
        onDispose { controller.isAppearanceLightStatusBars = before }
    }
}
