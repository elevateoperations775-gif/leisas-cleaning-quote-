package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccessTime
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Clear
import androidx.compose.material.icons.outlined.EventRepeat
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Notes
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Phone
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDefaults
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.TimePickerDefaults
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.QuoteCalculator
import com.example.model.ScheduleDate
import com.example.ui.theme.AquaContainer
import com.example.ui.theme.DeepFieldSurface
import com.example.ui.theme.ElectricAqua
import com.example.ui.theme.OnAquaDark
import com.example.ui.theme.SlateBorder
import com.example.ui.theme.SlateCardSurface

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ClientAndScheduleFields(
    clientName: String,
    clientPhone: String,
    jobDate: ScheduleDate,
    startHour: Int,
    startMinute: Int,
    jobAddress: String,
    entryNotes: String,
    timeWindowLabel: String,
    recurrenceDisplay: String?,
    onClientNameChange: (String) -> Unit,
    onClientPhoneChange: (String) -> Unit,
    onDateChange: (ScheduleDate) -> Unit,
    onTimeChange: (Int, Int) -> Unit,
    onAddressChange: (String) -> Unit,
    onEntryNotesChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var showDateDialog by remember { mutableStateOf(false) }
    var showTimeDialog by remember { mutableStateOf(false) }
    val focusManager = LocalFocusManager.current

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        FormOutlinedField(
            value = clientName,
            onValueChange = onClientNameChange,
            label = stringResource(R.string.client_name_label),
            placeholder = stringResource(R.string.client_name_placeholder),
            icon = Icons.Outlined.Person,
            testTag = "client_name_input",
            imeAction = ImeAction.Next,
            keyboardType = KeyboardType.Text,
            onNext = { focusManager.moveFocus(FocusDirection.Down) },
            onDone = { focusManager.clearFocus() }
        )

        FormOutlinedField(
            value = clientPhone,
            onValueChange = onClientPhoneChange,
            label = stringResource(R.string.client_phone_label),
            placeholder = stringResource(R.string.client_phone_placeholder),
            icon = Icons.Outlined.Phone,
            testTag = "client_phone_input",
            imeAction = ImeAction.Next,
            keyboardType = KeyboardType.Phone,
            onNext = { focusManager.moveFocus(FocusDirection.Down) },
            onDone = { focusManager.clearFocus() }
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            PickerFieldCard(
                label = stringResource(R.string.cleaning_date_label),
                value = jobDate.formatDisplay(),
                icon = Icons.Outlined.CalendarMonth,
                testTag = "job_date_picker_button",
                onClick = { showDateDialog = true },
                modifier = Modifier.weight(1f)
            )
            PickerFieldCard(
                label = stringResource(R.string.start_time_label),
                value = QuoteCalculator.formatTime12Hour(startHour, startMinute),
                icon = Icons.Outlined.AccessTime,
                testTag = "job_time_picker_button",
                onClick = { showTimeDialog = true },
                modifier = Modifier.weight(1f)
            )
        }

        // Live calendar block preview strip
        Surface(
            shape = RoundedCornerShape(10.dp),
            color = AquaContainer.copy(alpha = 0.65f),
            border = BorderStroke(1.dp, ElectricAqua.copy(alpha = 0.35f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 9.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(7.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Schedule,
                        contentDescription = null,
                        tint = ElectricAqua,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = timeWindowLabel,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.Medium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.testTag("calendar_block_preview_text")
                    )
                }
                if (recurrenceDisplay != null) {
                    Spacer(modifier = Modifier.width(8.dp))
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(ElectricAqua.copy(alpha = 0.18f))
                            .padding(horizontal = 7.dp, vertical = 3.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.EventRepeat,
                                contentDescription = null,
                                tint = ElectricAqua,
                                modifier = Modifier.size(12.dp)
                            )
                            Text(
                                text = recurrenceDisplay,
                                style = MaterialTheme.typography.labelSmall,
                                color = ElectricAqua,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }

        FormOutlinedField(
            value = jobAddress,
            onValueChange = onAddressChange,
            label = stringResource(R.string.client_address_label),
            placeholder = stringResource(R.string.client_address_placeholder),
            icon = Icons.Outlined.LocationOn,
            testTag = "job_address_input",
            imeAction = ImeAction.Next,
            keyboardType = KeyboardType.Text,
            onNext = { focusManager.moveFocus(FocusDirection.Down) },
            onDone = { focusManager.clearFocus() }
        )

        FormOutlinedField(
            value = entryNotes,
            onValueChange = onEntryNotesChange,
            label = stringResource(R.string.entry_notes_label),
            placeholder = stringResource(R.string.entry_notes_placeholder),
            icon = Icons.Outlined.Notes,
            testTag = "entry_notes_input",
            imeAction = ImeAction.Done,
            keyboardType = KeyboardType.Text,
            singleLine = false,
            minLines = 2,
            maxLines = 4,
            onNext = { focusManager.clearFocus() },
            onDone = { focusManager.clearFocus() }
        )
    }

    if (showDateDialog) {
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = jobDate.toUtcMidnightMillis()
        )
        DatePickerDialog(
            onDismissRequest = { showDateDialog = false },
            colors = DatePickerDefaults.colors(containerColor = SlateCardSurface),
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let { selectedUtcMillis ->
                            onDateChange(ScheduleDate.fromUtcMidnightMillis(selectedUtcMillis))
                        }
                        showDateDialog = false
                    },
                    modifier = Modifier.testTag("date_picker_confirm_button")
                ) {
                    Text(
                        text = stringResource(R.string.confirm_label),
                        color = ElectricAqua,
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { showDateDialog = false }) {
                    Text(
                        text = stringResource(R.string.cancel_label),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        ) {
            DatePicker(
                state = datePickerState,
                colors = DatePickerDefaults.colors(
                    containerColor = SlateCardSurface,
                    titleContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    headlineContentColor = MaterialTheme.colorScheme.onBackground,
                    weekdayContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    dayContentColor = MaterialTheme.colorScheme.onSurface,
                    selectedDayContainerColor = ElectricAqua,
                    selectedDayContentColor = OnAquaDark,
                    todayDateBorderColor = ElectricAqua,
                    todayContentColor = ElectricAqua
                )
            )
        }
    }

    if (showTimeDialog) {
        val timePickerState = rememberTimePickerState(
            initialHour = startHour,
            initialMinute = startMinute,
            is24Hour = false
        )
        AlertDialog(
            onDismissRequest = { showTimeDialog = false },
            containerColor = SlateCardSurface,
            title = {
                Text(
                    text = stringResource(R.string.select_time_dialog_title),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
            },
            text = {
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    TimePicker(
                        state = timePickerState,
                        colors = TimePickerDefaults.colors(
                            clockDialColor = DeepFieldSurface,
                            selectorColor = ElectricAqua,
                            containerColor = SlateCardSurface,
                            periodSelectorBorderColor = SlateBorder,
                            periodSelectorSelectedContainerColor = AquaContainer,
                            periodSelectorSelectedContentColor = ElectricAqua,
                            periodSelectorUnselectedContainerColor = DeepFieldSurface,
                            periodSelectorUnselectedContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            timeSelectorSelectedContainerColor = AquaContainer,
                            timeSelectorSelectedContentColor = ElectricAqua,
                            timeSelectorUnselectedContainerColor = DeepFieldSurface,
                            timeSelectorUnselectedContentColor = MaterialTheme.colorScheme.onSurface,
                            clockDialSelectedContentColor = OnAquaDark,
                            clockDialUnselectedContentColor = MaterialTheme.colorScheme.onSurface
                        )
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onTimeChange(timePickerState.hour, timePickerState.minute)
                        showTimeDialog = false
                    },
                    modifier = Modifier.testTag("time_picker_confirm_button")
                ) {
                    Text(
                        text = stringResource(R.string.confirm_label),
                        color = ElectricAqua,
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { showTimeDialog = false }) {
                    Text(
                        text = stringResource(R.string.cancel_label),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        )
    }
}

@Composable
private fun PickerFieldCard(
    label: String,
    value: String,
    icon: ImageVector,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        color = DeepFieldSurface,
        border = BorderStroke(1.dp, SlateBorder),
        modifier = modifier
            .minimumInteractiveComponentSize()
            .testTag(testTag)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(5.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = ElectricAqua,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = value,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onBackground,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun FormOutlinedField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    placeholder: String,
    icon: ImageVector,
    testTag: String,
    imeAction: ImeAction,
    keyboardType: KeyboardType,
    singleLine: Boolean = true,
    minLines: Int = 1,
    maxLines: Int = 1,
    onNext: () -> Unit,
    onDone: () -> Unit
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = Modifier
            .fillMaxWidth()
            .testTag(testTag),
        label = {
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium
            )
        },
        placeholder = {
            Text(
                text = placeholder,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f)
            )
        },
        leadingIcon = {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = ElectricAqua,
                modifier = Modifier.size(20.dp)
            )
        },
        trailingIcon = {
            if (value.isNotEmpty()) {
                IconButton(
                    onClick = { onValueChange("") },
                    modifier = Modifier.testTag("${testTag}_clear_button")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Clear,
                        contentDescription = stringResource(R.string.clear_field_cd, label),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        },
        singleLine = singleLine,
        minLines = minLines,
        maxLines = maxLines,
        shape = RoundedCornerShape(12.dp),
        keyboardOptions = KeyboardOptions(
            capitalization = KeyboardCapitalization.Sentences,
            keyboardType = keyboardType,
            imeAction = imeAction
        ),
        keyboardActions = KeyboardActions(
            onNext = { onNext() },
            onDone = { onDone() }
        ),
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = DeepFieldSurface,
            unfocusedContainerColor = DeepFieldSurface,
            focusedBorderColor = ElectricAqua,
            unfocusedBorderColor = SlateBorder,
            focusedLabelColor = ElectricAqua,
            unfocusedLabelColor = MaterialTheme.colorScheme.onSurfaceVariant,
            cursorColor = ElectricAqua,
            focusedTextColor = MaterialTheme.colorScheme.onSurface,
            unfocusedTextColor = MaterialTheme.colorScheme.onSurface
        )
    )
}
