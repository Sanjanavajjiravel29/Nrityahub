package com.simats.nritahub.ui.adminprofile

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.simats.nritahub.ui.admin.AdminBottomNavigationBar
import com.simats.nritahub.ui.admin.AdminTab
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
import com.simats.nritahub.ui.theme.NrityaShapeTokens
import com.simats.nritahub.ui.theme.NrityaSpacing
import com.simats.nritahub.ui.theme.NrityaTheme
import com.simats.nritahub.ui.theme.NritahubTheme

@Composable
fun AdministratorProfileScreen(
    viewModel: AdministratorProfileViewModel = remember { AdministratorProfileViewModel() },
    onNavigateToOverview: () -> Unit,
    onNavigateToBatches: () -> Unit = {},
    onNavigateToFees: () -> Unit = {},
    onSignOut: () -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsState()
    var showLogoutDialog by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        viewModel.loadAdminProfileAndSummary()
    }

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
            shape = NrityaShapeTokens.CardDefault
        )
    }

    LaunchedEffect(uiState.navigationEvent) {
        when (uiState.navigationEvent) {
            AdministratorProfileNavigationEvent.NavigateToOverview -> {
                onNavigateToOverview()
                viewModel.onNavigationHandled()
            }
            AdministratorProfileNavigationEvent.NavigateToBatches -> {
                onNavigateToBatches()
                viewModel.onNavigationHandled()
            }
            AdministratorProfileNavigationEvent.NavigateToFees -> {
                onNavigateToFees()
                viewModel.onNavigationHandled()
            }
            AdministratorProfileNavigationEvent.SignOutClicked -> {
                showLogoutDialog = true
                viewModel.onNavigationHandled()
            }
            AdministratorProfileNavigationEvent.EditProfileClicked -> {
                viewModel.onNavigationHandled()
            }
            AdministratorProfileNavigationEvent.None -> {}
        }
    }

    AdministratorProfileContent(
        uiState = uiState,
        onEditProfileClick = viewModel::onEditProfileClicked,
        onSignOutClick = viewModel::onSignOutClicked,
        onTabSelect = viewModel::onTabSelected
    )
}

@Composable
fun AdministratorProfileContent(
    uiState: AdministratorProfileUiState,
    onEditProfileClick: () -> Unit = {},
    onSignOutClick: () -> Unit = {},
    onTabSelect: (AdminTab) -> Unit = {}
) {
    val scheme = MaterialTheme.colorScheme
    val extended = NrityaTheme.colors
    val spacing = NrityaTheme.spacing
    val layoutDirection = LocalLayoutDirection.current

    Scaffold(
        containerColor = scheme.background,
        bottomBar = {
            AdminBottomNavigationBar(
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
            NrityaTempleCrestBadge(label = "ADMINISTRATOR PROFILE")

            Spacer(modifier = Modifier.height(spacing.sm))

            // Main Title
            Text(
                text = uiState.title,
                style = MaterialTheme.typography.displaySmall,
                color = scheme.onSurface
            )

            Spacer(modifier = Modifier.height(spacing.md))

            // Administrator Summary Card
            NrityaTintedCard(useWarmAlternate = true) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(58.dp)
                                .clip(CircleShape)
                                .background(scheme.primaryContainer)
                                .border(1.5.dp, extended.goldAccent, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = uiState.userInitials,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = scheme.primary
                            )
                        }

                        Spacer(modifier = Modifier.width(spacing.md))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = uiState.adminName,
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold,
                                color = scheme.onSurface
                            )

                            Spacer(modifier = Modifier.height(2.dp))

                            Text(
                                text = uiState.adminTitle,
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
                    }

                    Spacer(modifier = Modifier.width(spacing.xs))
                    NrityaMudraBadge(
                        kind = NrityaMudraKind.ALAPADMA,
                        size = 44.dp
                    )
                }

                Spacer(modifier = Modifier.height(spacing.md))

                Text(
                    text = uiState.academyName,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = scheme.primary
                )

                Spacer(modifier = Modifier.height(spacing.sm))
                NrityaKolamDivider()
                Spacer(modifier = Modifier.height(spacing.sm))

                Text(
                    text = "Email address",
                    style = MaterialTheme.typography.labelSmall,
                    color = scheme.onSurfaceVariant
                )
                Text(
                    text = uiState.emailAddress,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = scheme.onSurface
                )

                Spacer(modifier = Modifier.height(spacing.xs))

                Text(
                    text = "Mobile number",
                    style = MaterialTheme.typography.labelSmall,
                    color = scheme.onSurfaceVariant
                )
                Text(
                    text = uiState.mobileNumber,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = scheme.onSurface
                )
            }

            Spacer(modifier = Modifier.height(spacing.xl))

            // "Admin Privileges & Controls" Section
            NrityaSectionHeader(
                title = "Admin Privileges & Controls",
                useEditorialSerif = true,
                trailingContent = { NrityaMiniTalaAccent() }
            )

            Spacer(modifier = Modifier.height(spacing.xs))

            NrityaStatusBadge(
                text = uiState.academySummaryBadge,
                tone = NrityaStatusTone.Plum,
                bordered = true
            )

            Spacer(modifier = Modifier.height(spacing.sm))

            NrityaCard(contentPadding = PaddingValues(0.dp)) {
                uiState.adminPrivileges.forEachIndexed { index, privilege ->
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(spacing.md)
                    ) {
                        Text(
                            text = privilege.title,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = scheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = privilege.description,
                            style = MaterialTheme.typography.bodySmall,
                            color = scheme.onSurfaceVariant
                        )
                    }

                    if (index < uiState.adminPrivileges.size - 1) {
                        HorizontalDivider(
                            color = extended.cardBorder,
                            thickness = 1.dp,
                            modifier = Modifier.padding(horizontal = spacing.md)
                        )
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
fun AdministratorProfileScreenPreview() {
    NritahubTheme {
        AdministratorProfileContent(
            uiState = AdministratorProfileUiState(),
            onEditProfileClick = {},
            onSignOutClick = {},
            onTabSelect = {}
        )
    }
}
