package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.outlined.Bathtub
import androidx.compose.material.icons.outlined.Bed
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.CleaningServices
import androidx.compose.material.icons.outlined.DirectionsCar
import androidx.compose.material.icons.outlined.HorizontalRule
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.Kitchen
import androidx.compose.material.icons.outlined.Layers
import androidx.compose.material.icons.outlined.LocalFireDepartment
import androidx.compose.material.icons.outlined.Pets
import androidx.compose.material.icons.outlined.Shower
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.outlined.Window
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Remove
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.ConditionOption
import com.example.model.QuoteAddon
import com.example.model.QuoteCalculator
import com.example.model.ServiceType
import com.example.model.StoriesOption
import com.example.ui.theme.AmberContainer
import com.example.ui.theme.AquaContainer
import com.example.ui.theme.CreditMint
import com.example.ui.theme.CreditMintContainer
import com.example.ui.theme.DeepFieldSurface
import com.example.ui.theme.ElectricAqua
import com.example.ui.theme.SlateBorder
import com.example.ui.theme.SlateCardSurface
import com.example.ui.theme.VividCobalt
import com.example.ui.theme.WarmAmber

@Composable
fun SectionHeader(
    title: String,
    icon: ImageVector,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = ElectricAqua,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = ElectricAqua,
                fontWeight = FontWeight.Bold
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        HorizontalDivider(
            thickness = 1.dp,
            color = MaterialTheme.colorScheme.outlineVariant
        )
    }
}

@Composable
fun ServiceTypeGrid(
    selected: ServiceType,
    onSelect: (ServiceType) -> Unit,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    val rows = ServiceType.entries.chunked(2)

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        rows.forEach { rowItems ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                rowItems.forEach { service ->
                    val isSelected = service == selected
                    val activeAccent = if (service.isWalkthrough) WarmAmber else ElectricAqua
                    val activeContainer = if (service.isWalkthrough) AmberContainer else AquaContainer

                    val bgColor by animateColorAsState(
                        targetValue = if (isSelected) activeContainer else DeepFieldSurface,
                        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                        label = "serviceBg"
                    )
                    val borderColor by animateColorAsState(
                        targetValue = if (isSelected) activeAccent else SlateBorder,
                        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                        label = "serviceBorder"
                    )

                    Surface(
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onSelect(service)
                        },
                        shape = RoundedCornerShape(12.dp),
                        color = bgColor,
                        border = BorderStroke(if (isSelected) 2.dp else 1.dp, borderColor),
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .testTag("service_type_${service.name.lowercase()}")
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 10.dp, vertical = 13.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = service.shortLabel,
                                style = MaterialTheme.typography.titleSmall,
                                color = if (isSelected) activeAccent else MaterialTheme.colorScheme.onSurface,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = service.subLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (isSelected) {
                                    activeAccent.copy(alpha = 0.85f)
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                },
                                textAlign = TextAlign.Center,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun RoomSteppersColumn(
    bedrooms: Int,
    fullBaths: Int,
    halfBaths: Int,
    onAdjustBedrooms: (Int) -> Unit,
    onAdjustFullBaths: (Int) -> Unit,
    onAdjustHalfBaths: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        HorizontalStepperRow(
            label = stringResource(R.string.bedrooms_label),
            value = bedrooms,
            min = QuoteCalculator.MIN_BEDROOMS,
            max = QuoteCalculator.MAX_BEDROOMS,
            icon = Icons.Outlined.Bed,
            tagPrefix = "bedrooms",
            onAdjust = onAdjustBedrooms
        )
        HorizontalStepperRow(
            label = stringResource(R.string.full_baths_label),
            value = fullBaths,
            min = QuoteCalculator.MIN_FULL_BATHS,
            max = QuoteCalculator.MAX_FULL_BATHS,
            icon = Icons.Outlined.Bathtub,
            tagPrefix = "full_baths",
            onAdjust = onAdjustFullBaths
        )
        HorizontalStepperRow(
            label = stringResource(R.string.half_baths_label),
            value = halfBaths,
            min = QuoteCalculator.MIN_HALF_BATHS,
            max = QuoteCalculator.MAX_HALF_BATHS,
            icon = Icons.Outlined.Shower,
            tagPrefix = "half_baths",
            onAdjust = onAdjustHalfBaths
        )
    }
}

@Composable
private fun HorizontalStepperRow(
    label: String,
    value: Int,
    min: Int,
    max: Int,
    icon: ImageVector,
    tagPrefix: String,
    onAdjust: (Int) -> Unit
) {
    val haptic = LocalHapticFeedback.current
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = DeepFieldSurface,
        border = BorderStroke(1.dp, SlateBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = ElectricAqua,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = label,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                StepperSquareButton(
                    icon = Icons.Rounded.Remove,
                    enabled = value > min,
                    contentDescription = stringResource(R.string.decrease_value_cd, label),
                    testTag = "${tagPrefix}_minus_button",
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onAdjust(-1)
                    }
                )
                Text(
                    text = value.toString(),
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onBackground,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .width(28.dp)
                        .testTag("${tagPrefix}_value")
                )
                StepperSquareButton(
                    icon = Icons.Rounded.Add,
                    enabled = value < max,
                    contentDescription = stringResource(R.string.increase_value_cd, label),
                    testTag = "${tagPrefix}_plus_button",
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onAdjust(1)
                    }
                )
            }
        }
    }
}

@Composable
private fun StepperSquareButton(
    icon: ImageVector,
    enabled: Boolean,
    contentDescription: String,
    testTag: String,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .size(44.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(if (enabled) AquaContainer else SlateCardSurface.copy(alpha = 0.4f))
            .border(
                width = 1.dp,
                color = if (enabled) ElectricAqua else SlateBorder,
                shape = RoundedCornerShape(10.dp)
            )
            .clickable(enabled = enabled, onClick = onClick)
            .testTag(testTag),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = if (enabled) ElectricAqua else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.35f),
            modifier = Modifier.size(22.dp)
        )
    }
}

@Composable
fun StoriesSelectorRow(
    selected: StoriesOption,
    onSelect: (StoriesOption) -> Unit,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = Icons.Outlined.Layers,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = stringResource(R.string.stories_label),
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            StoriesOption.entries.forEach { option ->
                val isSelected = option == selected
                SelectableOptionPill(
                    title = option.title,
                    subtitle = if (option.fee > 0) "(+\$${option.fee})" else null,
                    isSelected = isSelected,
                    testTag = "stories_${option.storiesCount}",
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onSelect(option)
                    },
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
fun ConditionSelectorRow(
    selected: ConditionOption,
    onSelect: (ConditionOption) -> Unit,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = Icons.Outlined.Tune,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = stringResource(R.string.condition_label),
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ConditionOption.entries.forEach { option ->
                val isSelected = option == selected
                SelectableOptionPill(
                    title = option.shortTitle,
                    subtitle = if (option.fee > 0) "(+\$${option.fee})" else null,
                    isSelected = isSelected,
                    testTag = "condition_${option.name.lowercase()}",
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onSelect(option)
                    },
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun SelectableOptionPill(
    title: String,
    subtitle: String?,
    isSelected: Boolean,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bgColor by animateColorAsState(
        targetValue = if (isSelected) AquaContainer else DeepFieldSurface,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "pillBg"
    )
    val borderColor by animateColorAsState(
        targetValue = if (isSelected) ElectricAqua else SlateBorder,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "pillBorder"
    )

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        color = bgColor,
        border = BorderStroke(if (isSelected) 2.dp else 1.dp, borderColor),
        modifier = modifier
            .minimumInteractiveComponentSize()
            .testTag(testTag)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = if (isSelected) ElectricAqua else MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (subtitle != null) {
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (isSelected) ElectricAqua else MaterialTheme.colorScheme.onSurfaceVariant,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
fun AddonToggleGrid(
    selectedAddons: Set<QuoteAddon>,
    onToggleAddon: (QuoteAddon) -> Unit,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    val rows = QuoteAddon.entries.chunked(2)

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        rows.forEach { rowItems ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                rowItems.forEach { addon ->
                    val isSelected = addon in selectedAddons
                    val activeAccent = if (addon.isCredit) CreditMint else ElectricAqua
                    val activeContainer = if (addon.isCredit) CreditMintContainer else AquaContainer

                    val bgColor by animateColorAsState(
                        targetValue = if (isSelected) activeContainer else DeepFieldSurface,
                        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                        label = "addonBg"
                    )
                    val borderColor by animateColorAsState(
                        targetValue = if (isSelected) activeAccent else SlateBorder,
                        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                        label = "addonBorder"
                    )

                    Surface(
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onToggleAddon(addon)
                        },
                        shape = RoundedCornerShape(12.dp),
                        color = bgColor,
                        border = BorderStroke(if (isSelected) 2.dp else 1.dp, borderColor),
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .testTag("addon_${addon.name.lowercase()}")
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 12.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = addon.icon(),
                                    contentDescription = null,
                                    tint = if (isSelected) activeAccent else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(18.dp)
                                )
                                Icon(
                                    imageVector = if (isSelected) {
                                        Icons.Rounded.CheckCircle
                                    } else {
                                        Icons.Outlined.CheckCircle
                                    },
                                    contentDescription = null,
                                    tint = if (isSelected) activeAccent else MaterialTheme.colorScheme.outline,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = addon.label,
                                style = MaterialTheme.typography.titleSmall,
                                color = if (isSelected) activeAccent else MaterialTheme.colorScheme.onSurface,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = addon.formattedPrice,
                                style = MaterialTheme.typography.labelMedium,
                                color = if (isSelected) {
                                    activeAccent
                                } else if (addon.isCredit) {
                                    CreditMint.copy(alpha = 0.85f)
                                } else {
                                    VividCobalt.copy(alpha = 0.9f)
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun QuoteAddon.icon(): ImageVector = when (this) {
    QuoteAddon.FRIDGE -> Icons.Outlined.Kitchen
    QuoteAddon.OVEN -> Icons.Outlined.LocalFireDepartment
    QuoteAddon.CABINETS -> Icons.Outlined.Inventory2
    QuoteAddon.WINDOWS -> Icons.Outlined.Window
    QuoteAddon.BASEBOARDS -> Icons.Outlined.HorizontalRule
    QuoteAddon.PETS -> Icons.Outlined.Pets
    QuoteAddon.TRAVEL -> Icons.Outlined.DirectionsCar
    QuoteAddon.CLIENT_SUPPLIES -> Icons.Outlined.CleaningServices
}
