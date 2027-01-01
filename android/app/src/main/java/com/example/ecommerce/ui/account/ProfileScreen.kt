package com.example.ecommerce.ui.account

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import com.example.ecommerce.R
import com.example.ecommerce.data.model.User
import com.example.ecommerce.data.repository.AccountRepository
import com.example.ecommerce.ui.common.AppButton
import com.example.ecommerce.ui.common.AppCard
import com.example.ecommerce.ui.common.AppIconButton
import com.example.ecommerce.ui.common.AppScaffold
import com.example.ecommerce.ui.common.ConfirmDialog
import com.example.ecommerce.ui.common.IconTile
import com.example.ecommerce.ui.common.LinesCard
import com.example.ecommerce.ui.common.LoadViewModel
import com.example.ecommerce.ui.common.PageList
import com.example.ecommerce.ui.common.UiState
import com.example.ecommerce.ui.common.asString
import com.example.ecommerce.ui.theme.appColors
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.take
import org.koin.androidx.compose.koinViewModel
import org.koin.androidx.viewmodel.ext.android.viewModel

class ProfileViewModel(private val repository: AccountRepository) : LoadViewModel<User>() {

    /** Null until the saved session is read. */
    val isLoggedIn: StateFlow<Boolean?> = repository.isLoggedIn
        // Another user may sign in after this one
        .onEach { loggedIn -> if (loggedIn) load() else mutableState.value = UiState.Loading }
        .stateIn(viewModelScope, SharingStarted.Eagerly, null)

    override suspend fun fetch(): Result<User> = repository.user()

    fun refresh() {
        if (isLoggedIn.value == true) load()
    }

    fun logout() = action { repository.logout() }
}

@Composable
fun ProfileScreen(
    onLogin: () -> Unit,
    onEdit: () -> Unit,
    onPassword: () -> Unit,
    onAppearance: () -> Unit,
    onOrders: () -> Unit,
    onFavorites: () -> Unit,
    onComments: () -> Unit,
    onAddresses: () -> Unit,
    viewModel: ProfileViewModel = koinViewModel(),
) {
    val isLoggedIn by viewModel.isLoggedIn.collectAsStateWithLifecycle()
    val user by viewModel.state.collectAsStateWithLifecycle()
    var confirming by remember { mutableStateOf(false) }
    LifecycleResumeEffect(viewModel) {
        viewModel.refresh()
        onPauseOrDispose { }
    }
    val appearance = MenuItem(R.drawable.ic_color, R.string.appearance, onAppearance)

    AppScaffold(stringResource(R.string.profile), viewModel = viewModel) { padding ->
        PageList(Modifier.padding(padding)) {
            when (isLoggedIn) {
                null -> Unit
                false -> {
                    item { SignedOutCard(onLogin) }
                    item { Menu(listOf(appearance)) }
                }
                true -> {
                    item { UserCard(user, onEdit, onRetry = viewModel::refresh) }
                    item {
                        Menu(
                            listOf(
                                MenuItem(R.drawable.ic_order, R.string.orders, onOrders),
                                MenuItem(R.drawable.ic_favorite_border, R.string.favorites, onFavorites),
                                MenuItem(R.drawable.ic_comment, R.string.my_comments, onComments),
                                MenuItem(R.drawable.ic_place, R.string.addresses, onAddresses),
                            ),
                        )
                    }
                    item {
                        Menu(
                            listOf(
                                appearance,
                                MenuItem(R.drawable.ic_lock, R.string.change_password, onPassword),
                                MenuItem(R.drawable.ic_logout, R.string.logout, { confirming = true }, isDanger = true),
                            ),
                        )
                    }
                }
            }
        }
    }
    if (confirming) {
        ConfirmDialog(
            text = stringResource(R.string.logout_question),
            button = stringResource(R.string.logout),
            onConfirm = viewModel::logout,
            onDismiss = { confirming = false },
        )
    }
}

@Composable
private fun SignedOutCard(onLogin: () -> Unit) {
    AppCard(spacing = 16.dp) {
        Row(horizontalArrangement = Arrangement.spacedBy(14.dp), verticalAlignment = Alignment.CenterVertically) {
            IconTile(R.drawable.ic_person)
            Text(stringResource(R.string.profile_signed_out), style = MaterialTheme.typography.titleSmall)
        }
        AppButton(stringResource(R.string.login_or_register), onLogin, Modifier.fillMaxWidth())
    }
}

@Composable
private fun UserCard(state: UiState<User>, onEdit: () -> Unit, onRetry: () -> Unit) {
    val colors = MaterialTheme.appColors
    AppCard(color = colors.banner, contentColor = colors.onBanner) {
        Row(
            Modifier.heightIn(min = 52.dp),
            Arrangement.spacedBy(14.dp),
            Alignment.CenterVertically,
        ) {
            when (state) {
                UiState.Loading -> CircularProgressIndicator(
                    Modifier.size(24.dp),
                    color = colors.onBanner,
                    strokeWidth = 2.dp,
                )
                is UiState.Error -> {
                    Text(state.message.asString(), Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium)
                    TextButton(onRetry, colors = ButtonDefaults.textButtonColors(contentColor = colors.onBanner)) {
                        Text(stringResource(R.string.retry))
                    }
                }
                is UiState.Success -> {
                    UserText(state.data, Modifier.weight(1f))
                    AppIconButton(R.drawable.ic_edit, stringResource(R.string.edit_profile), onEdit)
                }
            }
        }
    }
}

@Composable
private fun UserText(user: User, modifier: Modifier = Modifier) {
    val colors = MaterialTheme.appColors
    Row(modifier, Arrangement.spacedBy(14.dp), Alignment.CenterVertically) {
        Box(Modifier.size(52.dp).background(colors.onBanner, MaterialTheme.shapes.medium), Alignment.Center) {
            Text(
                user.displayName.take(1).uppercase(),
                color = colors.banner,
                style = MaterialTheme.typography.headlineSmall,
            )
        }
        Column {
            Text(user.displayName, style = MaterialTheme.typography.titleLarge)
            val details = user.email.ifEmpty { user.username }
            if (details != user.displayName) Text(details, style = MaterialTheme.typography.bodyMedium)
        }
    }
}

private class MenuItem(
    @param:DrawableRes val icon: Int,
    @param:StringRes val title: Int,
    val onClick: () -> Unit,
    val isDanger: Boolean = false,
)

@Composable
private fun Menu(items: List<MenuItem>) {
    val colors = MaterialTheme.colorScheme
    LinesCard(items) { item ->
        Row(
            Modifier.fillMaxWidth().clickable(role = Role.Button, onClick = item.onClick).padding(16.dp),
            Arrangement.spacedBy(14.dp),
            Alignment.CenterVertically,
        ) {
            Icon(
                painterResource(item.icon),
                contentDescription = null,
                tint = if (item.isDanger) colors.error else colors.primary,
            )
            Text(
                stringResource(item.title),
                Modifier.weight(1f),
                color = if (item.isDanger) colors.error else Color.Unspecified,
                style = MaterialTheme.typography.titleSmall,
            )
            if (!item.isDanger) {
                Icon(
                    painterResource(R.drawable.ic_chevron_right),
                    contentDescription = null,
                    tint = colors.onSurfaceVariant,
                )
            }
        }
    }
}
