package com.rossmel.calculator

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.content.res.Configuration
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.rossmel.calculator.data.AppUpdater
import com.rossmel.calculator.data.PdfExporter
import com.rossmel.calculator.ui.theme.JetBrainsMonoFamily
import com.rossmel.calculator.i18n.LocalStrings
import com.rossmel.calculator.i18n.resolveStrings
import com.rossmel.calculator.model.CalculatorMode
import com.rossmel.calculator.model.ThemeMode
import com.rossmel.calculator.ui.components.BottomModeBar
import com.rossmel.calculator.ui.components.HistoryDrawerContent
import com.rossmel.calculator.ui.components.ModeCatalogSheet
import com.rossmel.calculator.ui.components.SettingsSheet
import com.rossmel.calculator.ui.components.TopCalcHeader
import com.rossmel.calculator.ui.screens.BasicScreen
import com.rossmel.calculator.ui.screens.BmiScreen
import com.rossmel.calculator.ui.screens.CurrencyScreen
import com.rossmel.calculator.ui.screens.DateScreen
import com.rossmel.calculator.ui.screens.FinanceScreen
import com.rossmel.calculator.ui.screens.GraphScreen
import com.rossmel.calculator.ui.screens.MatrixEquationScreen
import com.rossmel.calculator.ui.screens.ProgrammerScreen
import com.rossmel.calculator.ui.screens.ScientificScreen
import com.rossmel.calculator.ui.screens.StatisticsScreen
import com.rossmel.calculator.ui.screens.UnitScreen
import com.rossmel.calculator.ui.theme.LocalRossColors
import com.rossmel.calculator.ui.theme.RossCalculatorTheme
import com.rossmel.calculator.ui.viewmodel.CalculatorViewModel
import com.rossmel.calculator.ui.viewmodel.CurrencyViewModel
import com.rossmel.calculator.ui.viewmodel.MainViewModel
import com.rossmel.calculator.ui.viewmodel.ProgrammerViewModel
import com.rossmel.calculator.ui.viewmodel.UnitViewModel
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val mainVm: MainViewModel = viewModel()
            val settings by mainVm.settings.collectAsState()
            val isDark = when (settings.themeMode) {
                ThemeMode.DARK -> true
                ThemeMode.LIGHT -> false
                ThemeMode.SYSTEM -> isSystemInDarkTheme()
            }

            LaunchedEffect(isDark) {
                val style = if (isDark) {
                    SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
                } else {
                    SystemBarStyle.light(android.graphics.Color.TRANSPARENT, android.graphics.Color.TRANSPARENT)
                }
                enableEdgeToEdge(statusBarStyle = style, navigationBarStyle = style)
            }

            val strings = remember(settings.language) { resolveStrings(settings.language) }

            RossCalculatorTheme(themeMode = settings.themeMode) {
                CompositionLocalProvider(LocalStrings provides strings) {
                    RossCalculatorApp(mainVm = mainVm)
                }
            }
        }
    }
}

@Composable
private fun RossCalculatorApp(mainVm: MainViewModel) {
    val context = LocalContext.current
    val colors = LocalRossColors.current
    val strings = LocalStrings.current
    val scope = rememberCoroutineScope()
    val isLandscape = LocalConfiguration.current.orientation == Configuration.ORIENTATION_LANDSCAPE

    val settings by mainVm.settings.collectAsState()
    val history by mainVm.history.collectAsState()
    val bmiProfile by mainVm.bmiProfile.collectAsState()
    val updateState by mainVm.updateState.collectAsState()
    val currentMode by mainVm.currentMode.collectAsState()

    val versionName = remember { AppUpdater.currentVersionName(context) }
    val versionCode = remember { AppUpdater.currentVersionCode(context) }

    val calcVm: CalculatorViewModel = viewModel()
    val unitVm: UnitViewModel = viewModel()
    val currencyVm: CurrencyViewModel = viewModel()
    val progVm: ProgrammerViewModel = viewModel()

    LaunchedEffect(Unit) {
        currencyVm.attach(mainVm.currencyRepo)
    }

    var showCatalog by remember { mutableStateOf(false) }
    var showSettings by remember { mutableStateOf(false) }

    // Dynamic copy/share holders for stateless/inline screens (BMI, Finance, Graph, Matrix, Date, Stats)
    var inlineCopyValue by remember { mutableStateOf("") }
    var inlineShareText by remember { mutableStateOf("") }

    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)

    fun openUrl(url: String) {
        runCatching {
            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
        }
    }

    fun copyToClipboard(text: String) {
        if (text.isBlank()) return
        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        cm.setPrimaryClip(ClipData.newPlainText("Rossmel's Calculator", text))
        Toast.makeText(context, strings.copied, Toast.LENGTH_SHORT).show()
    }

    fun sharePlainText(text: String) {
        if (text.isBlank()) return
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, text)
        }
        context.startActivity(Intent.createChooser(intent, strings.share))
    }

    fun resolveCopy(): String = when (currentMode) {
        CalculatorMode.BASIC, CalculatorMode.SCIENTIFIC -> calcVm.currentCopyableValue()
        CalculatorMode.UNITS -> unitVm.copyValue()
        CalculatorMode.CURRENCY -> currencyVm.copyValue()
        CalculatorMode.PROGRAMMER -> progVm.state.value.activeText
        else -> inlineCopyValue
    }

    fun resolveShare(): String = when (currentMode) {
        CalculatorMode.BASIC, CalculatorMode.SCIENTIFIC -> calcVm.currentShareableText()
        CalculatorMode.UNITS -> unitVm.shareText()
        CalculatorMode.CURRENCY -> currencyVm.shareText()
        CalculatorMode.PROGRAMMER -> progVm.shareText()
        else -> inlineShareText
    }

    // Right-side History drawer (matching v1!) via RTL wrapper on ModalNavigationDrawer
    val originalDirection = LocalLayoutDirection.current
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        ModalNavigationDrawer(
            drawerState = drawerState,
            drawerContent = {
                CompositionLocalProvider(LocalLayoutDirection provides originalDirection) {
                    HistoryDrawerContent(
                        history = history,
                        onCopyAll = {
                            val all = history.joinToString("\n") { "${it.expression} = ${it.result}" }
                            copyToClipboard(all)
                        },
                        onShareText = {
                            val all = history.joinToString("\n") { "${it.expression} = ${it.result}" }
                            sharePlainText(all)
                        },
                        onExportPdf = {
                            PdfExporter.exportAndShareHistory(context, history, strings)
                        },
                        onClearAll = mainVm::clearHistory,
                        onSelectItem = { item ->
                            calcVm.loadFromHistory(item.expression, item.result, loadResultOnly = true)
                            if (currentMode != CalculatorMode.BASIC && currentMode != CalculatorMode.SCIENTIFIC) {
                                mainVm.selectMode(CalculatorMode.BASIC)
                            }
                            scope.launch { drawerState.close() }
                        }
                    )
                }
            }
        ) {
            CompositionLocalProvider(LocalLayoutDirection provides originalDirection) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(colors.bg)
                        .statusBarsPadding()
                        .navigationBarsPadding()
                ) {
                    TopCalcHeader(
                        mode = currentMode,
                        onCopy = { copyToClipboard(resolveCopy()) },
                        onShare = { sharePlainText(resolveShare()) },
                        onOpenHistory = { scope.launch { drawerState.open() } },
                        onOpenSettings = { showSettings = true }
                    )

                    if (updateState.showBanner && updateState.available != null) {
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 4.dp)
                                .clickable { showSettings = true },
                            shape = RoundedCornerShape(13.dp),
                            color = colors.bg2
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "${strings.updateAvailablePrefix} v${updateState.available!!.versionName}",
                                    fontFamily = JetBrainsMonoFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                    color = colors.accentText
                                )
                                Text(
                                    text = "✕",
                                    fontFamily = JetBrainsMonoFamily,
                                    fontSize = 13.sp,
                                    color = colors.muted,
                                    modifier = Modifier
                                        .clickable { mainVm.dismissUpdateBanner() }
                                        .padding(horizontal = 6.dp)
                                )
                            }
                        }
                    }

                    Box(modifier = Modifier.weight(1f)) {
                        when (currentMode) {
                            CalculatorMode.BASIC -> BasicScreen(
                                viewModel = calcVm,
                                hapticsEnabled = settings.hapticsEnabled,
                                onHistoryEntry = mainVm::addHistory
                            )
                            CalculatorMode.SCIENTIFIC -> ScientificScreen(
                                viewModel = calcVm,
                                hapticsEnabled = settings.hapticsEnabled,
                                onHistoryEntry = mainVm::addHistory
                            )
                            CalculatorMode.UNITS -> UnitScreen(
                                viewModel = unitVm,
                                hapticsEnabled = settings.hapticsEnabled
                            )
                            CalculatorMode.CURRENCY -> CurrencyScreen(
                                viewModel = currencyVm,
                                hapticsEnabled = settings.hapticsEnabled
                            )
                            CalculatorMode.BMI -> BmiScreen(
                                profile = bmiProfile,
                                onProfileChange = mainVm::saveBmiProfile,
                                hapticsEnabled = settings.hapticsEnabled,
                                onResultChanged = { c, s -> inlineCopyValue = c; inlineShareText = s }
                            )
                            CalculatorMode.PROGRAMMER -> ProgrammerScreen(
                                viewModel = progVm,
                                hapticsEnabled = settings.hapticsEnabled,
                                onHistoryEntry = mainVm::addHistory
                            )
                            CalculatorMode.GRAPHING -> GraphScreen(
                                onResultChanged = { c, s -> inlineCopyValue = c; inlineShareText = s }
                            )
                            CalculatorMode.MATRIX -> MatrixEquationScreen(
                                onResultChanged = { c, s -> inlineCopyValue = c; inlineShareText = s }
                            )
                            CalculatorMode.FINANCE -> FinanceScreen(
                                onResultChanged = { c, s -> inlineCopyValue = c; inlineShareText = s }
                            )
                            CalculatorMode.DATE -> DateScreen(
                                onResultChanged = { c, s -> inlineCopyValue = c; inlineShareText = s }
                            )
                            CalculatorMode.STATISTICS -> StatisticsScreen(
                                onResultChanged = { c, s -> inlineCopyValue = c; inlineShareText = s }
                            )
                        }
                    }

                    BottomModeBar(
                        currentMode = currentMode,
                        pinnedModes = settings.bottomBarModes(),
                        hapticsEnabled = settings.hapticsEnabled,
                        compact = isLandscape,
                        onSelectMode = mainVm::selectMode,
                        onOpenCatalog = { showCatalog = true }
                    )
                }
            }
        }
    }

    if (showCatalog) {
        ModeCatalogSheet(
            currentMode = currentMode,
            settings = settings,
            onSelectMode = mainVm::selectMode,
            onPinToSlot = mainVm::pinModeToSlot,
            onDismiss = { showCatalog = false }
        )
    }

    if (showSettings) {
        SettingsSheet(
            settings = settings,
            versionName = versionName,
            versionCode = versionCode,
            updateState = updateState,
            onThemeChange = mainVm::setThemeMode,
            onLanguageChange = mainVm::setLanguage,
            onHapticsChange = mainVm::setHapticsEnabled,
            onCheckUpdates = { mainVm.checkForUpdates(force = true) },
            onDownloadUpdate = mainVm::downloadAndInstallUpdate,
            onOpenUrl = ::openUrl,
            onDismiss = { showSettings = false }
        )
    }
}
