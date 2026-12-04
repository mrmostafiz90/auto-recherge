package com.example.ui

import android.app.Activity
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.FormatListBulleted
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.R
import com.example.data.AutoRechargeState
import com.example.data.MnoOperator
import com.example.data.RechargeType
import com.example.ui.components.ClassicActionButton
import com.example.ui.components.ClassicDropdownBox
import com.example.ui.components.CloseSystemDialog
import com.example.ui.components.CreateAutoRuleDialog
import com.example.ui.components.IcyWaveBanner
import com.example.ui.components.LargeCenteredInputBox
import com.example.ui.components.OffersGridPanel
import com.example.ui.components.OperatorHelpBadge
import com.example.ui.components.OperatorPrefixGuideDialog
import com.example.ui.components.SystemMenuDialog
import com.example.ui.components.TransactionDataGrid
import com.example.ui.components.WorldMapPanel
import com.example.ui.theme.PlusJakartaSansFontFamily
import com.example.ui.theme.SpaceGroteskFontFamily
import com.example.ui.theme.SysBackground
import com.example.ui.theme.SysBorder
import com.example.ui.theme.SysBorderStrong
import com.example.ui.theme.SysPanelSurface
import com.example.ui.theme.SysStatusIndicator
import com.example.ui.theme.SysTextPrimary
import com.example.ui.theme.SysTitleBlue

private enum class PanelMode {
    MAIN_VIEW,
    OFFER
}

@Composable
fun AutoRechargeApp(
    viewModel: RechargeViewModel = viewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current

    var panelMode by remember { mutableStateOf(PanelMode.MAIN_VIEW) }
    var offerFilter by remember { mutableStateOf<MnoOperator?>(null) }
    var showMenuDialog by remember { mutableStateOf(false) }
    var showAddRuleDialog by remember { mutableStateOf(false) }
    var showPrefixHelp by remember { mutableStateOf(false) }
    var showCloseDialog by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        viewModel.events.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    if (panelMode == PanelMode.OFFER) {
        BackHandler { panelMode = PanelMode.MAIN_VIEW }
    }

    Scaffold(
        containerColor = SysBackground,
        contentWindowInsets = WindowInsets.safeDrawing,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 10.dp, vertical = 6.dp)
        ) {
            // Top Centered Underlined Title + Right List Menu Icon
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 4.dp)
            ) {
                Text(
                    text = stringResource(R.string.system_title),
                    fontFamily = SpaceGroteskFontFamily,
                    fontWeight = FontWeight.Normal,
                    fontSize = 24.sp,
                    color = SysTextPrimary,
                    textDecoration = TextDecoration.Underline,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(horizontal = 42.dp)
                )
                IconButton(
                    onClick = { showMenuDialog = true },
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .testTag("menu_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.FormatListBulleted,
                        contentDescription = stringResource(R.string.cd_menu_icon),
                        tint = SysTitleBlue,
                        modifier = Modifier.size(30.dp)
                    )
                }
            }

            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val isWide = maxWidth >= 600.dp

                if (isWide) {
                    // Exact 2-column desktop layout matching preview
                    Row(
                        modifier = Modifier.fillMaxSize(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        LeftControlPanel(
                            state = state,
                            panelMode = panelMode,
                            viewModel = viewModel,
                            onShowHelp = { showPrefixHelp = true },
                            onCloseClick = { showCloseDialog = true },
                            onMainViewClick = { panelMode = PanelMode.MAIN_VIEW },
                            onOfferClick = { panelMode = PanelMode.OFFER },
                            onOpenMenu = { showMenuDialog = true },
                            modifier = Modifier
                                .weight(0.47f)
                                .fillMaxHeight()
                        )

                        RightStatusAndGridPanel(
                            state = state,
                            panelMode = panelMode,
                            offerFilter = offerFilter,
                            onFilterChange = { offerFilter = it },
                            viewModel = viewModel,
                            modifier = Modifier
                                .weight(0.53f)
                                .fillMaxHeight()
                        )
                    }
                } else {
                    // Portrait mobile layout: same crisp controls on top + world map + table below
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        LeftControlPanel(
                            state = state,
                            panelMode = panelMode,
                            viewModel = viewModel,
                            onShowHelp = { showPrefixHelp = true },
                            onCloseClick = { showCloseDialog = true },
                            onMainViewClick = { panelMode = PanelMode.MAIN_VIEW },
                            onOfferClick = { panelMode = PanelMode.OFFER },
                            onOpenMenu = { showMenuDialog = true },
                            modifier = Modifier.fillMaxWidth()
                        )

                        RightStatusAndGridPanel(
                            state = state,
                            panelMode = panelMode,
                            offerFilter = offerFilter,
                            onFilterChange = { offerFilter = it },
                            viewModel = viewModel,
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f)
                        )
                    }
                }
            }
        }
    }

    if (showMenuDialog) {
        SystemMenuDialog(
            state = state,
            onDismiss = { showMenuDialog = false },
            onAddFunds = viewModel::addWalletFunds,
            onAddRuleClick = {
                showMenuDialog = false
                showAddRuleDialog = true
            },
            onToggleRule = viewModel::toggleAutoRule,
            onRunRule = viewModel::runAutoRuleNow,
            onDeleteRule = viewModel::deleteAutoRule,
            onClearHistory = viewModel::clearHistory,
            onResetDemoData = viewModel::resetDemoData
        )
    }

    if (showAddRuleDialog) {
        CreateAutoRuleDialog(
            onDismiss = { showAddRuleDialog = false },
            onSave = viewModel::addAutoRule
        )
    }

    if (showPrefixHelp) {
        OperatorPrefixGuideDialog(onDismiss = { showPrefixHelp = false })
    }

    if (showCloseDialog) {
        CloseSystemDialog(
            onDismiss = { showCloseDialog = false },
            onClearForm = viewModel::clearInputs,
            onExitApp = {
                showCloseDialog = false
                (context as? Activity)?.finish()
            }
        )
    }
}

@Composable
private fun LeftControlPanel(
    state: AutoRechargeState,
    panelMode: PanelMode,
    viewModel: RechargeViewModel,
    onShowHelp: () -> Unit,
    onCloseClick: () -> Unit,
    onMainViewClick: () -> Unit,
    onOfferClick: () -> Unit,
    onOpenMenu: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(7.dp)
    ) {
        // Row 1: Pre-Paid Dropdown + Developed By Info Box
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            ClassicDropdownBox(
                selectedLabel = state.selectedType.label,
                items = RechargeType.entries,
                itemLabel = { it.label },
                onItemSelected = viewModel::onTypeSelected,
                testTag = "type_dropdown",
                modifier = Modifier.weight(0.47f)
            )

            Column(
                modifier = Modifier
                    .weight(0.53f)
                    .height(44.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(SysPanelSurface)
                    .border(1.dp, SysBorder, RoundedCornerShape(4.dp))
                    .padding(horizontal = 6.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = stringResource(R.string.developed_by),
                    fontFamily = PlusJakartaSansFontFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = 11.sp,
                    color = SysTextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = stringResource(R.string.developer_phones),
                    fontFamily = PlusJakartaSansFontFamily,
                    fontSize = 10.sp,
                    color = SysTextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        // Row 2: Large Mobile No. Input
        LargeCenteredInputBox(
            value = state.mobileInput,
            onValueChange = viewModel::onMobileChanged,
            placeholder = stringResource(R.string.hint_mobile_no),
            keyboardType = KeyboardType.Phone,
            testTag = "mobile_no_input"
        )

        // Row 3: Large Taka Input
        LargeCenteredInputBox(
            value = state.takaInput,
            onValueChange = viewModel::onTakaChanged,
            placeholder = stringResource(R.string.hint_taka),
            keyboardType = KeyboardType.Number,
            testTag = "taka_input"
        )

        // Row 4: ?% Icon + Operator Dropdown
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OperatorHelpBadge(
                onClick = onShowHelp,
                contentDescriptionText = stringResource(R.string.cd_operator_help),
                modifier = Modifier.testTag("operator_help_button")
            )

            val resolvedLabel = if (state.selectedOperator == MnoOperator.AUTO && state.mobileInput.length >= 3) {
                "Auto (${MnoOperator.detectFromNumber(state.mobileInput).shortName})"
            } else if (state.selectedOperator == MnoOperator.AUTO) {
                ""
            } else {
                state.selectedOperator.displayName
            }

            ClassicDropdownBox(
                selectedLabel = resolvedLabel,
                items = MnoOperator.entries,
                itemLabel = {
                    if (it == MnoOperator.AUTO) "Auto Detect (by prefix)" else it.displayName
                },
                onItemSelected = viewModel::onOperatorSelected,
                testTag = "operator_dropdown",
                textStyle = androidx.compose.ui.text.TextStyle(
                    fontFamily = PlusJakartaSansFontFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = 15.sp,
                    color = SysTextPrimary
                ),
                modifier = Modifier.weight(1f)
            )
        }

        // Row 5: Multiplier Dropdown + X + SEND Button
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            ClassicDropdownBox(
                selectedLabel = state.multiplier.toString(),
                items = listOf(1, 2, 3, 4, 5, 10),
                itemLabel = { "${it}x" },
                onItemSelected = viewModel::onMultiplierSelected,
                testTag = "multiplier_dropdown",
                modifier = Modifier.width(74.dp)
            )

            Text(
                text = "X",
                fontFamily = SpaceGroteskFontFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 18.sp,
                color = SysTextPrimary
            )

            ClassicActionButton(
                text = if (state.isSending) "SENDING..." else stringResource(R.string.btn_send),
                isSendStyle = true,
                enabled = !state.isSending,
                onClick = viewModel::sendRecharge,
                testTag = "send_button",
                modifier = Modifier.weight(1f)
            )
        }

        // Row 6: Close | Main View | Offer
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            ClassicActionButton(
                text = stringResource(R.string.btn_close),
                onClick = onCloseClick,
                testTag = "close_button",
                modifier = Modifier.weight(0.95f)
            )
            ClassicActionButton(
                text = stringResource(R.string.btn_main_view),
                isActive = panelMode == PanelMode.MAIN_VIEW,
                onClick = onMainViewClick,
                testTag = "main_view_button",
                modifier = Modifier.weight(1.15f)
            )
            ClassicActionButton(
                text = stringResource(R.string.btn_offer),
                isActive = panelMode == PanelMode.OFFER,
                onClick = onOfferClick,
                testTag = "offer_button",
                modifier = Modifier.weight(0.95f)
            )
        }

        // Row 7: Bottom Decorative Icy Cyan Banner + Live Wallet Balance
        IcyWaveBanner(
            walletBalanceTaka = state.walletBalanceTaka,
            activeRuleCount = state.autoRules.count { it.isEnabled },
            onWalletTap = onOpenMenu
        )
    }
}

@Composable
private fun RightStatusAndGridPanel(
    state: AutoRechargeState,
    panelMode: PanelMode,
    offerFilter: MnoOperator?,
    onFilterChange: (MnoOperator?) -> Unit,
    viewModel: RechargeViewModel,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        WorldMapPanel(
            contentDescriptionText = stringResource(R.string.cd_world_map)
        )

        // Green status indicator + Last Update timestamp
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.padding(vertical = 2.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(16.dp)
                    .background(SysStatusIndicator, RoundedCornerShape(2.dp))
                    .border(1.dp, SysTextPrimary, RoundedCornerShape(2.dp))
            )
            Text(
                text = "Last Update: ${state.lastUpdateText}",
                fontFamily = PlusJakartaSansFontFamily,
                fontSize = 12.sp,
                color = SysTextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        when (panelMode) {
            PanelMode.MAIN_VIEW -> {
                TransactionDataGrid(
                    records = state.records,
                    onRowClick = viewModel::fillFromRecord,
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                )
            }
            PanelMode.OFFER -> {
                OffersGridPanel(
                    offers = viewModel.availableOffers,
                    selectedMnoFilter = offerFilter,
                    onFilterChange = onFilterChange,
                    onFillOffer = { offer ->
                        viewModel.applyOffer(offer, sendImmediately = false)
                    },
                    onSendOffer = { offer ->
                        viewModel.applyOffer(offer, sendImmediately = true)
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                )
            }
        }
    }
}
