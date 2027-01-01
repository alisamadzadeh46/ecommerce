package com.example.ecommerce.ui.common

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.ecommerce.R

@Composable
fun AddressText(
    fullName: String,
    phone: String,
    city: String,
    street: String,
    postalCode: String,
    modifier: Modifier = Modifier,
) {
    Column(modifier, Arrangement.spacedBy(2.dp)) {
        Text(fullName, style = MaterialTheme.typography.titleSmall)
        Text(
            stringResource(R.string.address_line, city, street),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.bodyMedium,
        )
        Text(
            stringResource(R.string.address_contact, postalCode.withLocalDigits(), phone.withLocalDigits()),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.labelMedium,
        )
    }
}
