package com.simats.nritahub.ui.notifications

import android.content.res.Configuration
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.simats.nritahub.ui.components.NrityaCard
import com.simats.nritahub.ui.components.NrityaEmptyState
import com.simats.nritahub.ui.components.NrityaFeedbackBanner
import com.simats.nritahub.ui.components.NrityaLoadingIndicator
import com.simats.nritahub.ui.components.NrityaRefreshIconButton
import com.simats.nritahub.ui.components.NrityaSalangaiBadge
import com.simats.nritahub.ui.components.NrityaStatusBadge
import com.simats.nritahub.ui.components.NrityaStatusTone
import com.simats.nritahub.ui.components.NrityaTalaRhythmLine
import com.simats.nritahub.ui.components.NrityaTintedCard
import com.simats.nritahub.ui.components.NrityaTopBar
import com.simats.nritahub.ui.theme.NritahubTheme
import com.simats.nritahub.ui.theme.NrityaShapeTokens
import com.simats.nritahub.ui.theme.NrityaTheme

@Composable
fun NotificationsScreen(
    viewModel: NotificationsViewModel = remember { NotificationsViewModel() },
    onBackToPrevious: () -> Unit,
    onNavigateToTarget: (NotificationItem) -> Unit = {},
    onNavigateToDetail: () -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.loadNotifications()
    }

    LaunchedEffect(uiState.navigationEvent) {
        when (val nav = uiState.navigationEvent) {
            NotificationsNavigationEvent.NavigateBack -> {
                onBackToPrevious()
                viewModel.onNavigationHandled()
            }
            is NotificationsNavigationEvent.NotificationClicked -> {
                onNavigateToTarget(nav.notification)
                onNavigateToDetail()
                viewModel.onNavigationHandled()
            }
            NotificationsNavigationEvent.None -> {}
        }
    }

    NotificationsContent(
        uiState = uiState,
        onCategorySelect = viewModel::onCategorySelected,
        onMarkAllAsReadClick = viewModel::markAllAsRead,
        onRefreshClick = viewModel::loadNotifications,
        onNotificationClick = viewModel::onNotificationClicked,
        onBackClick = viewModel::onBackClicked
    )
}

@Composable
fun NotificationsContent(
    uiState: NotificationsUiState,
    onCategorySelect: (NotificationCategory) -> Unit,
    onMarkAllAsReadClick: () -> Unit,
    onRefreshClick: () -> Unit = {},
    onNotificationClick: (NotificationItem) -> Unit,
    onBackClick: () -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    val extended = NrityaTheme.colors
    val spacing = NrityaTheme.spacing
    val layoutDirection = LocalLayoutDirection.current
    val canMarkAllRead = !uiState.isUpdating && uiState.unreadCount > 0

    Scaffold(
        containerColor = scheme.background
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(
                    start = innerPadding.calculateStartPadding(layoutDirection),
                    top = innerPadding.calculateTopPadding(),
                    end = innerPadding.calculateEndPadding(layoutDirection)
                )
                .consumeWindowInsets(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(
                    start = spacing.screenHorizontal,
                    end = spacing.screenHorizontal,
                    top = spacing.screenVertical,
                    bottom = innerPadding.calculateBottomPadding() + spacing.xxxl
                )
        ) {
            // Heritage Top Bar with Refresh & Accessible Mark-All-Read Actions
            NrityaTopBar(
                onBackClick = onBackClick,
                trailingContent = {
                    NrityaRefreshIconButton(
                        onClick = onRefreshClick,
                        contentDescriptionText = "Refresh notifications"
                    )
                    Spacer(modifier = Modifier.width(spacing.xxs))
                    IconButton(
                        onClick = onMarkAllAsReadClick,
                        enabled = canMarkAllRead,
                        modifier = Modifier
                            .size(48.dp)
                            .semantics { contentDescription = "Mark all notifications as read" }
                    ) {
                        val iconTint = if (canMarkAllRead) scheme.primary else scheme.onSurfaceVariant
                        Canvas(modifier = Modifier.size(18.dp)) {
                            val w = size.width
                            val h = size.height
                            val stroke = 1.9.dp.toPx()
                            drawPath(
                                path = Path().apply {
                                    moveTo(w * 0.05f, h * 0.55f)
                                    lineTo(w * 0.34f, h * 0.84f)
                                    lineTo(w * 0.78f, h * 0.22f)
                                },
                                color = iconTint,
                                style = Stroke(
                                    width = stroke,
                                    cap = StrokeCap.Round,
                                    join = StrokeJoin.Round
                                )
                            )
                            drawPath(
                                path = Path().apply {
                                    moveTo(w * 0.48f, h * 0.72f)
                                    lineTo(w * 0.58f, h * 0.84f)
                                    lineTo(w * 0.96f, h * 0.28f)
                                },
                                color = iconTint,
                                style = Stroke(
                                    width = stroke,
                                    cap = StrokeCap.Round,
                                    join = StrokeJoin.Round
                                )
                            )
                        }
                    }
                }
            )

            Spacer(modifier = Modifier.height(spacing.sm))

            // Editorial Header & Unread Summary Card
            NrityaTintedCard(
                useWarmAlternate = true,
                contentPadding = PaddingValues(spacing.cardPadding)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "ACADEMY ALERTS & UPDATES",
                            style = MaterialTheme.typography.labelSmall,
                            color = extended.onGoldContainer
                        )
                        Spacer(modifier = Modifier.height(spacing.xxs))
                        Text(
                            text = uiState.title,
                            style = MaterialTheme.typography.displaySmall,
                            color = scheme.onSurface
                        )
                    }
                    Spacer(modifier = Modifier.width(spacing.sm))
                    NrityaSalangaiBadge(size = 48.dp)
                }

                Spacer(modifier = Modifier.height(spacing.md))
                NrityaTalaRhythmLine()
                Spacer(modifier = Modifier.height(spacing.sm))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    NrityaStatusBadge(
                        text = "${uiState.unreadCount} unread",
                        tone = if (uiState.unreadCount > 0) NrityaStatusTone.Plum else NrityaStatusTone.Neutral,
                        bordered = true
                    )

                    Box(
                        modifier = Modifier
                            .defaultMinSize(minHeight = 40.dp)
                            .clip(NrityaShapeTokens.Pill)
                            .clickable(enabled = canMarkAllRead) { onMarkAllAsReadClick() }
                            .padding(horizontal = spacing.sm, vertical = spacing.xs),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (uiState.isUpdating) "Updating..." else "Mark all as read",
                            style = MaterialTheme.typography.labelLarge,
                            color = if (canMarkAllRead) scheme.primary else scheme.onSurfaceVariant
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(spacing.md))

            if (uiState.isLoading || uiState.isUpdating) {
                LinearProgressIndicator(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(4.dp)
                        .clip(RoundedCornerShape(2.dp)),
                    color = scheme.primary,
                    trackColor = scheme.primaryContainer
                )
                Spacer(modifier = Modifier.height(spacing.md))
            }

            uiState.errorMessage?.let { err ->
                NrityaFeedbackBanner(
                    message = err,
                    tone = NrityaStatusTone.Error,
                    actionLabel = "Retry",
                    onActionClick = onRefreshClick
                )
                Spacer(modifier = Modifier.height(spacing.md))
            }

            // Category Filter Chips Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(spacing.xs)
            ) {
                NotificationCategory.entries.forEach { category ->
                    val isSelected = uiState.selectedCategory == category
                    val label = when (category) {
                        NotificationCategory.ALL -> "All"
                        NotificationCategory.CLASSES -> "Classes"
                        NotificationCategory.PRACTICE -> "Practice"
                        NotificationCategory.FEES -> "Fees"
                        NotificationCategory.PROGRAMS -> "Programs"
                    }

                    Surface(
                        shape = NrityaShapeTokens.Pill,
                        color = if (isSelected) scheme.primary else scheme.surface,
                        border = BorderStroke(
                            width = 1.dp,
                            color = if (isSelected) scheme.primary else extended.cardBorder
                        ),
                        modifier = Modifier
                            .defaultMinSize(minHeight = 40.dp)
                            .clip(NrityaShapeTokens.Pill)
                            .clickable { onCategorySelect(category) }
                    ) {
                        Box(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = if (isSelected) scheme.onPrimary else scheme.onSurface
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(spacing.md))

            // Notifications List
            val filteredList = if (uiState.selectedCategory == NotificationCategory.ALL) {
                uiState.notifications
            } else {
                uiState.notifications.filter { it.category == uiState.selectedCategory }
            }

            if (filteredList.isEmpty() && uiState.isLoading) {
                NrityaLoadingIndicator(message = "Loading notifications...")
            } else if (filteredList.isEmpty()) {
                NrityaEmptyState(
                    eyebrow = "NOTIFICATIONS",
                    title = "You are all caught up",
                    description = "No notifications in this category at the moment.",
                    actionLabel = "Refresh",
                    onActionClick = onRefreshClick
                )
            } else {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(spacing.sm)
                ) {
                    filteredList.forEach { item ->
                        NotificationItemCard(
                            item = item,
                            onClick = { onNotificationClick(item) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun NotificationItemCard(
    item: NotificationItem,
    onClick: () -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    val extended = NrityaTheme.colors
    val spacing = NrityaTheme.spacing

    NrityaCard(
        onClick = onClick,
        containerColor = if (item.isUnread) scheme.primaryContainer else scheme.surface,
        borderColor = if (item.isUnread) scheme.primary.copy(alpha = 0.28f) else extended.cardBorder,
        contentPadding = PaddingValues(spacing.md)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(if (item.isUnread) scheme.surface else scheme.primaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.size(14.dp)) {
                        val w = size.width
                        val h = size.height
                        val stroke = 1.5.dp.toPx()
                        when (item.categoryBadge) {
                            "CLASS" -> {
                                drawPath(
                                    path = Path().apply {
                                        addRoundRect(
                                            RoundRect(
                                                rect = Rect(0f, h * 0.18f, w, h),
                                                cornerRadius = CornerRadius(3.dp.toPx(), 3.dp.toPx())
                                            )
                                        )
                                    },
                                    color = scheme.primary,
                                    style = Stroke(width = stroke)
                                )
                            }
                            "PRACTICE" -> {
                                drawCircle(
                                    color = scheme.primary,
                                    radius = size.width / 2f,
                                    style = Stroke(width = stroke)
                                )
                                drawPath(
                                    path = Path().apply {
                                        moveTo(w * 0.40f, h * 0.30f)
                                        lineTo(w * 0.72f, h * 0.50f)
                                        lineTo(w * 0.40f, h * 0.70f)
                                        close()
                                    },
                                    color = scheme.primary
                                )
                            }
                            "FEES" -> {
                                drawPath(
                                    path = Path().apply {
                                        addRoundRect(
                                            RoundRect(
                                                rect = Rect(0f, h * 0.15f, w, h * 0.85f),
                                                cornerRadius = CornerRadius(3.dp.toPx(), 3.dp.toPx())
                                            )
                                        )
                                    },
                                    color = scheme.primary,
                                    style = Stroke(width = stroke)
                                )
                            }
                            else -> {
                                drawCircle(
                                    color = scheme.primary,
                                    radius = size.width / 2f,
                                    style = Stroke(width = stroke)
                                )
                                drawCircle(
                                    color = extended.goldAccent,
                                    radius = 2.dp.toPx(),
                                    center = Offset(w / 2f, h / 2f)
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.width(spacing.xs))

                Text(
                    text = item.categoryBadge,
                    style = MaterialTheme.typography.labelSmall,
                    color = scheme.primary
                )
            }

            if (item.isUnread) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "NEW",
                        style = MaterialTheme.typography.labelSmall,
                        color = scheme.primary
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Canvas(modifier = Modifier.size(8.dp)) {
                        drawCircle(color = scheme.primary, radius = size.width / 2f)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(spacing.sm))

        Text(
            text = item.title,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = if (item.isUnread) scheme.onPrimaryContainer else scheme.onSurface
        )

        Spacer(modifier = Modifier.height(spacing.xxs))

        Text(
            text = item.body,
            style = MaterialTheme.typography.bodySmall,
            color = if (item.isUnread) scheme.onPrimaryContainer.copy(alpha = 0.86f) else scheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(spacing.sm))

        Text(
            text = item.timestampText,
            style = MaterialTheme.typography.labelSmall,
            color = extended.onGoldContainer
        )
    }
}

@Preview(showBackground = true)
@Preview(showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
fun NotificationsScreenPreview() {
    NritahubTheme {
        NotificationsContent(
            uiState = NotificationsUiState(),
            onCategorySelect = {},
            onMarkAllAsReadClick = {},
            onNotificationClick = {},
            onBackClick = {}
        )
    }
}
