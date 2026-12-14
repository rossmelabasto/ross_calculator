package com.rossmel.calculator.ui.components

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rossmel.calculator.ui.theme.JetBrainsMonoFamily
import com.rossmel.calculator.ui.theme.LocalRossColors

enum class KeyStyle {
    DIGIT,      // bg2 + fg
    SPECIAL,    // bg2 + accentText  (e.g. ( ), +/-, ., backspace)
    OPERATOR,   // accent + accentInk (+, -, *, /, %)
    EQUALS,     // equalsBg + equalsInk
    CLEAR,      // bg2 + danger (C)
    SCI_FUNC,   // bg3 + fg (sin, cos, ln...)
    SCI_ACTIVE  // accent + accentInk (Rad/Deg or 2nd active)
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun CalcKey(
    label: String? = null,
    icon: ImageVector? = null,
    style: KeyStyle = KeyStyle.DIGIT,
    modifier: Modifier = Modifier,
    shape: Shape = CircleShape,
    fontSize: TextUnit = 24.sp,
    enabled: Boolean = true,
    hapticsEnabled: Boolean = true,
    onClick: () -> Unit,
    onLongClick: (() -> Unit)? = null
) {
    val colors = LocalRossColors.current
    val haptic = LocalHapticFeedback.current

    val bgColor: Color = when (style) {
        KeyStyle.DIGIT, KeyStyle.SPECIAL, KeyStyle.CLEAR -> colors.bg2
        KeyStyle.SCI_FUNC -> colors.bg3
        KeyStyle.OPERATOR, KeyStyle.SCI_ACTIVE -> colors.accent
        KeyStyle.EQUALS -> colors.equalsBg
    }

    val fgColor: Color = when (style) {
        KeyStyle.DIGIT, KeyStyle.SCI_FUNC -> colors.fg
        KeyStyle.SPECIAL -> colors.accentText
        KeyStyle.OPERATOR, KeyStyle.SCI_ACTIVE -> colors.accentInk
        KeyStyle.EQUALS -> colors.equalsInk
        KeyStyle.CLEAR -> colors.danger
    }

    Surface(
        modifier = modifier
            .alpha(if (enabled) 1f else 0.32f)
            .clip(shape)
            .combinedClickable(
                enabled = enabled,
                onClick = {
                    if (hapticsEnabled) {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    }
                    onClick()
                },
                onLongClick = onLongClick?.let { longAction ->
                    {
                        if (hapticsEnabled) {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        }
                        longAction()
                    }
                }
            ),
        shape = shape,
        color = bgColor,
        contentColor = fgColor
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = fgColor
                )
            } else if (label != null) {
                Text(
                    text = label,
                    fontFamily = JetBrainsMonoFamily,
                    fontWeight = if (style == KeyStyle.OPERATOR || style == KeyStyle.EQUALS || style == KeyStyle.SCI_ACTIVE) {
                        FontWeight.Bold
                    } else {
                        FontWeight.Medium
                    },
                    fontSize = fontSize,
                    color = fgColor,
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Clip
                )
            }
        }
    }
}

val PillKeyShape = RoundedCornerShape(999.dp)
val BrandCardShape = RoundedCornerShape(13.dp)
