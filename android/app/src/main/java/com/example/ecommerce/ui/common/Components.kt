package com.example.ecommerce.ui.common

import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.CornerSize
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.example.ecommerce.R
import com.example.ecommerce.ui.theme.appColors

/** The side padding of every page. */
val PagePadding = 16.dp

/** Lines of text do not become wider than this on a tablet. */
private val MaxPageWidth = 720.dp

private val WideWindow = 840.dp

/** True on a tablet and on a big phone that is turned. */
@Composable
fun isWideWindow(): Boolean = LocalWindowInfo.current.containerDpSize.width >= WideWindow

/** The width and side padding of a part of a page. It stays in the middle of a wide screen. */
fun Modifier.pageWidth(): Modifier = widthIn(max = MaxPageWidth).fillMaxWidth().padding(horizontal = PagePadding)

/** The list of a page. */
@Composable
fun PageList(modifier: Modifier = Modifier, spacing: Dp = 12.dp, content: LazyListScope.() -> Unit) {
    BoxWithConstraints(modifier.fillMaxSize()) {
        // The empty sides belong to the list, so it also scrolls there
        val side = ((maxWidth - MaxPageWidth) / 2).coerceAtLeast(0.dp) + PagePadding
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = side, end = side, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(spacing),
            content = content,
        )
    }
}

/** A white box with round corners. Almost everything in the app is on one of these. */
@Composable
fun AppCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    color: Color = MaterialTheme.colorScheme.surface,
    contentColor: Color = MaterialTheme.colorScheme.onSurface,
    shape: Shape = MaterialTheme.shapes.large,
    padding: PaddingValues = PaddingValues(16.dp),
    spacing: Dp = 12.dp,
    content: @Composable ColumnScope.() -> Unit,
) {
    val column = @Composable {
        Column(Modifier.fillMaxWidth().padding(padding), Arrangement.spacedBy(spacing), content = content)
    }
    if (onClick == null) {
        Surface(modifier.fillMaxWidth(), shape, color, contentColor, content = column)
    } else {
        Surface(
            onClick,
            modifier.fillMaxWidth(),
            shape = shape,
            color = color,
            contentColor = contentColor,
            content = column,
        )
    }
}

/** The padding of one line of a [LinesCard]. */
val LinePadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp)

/** A card with a thin line between its items. */
@Composable
fun <T> LinesCard(items: List<T>, modifier: Modifier = Modifier, line: @Composable (T) -> Unit) {
    AppCard(modifier, padding = PaddingValues(0.dp), spacing = 0.dp) {
        items.forEachIndexed { index, item ->
            if (index > 0) HorizontalDivider(Modifier.padding(horizontal = 16.dp))
            line(item)
        }
    }
}

/** A card that is one of several choices. */
@Composable
fun ChoiceCard(
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    alignment: Alignment.Vertical = Alignment.Top,
    content: @Composable RowScope.() -> Unit,
) {
    Surface(
        selected = selected,
        onClick = onClick,
        modifier = modifier.fillMaxWidth().semantics { role = Role.RadioButton },
        shape = MaterialTheme.shapes.large,
        border = if (selected) BorderStroke(2.dp, MaterialTheme.colorScheme.primary) else null,
    ) {
        Row(Modifier.padding(16.dp), Arrangement.spacedBy(14.dp), alignment) {
            RadioMark(selected)
            content()
        }
    }
}

/** Only the mark. The line or card around it is what the user taps. */
@Composable
fun RadioMark(selected: Boolean, modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    val border = if (selected) BorderStroke(7.dp, colors.primary) else BorderStroke(2.dp, colors.outline)
    Box(modifier.size(22.dp).border(border, CircleShape))
}

/** The corners of one line of a card that is made of many lines. */
@Composable
fun cardLineShape(index: Int, count: Int): Shape {
    val none = CornerSize(0.dp)
    val shape = MaterialTheme.shapes.large
    return shape.copy(
        topStart = if (index == 0) shape.topStart else none,
        topEnd = if (index == 0) shape.topEnd else none,
        bottomStart = if (index == count - 1) shape.bottomStart else none,
        bottomEnd = if (index == count - 1) shape.bottomEnd else none,
    )
}

/** A short text on a colored background. */
@Composable
fun Tag(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.primaryContainer,
    contentColor: Color = MaterialTheme.colorScheme.onPrimaryContainer,
) {
    Surface(modifier, MaterialTheme.shapes.small, color, contentColor) {
        Text(text, Modifier.padding(horizontal = 10.dp, vertical = 3.dp), style = MaterialTheme.typography.labelMedium)
    }
}

/** An icon on a colored background. */
@Composable
fun IconTile(
    @DrawableRes icon: Int,
    modifier: Modifier = Modifier,
    size: Dp = 48.dp,
    color: Color = MaterialTheme.colorScheme.primaryContainer,
    contentColor: Color = MaterialTheme.colorScheme.onPrimaryContainer,
) {
    Box(modifier.size(size).background(color, MaterialTheme.shapes.medium), Alignment.Center) {
        Icon(painterResource(icon), contentDescription = null, Modifier.size(size / 2), contentColor)
    }
}

/**
 * Product photos have a white background. The photo is multiplied with the color of its box,
 * so the white disappears in every theme.
 */
@Composable
fun ProductPhoto(
    url: String?,
    modifier: Modifier = Modifier,
    description: String? = null,
    padding: Dp = 8.dp,
    shape: Shape = MaterialTheme.shapes.medium,
    faded: Boolean = false,
) {
    val color = MaterialTheme.appColors.photo
    Box(modifier.clip(shape).background(color)) {
        AsyncImage(
            model = url,
            contentDescription = description,
            modifier = Modifier.matchParentSize().padding(padding),
            alpha = if (faded) 0.5f else 1f,
            contentScale = ContentScale.Fit,
            colorFilter = ColorFilter.tint(color, BlendMode.Modulate),
        )
    }
}

@Composable
fun Stars(score: Int, modifier: Modifier = Modifier) {
    val description = stringResource(R.string.score_of, score)
    Row(modifier.semantics { contentDescription = description }, Arrangement.spacedBy(2.dp)) {
        repeat(5) { index ->
            Icon(
                painterResource(R.drawable.ic_star),
                contentDescription = null,
                modifier = Modifier.size(16.dp),
                tint = if (index < score) MaterialTheme.appColors.star else MaterialTheme.colorScheme.surfaceVariant,
            )
        }
    }
}

/** A line with a label at the start and a value at the end. */
@Composable
fun LabelRow(label: String, value: String, modifier: Modifier = Modifier) {
    Row(modifier.fillMaxWidth(), Arrangement.spacedBy(16.dp)) {
        Text(
            label,
            Modifier.weight(1f),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.bodyMedium,
        )
        Text(value, Modifier.weight(1f), textAlign = TextAlign.End, style = MaterialTheme.typography.titleSmall)
    }
}

@Composable
fun TotalRow(total: Int, modifier: Modifier = Modifier) {
    Row(modifier.fillMaxWidth(), Arrangement.SpaceBetween, Alignment.CenterVertically) {
        Text(stringResource(R.string.total), style = MaterialTheme.typography.titleLarge)
        Price(total)
    }
}

/** The title of a part of the page, with an optional link at the end of the line. */
@Composable
fun SectionTitle(
    text: String,
    modifier: Modifier = Modifier,
    link: String? = null,
    onLink: () -> Unit = {},
) {
    Row(modifier.fillMaxWidth().heightIn(min = 48.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(
            text,
            Modifier.weight(1f).semantics { heading() },
            style = MaterialTheme.typography.titleLarge,
        )
        if (link != null) TextLink(link, onLink)
    }
}

@Composable
fun TextLink(text: String, onClick: () -> Unit, modifier: Modifier = Modifier, @DrawableRes icon: Int? = null) {
    Row(
        modifier = modifier.clip(MaterialTheme.shapes.small).clickable(role = Role.Button, onClick = onClick)
            .heightIn(min = 48.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(text, color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.titleSmall)
        if (icon != null) {
            Icon(
                painterResource(icon),
                contentDescription = null,
                Modifier.size(20.dp),
                MaterialTheme.colorScheme.primary,
            )
        }
    }
}

enum class ButtonTone { PRIMARY, SOFT, DANGER }

@Composable
fun AppButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    busy: Boolean = false,
    tone: ButtonTone = ButtonTone.PRIMARY,
) {
    val colors = MaterialTheme.colorScheme
    Button(
        onClick = onClick,
        modifier = modifier.heightIn(min = 54.dp),
        enabled = enabled && !busy,
        shape = MaterialTheme.shapes.medium,
        colors = when (tone) {
            ButtonTone.PRIMARY -> ButtonDefaults.buttonColors()
            ButtonTone.SOFT -> ButtonDefaults.buttonColors(colors.primaryContainer, colors.onPrimaryContainer)
            ButtonTone.DANGER -> ButtonDefaults.buttonColors(colors.errorContainer, colors.onErrorContainer)
        },
    ) {
        if (busy) {
            CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp)
            Spacer(Modifier.width(12.dp))
        }
        Text(text)
    }
}

@Composable
fun AppIconButton(
    @DrawableRes icon: Int,
    description: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    tint: Color = LocalContentColor.current,
) {
    IconButton(onClick, modifier, enabled) {
        Icon(painterResource(icon), description, tint = if (enabled) tint else tint.copy(alpha = 0.38f))
    }
}
