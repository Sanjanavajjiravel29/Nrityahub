package com.simats.nritahub.ui.batches

import android.content.res.Configuration
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextFieldColors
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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.simats.nritahub.ui.admin.AdminBottomNavigationBar
import com.simats.nritahub.ui.admin.AdminTab
import com.simats.nritahub.ui.components.NrityaCard
import com.simats.nritahub.ui.components.NrityaEmptyState
import com.simats.nritahub.ui.components.NrityaFeedbackBanner
import com.simats.nritahub.ui.components.NrityaLoadingIndicator
import com.simats.nritahub.ui.components.NrityaMiniTalaAccent
import com.simats.nritahub.ui.components.NrityaPrimaryButton
import com.simats.nritahub.ui.components.NrityaRefreshIconButton
import com.simats.nritahub.ui.components.NrityaScheduleCalendarBadge
import com.simats.nritahub.ui.components.NrityaSecondaryButton
import com.simats.nritahub.ui.components.NrityaSectionHeader
import com.simats.nritahub.ui.components.NrityaStatusBadge
import com.simats.nritahub.ui.components.NrityaStatusTone
import com.simats.nritahub.ui.components.NrityaTalaRhythmLine
import com.simats.nritahub.ui.components.NrityaTempleCrestBadge
import com.simats.nritahub.ui.components.NrityaTintedCard
import com.simats.nritahub.ui.theme.NrityaShapeTokens
import com.simats.nritahub.ui.theme.NrityaSpacing
import com.simats.nritahub.ui.theme.NrityaTheme
import com.simats.nritahub.ui.theme.NritahubTheme

@Composable
fun ManageBatchesScreen(
    viewModel: ManageBatchesViewModel = remember { ManageBatchesViewModel() },
    onNavigateToOverview: () -> Unit,
    onNavigateToFees: () -> Unit = {},
    onNavigateToProfile: () -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(uiState.navigationEvent) {
        when (uiState.navigationEvent) {
            ManageBatchesNavigationEvent.NavigateToOverview,
            ManageBatchesNavigationEvent.NavigateBack,
            ManageBatchesNavigationEvent.SaveBatchSuccess -> {
                onNavigateToOverview()
                viewModel.onNavigationHandled()
            }
            ManageBatchesNavigationEvent.NavigateToFees -> {
                onNavigateToFees()
                viewModel.onNavigationHandled()
            }
            ManageBatchesNavigationEvent.NavigateToProfile -> {
                onNavigateToProfile()
                viewModel.onNavigationHandled()
            }
            ManageBatchesNavigationEvent.CreateProfileSuccess -> {
                viewModel.onNavigationHandled()
            }
            ManageBatchesNavigationEvent.None -> {}
        }
    }

    ManageBatchesContent(
        uiState = uiState,
        onModeSelect = viewModel::onBatchModeSelected,
        onSelectedBatchSelect = viewModel::onSelectedBatchChanged,
        onBatchNameChange = viewModel::onBatchNameChanged,
        onDanceStyleSelect = viewModel::onDanceStyleChanged,
        onLevelSelect = viewModel::onLevelChanged,
        onInstructorSelect = viewModel::onInstructorChanged,
        onStudioSelect = viewModel::onStudioChanged,
        onStartTimeSelect = viewModel::onStartTimeChanged,
        onEndTimeSelect = viewModel::onEndTimeChanged,
        onTuitionChange = viewModel::onTuitionChanged,
        onToggleNotify = viewModel::toggleNotifyStudents,
        onToggleDaySelect = viewModel::toggleDay,
        onSaveBatchClick = viewModel::onSaveBatchClicked,
        onToggleCreateStudentForm = viewModel::toggleCreateStudentForm,
        onNewStudentNameChange = viewModel::onNewStudentNameChanged,
        onNewStudentBatchChange = viewModel::onNewStudentBatchChanged,
        onNewStudentUsernameChange = viewModel::onNewStudentUsernameChanged,
        onNewStudentPasswordChange = viewModel::onNewStudentPasswordChanged,
        onCreateStudentSubmit = viewModel::onCreateStudentSubmit,
        onToggleCreateStaffForm = viewModel::toggleCreateStaffForm,
        onNewStaffNameChange = viewModel::onNewStaffNameChanged,
        onNewStaffRoleChange = viewModel::onNewStaffRoleChanged,
        onNewStaffBatchesChange = viewModel::onNewStaffBatchesChanged,
        onNewStaffSalaryChange = viewModel::onNewStaffSalaryChanged,
        onNewStaffUsernameChange = viewModel::onNewStaffUsernameChanged,
        onNewStaffPasswordChange = viewModel::onNewStaffPasswordChanged,
        onCreateStaffSubmit = viewModel::onCreateStaffSubmit,
        onToggleExpandStudent = viewModel::toggleExpandStudent,
        onToggleExpandStaff = viewModel::toggleExpandStaff,
        onTabSelect = viewModel::onTabSelected,
        onBackClick = viewModel::onBackClicked,
        onRefreshUsers = viewModel::fetchUsers,
        onOpenResetPasswordDialog = viewModel::openResetPasswordDialog,
        onResetPasswordInputChange = viewModel::onResetPasswordInputChanged,
        onConfirmResetPassword = viewModel::confirmResetPassword,
        onDismissResetPasswordDialog = viewModel::closeResetPasswordDialog,
        onDismissMessageBanner = viewModel::clearUserManagementMessages,
        onRefreshBatches = viewModel::fetchBatches,
        onToggleCreateBatchMode = viewModel::toggleCreateBatchMode,
        onOpenAssignStudentDialog = viewModel::openAssignStudentDialog,
        onSelectStudentToAssign = viewModel::onSelectStudentToAssign,
        onCloseAssignStudentDialog = viewModel::closeAssignStudentDialog,
        onConfirmAssignStudent = viewModel::confirmAssignStudent,
        onOpenRemoveStudentConfirmDialog = viewModel::openRemoveStudentConfirmDialog,
        onCloseRemoveStudentConfirmDialog = viewModel::closeRemoveStudentConfirmDialog,
        onConfirmRemoveStudent = viewModel::confirmRemoveStudent
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ManageBatchesContent(
    uiState: ManageBatchesUiState,
    onModeSelect: (BatchMode) -> Unit = {},
    onSelectedBatchSelect: (String) -> Unit = {},
    onBatchNameChange: (String) -> Unit = {},
    onDanceStyleSelect: (String) -> Unit = {},
    onLevelSelect: (String) -> Unit = {},
    onInstructorSelect: (String) -> Unit = {},
    onStudioSelect: (String) -> Unit = {},
    onStartTimeSelect: (String) -> Unit = {},
    onEndTimeSelect: (String) -> Unit = {},
    onTuitionChange: (String) -> Unit = {},
    onToggleNotify: () -> Unit = {},
    onToggleDaySelect: (String) -> Unit = {},
    onSaveBatchClick: () -> Unit = {},
    onToggleCreateStudentForm: () -> Unit = {},
    onNewStudentNameChange: (String) -> Unit = {},
    onNewStudentBatchChange: (String) -> Unit = {},
    onNewStudentUsernameChange: (String) -> Unit = {},
    onNewStudentPasswordChange: (String) -> Unit = {},
    onCreateStudentSubmit: () -> Unit = {},
    onToggleCreateStaffForm: () -> Unit = {},
    onNewStaffNameChange: (String) -> Unit = {},
    onNewStaffRoleChange: (String) -> Unit = {},
    onNewStaffBatchesChange: (String) -> Unit = {},
    onNewStaffSalaryChange: (String) -> Unit = {},
    onNewStaffUsernameChange: (String) -> Unit = {},
    onNewStaffPasswordChange: (String) -> Unit = {},
    onCreateStaffSubmit: () -> Unit = {},
    onToggleExpandStudent: (String) -> Unit = {},
    onToggleExpandStaff: (String) -> Unit = {},
    onTabSelect: (AdminTab) -> Unit = {},
    onBackClick: () -> Unit = {},
    onRefreshUsers: () -> Unit = {},
    onOpenResetPasswordDialog: (userId: Int?, userName: String, role: String) -> Unit = { _, _, _ -> },
    onResetPasswordInputChange: (String) -> Unit = {},
    onConfirmResetPassword: () -> Unit = {},
    onDismissResetPasswordDialog: () -> Unit = {},
    onDismissMessageBanner: () -> Unit = {},
    onRefreshBatches: () -> Unit = {},
    onToggleCreateBatchMode: () -> Unit = {},
    onOpenAssignStudentDialog: () -> Unit = {},
    onSelectStudentToAssign: (Int) -> Unit = {},
    onCloseAssignStudentDialog: () -> Unit = {},
    onConfirmAssignStudent: () -> Unit = {},
    onOpenRemoveStudentConfirmDialog: (Int?, String) -> Unit = { _, _ -> },
    onCloseRemoveStudentConfirmDialog: () -> Unit = {},
    onConfirmRemoveStudent: () -> Unit = {}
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
            NrityaTempleCrestBadge(label = "ADMIN OPERATIONS")

            Spacer(modifier = Modifier.height(spacing.sm))

            // Heritage Header Card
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
                            text = "BATCHES · STUDENTS · STAFF",
                            style = MaterialTheme.typography.labelSmall,
                            color = extended.onGoldContainer
                        )
                        Spacer(modifier = Modifier.height(spacing.xxs))
                        Text(
                            text = "Academy Roster & Batches",
                            style = MaterialTheme.typography.headlineMedium,
                            color = scheme.onSurface
                        )
                    }
                    Spacer(modifier = Modifier.width(spacing.sm))
                    NrityaScheduleCalendarBadge(size = 46.dp)
                }

                Spacer(modifier = Modifier.height(spacing.sm))
                NrityaTalaRhythmLine()
            }

            Spacer(modifier = Modifier.height(spacing.md))

            // Mode Toggle Segmented Control Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(spacing.xs)
            ) {
                BatchMode.entries.forEach { mode ->
                    val isSelected = uiState.activeMode == mode
                    val label = when (mode) {
                        BatchMode.BATCHES -> "Batches"
                        BatchMode.STUDENTS -> "Students"
                        BatchMode.STAFF -> "Staff"
                    }

                    Surface(
                        shape = NrityaShapeTokens.CardNested,
                        color = if (isSelected) scheme.primary else scheme.surface,
                        border = BorderStroke(
                            width = 1.dp,
                            color = if (isSelected) scheme.primary else extended.cardBorder
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 44.dp)
                            .clip(NrityaShapeTokens.CardNested)
                            .clickable { onModeSelect(mode) }
                    ) {
                        Box(
                            modifier = Modifier.padding(vertical = 10.dp, horizontal = 4.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = if (isSelected) scheme.onPrimary else scheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(spacing.md))

            if (uiState.userManagementErrorMessage != null) {
                NrityaFeedbackBanner(
                    message = uiState.userManagementErrorMessage.orEmpty(),
                    tone = NrityaStatusTone.Error,
                    actionLabel = "Dismiss",
                    onActionClick = onDismissMessageBanner
                )
                Spacer(modifier = Modifier.height(spacing.sm))
            }

            if (uiState.userManagementSuccessMessage != null) {
                NrityaFeedbackBanner(
                    message = uiState.userManagementSuccessMessage.orEmpty(),
                    tone = NrityaStatusTone.Success,
                    actionLabel = "Dismiss",
                    onActionClick = onDismissMessageBanner
                )
                Spacer(modifier = Modifier.height(spacing.sm))
            }

            when (uiState.activeMode) {
                BatchMode.STUDENTS -> {
                    NrityaSectionHeader(
                        title = "Enrolled Students (${uiState.studentsList.size})",
                        subtitle = "Students can only login using admin-created profiles.",
                        useEditorialSerif = true,
                        trailingContent = {
                            NrityaRefreshIconButton(
                                onClick = onRefreshUsers,
                                contentDescriptionText = "Refresh student roster"
                            )
                        }
                    )
                    Spacer(modifier = Modifier.height(spacing.sm))

                    if (uiState.isUsersLoading) {
                        NrityaLoadingIndicator(
                            message = "Loading student roster from server...",
                            inline = true
                        )
                        Spacer(modifier = Modifier.height(spacing.sm))
                    }

                    if (uiState.createdStudentSuccessName != null) {
                        NrityaFeedbackBanner(
                            message = "Student profile & credentials created for ${uiState.createdStudentSuccessName}! Login status set to Active.",
                            tone = NrityaStatusTone.Success
                        )
                        Spacer(modifier = Modifier.height(spacing.sm))
                    }

                    if (uiState.showCreateStudentForm) {
                        NrityaCard(
                            borderColor = scheme.primary,
                            borderWidth = 1.5.dp
                        ) {
                            Text(
                                text = "Create Student Profile & Issue Credentials",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = scheme.onSurface
                            )
                            Spacer(modifier = Modifier.height(spacing.md))

                            BatchFormField(
                                label = "Student full name",
                                value = uiState.newStudentNameInput,
                                onValueChange = onNewStudentNameChange
                            )
                            BatchFormField(
                                label = "Assign batch",
                                value = uiState.newStudentBatchInput,
                                onValueChange = onNewStudentBatchChange
                            )
                            BatchFormField(
                                label = "Student login username / ID",
                                value = uiState.newStudentUsernameInput,
                                onValueChange = onNewStudentUsernameChange
                            )
                            BatchFormField(
                                label = "Initial login password",
                                value = uiState.newStudentPasswordInput,
                                onValueChange = onNewStudentPasswordChange
                            )

                            Spacer(modifier = Modifier.height(spacing.xs))

                            NrityaPrimaryButton(
                                text = if (uiState.isCreatingUser) "Creating Account..." else "Create Profile & Issue Credentials",
                                onClick = onCreateStudentSubmit,
                                enabled = !uiState.isCreatingUser,
                                isLoading = uiState.isCreatingUser,
                                minHeight = NrityaSpacing.compactButtonHeight,
                                shape = NrityaShapeTokens.ButtonCompact
                            )
                        }

                        Spacer(modifier = Modifier.height(spacing.md))
                    }

                    NrityaCard(contentPadding = PaddingValues(0.dp)) {
                        if (uiState.studentsList.isEmpty() && !uiState.isUsersLoading) {
                            Text(
                                text = "No students loaded yet.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = scheme.onSurfaceVariant,
                                modifier = Modifier.padding(spacing.cardPadding)
                            )
                        } else {
                            uiState.studentsList.forEachIndexed { index, student ->
                                val isExpanded = uiState.expandedStudentId == student.id
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { onToggleExpandStudent(student.id) }
                                        .padding(spacing.md)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(38.dp)
                                                    .clip(CircleShape)
                                                    .background(scheme.primaryContainer),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(
                                                    text = student.initials,
                                                    style = MaterialTheme.typography.labelLarge,
                                                    fontWeight = FontWeight.Bold,
                                                    color = scheme.primary
                                                )
                                            }
                                            Spacer(modifier = Modifier.width(spacing.sm))
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = student.name,
                                                    style = MaterialTheme.typography.titleSmall,
                                                    fontWeight = FontWeight.Bold,
                                                    color = scheme.onSurface
                                                )
                                                Spacer(modifier = Modifier.height(2.dp))
                                                Text(
                                                    text = student.batchName,
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = scheme.onSurfaceVariant
                                                )
                                            }
                                        }

                                        Spacer(modifier = Modifier.width(spacing.xs))

                                        NrityaStatusBadge(
                                            text = if (isExpanded) "Hide" else "Credentials",
                                            tone = if (isExpanded) NrityaStatusTone.Plum else NrityaStatusTone.Success,
                                            bordered = true
                                        )
                                    }

                                    if (isExpanded) {
                                        Spacer(modifier = Modifier.height(spacing.sm))
                                        NrityaTintedCard(
                                            shape = NrityaShapeTokens.Badge,
                                            contentPadding = PaddingValues(spacing.sm)
                                        ) {
                                            Text(
                                                text = "STUDENT LOGIN CREDENTIALS (ADMIN ISSUED)",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = scheme.primary
                                            )
                                            Spacer(modifier = Modifier.height(spacing.xxs))
                                            Text(
                                                text = "Username / ID: ${student.username}",
                                                style = MaterialTheme.typography.bodySmall,
                                                fontWeight = FontWeight.SemiBold,
                                                color = scheme.onPrimaryContainer
                                            )
                                            Spacer(modifier = Modifier.height(2.dp))
                                            Text(
                                                text = "Password: ${student.passwordMasked}",
                                                style = MaterialTheme.typography.bodySmall,
                                                fontWeight = FontWeight.SemiBold,
                                                color = scheme.onPrimaryContainer
                                            )
                                            Spacer(modifier = Modifier.height(spacing.xs))
                                            NrityaSecondaryButton(
                                                text = "Admin Reset Password",
                                                onClick = { onOpenResetPasswordDialog(student.numericId, student.name, "student") },
                                                fillMaxWidth = false,
                                                minHeight = NrityaSpacing.compactButtonHeight,
                                                shape = NrityaShapeTokens.Badge
                                            )
                                        }
                                    }
                                }

                                if (index < uiState.studentsList.size - 1) {
                                    HorizontalDivider(
                                        color = extended.cardBorder,
                                        thickness = 1.dp,
                                        modifier = Modifier.padding(horizontal = spacing.md)
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(spacing.md))

                    NrityaSecondaryButton(
                        text = if (uiState.showCreateStudentForm) "Close Profile Form" else "+ Create New Student Profile",
                        onClick = onToggleCreateStudentForm
                    )
                }

                BatchMode.STAFF -> {
                    NrityaSectionHeader(
                        title = "Academy Staff (${uiState.staffList.size})",
                        subtitle = "Staff roles, assigned batches, and salary information.",
                        useEditorialSerif = true,
                        trailingContent = {
                            NrityaRefreshIconButton(
                                onClick = onRefreshUsers,
                                contentDescriptionText = "Refresh staff roster"
                            )
                        }
                    )
                    Spacer(modifier = Modifier.height(spacing.sm))

                    if (uiState.isUsersLoading) {
                        NrityaLoadingIndicator(
                            message = "Loading staff roster from server...",
                            inline = true
                        )
                        Spacer(modifier = Modifier.height(spacing.sm))
                    }

                    if (uiState.createdStaffSuccessName != null) {
                        NrityaFeedbackBanner(
                            message = "Staff profile & credentials created for ${uiState.createdStaffSuccessName}! Status set to Active.",
                            tone = NrityaStatusTone.Success
                        )
                        Spacer(modifier = Modifier.height(spacing.sm))
                    }

                    if (uiState.showCreateStaffForm) {
                        NrityaCard(
                            borderColor = scheme.primary,
                            borderWidth = 1.5.dp
                        ) {
                            Text(
                                text = "Create Staff Profile & Issue Credentials",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = scheme.onSurface
                            )
                            Spacer(modifier = Modifier.height(spacing.md))

                            BatchFormField("Staff full name", uiState.newStaffNameInput, onNewStaffNameChange)
                            BatchFormField("Staff role / designation", uiState.newStaffRoleInput, onNewStaffRoleChange)
                            BatchFormField("Assigned batches", uiState.newStaffBatchesInput, onNewStaffBatchesChange)
                            BatchFormField("Monthly salary payout", uiState.newStaffSalaryInput, onNewStaffSalaryChange)
                            BatchFormField("Staff login username / ID", uiState.newStaffUsernameInput, onNewStaffUsernameChange)
                            BatchFormField("Initial login password", uiState.newStaffPasswordInput, onNewStaffPasswordChange)

                            Spacer(modifier = Modifier.height(spacing.xs))

                            NrityaPrimaryButton(
                                text = if (uiState.isCreatingUser) "Creating Account..." else "Create Staff Profile & Issue Credentials",
                                onClick = onCreateStaffSubmit,
                                enabled = !uiState.isCreatingUser,
                                isLoading = uiState.isCreatingUser,
                                minHeight = NrityaSpacing.compactButtonHeight,
                                shape = NrityaShapeTokens.ButtonCompact
                            )
                        }

                        Spacer(modifier = Modifier.height(spacing.md))
                    }

                    NrityaCard(contentPadding = PaddingValues(0.dp)) {
                        if (uiState.staffList.isEmpty() && !uiState.isUsersLoading) {
                            Text(
                                text = "No staff records loaded yet.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = scheme.onSurfaceVariant,
                                modifier = Modifier.padding(spacing.cardPadding)
                            )
                        } else {
                            uiState.staffList.forEachIndexed { index, staff ->
                                val isExpanded = uiState.expandedStaffId == staff.id
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { onToggleExpandStaff(staff.id) }
                                        .padding(spacing.md)
                                ) {
                                    FlowRow(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalArrangement = Arrangement.spacedBy(spacing.xs),
                                        itemVerticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = staff.name,
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = scheme.onSurface
                                        )
                                        NrityaStatusBadge(
                                            text = if (isExpanded) "Hide Credentials" else "${staff.monthlySalary} · Credentials",
                                            tone = NrityaStatusTone.Plum
                                        )
                                    }

                                    Spacer(modifier = Modifier.height(spacing.xxs))

                                    Text(
                                        text = "${staff.role} · Batches: ${staff.assignedBatches}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = scheme.onSurfaceVariant
                                    )

                                    if (isExpanded) {
                                        Spacer(modifier = Modifier.height(spacing.sm))
                                        NrityaTintedCard(
                                            shape = NrityaShapeTokens.Badge,
                                            contentPadding = PaddingValues(spacing.sm)
                                        ) {
                                            Text(
                                                text = "STAFF LOGIN CREDENTIALS",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = scheme.primary
                                            )
                                            Spacer(modifier = Modifier.height(spacing.xxs))
                                            Text(
                                                text = "Username / ID: ${staff.username}",
                                                style = MaterialTheme.typography.bodySmall,
                                                fontWeight = FontWeight.SemiBold,
                                                color = scheme.onPrimaryContainer
                                            )
                                            Spacer(modifier = Modifier.height(2.dp))
                                            Text(
                                                text = "Password: ${staff.passwordMasked}",
                                                style = MaterialTheme.typography.bodySmall,
                                                fontWeight = FontWeight.SemiBold,
                                                color = scheme.onPrimaryContainer
                                            )
                                            Spacer(modifier = Modifier.height(spacing.xs))
                                            NrityaSecondaryButton(
                                                text = "Admin Reset Password",
                                                onClick = { onOpenResetPasswordDialog(staff.numericId, staff.name, "instructor") },
                                                fillMaxWidth = false,
                                                minHeight = NrityaSpacing.compactButtonHeight,
                                                shape = NrityaShapeTokens.Badge
                                            )
                                        }
                                    }
                                }

                                if (index < uiState.staffList.size - 1) {
                                    HorizontalDivider(
                                        color = extended.cardBorder,
                                        thickness = 1.dp,
                                        modifier = Modifier.padding(horizontal = spacing.md)
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(spacing.md))

                    NrityaSecondaryButton(
                        text = if (uiState.showCreateStaffForm) "Close Staff Form" else "+ Create New Staff Profile",
                        onClick = onToggleCreateStaffForm
                    )
                }

                BatchMode.BATCHES -> {
                    var batchDropdownExpanded by remember { mutableStateOf(false) }
                    var danceStyleExpanded by remember { mutableStateOf(false) }
                    var levelExpanded by remember { mutableStateOf(false) }
                    var instructorExpanded by remember { mutableStateOf(false) }
                    var studioExpanded by remember { mutableStateOf(false) }
                    var startTimeExpanded by remember { mutableStateOf(false) }
                    var endTimeExpanded by remember { mutableStateOf(false) }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (uiState.isCreateBatchMode) "Create New Batch" else "Selected batch",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = scheme.onSurface
                        )

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            NrityaRefreshIconButton(
                                onClick = onRefreshBatches,
                                contentDescriptionText = "Refresh batches"
                            )
                            Spacer(modifier = Modifier.width(spacing.xxs))
                            Surface(
                                shape = NrityaShapeTokens.Pill,
                                color = if (uiState.isCreateBatchMode) scheme.primary else scheme.primaryContainer,
                                modifier = Modifier
                                    .defaultMinSize(minHeight = 38.dp)
                                    .clip(NrityaShapeTokens.Pill)
                                    .clickable { onToggleCreateBatchMode() }
                            ) {
                                Box(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = if (uiState.isCreateBatchMode) "View Batches" else "+ New Batch",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = if (uiState.isCreateBatchMode) scheme.onPrimary else scheme.onPrimaryContainer
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(spacing.xs))

                    if (uiState.isBatchesLoading) {
                        NrityaLoadingIndicator(
                            message = "Loading academy batches...",
                            inline = true
                        )
                        Spacer(modifier = Modifier.height(spacing.xs))
                    }

                    if (!uiState.isCreateBatchMode) {
                        BatchDropdownSelector(
                            selectedValue = uiState.selectedBatchName,
                            options = uiState.batchOptions,
                            expanded = batchDropdownExpanded,
                            onExpandedChange = { batchDropdownExpanded = it },
                            onSelect = onSelectedBatchSelect
                        )

                        Spacer(modifier = Modifier.height(spacing.xs))

                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(spacing.xs),
                            verticalArrangement = Arrangement.spacedBy(spacing.xxs)
                        ) {
                            NrityaStatusBadge(
                                text = uiState.statusBadge,
                                tone = NrityaStatusTone.Success,
                                bordered = true
                            )
                            NrityaStatusBadge(
                                text = uiState.enrollmentBadge,
                                tone = NrityaStatusTone.Plum
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(spacing.md))

                    BatchFormField(
                        label = "Batch name",
                        value = uiState.batchNameInput,
                        onValueChange = onBatchNameChange
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(spacing.sm)
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Dance style",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = scheme.onSurface
                            )
                            Spacer(modifier = Modifier.height(spacing.xxs))
                            BatchDropdownSelector(
                                selectedValue = uiState.danceStyle,
                                options = uiState.danceStyleOptions,
                                expanded = danceStyleExpanded,
                                onExpandedChange = { danceStyleExpanded = it },
                                onSelect = onDanceStyleSelect
                            )
                        }

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Level",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = scheme.onSurface
                            )
                            Spacer(modifier = Modifier.height(spacing.xxs))
                            BatchDropdownSelector(
                                selectedValue = uiState.level,
                                options = uiState.levelOptions,
                                expanded = levelExpanded,
                                onExpandedChange = { levelExpanded = it },
                                onSelect = onLevelSelect
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(spacing.sm))

                    Text(
                        text = "Assigned instructor",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = scheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(spacing.xxs))
                    BatchDropdownSelector(
                        selectedValue = uiState.instructor,
                        options = uiState.instructorOptions,
                        expanded = instructorExpanded,
                        onExpandedChange = { instructorExpanded = it },
                        onSelect = onInstructorSelect
                    )

                    Spacer(modifier = Modifier.height(spacing.sm))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(spacing.sm)
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Capacity",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = scheme.onSurface
                            )
                            Spacer(modifier = Modifier.height(spacing.xxs))
                            NrityaCard(
                                shape = NrityaShapeTokens.Badge,
                                contentPadding = PaddingValues(14.dp)
                            ) {
                                Text(
                                    text = uiState.capacity,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = scheme.onSurface
                                )
                            }
                        }

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Studio",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = scheme.onSurface
                            )
                            Spacer(modifier = Modifier.height(spacing.xxs))
                            BatchDropdownSelector(
                                selectedValue = uiState.studio,
                                options = uiState.studioOptions,
                                expanded = studioExpanded,
                                onExpandedChange = { studioExpanded = it },
                                onSelect = onStudioSelect
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(spacing.xl))

                    NrityaSectionHeader(
                        title = "Weekly meeting schedule",
                        useEditorialSerif = true,
                        trailingContent = { NrityaMiniTalaAccent() }
                    )

                    Spacer(modifier = Modifier.height(spacing.sm))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        uiState.allWeekDays.forEach { day ->
                            val isSelected = uiState.selectedDays.contains(day)
                            Surface(
                                shape = NrityaShapeTokens.Badge,
                                color = if (isSelected) scheme.primary else scheme.surface,
                                border = BorderStroke(
                                    width = 1.dp,
                                    color = if (isSelected) scheme.primary else extended.cardBorder
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .defaultMinSize(minHeight = 40.dp)
                                    .clip(NrityaShapeTokens.Badge)
                                    .clickable { onToggleDaySelect(day) }
                            ) {
                                Box(
                                    modifier = Modifier.padding(vertical = 8.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = if (isSelected) "$day ✓" else day,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isSelected) scheme.onPrimary else scheme.onSurface
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(spacing.sm))

                    NrityaCard {
                        Text(
                            text = "Same time on all selected days",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = scheme.onSurface
                        )

                        Spacer(modifier = Modifier.height(spacing.sm))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(spacing.sm)
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Start time",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = scheme.onSurfaceVariant
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                BatchTimeDropdown(
                                    selectedTime = uiState.startTime,
                                    timeOptions = uiState.timeOptions,
                                    expanded = startTimeExpanded,
                                    onExpandedChange = { startTimeExpanded = it },
                                    onSelect = onStartTimeSelect
                                )
                            }

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "End time",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = scheme.onSurfaceVariant
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                BatchTimeDropdown(
                                    selectedTime = uiState.endTime,
                                    timeOptions = uiState.timeOptions,
                                    expanded = endTimeExpanded,
                                    onExpandedChange = { endTimeExpanded = it },
                                    onSelect = onEndTimeSelect
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(spacing.sm))

                        Text(
                            text = uiState.timezoneNote,
                            style = MaterialTheme.typography.labelSmall,
                            color = scheme.onSurfaceVariant
                        )
                    }

                    Spacer(modifier = Modifier.height(spacing.md))

                    BatchFormField(
                        label = "Monthly tuition",
                        value = uiState.monthlyTuition,
                        onValueChange = onTuitionChange
                    )

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 48.dp)
                            .clip(NrityaShapeTokens.Badge)
                            .clickable { onToggleNotify() }
                            .padding(vertical = spacing.xs)
                    ) {
                        Canvas(modifier = Modifier.size(22.dp)) {
                            val r = size.width / 2
                            if (uiState.notifyStudentsChecked) {
                                drawCircle(color = extended.success, radius = r)
                                drawPath(
                                    path = Path().apply {
                                        moveTo(r * 0.5f, r)
                                        lineTo(r * 0.85f, r * 1.35f)
                                        lineTo(r * 1.5f, r * 0.65f)
                                    },
                                    color = extended.onSuccess,
                                    style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round)
                                )
                            } else {
                                drawCircle(
                                    color = extended.cardBorder,
                                    radius = r,
                                    style = Stroke(width = 1.6.dp.toPx())
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(spacing.sm))

                        Text(
                            text = "Notify students and linked parents of changes",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.SemiBold,
                            color = scheme.onSurface
                        )
                    }

                    Spacer(modifier = Modifier.height(spacing.sm))

                    NrityaTintedCard(
                        shape = NrityaShapeTokens.CardNested,
                        contentPadding = PaddingValues(spacing.md)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(CircleShape)
                                    .background(scheme.surface),
                                contentAlignment = Alignment.Center
                            ) {
                                Canvas(modifier = Modifier.size(14.dp)) {
                                    val w = size.width
                                    val h = size.height
                                    drawPath(
                                        path = Path().apply {
                                            addRoundRect(
                                                RoundRect(
                                                    rect = Rect(0f, h * 0.2f, w, h),
                                                    cornerRadius = CornerRadius(3f, 3f)
                                                )
                                            )
                                        },
                                        color = scheme.primary,
                                        style = Stroke(width = 1.6.dp.toPx())
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.width(spacing.sm))

                            Text(
                                text = if (uiState.isSaved) "Batch and schedule saved successfully!" else uiState.conflictNotice,
                                style = MaterialTheme.typography.bodySmall,
                                color = scheme.onPrimaryContainer
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(spacing.lg))

                    NrityaPrimaryButton(
                        text = when {
                            uiState.isSavingBatch -> "Saving..."
                            uiState.isCreateBatchMode -> "Create Batch & Schedule"
                            uiState.isSaved -> "Saved ✓"
                            else -> "Save batch & schedule"
                        },
                        onClick = onSaveBatchClick,
                        enabled = !uiState.isSavingBatch,
                        isLoading = uiState.isSavingBatch,
                        leadingContent = if (!uiState.isSavingBatch) {
                            {
                                Canvas(modifier = Modifier.size(15.dp)) {
                                    val w = size.width
                                    val h = size.height
                                    val stroke = 2.dp.toPx()
                                    drawLine(color = scheme.onPrimary, start = Offset(0f, h * 0.55f), end = Offset(w * 0.38f, h * 0.9f), strokeWidth = stroke, cap = StrokeCap.Round)
                                    drawLine(color = scheme.onPrimary, start = Offset(w * 0.38f, h * 0.9f), end = Offset(w, h * 0.15f), strokeWidth = stroke, cap = StrokeCap.Round)
                                }
                                Spacer(modifier = Modifier.width(spacing.xs))
                            }
                        } else {
                            null
                        }
                    )

                    if (!uiState.isCreateBatchMode) {
                        Spacer(modifier = Modifier.height(spacing.xl))

                        NrityaSectionHeader(
                            title = "Batch Enrolled Students",
                            subtitle = "${uiState.batchRosterStudents.size} students currently assigned",
                            useEditorialSerif = true,
                            trailingContent = {
                                NrityaSecondaryButton(
                                    text = "+ Assign Student",
                                    onClick = onOpenAssignStudentDialog,
                                    fillMaxWidth = false,
                                    minHeight = 36.dp,
                                    shape = NrityaShapeTokens.Pill
                                )
                            }
                        )

                        Spacer(modifier = Modifier.height(spacing.sm))

                        if (uiState.isRosterLoading) {
                            NrityaLoadingIndicator(
                                message = "Loading batch students...",
                                inline = true
                            )
                        } else if (uiState.batchRosterStudents.isEmpty()) {
                            NrityaEmptyState(
                                title = "No students enrolled yet",
                                description = "Tap '+ Assign Student' above to enroll a student into this batch."
                            )
                        } else {
                            NrityaCard(contentPadding = PaddingValues(0.dp)) {
                                uiState.batchRosterStudents.forEachIndexed { index, student ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .defaultMinSize(minHeight = 56.dp)
                                            .padding(spacing.md),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(38.dp)
                                                    .clip(CircleShape)
                                                    .background(scheme.primaryContainer),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(
                                                    text = student.initials,
                                                    style = MaterialTheme.typography.labelLarge,
                                                    fontWeight = FontWeight.Bold,
                                                    color = scheme.primary
                                                )
                                            }
                                            Spacer(modifier = Modifier.width(spacing.sm))
                                            Column {
                                                Text(
                                                    text = student.name,
                                                    style = MaterialTheme.typography.titleSmall,
                                                    fontWeight = FontWeight.SemiBold,
                                                    color = scheme.onSurface
                                                )
                                                Text(
                                                    text = student.attendanceSummary ?: student.username,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = scheme.onSurfaceVariant
                                                )
                                            }
                                        }

                                        Spacer(modifier = Modifier.width(spacing.xs))

                                        NrityaSecondaryButton(
                                            text = "Remove",
                                            onClick = { onOpenRemoveStudentConfirmDialog(student.numericId, student.name) },
                                            fillMaxWidth = false,
                                            contentColor = extended.error,
                                            borderColor = extended.errorBorder,
                                            minHeight = 36.dp,
                                            shape = NrityaShapeTokens.Badge
                                        )
                                    }

                                    if (index < uiState.batchRosterStudents.size - 1) {
                                        HorizontalDivider(
                                            color = extended.cardBorder,
                                            thickness = 1.dp,
                                            modifier = Modifier.padding(horizontal = spacing.md)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (uiState.showAssignStudentDialog) {
        AlertDialog(
            onDismissRequest = onCloseAssignStudentDialog,
            containerColor = scheme.surface,
            shape = NrityaShapeTokens.CardDefault,
            title = {
                Text(
                    text = "Assign Student to ${uiState.selectedBatchName}",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = scheme.onSurface
                )
            },
            text = {
                Column {
                    Text(
                        text = "Select an academy student to enroll into this batch roster:",
                        style = MaterialTheme.typography.bodySmall,
                        color = scheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(spacing.sm))

                    val allStudents = uiState.studentsList
                    if (allStudents.isEmpty()) {
                        Text(
                            text = "No students available. Please create a student first.",
                            style = MaterialTheme.typography.bodySmall,
                            color = scheme.onSurfaceVariant
                        )
                    } else {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(220.dp)
                                .verticalScroll(rememberScrollState()),
                            verticalArrangement = Arrangement.spacedBy(spacing.xs)
                        ) {
                            allStudents.forEach { student ->
                                val isSelected = uiState.selectedStudentIdToAssign == student.numericId
                                NrityaCard(
                                    onClick = { student.numericId?.let { onSelectStudentToAssign(it) } },
                                    containerColor = if (isSelected) scheme.primaryContainer else extended.warmSurface,
                                    borderColor = if (isSelected) scheme.primary else extended.cardBorder,
                                    borderWidth = if (isSelected) 1.5.dp else 1.dp,
                                    shape = NrityaShapeTokens.Badge,
                                    contentPadding = PaddingValues(spacing.sm)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = student.name,
                                                style = MaterialTheme.typography.bodySmall,
                                                fontWeight = FontWeight.SemiBold,
                                                color = if (isSelected) scheme.onPrimaryContainer else scheme.onSurface
                                            )
                                            Text(
                                                text = "Current: ${student.batchName}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = scheme.onSurfaceVariant
                                            )
                                        }
                                        if (isSelected) {
                                            NrityaStatusBadge(
                                                text = "✓ Selected",
                                                tone = NrityaStatusTone.Plum
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    if (uiState.assignStudentError != null) {
                        Spacer(modifier = Modifier.height(spacing.xs))
                        Text(
                            text = uiState.assignStudentError.orEmpty(),
                            color = extended.error,
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            },
            confirmButton = {
                NrityaPrimaryButton(
                    text = if (uiState.isAssigningStudent) "Enrolling..." else "Confirm Enrollment",
                    onClick = onConfirmAssignStudent,
                    enabled = !uiState.isAssigningStudent && uiState.selectedStudentIdToAssign != null,
                    isLoading = uiState.isAssigningStudent,
                    fillMaxWidth = false,
                    minHeight = NrityaSpacing.compactButtonHeight,
                    shape = NrityaShapeTokens.ButtonCompact
                )
            },
            dismissButton = {
                NrityaSecondaryButton(
                    text = "Cancel",
                    onClick = onCloseAssignStudentDialog,
                    fillMaxWidth = false,
                    minHeight = NrityaSpacing.compactButtonHeight,
                    shape = NrityaShapeTokens.ButtonCompact
                )
            }
        )
    }

    if (uiState.showRemoveStudentConfirmDialog) {
        AlertDialog(
            onDismissRequest = onCloseRemoveStudentConfirmDialog,
            containerColor = scheme.surface,
            shape = NrityaShapeTokens.CardDefault,
            title = {
                Text(
                    text = "Remove Student from Batch?",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = scheme.onSurface
                )
            },
            text = {
                Column {
                    Text(
                        text = "Are you sure you want to remove ${uiState.studentToRemoveName} from ${uiState.selectedBatchName}?",
                        style = MaterialTheme.typography.bodyMedium,
                        color = scheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(spacing.xxs))
                    Text(
                        text = "The student will be unenrolled from this batch. Their user account and attendance history will remain safe.",
                        style = MaterialTheme.typography.bodySmall,
                        color = scheme.onSurfaceVariant
                    )
                }
            },
            confirmButton = {
                NrityaPrimaryButton(
                    text = if (uiState.isRemovingStudent) "Removing..." else "Remove Student",
                    onClick = onConfirmRemoveStudent,
                    enabled = !uiState.isRemovingStudent,
                    isLoading = uiState.isRemovingStudent,
                    fillMaxWidth = false,
                    containerColor = extended.error,
                    contentColor = extended.onError,
                    minHeight = NrityaSpacing.compactButtonHeight,
                    shape = NrityaShapeTokens.ButtonCompact
                )
            },
            dismissButton = {
                NrityaSecondaryButton(
                    text = "Cancel",
                    onClick = onCloseRemoveStudentConfirmDialog,
                    fillMaxWidth = false,
                    minHeight = NrityaSpacing.compactButtonHeight,
                    shape = NrityaShapeTokens.ButtonCompact
                )
            }
        )
    }

    if (uiState.showResetPasswordDialog) {
        AlertDialog(
            onDismissRequest = onDismissResetPasswordDialog,
            containerColor = scheme.surface,
            shape = NrityaShapeTokens.CardDefault,
            title = {
                Text(
                    text = "Reset User Password",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = scheme.onSurface
                )
            },
            text = {
                Column {
                    Text(
                        text = "Reset password for ${uiState.resetTargetUserName} (${uiState.resetTargetUserRole.replaceFirstChar { it.uppercase() }}).",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = scheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(spacing.xxs))
                    Text(
                        text = "All active authentication tokens for this user will be revoked immediately.",
                        style = MaterialTheme.typography.bodySmall,
                        color = scheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(spacing.sm))
                    BatchFormField(
                        label = "New Password (min 8 characters)",
                        value = uiState.newPasswordInput,
                        onValueChange = onResetPasswordInputChange
                    )
                    if (uiState.resetPasswordError != null) {
                        Text(
                            text = uiState.resetPasswordError.orEmpty(),
                            color = extended.error,
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            },
            confirmButton = {
                NrityaPrimaryButton(
                    text = if (uiState.isResettingPassword) "Resetting..." else "Confirm Reset",
                    onClick = onConfirmResetPassword,
                    enabled = !uiState.isResettingPassword && uiState.newPasswordInput.length >= 8,
                    isLoading = uiState.isResettingPassword,
                    fillMaxWidth = false,
                    minHeight = NrityaSpacing.compactButtonHeight,
                    shape = NrityaShapeTokens.ButtonCompact
                )
            },
            dismissButton = {
                NrityaSecondaryButton(
                    text = "Cancel",
                    onClick = onDismissResetPasswordDialog,
                    fillMaxWidth = false,
                    minHeight = NrityaSpacing.compactButtonHeight,
                    shape = NrityaShapeTokens.ButtonCompact
                )
            }
        )
    }
}

@Composable
private fun batchFieldColors(): TextFieldColors {
    val scheme = MaterialTheme.colorScheme
    val extended = NrityaTheme.colors
    return OutlinedTextFieldDefaults.colors(
        focusedContainerColor = scheme.surface,
        unfocusedContainerColor = scheme.surface,
        focusedTextColor = scheme.onSurface,
        unfocusedTextColor = scheme.onSurface,
        focusedBorderColor = scheme.primary,
        unfocusedBorderColor = extended.cardBorder,
        cursorColor = scheme.primary
    )
}

@Composable
private fun BatchFormField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    val spacing = NrityaTheme.spacing

    Text(
        text = label,
        style = MaterialTheme.typography.labelMedium,
        fontWeight = FontWeight.Bold,
        color = scheme.onSurface
    )
    Spacer(modifier = Modifier.height(spacing.xxs))
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        singleLine = true,
        shape = NrityaShapeTokens.Badge,
        colors = batchFieldColors(),
        modifier = Modifier.fillMaxWidth()
    )
    Spacer(modifier = Modifier.height(spacing.sm))
}

@Composable
private fun BatchDropdownSelector(
    selectedValue: String,
    options: List<String>,
    expanded: Boolean,
    onExpandedChange: (Boolean) -> Unit,
    onSelect: (String) -> Unit
) {
    val scheme = MaterialTheme.colorScheme

    Box(modifier = Modifier.fillMaxWidth()) {
        NrityaCard(
            onClick = { onExpandedChange(true) },
            shape = NrityaShapeTokens.Badge,
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = selectedValue,
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.SemiBold,
                    color = scheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Canvas(modifier = Modifier.size(10.dp)) {
                    val stroke = 1.6.dp.toPx()
                    drawLine(
                        color = scheme.primary,
                        start = Offset(0f, size.height * 0.3f),
                        end = Offset(size.width * 0.5f, size.height * 0.8f),
                        strokeWidth = stroke,
                        cap = StrokeCap.Round
                    )
                    drawLine(
                        color = scheme.primary,
                        start = Offset(size.width * 0.5f, size.height * 0.8f),
                        end = Offset(size.width, size.height * 0.3f),
                        strokeWidth = stroke,
                        cap = StrokeCap.Round
                    )
                }
            }
        }

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { onExpandedChange(false) },
            containerColor = scheme.surface
        ) {
            options.forEach { option ->
                DropdownMenuItem(
                    text = {
                        Text(
                            text = option,
                            style = MaterialTheme.typography.bodySmall,
                            color = scheme.onSurface
                        )
                    },
                    colors = MenuDefaults.itemColors(textColor = scheme.onSurface),
                    onClick = {
                        onSelect(option)
                        onExpandedChange(false)
                    }
                )
            }
        }
    }
}

@Composable
private fun BatchTimeDropdown(
    selectedTime: String,
    timeOptions: List<String>,
    expanded: Boolean,
    onExpandedChange: (Boolean) -> Unit,
    onSelect: (String) -> Unit
) {
    val scheme = MaterialTheme.colorScheme

    Box(modifier = Modifier.fillMaxWidth()) {
        NrityaCard(
            onClick = { onExpandedChange(true) },
            shape = NrityaShapeTokens.Badge,
            contentPadding = PaddingValues(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = selectedTime,
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Medium,
                    color = scheme.onSurface
                )
                Canvas(modifier = Modifier.size(14.dp)) {
                    drawCircle(
                        color = scheme.primary,
                        radius = size.width / 2f,
                        style = Stroke(width = 1.5.dp.toPx())
                    )
                    drawLine(
                        color = scheme.primary,
                        start = Offset(size.width / 2f, size.height / 2f),
                        end = Offset(size.width / 2f, size.height * 0.2f),
                        strokeWidth = 1.5.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                    drawLine(
                        color = scheme.primary,
                        start = Offset(size.width / 2f, size.height / 2f),
                        end = Offset(size.width * 0.75f, size.height / 2f),
                        strokeWidth = 1.5.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                }
            }
        }

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { onExpandedChange(false) },
            containerColor = scheme.surface
        ) {
            timeOptions.forEach { option ->
                DropdownMenuItem(
                    text = {
                        Text(
                            text = option,
                            style = MaterialTheme.typography.bodySmall,
                            color = scheme.onSurface
                        )
                    },
                    colors = MenuDefaults.itemColors(textColor = scheme.onSurface),
                    onClick = {
                        onSelect(option)
                        onExpandedChange(false)
                    }
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Preview(showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
fun ManageBatchesScreenPreview() {
    NritahubTheme {
        ManageBatchesContent(
            uiState = ManageBatchesUiState(),
            onModeSelect = {},
            onSelectedBatchSelect = {},
            onBatchNameChange = {},
            onDanceStyleSelect = {},
            onLevelSelect = {},
            onInstructorSelect = {},
            onStudioSelect = {},
            onStartTimeSelect = {},
            onEndTimeSelect = {},
            onTuitionChange = {},
            onToggleNotify = {},
            onToggleDaySelect = {},
            onSaveBatchClick = {},
            onTabSelect = {},
            onBackClick = {}
        )
    }
}
