package com.simats.nritahub.ui.instructorprofile

import android.content.res.Configuration
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.simats.nritahub.R
import com.simats.nritahub.ui.components.NrityaCard
import com.simats.nritahub.ui.components.NrityaKolamDivider
import com.simats.nritahub.ui.components.NrityaMiniTalaAccent
import com.simats.nritahub.ui.components.NrityaMudraBadge
import com.simats.nritahub.ui.components.NrityaMudraKind
import com.simats.nritahub.ui.components.NrityaPrimaryButton
import com.simats.nritahub.ui.components.NrityaSecondaryButton
import com.simats.nritahub.ui.components.NrityaSectionHeader
import com.simats.nritahub.ui.components.NrityaStatusBadge
import com.simats.nritahub.ui.components.NrityaStatusTone
import com.simats.nritahub.ui.components.NrityaTempleCrestBadge
import com.simats.nritahub.ui.components.NrityaTintedCard
import com.simats.nritahub.ui.instructor.InstructorBottomNavigationBar
import com.simats.nritahub.ui.instructor.InstructorTab
import com.simats.nritahub.ui.theme.NrityaShapeTokens
import com.simats.nritahub.ui.theme.NrityaSpacing
import com.simats.nritahub.ui.theme.NrityaTheme
import com.simats.nritahub.ui.theme.NritahubTheme

@Composable
fun InstructorProfileScreen(
    viewModel: InstructorProfileViewModel = remember { InstructorProfileViewModel() },
    onNavigateToToday: () -> Unit,
    onNavigateToBatches: (Int?) -> Unit = {},
    onNavigateToReviews: () -> Unit = {},
    onSignOut: () -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsState()
    var showLogoutDialog by remember { mutableStateOf(false) }

    if (showLogoutDialog) {
        val scheme = MaterialTheme.colorScheme
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            title = {
                Text(
                    text = "Log out",
                    style = MaterialTheme.typography.titleLarge,
                    color = scheme.onSurface
                )
            },
            text = {
                Text(
                    text = "Are you sure you want to log out?",
                    style = MaterialTheme.typography.bodyMedium,
                    color = scheme.onSurfaceVariant
                )
            },
            confirmButton = {
                NrityaPrimaryButton(
                    text = "Logout",
                    onClick = {
                        showLogoutDialog = false
                        onSignOut()
                    },
                    fillMaxWidth = false,
                    containerColor = NrityaTheme.colors.darkMaroonAccent,
                    contentColor = scheme.onPrimary,
                    shape = MaterialTheme.shapes.small,
                    minHeight = NrityaSpacing.compactButtonHeight
                )
            },
            dismissButton = {
                NrityaSecondaryButton(
                    text = "Cancel",
                    onClick = { showLogoutDialog = false },
                    fillMaxWidth = false,
                    shape = MaterialTheme.shapes.small,
                    minHeight = NrityaSpacing.compactButtonHeight
                )
            },
            containerColor = scheme.surface,
            shape = MaterialTheme.shapes.medium
        )
    }

    LaunchedEffect(uiState.navigationEvent) {
        when (val event = uiState.navigationEvent) {
            InstructorProfileNavigationEvent.NavigateToToday -> {
                onNavigateToToday()
                viewModel.onNavigationHandled()
            }
            is InstructorProfileNavigationEvent.NavigateToBatches -> {
                onNavigateToBatches(event.batchId)
                viewModel.onNavigationHandled()
            }
            InstructorProfileNavigationEvent.NavigateToReviews -> {
                onNavigateToReviews()
                viewModel.onNavigationHandled()
            }
            InstructorProfileNavigationEvent.SignOutClicked -> {
                showLogoutDialog = true
                viewModel.onNavigationHandled()
            }
            InstructorProfileNavigationEvent.EditProfileClicked -> {
                viewModel.onNavigationHandled()
            }
            InstructorProfileNavigationEvent.None -> {}
        }
    }

    InstructorProfileContent(
        uiState = uiState,
        onEditProfileClick = viewModel::onEditProfileClicked,
        onViewAllBatchesClick = { batchId -> viewModel.onViewAllBatchesClicked(batchId) },
        onSignOutClick = viewModel::onSignOutClicked,
        onTabSelect = viewModel::onTabSelected
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun InstructorProfileContent(
    uiState: InstructorProfileUiState,
    onEditProfileClick: () -> Unit = {},
    onViewAllBatchesClick: (Int?) -> Unit = {},
    onSignOutClick: () -> Unit,
    onTabSelect: (InstructorTab) -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    val extended = NrityaTheme.colors
    val spacing = NrityaTheme.spacing
    val layoutDirection = LocalLayoutDirection.current

    Scaffold(
        containerColor = scheme.background,
        bottomBar = {
            InstructorBottomNavigationBar(
                selectedTab = uiState.selectedTab,
                onTabSelect = onTabSelect
            )
        }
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
            NrityaTempleCrestBadge(label = "INSTRUCTOR PROFILE")

            Spacer(modifier = Modifier.height(spacing.sm))

            // Main Title
            Text(
                text = uiState.title,
                style = MaterialTheme.typography.displaySmall,
                color = scheme.onSurface
            )

            Spacer(modifier = Modifier.height(spacing.md))

            // Instructor Summary Card
            NrityaTintedCard(useWarmAlternate = true) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.splash),
                        contentDescription = "Instructor Photo",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(66.dp)
                            .clip(CircleShape)
                            .border(2.dp, extended.goldAccent, CircleShape)
                    )

                    Spacer(modifier = Modifier.width(spacing.md))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = uiState.instructorName,
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = scheme.onSurface
                        )

                        Spacer(modifier = Modifier.height(2.dp))

                        Text(
                            text = uiState.instructorTitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = scheme.onSurfaceVariant
                        )

                        Spacer(modifier = Modifier.height(spacing.xs))

                        NrityaStatusBadge(
                            text = uiState.roleBadge,
                            tone = NrityaStatusTone.Plum,
                            bordered = true
                        )
                    }

                    Spacer(modifier = Modifier.width(spacing.xs))
                    NrityaMudraBadge(
                        kind = NrityaMudraKind.ANJALI,
                        size = 44.dp
                    )
                }

                Spacer(modifier = Modifier.height(spacing.md))
                NrityaKolamDivider()
                Spacer(modifier = Modifier.height(spacing.xs))

                Text(
                    text = uiState.academyName,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = scheme.primary
                )
            }

            Spacer(modifier = Modifier.height(spacing.xl))

            // "Your teaching story" Section
            NrityaSectionHeader(
                title = "Your teaching story",
                useEditorialSerif = true,
                trailingContent = { NrityaMiniTalaAccent() }
            )

            Spacer(modifier = Modifier.height(spacing.sm))

            NrityaCard {
                Text(
                    text = uiState.yearsExperienceText,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = scheme.onSurface
                )

                Spacer(modifier = Modifier.height(spacing.xs))

                Text(
                    text = uiState.bioText,
                    style = MaterialTheme.typography.bodyMedium,
                    color = scheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(spacing.md))
                HorizontalDivider(color = extended.cardBorder, thickness = 1.dp)
                Spacer(modifier = Modifier.height(spacing.sm))

                Text(
                    text = "TEACHING SPECIALISATIONS",
                    style = MaterialTheme.typography.labelSmall,
                    color = extended.onGoldContainer
                )

                Spacer(modifier = Modifier.height(spacing.xs))

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(spacing.xs),
                    verticalArrangement = Arrangement.spacedBy(spacing.xs),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    uiState.specialisations.forEach { spec ->
                        NrityaStatusBadge(
                            text = spec,
                            tone = NrityaStatusTone.Gold,
                            bordered = true
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(spacing.xl))

            // "Your teaching batches" Section Header
            NrityaSectionHeader(
                title = "Your teaching batches",
                useEditorialSerif = true,
                trailingContent = {
                    Box(
                        modifier = Modifier
                            .defaultMinSize(minHeight = 40.dp)
                            .clip(NrityaShapeTokens.Pill)
                            .clickable { onViewAllBatchesClick(null) }
                            .padding(horizontal = spacing.sm),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "View all",
                            style = MaterialTheme.typography.labelLarge,
                            color = scheme.primary
                        )
                    }
                }
            )

            Spacer(modifier = Modifier.height(spacing.sm))

            NrityaCard(contentPadding = PaddingValues(0.dp)) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(spacing.cardPadding)
                ) {
                    NrityaStatusBadge(
                        text = uiState.activeBatchesSummary,
                        tone = NrityaStatusTone.Plum,
                        bordered = true
                    )
                }

                HorizontalDivider(color = extended.cardBorder, thickness = 1.dp)

                if (uiState.teachingBatches.isEmpty()) {
                    Text(
                        text = "No active teaching batches assigned.",
                        style = MaterialTheme.typography.bodySmall,
                        color = scheme.onSurfaceVariant,
                        modifier = Modifier.padding(spacing.cardPadding)
                    )
                } else {
                    uiState.teachingBatches.forEachIndexed { index, batch ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .defaultMinSize(minHeight = 56.dp)
                                .clickable { onViewAllBatchesClick(batch.id) }
                                .padding(spacing.md),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = batch.title,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = scheme.onSurface
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = batch.timeText,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = scheme.primary
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = batch.detailText,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = scheme.onSurfaceVariant
                                )
                                if (batch.scheduleText.isNotBlank()) {
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = batch.scheduleText,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = scheme.onSurfaceVariant
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.width(spacing.xs))

                            Canvas(modifier = Modifier.size(12.dp)) {
                                val w = size.width
                                val h = size.height
                                val stroke = 1.6.dp.toPx()
                                drawLine(
                                    color = scheme.primary,
                                    start = Offset(0f, 0f),
                                    end = Offset(w, h / 2),
                                    strokeWidth = stroke,
                                    cap = StrokeCap.Round
                                )
                                drawLine(
                                    color = scheme.primary,
                                    start = Offset(w, h / 2),
                                    end = Offset(0f, h),
                                    strokeWidth = stroke,
                                    cap = StrokeCap.Round
                                )
                            }
                        }

                        if (index < uiState.teachingBatches.lastIndex) {
                            HorizontalDivider(
                                color = extended.cardBorder,
                                thickness = 1.dp,
                                modifier = Modifier.padding(horizontal = spacing.md)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(spacing.lg))

            // Sign Out Button
            NrityaSecondaryButton(
                text = "Sign out",
                onClick = onSignOutClick,
                contentColor = extended.error,
                borderColor = extended.errorBorder
            )

            Spacer(modifier = Modifier.height(spacing.md))

            // Footer App Version
            Text(
                text = uiState.appVersionFooter,
                style = MaterialTheme.typography.labelSmall,
                color = extended.mutedFooter,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Preview(showBackground = true)
@Preview(showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
fun InstructorProfileScreenPreview() {
    NritahubTheme {
        InstructorProfileContent(
            uiState = InstructorProfileUiState(),
            onEditProfileClick = {},
            onSignOutClick = {},
            onTabSelect = {}
        )
    }
}
