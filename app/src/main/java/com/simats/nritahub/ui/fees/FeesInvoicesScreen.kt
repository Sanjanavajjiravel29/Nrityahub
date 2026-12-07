package com.simats.nritahub.ui.fees

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.simats.nritahub.ui.components.NrityaCard
import com.simats.nritahub.ui.components.NrityaFeedbackBanner
import com.simats.nritahub.ui.components.NrityaKolamDivider
import com.simats.nritahub.ui.components.NrityaLoadingIndicator
import com.simats.nritahub.ui.components.NrityaPrimaryButton
import com.simats.nritahub.ui.components.NrityaRefreshIconButton
import com.simats.nritahub.ui.components.NrityaStatusBadge
import com.simats.nritahub.ui.components.NrityaStatusTone
import com.simats.nritahub.ui.components.NrityaTempleCrestBadge
import com.simats.nritahub.ui.components.NrityaTintedCard
import com.simats.nritahub.ui.components.NrityaTopBar
import com.simats.nritahub.ui.theme.NritahubTheme
import com.simats.nritahub.ui.theme.NrityaTheme

@Composable
fun FeesInvoicesScreen(
    viewModel: FeesInvoicesViewModel = remember { FeesInvoicesViewModel() },
    onBackToPrevious: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(uiState.navigationEvent) {
        when (uiState.navigationEvent) {
            FeesInvoicesNavigationEvent.NavigateBack -> {
                onBackToPrevious()
                viewModel.onNavigationHandled()
            }
            FeesInvoicesNavigationEvent.None -> {}
        }
    }

    FeesInvoicesContent(
        uiState = uiState,
        onGenerateInvoiceClick = viewModel::onGenerateInvoiceClicked,
        onBackClick = viewModel::onBackClicked,
        onRefreshClick = viewModel::fetchStudentFees
    )
}

@Composable
fun FeesInvoicesContent(
    uiState: FeesInvoicesUiState,
    onGenerateInvoiceClick: () -> Unit,
    onBackClick: () -> Unit,
    onRefreshClick: () -> Unit = {}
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
            // Traditional Top Bar with Accessible Back & Refresh Controls
            NrityaTopBar(
                onBackClick = onBackClick,
                trailingContent = {
                    NrityaRefreshIconButton(
                        onClick = onRefreshClick,
                        contentDescriptionText = "Refresh fee details"
                    )
                }
            )

            Spacer(modifier = Modifier.height(spacing.sm))

            // Main Fee Summary Container Card
            NrityaCard {
                Text(
                    text = uiState.subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = extended.onGoldContainer
                )
                Spacer(modifier = Modifier.height(spacing.xs))
                Text(
                    text = uiState.title,
                    style = MaterialTheme.typography.displaySmall,
                    color = scheme.onSurface
                )

                Spacer(modifier = Modifier.height(spacing.md))
                NrityaKolamDivider()
                Spacer(modifier = Modifier.height(spacing.md))

                if (uiState.isLoading) {
                    NrityaLoadingIndicator(
                        message = "Loading fee records...",
                        inline = true
                    )
                    Spacer(modifier = Modifier.height(spacing.md))
                }

                if (uiState.errorMessage != null) {
                    NrityaFeedbackBanner(
                        message = uiState.errorMessage,
                        tone = NrityaStatusTone.Error,
                        actionLabel = "Retry",
                        onActionClick = onRefreshClick
                    )
                    Spacer(modifier = Modifier.height(spacing.md))
                }

                // Dynamic Top Status Banner Card (Paid / Outstanding / Pending)
                val isFullyPaid = uiState.hasPaidFee && !uiState.hasOutstandingFee
                val statusContainer = when {
                    isFullyPaid -> extended.successContainer
                    uiState.hasOutstandingFee -> extended.errorContainer
                    else -> scheme.primaryContainer
                }
                val statusBorder = when {
                    isFullyPaid -> extended.successBorder
                    uiState.hasOutstandingFee -> extended.errorBorder
                    else -> extended.cardBorder
                }
                val statusContent = when {
                    isFullyPaid -> extended.onSuccessContainer
                    uiState.hasOutstandingFee -> extended.onErrorContainer
                    else -> scheme.onPrimaryContainer
                }
                val statusBadgeBg = when {
                    isFullyPaid -> extended.success
                    uiState.hasOutstandingFee -> extended.error
                    else -> scheme.primary
                }
                val statusBadgeFg = when {
                    isFullyPaid -> extended.onSuccess
                    uiState.hasOutstandingFee -> extended.onError
                    else -> scheme.onPrimary
                }

                Card(
                    shape = MaterialTheme.shapes.medium,
                    colors = CardDefaults.cardColors(containerColor = statusContainer),
                    border = BorderStroke(spacing.borderThin, statusBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(spacing.lg),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(statusBadgeBg),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = if (isFullyPaid) "\u2713" else "\u20B9",
                                color = statusBadgeFg,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp
                            )
                        }

                        Spacer(modifier = Modifier.width(spacing.md))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Fee Status \u00B7 ${uiState.currentPeriodLabel}",
                                style = MaterialTheme.typography.labelMedium,
                                color = statusContent
                            )
                            Spacer(modifier = Modifier.height(spacing.xxs))
                            Text(
                                text = uiState.feeStatusLabel,
                                style = MaterialTheme.typography.titleLarge,
                                color = statusContent
                            )
                            Spacer(modifier = Modifier.height(spacing.xxs))
                            Text(
                                text = uiState.feeStatusSubtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = statusContent
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(spacing.lg))

                // Student Summary & Invoices Card
                NrityaTintedCard(
                    useWarmAlternate = true,
                    shape = MaterialTheme.shapes.medium,
                    contentPadding = PaddingValues(spacing.lg)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(CircleShape)
                                .background(scheme.primaryContainer)
                                .border(spacing.borderThin, extended.goldAccent.copy(alpha = 0.6f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = uiState.studentInitials,
                                style = MaterialTheme.typography.titleSmall,
                                color = scheme.onPrimaryContainer
                            )
                        }

                        Spacer(modifier = Modifier.width(spacing.md))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = uiState.studentName,
                                style = MaterialTheme.typography.titleMedium,
                                color = scheme.onSurface
                            )
                            Spacer(modifier = Modifier.height(spacing.xxs))
                            Text(
                                text = "Student ID: ${uiState.studentId}",
                                style = MaterialTheme.typography.bodySmall,
                                color = scheme.onSurfaceVariant
                            )
                            Text(
                                text = "Class: ${uiState.studentClass}",
                                style = MaterialTheme.typography.bodySmall,
                                color = scheme.onSurfaceVariant
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(spacing.md))
                    HorizontalDivider(color = extended.cardBorder, thickness = spacing.borderThin)
                    Spacer(modifier = Modifier.height(spacing.md))

                    // Key Fee Metrics Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(spacing.sm)
                    ) {
                        FeeMetricColumn(
                            label = "Fee Amount",
                            value = uiState.paidFeeAmount,
                            modifier = Modifier.weight(1f)
                        )
                        FeeMetricColumn(
                            label = "Fee Period",
                            value = uiState.feePeriod,
                            modifier = Modifier.weight(1f)
                        )
                        FeeMetricColumn(
                            label = "Due / Paid Date",
                            value = uiState.paymentDate,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    // Current Period Invoices
                    if (uiState.currentMonthInvoices.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(spacing.md))
                        HorizontalDivider(color = extended.cardBorder, thickness = spacing.borderThin)
                        Spacer(modifier = Modifier.height(spacing.md))

                        Text(
                            text = "${uiState.currentPeriodLabel} Invoices (${uiState.currentMonthInvoices.size})",
                            style = MaterialTheme.typography.labelSmall,
                            color = scheme.primary
                        )
                        Spacer(modifier = Modifier.height(spacing.sm))

                        uiState.currentMonthInvoices.forEachIndexed { idx, inv ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = spacing.xs),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = inv.title + (inv.batchName?.let { " \u00B7 $it" } ?: ""),
                                        style = MaterialTheme.typography.titleSmall,
                                        color = scheme.onSurface
                                    )
                                    Spacer(modifier = Modifier.height(spacing.xxs))
                                    Text(
                                        text = "Due ${inv.dueDate} \u00B7 NH${inv.id.toString().padStart(4, '0')}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = scheme.onSurfaceVariant
                                    )
                                }
                                Spacer(modifier = Modifier.width(spacing.sm))
                                Column(horizontalAlignment = Alignment.End) {
                                    Text(
                                        text = inv.amountText,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = scheme.onSurface
                                    )
                                    Spacer(modifier = Modifier.height(spacing.xxs))
                                    NrityaStatusBadge(
                                        text = inv.status,
                                        tone = if (inv.isPaid) NrityaStatusTone.Success else NrityaStatusTone.Error,
                                        bordered = true
                                    )
                                }
                            }
                            if (idx < uiState.currentMonthInvoices.lastIndex) {
                                HorizontalDivider(
                                    color = extended.cardBorder.copy(alpha = 0.6f),
                                    thickness = spacing.borderThin,
                                    modifier = Modifier.padding(vertical = spacing.xs)
                                )
                            }
                        }
                    }

                    // Previous Payment History
                    if (uiState.pastInvoices.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(spacing.md))
                        HorizontalDivider(color = extended.cardBorder, thickness = spacing.borderThin)
                        Spacer(modifier = Modifier.height(spacing.md))

                        Text(
                            text = "Previous Payment History (${uiState.pastInvoices.size})",
                            style = MaterialTheme.typography.labelSmall,
                            color = scheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(spacing.sm))

                        uiState.pastInvoices.forEachIndexed { idx, past ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = spacing.xs),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = past.title,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.Medium,
                                        color = scheme.onSurface
                                    )
                                    Text(
                                        text = "${past.periodLabel} \u00B7 ${past.dueDate}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = scheme.onSurfaceVariant
                                    )
                                }
                                Spacer(modifier = Modifier.width(spacing.sm))
                                Column(horizontalAlignment = Alignment.End) {
                                    Text(
                                        text = past.amountText,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = scheme.onSurface
                                    )
                                    Spacer(modifier = Modifier.height(spacing.xxs))
                                    NrityaStatusBadge(
                                        text = past.status,
                                        tone = if (past.isPaid) NrityaStatusTone.Success else NrityaStatusTone.Error,
                                        bordered = true
                                    )
                                }
                            }
                            if (idx < uiState.pastInvoices.lastIndex) {
                                HorizontalDivider(
                                    color = extended.cardBorder.copy(alpha = 0.6f),
                                    thickness = spacing.borderThin,
                                    modifier = Modifier.padding(vertical = spacing.xs)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(spacing.lg))

                    // Generate Fee Invoice CTA styled with cohesive academy plum primary palette
                    NrityaPrimaryButton(
                        text = "Generate Fee Invoice",
                        onClick = onGenerateInvoiceClick,
                        leadingContent = {
                            InvoiceDocumentGlyph(color = scheme.onPrimary)
                            Spacer(modifier = Modifier.width(spacing.sm))
                        }
                    )
                }

                // Official Generated FEE INVOICE Document Card
                if (uiState.isInvoiceGenerated) {
                    Spacer(modifier = Modifier.height(spacing.xl))

                    NrityaCard(
                        borderColor = extended.goldAccent.copy(alpha = 0.6f),
                        contentPadding = PaddingValues(spacing.xl)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Top
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                NrityaTempleCrestBadge(label = null)
                                Spacer(modifier = Modifier.width(spacing.sm))
                                Column {
                                    Text(
                                        text = "NrityaHub",
                                        style = MaterialTheme.typography.headlineSmall,
                                        color = scheme.primary
                                    )
                                    Text(
                                        text = "Dance Academy",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = scheme.onSurfaceVariant
                                    )
                                }
                            }

                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = "FEE INVOICE",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = extended.onGoldContainer
                                )
                                Spacer(modifier = Modifier.height(spacing.xxs))
                                Text(
                                    text = "Invoice No: ${uiState.invoiceNo}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = scheme.onSurface
                                )
                                Text(
                                    text = "Date: ${uiState.paymentDate}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = scheme.onSurfaceVariant
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(spacing.md))
                        NrityaKolamDivider(accentColor = extended.goldAccent)
                        Spacer(modifier = Modifier.height(spacing.md))

                        Text(
                            text = "Student Details",
                            style = MaterialTheme.typography.titleSmall,
                            color = scheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(spacing.xs))

                        Column(verticalArrangement = Arrangement.spacedBy(spacing.xs)) {
                            InvoiceDetailRow(label = "Student Name", value = uiState.studentName)
                            InvoiceDetailRow(label = "Student ID", value = uiState.studentId)
                            InvoiceDetailRow(label = "Class", value = uiState.studentClass)
                            InvoiceDetailRow(label = "Fee Period", value = uiState.feePeriod)
                        }

                        Spacer(modifier = Modifier.height(spacing.lg))

                        // Itemized Fee Table
                        Card(
                            shape = MaterialTheme.shapes.small,
                            colors = CardDefaults.cardColors(containerColor = scheme.surface),
                            border = BorderStroke(spacing.borderThin, extended.cardBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.fillMaxWidth()) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(extended.warmSurface)
                                        .padding(horizontal = spacing.md, vertical = spacing.sm),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = "Description",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = scheme.onSurface
                                    )
                                    Text(
                                        text = "Amount (\u20B9)",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = scheme.onSurface
                                    )
                                }

                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = spacing.md, vertical = spacing.md),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = uiState.feePeriod,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = scheme.onSurface
                                    )
                                    Text(
                                        text = uiState.paidFeeAmount,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = scheme.onSurface
                                    )
                                }

                                HorizontalDivider(color = extended.cardBorder, thickness = spacing.borderThin)

                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(extended.warmSurface)
                                        .padding(horizontal = spacing.md, vertical = spacing.md),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = "Total Amount",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = scheme.onSurface
                                    )
                                    Text(
                                        text = uiState.paidFeeAmount,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = scheme.onSurface
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(spacing.xl))

                        // Semantic Stamped PAID Seal
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            HorizontalDivider(
                                color = extended.success,
                                thickness = 1.5.dp,
                                modifier = Modifier.width(24.dp)
                            )
                            Spacer(modifier = Modifier.width(spacing.sm))
                            Box(
                                modifier = Modifier
                                    .clip(MaterialTheme.shapes.extraSmall)
                                    .background(extended.successContainer)
                                    .border(spacing.borderThin, extended.successBorder, MaterialTheme.shapes.extraSmall)
                                    .padding(horizontal = spacing.xl, vertical = spacing.sm),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "PAID",
                                    style = MaterialTheme.typography.titleLarge,
                                    letterSpacing = 2.sp,
                                    color = extended.onSuccessContainer
                                )
                            }
                            Spacer(modifier = Modifier.width(spacing.sm))
                            HorizontalDivider(
                                color = extended.success,
                                thickness = 1.5.dp,
                                modifier = Modifier.width(24.dp)
                            )
                        }

                        Spacer(modifier = Modifier.height(spacing.lg))

                        Text(
                            text = "Thank you for being a part of NrityaHub!\nKeep dancing, keep growing!",
                            style = MaterialTheme.typography.bodySmall,
                            fontStyle = FontStyle.Italic,
                            textAlign = TextAlign.Center,
                            color = scheme.onSurfaceVariant,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                Spacer(modifier = Modifier.height(spacing.lg))

                // Card 2: Outstanding / Dues Status Summary Card
                NrityaTintedCard(
                    useWarmAlternate = true,
                    shape = MaterialTheme.shapes.medium,
                    contentPadding = PaddingValues(spacing.lg)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Fee Status",
                            style = MaterialTheme.typography.titleSmall,
                            color = scheme.onSurface
                        )

                        NrityaStatusBadge(
                            text = uiState.feeStatusLabel,
                            tone = if (uiState.hasOutstandingFee) NrityaStatusTone.Error else NrityaStatusTone.Success,
                            bordered = true
                        )
                    }

                    Spacer(modifier = Modifier.height(spacing.md))

                    Text(
                        text = uiState.outstandingFeeAmount,
                        style = MaterialTheme.typography.headlineLarge,
                        color = scheme.onSurface
                    )

                    Spacer(modifier = Modifier.height(spacing.xxs))

                    Text(
                        text = "${uiState.feePeriod} \u00B7 Outstanding fee amount",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Medium,
                        color = scheme.onSurfaceVariant
                    )

                    Spacer(modifier = Modifier.height(spacing.lg))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.Top
                    ) {
                        val noticeColor = if (uiState.hasOutstandingFee) extended.error else extended.success
                        NoticeAlertGlyph(color = noticeColor)

                        Spacer(modifier = Modifier.width(spacing.sm))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = uiState.clearDuesTitle,
                                style = MaterialTheme.typography.titleSmall,
                                color = scheme.onSurface
                            )
                            Spacer(modifier = Modifier.height(spacing.xxs))
                            Text(
                                text = uiState.clearDuesNotice,
                                style = MaterialTheme.typography.bodySmall,
                                color = scheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FeeMetricColumn(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    val scheme = MaterialTheme.colorScheme
    val spacing = NrityaTheme.spacing

    Column(modifier = modifier) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = scheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(spacing.xxs))
        Text(
            text = value,
            style = MaterialTheme.typography.titleSmall,
            color = scheme.onSurface
        )
    }
}

@Composable
private fun InvoiceDetailRow(
    label: String,
    value: String
) {
    val scheme = MaterialTheme.colorScheme
    val spacing = NrityaTheme.spacing

    Row(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = "$label:",
            style = MaterialTheme.typography.bodySmall,
            color = scheme.onSurfaceVariant,
            modifier = Modifier.width(108.dp)
        )
        Spacer(modifier = Modifier.width(spacing.xs))
        Text(
            text = value,
            style = MaterialTheme.typography.labelMedium,
            color = scheme.onSurface,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun InvoiceDocumentGlyph(color: Color) {
    Canvas(modifier = Modifier.size(16.dp)) {
        val w = size.width
        val h = size.height
        drawPath(
            path = Path().apply {
                moveTo(0f, 0f)
                lineTo(w * 0.7f, 0f)
                lineTo(w, h * 0.3f)
                lineTo(w, h)
                lineTo(0f, h)
                close()
            },
            color = color,
            style = Stroke(width = 1.7.dp.toPx())
        )
        drawLine(color = color, start = Offset(w * 0.25f, h * 0.42f), end = Offset(w * 0.75f, h * 0.42f), strokeWidth = 1.5.dp.toPx())
        drawLine(color = color, start = Offset(w * 0.25f, h * 0.66f), end = Offset(w * 0.6f, h * 0.66f), strokeWidth = 1.5.dp.toPx())
    }
}

@Composable
private fun NoticeAlertGlyph(color: Color) {
    Canvas(modifier = Modifier.size(20.dp)) {
        val r = size.width / 2f
        drawCircle(color = color, radius = r, style = Stroke(width = 1.8.dp.toPx()))
        drawLine(color = color, start = Offset(r, r * 0.45f), end = Offset(r, r * 1.15f), strokeWidth = 2.dp.toPx(), cap = StrokeCap.Round)
        drawCircle(color = color, radius = 1.5.dp.toPx(), center = Offset(r, r * 1.5f))
    }
}

@Preview(showBackground = true)
@Composable
fun FeesInvoicesScreenPreview() {
    NritahubTheme {
        FeesInvoicesContent(
            uiState = FeesInvoicesUiState(),
            onGenerateInvoiceClick = {},
            onBackClick = {}
        )
    }
}
