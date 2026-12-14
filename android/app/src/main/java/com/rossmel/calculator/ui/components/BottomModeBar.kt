package com.rossmel.calculator.ui.components

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.dp
import com.rossmel.calculator.i18n.LocalStrings
import com.rossmel.calculator.model.CalculatorMode
import com.rossmel.calculator.ui.theme.LocalRossColors

/**
 * Signature 4-circle bottom bar from Rossmel's Calculator v1:
 * - Circle 1: Basic (always pinned)
 * - Circles 2 & 3: User-customizable shortcuts
 * - Circle 4: Mode catalog (⊞), or highlights with the active extra mode icon when an unpinned mode is open
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun BottomModeBar(
    currentMode: CalculatorMode,
    pinnedModes: List<CalculatorMode>,
    hapticsEnabled: Boolean,
    compact: Boolean = false,
    onSelectMode: (CalculatorMode) -> Unit,
    onOpenCatalog: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalRossColors.current
    val strings = LocalStrings.current
    val haptic = LocalHapticFeedback.current
    val isExtraModeActive = currentMode !in pinnedModes

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = if (compact) 4.dp else 8.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically
    ) {
        pinnedModes.forEach { mode ->
            val selected = currentMode == mode
            val bg = if (selected) colors.accent else colors.bg2
            val fg = if (selected) colors.accentInk else colors.accentText
            Surface(
                modifier = Modifier
                    .weight(1f)
                    .then(if (compact) Modifier.height(48.dp) else Modifier.aspectRatio(1f))
                    .clip(CircleShape)
                    .combinedClickable(
                        onClick = {
                            if (hapticsEnabled) haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onSelectMode(mode)
                        },
                        onLongClick = {
                            if (hapticsEnabled) haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            onOpenCatalog()
                        }
                    ),
                shape = CircleShape,
                color = bg
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = modeIcon(mode),
                        contentDescription = strings.modeShortNames[mode],
                        tint = fg,
                        modifier = Modifier.size(if (compact) 22.dp else 28.dp)
                    )
                }
            }
        }

        // 4th circle: All modes catalog (highlights when an extra mode is currently active)
        val catalogBg = if (isExtraModeActive) colors.accent else colors.bg2
        val catalogFg = if (isExtraModeActive) colors.accentInk else colors.accentText
        Surface(
            modifier = Modifier
                .weight(1f)
                .then(if (compact) Modifier.height(48.dp) else Modifier.aspectRatio(1f))
                .clip(CircleShape)
                .combinedClickable(
                    onClick = {
                        if (hapticsEnabled) haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onOpenCatalog()
                    }
                ),
            shape = CircleShape,
            color = catalogBg
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = if (isExtraModeActive) modeIcon(currentMode) else Icons.Rounded.Apps,
                    contentDescription = strings.allModesTitle,
                    tint = catalogFg,
                    modifier = Modifier.size(if (compact) 22.dp else 28.dp)
                )
            }
        }
    }
}
