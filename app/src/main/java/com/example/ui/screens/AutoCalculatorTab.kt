package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.BookingViewModel
import com.example.ui.PriceBreakdown
import java.text.DecimalFormat

@Composable
fun AutoCalculatorTab(
    calculation: PriceBreakdown,
    viewModel: BookingViewModel,
    onInstantBookClick: () -> Unit
) {
    val df = DecimalFormat("#,###")

    // Dynamic State bindings
    val configs by viewModel.costConfigsState.collectAsStateWithLifecycle()
    val calcPyung by viewModel.calcPyung.collectAsStateWithLifecycle()
    val selectedExtraIds by viewModel.selectedExtraConfigIds.collectAsStateWithLifecycle()
    val selectedCategoryId by viewModel.calcSelectedCategoryId.collectAsStateWithLifecycle()
    val calcCleanerCosts by viewModel.calcCleanerCosts.collectAsStateWithLifecycle()
    val calcCleanerCount = calcCleanerCosts.size

    val categories = configs.filter { it.isPerPyung }
    val activeCategory = configs.firstOrNull { it.id == selectedCategoryId && it.isPerPyung }
        ?: categories.firstOrNull()

    // Filter to show options mapped directly to the active category (N:N)
    val activeExtraIds = activeCategory?.mappedExtraIds?.split(",")?.mapNotNull { it.trim().toIntOrNull() } ?: emptyList()
    val extraOptions = configs.filter {
        !it.isPerPyung && it.id in activeExtraIds
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // --- CLEANING CATEGORY CHOOSER ---
        item {
            Text(
                text = "1. 청소 분야 선택",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
            )
            Spacer(modifier = Modifier.height(8.dp))

            if (categories.isEmpty()) {
                Text(
                    text = "등록된 청소 분야가 없습니다. 설정에서 등록해주세요.",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.outline,
                    modifier = Modifier.padding(vertical = 8.dp)
                )
            } else {
                categories.chunked(3).forEach { rowItems ->
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
                    ) {
                        rowItems.forEach { cat ->
                            val isSel = activeCategory?.id == cat.id
                            Card(
                                border = if (isSel) CardDefaults.outlinedCardBorder() else null,
                                colors = CardDefaults.cardColors(
                                    containerColor = if (isSel) {
                                        MaterialTheme.colorScheme.primaryContainer
                                    } else {
                                        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                                    },
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable { viewModel.calcSelectedCategoryId.value = cat.id }
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 12.dp, horizontal = 4.dp)
                                ) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Icon(
                                            imageVector = when {
                                                cat.name.contains("일반") -> Icons.Filled.CleaningServices
                                                cat.name.contains("이사") || cat.name.contains("입주") -> Icons.Filled.Home
                                                cat.name.contains("사무실") || cat.name.contains("매장") -> Icons.Filled.Business
                                                else -> Icons.Filled.Star
                                            },
                                            contentDescription = cat.name,
                                            tint = if (isSel) {
                                                MaterialTheme.colorScheme.primary
                                            } else {
                                                MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                                            },
                                            modifier = Modifier.size(24.dp)
                                        )
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Text(
                                            text = cat.name,
                                            fontSize = 11.sp,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis,
                                            fontWeight = if (isSel) FontWeight.Bold else FontWeight.Normal,
                                            color = if (isSel) {
                                                MaterialTheme.colorScheme.onPrimaryContainer
                                            } else {
                                                MaterialTheme.colorScheme.onSurfaceVariant
                                            }
                                        )
                                        Text(
                                            text = "₩${df.format(cat.price)}/평",
                                            fontSize = 9.sp,
                                            color = if (isSel) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
                                        )
                                    }
                                }
                            }
                        }
                        if (rowItems.size < 3) {
                            repeat(3 - rowItems.size) {
                                Box(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
        }

        // --- PYUNG (FLAT SIZE) SELECTOR ---
        item {
            Text(
                text = "2. 공급면적 설정 (평수)",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
            )
            Spacer(modifier = Modifier.height(4.dp))

            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.2f)
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "설정 면적",
                            style = MaterialTheme.typography.bodyMedium.copy(color = MaterialTheme.colorScheme.outline)
                        )
                        Text(
                            text = "$calcPyung 평",
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        )
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        // -100 pyung
                        TextButton(
                            onClick = { viewModel.calcPyung.value = (calcPyung - 100).coerceAtLeast(5) },
                            contentPadding = PaddingValues(horizontal = 4.dp, vertical = 2.dp),
                            modifier = Modifier.defaultMinSize(minWidth = 36.dp, minHeight = 28.dp)
                        ) {
                            Text("-100", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        }
                        // -10 pyung
                        TextButton(
                            onClick = { viewModel.calcPyung.value = (calcPyung - 10).coerceAtLeast(5) },
                            contentPadding = PaddingValues(horizontal = 4.dp, vertical = 2.dp),
                            modifier = Modifier.defaultMinSize(minWidth = 32.dp, minHeight = 28.dp)
                        ) {
                            Text("-10", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        }
                        // +10 pyung
                        TextButton(
                            onClick = { viewModel.calcPyung.value = (calcPyung + 10).coerceAtMost(500) },
                            contentPadding = PaddingValues(horizontal = 4.dp, vertical = 2.dp),
                            modifier = Modifier.defaultMinSize(minWidth = 32.dp, minHeight = 28.dp)
                        ) {
                            Text("+10", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        }
                        // +100 pyung
                        TextButton(
                            onClick = { viewModel.calcPyung.value = (calcPyung + 100).coerceAtMost(500) },
                            contentPadding = PaddingValues(horizontal = 4.dp, vertical = 2.dp),
                            modifier = Modifier.defaultMinSize(minWidth = 36.dp, minHeight = 28.dp)
                        ) {
                            Text("+100", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Slider(
                        value = calcPyung.toFloat(),
                        onValueChange = { viewModel.calcPyung.value = it.toInt() },
                        valueRange = 5f..500f,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("5평", fontSize = 11.sp, color = MaterialTheme.colorScheme.outline)
                        Text("250평", fontSize = 11.sp, color = MaterialTheme.colorScheme.outline)
                        Text("500평", fontSize = 11.sp, color = MaterialTheme.colorScheme.outline)
                    }
                }
            }
        }

        // --- CLEANER COUNT & LABOR COST CHOICE ---
        item {
            Text(
                text = "3. 청소 인원 및 인건비 설정",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
            )
            Spacer(modifier = Modifier.height(6.dp))

            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.2f)
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    // 1. Cleaner Count Row
                    Row(
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column {
                            Text(
                                text = "추가 청소 인원 설정",
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold)
                            )
                            Text(
                                text = "직접 현장 투입할 전문 헬퍼 인원 수",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.outline
                            )
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            IconButton(
                                onClick = { viewModel.removeCleaner() },
                                modifier = Modifier.size(32.dp)
                            ) {
                                Icon(
                                    Icons.Filled.RemoveCircleOutline, 
                                    contentDescription = "Decrease Cleaners", 
                                    tint = if (calcCleanerCount > 0) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.4f),
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                            Text(
                                text = if (calcCleanerCount == 0) "없음 (기본)" else "$calcCleanerCount 명",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = if (calcCleanerCount > 0) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                                ),
                                modifier = Modifier.padding(horizontal = 4.dp)
                            )
                            IconButton(
                                onClick = { if (calcCleanerCount < 10) viewModel.addCleaner() },
                                modifier = Modifier.size(32.dp)
                            ) {
                                Icon(
                                    Icons.Filled.AddCircleOutline, 
                                    contentDescription = "Increase Cleaners", 
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                        }
                    }

                    if (calcCleanerCosts.isNotEmpty()) {
                        calcCleanerCosts.forEachIndexed { index, cost ->
                            Spacer(modifier = Modifier.height(16.dp))
                            Divider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.05f))
                            Spacer(modifier = Modifier.height(12.dp))

                            // Helper Name and cost
                            Row(
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column {
                                    Text(
                                        text = "전문 헬퍼 ${index + 1} 인건비",
                                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium)
                                    )
                                    Text(
                                        text = "헬퍼 ${index + 1}의 개별 인건비 단가",
                                        fontSize = 11.sp,
                                        color = MaterialTheme.colorScheme.outline
                                    )
                                }
                                Text(
                                    text = "₩${df.format(cost)}",
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                )
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            // Quick buttons (Presets) for individual helper (max 100만)
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                listOf(100000L, 200000L, 300000L, 500000L).forEach { preset ->
                                    val isSelected = cost == preset
                                    OutlinedButton(
                                        onClick = { viewModel.updateCleanerCost(index, preset) },
                                        shape = RoundedCornerShape(8.dp),
                                        colors = ButtonDefaults.outlinedButtonColors(
                                            containerColor = if (isSelected) MaterialTheme.colorScheme.primaryContainer else Color.Transparent,
                                            contentColor = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface
                                        ),
                                        border = BorderStroke(
                                            width = 1.dp,
                                            color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
                                        ),
                                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                        modifier = Modifier.weight(1f).height(32.dp)
                                    ) {
                                        Text("${preset / 10000}만", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            Slider(
                                value = cost.toFloat(),
                                onValueChange = { viewModel.updateCleanerCost(index, (it.toLong() / 5000) * 5000) },
                                valueRange = 50000f..1000000f,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Row(
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("5만원", fontSize = 11.sp, color = MaterialTheme.colorScheme.outline)
                                Text("50만원", fontSize = 11.sp, color = MaterialTheme.colorScheme.outline)
                                Text("100만원", fontSize = 11.sp, color = MaterialTheme.colorScheme.outline)
                            }
                        }

                        // --- LABOR COST DIAGRAM (직관적인 도표/다이어그램 형식) ---
                        Spacer(modifier = Modifier.height(18.dp))
                        Divider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f))
                        Spacer(modifier = Modifier.height(14.dp))
                        
                        Text(
                            text = "📊 실시간 인건비 분석 다이어그램 (인원수/비용)",
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.outline
                            ),
                            modifier = Modifier.padding(bottom = 8.dp)
                        )

                        // Visual Bar Graph Layout
                        Column(
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.25f), RoundedCornerShape(10.dp))
                                .padding(12.dp)
                        ) {
                            calcCleanerCosts.forEachIndexed { index, cost ->
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    // 1. Personnel (인원수)
                                    Text(
                                        text = "헬퍼 ${index + 1}",
                                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant),
                                        modifier = Modifier.width(48.dp)
                                    )

                                    // 2. Bar Diagram representation based on 1M max limit
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(16.dp)
                                            .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.06f), RoundedCornerShape(8.dp))
                                    ) {
                                        val fillFraction = (cost.toFloat() / 1000000f).coerceIn(0.05f, 1.0f)
                                        Box(
                                            modifier = Modifier
                                                .fillMaxHeight()
                                                .fillMaxWidth(fillFraction)
                                                .background(
                                                    brush = Brush.horizontalGradient(
                                                        colors = listOf(
                                                            MaterialTheme.colorScheme.primaryContainer,
                                                            MaterialTheme.colorScheme.primary
                                                        )
                                                    ),
                                                    shape = RoundedCornerShape(8.dp)
                                                )
                                        )
                                    }

                                    // 3. Labor Cost (비용만 표기)
                                    Text(
                                        text = "₩${df.format(cost)}",
                                        style = MaterialTheme.typography.bodySmall.copy(
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.primary
                                        ),
                                        modifier = Modifier.width(75.dp),
                                        textAlign = TextAlign.End
                                    )
                                }
                            }
                        }

                        // Total sum display at the bottom of the card
                        Spacer(modifier = Modifier.height(16.dp))
                        Divider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f))
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(
                            horizontalArrangement = Arrangement.End,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            val totalLabor = calcCleanerCosts.sum()
                            Text(
                                text = "총 추가 인건비: ₩${df.format(totalLabor)}",
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            )
                        }
                    }
                }
            }
        }

        // --- EXTRA CHOICE CHECKBOXES ---
        item {
            Text(
                text = "4. 특별 맞춤 추가 옵션",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
            )
            Spacer(modifier = Modifier.height(8.dp))

            if (extraOptions.isEmpty()) {
                Text(
                    text = "등록된 추가 옵션이 없습니다. 설정에서 등록해주세요.",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.outline,
                    modifier = Modifier.padding(vertical = 8.dp)
                )
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    extraOptions.forEach { option ->
                        val isChecked = option.id in selectedExtraIds
                        ExtraRow(
                            label = option.name,
                            fixedPrice = option.price,
                            isChecked = isChecked,
                            onCheckedChange = { checked ->
                                if (checked) {
                                    viewModel.selectedExtraConfigIds.value = selectedExtraIds + option.id
                                } else {
                                    viewModel.selectedExtraConfigIds.value = selectedExtraIds - option.id
                                }
                            },
                            iconElement = when {
                                option.name.contains("유리창") || option.name.contains("창문") -> Icons.Filled.GridOn
                                option.name.contains("베란다") -> Icons.Filled.GridOn
                                option.name.contains("기름때") || option.name.contains("주방") -> Icons.Filled.SoupKitchen
                                option.name.contains("소독") || option.name.contains("피톤치드") -> Icons.Filled.Eco
                                option.name.contains("쓰레기") -> Icons.Filled.Delete
                                else -> Icons.Filled.Add
                            }
                        )
                    }
                }
            }
        }

        // --- RECEIPT STATEMENT (REAL-TIME COMPUTATION BILL) ---
        item {
            Text(
                text = "5. 실시간 견적 명세서",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
            )
            Spacer(modifier = Modifier.height(8.dp))

            Card(
                shape = RoundedCornerShape(16.dp),
                border = CardDefaults.outlinedCardBorder(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(18.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Calculate,
                            contentDescription = "Bill Detail",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "CleanSync ESTIMATED QUOTE",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                            letterSpacing = 1.sp
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    Divider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.1f))
                    Spacer(modifier = Modifier.height(12.dp))

                    ReceiptLine(
                        label = "${calculation.cleaningType} 기본금액 (${calculation.pyung}평 × ₩${df.format(calculation.baseRate)})",
                        valueString = "₩ ${df.format(calculation.basePrice)}"
                    )

                    if (calculation.extraPrice > 0) {
                        ReceiptLine(
                            label = "수정/추가 서비스 (${calculation.selectedExtrasNames})",
                            valueString = "₩ ${df.format(calculation.extraPrice)}",
                            isValueAccent = true
                        )
                    } else {
                        ReceiptLine(label = "추가 서비스 미선택", valueString = "₩ 0")
                    }

                    if (calculation.cleanerCount > 0) {
                        val cleanerDesc = if (calculation.individualCleanerCosts.all { it == (calculation.individualCleanerCosts.firstOrNull() ?: 0L) }) {
                            "전문 인력 인건비 (헬퍼 ${calculation.cleanerCount}명 × ₩${df.format(calculation.cleanerLaborRate)})"
                        } else {
                            "전문 인력 인건비 (헬퍼 ${calculation.cleanerCount}명, 개별 단가 적용)"
                        }
                        ReceiptLine(
                            label = cleanerDesc,
                            valueString = "₩ ${df.format(calculation.cleanerLaborPrice)}",
                            isValueAccent = true
                        )

                        // Compact Labor Cost Diagram for the receipt (인원수/비용만 깔끔하게 시각화)
                        Spacer(modifier = Modifier.height(4.dp))
                        Column(
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.03f), RoundedCornerShape(8.dp))
                                .padding(8.dp)
                        ) {
                            calculation.individualCleanerCosts.forEachIndexed { index, cost ->
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    // 1. Count / Personnel index (인원수)
                                    Text(
                                        text = "${index + 1}명",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.outline),
                                        modifier = Modifier.width(32.dp)
                                    )

                                    // 2. Bar Gauge (max 100만 기준)
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(10.dp)
                                            .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.05f), RoundedCornerShape(5.dp))
                                    ) {
                                        val fillFraction = (cost.toFloat() / 1000000f).coerceIn(0.05f, 1.0f)
                                        Box(
                                            modifier = Modifier
                                                .fillMaxHeight()
                                                .fillMaxWidth(fillFraction)
                                                .background(
                                                    brush = Brush.horizontalGradient(
                                                        colors = listOf(
                                                            MaterialTheme.colorScheme.primary.copy(alpha = 0.5f),
                                                            MaterialTheme.colorScheme.primary
                                                        )
                                                    ),
                                                    shape = RoundedCornerShape(5.dp)
                                                )
                                        )
                                    }

                                    // 3. Labor Cost (비용만 표기)
                                    Text(
                                        text = "₩${df.format(cost)}",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        ),
                                        modifier = Modifier.width(62.dp),
                                        textAlign = TextAlign.End
                                    )
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    Divider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.05f))
                    Spacer(modifier = Modifier.height(8.dp))

                    ReceiptLine(
                        label = "공급 가액 합계",
                        valueString = "₩ ${df.format(calculation.subtotal)}",
                        isLabelBold = true
                    )

                    ReceiptLine(
                        label = "부가가치세 (VAT 10%)",
                        valueString = "₩ ${df.format(calculation.vat)}"
                    )

                    Spacer(modifier = Modifier.height(10.dp))
                    Divider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.2f))
                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "최종 결제 예정 금액",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                        )
                        Text(
                            text = "₩ ${df.format(calculation.total)}",
                            style = MaterialTheme.typography.headlineSmall.copy(
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            ),
                            modifier = Modifier.testTag("calculator_grand_total")
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Button(
                        onClick = onInstantBookClick,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("calculator_instant_book_button")
                    ) {
                        Icon(Icons.Filled.CalendarMonth, contentDescription = "Create booking")
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "이 견적으로 실시간 예약 진행",
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        )
                    }
                }
            }
        }
        item {
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
fun ExtraRow(
    label: String,
    fixedPrice: Long,
    isChecked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    iconElement: androidx.compose.ui.graphics.vector.ImageVector
) {
    val df = DecimalFormat("#,###")

    Card(
        shape = RoundedCornerShape(10.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isChecked) {
                MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.4f)
            } else {
                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.15f)
            }
        ),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!isChecked) }
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
        ) {
            Icon(
                imageVector = iconElement,
                contentDescription = label,
                tint = if (isChecked) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.outline,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = label,
                    fontSize = 12.sp,
                    fontWeight = if (isChecked) FontWeight.SemiBold else FontWeight.Normal,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "+ ₩ ${df.format(fixedPrice)} 원",
                    fontSize = 11.sp,
                    color = if (isChecked) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.outline,
                    fontWeight = FontWeight.Medium
                )
            }
            Checkbox(
                checked = isChecked,
                onCheckedChange = null, // Handled by clickable Row
                colors = CheckboxDefaults.colors(checkedColor = MaterialTheme.colorScheme.secondary)
            )
        }
    }
}

@Composable
fun ReceiptLine(
    label: String,
    valueString: String,
    isLabelBold: Boolean = false,
    isValueAccent: Boolean = false
) {
    Row(
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
    ) {
        Text(
            text = label,
            fontSize = 12.sp,
            fontWeight = if (isLabelBold) FontWeight.Bold else FontWeight.Normal,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = valueString,
            fontSize = 12.sp,
            fontWeight = if (isLabelBold || isValueAccent) FontWeight.Bold else FontWeight.Normal,
            color = if (isValueAccent) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurface
        )
    }
}
