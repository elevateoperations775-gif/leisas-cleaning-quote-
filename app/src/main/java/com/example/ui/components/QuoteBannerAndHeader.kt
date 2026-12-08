package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.HelpOutline
import androidx.compose.material.icons.outlined.BookmarkAdd
import androidx.compose.material.icons.outlined.Directions
import androidx.compose.material.icons.outlined.EventAvailable
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.Sms
import androidx.compose.material3.AlertDialog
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.QuoteResult
import com.example.model.ServiceType
import com.example.ui.theme.AmberContainer
import com.example.ui.theme.AquaContainer
import com.example.ui.theme.CreditMint
import com.example.ui.theme.CreditMintContainer
import com.example.ui.theme.ElectricAqua
import com.example.ui.theme.ElevatedSlateSurface
import com.example.ui.theme.ObsidianBackground
import com.example.ui.theme.OnAquaDark
import com.example.ui.theme.QuoteDockEnd
import com.example.ui.theme.QuoteDockStart
import com.example.ui.theme.SlateBorder
import com.example.ui.theme.SlateCardSurface
import com.example.ui.theme.VividCobalt
import com.example.ui.theme.WarmAmber
import java.util.Locale

@Composable
fun AppTopHeader(
    onHelpClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(ObsidianBackground)
    ) {
        Image(
            painter = painterResource(id = R.drawable.img_header_banner_1796670123214),
            contentDescription = stringResource(R.string.header_banner_cd),
            contentScale = ContentScale.Crop,
            alpha = 0.65f,
            modifier = Modifier.matchParentSize()
        )
        Box(
            modifier = Modifier
                .matchParentSize()
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(
                            ObsidianBackground.copy(alpha = 0.94f),
                            ObsidianBackground.copy(alpha = 0.7f),
                            ObsidianBackground.copy(alpha = 0.3f)
                        )
                    )
                )
        )
        Box(
            modifier = Modifier
                .matchParentSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.Transparent,
                            ObsidianBackground.copy(alpha = 0.95f)
                        )
                    )
                )
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.app_header_title),
                    style = MaterialTheme.typography.headlineSmall,
                    color = ElectricAqua
                )
                Text(
                    text = stringResource(R.string.app_header_subtitle),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.width(10.dp))

            Surface(
                onClick = onHelpClick,
                shape = RoundedCornerShape(50),
                color = AquaContainer.copy(alpha = 0.9f),
                border = BorderStroke(1.dp, ElectricAqua),
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("help_button")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Outlined.HelpOutline,
                        contentDescription = null,
                        tint = ElectricAqua,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = stringResource(R.string.help_button),
                        style = MaterialTheme.typography.labelLarge,
                        color = ElectricAqua,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
fun BigPriceBanner(
    result: QuoteResult,
    serviceType: ServiceType,
    onTextClientClick: () -> Unit,
    onCalendarClick: () -> Unit,
    onDirectionsClick: () -> Unit,
    onSaveClick: () -> Unit,
    onBreakdownClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val animatedTotal by animateIntAsState(
        targetValue = result.total,
        animationSpec = spring(stiffness = Spring.StiffnessMedium),
        label = "bannerPriceTotal"
    )
    val accentColor by animateColorAsState(
        targetValue = if (result.isWalkthrough) WarmAmber else ElectricAqua,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "bannerAccent"
    )
    val hoursFormatted = String.format(Locale.US, "%.1f", result.estimatedHours)

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = QuoteDockEnd,
        border = BorderStroke(2.dp, accentColor)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        colors = if (result.isWalkthrough) {
                            listOf(AmberContainer.copy(alpha = 0.7f), QuoteDockEnd)
                        } else {
                            listOf(QuoteDockStart, QuoteDockEnd)
                        }
                    )
                )
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (result.isWalkthrough) {
                        stringResource(R.string.walkthrough_banner_sub)
                    } else {
                        serviceType.quoteLabel
                    },
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Surface(
                    onClick = onBreakdownClick,
                    shape = RoundedCornerShape(8.dp),
                    color = if (result.isWalkthrough) AmberContainer else AquaContainer,
                    border = BorderStroke(1.dp, accentColor.copy(alpha = 0.45f)),
                    modifier = Modifier.testTag("breakdown_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.ReceiptLong,
                            contentDescription = null,
                            tint = accentColor,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = stringResource(R.string.breakdown_button),
                            style = MaterialTheme.typography.labelSmall,
                            color = accentColor,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = if (result.isWalkthrough) {
                    stringResource(R.string.walkthrough_price_free)
                } else {
                    "\$$animatedTotal"
                },
                style = MaterialTheme.typography.displaySmall.copy(fontSize = 44.sp, lineHeight = 48.sp),
                color = accentColor,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.testTag("total_price_text")
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = if (result.isWalkthrough) {
                    stringResource(R.string.walkthrough_time_format, result.ongoingBiweekly)
                } else if (result.showOngoingBiweekly) {
                    "${stringResource(R.string.cleaning_time_format, hoursFormatted)} • ${stringResource(R.string.ongoing_biweekly_format, result.ongoingBiweekly)}"
                } else {
                    "${stringResource(R.string.cleaning_time_format, hoursFormatted)} • ${stringResource(R.string.effective_rate_format, result.effectiveHourlyRate)}"
                },
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center,
                modifier = Modifier.testTag("est_hours_text")
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Primary CTA: Text Client
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(
                        Brush.horizontalGradient(
                            colors = if (result.isWalkthrough) {
                                listOf(WarmAmber, Color(0xFFFF9100))
                            } else {
                                listOf(ElectricAqua, VividCobalt)
                            }
                        )
                    )
                    .clickable(onClick = onTextClientClick)
                    .testTag("copy_quote_button"),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Sms,
                        contentDescription = null,
                        tint = OnAquaDark,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = stringResource(
                            if (result.isWalkthrough) R.string.text_walkthrough_button else R.string.text_quote_button
                        ),
                        style = MaterialTheme.typography.labelLarge,
                        color = OnAquaDark,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Secondary Row: Put on Calendar | Get Directions
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    onClick = onCalendarClick,
                    shape = RoundedCornerShape(12.dp),
                    color = AquaContainer,
                    border = BorderStroke(1.5.dp, ElectricAqua),
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .testTag("add_to_calendar_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.EventAvailable,
                            contentDescription = null,
                            tint = ElectricAqua,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = stringResource(R.string.put_on_calendar_button),
                            style = MaterialTheme.typography.labelLarge,
                            color = ElectricAqua,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Surface(
                    onClick = onDirectionsClick,
                    shape = RoundedCornerShape(12.dp),
                    color = CreditMintContainer,
                    border = BorderStroke(1.5.dp, CreditMint),
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .testTag("get_directions_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Directions,
                            contentDescription = null,
                            tint = CreditMint,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = stringResource(R.string.get_directions_button),
                            style = MaterialTheme.typography.labelLarge,
                            color = CreditMint,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Save Client / Walkthrough Button
            Surface(
                onClick = onSaveClick,
                shape = RoundedCornerShape(12.dp),
                color = ElevatedSlateSurface,
                border = BorderStroke(1.dp, SlateBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("save_job_button")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.BookmarkAdd,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(
                            if (result.isWalkthrough) R.string.save_walkthrough_button else R.string.save_client_button
                        ),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

@Composable
fun HelpDialog(
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SlateCardSurface,
        shape = RoundedCornerShape(18.dp),
        title = {
            Text(
                text = stringResource(R.string.help_dialog_title),
                style = MaterialTheme.typography.headlineSmall,
                color = ElectricAqua
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                HelpStepItem(
                    title = stringResource(R.string.help_step_1_title),
                    body = stringResource(R.string.help_step_1_body)
                )
                HelpStepItem(
                    title = stringResource(R.string.help_step_2_title),
                    body = stringResource(R.string.help_step_2_body)
                )
                HelpStepItem(
                    title = stringResource(R.string.help_step_3_title),
                    body = stringResource(R.string.help_step_3_body)
                )
            }
        },
        confirmButton = {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Brush.horizontalGradient(listOf(ElectricAqua, VividCobalt)))
                    .clickable(onClick = onDismiss)
                    .testTag("help_got_it_button"),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = stringResource(R.string.got_it_button),
                    style = MaterialTheme.typography.labelLarge,
                    color = OnAquaDark,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    )
}

@Composable
private fun HelpStepItem(title: String, body: String) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onBackground,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = body,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
