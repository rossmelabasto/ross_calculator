package com.rossmel.calculator.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rossmel.calculator.i18n.LocalStrings
import com.rossmel.calculator.model.CalculatorMode
import com.rossmel.calculator.ui.theme.ChakraPetchFamily
import com.rossmel.calculator.ui.theme.LocalRossColors

@Composable
fun TopCalcHeader(
    mode: CalculatorMode,
    onCopy: (() -> Unit)? = null,
    onShare: (() -> Unit)? = null,
    onOpenHistory: () -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalRossColors.current
    val strings = LocalStrings.current
    val (first, accentWord) = strings.modeTitles[mode] ?: ("Rossmel's" to "Calculator")

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = buildAnnotatedString {
                withStyle(SpanStyle(color = colors.fg, fontWeight = FontWeight.Bold)) {
                    append(first)
                    append(" ")
                }
                withStyle(SpanStyle(color = colors.accentText, fontWeight = FontWeight.Bold)) {
                    append(accentWord)
                }
            },
            fontFamily = ChakraPetchFamily,
            fontSize = 21.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )

        Row(verticalAlignment = Alignment.CenterVertically) {
            if (onCopy != null) {
                IconButton(onClick = onCopy, modifier = Modifier.size(38.dp)) {
                    Icon(
                        imageVector = Icons.Rounded.ContentCopy,
                        contentDescription = strings.copy,
                        tint = colors.muted,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
            if (onShare != null) {
                IconButton(onClick = onShare, modifier = Modifier.size(38.dp)) {
                    Icon(
                        imageVector = Icons.Rounded.Share,
                        contentDescription = strings.share,
                        tint = colors.muted,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
            IconButton(onClick = onOpenHistory, modifier = Modifier.size(38.dp)) {
                Icon(
                    imageVector = Icons.Rounded.History,
                    contentDescription = strings.history,
                    tint = colors.fg,
                    modifier = Modifier.size(21.dp)
                )
            }
            IconButton(onClick = onOpenSettings, modifier = Modifier.size(38.dp)) {
                Icon(
                    imageVector = Icons.Rounded.Settings,
                    contentDescription = strings.settings,
                    tint = colors.muted,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}
