package com.example.ecommerce.ui.account

import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import com.example.ecommerce.R
import com.example.ecommerce.data.local.AppearanceStore
import com.example.ecommerce.data.model.Appearance
import com.example.ecommerce.data.model.ColorTheme
import com.example.ecommerce.data.model.ThemeMode
import com.example.ecommerce.ui.common.AppScaffold
import com.example.ecommerce.ui.common.ChoiceCard
import com.example.ecommerce.ui.common.PageList
import com.example.ecommerce.ui.common.SectionTitle
import com.example.ecommerce.ui.theme.AppColors
import com.example.ecommerce.ui.theme.colors
import com.example.ecommerce.ui.theme.isDark
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import org.koin.androidx.compose.koinViewModel
import org.koin.androidx.viewmodel.ext.android.viewModel

class AppearanceViewModel(private val store: AppearanceStore) : ViewModel() {

    val appearance: StateFlow<Appearance> =
        store.appearance.stateIn(viewModelScope, SharingStarted.Eagerly, Appearance())

    fun setColorTheme(colorTheme: ColorTheme) {
        viewModelScope.launch { store.setColorTheme(colorTheme) }
    }

    fun setMode(mode: ThemeMode) {
        viewModelScope.launch { store.setMode(mode) }
    }
}

private val ColorTheme.title: Int
    @StringRes get() = when (this) {
        ColorTheme.NAVY -> R.string.theme_navy
        ColorTheme.BLUE -> R.string.theme_blue
        ColorTheme.PLUM -> R.string.theme_plum
    }

private val ColorTheme.note: Int
    @StringRes get() = when (this) {
        ColorTheme.NAVY -> R.string.theme_navy_note
        ColorTheme.BLUE -> R.string.theme_blue_note
        ColorTheme.PLUM -> R.string.theme_plum_note
    }

private val ThemeMode.title: Int
    @StringRes get() = when (this) {
        ThemeMode.SYSTEM -> R.string.mode_system
        ThemeMode.LIGHT -> R.string.mode_light
        ThemeMode.DARK -> R.string.mode_dark
    }

@Composable
fun AppearanceScreen(onBack: () -> Unit, viewModel: AppearanceViewModel = koinViewModel()) {
    val appearance by viewModel.appearance.collectAsStateWithLifecycle()
    AppScaffold(stringResource(R.string.appearance), onBack = onBack) { padding ->
        PageList(Modifier.padding(padding)) {
            item { SectionTitle(stringResource(R.string.color)) }
            items(ColorTheme.entries) { theme ->
                ColorThemeCard(
                    theme = theme,
                    colors = theme.colors(appearance.mode.isDark()),
                    selected = theme == appearance.colorTheme,
                    onClick = { viewModel.setColorTheme(theme) },
                )
            }
            item {
                SectionTitle(stringResource(R.string.theme_mode))
                ModePicker(appearance.mode, viewModel::setMode)
            }
        }
    }
}

@Composable
private fun ColorThemeCard(theme: ColorTheme, colors: AppColors, selected: Boolean, onClick: () -> Unit) {
    ChoiceCard(selected, onClick, alignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(stringResource(theme.title), style = MaterialTheme.typography.titleSmall)
            Text(
                stringResource(theme.note),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.labelMedium,
            )
        }
        ThemePreview(colors)
    }
}

/** A small drawing of the first page of the app in these colors. */
@Composable
private fun ThemePreview(colors: AppColors) {
    val small = RoundedCornerShape(4.dp)
    Column(
        Modifier
            .size(96.dp, 116.dp)
            .background(colors.background, MaterialTheme.shapes.medium)
            .border(1.dp, colors.line, MaterialTheme.shapes.medium)
            .padding(8.dp),
        Arrangement.spacedBy(6.dp),
    ) {
        Column(
            Modifier.fillMaxWidth().height(40.dp).background(colors.banner, MaterialTheme.shapes.small).padding(8.dp),
            Arrangement.SpaceBetween,
        ) {
            Box(Modifier.size(26.dp, 5.dp).background(colors.onBanner, CircleShape))
            Box(Modifier.size(30.dp, 8.dp).background(colors.deal, small))
        }
        Row(Modifier.weight(1f), Arrangement.spacedBy(4.dp)) {
            repeat(2) { Box(Modifier.weight(1f).fillMaxHeight().background(colors.surface, small)) }
        }
        Box(Modifier.fillMaxWidth().height(14.dp).background(colors.primary, small))
    }
}

@Composable
private fun ModePicker(mode: ThemeMode, onMode: (ThemeMode) -> Unit) {
    val colors = MaterialTheme.colorScheme
    Surface(shape = MaterialTheme.shapes.large) {
        Row(Modifier.selectableGroup().padding(6.dp)) {
            ThemeMode.entries.forEach { entry ->
                val selected = entry == mode
                Surface(
                    selected = selected,
                    onClick = { onMode(entry) },
                    modifier = Modifier.weight(1f).semantics { role = Role.RadioButton },
                    shape = MaterialTheme.shapes.medium,
                    color = if (selected) colors.primary else colors.surface,
                    contentColor = if (selected) colors.onPrimary else colors.onSurface,
                ) {
                    Text(
                        stringResource(entry.title),
                        Modifier.padding(vertical = 11.dp),
                        textAlign = TextAlign.Center,
                        style = MaterialTheme.typography.titleSmall,
                    )
                }
            }
        }
    }
}
