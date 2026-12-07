package com.example.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.EventAvailable
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.QuoteResult
import com.example.ui.theme.AquaContainer
import com.example.ui.theme.CreditMint
import com.example.ui.theme.DeepFieldSurface
import com.example.ui.theme.ElectricAqua
import com.example.ui.theme.ElevatedSlateSurface
import com.example.ui.theme.OnAquaDark
import com.example.ui.theme.QuoteDockEnd
import com.example.ui.theme.QuoteDockStart
import com.example.ui.theme.SlateBorder
import com.example.ui.theme.SlateCardSurface
import com.example.ui.theme.VividCobalt
import java.util.Locale

@Composable
fun StickyQuoteDock(
    result: QuoteResult,
    onCopyClick: () -> Unit,
    onShareClick: () -> Unit,
    onAddToCalendarClick: () -> Unit,
    onBreakdownClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val animatedTotal by animateIntAsState(
        targetValue = result.total,
        animationSpec = spring(stiffness = Spring.StiffnessMedium),
        label = "animatedQuoteTotal"
    )
    val hoursFormatted = String.format(Locale.US, "%.1f", result.estimatedHours)
    val metaRightText = if (result.showOngoingBiweekly) {
        stringResource(R.string.ongoing_biweekly_format, result.ongoingBiweekly)
    } else {
        stringResource(R.string.effective_rate_format, result.effectiveHourlyRate)
    }

    Surface(
        modifier = modifier.fillMaxWidth(),
        color = QuoteDockEnd,
        shadowElevation = 12.dp,
        shape = RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp),
        border = BorderStroke(1.dp, ElectricAqua.copy(alpha = 0.55f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(QuoteDockStart, QuoteDockEnd)
                    )
                )
                .navigationBarsPadding()
                .padding(horizontal = 18.dp, vertical = 12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.estimated_flat_quote),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "\$$animatedTotal",
                            style = MaterialTheme.typography.displaySmall,
                            color = ElectricAqua,
                            modifier = Modifier.testTag("total_price_text")
                        )
                        Surface(
                            onClick = onBreakdownClick,
                            shape = RoundedCornerShape(8.dp),
                            color = AquaContainer,
                            border = BorderStroke(1.dp, ElectricAqua.copy(alpha = 0.35f)),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("breakdown_button")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.ReceiptLong,
                                    contentDescription = null,
                                    tint = ElectricAqua,
                                    modifier = Modifier.size(15.dp)
                                )
                                Text(
                                    text = stringResource(R.string.breakdown_button),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = ElectricAqua,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            HorizontalDivider(color = SlateBorder)
            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Schedule,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = stringResource(R.string.est_time_format, hoursFormatted),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.testTag("est_hours_text")
                    )
                }
                Text(
                    text = metaRightText,
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (result.showOngoingBiweekly) {
                        ElectricAqua
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    },
                    fontWeight = if (result.showOngoingBiweekly) FontWeight.SemiBold else FontWeight.Normal,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.testTag("recurring_note_text")
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                GradientCopyButton(
                    onClick = onCopyClick,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("copy_quote_button")
                )
                Surface(
                    onClick = onShareClick,
                    shape = RoundedCornerShape(12.dp),
                    color = ElevatedSlateSurface,
                    border = BorderStroke(1.dp, SlateBorder),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("share_quote_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Share,
                            contentDescription = stringResource(R.string.share_quote_button),
                            tint = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = stringResource(R.string.share_quote_button),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            GoogleCalendarActionButton(
                onClick = onAddToCalendarClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("add_to_calendar_button")
            )
        }
    }
}

@Composable
fun GoogleCalendarActionButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        color = AquaContainer,
        border = BorderStroke(1.dp, ElectricAqua),
        modifier = modifier.height(48.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = Icons.Outlined.EventAvailable,
                contentDescription = null,
                tint = ElectricAqua,
                modifier = Modifier.size(19.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = stringResource(R.string.add_to_gcal_button),
                style = MaterialTheme.typography.labelLarge,
                color = ElectricAqua,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
fun GradientCopyButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .height(48.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(
                Brush.horizontalGradient(
                    colors = listOf(ElectricAqua, VividCobalt)
                )
            )
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = Icons.Outlined.ContentCopy,
                contentDescription = null,
                tint = OnAquaDark,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = stringResource(R.string.copy_quote_button),
                style = MaterialTheme.typography.labelLarge,
                color = OnAquaDark,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun QuoteBreakdownContent(
    result: QuoteResult,
    onCopyClick: () -> Unit,
    onShareClick: () -> Unit,
    onAddToCalendarClick: () -> Unit,
    onResetClick: (() -> Unit)? = null,
    showPriceHero: Boolean = false,
    modifier: Modifier = Modifier
) {
    val animatedTotal by animateIntAsState(
        targetValue = result.total,
        animationSpec = spring(stiffness = Spring.StiffnessMedium),
        label = "panelQuoteTotal"
    )
    val hoursFormatted = String.format(Locale.US, "%.1f", result.estimatedHours)

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        if (showPriceHero) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = QuoteDockStart,
                border = BorderStroke(1.5.dp, ElectricAqua.copy(alpha = 0.65f))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.linearGradient(
                                colors = listOf(QuoteDockStart, QuoteDockEnd)
                            )
                        )
                        .padding(18.dp)
                ) {
                    Text(
                        text = stringResource(R.string.estimated_flat_quote),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "\$$animatedTotal",
                        style = MaterialTheme.typography.displaySmall,
                        color = ElectricAqua,
                        modifier = Modifier.testTag("total_price_text")
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    HorizontalDivider(color = SlateBorder)
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = stringResource(R.string.est_time_format, hoursFormatted),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.testTag("est_hours_text")
                        )
                        Text(
                            text = if (result.showOngoingBiweekly) {
                                stringResource(R.string.ongoing_biweekly_format, result.ongoingBiweekly)
                            } else {
                                stringResource(R.string.effective_rate_format, result.effectiveHourlyRate)
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = if (result.showOngoingBiweekly) ElectricAqua else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.testTag("recurring_note_text")
                        )
                    }
                }
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.ReceiptLong,
                    contentDescription = null,
                    tint = ElectricAqua,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = stringResource(R.string.quote_breakdown_title),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }

            Surface(
                shape = RoundedCornerShape(14.dp),
                color = DeepFieldSurface,
                border = BorderStroke(1.dp, SlateBorder)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    result.breakdownLines.forEach { line ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = line.label,
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = line.detail,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            val sign = if (line.amount < 0) "-" else "+"
                            val absAmount = kotlin.math.abs(line.amount)
                            Text(
                                text = if (line == result.breakdownLines.first()) {
                                    "\$$absAmount"
                                } else {
                                    "$sign\$$absAmount"
                                },
                                style = MaterialTheme.typography.titleSmall,
                                color = if (line.isCredit) CreditMint else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }

                    HorizontalDivider(color = SlateBorder)

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = stringResource(R.string.rounded_flat_quote),
                                style = MaterialTheme.typography.titleMedium,
                                color = ElectricAqua
                            )
                            Text(
                                text = stringResource(R.string.rounding_policy_note),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Text(
                            text = "\$${result.total}",
                            style = MaterialTheme.typography.headlineSmall,
                            color = ElectricAqua
                        )
                    }
                }
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.AutoAwesome,
                    contentDescription = null,
                    tint = ElectricAqua,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = stringResource(R.string.client_message_preview_title),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }

            Surface(
                shape = RoundedCornerShape(14.dp),
                color = SlateCardSurface,
                border = BorderStroke(1.dp, ElectricAqua.copy(alpha = 0.35f))
            ) {
                Text(
                    text = result.clientMessage,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp)
                        .testTag("client_message_preview_text")
                )
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.CalendarMonth,
                    contentDescription = null,
                    tint = ElectricAqua,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = stringResource(R.string.calendar_preview_title),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }

            Surface(
                shape = RoundedCornerShape(14.dp),
                color = DeepFieldSurface,
                border = BorderStroke(1.dp, SlateBorder)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = result.calendarEvent.title,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = result.calendarEvent.timeWindowLabel,
                        style = MaterialTheme.typography.bodyMedium,
                        color = ElectricAqua
                    )
                    if (result.calendarEvent.location.isNotEmpty()) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.LocationOn,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(15.dp)
                            )
                            Text(
                                text = result.calendarEvent.location,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            GradientCopyButton(
                onClick = onCopyClick,
                modifier = Modifier
                    .weight(1f)
                    .testTag("breakdown_copy_button")
            )
            Surface(
                onClick = onShareClick,
                shape = RoundedCornerShape(12.dp),
                color = ElevatedSlateSurface,
                border = BorderStroke(1.dp, SlateBorder),
                modifier = Modifier
                    .height(48.dp)
                    .testTag("breakdown_share_button")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Share,
                        contentDescription = stringResource(R.string.share_quote_button),
                        tint = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = stringResource(R.string.share_quote_button),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
            if (onResetClick != null) {
                Surface(
                    onClick = onResetClick,
                    shape = RoundedCornerShape(12.dp),
                    color = DeepFieldSurface,
                    border = BorderStroke(1.dp, SlateBorder),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("panel_reset_button")
                ) {
                    Box(
                        modifier = Modifier.padding(horizontal = 12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Refresh,
                            contentDescription = stringResource(R.string.reset_button),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }

        GoogleCalendarActionButton(
            onClick = onAddToCalendarClick,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("breakdown_add_to_calendar_button")
        )
    }
}
