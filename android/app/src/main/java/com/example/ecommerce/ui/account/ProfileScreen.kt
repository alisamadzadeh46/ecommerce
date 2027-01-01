package com.example.ecommerce.ui.account

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import com.example.ecommerce.R
import com.example.ecommerce.data.model.User
import com.example.ecommerce.data.repository.AccountRepository
import com.example.ecommerce.ui.common.AppScaffold
import com.example.ecommerce.ui.common.ConfirmDialog
import com.example.ecommerce.ui.common.LoadContent
import com.example.ecommerce.ui.common.LoadViewModel
import com.example.ecommerce.ui.common.LoadingBox
import com.example.ecommerce.ui.common.MessageBox
import com.example.ecommerce.ui.common.UiState
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.stateIn
import org.koin.androidx.compose.koinViewModel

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
    onOrders: () -> Unit,
    onFavorites: () -> Unit,
    onComments: () -> Unit,
    onAddresses: () -> Unit,
    viewModel: ProfileViewModel = koinViewModel(),
) {
    val isLoggedIn by viewModel.isLoggedIn.collectAsStateWithLifecycle()
    var confirming by remember { mutableStateOf(false) }
    LifecycleResumeEffect(viewModel) {
        viewModel.refresh()
        onPauseOrDispose { }
    }
    AppScaffold(stringResource(R.string.profile), viewModel = viewModel) { padding ->
        when (isLoggedIn) {
            null -> LoadingBox(Modifier.padding(padding))
            false -> MessageBox(
                text = stringResource(R.string.profile_signed_out),
                icon = R.drawable.ic_person,
                modifier = Modifier.padding(padding),
                button = stringResource(R.string.login_or_register),
                onClick = onLogin,
            )
            true -> LoadContent(viewModel, Modifier.padding(padding)) { user ->
                Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
                    UserHeader(user)
                    HorizontalDivider()
                    MenuRow(R.drawable.ic_order, R.string.orders, onOrders)
                    MenuRow(R.drawable.ic_favorite_border, R.string.favorites, onFavorites)
                    MenuRow(R.drawable.ic_comment, R.string.my_comments, onComments)
                    MenuRow(R.drawable.ic_place, R.string.addresses, onAddresses)
                    MenuRow(R.drawable.ic_person, R.string.edit_profile, onEdit)
                    MenuRow(R.drawable.ic_logout, R.string.logout, onClick = { confirming = true })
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
private fun UserHeader(user: User) {
    Row(Modifier.fillMaxWidth().padding(16.dp), Arrangement.spacedBy(16.dp), Alignment.CenterVertically) {
        Box(
            Modifier.size(56.dp).background(MaterialTheme.colorScheme.primaryContainer, CircleShape),
            Alignment.Center,
        ) {
            Text(
                user.displayName.take(1).uppercase(),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
            )
        }
        Column {
            Text(user.displayName, style = MaterialTheme.typography.titleMedium)
            val details = user.email.ifEmpty { user.username }
            if (details != user.displayName) {
                Text(
                    details,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun MenuRow(@DrawableRes icon: Int, @StringRes title: Int, onClick: () -> Unit) {
    ListItem(
        headlineContent = { Text(stringResource(title)) },
        modifier = Modifier.clickable(onClick = onClick),
        leadingContent = { Icon(painterResource(icon), contentDescription = null) },
        trailingContent = { Icon(painterResource(R.drawable.ic_chevron_right), contentDescription = null) },
    )
}
