package com.simats.nritahub.ui.events

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.simats.nritahub.ui.theme.CardBackground
import com.simats.nritahub.ui.theme.CardBorder
import com.simats.nritahub.ui.theme.CreamBackground
import com.simats.nritahub.ui.theme.DarkMaroonText
import com.simats.nritahub.ui.theme.DeepPlum
import com.simats.nritahub.ui.theme.MediumMaroonText
import com.simats.nritahub.ui.theme.MutedBodyText
import com.simats.nritahub.ui.theme.NritahubTheme
import com.simats.nritahub.ui.theme.SoftLavenderBadge

/**
 * Local TextStyle builder for Upcoming Events to prevent global bodyLarge lineHeight
 * and font padding from creating excessive vertical gaps on bold headings/lines.
 */
private fun eventTextStyle(
    fontSize: TextUnit,
    lineHeight: TextUnit,
    color: Color,
    fontWeight: FontWeight = FontWeight.Normal,
    fontFamily: FontFamily = FontFamily.SansSerif,
    letterSpacing: TextUnit = TextUnit.Unspecified
): TextStyle = TextStyle(
    fontSize = fontSize,
    lineHeight = lineHeight,
    color = color,
    fontWeight = fontWeight,
    fontFamily = fontFamily,
    letterSpacing = letterSpacing,
    platformStyle = PlatformTextStyle(includeFontPadding = false),
    lineHeightStyle = LineHeightStyle(
        alignment = LineHeightStyle.Alignment.Center,
        trim = LineHeightStyle.Trim.Both
    )
)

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
            // Header Bar with Back Button
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Start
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
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Main Screen Heading
            Text(
                text = uiState.title,
                style = eventTextStyle(
                    fontSize = 30.sp,
                    lineHeight = 36.sp,
                    color = DarkMaroonText,
                    fontFamily = FontFamily.Serif
                )
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = uiState.subtitle,
                style = eventTextStyle(
                    fontSize = 13.sp,
                    lineHeight = 18.sp,
                    color = MutedBodyText
                )
            )

            Spacer(modifier = Modifier.height(16.dp))

            if (uiState.isLoading) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = DeepPlum, strokeWidth = 2.dp)
                }
            } else if (uiState.errorMessage != null) {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFFFEBEE)),
                    border = BorderStroke(1.dp, Color(0xFFFFCDD2)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = uiState.errorMessage,
                            style = eventTextStyle(
                                fontSize = 12.sp,
                                lineHeight = 17.sp,
                                color = Color(0xFFC62828)
                            ),
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = "Retry",
                            style = eventTextStyle(
                                fontSize = 12.sp,
                                lineHeight = 16.sp,
                                color = Color(0xFFC62828),
                                fontWeight = FontWeight.Bold
                            ),
                            modifier = Modifier
                                .clickable { onRetryClick() }
                                .padding(start = 12.dp)
                        )
                    }
                }
            } else if (uiState.events.isEmpty()) {
                // Honest Empty State when no upcoming published events exist
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = CardBackground),
                    border = BorderStroke(1.dp, CardBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .background(SoftLavenderBadge, shape = RoundedCornerShape(12.dp))
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = "UPCOMING EVENTS",
                                style = eventTextStyle(
                                    fontSize = 10.sp,
                                    lineHeight = 14.sp,
                                    color = DeepPlum,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 0.8.sp
                                )
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Text(
                            text = "No upcoming events at the moment.",
                            style = eventTextStyle(
                                fontSize = 17.sp,
                                lineHeight = 22.sp,
                                color = DarkMaroonText,
                                fontWeight = FontWeight.Bold
                            ),
                            textAlign = TextAlign.Center
                        )

                        Spacer(modifier = Modifier.height(6.dp))

                        Text(
                            text = "Please check back soon for academy updates.",
                            style = eventTextStyle(
                                fontSize = 13.sp,
                                lineHeight = 18.sp,
                                color = MutedBodyText
                            ),
                            textAlign = TextAlign.Center
                        )
                    }
                }
            } else {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    uiState.events.forEach { event ->
                        UpcomingEventCard(event = event)
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = uiState.timeZoneFooter,
                style = eventTextStyle(
                    fontSize = 12.sp,
                    lineHeight = 16.sp,
                    color = MutedBodyText
                ),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun UpcomingEventCard(event: UpcomingEventItem) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = CardBackground),
        border = BorderStroke(1.dp, CardBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp)
        ) {
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalArrangement = Arrangement.spacedBy(6.dp),
                itemVerticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .background(SoftLavenderBadge, shape = RoundedCornerShape(12.dp))
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = event.eventDate,
                        style = eventTextStyle(
                            fontSize = 11.sp,
                            lineHeight = 15.sp,
                            color = DeepPlum,
                            fontWeight = FontWeight.Bold
                        )
                    )
                }

                if (!event.status.isNullOrBlank()) {
                    Box(
                        modifier = Modifier
                            .background(Color(0xFFE8F5E9), shape = RoundedCornerShape(12.dp))
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = event.status,
                            style = eventTextStyle(
                                fontSize = 11.sp,
                                lineHeight = 15.sp,
                                color = Color(0xFF2E7D32),
                                fontWeight = FontWeight.Bold
                            )
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = event.title,
                style = eventTextStyle(
                    fontSize = 20.sp,
                    lineHeight = 25.sp,
                    color = DarkMaroonText,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Serif
                )
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = event.description,
                style = eventTextStyle(
                    fontSize = 13.sp,
                    lineHeight = 18.sp,
                    color = MutedBodyText
                )
            )

            if (!event.registrationInfo.isNullOrBlank() || !event.authorName.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(10.dp))
                HorizontalDivider(color = CardBorder, thickness = 1.dp)
                Spacer(modifier = Modifier.height(8.dp))

                if (!event.registrationInfo.isNullOrBlank()) {
                    Text(
                        text = event.registrationInfo,
                        style = eventTextStyle(
                            fontSize = 12.sp,
                            lineHeight = 17.sp,
                            color = DeepPlum,
                            fontWeight = FontWeight.Bold
                        )
                    )
                    if (!event.authorName.isNullOrBlank()) {
                        Spacer(modifier = Modifier.height(4.dp))
                    }
                }

                if (!event.authorName.isNullOrBlank()) {
                    Text(
                        text = "Published by ${event.authorName}",
                        style = eventTextStyle(
                            fontSize = 11.sp,
                            lineHeight = 15.sp,
                            color = MediumMaroonText,
                            fontWeight = FontWeight.SemiBold
                        )
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun EventsAnnouncementsScreenEmptyPreview() {
    NritahubTheme {
        EventsAnnouncementsContent(
            uiState = EventsAnnouncementsUiState(),
            onBackClick = {}
        )
    }
}
