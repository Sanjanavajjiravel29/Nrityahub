package com.simats.nritahub.ui.reference

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.simats.nritahub.data.remote.dto.ReferenceVideoDto
import com.simats.nritahub.ui.review.SubmissionVideoPlayer
import com.simats.nritahub.ui.theme.CardBackground
import com.simats.nritahub.ui.theme.CardBorder
import com.simats.nritahub.ui.theme.CreamBackground
import com.simats.nritahub.ui.theme.DarkMaroonText
import com.simats.nritahub.ui.theme.DeepPlum
import com.simats.nritahub.ui.theme.MediumMaroonText
import com.simats.nritahub.ui.theme.MutedBodyText
import com.simats.nritahub.ui.theme.SoftLavenderBadge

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
    Scaffold(
        containerColor = CreamBackground
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 12.dp)
        ) {
            // Header Bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(
                    onClick = onBackClick,
                    modifier = Modifier.size(32.dp)
                ) {
                    Canvas(modifier = Modifier.size(16.dp)) {
                        val w = size.width
                        val h = size.height
                        val stroke = 2.dp.toPx()
                        drawLine(
                            color = DeepPlum,
                            start = Offset(w, h / 2),
                            end = Offset(0f, h / 2),
                            strokeWidth = stroke,
                            cap = StrokeCap.Round
                        )
                        drawLine(
                            color = DeepPlum,
                            start = Offset(w * 0.4f, h * 0.2f),
                            end = Offset(0f, h / 2),
                            strokeWidth = stroke,
                            cap = StrokeCap.Round
                        )
                        drawLine(
                            color = DeepPlum,
                            start = Offset(w * 0.4f, h * 0.8f),
                            end = Offset(0f, h / 2),
                            strokeWidth = stroke,
                            cap = StrokeCap.Round
                        )
                    }
                }

                if (uiState.userRole != "student") {
                    Button(
                        onClick = onOpenUploadDialog,
                        colors = ButtonDefaults.buttonColors(containerColor = DeepPlum),
                        shape = RoundedCornerShape(18.dp)
                    ) {
                        Text("+ Add Demonstration", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Title & Subtitle
            Text(
                text = uiState.title,
                fontFamily = FontFamily.Serif,
                fontSize = 26.sp,
                color = DarkMaroonText
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = uiState.subtitle,
                fontSize = 13.sp,
                color = MutedBodyText
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Success banner
            if (uiState.successMessage != null) {
                Card(
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F5E9)),
                    border = BorderStroke(1.dp, Color(0xFFC8E6C9)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Canvas(modifier = Modifier.size(16.dp)) {
                            drawCircle(color = Color(0xFF2E7D32), radius = size.width / 2)
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = uiState.successMessage,
                            color = Color(0xFF2E7D32),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            // Error banner
            if (uiState.errorMessage != null) {
                Card(
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFFFEBEE)),
                    border = BorderStroke(1.dp, Color(0xFFFFCDD2)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = uiState.errorMessage,
                            color = Color(0xFFC62828),
                            fontSize = 12.sp,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = "Retry",
                            color = Color(0xFFC62828),
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            modifier = Modifier.clickable { onRetryClick() }.padding(start = 8.dp)
                        )
                    }
                }
            }

            // Filter Categories Horizontal Scroll
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(bottom = 14.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                uiState.categories.forEach { cat ->
                    val isSelected = uiState.selectedCategory.equals(cat, ignoreCase = true)
                    Box(
                        modifier = Modifier
                            .background(
                                if (isSelected) DeepPlum else SoftLavenderBadge,
                                shape = RoundedCornerShape(16.dp)
                            )
                            .clickable { onSelectCategory(cat) }
                            .padding(horizontal = 14.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = cat,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isSelected) Color.White else DeepPlum
                        )
                    }
                }
            }

            // Loading spinner
            if (uiState.isLoading) {
                Box(modifier = Modifier.fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = DeepPlum)
                }
            }

            // Featured / Selected Video Player Card
            val selected = uiState.selectedReference
            if (selected != null) {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = CardBackground),
                    border = BorderStroke(1.dp, CardBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = selected.title,
                                    fontFamily = FontFamily.Serif,
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = DarkMaroonText
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "${selected.category} · ${selected.difficultyLevel ?: "Beginner"}${if (!selected.batchName.isNullOrBlank()) " · ${selected.batchName}" else " · Foundation (Common)"}",
                                    fontSize = 11.sp,
                                    color = MediumMaroonText
                                )
                            }

                            val isActive = selected.status.equals("Active", ignoreCase = true)
                            Box(
                                modifier = Modifier
                                    .background(
                                        if (isActive) Color(0xFFE8F5E9) else Color(0xFFFFEBEE),
                                        shape = RoundedCornerShape(10.dp)
                                    )
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = selected.status,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isActive) Color(0xFF2E7D32) else Color(0xFFC62828)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        // Video Player (TextureView)
                        SubmissionVideoPlayer(
                            videoUrl = selected.videoFullUrl ?: selected.videoPath,
                            fileName = selected.videoFilename ?: selected.title
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        // Sollukattu Rhythm Guide Box (if provided)
                        if (!selected.sollukattu.isNullOrBlank()) {
                            Card(
                                shape = RoundedCornerShape(14.dp),
                                colors = CardDefaults.cardColors(containerColor = SoftLavenderBadge),
                                modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier.size(26.dp).clip(CircleShape).background(DeepPlum),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text("♪", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                                    }
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column {
                                        Text("SOLLUKATTU / RHYTHM", fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.8.sp, color = DeepPlum)
                                        Text(selected.sollukattu, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = DarkMaroonText)
                                    }
                                }
                            }
                        }

                        // Description
                        if (!selected.description.isNullOrBlank()) {
                            Text(
                                text = selected.description,
                                fontSize = 12.sp,
                                lineHeight = 17.sp,
                                color = MutedBodyText
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                        }

                        // Admin / Instructor Controls
                        if (uiState.userRole != "student") {
                            HorizontalDivider(color = CardBorder, thickness = 1.dp, modifier = Modifier.padding(vertical = 6.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.End,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                OutlinedButton(
                                    onClick = { onOpenEditDialog(selected) },
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.height(34.dp)
                                ) {
                                    Text("Edit Details", fontSize = 11.sp, color = DeepPlum)
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Button(
                                    onClick = { onToggleStatus(selected) },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = if (selected.status.equals("Active", ignoreCase = true)) Color(0xFFC62828) else Color(0xFF2E7D32)
                                    ),
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.height(34.dp)
                                ) {
                                    Text(
                                        text = if (selected.status.equals("Active", ignoreCase = true)) "Deactivate" else "Activate",
                                        fontSize = 11.sp,
                                        color = Color.White
                                    )
                                }
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
            }

            // All Reference Videos List
            Text(
                text = "ALL DEMONSTRATION RECORDINGS (${uiState.referencesList.size})",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.8.sp,
                color = MediumMaroonText
            )
            Spacer(modifier = Modifier.height(8.dp))

            if (uiState.referencesList.isEmpty() && !uiState.isLoading) {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = SoftLavenderBadge),
                    modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("No Reference Videos in this Category", fontWeight = FontWeight.Bold, color = DarkMaroonText, fontSize = 14.sp)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("Upload instructor-approved demonstration recordings for this Bharatanatyam adavu category.", fontSize = 11.sp, color = MutedBodyText, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
                    }
                }
            } else {
                uiState.referencesList.forEach { ref ->
                    val isSelected = ref.id == uiState.selectedReferenceId
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = if (isSelected) CardBackground else Color.White),
                        border = BorderStroke(if (isSelected) 2.dp else 1.dp, if (isSelected) DeepPlum else CardBorder),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 5.dp)
                            .clickable { onSelectReference(ref.id) }
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(42.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(DeepPlum.copy(alpha = 0.1f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Canvas(modifier = Modifier.size(16.dp)) {
                                    val w = size.width
                                    val h = size.height
                                    drawPath(
                                        path = androidx.compose.ui.graphics.Path().apply {
                                            moveTo(w * 0.3f, h * 0.15f)
                                            lineTo(w * 0.85f, h * 0.5f)
                                            lineTo(w * 0.3f, h * 0.85f)
                                            close()
                                        },
                                        color = DeepPlum
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.width(12.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = ref.title,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = DarkMaroonText
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "${ref.category} · ${ref.difficultyLevel ?: "Beginner"}${if (ref.referenceType == "INSTRUCTOR_BATCH") " · Batch ${ref.batchName ?: ""}" else " · Foundation"}",
                                    fontSize = 11.sp,
                                    color = MutedBodyText
                                )
                            }

                            val isAct = ref.status.equals("Active", ignoreCase = true)
                            Box(
                                modifier = Modifier
                                    .background(
                                        if (isAct) Color(0xFFE8F5E9) else Color(0xFFFFEBEE),
                                        shape = RoundedCornerShape(8.dp)
                                    )
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = ref.status,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isAct) Color(0xFF2E7D32) else Color(0xFFC62828)
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))
        }
    }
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
    var isDiffExpanded by remember { mutableStateOf(false) }
    var isBatchExpanded by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CreamBackground,
        shape = RoundedCornerShape(20.dp),
        title = {
            Text(
                text = if (uiState.userRole == "instructor") "Add Choreography Reference" else "Add Foundation Adavu Reference",
                fontFamily = FontFamily.Serif,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = DarkMaroonText
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (uiState.formError != null) {
                    Text(text = uiState.formError, color = Color(0xFFC62828), fontSize = 12.sp)
                }

                // If Instructor: Batch selector is mandatory
                if (uiState.userRole == "instructor") {
                    Text("Select Dance Dynamos Batch", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = DarkMaroonText)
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
                            shape = RoundedCornerShape(12.dp)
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

                Text("Demonstration Title / Adavu", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = DarkMaroonText)
                OutlinedTextField(
                    value = uiState.formTitle,
                    onValueChange = onTitleChange,
                    placeholder = { Text("e.g. Tatta Adavu - Step 1, or Alarippu Pallavi") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )

                Text("Category", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = DarkMaroonText)
                OutlinedTextField(
                    value = uiState.formCategory,
                    onValueChange = onCategoryChange,
                    placeholder = { Text("e.g. Tatta Adavu, Natta Adavu, Song Choreography") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )

                Text("Sollukattu / Rhythm Guide", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = DarkMaroonText)
                OutlinedTextField(
                    value = uiState.formSollukattu,
                    onValueChange = onSollukattuChange,
                    placeholder = { Text("e.g. Tai Ya Tai Hi, Tai Ya Tai Hi") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )

                Text("Difficulty Level", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = DarkMaroonText)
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
                        shape = RoundedCornerShape(12.dp)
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

                Text("Description & Execution Guidance", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = DarkMaroonText)
                OutlinedTextField(
                    value = uiState.formDescription,
                    onValueChange = onDescriptionChange,
                    placeholder = { Text("Instructions on aramandi, mudras, speed sets...") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 2,
                    shape = RoundedCornerShape(12.dp)
                )

                Spacer(modifier = Modifier.height(4.dp))

                // Video File Picker Button
                OutlinedButton(
                    onClick = onPickVideo,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = if (uiState.formFileName != null) "Selected: ${uiState.formFileName}" else "Select Video Recording (MP4/MOV)",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = DeepPlum
                    )
                }

                if (uiState.isUploading) {
                    Column(modifier = Modifier.fillMaxWidth().padding(top = 8.dp)) {
                        Text(text = uiState.uploadProgressText ?: "Uploading video...", fontSize = 11.sp, color = DeepPlum)
                        Spacer(modifier = Modifier.height(4.dp))
                        LinearProgressIndicator(
                            progress = { uiState.uploadProgress.coerceIn(0f, 1f) },
                            modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp)),
                            color = DeepPlum,
                            trackColor = SoftLavenderBadge
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onConfirm,
                enabled = !uiState.isUploading,
                colors = ButtonDefaults.buttonColors(containerColor = DeepPlum),
                shape = RoundedCornerShape(16.dp)
            ) {
                Text(if (uiState.isUploading) "Uploading..." else "Save Reference", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            OutlinedButton(
                onClick = onDismiss,
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = DarkMaroonText)
            ) {
                Text("Cancel")
            }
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
    var isDiffExpanded by remember { mutableStateOf(false) }
    var isStatusExpanded by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CreamBackground,
        shape = RoundedCornerShape(20.dp),
        title = {
            Text(
                text = "Edit Reference Video",
                fontFamily = FontFamily.Serif,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = DarkMaroonText
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (uiState.formError != null) {
                    Text(text = uiState.formError, color = Color(0xFFC62828), fontSize = 12.sp)
                }

                Text("Demonstration Title / Adavu", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = DarkMaroonText)
                OutlinedTextField(
                    value = uiState.formTitle,
                    onValueChange = onTitleChange,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )

                Text("Category", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = DarkMaroonText)
                OutlinedTextField(
                    value = uiState.formCategory,
                    onValueChange = onCategoryChange,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )

                Text("Sollukattu / Rhythm Guide", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = DarkMaroonText)
                OutlinedTextField(
                    value = uiState.formSollukattu,
                    onValueChange = onSollukattuChange,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )

                Text("Status", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = DarkMaroonText)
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
                        shape = RoundedCornerShape(12.dp)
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

                Text("Description", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = DarkMaroonText)
                OutlinedTextField(
                    value = uiState.formDescription,
                    onValueChange = onDescriptionChange,
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 2,
                    shape = RoundedCornerShape(12.dp)
                )
            }
        },
        confirmButton = {
            Button(
                onClick = onConfirm,
                enabled = !uiState.isUploading,
                colors = ButtonDefaults.buttonColors(containerColor = DeepPlum),
                shape = RoundedCornerShape(16.dp)
            ) {
                Text(if (uiState.isUploading) "Saving..." else "Update Reference", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            OutlinedButton(
                onClick = onDismiss,
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = DarkMaroonText)
            ) {
                Text("Cancel")
            }
        }
    )
}
