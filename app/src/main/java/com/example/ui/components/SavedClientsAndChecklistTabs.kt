package com.example.ui.components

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Checklist
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Directions
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.PeopleOutline
import androidx.compose.material.icons.outlined.Phone
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.SavedClientEntity
import com.example.model.QuoteCalculator
import com.example.model.ScheduleDate
import com.example.model.WalkthroughChecklistDefaults
import com.example.ui.theme.AmberContainer
import com.example.ui.theme.AquaContainer
import com.example.ui.theme.CreditMint
import com.example.ui.theme.CreditMintContainer
import com.example.ui.theme.DeepFieldSurface
import com.example.ui.theme.ElectricAqua
import com.example.ui.theme.ElevatedSlateSurface
import com.example.ui.theme.OnAquaDark
import com.example.ui.theme.SlateBorder
import com.example.ui.theme.SlateCardSurface
import com.example.ui.theme.WarmAmber

@Composable
fun SavedClientsTabContent(
    clients: List<SavedClientEntity>,
    onLoadClient: (SavedClientEntity) -> Unit,
    onDirectionsClick: (String) -> Unit,
    onCallClick: (String) -> Unit,
    onDeleteClient: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = SlateCardSurface,
        border = BorderStroke(1.dp, SlateBorder)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            SectionHeader(
                title = stringResource(R.string.saved_clients_title),
                icon = Icons.Outlined.PeopleOutline
            )

            if (clients.isEmpty()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 28.dp, horizontal = 12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.BookmarkBorder,
                        contentDescription = null,
                        tint = ElectricAqua.copy(alpha = 0.7f),
                        modifier = Modifier.size(44.dp)
                    )
                    Text(
                        text = stringResource(R.string.saved_clients_empty_title),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = stringResource(R.string.saved_clients_empty_body),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                }
            } else {
                clients.forEach { client ->
                    SavedClientCard(
                        client = client,
                        onLoad = { onLoadClient(client) },
                        onDirections = { onDirectionsClick(client.jobAddress) },
                        onCall = { onCallClick(client.clientPhone) },
                        onDelete = { onDeleteClient(client.id) }
                    )
                }
            }
        }
    }
}

@Composable
private fun SavedClientCard(
    client: SavedClientEntity,
    onLoad: () -> Unit,
    onDirections: () -> Unit,
    onCall: () -> Unit,
    onDelete: () -> Unit
) {
    val badgeAccent = if (client.isWalkthrough) WarmAmber else ElectricAqua
    val badgeBg = if (client.isWalkthrough) AmberContainer else AquaContainer
    val dateFormatted = ScheduleDate.fromIsoString(client.jobDateIso).formatDisplay()
    val timeFormatted = QuoteCalculator.formatTime12Hour(client.startHour, client.startMinute)
    val bathText = QuoteCalculator.formatBathShort(client.fullBaths, client.halfBaths)

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = DeepFieldSurface,
        border = BorderStroke(1.dp, SlateBorder),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("saved_client_card_${client.id}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = client.clientName,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(badgeBg)
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                    ) {
                        Text(
                            text = if (client.isWalkthrough) {
                                "FREE WALKTHROUGH"
                            } else {
                                "\$${client.quotedTotal} • ${client.serviceLabel}"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = badgeAccent,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.testTag("delete_saved_client_${client.id}")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.DeleteOutline,
                        contentDescription = stringResource(R.string.delete_client_cd),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.CalendarMonth,
                    contentDescription = null,
                    tint = ElectricAqua,
                    modifier = Modifier.size(15.dp)
                )
                Text(
                    text = "$dateFormatted at $timeFormatted • ${client.bedrooms} bed / $bathText",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            if (client.jobAddress.isNotEmpty()) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.LocationOn,
                        contentDescription = null,
                        tint = CreditMint,
                        modifier = Modifier.size(15.dp)
                    )
                    Text(
                        text = client.jobAddress,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            if (client.clientPhone.isNotEmpty()) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Phone,
                        contentDescription = null,
                        tint = ElectricAqua,
                        modifier = Modifier.size(15.dp)
                    )
                    Text(
                        text = client.clientPhone,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            if (client.entryNotes.isNotEmpty()) {
                Text(
                    text = client.entryNotes,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    onClick = onLoad,
                    shape = RoundedCornerShape(10.dp),
                    color = AquaContainer,
                    border = BorderStroke(1.dp, ElectricAqua),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("load_saved_client_${client.id}")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Edit,
                            contentDescription = null,
                            tint = ElectricAqua,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = stringResource(R.string.load_client_button),
                            style = MaterialTheme.typography.labelLarge,
                            color = ElectricAqua
                        )
                    }
                }

                if (client.jobAddress.isNotEmpty()) {
                    Surface(
                        onClick = onDirections,
                        shape = RoundedCornerShape(10.dp),
                        color = CreditMintContainer,
                        border = BorderStroke(1.dp, CreditMint),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("maps_saved_client_${client.id}")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Directions,
                                contentDescription = null,
                                tint = CreditMint,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = stringResource(R.string.directions_short_button),
                                style = MaterialTheme.typography.labelLarge,
                                color = CreditMint
                            )
                        }
                    }
                }

                if (client.clientPhone.isNotEmpty()) {
                    Surface(
                        onClick = onCall,
                        shape = RoundedCornerShape(10.dp),
                        color = ElevatedSlateSurface,
                        border = BorderStroke(1.dp, SlateBorder),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("call_saved_client_${client.id}")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Phone,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = stringResource(R.string.call_short_button),
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ChecklistTabContent(
    checkedQuestions: Set<Int>,
    onToggleQuestion: (Int) -> Unit,
    onResetChecklist: () -> Unit,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    val questions = WalkthroughChecklistDefaults.questions
    val progress = if (questions.isEmpty()) 0f else checkedQuestions.size.toFloat() / questions.size

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = SlateCardSurface,
        border = BorderStroke(1.dp, SlateBorder)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            SectionHeader(
                title = stringResource(R.string.checklist_title),
                icon = Icons.Outlined.Checklist
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(
                        R.string.checklist_progress_format,
                        checkedQuestions.size,
                        questions.size
                    ),
                    style = MaterialTheme.typography.labelLarge,
                    color = if (checkedQuestions.size == questions.size) CreditMint else ElectricAqua
                )
                if (checkedQuestions.isNotEmpty()) {
                    Surface(
                        onClick = onResetChecklist,
                        shape = RoundedCornerShape(8.dp),
                        color = ElevatedSlateSurface,
                        border = BorderStroke(1.dp, SlateBorder),
                        modifier = Modifier.testTag("reset_checklist_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Refresh,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(15.dp)
                            )
                            Text(
                                text = stringResource(R.string.reset_checklist_button),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }

            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(50)),
                color = if (checkedQuestions.size == questions.size) CreditMint else ElectricAqua,
                trackColor = DeepFieldSurface
            )

            Column(modifier = Modifier.fillMaxWidth()) {
                questions.forEachIndexed { index, question ->
                    val checked = index in checkedQuestions
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(10.dp))
                            .clickable {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onToggleQuestion(index)
                            }
                            .padding(vertical = 8.dp, horizontal = 4.dp)
                            .testTag("checklist_item_$index"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Checkbox(
                            checked = checked,
                            onCheckedChange = {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onToggleQuestion(index)
                            },
                            colors = CheckboxDefaults.colors(
                                checkedColor = ElectricAqua,
                                uncheckedColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                checkmarkColor = OnAquaDark
                            )
                        )
                        Text(
                            text = question,
                            style = MaterialTheme.typography.bodyLarge,
                            color = if (checked) {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            } else {
                                MaterialTheme.colorScheme.onSurface
                            },
                            textDecoration = if (checked) TextDecoration.LineThrough else TextDecoration.None,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    if (index < questions.lastIndex) {
                        HorizontalDivider(color = SlateBorder)
                    }
                }
            }
        }
    }
}
