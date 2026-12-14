package com.rossmel.calculator.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rossmel.calculator.i18n.LocalStrings
import com.rossmel.calculator.model.HistoryItem
import com.rossmel.calculator.ui.theme.ChakraPetchFamily
import com.rossmel.calculator.ui.theme.InterFamily
import com.rossmel.calculator.ui.theme.JetBrainsMonoFamily
import com.rossmel.calculator.ui.theme.LocalRossColors

@Composable
fun HistoryDrawerContent(
    history: List<HistoryItem>,
    onCopyAll: () -> Unit,
    onShareText: () -> Unit,
    onExportPdf: () -> Unit,
    onClearAll: () -> Unit,
    onSelectItem: (HistoryItem) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalRossColors.current
    val strings = LocalStrings.current

    Column(
        modifier = modifier
            .fillMaxHeight()
            .width(310.dp)
            .background(colors.bgElevated)
            .statusBarsPadding()
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = strings.history,
                fontFamily = ChakraPetchFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 24.sp,
                color = colors.accentText
            )
            IconButton(onClick = onClearAll, enabled = history.isNotEmpty()) {
                Icon(
                    imageVector = Icons.Rounded.DeleteOutline,
                    contentDescription = strings.clearAll,
                    tint = if (history.isNotEmpty()) colors.danger else colors.muted
                )
            }
        }

        Spacer(Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            HistoryActionChip(
                label = strings.copy,
                icon = Icons.Rounded.ContentCopy,
                enabled = history.isNotEmpty(),
                onClick = onCopyAll,
                modifier = Modifier.weight(1f)
            )
            HistoryActionChip(
                label = strings.share,
                icon = Icons.Rounded.Share,
                enabled = history.isNotEmpty(),
                onClick = onShareText,
                modifier = Modifier.weight(1f)
            )
            HistoryActionChip(
                label = strings.exportPdf,
                icon = Icons.Rounded.PictureAsPdf,
                enabled = history.isNotEmpty(),
                onClick = onExportPdf,
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(Modifier.height(14.dp))
        HorizontalDivider(color = colors.line)

        if (history.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = strings.noHistoryYet,
                    fontFamily = InterFamily,
                    color = colors.muted,
                    fontSize = 15.sp
                )
            }
        } else {
            Text(
                text = strings.tapToReuse,
                fontFamily = InterFamily,
                fontSize = 11.sp,
                color = colors.muted,
                modifier = Modifier.padding(vertical = 8.dp)
            )
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(history, key = { it.id }) { item ->
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onSelectItem(item) },
                        shape = RoundedCornerShape(13.dp),
                        color = colors.bg2
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            horizontalAlignment = Alignment.End
                        ) {
                            Text(
                                text = item.expression,
                                fontFamily = JetBrainsMonoFamily,
                                fontSize = 14.sp,
                                color = colors.muted,
                                textAlign = TextAlign.End
                            )
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = "= ${item.result}",
                                fontFamily = JetBrainsMonoFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp,
                                color = colors.fg,
                                textAlign = TextAlign.End
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HistoryActionChip(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalRossColors.current
    Surface(
        modifier = modifier.clickable(enabled = enabled, onClick = onClick),
        shape = RoundedCornerShape(13.dp),
        color = colors.bg2
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (enabled) colors.accentText else colors.muted,
                modifier = Modifier.size(16.dp)
            )
            Spacer(Modifier.width(4.dp))
            Text(
                text = label,
                fontFamily = InterFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 12.sp,
                color = if (enabled) colors.fg else colors.muted,
                maxLines = 1
            )
        }
    }
}
