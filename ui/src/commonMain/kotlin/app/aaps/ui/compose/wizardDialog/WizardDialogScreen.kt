package app.aaps.ui.compose.wizardDialog

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.MultiChoiceSegmentedButtonRow
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.PlainTooltip
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TooltipAnchorPosition
import androidx.compose.material3.TooltipBox
import androidx.compose.material3.TooltipDefaults
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.rememberTooltipState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.layout
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.semantics.collapse
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.expand
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.aaps.core.data.configuration.Constants
import app.aaps.core.data.format.NumberFormat
import app.aaps.core.data.model.CarbsType
import app.aaps.core.interfaces.InterfacesStrings
import app.aaps.core.interfaces.navigation.ElementType
import app.aaps.core.interfaces.utils.DecimalFormatter
import app.aaps.core.keys.interfaces.TextRef
import app.aaps.core.ui.CoreUiStrings
import app.aaps.core.ui.compose.AapsTopAppBar
import app.aaps.core.ui.compose.ExpandableNumberInputRow
import app.aaps.core.ui.compose.ExpandableRowHeader
import app.aaps.core.ui.compose.NumberInputRow
import app.aaps.core.ui.compose.QuickAddButtons
import app.aaps.core.ui.compose.TimeOffsetRow
import app.aaps.core.ui.compose.bottomBarSafeArea
import app.aaps.core.ui.compose.clearFocusOnTap
import app.aaps.core.ui.compose.consumeOverscroll
import app.aaps.core.ui.compose.dialogs.ElementConfirmationDialog
import app.aaps.core.ui.compose.icons.IcBread
import app.aaps.core.ui.compose.icons.IcCake
import app.aaps.core.ui.compose.icons.IcPizza
import app.aaps.core.ui.compose.icons.IcTtManual
import app.aaps.core.ui.compose.metroViewModel
import app.aaps.core.ui.compose.navigation.color
import app.aaps.core.ui.compose.navigation.icon
import app.aaps.core.ui.compose.navigation.label
import app.aaps.core.ui.compose.preference.PreferenceSheetContent
import app.aaps.core.ui.compose.preference.PreferenceSubScreenDef
import app.aaps.core.ui.compose.rememberBringIntoViewOnExpand
import app.aaps.core.ui.compose.stringResource
import app.aaps.core.ui.compose.stringResourceOrNull
import app.aaps.ui.UiStrings
import app.aaps.ui.compose.components.RecordOnlyBanner
import app.aaps.ui.compose.components.SmbBeingDeliveredBanner
import kotlinx.coroutines.launch

@Composable
fun WizardDialogScreen(
    viewModel: WizardDialogViewModel = metroViewModel(),
    wizardSettingsDef: PreferenceSubScreenDef,
    onNavigateBack: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    // Observe side effects
    LaunchedEffect(Unit) {
        viewModel.sideEffect.collect { effect ->
            when (effect) {
                is WizardDialogViewModel.SideEffect.NavigateBack -> onNavigateBack()
            }
        }
    }

    // Dialog states (rememberSaveable to survive rotation)
    var showConfirmation by rememberSaveable { mutableStateOf(false) }
    var showNoAction by rememberSaveable { mutableStateOf(false) }
    var showRecordOnly by rememberSaveable { mutableStateOf(false) }
    var showSettings by rememberSaveable { mutableStateOf(false) }

    // Settings bottom sheet
    if (showSettings) {
        WizardSettingsSheet(
            settingsDef = wizardSettingsDef,
            onDismiss = {
                showSettings = false
                viewModel.refreshAfterSettings()
            }
        )
    }

    // --- Confirmation flow ---
    if (showConfirmation) {
        showConfirmation = false
        when {
            !viewModel.hasAction()   -> showNoAction = true
            uiState.forcedRecordOnly -> showRecordOnly = true
            else                     -> viewModel.deliverManualWizard()
        }
    }

    // No action dialog
    if (showNoAction) {
        ElementConfirmationDialog(
            elementType = ElementType.BOLUS_WIZARD,
            message = stringResource(CoreUiStrings.no_action_selected),
            onConfirm = { showNoAction = false },
            onDismiss = { showNoAction = false }
        )
    }

    if (showRecordOnly) {
        ElementConfirmationDialog(
            elementType = ElementType.BOLUS_WIZARD,
            lines = viewModel.getConfirmationSummary(),
            onConfirm = {
                viewModel.recordOnly()
                onNavigateBack()
            },
            onDismiss = { showRecordOnly = false }
        )
    }

    WizardDialogContent(
        uiState = uiState,
        decimalFormatter = viewModel.decimalFormatter,
        unitsLabel = uiState.units.displayLabel,
        onBgChange = { viewModel.updateBg(it) },
        onCarbsChange = { viewModel.updateCarbs(it.toInt()) },
        onAddCarbs = viewModel::addCarbs,
        onCarbsTypeChange = viewModel::updateCarbsType,
        onPercentageChange = { viewModel.updatePercentage(it.toInt()) },
        onDirectCorrectionChange = { viewModel.updateDirectCorrection(it) },
        onCarbTimeChange = { viewModel.updateCarbTime(it.toInt()) },
        onNotesChange = viewModel::updateNotes,
        onProfileSelect = viewModel::selectProfile,
        onBgToggle = viewModel::toggleBg,
        onTTToggle = viewModel::toggleTT,
        onTrendToggle = viewModel::toggleTrend,
        onIOBToggle = viewModel::toggleIOB,
        onCOBToggle = viewModel::toggleCOB,
        onAlarmToggle = viewModel::toggleAlarm,
        onCalculationExpandToggle = viewModel::toggleCalculationExpanded,
        onNavigateBack = onNavigateBack,
        onConfirmClick = { showConfirmation = true },
        onSettingsClick = { showSettings = true }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun WizardDialogContent(
    uiState: WizardDialogUiState,
    decimalFormatter: DecimalFormatter,
    unitsLabel: String,
    onBgChange: (Double) -> Unit,
    onCarbsChange: (Double) -> Unit,
    onAddCarbs: (Int) -> Unit,
    onCarbsTypeChange: (CarbsType) -> Unit,
    onPercentageChange: (Double) -> Unit,
    onDirectCorrectionChange: (Double) -> Unit,
    onCarbTimeChange: (Double) -> Unit,
    onNotesChange: (String) -> Unit,
    onProfileSelect: (Int) -> Unit,
    onBgToggle: (Boolean) -> Unit,
    onTTToggle: (Boolean) -> Unit,
    onTrendToggle: (Boolean) -> Unit,
    onIOBToggle: (Boolean) -> Unit,
    onCOBToggle: (Boolean) -> Unit,
    onAlarmToggle: (Boolean) -> Unit,
    onCalculationExpandToggle: () -> Unit,
    onNavigateBack: () -> Unit,
    onConfirmClick: () -> Unit,
    onSettingsClick: () -> Unit
) {
    val focusManager = LocalFocusManager.current
    val scrollState = rememberScrollState()
    val inputScrollAnchor = remember(scrollState) { WizardInputScrollAnchor(scrollState) }
    LaunchedEffect(scrollState) {
        snapshotFlow { scrollState.isScrollInProgress }.collect { scrolling ->
            if (scrolling) inputScrollAnchor.clear()
        }
    }

    Scaffold(
        topBar = {
            Column {
                AapsTopAppBar(
                    title = { Text((stringResourceOrNull(ElementType.BOLUS_WIZARD.label()) ?: "")) },
                    navigationIcon = {
                        IconButton(onClick = onNavigateBack) {
                            Icon(
                                imageVector = Icons.Filled.Close,
                                contentDescription = stringResource(CoreUiStrings.close)
                            )
                        }
                    },
                    actions = {
                        IconButton(onClick = onSettingsClick) {
                            Icon(
                                imageVector = Icons.Default.Settings,
                                contentDescription = stringResource(CoreUiStrings.settings),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                )
                if (uiState.forcedRecordOnly) RecordOnlyBanner()
                if (uiState.waitsForSmb) SmbBeingDeliveredBanner()
            }
        },
        bottomBar = {
            val confirmDescription = stringResource(CoreUiStrings.confirm)
            Button(
                onClick = {
                    focusManager.clearFocus()
                    onConfirmClick()
                },
                enabled = uiState.okVisible && !uiState.waitsForSmb,
                modifier = Modifier
                    .fillMaxWidth()
                    .bottomBarSafeArea()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
                    .semantics { contentDescription = confirmDescription }
            ) {
                Icon(
                    imageVector = Icons.Filled.Check,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                if (uiState.totalInsulin > 0.0) {
                    Text(stringResource(InterfacesStrings.format_insulin_units, uiState.totalInsulin))
                }
                if (uiState.totalInsulin > 0.0 && (uiState.effectiveCarbs > 0 || uiState.eCarbs > 0)) {
                    Spacer(modifier = Modifier.width(4.dp))
                }
                if (uiState.effectiveCarbs > 0 || uiState.eCarbs > 0) {
                    Text(
                        if (uiState.eCarbs > 0) stringResource(CoreUiStrings.format_carbs_split, uiState.effectiveCarbs, uiState.eCarbs)
                        else stringResource(InterfacesStrings.format_carbs, uiState.effectiveCarbs)
                    )
                }
                if (!uiState.okVisible) {
                    Text(stringResource(CoreUiStrings.ok))
                }
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .consumeOverscroll()
                .layout { measurable, constraints ->
                    val placeable = measurable.measure(constraints)
                    inputScrollAnchor.restore()
                    layout(placeable.width, placeable.height) {
                        placeable.placeRelative(0, 0)
                    }
                }
                .verticalScroll(scrollState)
                .clearFocusOnTap(focusManager)
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // --- Calculation Card (expandable, at top) ---
            val calculationExpandRequester = rememberBringIntoViewOnExpand(uiState.calculationExpanded)
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .bringIntoViewRequester(calculationExpandRequester)
                    .onSizeChanged { inputScrollAnchor.updateCalculationHeight(it.height) },
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onCalculationExpandToggle() },
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        BasicText(
                            text = stringResource(CoreUiStrings.wizard_calculation),
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = LocalContentColor.current
                            ),
                            autoSize = TextAutoSize.StepBased(minFontSize = 11.sp, maxFontSize = 16.sp, stepSize = 1.sp),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(4.dp, Alignment.End),
                            itemVerticalAlignment = Alignment.CenterVertically
                        ) {
                            if (uiState.hasResult && (uiState.totalInsulin > 0.0 || uiState.carbs > 0)) {
                                if (uiState.totalInsulin > 0.0) {
                                    Text(
                                        text = stringResource(InterfacesStrings.format_insulin_units, uiState.totalInsulin),
                                        fontWeight = FontWeight.Bold,
                                        color = ElementType.INSULIN.color()
                                    )
                                }
                                if (uiState.effectiveCarbs > 0 || uiState.eCarbs > 0) {
                                    Text(
                                        text = if (uiState.eCarbs > 0) stringResource(CoreUiStrings.format_carbs_split, uiState.effectiveCarbs, uiState.eCarbs)
                                        else stringResource(InterfacesStrings.format_carbs, uiState.effectiveCarbs),
                                        fontWeight = FontWeight.Bold,
                                        color = ElementType.CARBS.color()
                                    )
                                }
                                val hasPercentage = uiState.percentage != 100
                                val hasCorrection = uiState.directCorrection != 0.0
                                if (hasPercentage || hasCorrection) {
                                    val percentageText = stringResource(CoreUiStrings.units_format_percent, uiState.percentage)
                                    val correctionText = stringResource(CoreUiStrings.format_insulin_units_signed, uiState.directCorrection)
                                    val extras = when {
                                        hasPercentage && hasCorrection -> stringResource(UiStrings.wizard_percentage_and_correction, percentageText, correctionText)
                                        hasPercentage                  -> percentageText
                                        else                           -> correctionText
                                    }
                                    val extrasText = stringResource(CoreUiStrings.value_in_parentheses, extras)
                                    val percentageColor = ElementType.CARBS.color()
                                    val correctionColor = ElementType.INSULIN.color()
                                    Text(
                                        text = buildAnnotatedString {
                                            append(extrasText)
                                            if (hasPercentage) colorPart(extrasText, percentageText, percentageColor)
                                            if (hasCorrection) colorPart(extrasText, correctionText, correctionColor)
                                        },
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            } else if (uiState.hasResult && uiState.carbsEquivalent > 0) {
                                Text(
                                    text = stringResource(UiStrings.missing_carbs, uiState.carbsEquivalent.toInt()),
                                    fontWeight = FontWeight.Bold,
                                    color = ElementType.CARBS.color()
                                )
                            }
                        }
                        Icon(
                            imageVector = if (uiState.calculationExpanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                            contentDescription = stringResource(if (uiState.calculationExpanded) CoreUiStrings.collapse else CoreUiStrings.expand),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Row(
                        modifier = Modifier.padding(top = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        MultiChoiceSegmentedButtonRow(
                            modifier = Modifier.weight(1f)
                        ) {
                            SegmentedButton(
                                checked = uiState.useBg,
                                onCheckedChange = onBgToggle,
                                shape = SegmentedButtonDefaults.itemShape(0, 5),
                                icon = {}
                            ) {
                                Icon(
                                    imageVector = ElementType.BG_CHECK.icon(),
                                    contentDescription = stringResource(CoreUiStrings.wizard_include_bg),
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                            SegmentedButton(
                                checked = uiState.useTT && uiState.hasTempTarget && uiState.useBg,
                                onCheckedChange = onTTToggle,
                                shape = SegmentedButtonDefaults.itemShape(1, 5),
                                enabled = uiState.hasTempTarget && uiState.useBg,
                                icon = {}
                            ) {
                                Icon(
                                    imageVector = IcTtManual,
                                    contentDescription = stringResource(CoreUiStrings.wizard_include_tt),
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                            SegmentedButton(
                                checked = uiState.useTrend,
                                onCheckedChange = onTrendToggle,
                                shape = SegmentedButtonDefaults.itemShape(2, 5),
                                icon = {}
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.TrendingUp,
                                    contentDescription = stringResource(CoreUiStrings.wizard_include_trend),
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                            SegmentedButton(
                                checked = uiState.useIOB,
                                onCheckedChange = onIOBToggle,
                                shape = SegmentedButtonDefaults.itemShape(3, 5),
                                icon = {}
                            ) {
                                Icon(
                                    imageVector = ElementType.INSULIN.icon(),
                                    contentDescription = stringResource(CoreUiStrings.wizard_include_iob),
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                            SegmentedButton(
                                checked = uiState.useCOB,
                                onCheckedChange = onCOBToggle,
                                shape = SegmentedButtonDefaults.itemShape(4, 5),
                                icon = {}
                            ) {
                                Icon(
                                    imageVector = ElementType.COB.icon(),
                                    contentDescription = stringResource(CoreUiStrings.wizard_include_cob),
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                        }

                        val includeTooltipState = rememberTooltipState()
                        val includeScope = rememberCoroutineScope()
                        TooltipBox(
                            positionProvider = TooltipDefaults.rememberTooltipPositionProvider(TooltipAnchorPosition.Above),
                            tooltip = {
                                PlainTooltip {
                                    Text(stringResource(UiStrings.wizard_include_info))
                                }
                            },
                            state = includeTooltipState
                        ) {
                            IconButton(
                                onClick = { includeScope.launch { includeTooltipState.show() } },
                                modifier = Modifier.size(32.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Info,
                                    contentDescription = stringResource(CoreUiStrings.carousel_show_card),
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }

                    AnimatedVisibility(
                        visible = uiState.calculationExpanded,
                        enter = expandVertically(),
                        exit = shrinkVertically()
                    ) {
                        Column(
                            modifier = Modifier.padding(top = 8.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            if (uiState.hasResult) {
                                if (uiState.useBg && uiState.bg > 0) {
                                    CalcRow(
                                        label = stringResource(UiStrings.wizard_calc_with_isf, stringResource(CoreUiStrings.wizard_bg_label), decimalFormatter.to1Decimal(uiState.isf)),
                                        value = stringResource(InterfacesStrings.format_insulin_units, uiState.insulinFromBG)
                                    )
                                }

                                if (uiState.useTrend) {
                                    CalcRow(
                                        label = uiState.trendDetail,
                                        value = stringResource(InterfacesStrings.format_insulin_units, uiState.insulinFromTrend)
                                    )
                                }

                                if (uiState.useCOB) {
                                    CalcRow(
                                        label = stringResource(UiStrings.wizard_calc_with_ic, stringResource(CoreUiStrings.cob), decimalFormatter.to1Decimal(uiState.ic)),
                                        value = stringResource(InterfacesStrings.format_insulin_units, uiState.insulinFromCOB)
                                    )
                                }

                                if (uiState.eCarbs > 0) {
                                    CalcRow(
                                        label = stringResource(
                                            UiStrings.wizard_calc_carbs_with_ic,
                                            stringResource(InterfacesStrings.carbs),
                                            stringResource(InterfacesStrings.format_carbs, uiState.effectiveCarbs),
                                            decimalFormatter.to1Decimal(uiState.ic)
                                        ),
                                        value = stringResource(InterfacesStrings.format_insulin_units, uiState.insulinFromCarbs)
                                    )
                                    CalcRow(
                                        label = stringResource(InterfacesStrings.wizard_ecarbs, uiState.eCarbs, uiState.eCarbsDurationHours, uiState.eCarbsDelayMinutes),
                                        value = ""
                                    )
                                } else {
                                    CalcRow(
                                        label = stringResource(UiStrings.wizard_calc_with_ic, stringResource(InterfacesStrings.carbs), decimalFormatter.to1Decimal(uiState.ic)),
                                        value = stringResource(InterfacesStrings.format_insulin_units, uiState.insulinFromCarbs)
                                    )
                                }

                                if (uiState.percentage != 100) {
                                    HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                                    val scaledSubtotal = uiState.insulinFromBG + uiState.insulinFromTrend +
                                        uiState.insulinFromCarbs + uiState.insulinFromCOB
                                    CalcRow(
                                        label = stringResource(CoreUiStrings.wizard_subtotal),
                                        value = stringResource(InterfacesStrings.format_insulin_units, scaledSubtotal)
                                    )
                                    val afterPercentage = scaledSubtotal * uiState.percentage / 100.0
                                    CalcRow(
                                        label = stringResource(CoreUiStrings.units_format_percent, uiState.percentage),
                                        value = stringResource(InterfacesStrings.format_insulin_units, afterPercentage)
                                    )
                                }

                                HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))

                                if (uiState.useIOB) {
                                    CalcRow(
                                        label = stringResource(CoreUiStrings.iob),
                                        value = stringResource(InterfacesStrings.format_insulin_units, uiState.totalIOB)
                                    )
                                }

                                if (uiState.insulinFromCorrection != 0.0) {
                                    CalcRow(
                                        label = stringResource(CoreUiStrings.wizard_correction),
                                        value = stringResource(InterfacesStrings.format_insulin_units, uiState.insulinFromCorrection)
                                    )
                                }

                                HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                                CalcRow(
                                    label = stringResource(CoreUiStrings.wizard_total),
                                    value = stringResource(InterfacesStrings.format_insulin_units, uiState.totalInsulin)
                                )
                            }
                        }
                    }
                }
            }

            // --- All inputs in one card (gap-as-divider pattern) ---
            val itemModifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(4.dp))
                .background(MaterialTheme.colorScheme.surfaceContainer)
                .padding(horizontal = 16.dp, vertical = 8.dp)

            val bgIsOld = !uiState.hasBgData || uiState.bgAgeMinutes > 9
            var bgExpanded by rememberSaveable { mutableStateOf(false) }
            LaunchedEffect(uiState.initialized, bgIsOld) {
                if (uiState.initialized && bgIsOld) bgExpanded = true
            }
            var bgExpandedByUser by remember { mutableStateOf(false) }
            var percentageExpanded by rememberSaveable { mutableStateOf(false) }

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {

                    // 🥗 Calcolatore Nutrizionale Pasto & eCarbs (Posizionato Sopra i CHO)
                    MealPlannerSingleFileComponent(
                        onApplyToWizard = { totalCarbs, _ ->
                            onCarbsChange(totalCarbs)
                        }
                    )

                    // Carbs Input
                    Column(modifier = itemModifier) {
                        NumberInputRow(
                            labelRef = InterfacesStrings.carbs,
                            value = uiState.carbs.toDouble(),
                            onValueChange = onCarbsChange,
                            valueRange = 0.0..uiState.maxCarbs.toDouble(),
                            step = 1.0,
                            unitLabel = TextRef.Literal("g")
                        )
                        QuickAddButtons(
                            increment1 = uiState.carbsButtonIncrement1,
                            increment2 = uiState.carbsButtonIncrement2,
                            increment3 = uiState.carbsButtonIncrement3,
                            onAddCarbs = onAddCarbs
                        )

                        // Carbs type selector
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            SingleChoiceSegmentedButtonRow(
                                modifier = Modifier.weight(1f)
                            ) {
                                CarbsType.entries.forEachIndexed { index, type ->
                                    SegmentedButton(
                                        selected = uiState.carbsType == type,
                                        onClick = { onCarbsTypeChange(type) },
                                        shape = SegmentedButtonDefaults.itemShape(index, CarbsType.entries.size),
                                        icon = {}
                                    ) {
                                        Icon(
                                            imageVector = when (type) {
                                                CarbsType.BREAD -> IcBread
                                                CarbsType.CAKE  -> IcCake
                                                CarbsType.PIZZA -> IcPizza
                                            },
                                            contentDescription = carbsTypeEffect(type),
                                            modifier = Modifier.size(24.dp)
                                        )
                                    }
                                }
                            }

                            val tooltipState = rememberTooltipState()
                            val scope = rememberCoroutineScope()
                            TooltipBox(
                                positionProvider = TooltipDefaults.rememberTooltipPositionProvider(TooltipAnchorPosition.Above),
                                tooltip = {
                                    PlainTooltip {
                                        Column {
                                            Text(
                                                text = when (uiState.carbsType) {
                                                    CarbsType.BREAD -> stringResource(CoreUiStrings.carbs_type_bread)
                                                    CarbsType.CAKE  -> stringResource(CoreUiStrings.carbs_type_cake)
                                                    CarbsType.PIZZA -> stringResource(CoreUiStrings.carbs_type_pizza)
                                                }
                                            )
                                            Spacer(modifier = Modifier.height(4.dp))
                                            Text(
                                                text = carbsTypeEffect(uiState.carbsType),
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                },
                                state = tooltipState
                            ) {
                                IconButton(onClick = { scope.launch { tooltipState.show() } }) {
                                    Icon(
                                        imageVector = Icons.Outlined.Info,
                                        contentDescription = stringResource(CoreUiStrings.carousel_show_card),
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }
                    }

                    ExpandableNumberInputRow(
                        labelRef = CoreUiStrings.wizard_correction,
                        value = uiState.directCorrection,
                        onValueChange = {
                            inputScrollAnchor.capture(WizardInput.CORRECTION)
                            onDirectCorrectionChange(it)
                        },
                        valueRange = -uiState.maxBolus..uiState.maxBolus,
                        step = uiState.bolusStep,
                        unitLabel = CoreUiStrings.insulin_unit_shortname,
                        decimalPlaces = 2,
                        modifier = itemModifier.onSizeChanged {
                            inputScrollAnchor.updateInputHeight(WizardInput.CORRECTION, it.height)
                        }
                    )

                    TimeOffsetRow(
                        labelRef = CoreUiStrings.wizard_carb_time,
                        offsetMinutes = uiState.carbTime,
                        onOffsetChange = { onCarbTimeChange(it.toDouble()) },
                        alarmChecked = uiState.alarmChecked,
                        onAlarmChange = onAlarmToggle,
                        modifier = itemModifier
                    )

                    val bgExpandRequester = rememberBringIntoViewOnExpand(bgExpandedByUser)
                    ExpandableNumberInputRow(
                        labelRef = CoreUiStrings.wizard_bg_label,
                        value = uiState.bg,
                        onValueChange = onBgChange,
                        valueRange = uiState.bgRange,
                        step = uiState.bgStep,
                        unitLabel = TextRef.Literal(unitsLabel),
                        decimalPlaces = if (uiState.isMgdl) 0 else 1,
                        expanded = bgExpanded,
                        onExpandedChange = {
                            bgExpanded = it
                            if (it) bgExpandedByUser = true
                        },
                        modifier = itemModifier.bringIntoViewRequester(bgExpandRequester),
                        valueContent = {
                            if (uiState.hasBgData) {
                                val bgFormat = if (uiState.isMgdl) NumberFormat.INTEGER else NumberFormat.DECIMAL_1
                                Text(
                                    text = stringResource(CoreUiStrings.value_with_unit, bgFormat.format(uiState.bg), unitsLabel),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                val ageText = stringResource(CoreUiStrings.value_in_parentheses, stringResource(CoreUiStrings.format_mins, uiState.bgAgeMinutes))
                                val ageSpoken = if (bgIsOld) stringResource(UiStrings.a11y_bg_age_old, ageText, stringResource(UiStrings.a11y_bg_old_reading)) else ageText
                                Text(
                                    text = ageText,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (bgIsOld) MaterialTheme.colorScheme.error
                                    else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.semantics { contentDescription = ageSpoken }
                                )
                            } else {
                                Text(
                                    text = stringResource(CoreUiStrings.not_available_full),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.error
                                )
                            }
                        }
                    )

                    val percentageExpandRequester = rememberBringIntoViewOnExpand(percentageExpanded)
                    ExpandableNumberInputRow(
                        labelRef = CoreUiStrings.wizard_use_percentage,
                        value = uiState.percentage.toDouble(),
                        onValueChange = {
                            inputScrollAnchor.capture(WizardInput.PERCENTAGE)
                            onPercentageChange(it)
                        },
                        valueRange = Constants.WIZARD_PERCENTAGE_RANGE,
                        step = 5.0,
                        unitLabel = TextRef.Literal("%"),
                        decimalPlaces = 0,
                        expanded = percentageExpanded,
                        onExpandedChange = { percentageExpanded = it },
                        modifier = itemModifier
                            .bringIntoViewRequester(percentageExpandRequester)
                            .onSizeChanged {
                                inputScrollAnchor.updateInputHeight(WizardInput.PERCENTAGE, it.height)
                            },
                        valueContent = {
                            Text(
                                text = stringResource(CoreUiStrings.units_format_percent, uiState.percentage),
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    )

                    if (!uiState.simpleMode) {
                        ProfileRow(
                            profileNames = uiState.profileNames,
                            selectedIndex = uiState.selectedProfileIndex,
                            onSelect = onProfileSelect,
                            modifier = itemModifier
                        )
                    }

                    if (uiState.showNotes) {
                        TextField(
                            value = uiState.notes,
                            onValueChange = onNotesChange,
                            label = { Text(stringResource(CoreUiStrings.notes_label)) },
                            modifier = itemModifier,
                            singleLine = false,
                            maxLines = 3
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

private enum class WizardInput { CORRECTION, PERCENTAGE }

private class WizardInputScrollAnchor(private val scrollState: ScrollState) {

    private val inputHeights = mutableMapOf<WizardInput, Int>()
    private var calculationHeight = 0
    private var anchor: Anchor? = null

    fun updateCalculationHeight(height: Int) {
        calculationHeight = height
    }

    fun updateInputHeight(input: WizardInput, height: Int) {
        inputHeights[input] = height
    }

    fun capture(input: WizardInput) {
        val height = inputHeights[input] ?: return
        anchor = Anchor(input, scrollState.value, calculationHeight, height)
    }

    fun restore() {
        if (scrollState.isScrollInProgress) clear()
        val saved = anchor ?: return
        val height = inputHeights.getValue(saved.input)
        val target = saved.scrollOffset + calculationHeight - saved.calculationHeight +
            (height - saved.inputHeight) / 2f
        scrollState.dispatchRawDelta(target - scrollState.value)
    }

    fun clear() {
        anchor = null
    }

    private data class Anchor(val input: WizardInput, val scrollOffset: Int, val calculationHeight: Int, val inputHeight: Int)
}

private fun AnnotatedString.Builder.colorPart(text: String, part: String, color: Color) {
    val start = text.indexOf(part)
    if (start >= 0) addStyle(SpanStyle(color = color), start, start + part.length)
}

@Composable
private fun CalcRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(1f)
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun WizardSettingsSheet(
    settingsDef: PreferenceSubScreenDef,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        PreferenceSheetContent(
            settingsDef = settingsDef,
            modifier = Modifier.padding(bottom = 24.dp)
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ProfileRow(
    profileNames: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    var menuOpen by remember { mutableStateOf(false) }

    ExposedDropdownMenuBox(
        expanded = menuOpen,
        onExpandedChange = { menuOpen = it },
        modifier = modifier
    ) {
        ExpandableRowHeader(
            label = stringResource(CoreUiStrings.profile),
            expanded = menuOpen,
            onExpand = { menuOpen = true },
            modifier = Modifier
                .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                .semantics(mergeDescendants = true) {
                    if (menuOpen) collapse { menuOpen = false; true }
                    else expand { menuOpen = true; true }
                },
            actions = {
                Box(
                    modifier = Modifier.minimumInteractiveComponentSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (menuOpen) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                        contentDescription = null
                    )
                }
            }
        ) {
            Text(
                text = profileNames.getOrElse(selectedIndex) { "" },
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
        ExposedDropdownMenu(
            expanded = menuOpen,
            onDismissRequest = { menuOpen = false }
        ) {
            profileNames.forEachIndexed { index, name ->
                val isSelected = index == selectedIndex
                DropdownMenuItem(
                    text = { Text(name) },
                    onClick = {
                        onSelect(index)
                        menuOpen = false
                    },
                    trailingIcon = if (isSelected) {
                        { Icon(imageVector = Icons.Filled.Check, contentDescription = null) }
                    } else null,
                    contentPadding = ExposedDropdownMenuDefaults.ItemContentPadding,
                    modifier = Modifier.semantics { selected = isSelected }
                )
            }
        }
    }
}

@Composable
private fun carbsTypeEffect(type: CarbsType): String =
    if (type == CarbsType.BREAD) stringResource(UiStrings.wizard_carbs_type_bread_desc)
    else stringResource(
        UiStrings.wizard_carbs_type_desc,
        100 - type.carbsPercent,
        type.eCarbsPercent,
        type.eCarbsDelayMinutes,
        type.eCarbsDurationHours
    )

// ============================================================================
// 🥗 CALCOLATORE NUTRIZIONALE PASTO & ECARBS (SINGLE FILE COMPONENT)
// ============================================================================

/**
 * Modello Dati Singolo Alimento del Pasto
 */
data class FoodItemData(
    val id: Long = System.currentTimeMillis() + (0..1000).random(),
    val name: String,
    val carbsPer100g: Double,
    val proteinPer100g: Double,
    val fatPer100g: Double,
    val weightGrams: Double
) {
    val totalCarbs: Double get() = (carbsPer100g * weightGrams) / 100.0
    val totalProtein: Double get() = (proteinPer100g * weightGrams) / 100.0
    val totalFat: Double get() = (fatPer100g * weightGrams) / 100.0

    val fpu: Double get() = ((totalFat * 9.0) + (totalProtein * 4.0)) / 100.0
    val eCarbs: Double get() = fpu * 10.0
}

/**
 * Componente UI autonomo (Single File) per il calcolatore di bolo AAPS.
 */
@Composable
fun MealPlannerSingleFileComponent(
    onApplyToWizard: (totalCarbs: Double, totalECarbs: Double) -> Unit = { _, _ -> }
) {
    var searchQuery by remember { mutableStateOf("") }
    var foodNameInput by remember { mutableStateOf("") }
    var carbsInput by remember { mutableStateOf("") }
    var proteinInput by remember { mutableStateOf("") }
    var fatInput by remember { mutableStateOf("") }
    var weightInput by remember { mutableStateOf("100") }

    val foodList = remember { mutableStateListOf<FoodItemData>() }

    val mockDb = remember {
        mapOf(
            "8001234567890" to FoodItemData(name = "Pasta Barilla", carbsPer100g = 73.0, proteinPer100g = 12.5, fatPer100g = 2.0, weightGrams = 100.0),
            "8009876543210" to FoodItemData(name = "Pizza Margherita", carbsPer100g = 28.0, proteinPer100g = 9.0, fatPer100g = 10.0, weightGrams = 100.0),
            "pane" to FoodItemData(name = "Pane Bianco", carbsPer100g = 49.0, proteinPer100g = 8.0, fatPer100g = 3.0, weightGrams = 100.0),
            "mela" to FoodItemData(name = "Mela", carbsPer100g = 14.0, proteinPer100g = 0.3, fatPer100g = 0.2, weightGrams = 100.0)
        )
    }

    val totalCarbs = foodList.sumOf { it.totalCarbs }
    val totalProtein = foodList.sumOf { it.totalProtein }
    val totalFat = foodList.sumOf { it.totalFat }
    val totalFpu = foodList.sumOf { it.fpu }
    val totalECarbs = foodList.sumOf { it.eCarbs }

    Card(
        modifier = Modifier.fillMaxWidth().padding(8.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                text = "🥗 Calcolatore Nutrizionale Pasto & eCarbs",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { query ->
                        searchQuery = query
                        val found = mockDb[query.lowercase().trim()]
                        if (found != null) {
                            foodNameInput = found.name
                            carbsInput = found.carbsPer100g.toString()
                            proteinInput = found.proteinPer100g.toString()
                            fatInput = found.fatPer100g.toString()
                        }
                    },
                    modifier = Modifier.weight(1f),
                    label = { Text("Cerca alimento o Barcode") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Cerca") },
                    singleLine = true
                )
                Spacer(modifier = Modifier.width(6.dp))
                IconButton(
                    onClick = {
                        val scannedBarcode = "8009876543210"
                        searchQuery = scannedBarcode
                        val found = mockDb[scannedBarcode]
                        if (found != null) {
                            foodNameInput = found.name
                            carbsInput = found.carbsPer100g.toString()
                            proteinInput = found.proteinPer100g.toString()
                            fatInput = found.fatPer100g.toString()
                        }
                    }
                ) {
                    Icon(
                        imageVector = Icons.Default.QrCodeScanner,
                        contentDescription = "Scansiona Codice a Barre",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = foodNameInput,
                onValueChange = { foodNameInput = it },
                label = { Text("Nome Alimento") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                OutlinedTextField(
                    value = carbsInput,
                    onValueChange = { carbsInput = it },
                    label = { Text("CHO/100g") },
                    modifier = Modifier.weight(1f),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true
                )
                OutlinedTextField(
                    value = proteinInput,
                    onValueChange = { proteinInput = it },
                    label = { Text("PROT/100g") },
                    modifier = Modifier.weight(1f),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true
                )
                OutlinedTextField(
                    value = fatInput,
                    onValueChange = { fatInput = it },
                    label = { Text("FAT/100g") },
                    modifier = Modifier.weight(1f),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true
                )
                OutlinedTextField(
                    value = weightInput,
                    onValueChange = { weightInput = it },
                    label = { Text("Grammi") },
                    modifier = Modifier.weight(1f),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Button(
                onClick = {
                    val carbs = carbsInput.toDoubleOrNull() ?: 0.0
                    val prot = proteinInput.toDoubleOrNull() ?: 0.0
                    val fat = fatInput.toDoubleOrNull() ?: 0.0
                    val grams = weightInput.toDoubleOrNull() ?: 100.0
                    if (foodNameInput.isNotBlank() && grams > 0) {
                        foodList.add(
                            FoodItemData(
                                name = foodNameInput,
                                carbsPer100g = carbs,
                                proteinPer100g = prot,
                                fatPer100g = fat,
                                weightGrams = grams
                            )
                        )
                        foodNameInput = ""
                        carbsInput = ""
                        proteinInput = ""
                        fatInput = ""
                        searchQuery = ""
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Default.Add, contentDescription = null)
                Spacer(modifier = Modifier.width(4.dp))
                Text("Aggiungi all'elenco pasto")
            }

            Spacer(modifier = Modifier.height(8.dp))

            if (foodList.isNotEmpty()) {
                Text(
                    text = "Alimenti Selezionati (${foodList.size}):",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(4.dp))

                foodList.forEachIndexed { index, item ->
                    Card(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${item.name} (${item.weightGrams.toInt()}g)",
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = "CHO: ${"%.1f".format(item.totalCarbs)}g | PROT: ${"%.1f".format(item.totalProtein)}g | FAT: ${"%.1f".format(item.totalFat)}g | eCarbs: ${"%.1f".format(item.eCarbs)}g",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            IconButton(onClick = { foodList.removeAt(index) }) {
                                Icon(
                                    imageVector = Icons.Default.Delete,
                                    contentDescription = "Elimina",
                                    tint = MaterialTheme.colorScheme.error
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
            ) {
                Column(modifier = Modifier.padding(10.dp)) {
                    Text(text = "📊 Totale Pasto Calcolato:", fontWeight = FontWeight.Bold)
                    Text(text = "• Carboidrati Totali: ${"%.1f".format(totalCarbs)} g")
                    Text(text = "• Proteine: ${"%.1f".format(totalProtein)} g | Grassi: ${"%.1f".format(totalFat)} g")
                    Text(
                        text = "• Unità FPU (Grassi/Proteine): ${"%.2f".format(totalFpu)} FPU",
                        style = MaterialTheme.typography.bodySmall
                    )
                    Text(
                        text = "• eCarbs (Carboidrati Estesi): ${"%.1f".format(totalECarbs)} g",
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Button(
                onClick = { onApplyToWizard(totalCarbs, totalECarbs) },
                enabled = foodList.isNotEmpty(),
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.tertiary)
            ) {
                Text("✅ Compila Calcolatore Bolo (${"%.1f".format(totalCarbs)}g CHO + ${"%.1f".format(totalECarbs)}g eCarbs)")
            }
        }
    }
}
