package com.simats.nritahub.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.simats.nritahub.ui.theme.NritahubTheme
import com.simats.nritahub.ui.theme.NrityaShapeTokens
import com.simats.nritahub.ui.theme.NrityaSpacing
import com.simats.nritahub.ui.theme.NrityaTheme

/**
 * Primary full-width or wrap CTA button styled with the central NrityaHub palette.
 */
@Composable
fun NrityaPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    isLoading: Boolean = false,
    fillMaxWidth: Boolean = true,
    containerColor: Color = MaterialTheme.colorScheme.primary,
    contentColor: Color = MaterialTheme.colorScheme.onPrimary,
    shape: Shape = NrityaShapeTokens.ButtonPrimary,
    minHeight: Dp = NrityaSpacing.buttonHeight,
    leadingContent: (@Composable RowScope.() -> Unit)? = null
) {
    val sizeModifier = if (fillMaxWidth) {
        modifier.fillMaxWidth().heightIn(min = minHeight)
    } else {
        modifier.heightIn(min = minHeight)
    }

    Button(
        onClick = onClick,
        enabled = enabled && !isLoading,
        shape = shape,
        colors = ButtonDefaults.buttonColors(
            containerColor = containerColor,
            contentColor = contentColor,
            disabledContainerColor = containerColor.copy(alpha = 0.45f),
            disabledContentColor = contentColor.copy(alpha = 0.8f)
        ),
        contentPadding = PaddingValues(horizontal = NrityaSpacing.xl, vertical = NrityaSpacing.md),
        modifier = sizeModifier
    ) {
        if (isLoading) {
            CircularProgressIndicator(
                modifier = Modifier.size(20.dp),
                color = contentColor,
                strokeWidth = 2.dp
            )
        } else {
            leadingContent?.invoke(this)
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

/**
 * Secondary outlined CTA button matching NrityaHub's light border aesthetic.
 */
@Composable
fun NrityaSecondaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    fillMaxWidth: Boolean = true,
    contentColor: Color = MaterialTheme.colorScheme.primary,
    borderColor: Color = NrityaTheme.colors.cardBorder,
    shape: Shape = NrityaShapeTokens.ButtonPrimary,
    minHeight: Dp = NrityaSpacing.buttonHeight
) {
    val sizeModifier = if (fillMaxWidth) {
        modifier.fillMaxWidth().heightIn(min = minHeight)
    } else {
        modifier.heightIn(min = minHeight)
    }

    OutlinedButton(
        onClick = onClick,
        enabled = enabled,
        shape = shape,
        border = BorderStroke(NrityaSpacing.borderThin, borderColor),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = contentColor,
            disabledContentColor = contentColor.copy(alpha = 0.45f)
        ),
        contentPadding = PaddingValues(horizontal = NrityaSpacing.xl, vertical = NrityaSpacing.md),
        modifier = sizeModifier
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/**
 * Tonal secondary action button using soft lavender primaryContainer fill.
 */
@Composable
fun NrityaTonalButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    fillMaxWidth: Boolean = false,
    shape: Shape = NrityaShapeTokens.ButtonCompact,
    minHeight: Dp = NrityaSpacing.compactButtonHeight
) {
    NrityaPrimaryButton(
        text = text,
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        fillMaxWidth = fillMaxWidth,
        containerColor = MaterialTheme.colorScheme.primaryContainer,
        contentColor = MaterialTheme.colorScheme.primary,
        shape = shape,
        minHeight = minHeight
    )
}

@Preview(showBackground = true)
@Composable
private fun NrityaButtonsPreview() {
    NritahubTheme {
        Column(
            modifier = Modifier.padding(NrityaSpacing.lg),
            verticalArrangement = Arrangement.spacedBy(NrityaSpacing.md)
        ) {
            NrityaPrimaryButton(text = "Submit Practice Video", onClick = {})
            NrityaSecondaryButton(text = "View Payment Receipt", onClick = {})
            NrityaTonalButton(text = "+ Assign Practice", onClick = {})
        }
    }
}
