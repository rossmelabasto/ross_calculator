package com.rossmel.calculator.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rossmel.calculator.i18n.LocalStrings
import com.rossmel.calculator.model.AppLanguage
import com.rossmel.calculator.model.AppSettings
import com.rossmel.calculator.model.CalculatorMode
import com.rossmel.calculator.model.ModeCategory
import com.rossmel.calculator.model.ThemeMode
import com.rossmel.calculator.ui.theme.ChakraPetchFamily
import com.rossmel.calculator.ui.theme.InterFamily
import com.rossmel.calculator.ui.theme.JetBrainsMonoFamily
import com.rossmel.calculator.ui.theme.LocalRossColors
import com.rossmel.calculator.ui.viewmodel.UpdateUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ModeCatalogSheet(
    currentMode: CalculatorMode,
    settings: AppSettings,
    onSelectMode: (CalculatorMode) -> Unit,
    onPinToSlot: (slotIndex: Int, mode: CalculatorMode) -> Unit,
    onDismiss: () -> Unit
) {
    val colors = LocalRossColors.current
    val strings = LocalStrings.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val pinned = settings.bottomBarModes()

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = colors.bgElevated,
        contentColor = colors.fg
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp, vertical = 6.dp)
        ) {
            Text(
                text = strings.allModesTitle,
                fontFamily = ChakraPetchFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 22.sp,
                color = colors.accentText
            )
            Text(
                text = strings.bottomBarHint,
                fontFamily = InterFamily,
                fontSize = 12.sp,
                color = colors.muted,
                modifier = Modifier.padding(top = 2.dp, bottom = 14.dp)
            )

            ModeCategory.entries.forEach { category ->
                val modes = CalculatorMode.entries.filter { it.category == category }
                Text(
                    text = strings.categoryNames[category].orEmpty().uppercase(),
                    fontFamily = JetBrainsMonoFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 11.sp,
                    color = colors.muted,
                    modifier = Modifier.padding(top = 8.dp, bottom = 6.dp)
                )

                modes.forEach { mode ->
                    val isSelected = mode == currentMode
                    val isSlot2 = pinned.getOrNull(1) == mode
                    val isSlot3 = pinned.getOrNull(2) == mode

                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 3.dp)
                            .clickable {
                                onSelectMode(mode)
                                onDismiss()
                            },
                        shape = RoundedCornerShape(13.dp),
                        color = if (isSelected) colors.bg3 else colors.bg2,
                        border = if (isSelected) BorderStroke(1.dp, colors.accent) else null
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = modeIcon(mode),
                                contentDescription = null,
                                tint = if (isSelected) colors.accentText else colors.fg,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(Modifier.width(12.dp))
                            Text(
                                text = strings.modeShortNames[mode].orEmpty(),
                                fontFamily = InterFamily,
                                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                                fontSize = 15.sp,
                                color = colors.fg,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )

                            if (mode.isAlwaysPinned) {
                                PinPill(
                                    label = strings.alwaysPinned,
                                    active = true,
                                    onClick = {}
                                )
                            } else {
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    PinPill(
                                        label = "2",
                                        active = isSlot2,
                                        onClick = { onPinToSlot(2, mode) }
                                    )
                                    PinPill(
                                        label = "3",
                                        active = isSlot3,
                                        onClick = { onPinToSlot(3, mode) }
                                    )
                                }
                            }
                        }
                    }
                }
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
private fun PinPill(
    label: String,
    active: Boolean,
    onClick: () -> Unit
) {
    val colors = LocalRossColors.current
    Surface(
        modifier = Modifier.clickable(onClick = onClick),
        shape = RoundedCornerShape(999.dp),
        color = if (active) colors.accent else colors.bg3
    ) {
        Text(
            text = label,
            fontFamily = JetBrainsMonoFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 11.sp,
            color = if (active) colors.accentInk else colors.muted,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsSheet(
    settings: AppSettings,
    versionName: String,
    versionCode: Int,
    updateState: UpdateUiState,
    onThemeChange: (ThemeMode) -> Unit,
    onLanguageChange: (AppLanguage) -> Unit,
    onHapticsChange: (Boolean) -> Unit,
    onCheckUpdates: () -> Unit,
    onDownloadUpdate: () -> Unit,
    onOpenUrl: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val colors = LocalRossColors.current
    val strings = LocalStrings.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = colors.bgElevated,
        contentColor = colors.fg
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp)
        ) {
            Text(
                text = strings.settings,
                fontFamily = ChakraPetchFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 22.sp,
                color = colors.accentText
            )

            Spacer(Modifier.height(16.dp))
            Text(
                text = strings.themeTitle,
                fontFamily = InterFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp,
                color = colors.fg
            )
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                OptionPill(strings.themeDark, settings.themeMode == ThemeMode.DARK, Modifier.weight(1f)) {
                    onThemeChange(ThemeMode.DARK)
                }
                OptionPill(strings.themeLight, settings.themeMode == ThemeMode.LIGHT, Modifier.weight(1f)) {
                    onThemeChange(ThemeMode.LIGHT)
                }
                OptionPill(strings.themeSystem, settings.themeMode == ThemeMode.SYSTEM, Modifier.weight(1f)) {
                    onThemeChange(ThemeMode.SYSTEM)
                }
            }

            Spacer(Modifier.height(18.dp))
            Text(
                text = strings.languageTitle,
                fontFamily = InterFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp,
                color = colors.fg
            )
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                OptionPill(strings.langSystem, settings.language == AppLanguage.SYSTEM, Modifier.weight(1f)) {
                    onLanguageChange(AppLanguage.SYSTEM)
                }
                OptionPill(strings.langEs, settings.language == AppLanguage.ES, Modifier.weight(1f)) {
                    onLanguageChange(AppLanguage.ES)
                }
                OptionPill(strings.langEn, settings.language == AppLanguage.EN, Modifier.weight(1f)) {
                    onLanguageChange(AppLanguage.EN)
                }
            }

            Spacer(Modifier.height(18.dp))
            HorizontalDivider(color = colors.line)
            Spacer(Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = strings.hapticsTitle,
                        fontFamily = InterFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp,
                        color = colors.fg
                    )
                    Text(
                        text = strings.hapticsDesc,
                        fontFamily = InterFamily,
                        fontSize = 12.sp,
                        color = colors.muted
                    )
                }
                Switch(
                    checked = settings.hapticsEnabled,
                    onCheckedChange = onHapticsChange,
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = colors.accentInk,
                        checkedTrackColor = colors.accent
                    )
                )
            }

            Spacer(Modifier.height(16.dp))
            HorizontalDivider(color = colors.line)
            Spacer(Modifier.height(14.dp))

            // In-app Updater section
            Text(
                text = strings.updatesTitle,
                fontFamily = InterFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp,
                color = colors.fg
            )
            Spacer(Modifier.height(8.dp))
            Surface(
                shape = RoundedCornerShape(13.dp),
                color = colors.bg2,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "${strings.versionLabel} v$versionName (#$versionCode)",
                        fontFamily = JetBrainsMonoFamily,
                        fontSize = 12.sp,
                        color = colors.muted
                    )

                    if (updateState.available != null) {
                        Text(
                            text = "${strings.updateAvailablePrefix} v${updateState.available.versionName}",
                            fontFamily = JetBrainsMonoFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = colors.accentText
                        )
                        if (updateState.available.notes.isNotBlank()) {
                            Text(
                                text = updateState.available.notes,
                                fontFamily = InterFamily,
                                fontSize = 12.sp,
                                color = colors.fg
                            )
                        }
                    } else if (updateState.upToDate) {
                        Text(
                            text = strings.upToDate,
                            fontFamily = InterFamily,
                            fontSize = 13.sp,
                            color = colors.success
                        )
                    }

                    if (updateState.needsInstallPermission) {
                        Text(
                            text = strings.allowInstallPermission,
                            fontFamily = InterFamily,
                            fontSize = 12.sp,
                            color = colors.warning
                        )
                    }

                    if (updateState.errorMessage != null) {
                        Text(
                            text = "${strings.updateCheckFailed}: ${updateState.errorMessage}",
                            fontFamily = InterFamily,
                            fontSize = 12.sp,
                            color = colors.danger
                        )
                    }

                    val pct = updateState.downloadingPercent
                    if (pct != null) {
                        Text(
                            text = "${strings.downloadingPrefix}... $pct%",
                            fontFamily = JetBrainsMonoFamily,
                            fontSize = 12.sp,
                            color = colors.accentText
                        )
                        LinearProgressIndicator(
                            progress = { pct / 100f },
                            color = colors.accent,
                            trackColor = colors.bg3,
                            modifier = Modifier.fillMaxWidth()
                        )
                    } else if (updateState.available != null) {
                        OptionPill(
                            label = strings.downloadAndInstall,
                            selected = true,
                            modifier = Modifier.fillMaxWidth(),
                            onClick = onDownloadUpdate
                        )
                    } else {
                        OptionPill(
                            label = if (updateState.checking) strings.checkingUpdates else strings.checkUpdates,
                            selected = false,
                            modifier = Modifier.fillMaxWidth(),
                            onClick = { if (!updateState.checking) onCheckUpdates() }
                        )
                    }
                }
            }

            Spacer(Modifier.height(18.dp))
            // Clickable underlined links: calc.rossmel.com & rossmel.com
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "calc.rossmel.com",
                    fontFamily = JetBrainsMonoFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = 13.sp,
                    color = colors.accentText,
                    textDecoration = TextDecoration.Underline,
                    modifier = Modifier.clickable { onOpenUrl("https://calc.rossmel.com") }
                )
                Text(
                    text = "·",
                    fontFamily = JetBrainsMonoFamily,
                    fontSize = 13.sp,
                    color = colors.muted
                )
                Text(
                    text = "rossmel.com",
                    fontFamily = JetBrainsMonoFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = 13.sp,
                    color = colors.accentText,
                    textDecoration = TextDecoration.Underline,
                    modifier = Modifier.clickable { onOpenUrl("https://rossmel.com") }
                )
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
private fun OptionPill(
    label: String,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val colors = LocalRossColors.current
    Surface(
        modifier = modifier.clickable(onClick = onClick),
        shape = RoundedCornerShape(13.dp),
        color = if (selected) colors.accent else colors.bg2
    ) {
        Text(
            text = label,
            fontFamily = InterFamily,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            fontSize = 13.sp,
            color = if (selected) colors.accentInk else colors.fg,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp)
        )
    }
}
