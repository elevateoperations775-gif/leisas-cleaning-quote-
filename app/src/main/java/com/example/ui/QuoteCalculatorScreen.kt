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
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Checklist
import androidx.compose.material.icons.outlined.AddTask
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Calculate
import androidx.compose.material.icons.outlined.Checklist
import androidx.compose.material.icons.outlined.CleaningServices
import androidx.compose.material.icons.outlined.HomeWork
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.SavedClientEntity
import com.example.ui.components.AddonToggleGrid
import com.example.ui.components.AppTopHeader
import com.example.ui.components.BigPriceBanner
import com.example.ui.components.ChecklistTabContent
import com.example.ui.components.ClientAndScheduleFields
import com.example.ui.components.ConditionSelectorRow
import com.example.ui.components.HelpDialog
import com.example.ui.components.QuoteBreakdownContent
import com.example.ui.components.RoomSteppersColumn
import com.example.ui.components.SavedClientsTabContent
import com.example.ui.components.SectionHeader
import com.example.ui.components.ServiceTypeGrid
import com.example.ui.components.StoriesSelectorRow
import com.example.ui.theme.AquaContainer
import com.example.ui.theme.CreditMint
import com.example.ui.theme.CreditMintContainer
import com.example.ui.theme.ElectricAqua
import com.example.ui.theme.ElevatedSlateSurface
import com.example.ui.theme.ObsidianBackground
import com.example.ui.theme.OnAquaDark
import com.example.ui.theme.SlateBorder
import com.example.ui.theme.SlateCardSurface
import com.example.ui.theme.SoloCleanQuoteTheme
import com.example.viewmodel.AppTab
import com.example.viewmodel.QuoteUiState
import com.example.viewmodel.QuoteViewModel
import java.net.URLEncoder
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuoteCalculatorScreen(
    viewModel: QuoteViewModel
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val savedClients by viewModel.savedClients.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()

    val copiedMessage = stringResource(R.string.copied_snackbar)
    val copiedSmsMessage = stringResource(R.string.copied_opening_sms_snackbar)
    val openingGcalMessage = stringResource(R.string.opening_gcal_snackbar)
    val gcalErrorMessage = stringResource(R.string.gcal_error_snackbar)
    val openingMapsMessage = stringResource(R.string.opening_maps_snackbar)
    val mapsMissingAddressMessage = stringResource(R.string.maps_missing_address_snackbar)
    val mapsErrorMessage = stringResource(R.string.maps_error_snackbar)
    val savedClientMessage = stringResource(R.string.saved_client_snackbar)
    val savedWalkthroughMessage = stringResource(R.string.saved_walkthrough_snackbar)
    val deletedClientMessage = stringResource(R.string.deleted_client_snackbar)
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

    fun copyAndTextClient() {
        val message = uiState.result.clientMessage
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
        clipboard?.setPrimaryClip(ClipData.newPlainText("Cleaning Quote", message))

        val phone = uiState.input.clientPhone.trim()
        if (phone.isNotEmpty()) {
            val smsIntent = Intent(Intent.ACTION_SENDTO).apply {
                data = Uri.parse("smsto:${Uri.encode(phone)}")
                putExtra("sms_body", message)
            }
            try {
                context.startActivity(smsIntent)
                showFeedback(copiedSmsMessage)
                return
            } catch (_: ActivityNotFoundException) {
                // Fall back to clipboard-only confirmation below
            }
        }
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

    fun openGoogleMaps(address: String) {
        val cleanAddress = address.trim()
        if (cleanAddress.isEmpty()) {
            showFeedback(mapsMissingAddressMessage)
            return
        }
        val encoded = URLEncoder.encode(cleanAddress, "UTF-8")
        val geoIntent = Intent(Intent.ACTION_VIEW, Uri.parse("geo:0,0?q=$encoded"))
        try {
            context.startActivity(geoIntent)
            showFeedback(openingMapsMessage)
        } catch (_: ActivityNotFoundException) {
            try {
                val webIntent = Intent(
                    Intent.ACTION_VIEW,
                    Uri.parse("https://www.google.com/maps/search/?api=1&query=$encoded")
                )
                context.startActivity(webIntent)
                showFeedback(openingMapsMessage)
            } catch (_: ActivityNotFoundException) {
                showFeedback(mapsErrorMessage)
            }
        }
    }

    fun dialClientPhone(phone: String) {
        val cleanPhone = phone.trim()
        if (cleanPhone.isEmpty()) return
        val dialIntent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:${Uri.encode(cleanPhone)}"))
        try {
            context.startActivity(dialIntent)
        } catch (_: ActivityNotFoundException) {
            // No dialer on device
        }
    }

    fun saveJob() {
        viewModel.saveCurrentJob()
        showFeedback(
            if (uiState.result.isWalkthrough) savedWalkthroughMessage else savedClientMessage
        )
    }

    fun loadClient(entity: SavedClientEntity) {
        viewModel.loadSavedClient(entity)
        showFeedback(context.getString(R.string.loaded_client_snackbar, entity.clientName))
    }

    fun deleteClient(id: Long) {
        viewModel.deleteSavedClient(id)
        showFeedback(deletedClientMessage)
    }

    fun resetQuote() {
        viewModel.resetForm()
        showFeedback(resetMessage)
    }

    if (uiState.selectedTab != AppTab.QUOTE) {
        BackHandler {
            viewModel.selectTab(AppTab.QUOTE)
        }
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
                    AppBottomNavBar(
                        selectedTab = uiState.selectedTab,
                        savedCount = savedClients.size,
                        onSelectTab = viewModel::selectTab
                    )
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (isWideLayout) {
                    AppSideNavRail(
                        selectedTab = uiState.selectedTab,
                        savedCount = savedClients.size,
                        onSelectTab = viewModel::selectTab
                    )
                }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                ) {
                    AppTopHeader(onHelpClick = viewModel::openHelpDialog)

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .imePadding()
                            .verticalScroll(rememberScrollState()),
                        contentAlignment = Alignment.TopCenter
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .widthIn(max = 600.dp)
                                .padding(horizontal = 14.dp, vertical = 12.dp)
                                .let { if (isWideLayout) it.navigationBarsPadding() else it },
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            when (uiState.selectedTab) {
                                AppTab.QUOTE -> QuoteAndBookTabContent(
                                    uiState = uiState,
                                    viewModel = viewModel,
                                    onTextClientClick = ::copyAndTextClient,
                                    onCalendarClick = ::addToGoogleCalendar,
                                    onDirectionsClick = { openGoogleMaps(uiState.input.jobAddress) },
                                    onSaveClick = ::saveJob,
                                    onBreakdownClick = viewModel::openBreakdownSheet,
                                    onResetClick = ::resetQuote
                                )

                                AppTab.SAVED -> SavedClientsTabContent(
                                    clients = savedClients,
                                    onLoadClient = ::loadClient,
                                    onDirectionsClick = ::openGoogleMaps,
                                    onCallClick = ::dialClientPhone,
                                    onDeleteClient = ::deleteClient
                                )

                                AppTab.CHECKLIST -> ChecklistTabContent(
                                    checkedQuestions = uiState.checkedQuestions,
                                    onToggleQuestion = viewModel::toggleChecklistQuestion,
                                    onResetChecklist = viewModel::resetChecklist
                                )
                            }
                            Spacer(modifier = Modifier.height(16.dp))
                        }
                    }
                }
            }
        }

        if (uiState.showHelpDialog) {
            HelpDialog(onDismiss = viewModel::closeHelpDialog)
        }

        if (uiState.showBreakdownSheet) {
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
                            copyAndTextClient()
                            viewModel.closeBreakdownSheet()
                        },
                        onShareClick = {
                            shareClientQuote()
                            viewModel.closeBreakdownSheet()
                        },
                        onAddToCalendarClick = {
                            addToGoogleCalendar()
                            viewModel.closeBreakdownSheet()
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun QuoteAndBookTabContent(
    uiState: QuoteUiState,
    viewModel: QuoteViewModel,
    onTextClientClick: () -> Unit,
    onCalendarClick: () -> Unit,
    onDirectionsClick: () -> Unit,
    onSaveClick: () -> Unit,
    onBreakdownClick: () -> Unit,
    onResetClick: () -> Unit
) {
    BigPriceBanner(
        result = uiState.result,
        serviceType = uiState.input.serviceType,
        onTextClientClick = onTextClientClick,
        onCalendarClick = onCalendarClick,
        onDirectionsClick = onDirectionsClick,
        onSaveClick = onSaveClick,
        onBreakdownClick = onBreakdownClick
    )

    FormCardContainer {
        SectionHeader(
            title = stringResource(R.string.step_1_booking),
            icon = Icons.Outlined.CleaningServices
        )
        Spacer(modifier = Modifier.height(12.dp))
        ServiceTypeGrid(
            selected = uiState.input.serviceType,
            onSelect = viewModel::selectServiceType
        )
    }

    FormCardContainer {
        SectionHeader(
            title = stringResource(R.string.step_2_client_date),
            icon = Icons.Outlined.PersonOutline
        )
        Spacer(modifier = Modifier.height(12.dp))
        ClientAndScheduleFields(
            clientName = uiState.input.clientName,
            clientPhone = uiState.input.clientPhone,
            jobDate = uiState.input.jobDate,
            startHour = uiState.input.startHour,
            startMinute = uiState.input.startMinute,
            jobAddress = uiState.input.jobAddress,
            entryNotes = uiState.input.entryNotes,
            timeWindowLabel = uiState.result.calendarEvent.timeWindowLabel,
            recurrenceDisplay = uiState.input.serviceType.recurrenceDisplay,
            onClientNameChange = viewModel::updateClientName,
            onClientPhoneChange = viewModel::updateClientPhone,
            onDateChange = viewModel::updateJobDate,
            onTimeChange = viewModel::updateStartTime,
            onAddressChange = viewModel::updateJobAddress,
            onEntryNotesChange = viewModel::updateEntryNotes
        )
    }

    FormCardContainer {
        SectionHeader(
            title = stringResource(R.string.step_3_house_size),
            icon = Icons.Outlined.HomeWork
        )
        Spacer(modifier = Modifier.height(12.dp))
        RoomSteppersColumn(
            bedrooms = uiState.input.bedrooms,
            fullBaths = uiState.input.fullBaths,
            halfBaths = uiState.input.halfBaths,
            onAdjustBedrooms = viewModel::adjustBedrooms,
            onAdjustFullBaths = viewModel::adjustFullBaths,
            onAdjustHalfBaths = viewModel::adjustHalfBaths
        )
        Spacer(modifier = Modifier.height(14.dp))
        StoriesSelectorRow(
            selected = uiState.input.stories,
            onSelect = viewModel::selectStories
        )
        Spacer(modifier = Modifier.height(14.dp))
        ConditionSelectorRow(
            selected = uiState.input.condition,
            onSelect = viewModel::selectCondition
        )
    }

    FormCardContainer {
        SectionHeader(
            title = stringResource(R.string.step_4_extra_tasks),
            icon = Icons.Outlined.AddTask
        )
        Spacer(modifier = Modifier.height(12.dp))
        AddonToggleGrid(
            selectedAddons = uiState.input.selectedAddons,
            onToggleAddon = viewModel::toggleAddon
        )
        Spacer(modifier = Modifier.height(14.dp))
        Surface(
            onClick = onResetClick,
            shape = RoundedCornerShape(12.dp),
            color = ElevatedSlateSurface,
            border = BorderStroke(1.dp, SlateBorder),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("clear_start_new_button")
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = Icons.Outlined.Refresh,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = stringResource(R.string.clear_start_new_button),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

@Composable
private fun AppBottomNavBar(
    selectedTab: AppTab,
    savedCount: Int,
    onSelectTab: (AppTab) -> Unit
) {
    NavigationBar(
        containerColor = SlateCardSurface,
        contentColor = ElectricAqua,
        windowInsets = WindowInsets.navigationBars
    ) {
        NavigationBarItem(
            selected = selectedTab == AppTab.QUOTE,
            onClick = { onSelectTab(AppTab.QUOTE) },
            icon = {
                Icon(
                    imageVector = if (selectedTab == AppTab.QUOTE) Icons.Filled.Calculate else Icons.Outlined.Calculate,
                    contentDescription = stringResource(R.string.tab_quote_book)
                )
            },
            label = { Text(stringResource(R.string.tab_quote_book)) },
            colors = navBarItemColors(),
            modifier = Modifier.testTag("nav_tab_quote")
        )
        NavigationBarItem(
            selected = selectedTab == AppTab.SAVED,
            onClick = { onSelectTab(AppTab.SAVED) },
            icon = {
                BadgedBox(
                    badge = {
                        if (savedCount > 0) {
                            Badge(
                                containerColor = ElectricAqua,
                                contentColor = OnAquaDark
                            ) {
                                Text(savedCount.toString())
                            }
                        }
                    }
                ) {
                    Icon(
                        imageVector = if (selectedTab == AppTab.SAVED) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                        contentDescription = stringResource(R.string.tab_saved_clients)
                    )
                }
            },
            label = { Text(stringResource(R.string.tab_saved_clients)) },
            colors = navBarItemColors(),
            modifier = Modifier.testTag("nav_tab_saved")
        )
        NavigationBarItem(
            selected = selectedTab == AppTab.CHECKLIST,
            onClick = { onSelectTab(AppTab.CHECKLIST) },
            icon = {
                Icon(
                    imageVector = if (selectedTab == AppTab.CHECKLIST) Icons.Filled.Checklist else Icons.Outlined.Checklist,
                    contentDescription = stringResource(R.string.tab_checklist)
                )
            },
            label = { Text(stringResource(R.string.tab_checklist)) },
            colors = navBarItemColors(),
            modifier = Modifier.testTag("nav_tab_checklist")
        )
    }
}

@Composable
private fun AppSideNavRail(
    selectedTab: AppTab,
    savedCount: Int,
    onSelectTab: (AppTab) -> Unit
) {
    NavigationRail(
        containerColor = SlateCardSurface,
        contentColor = ElectricAqua
    ) {
        Spacer(modifier = Modifier.height(16.dp))
        NavigationRailItem(
            selected = selectedTab == AppTab.QUOTE,
            onClick = { onSelectTab(AppTab.QUOTE) },
            icon = {
                Icon(
                    imageVector = if (selectedTab == AppTab.QUOTE) Icons.Filled.Calculate else Icons.Outlined.Calculate,
                    contentDescription = stringResource(R.string.tab_quote_book)
                )
            },
            label = { Text(stringResource(R.string.tab_quote_book)) },
            colors = navRailItemColors(),
            modifier = Modifier.testTag("nav_tab_quote")
        )
        NavigationRailItem(
            selected = selectedTab == AppTab.SAVED,
            onClick = { onSelectTab(AppTab.SAVED) },
            icon = {
                BadgedBox(
                    badge = {
                        if (savedCount > 0) {
                            Badge(containerColor = ElectricAqua, contentColor = OnAquaDark) {
                                Text(savedCount.toString())
                            }
                        }
                    }
                ) {
                    Icon(
                        imageVector = if (selectedTab == AppTab.SAVED) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                        contentDescription = stringResource(R.string.tab_saved_clients)
                    )
                }
            },
            label = { Text(stringResource(R.string.tab_saved_clients)) },
            colors = navRailItemColors(),
            modifier = Modifier.testTag("nav_tab_saved")
        )
        NavigationRailItem(
            selected = selectedTab == AppTab.CHECKLIST,
            onClick = { onSelectTab(AppTab.CHECKLIST) },
            icon = {
                Icon(
                    imageVector = if (selectedTab == AppTab.CHECKLIST) Icons.Filled.Checklist else Icons.Outlined.Checklist,
                    contentDescription = stringResource(R.string.tab_checklist)
                )
            },
            label = { Text(stringResource(R.string.tab_checklist)) },
            colors = navRailItemColors(),
            modifier = Modifier.testTag("nav_tab_checklist")
        )
    }
}

@Composable
private fun navBarItemColors() = NavigationBarItemDefaults.colors(
    selectedIconColor = ElectricAqua,
    selectedTextColor = ElectricAqua,
    indicatorColor = AquaContainer,
    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
)

@Composable
private fun navRailItemColors() = NavigationRailItemDefaults.colors(
    selectedIconColor = ElectricAqua,
    selectedTextColor = ElectricAqua,
    indicatorColor = AquaContainer,
    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
)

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
private fun LeisaQuotePhonePreview() {
    SoloCleanQuoteTheme {
        QuoteCalculatorScreen(viewModel = remember { QuoteViewModel() })
    }
}

@Preview(showBackground = true, widthDp = 840, heightDp = 640)
@Composable
private fun LeisaQuoteTabletPreview() {
    SoloCleanQuoteTheme {
        QuoteCalculatorScreen(viewModel = remember { QuoteViewModel() })
    }
}
