package com.example.ui

import android.content.ActivityNotFoundException
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.CalendarContract
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AddTask
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.HomeWork
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.R
import com.example.ui.components.AddonToggleGrid
import com.example.ui.components.ClientNameInput
import com.example.ui.components.ConditionSelectorRow
import com.example.ui.components.QuoteBreakdownContent
import com.example.ui.components.RoomSteppersRow
import com.example.ui.components.ScheduleJobFields
import com.example.ui.components.SectionHeader
import com.example.ui.components.ServiceTypeGrid
import com.example.ui.components.StickyQuoteDock
import com.example.ui.components.StoriesSelectorRow
import com.example.ui.components.WalkthroughHeader
import com.example.ui.theme.CreditMint
import com.example.ui.theme.CreditMintContainer
import com.example.ui.theme.ObsidianBackground
import com.example.ui.theme.SlateBorder
import com.example.ui.theme.SlateCardSurface
import com.example.ui.theme.SoloCleanQuoteTheme
import com.example.viewmodel.QuoteUiState
import com.example.viewmodel.QuoteViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuoteCalculatorScreen(
    viewModel: QuoteViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()

    val copiedMessage = stringResource(R.string.copied_snackbar)
    val openingGcalMessage = stringResource(R.string.opening_gcal_snackbar)
    val gcalErrorMessage = stringResource(R.string.gcal_error_snackbar)
    val resetMessage = stringResource(R.string.reset_snackbar)
    val shareChooserTitle = stringResource(R.string.share_chooser_title)

    fun showFeedback(message: String) {
        coroutineScope.launch {
            snackbarHostState.currentSnackbarData?.dismiss()
            snackbarHostState.showSnackbar(
                message = message,
                duration = SnackbarDuration.Short
            )
        }
    }

    fun copyClientQuote() {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
        clipboard?.setPrimaryClip(ClipData.newPlainText("Cleaning Quote", uiState.result.clientMessage))
        showFeedback(copiedMessage)
    }

    fun shareClientQuote() {
        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, uiState.result.clientMessage)
        }
        val chooser = Intent.createChooser(sendIntent, shareChooserTitle)
        context.startActivity(chooser)
    }

    fun addToGoogleCalendar() {
        val event = uiState.result.calendarEvent
        val nativeCalendarIntent = Intent(Intent.ACTION_INSERT).apply {
            data = CalendarContract.Events.CONTENT_URI
            putExtra(CalendarContract.EXTRA_EVENT_BEGIN_TIME, event.startTimeMillis)
            putExtra(CalendarContract.EXTRA_EVENT_END_TIME, event.endTimeMillis)
            putExtra(CalendarContract.Events.TITLE, event.title)
            putExtra(CalendarContract.Events.DESCRIPTION, event.description)
            if (event.location.isNotEmpty()) {
                putExtra(CalendarContract.Events.EVENT_LOCATION, event.location)
            }
            if (!event.rrule.isNullOrEmpty()) {
                putExtra(CalendarContract.Events.RRULE, event.rrule)
            }
        }

        try {
            context.startActivity(nativeCalendarIntent)
            showFeedback(openingGcalMessage)
        } catch (_: ActivityNotFoundException) {
            try {
                val webIntent = Intent(Intent.ACTION_VIEW, Uri.parse(event.googleCalendarWebUrl))
                context.startActivity(webIntent)
                showFeedback(openingGcalMessage)
            } catch (_: ActivityNotFoundException) {
                showFeedback(gcalErrorMessage)
            }
        }
    }

    fun resetQuote() {
        viewModel.resetForm()
        showFeedback(resetMessage)
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBackground)
    ) {
        val isWideLayout = maxWidth >= 720.dp

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = ObsidianBackground,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            snackbarHost = {
                SnackbarHost(hostState = snackbarHostState) { data ->
                    Snackbar(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                        shape = RoundedCornerShape(12.dp),
                        containerColor = CreditMintContainer,
                        contentColor = CreditMint
                    ) {
                        Text(
                            text = data.visuals.message,
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            },
            bottomBar = {
                if (!isWideLayout) {
                    StickyQuoteDock(
                        result = uiState.result,
                        onCopyClick = ::copyClientQuote,
                        onShareClick = ::shareClientQuote,
                        onAddToCalendarClick = ::addToGoogleCalendar,
                        onBreakdownClick = viewModel::openBreakdownSheet
                    )
                }
            }
        ) { innerPadding ->
            if (isWideLayout) {
                WideQuoteLayout(
                    uiState = uiState,
                    viewModel = viewModel,
                    onCopyClick = ::copyClientQuote,
                    onShareClick = ::shareClientQuote,
                    onAddToCalendarClick = ::addToGoogleCalendar,
                    onResetClick = ::resetQuote,
                    contentPadding = innerPadding
                )
            } else {
                CompactQuoteLayout(
                    uiState = uiState,
                    viewModel = viewModel,
                    onResetClick = ::resetQuote,
                    contentPadding = innerPadding
                )
            }
        }

        if (!isWideLayout && uiState.showBreakdownSheet) {
            BackHandler {
                viewModel.closeBreakdownSheet()
            }
            val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
            ModalBottomSheet(
                onDismissRequest = viewModel::closeBreakdownSheet,
                sheetState = sheetState,
                containerColor = SlateCardSurface,
                contentColor = MaterialTheme.colorScheme.onSurface,
                scrimColor = ObsidianBackground.copy(alpha = 0.72f)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .navigationBarsPadding()
                        .padding(horizontal = 20.dp)
                        .padding(bottom = 24.dp)
                ) {
                    QuoteBreakdownContent(
                        result = uiState.result,
                        onCopyClick = {
                            copyClientQuote()
                            viewModel.closeBreakdownSheet()
                        },
                        onShareClick = {
                            shareClientQuote()
                            viewModel.closeBreakdownSheet()
                        },
                        onAddToCalendarClick = {
                            addToGoogleCalendar()
                            viewModel.closeBreakdownSheet()
                        },
                        showPriceHero = false
                    )
                }
            }
        }
    }
}

@Composable
private fun CompactQuoteLayout(
    uiState: QuoteUiState,
    viewModel: QuoteViewModel,
    onResetClick: () -> Unit,
    contentPadding: PaddingValues
) {
    val scrollState = rememberScrollState()
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(contentPadding)
            .imePadding()
            .verticalScroll(scrollState)
    ) {
        WalkthroughHeader(onResetClick = onResetClick)

        Box(
            modifier = Modifier.fillMaxWidth(),
            contentAlignment = Alignment.TopCenter
        ) {
            QuoteFormCards(
                uiState = uiState,
                viewModel = viewModel,
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 600.dp)
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            )
        }
        Spacer(modifier = Modifier.height(16.dp))
    }
}

@Composable
private fun WideQuoteLayout(
    uiState: QuoteUiState,
    viewModel: QuoteViewModel,
    onCopyClick: () -> Unit,
    onShareClick: () -> Unit,
    onAddToCalendarClick: () -> Unit,
    onResetClick: () -> Unit,
    contentPadding: PaddingValues
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(contentPadding)
            .navigationBarsPadding()
    ) {
        WalkthroughHeader(onResetClick = onResetClick)

        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            Column(
                modifier = Modifier
                    .weight(1.15f)
                    .fillMaxHeight()
                    .imePadding()
                    .verticalScroll(rememberScrollState())
            ) {
                QuoteFormCards(
                    uiState = uiState,
                    viewModel = viewModel,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(20.dp))
            }

            Surface(
                modifier = Modifier
                    .weight(0.85f)
                    .fillMaxHeight(),
                shape = RoundedCornerShape(18.dp),
                color = SlateCardSurface,
                border = BorderStroke(1.dp, SlateBorder)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(18.dp)
                ) {
                    QuoteBreakdownContent(
                        result = uiState.result,
                        onCopyClick = onCopyClick,
                        onShareClick = onShareClick,
                        onAddToCalendarClick = onAddToCalendarClick,
                        onResetClick = onResetClick,
                        showPriceHero = true
                    )
                }
            }
        }
    }
}

@Composable
private fun QuoteFormCards(
    uiState: QuoteUiState,
    viewModel: QuoteViewModel,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        FormCardContainer {
            SectionHeader(
                title = stringResource(R.string.section_client_service),
                icon = Icons.Outlined.PersonOutline
            )
            Spacer(modifier = Modifier.height(14.dp))
            ClientNameInput(
                value = uiState.input.clientName,
                onValueChange = viewModel::updateClientName
            )
            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = stringResource(R.string.service_type_label),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(8.dp))
            ServiceTypeGrid(
                selected = uiState.input.serviceType,
                onSelect = viewModel::selectServiceType
            )
        }

        FormCardContainer {
            SectionHeader(
                title = stringResource(R.string.section_home_layout),
                icon = Icons.Outlined.HomeWork
            )
            Spacer(modifier = Modifier.height(14.dp))
            RoomSteppersRow(
                bedrooms = uiState.input.bedrooms,
                fullBaths = uiState.input.fullBaths,
                halfBaths = uiState.input.halfBaths,
                onAdjustBedrooms = viewModel::adjustBedrooms,
                onAdjustFullBaths = viewModel::adjustFullBaths,
                onAdjustHalfBaths = viewModel::adjustHalfBaths
            )
            Spacer(modifier = Modifier.height(16.dp))
            StoriesSelectorRow(
                selected = uiState.input.stories,
                onSelect = viewModel::selectStories
            )
            Spacer(modifier = Modifier.height(16.dp))
            ConditionSelectorRow(
                selected = uiState.input.condition,
                onSelect = viewModel::selectCondition
            )
        }

        FormCardContainer {
            SectionHeader(
                title = stringResource(R.string.section_addons),
                icon = Icons.Outlined.AddTask
            )
            Spacer(modifier = Modifier.height(12.dp))
            AddonToggleGrid(
                selectedAddons = uiState.input.selectedAddons,
                onToggleAddon = viewModel::toggleAddon
            )
        }

        FormCardContainer {
            SectionHeader(
                title = stringResource(R.string.section_schedule_job),
                icon = Icons.Outlined.CalendarMonth
            )
            Spacer(modifier = Modifier.height(14.dp))
            ScheduleJobFields(
                jobDate = uiState.input.jobDate,
                startHour = uiState.input.startHour,
                startMinute = uiState.input.startMinute,
                jobAddress = uiState.input.jobAddress,
                entryNotes = uiState.input.entryNotes,
                timeWindowLabel = uiState.result.calendarEvent.timeWindowLabel,
                recurrenceDisplay = uiState.input.serviceType.recurrenceDisplay,
                onDateChange = viewModel::updateJobDate,
                onTimeChange = viewModel::updateStartTime,
                onAddressChange = viewModel::updateJobAddress,
                onEntryNotesChange = viewModel::updateEntryNotes
            )
        }
    }
}

@Composable
private fun FormCardContainer(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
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
                .padding(16.dp)
        ) {
            content()
        }
    }
}

@Preview(showBackground = true, widthDp = 412, heightDp = 915)
@Composable
private fun QuoteCalculatorPhonePreview() {
    SoloCleanQuoteTheme {
        QuoteCalculatorScreen(viewModel = remember { QuoteViewModel() })
    }
}

@Preview(showBackground = true, widthDp = 840, heightDp = 640)
@Composable
private fun QuoteCalculatorTabletPreview() {
    SoloCleanQuoteTheme {
        QuoteCalculatorScreen(viewModel = remember { QuoteViewModel() })
    }
}
