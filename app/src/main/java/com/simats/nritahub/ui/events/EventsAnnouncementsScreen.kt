package com.simats.nritahub.ui.events

import android.content.res.Configuration
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.simats.nritahub.ui.components.NrityaCard
import com.simats.nritahub.ui.components.NrityaEmptyState
import com.simats.nritahub.ui.components.NrityaFeedbackBanner
import com.simats.nritahub.ui.components.NrityaKolamDivider
import com.simats.nritahub.ui.components.NrityaLoadingIndicator
import com.simats.nritahub.ui.components.NrityaRefreshIconButton
import com.simats.nritahub.ui.components.NrityaStageTheatreBadge
import com.simats.nritahub.ui.components.NrityaStatusBadge
import com.simats.nritahub.ui.components.NrityaStatusTone
import com.simats.nritahub.ui.components.NrityaTalaRhythmLine
import com.simats.nritahub.ui.components.NrityaTintedCard
import com.simats.nritahub.ui.components.NrityaTopBar
import com.simats.nritahub.ui.theme.NritahubTheme
import com.simats.nritahub.ui.theme.NrityaTheme

@Composable
fun EventsAnnouncementsScreen(
    viewModel: EventsAnnouncementsViewModel = remember { EventsAnnouncementsViewModel() },
    onBackToPrevious: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(uiState.navigationEvent) {
        when (uiState.navigationEvent) {
            EventsAnnouncementsNavigationEvent.NavigateBack -> {
                onBackToPrevious()
                viewModel.onNavigationHandled()
            }
            EventsAnnouncementsNavigationEvent.None -> {}
        }
    }

    EventsAnnouncementsContent(
        uiState = uiState,
        onBackClick = viewModel::onBackClicked,
        onRetryClick = viewModel::loadUpcomingEvents
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun EventsAnnouncementsContent(
    uiState: EventsAnnouncementsUiState,
    onBackClick: () -> Unit,
    onRetryClick: () -> Unit = {}
) {
    val scheme = MaterialTheme.colorScheme
    val extended = NrityaTheme.colors
    val spacing = NrityaTheme.spacing
    val layoutDirection = LocalLayoutDirection.current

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
            // Heritage Top Bar
            NrityaTopBar(
                onBackClick = onBackClick,
                trailingContent = {
                    NrityaRefreshIconButton(
                        onClick = onRetryClick,
                        contentDescriptionText = "Refresh upcoming events"
                    )
                }
            )

            Spacer(modifier = Modifier.height(spacing.sm))

            // Heritage Sabha Header Card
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
                            text = "ACADEMY PROGRAMMES & NOTICES",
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
                    NrityaStageTheatreBadge(size = 52.dp)
                }

                Spacer(modifier = Modifier.height(spacing.md))
                NrityaTalaRhythmLine()
                Spacer(modifier = Modifier.height(spacing.sm))

                Text(
                    text = uiState.subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = scheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.height(spacing.lg))

            if (uiState.isLoading) {
                NrityaLoadingIndicator(message = "Loading upcoming events...")
            } else if (uiState.errorMessage != null) {
                NrityaFeedbackBanner(
                    message = uiState.errorMessage,
                    tone = NrityaStatusTone.Error,
                    actionLabel = "Retry",
                    onActionClick = onRetryClick
                )
            } else if (uiState.events.isEmpty()) {
                NrityaEmptyState(
                    eyebrow = "UPCOMING EVENTS",
                    title = "No upcoming events at the moment.",
                    description = "Please check back soon for academy updates.",
                    actionLabel = "Refresh",
                    onActionClick = onRetryClick
                )
            } else {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(spacing.sm)
                ) {
                    uiState.events.forEach { event ->
                        UpcomingEventCard(event = event)
                    }
                }
            }

            Spacer(modifier = Modifier.height(spacing.lg))

            Text(
                text = uiState.timeZoneFooter,
                style = MaterialTheme.typography.bodySmall,
                color = scheme.onSurfaceVariant,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun UpcomingEventCard(event: UpcomingEventItem) {
    val scheme = MaterialTheme.colorScheme
    val extended = NrityaTheme.colors
    val spacing = NrityaTheme.spacing

    NrityaCard {
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalArrangement = Arrangement.spacedBy(spacing.xs),
            itemVerticalAlignment = Alignment.CenterVertically
        ) {
            NrityaStatusBadge(
                text = event.eventDate,
                tone = NrityaStatusTone.Plum,
                bordered = true
            )

            if (!event.status.isNullOrBlank()) {
                val statusLower = event.status.trim().lowercase()
                val tone = when {
                    statusLower.contains("cancel") || statusLower.contains("closed") -> NrityaStatusTone.Error
                    statusLower.contains("soon") || statusLower.contains("pending") -> NrityaStatusTone.Warning
                    else -> NrityaStatusTone.Success
                }
                NrityaStatusBadge(
                    text = event.status,
                    tone = tone,
                    bordered = true
                )
            }
        }

        Spacer(modifier = Modifier.height(spacing.sm))

        Text(
            text = event.title,
            style = MaterialTheme.typography.headlineSmall,
            color = scheme.onSurface
        )

        Spacer(modifier = Modifier.height(spacing.xs))

        Text(
            text = event.description,
            style = MaterialTheme.typography.bodyMedium,
            color = scheme.onSurfaceVariant
        )

        if (!event.registrationInfo.isNullOrBlank() || !event.authorName.isNullOrBlank()) {
            Spacer(modifier = Modifier.height(spacing.sm))
            NrityaKolamDivider()
            Spacer(modifier = Modifier.height(spacing.xs))

            if (!event.registrationInfo.isNullOrBlank()) {
                Text(
                    text = event.registrationInfo,
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Bold,
                    color = scheme.primary
                )
                if (!event.authorName.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(spacing.xxs))
                }
            }

            if (!event.authorName.isNullOrBlank()) {
                Text(
                    text = "Published by ${event.authorName}",
                    style = MaterialTheme.typography.labelMedium,
                    color = extended.onGoldContainer
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Preview(showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
fun EventsAnnouncementsScreenEmptyPreview() {
    NritahubTheme {
        EventsAnnouncementsContent(
            uiState = EventsAnnouncementsUiState(),
            onBackClick = {}
        )
    }
}
