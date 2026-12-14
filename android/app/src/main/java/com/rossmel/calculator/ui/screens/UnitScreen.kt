package com.rossmel.calculator.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Backspace
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.SwapVert
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rossmel.calculator.engine.UnitDef
import com.rossmel.calculator.engine.UnitEngine
import com.rossmel.calculator.i18n.LocalStrings
import com.rossmel.calculator.ui.components.CalcKey
import com.rossmel.calculator.ui.components.KeyStyle
import com.rossmel.calculator.ui.theme.InterFamily
import com.rossmel.calculator.ui.theme.JetBrainsMonoFamily
import com.rossmel.calculator.ui.theme.LocalRossColors
import com.rossmel.calculator.ui.viewmodel.UnitViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UnitScreen(
    viewModel: UnitViewModel,
    hapticsEnabled: Boolean,
    modifier: Modifier = Modifier
) {
    val state by viewModel.state.collectAsState()
    val colors = LocalRossColors.current
    val strings = LocalStrings.current

    var pickingUnitForFirst by remember { mutableStateOf<Boolean?>(null) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 14.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // Two conversion fields (matching v1's clean dual-row style + swap button)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            verticalArrangement = Arrangement.Center
        ) {
            UnitValueRow(
                unitLabel = "${state.fromUnit.displayName(strings.isSpanish)} (${state.fromUnit.symbol})",
                valueText = state.fromText,
                isActive = state.editingFirst,
                onPickUnit = { pickingUnitForFirst = true },
                onFocus = { viewModel.setEditingFirst(true) }
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                HorizontalDivider(color = colors.line, modifier = Modifier.weight(1f))
                IconButton(onClick = viewModel::swapUnits, modifier = Modifier.size(34.dp)) {
                    Icon(
                        imageVector = Icons.Rounded.SwapVert,
                        contentDescription = strings.swapUnits,
                        tint = colors.accentText,
                        modifier = Modifier.size(20.dp)
                    )
                }
                HorizontalDivider(color = colors.line, modifier = Modifier.weight(1f))
            }

            UnitValueRow(
                unitLabel = "${state.toUnit.displayName(strings.isSpanish)} (${state.toUnit.symbol})",
                valueText = state.toText,
                isActive = !state.editingFirst,
                onPickUnit = { pickingUnitForFirst = false },
                onFocus = { viewModel.setEditingFirst(false) }
            )
        }

        // Scrollable category pills (12 categories)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            UnitEngine.categories.forEach { cat ->
                val selected = cat.id == state.category.id
                Surface(
                    modifier = Modifier.clickable { viewModel.selectCategory(cat) },
                    shape = RoundedCornerShape(999.dp),
                    color = if (selected) colors.bg3 else colors.bg
                ) {
                    Text(
                        text = cat.displayName(strings.isSpanish),
                        fontFamily = JetBrainsMonoFamily,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                        fontSize = 13.sp,
                        color = if (selected) colors.accentText else colors.muted,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
                    )
                }
            }
        }

        // 4x4 numeric keypad with ↑ / ↓ focus navigation (exact v1 rhythm)
        NumericDirectionalKeypad(
            bottomLeftLabel = "+/-",
            bottomLeftIcon = null,
            editingFirst = state.editingFirst,
            hapticsEnabled = hapticsEnabled,
            onKey = viewModel::onKeypadAction,
            onFocusFirst = { viewModel.setEditingFirst(true) },
            onFocusSecond = { viewModel.setEditingFirst(false) }
        )
    }

    val targetFirst = pickingUnitForFirst
    if (targetFirst != null) {
        UnitPickerSheet(
            units = state.category.units,
            selectedId = if (targetFirst) state.fromUnit.id else state.toUnit.id,
            isSpanish = strings.isSpanish,
            searchHint = strings.searchUnit,
            onSelect = { unit ->
                if (targetFirst) viewModel.selectFromUnit(unit) else viewModel.selectToUnit(unit)
                pickingUnitForFirst = null
            },
            onDismiss = { pickingUnitForFirst = null }
        )
    }
}

@Composable
private fun UnitValueRow(
    unitLabel: String,
    valueText: String,
    isActive: Boolean,
    onPickUnit: () -> Unit,
    onFocus: () -> Unit
) {
    val colors = LocalRossColors.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onFocus)
            .padding(vertical = 6.dp)
    ) {
        Row(
            modifier = Modifier.clickable(onClick = onPickUnit),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = unitLabel,
                fontFamily = InterFamily,
                fontWeight = if (isActive) FontWeight.SemiBold else FontWeight.Normal,
                fontSize = 15.sp,
                color = if (isActive) colors.fg else colors.muted
            )
            Spacer(Modifier.width(4.dp))
            Icon(
                imageVector = Icons.Rounded.KeyboardArrowDown,
                contentDescription = null,
                tint = if (isActive) colors.accentText else colors.muted,
                modifier = Modifier.size(18.dp)
            )
        }
        Spacer(Modifier.height(4.dp))
        Text(
            text = valueText,
            fontFamily = JetBrainsMonoFamily,
            fontWeight = FontWeight.Bold,
            fontSize = if (valueText.length > 12) 26.sp else 36.sp,
            color = if (isActive) colors.fg else colors.fg.copy(alpha = 0.78f),
            textAlign = TextAlign.End,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun UnitPickerSheet(
    units: List<UnitDef>,
    selectedId: String,
    isSpanish: Boolean,
    searchHint: String,
    onSelect: (UnitDef) -> Unit,
    onDismiss: () -> Unit
) {
    val colors = LocalRossColors.current
    var query by remember { mutableStateOf("") }
    val filtered = remember(units, query, isSpanish) {
        if (query.isBlank()) units
        else units.filter {
            it.displayName(isSpanish).contains(query, ignoreCase = true) ||
                it.symbol.contains(query, ignoreCase = true)
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = colors.bgElevated,
        contentColor = colors.fg
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp)
        ) {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text(searchHint, color = colors.muted) },
                singleLine = true,
                shape = RoundedCornerShape(13.dp),
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(10.dp))
            LazyColumn(
                modifier = Modifier.height(340.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                items(filtered, key = { it.id }) { unit ->
                    val selected = unit.id == selectedId
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onSelect(unit) },
                        shape = RoundedCornerShape(13.dp),
                        color = if (selected) colors.bg3 else colors.bg2
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = unit.displayName(isSpanish),
                                fontFamily = InterFamily,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                color = if (selected) colors.accentText else colors.fg
                            )
                            Text(
                                text = unit.symbol,
                                fontFamily = JetBrainsMonoFamily,
                                color = colors.muted,
                                fontSize = 13.sp
                            )
                        }
                    }
                }
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
internal fun NumericDirectionalKeypad(
    bottomLeftLabel: String?,
    bottomLeftIcon: androidx.compose.ui.graphics.vector.ImageVector?,
    editingFirst: Boolean,
    hapticsEnabled: Boolean,
    onKey: (String) -> Unit,
    onFocusFirst: () -> Unit,
    onFocusSecond: () -> Unit,
    onBottomLeftClick: (() -> Unit)? = null
) {
    val rows = listOf(
        listOf("7", "8", "9", "DEL"),
        listOf("4", "5", "6", "C"),
        listOf("1", "2", "3", "UP"),
        listOf("BL", "0", ".", "DOWN")
    )

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        rows.forEach { row ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                row.forEach { key ->
                    when (key) {
                        "DEL" -> CalcKey(
                            icon = Icons.AutoMirrored.Rounded.Backspace,
                            style = KeyStyle.SPECIAL,
                            shape = CircleShape,
                            hapticsEnabled = hapticsEnabled,
                            onClick = { onKey("DEL") },
                            onLongClick = { onKey("C") },
                            modifier = Modifier.weight(1f).aspectRatio(1f)
                        )
                        "C" -> CalcKey(
                            label = "C",
                            style = KeyStyle.CLEAR,
                            shape = CircleShape,
                            fontSize = 24.sp,
                            hapticsEnabled = hapticsEnabled,
                            onClick = { onKey("C") },
                            modifier = Modifier.weight(1f).aspectRatio(1f)
                        )
                        "UP" -> CalcKey(
                            icon = Icons.Rounded.ArrowUpward,
                            style = if (!editingFirst) KeyStyle.SPECIAL else KeyStyle.DIGIT,
                            shape = CircleShape,
                            hapticsEnabled = hapticsEnabled,
                            onClick = onFocusFirst,
                            modifier = Modifier.weight(1f).aspectRatio(1f)
                        )
                        "DOWN" -> CalcKey(
                            icon = Icons.Rounded.ArrowDownward,
                            style = if (editingFirst) KeyStyle.SPECIAL else KeyStyle.DIGIT,
                            shape = CircleShape,
                            hapticsEnabled = hapticsEnabled,
                            onClick = onFocusSecond,
                            modifier = Modifier.weight(1f).aspectRatio(1f)
                        )
                        "BL" -> CalcKey(
                            label = bottomLeftLabel,
                            icon = bottomLeftIcon,
                            style = KeyStyle.SPECIAL,
                            shape = CircleShape,
                            fontSize = 22.sp,
                            hapticsEnabled = hapticsEnabled,
                            onClick = {
                                if (onBottomLeftClick != null) onBottomLeftClick()
                                else if (bottomLeftLabel != null) onKey(bottomLeftLabel)
                            },
                            modifier = Modifier.weight(1f).aspectRatio(1f)
                        )
                        "." -> CalcKey(
                            label = ".",
                            style = KeyStyle.SPECIAL,
                            shape = CircleShape,
                            fontSize = 28.sp,
                            hapticsEnabled = hapticsEnabled,
                            onClick = { onKey(".") },
                            modifier = Modifier.weight(1f).aspectRatio(1f)
                        )
                        else -> CalcKey(
                            label = key,
                            style = KeyStyle.DIGIT,
                            shape = CircleShape,
                            fontSize = 26.sp,
                            hapticsEnabled = hapticsEnabled,
                            onClick = { onKey(key) },
                            modifier = Modifier.weight(1f).aspectRatio(1f)
                        )
                    }
                }
            }
        }
    }
}
