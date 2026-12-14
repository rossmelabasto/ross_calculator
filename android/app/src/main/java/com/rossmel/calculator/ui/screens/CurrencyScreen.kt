package com.rossmel.calculator.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.SwapHoriz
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
import com.rossmel.calculator.data.CurrencyRepository
import com.rossmel.calculator.i18n.LocalStrings
import com.rossmel.calculator.ui.theme.InterFamily
import com.rossmel.calculator.ui.theme.JetBrainsMonoFamily
import com.rossmel.calculator.ui.theme.LocalRossColors
import com.rossmel.calculator.ui.viewmodel.CurrencyViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CurrencyScreen(
    viewModel: CurrencyViewModel,
    hapticsEnabled: Boolean,
    modifier: Modifier = Modifier
) {
    val state by viewModel.state.collectAsState()
    val colors = LocalRossColors.current
    val strings = LocalStrings.current

    var pickingFirst by remember { mutableStateOf<Boolean?>(null) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 14.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            verticalArrangement = Arrangement.Center
        ) {
            // Rate status bar (daily cached open.er-api.com + manual refresh)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = viewModel.unitRateLabel(),
                        fontFamily = JetBrainsMonoFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 12.sp,
                        color = colors.accentText
                    )
                    Text(
                        text = if (state.isRefreshing) strings.refreshing
                        else "${strings.updatedLabel}: ${state.updatedLabel}",
                        fontFamily = InterFamily,
                        fontSize = 11.sp,
                        color = colors.muted
                    )
                }
                IconButton(
                    onClick = { viewModel.refresh(force = true) },
                    enabled = !state.isRefreshing
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = strings.refreshRates,
                        tint = colors.accentText,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Spacer(Modifier.height(6.dp))

            CurrencyRow(
                code = state.fromCode,
                valueText = state.fromText,
                isActive = state.editingFirst,
                isSpanish = strings.isSpanish,
                onPick = { pickingFirst = true },
                onFocus = { viewModel.setEditingFirst(true) }
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                HorizontalDivider(color = colors.line, modifier = Modifier.weight(1f))
                IconButton(onClick = viewModel::swap, modifier = Modifier.size(34.dp)) {
                    Icon(
                        imageVector = Icons.Rounded.SwapVert,
                        contentDescription = strings.swapUnits,
                        tint = colors.accentText,
                        modifier = Modifier.size(20.dp)
                    )
                }
                HorizontalDivider(color = colors.line, modifier = Modifier.weight(1f))
            }

            CurrencyRow(
                code = state.toCode,
                valueText = state.toText,
                isActive = !state.editingFirst,
                isSpanish = strings.isSpanish,
                onPick = { pickingFirst = false },
                onFocus = { viewModel.setEditingFirst(false) }
            )
        }

        // Quick currency chips (USD, BOB, EUR, ARS, BRL, PEN, CLP, MXN)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            CurrencyRepository.quickCodes.forEach { code ->
                val isTarget = if (state.editingFirst) state.toCode == code else state.fromCode == code
                Surface(
                    modifier = Modifier.clickable {
                        if (state.editingFirst) viewModel.selectTo(code) else viewModel.selectFrom(code)
                    },
                    shape = RoundedCornerShape(999.dp),
                    color = if (isTarget) colors.bg3 else colors.bg2
                ) {
                    Text(
                        text = code,
                        fontFamily = JetBrainsMonoFamily,
                        fontWeight = if (isTarget) FontWeight.Bold else FontWeight.Medium,
                        fontSize = 12.sp,
                        color = if (isTarget) colors.accentText else colors.muted,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            }
        }

        NumericDirectionalKeypad(
            bottomLeftLabel = null,
            bottomLeftIcon = Icons.Rounded.SwapHoriz,
            editingFirst = state.editingFirst,
            hapticsEnabled = hapticsEnabled,
            onKey = viewModel::onKeypadAction,
            onFocusFirst = { viewModel.setEditingFirst(true) },
            onFocusSecond = { viewModel.setEditingFirst(false) },
            onBottomLeftClick = viewModel::swap
        )
    }

    val targetFirst = pickingFirst
    if (targetFirst != null) {
        CurrencyPickerSheet(
            codes = state.rates.keys.sorted(),
            selectedCode = if (targetFirst) state.fromCode else state.toCode,
            isSpanish = strings.isSpanish,
            searchHint = strings.searchCurrency,
            onSelect = { code ->
                if (targetFirst) viewModel.selectFrom(code) else viewModel.selectTo(code)
                pickingFirst = null
            },
            onDismiss = { pickingFirst = null }
        )
    }
}

@Composable
private fun CurrencyRow(
    code: String,
    valueText: String,
    isActive: Boolean,
    isSpanish: Boolean,
    onPick: () -> Unit,
    onFocus: () -> Unit
) {
    val colors = LocalRossColors.current
    val namePair = CurrencyRepository.currencyNames[code]
    val subtitle = if (namePair != null) (if (isSpanish) namePair.second else namePair.first) else code

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onFocus)
            .padding(vertical = 4.dp)
    ) {
        Row(
            modifier = Modifier.clickable(onClick = onPick),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = code,
                fontFamily = JetBrainsMonoFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                color = if (isActive) colors.accentText else colors.fg
            )
            Spacer(Modifier.width(6.dp))
            Text(
                text = subtitle,
                fontFamily = InterFamily,
                fontSize = 13.sp,
                color = colors.muted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Icon(
                imageVector = Icons.Rounded.KeyboardArrowDown,
                contentDescription = null,
                tint = if (isActive) colors.accentText else colors.muted,
                modifier = Modifier.size(18.dp)
            )
        }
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
private fun CurrencyPickerSheet(
    codes: List<String>,
    selectedCode: String,
    isSpanish: Boolean,
    searchHint: String,
    onSelect: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val colors = LocalRossColors.current
    var query by remember { mutableStateOf("") }
    val filtered = remember(codes, query, isSpanish) {
        val q = query.trim()
        if (q.isEmpty()) {
            // Put quick favorites at top, then alphabetical
            val favs = CurrencyRepository.quickCodes.filter { it in codes }
            favs + codes.filter { it !in favs }
        } else {
            codes.filter { code ->
                val pair = CurrencyRepository.currencyNames[code]
                code.contains(q, ignoreCase = true) ||
                    (pair != null && (pair.first.contains(q, true) || pair.second.contains(q, true)))
            }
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
                modifier = Modifier.height(360.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                items(filtered, key = { it }) { code ->
                    val selected = code == selectedCode
                    val pair = CurrencyRepository.currencyNames[code]
                    val name = pair?.let { if (isSpanish) it.second else it.first } ?: code
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onSelect(code) },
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
                                text = code,
                                fontFamily = JetBrainsMonoFamily,
                                fontWeight = FontWeight.Bold,
                                color = if (selected) colors.accentText else colors.fg
                            )
                            Text(
                                text = name,
                                fontFamily = InterFamily,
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
