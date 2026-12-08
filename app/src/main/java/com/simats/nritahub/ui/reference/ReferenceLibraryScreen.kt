package com.simats.nritahub.ui.reference

import android.content.res.Configuration
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.simats.nritahub.data.remote.dto.ReferenceVideoDto
import com.simats.nritahub.ui.components.NrityaCard
import com.simats.nritahub.ui.components.NrityaEmptyState
import com.simats.nritahub.ui.components.NrityaFeedbackBanner
import com.simats.nritahub.ui.components.NrityaLoadingIndicator
import com.simats.nritahub.ui.components.NrityaPrimaryButton
import com.simats.nritahub.ui.components.NrityaRefreshIconButton
import com.simats.nritahub.ui.components.NrityaSecondaryButton
import com.simats.nritahub.ui.components.NrityaSectionHeader
import com.simats.nritahub.ui.components.NrityaStageTheatreBadge
import com.simats.nritahub.ui.components.NrityaStatusBadge
import com.simats.nritahub.ui.components.NrityaStatusTone
import com.simats.nritahub.ui.components.NrityaTalaRhythmLine
import com.simats.nritahub.ui.components.NrityaTintedCard
import com.simats.nritahub.ui.components.NrityaTopBar
import com.simats.nritahub.ui.review.SubmissionVideoPlayer
import com.simats.nritahub.ui.theme.NrityaShapeTokens
import com.simats.nritahub.ui.theme.NrityaSpacing
import com.simats.nritahub.ui.theme.NrityaTheme
import com.simats.nritahub.ui.theme.NritahubTheme

@Composable
fun ReferenceLibraryScreen(
    viewModel: ReferenceLibraryViewModel = remember { ReferenceLibraryViewModel() },
    onBackToPrevious: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current

    val videoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            viewModel.onFilePicked(context, uri)
        }
    }

    LaunchedEffect(uiState.navigationEvent) {
        when (uiState.navigationEvent) {
            ReferenceLibraryNavigationEvent.NavigateBack -> {
                onBackToPrevious()
                viewModel.onNavigationHandled()
            }
            ReferenceLibraryNavigationEvent.None -> {}
        }
    }

    ReferenceLibraryContent(
        uiState = uiState,
        onBackClick = viewModel::onBackClicked,
        onSelectCategory = viewModel::setCategoryFilter,
        onSelectReference = viewModel::selectReference,
        onOpenUploadDialog = viewModel::openUploadDialog,
        onOpenEditDialog = viewModel::openEditDialog,
        onToggleStatus = viewModel::toggleReferenceActiveStatus,
        onDeleteReference = viewModel::deleteReference,
        onRetryClick = { viewModel.loadReferences(uiState.selectedCategory) }
    )

    if (uiState.showUploadDialog) {
        UploadReferenceDialog(
            uiState = uiState,
            onDismiss = viewModel::dismissUploadDialog,
            onConfirm = { viewModel.uploadReference(context) },
            onPickVideo = { videoPickerLauncher.launch("video/*") },
            onTitleChange = viewModel::onFormTitleChange,
            onCategoryChange = viewModel::onFormCategoryChange,
            onDescriptionChange = viewModel::onFormDescriptionChange,
            onSollukattuChange = viewModel::onFormSollukattuChange,
            onDifficultyChange = viewModel::onFormDifficultyChange,
            onBatchChange = viewModel::onFormBatchChange
        )
    }

    if (uiState.showEditDialog && uiState.referenceToEdit != null) {
        EditReferenceDialog(
            uiState = uiState,
            reference = uiState.referenceToEdit!!,
            onDismiss = viewModel::dismissEditDialog,
            onConfirm = viewModel::updateReference,
            onTitleChange = viewModel::onFormTitleChange,
            onCategoryChange = viewModel::onFormCategoryChange,
            onDescriptionChange = viewModel::onFormDescriptionChange,
            onSollukattuChange = viewModel::onFormSollukattuChange,
            onDifficultyChange = viewModel::onFormDifficultyChange,
            onStatusChange = viewModel::onFormStatusChange
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ReferenceLibraryContent(
    uiState: ReferenceLibraryUiState,
    onBackClick: () -> Unit,
    onSelectCategory: (String) -> Unit,
    onSelectReference: (Int) -> Unit,
    onOpenUploadDialog: () -> Unit,
    onOpenEditDialog: (ReferenceVideoDto) -> Unit,
    onToggleStatus: (ReferenceVideoDto) -> Unit,
    onDeleteReference: (Int) -> Unit,
    onRetryClick: () -> Unit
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
                    if (uiState.userRole != "student") {
                        NrityaPrimaryButton(
                            text = "+ Add Demo",
                            onClick = onOpenUploadDialog,
                            fillMaxWidth = false,
                            minHeight = NrityaSpacing.compactButtonHeight,
                            shape = NrityaShapeTokens.Pill
                        )
                        Spacer(modifier = Modifier.width(spacing.xxs))
                    }
                    NrityaRefreshIconButton(
                        onClick = onRetryClick,
                        contentDescriptionText = "Refresh reference library"
                    )
                }
            )

            Spacer(modifier = Modifier.height(spacing.sm))

            // Heritage Title Card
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
                            text = "CHOREOGRAPHY & ADAVU ARCHIVE",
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
                    NrityaStageTheatreBadge(size = 50.dp)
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

            Spacer(modifier = Modifier.height(spacing.md))

            // Success banner
            if (uiState.successMessage != null) {
                NrityaFeedbackBanner(
                    message = uiState.successMessage,
                    tone = NrityaStatusTone.Success
                )
                Spacer(modifier = Modifier.height(spacing.md))
            }

            // Error banner
            if (uiState.errorMessage != null) {
                NrityaFeedbackBanner(
                    message = uiState.errorMessage,
                    tone = NrityaStatusTone.Error,
                    actionLabel = "Retry",
                    onActionClick = onRetryClick
                )
                Spacer(modifier = Modifier.height(spacing.md))
            }

            // Filter Categories Horizontal Scroll
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(bottom = spacing.md),
                horizontalArrangement = Arrangement.spacedBy(spacing.xs)
            ) {
                uiState.categories.forEach { cat ->
                    val isSelected = uiState.selectedCategory.equals(cat, ignoreCase = true)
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
                            .clickable { onSelectCategory(cat) }
                    ) {
                        Box(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = cat,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = if (isSelected) scheme.onPrimary else scheme.onSurface
                            )
                        }
                    }
                }
            }

            // Loading spinner
            if (uiState.isLoading) {
                NrityaLoadingIndicator(message = "Loading reference videos...")
                Spacer(modifier = Modifier.height(spacing.md))
            }

            // Featured / Selected Video Player Card
            val selected = uiState.selectedReference
            if (selected != null) {
                NrityaCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = selected.title,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = scheme.onSurface
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            val batchTag = if (!selected.batchName.isNullOrBlank()) {
                                " · ${selected.batchName}"
                            } else {
                                " · Foundation (Common)"
                            }
                            Text(
                                text = "${selected.category} · ${selected.difficultyLevel ?: "Beginner"}$batchTag",
                                style = MaterialTheme.typography.labelMedium,
                                color = extended.onGoldContainer
                            )
                        }

                        Spacer(modifier = Modifier.width(spacing.xs))

                        val isActive = selected.status.equals("Active", ignoreCase = true)
                        NrityaStatusBadge(
                            text = selected.status,
                            tone = if (isActive) NrityaStatusTone.Success else NrityaStatusTone.Error,
                            bordered = true
                        )
                    }

                    Spacer(modifier = Modifier.height(spacing.sm))

                    // Video Player (TextureView)
                    SubmissionVideoPlayer(
                        videoUrl = selected.videoFullUrl ?: selected.videoPath,
                        fileName = selected.videoFilename ?: selected.title
                    )

                    Spacer(modifier = Modifier.height(spacing.sm))

                    // Sollukattu Rhythm Guide Box (if provided)
                    if (!selected.sollukattu.isNullOrBlank()) {
                        NrityaTintedCard(
                            shape = NrityaShapeTokens.CardNested,
                            contentPadding = PaddingValues(spacing.sm)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(28.dp)
                                        .clip(CircleShape)
                                        .background(scheme.primary),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Canvas(modifier = Modifier.size(14.dp)) {
                                        val w = size.width
                                        val h = size.height
                                        drawCircle(
                                            color = scheme.onPrimary,
                                            radius = w * 0.19f,
                                            center = Offset(w * 0.36f, h * 0.72f)
                                        )
                                        drawLine(
                                            color = scheme.onPrimary,
                                            start = Offset(w * 0.52f, h * 0.72f),
                                            end = Offset(w * 0.52f, h * 0.16f),
                                            strokeWidth = 1.8.dp.toPx(),
                                            cap = StrokeCap.Round
                                        )
                                        drawPath(
                                            path = Path().apply {
                                                moveTo(w * 0.52f, h * 0.16f)
                                                quadraticTo(w * 0.85f, h * 0.28f, w * 0.74f, h * 0.48f)
                                            },
                                            color = scheme.onPrimary,
                                            style = Stroke(width = 1.8.dp.toPx(), cap = StrokeCap.Round)
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.width(spacing.sm))
                                Column {
                                    Text(
                                        text = "SOLLUKATTU / RHYTHM",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = scheme.primary
                                    )
                                    Text(
                                        text = selected.sollukattu,
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = FontWeight.SemiBold,
                                        color = scheme.onPrimaryContainer
                                    )
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(spacing.xs))
                    }

                    // Description
                    if (!selected.description.isNullOrBlank()) {
                        Text(
                            text = selected.description,
                            style = MaterialTheme.typography.bodySmall,
                            color = scheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(spacing.xs))
                    }

                    // Admin / Instructor Controls
                    if (uiState.userRole != "student") {
                        HorizontalDivider(
                            color = extended.cardBorder,
                            thickness = 1.dp,
                            modifier = Modifier.padding(vertical = spacing.xs)
                        )
                        FlowRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(spacing.xs, Alignment.End),
                            verticalArrangement = Arrangement.spacedBy(spacing.xs)
                        ) {
                            NrityaSecondaryButton(
                                text = "Edit Details",
                                onClick = { onOpenEditDialog(selected) },
                                fillMaxWidth = false,
                                minHeight = NrityaSpacing.compactButtonHeight,
                                shape = NrityaShapeTokens.Pill
                            )
                            val isAct = selected.status.equals("Active", ignoreCase = true)
                            NrityaPrimaryButton(
                                text = if (isAct) "Deactivate" else "Activate",
                                onClick = { onToggleStatus(selected) },
                                fillMaxWidth = false,
                                minHeight = NrityaSpacing.compactButtonHeight,
                                containerColor = if (isAct) extended.error else extended.success,
                                contentColor = if (isAct) extended.onError else extended.onSuccess,
                                shape = NrityaShapeTokens.Pill
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(spacing.lg))
            }

            // All Reference Videos List
            NrityaSectionHeader(
                title = "Demonstration recordings (${uiState.referencesList.size})",
                useEditorialSerif = true
            )
            Spacer(modifier = Modifier.height(spacing.sm))

            if (uiState.referencesList.isEmpty() && !uiState.isLoading) {
                NrityaEmptyState(
                    eyebrow = "REFERENCE LIBRARY",
                    title = "No Reference Videos in this Category",
                    description = "Upload instructor-approved demonstration recordings for this Bharatanatyam adavu category."
                )
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(spacing.xs)) {
                    uiState.referencesList.forEach { ref ->
                        val isSelected = ref.id == uiState.selectedReferenceId
                        NrityaCard(
                            onClick = { onSelectReference(ref.id) },
                            containerColor = if (isSelected) scheme.primaryContainer else scheme.surface,
                            borderColor = if (isSelected) scheme.primary else extended.cardBorder,
                            borderWidth = if (isSelected) 1.5.dp else 1.dp,
                            contentPadding = PaddingValues(spacing.md)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(42.dp)
                                        .clip(NrityaShapeTokens.Badge)
                                        .background(if (isSelected) scheme.surface else scheme.primaryContainer),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Canvas(modifier = Modifier.size(16.dp)) {
                                        val w = size.width
                                        val h = size.height
                                        drawPath(
                                            path = Path().apply {
                                                moveTo(w * 0.3f, h * 0.15f)
                                                lineTo(w * 0.85f, h * 0.5f)
                                                lineTo(w * 0.3f, h * 0.85f)
                                                close()
                                            },
                                            color = scheme.primary
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.width(spacing.sm))

                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = ref.title,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isSelected) scheme.onPrimaryContainer else scheme.onSurface
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    val originSuffix = if (ref.referenceType == "INSTRUCTOR_BATCH") {
                                        " · Batch ${ref.batchName ?: ""}"
                                    } else {
                                        " · Foundation"
                                    }
                                    Text(
                                        text = "${ref.category} · ${ref.difficultyLevel ?: "Beginner"}$originSuffix",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = if (isSelected) scheme.onPrimaryContainer.copy(alpha = 0.85f) else scheme.onSurfaceVariant
                                    )
                                }

                                Spacer(modifier = Modifier.width(spacing.xs))

                                val isAct = ref.status.equals("Active", ignoreCase = true)
                                NrityaStatusBadge(
                                    text = ref.status,
                                    tone = if (isAct) NrityaStatusTone.Success else NrityaStatusTone.Error
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun referenceFieldColors(): TextFieldColors {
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UploadReferenceDialog(
    uiState: ReferenceLibraryUiState,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
    onPickVideo: () -> Unit,
    onTitleChange: (String) -> Unit,
    onCategoryChange: (String) -> Unit,
    onDescriptionChange: (String) -> Unit,
    onSollukattuChange: (String) -> Unit,
    onDifficultyChange: (String) -> Unit,
    onBatchChange: (Int) -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    val extended = NrityaTheme.colors
    val spacing = NrityaTheme.spacing
    val fieldColors = referenceFieldColors()
    var isDiffExpanded by remember { mutableStateOf(false) }
    var isBatchExpanded by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = scheme.surface,
        shape = NrityaShapeTokens.CardDefault,
        title = {
            Text(
                text = if (uiState.userRole == "instructor") "Add Choreography Reference" else "Add Foundation Adavu Reference",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = scheme.onSurface
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(spacing.xs)
            ) {
                if (uiState.formError != null) {
                    Text(
                        text = uiState.formError,
                        style = MaterialTheme.typography.bodySmall,
                        color = extended.error
                    )
                }

                // If Instructor: Batch selector is mandatory
                if (uiState.userRole == "instructor") {
                    Text(
                        text = "Select Dance Dynamos Batch",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = scheme.onSurface
                    )
                    val selectedBatch = uiState.authorizedBatches.find { it.id == uiState.formBatchId }
                    ExposedDropdownMenuBox(
                        expanded = isBatchExpanded,
                        onExpandedChange = { isBatchExpanded = it }
                    ) {
                        OutlinedTextField(
                            value = selectedBatch?.batchName ?: "Select Batch",
                            onValueChange = {},
                            readOnly = true,
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = isBatchExpanded) },
                            modifier = Modifier.menuAnchor().fillMaxWidth(),
                            shape = NrityaShapeTokens.Badge,
                            colors = fieldColors
                        )
                        ExposedDropdownMenu(
                            expanded = isBatchExpanded,
                            onDismissRequest = { isBatchExpanded = false }
                        ) {
                            uiState.authorizedBatches.forEach { b ->
                                DropdownMenuItem(
                                    text = { Text("${b.batchName} (${b.level ?: "All"})") },
                                    onClick = {
                                        onBatchChange(b.id)
                                        isBatchExpanded = false
                                    }
                                )
                            }
                        }
                    }
                }

                Text(
                    text = "Demonstration Title / Adavu",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = scheme.onSurface
                )
                OutlinedTextField(
                    value = uiState.formTitle,
                    onValueChange = onTitleChange,
                    placeholder = { Text("e.g. Tatta Adavu - Step 1, or Alarippu Pallavi") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = NrityaShapeTokens.Badge,
                    colors = fieldColors
                )

                Text(
                    text = "Category",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = scheme.onSurface
                )
                OutlinedTextField(
                    value = uiState.formCategory,
                    onValueChange = onCategoryChange,
                    placeholder = { Text("e.g. Tatta Adavu, Natta Adavu, Song Choreography") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = NrityaShapeTokens.Badge,
                    colors = fieldColors
                )

                Text(
                    text = "Sollukattu / Rhythm Guide",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = scheme.onSurface
                )
                OutlinedTextField(
                    value = uiState.formSollukattu,
                    onValueChange = onSollukattuChange,
                    placeholder = { Text("e.g. Tai Ya Tai Hi, Tai Ya Tai Hi") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = NrityaShapeTokens.Badge,
                    colors = fieldColors
                )

                Text(
                    text = "Difficulty Level",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = scheme.onSurface
                )
                ExposedDropdownMenuBox(
                    expanded = isDiffExpanded,
                    onExpandedChange = { isDiffExpanded = it }
                ) {
                    OutlinedTextField(
                        value = uiState.formDifficulty,
                        onValueChange = {},
                        readOnly = true,
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = isDiffExpanded) },
                        modifier = Modifier.menuAnchor().fillMaxWidth(),
                        shape = NrityaShapeTokens.Badge,
                        colors = fieldColors
                    )
                    ExposedDropdownMenu(
                        expanded = isDiffExpanded,
                        onDismissRequest = { isDiffExpanded = false }
                    ) {
                        listOf("Beginner", "Intermediate", "Advanced").forEach { diff ->
                            DropdownMenuItem(
                                text = { Text(diff) },
                                onClick = {
                                    onDifficultyChange(diff)
                                    isDiffExpanded = false
                                }
                            )
                        }
                    }
                }

                Text(
                    text = "Description & Execution Guidance",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = scheme.onSurface
                )
                OutlinedTextField(
                    value = uiState.formDescription,
                    onValueChange = onDescriptionChange,
                    placeholder = { Text("Instructions on aramandi, mudras, speed sets...") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 2,
                    shape = NrityaShapeTokens.Badge,
                    colors = fieldColors
                )

                Spacer(modifier = Modifier.height(spacing.xxs))

                // Video File Picker Button
                NrityaSecondaryButton(
                    text = if (uiState.formFileName != null) "Selected: ${uiState.formFileName}" else "Select Video Recording (MP4/MOV)",
                    onClick = onPickVideo,
                    shape = NrityaShapeTokens.Badge
                )

                if (uiState.isUploading) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = spacing.xs)
                    ) {
                        Text(
                            text = uiState.uploadProgressText ?: "Uploading video...",
                            style = MaterialTheme.typography.labelSmall,
                            color = scheme.primary
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        LinearProgressIndicator(
                            progress = { uiState.uploadProgress.coerceIn(0f, 1f) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(3.dp)),
                            color = scheme.primary,
                            trackColor = scheme.primaryContainer
                        )
                    }
                }
            }
        },
        confirmButton = {
            NrityaPrimaryButton(
                text = if (uiState.isUploading) "Uploading..." else "Save Reference",
                onClick = onConfirm,
                enabled = !uiState.isUploading,
                isLoading = uiState.isUploading,
                fillMaxWidth = false,
                minHeight = NrityaSpacing.compactButtonHeight,
                shape = NrityaShapeTokens.ButtonCompact
            )
        },
        dismissButton = {
            NrityaSecondaryButton(
                text = "Cancel",
                onClick = onDismiss,
                fillMaxWidth = false,
                minHeight = NrityaSpacing.compactButtonHeight,
                shape = NrityaShapeTokens.ButtonCompact
            )
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditReferenceDialog(
    uiState: ReferenceLibraryUiState,
    reference: ReferenceVideoDto,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
    onTitleChange: (String) -> Unit,
    onCategoryChange: (String) -> Unit,
    onDescriptionChange: (String) -> Unit,
    onSollukattuChange: (String) -> Unit,
    onDifficultyChange: (String) -> Unit,
    onStatusChange: (String) -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    val extended = NrityaTheme.colors
    val spacing = NrityaTheme.spacing
    val fieldColors = referenceFieldColors()
    var isStatusExpanded by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = scheme.surface,
        shape = NrityaShapeTokens.CardDefault,
        title = {
            Text(
                text = "Edit Reference Video",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = scheme.onSurface
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(spacing.xs)
            ) {
                if (uiState.formError != null) {
                    Text(
                        text = uiState.formError,
                        style = MaterialTheme.typography.bodySmall,
                        color = extended.error
                    )
                }

                Text(
                    text = "Demonstration Title / Adavu",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = scheme.onSurface
                )
                OutlinedTextField(
                    value = uiState.formTitle,
                    onValueChange = onTitleChange,
                    modifier = Modifier.fillMaxWidth(),
                    shape = NrityaShapeTokens.Badge,
                    colors = fieldColors
                )

                Text(
                    text = "Category",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = scheme.onSurface
                )
                OutlinedTextField(
                    value = uiState.formCategory,
                    onValueChange = onCategoryChange,
                    modifier = Modifier.fillMaxWidth(),
                    shape = NrityaShapeTokens.Badge,
                    colors = fieldColors
                )

                Text(
                    text = "Sollukattu / Rhythm Guide",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = scheme.onSurface
                )
                OutlinedTextField(
                    value = uiState.formSollukattu,
                    onValueChange = onSollukattuChange,
                    modifier = Modifier.fillMaxWidth(),
                    shape = NrityaShapeTokens.Badge,
                    colors = fieldColors
                )

                Text(
                    text = "Status",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = scheme.onSurface
                )
                ExposedDropdownMenuBox(
                    expanded = isStatusExpanded,
                    onExpandedChange = { isStatusExpanded = it }
                ) {
                    OutlinedTextField(
                        value = uiState.formStatus,
                        onValueChange = {},
                        readOnly = true,
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = isStatusExpanded) },
                        modifier = Modifier.menuAnchor().fillMaxWidth(),
                        shape = NrityaShapeTokens.Badge,
                        colors = fieldColors
                    )
                    ExposedDropdownMenu(
                        expanded = isStatusExpanded,
                        onDismissRequest = { isStatusExpanded = false }
                    ) {
                        listOf("Active", "Inactive").forEach { st ->
                            DropdownMenuItem(
                                text = { Text(st) },
                                onClick = {
                                    onStatusChange(st)
                                    isStatusExpanded = false
                                }
                            )
                        }
                    }
                }

                Text(
                    text = "Description",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = scheme.onSurface
                )
                OutlinedTextField(
                    value = uiState.formDescription,
                    onValueChange = onDescriptionChange,
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 2,
                    shape = NrityaShapeTokens.Badge,
                    colors = fieldColors
                )
            }
        },
        confirmButton = {
            NrityaPrimaryButton(
                text = if (uiState.isUploading) "Saving..." else "Update Reference",
                onClick = onConfirm,
                enabled = !uiState.isUploading,
                isLoading = uiState.isUploading,
                fillMaxWidth = false,
                minHeight = NrityaSpacing.compactButtonHeight,
                shape = NrityaShapeTokens.ButtonCompact
            )
        },
        dismissButton = {
            NrityaSecondaryButton(
                text = "Cancel",
                onClick = onDismiss,
                fillMaxWidth = false,
                minHeight = NrityaSpacing.compactButtonHeight,
                shape = NrityaShapeTokens.ButtonCompact
            )
        }
    )
}

@Preview(showBackground = true)
@Preview(showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
fun ReferenceLibraryScreenPreview() {
    NritahubTheme {
        ReferenceLibraryContent(
            uiState = ReferenceLibraryUiState(),
            onBackClick = {},
            onSelectCategory = {},
            onSelectReference = {},
            onOpenUploadDialog = {},
            onOpenEditDialog = {},
            onToggleStatus = {},
            onDeleteReference = {},
            onRetryClick = {}
        )
    }
}
