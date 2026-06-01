package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.CostConfigEntity
import com.example.ui.BookingViewModel
import java.text.DecimalFormat

@Composable
fun SettingsTab(viewModel: BookingViewModel) {
    val df = DecimalFormat("#,###")

    val configs by viewModel.costConfigsState.collectAsStateWithLifecycle()
    val bizName by viewModel.businessName.collectAsStateWithLifecycle()
    val bizPhone by viewModel.businessPhone.collectAsStateWithLifecycle()
    val bizAddress by viewModel.businessAddress.collectAsStateWithLifecycle()

    var showAddDialog by remember { mutableStateOf(false) }
    var editingConfig by remember { mutableStateOf<CostConfigEntity?>(null) }

    val categories = configs.filter { it.isPerPyung }
    val extraOptions = configs.filter { !it.isPerPyung }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // --- 1. BUSINESS PROFILE ---
        item {
            Text(
                text = "업체 프로필 관리",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
            )
            Spacer(modifier = Modifier.height(8.dp))

            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.2f)),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedTextField(
                        value = bizName,
                        onValueChange = { viewModel.businessName.value = it },
                        label = { Text("업체명") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = bizPhone,
                        onValueChange = { viewModel.businessPhone.value = it },
                        label = { Text("대표 연락처") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = bizAddress,
                        onValueChange = { viewModel.businessAddress.value = it },
                        label = { Text("업체 주소") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }

        // --- 2. COST SETTING HEADLINE ---
        item {
            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "청소 분야 및 옵션 단가 설정",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )
                    Text(
                        text = "각 항목을 누르면 단가 수정 및 삭제가 가능히며 즉시 계산기에 동적 연동됩니다.",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.outline
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Button(
                    onClick = { showAddDialog = true },
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Icon(Icons.Filled.Add, contentDescription = "Add Item", modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("추가", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        // --- 3. PYUNG BASED RATES ---
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.15f)),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.padding(bottom = 8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Layers,
                            contentDescription = "Pyung Unit",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "기본 대청소 평당 단가 목록",
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }

                    if (categories.isEmpty()) {
                        Text(
                            text = "등록된 평당 단가 항목이 없습니다.",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.outline,
                            modifier = Modifier.padding(vertical = 12.dp)
                        )
                    } else {
                        categories.forEachIndexed { idx, config ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { editingConfig = config }
                                    .padding(vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = config.name,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Medium
                                    )
                                    val mappedIds = config.mappedExtraIds?.split(",")?.mapNotNull { it.trim().toIntOrNull() } ?: emptyList()
                                    val mappedNames = configs.filter { !it.isPerPyung && it.id in mappedIds }.map { it.name }
                                    if (mappedNames.isNotEmpty()) {
                                        Text(
                                            text = "연결 고정비: ${mappedNames.joinToString(", ")}",
                                            fontSize = 10.sp,
                                            color = MaterialTheme.colorScheme.primary,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    } else {
                                        Text(
                                            text = "연결 고정비 없음 (공통 옵션만 표시)",
                                            fontSize = 10.sp,
                                            color = MaterialTheme.colorScheme.outline
                                        )
                                    }
                                    if (config.isSystem) {
                                        Text(
                                            text = "시스템 기본 단가",
                                            fontSize = 9.sp,
                                            color = MaterialTheme.colorScheme.outline
                                        )
                                    }
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = "₩ ${df.format(config.price)} 원 / 평",
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.secondary
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Icon(
                                        imageVector = Icons.Filled.ChevronRight,
                                        contentDescription = "Edit",
                                        tint = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f),
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                            if (idx < categories.lastIndex) {
                                Divider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.05f))
                            }
                        }
                    }
                }
            }
        }

        // --- 4. FLAT COSTS / EXTRA OPTIONS ---
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.15f)),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.padding(bottom = 8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.AddCircle,
                            contentDescription = "Extra option",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "선택형 추가 서비스 고정 비용 목록",
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }

                    if (extraOptions.isEmpty()) {
                        Text(
                            text = "등록된 추가 옵션 항목이 없습니다.",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.outline,
                            modifier = Modifier.padding(vertical = 12.dp)
                        )
                    } else {
                        extraOptions.forEachIndexed { idx, config ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { editingConfig = config }
                                    .padding(vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = config.name,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Medium
                                    )
                                    val mappedCategories = categories.filter { cat ->
                                        val ids = cat.mappedExtraIds?.split(",")?.mapNotNull { it.trim().toIntOrNull() } ?: emptyList()
                                        config.id in ids
                                    }.map { it.name }
                                    if (mappedCategories.isNotEmpty()) {
                                        Text(
                                            text = "연결 청소: ${mappedCategories.joinToString(", ")}",
                                            fontSize = 10.sp,
                                            color = MaterialTheme.colorScheme.primary,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    } else {
                                        Text(
                                            text = "연결 청소 없음 (평당 단가 수정에서 연결 필요)",
                                            fontSize = 10.sp,
                                            color = MaterialTheme.colorScheme.outline
                                        )
                                    }
                                    if (config.isSystem) {
                                        Text(
                                            text = "시스템 추가 서비스",
                                            fontSize = 9.sp,
                                            color = MaterialTheme.colorScheme.outline
                                        )
                                    }
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = "₩ ${df.format(config.price)} 원",
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.secondary
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Icon(
                                        imageVector = Icons.Filled.ChevronRight,
                                        contentDescription = "Edit",
                                        tint = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f),
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                            if (idx < extraOptions.lastIndex) {
                                Divider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.05f))
                            }
                        }
                    }
                }
            }
        }

        // --- 5. INITIALIZE ACTION ---
        item {
            Button(
                onClick = {
                    viewModel.resetCostConfigsToDefault()
                    viewModel.businessName.value = "클린싱크 홈케어 (CleanSync)"
                    viewModel.businessPhone.value = "1588-9999"
                    viewModel.businessAddress.value = "서울특별시 강남구 테헤란로 123, 5층"
                },
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.outline),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Filled.Settings, contentDescription = "Reset Settings", modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.6.dp))
                Text("기본 단가 및 설정 초기화")
            }
            Spacer(modifier = Modifier.height(24.dp))
        }
    }

    // Modal adding cost item dialog
    if (showAddDialog) {
        var newName by remember { mutableStateOf("") }
        var newPriceText by remember { mutableStateOf("") }
        var selectPerPyung by remember { mutableStateOf(false) }
        var selectedExtraTagIds by remember { mutableStateOf(setOf<Int>()) }

        Dialog(onDismissRequest = { showAddDialog = false }) {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth().padding(16.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "새 단가 및 옵션 추가",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )

                    OutlinedTextField(
                        value = newName,
                        onValueChange = { newName = it },
                        label = { Text("항목 이름 *") },
                        placeholder = { Text("예: 침대 피톤치드 세척 등") },
                        singleLine = true,
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = newPriceText,
                        onValueChange = { input -> newPriceText = input.filter { it.isDigit() } },
                        label = { Text("비용 (원) *") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        placeholder = { Text("예: 30000") },
                        singleLine = true,
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Column {
                        Text("단가 계산 방식 *", fontSize = 11.sp, color = MaterialTheme.colorScheme.outline)
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            OutlinedButton(
                                onClick = { selectPerPyung = true },
                                modifier = Modifier
                                    .weight(1f)
                                    .background(
                                        if (selectPerPyung) MaterialTheme.colorScheme.primaryContainer else Color.Transparent,
                                        RoundedCornerShape(8.dp)
                                    ),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text("평당 단가")
                            }
                            OutlinedButton(
                                onClick = { selectPerPyung = false },
                                modifier = Modifier
                                    .weight(1f)
                                    .background(
                                        if (!selectPerPyung) MaterialTheme.colorScheme.primaryContainer else Color.Transparent,
                                        RoundedCornerShape(8.dp)
                                    ),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text("고정 추가비")
                            }
                        }
                    }

                    if (selectPerPyung) {
                        val additionalServices = configs.filter { !it.isPerPyung }
                        Column {
                            Text("연결할 고정 추가 비용 옵션 (태그 선택) *", fontSize = 11.sp, color = MaterialTheme.colorScheme.outline)
                            Spacer(modifier = Modifier.height(6.dp))
                            if (additionalServices.isEmpty()) {
                                Text("등록된 고정 추가 비용 옵션이 없습니다.", fontSize = 11.sp, color = MaterialTheme.colorScheme.outline)
                            } else {
                                LazyRow(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
                                ) {
                                    items(additionalServices) { extra ->
                                        val isSelected = selectedExtraTagIds.contains(extra.id)
                                        Card(
                                            colors = CardDefaults.cardColors(
                                                containerColor = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.2f)
                                            ),
                                            border = BorderStroke(1.dp, if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
                                            shape = RoundedCornerShape(16.dp),
                                            modifier = Modifier.clickable {
                                                selectedExtraTagIds = if (isSelected) {
                                                    selectedExtraTagIds - extra.id
                                                } else {
                                                    selectedExtraTagIds + extra.id
                                                }
                                            }
                                        ) {
                                            Text(
                                                text = extra.name,
                                                fontSize = 11.sp,
                                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    } else {
                        Column {
                            Text("연결 설정 정보", fontSize = 11.sp, color = MaterialTheme.colorScheme.outline)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "기본 평당 단가(분야) 목록 추가/수정 화면에서 이 항목을 선택하여 연결할 수 있습니다.",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.outline
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        OutlinedButton(
                            onClick = { showAddDialog = false },
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("취소")
                        }

                        Button(
                            onClick = {
                                val priceValue = newPriceText.toLongOrNull() ?: 0L
                                if (newName.isNotBlank()) {
                                    viewModel.addCostConfig(
                                        name = newName,
                                        price = priceValue,
                                        isPerPyung = selectPerPyung,
                                        parentCategoryId = null,
                                        mappedExtraIds = if (selectPerPyung) selectedExtraTagIds.joinToString(",") else null
                                    )
                                    showAddDialog = false
                                }
                            },
                            enabled = newName.isNotBlank() && newPriceText.isNotBlank(),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("추가 등록")
                        }
                    }
                }
            }
        }
    }

    // Modal editing/removing cost item dialog
    if (editingConfig != null) {
        val config = editingConfig!!
        var nameEdit by remember { mutableStateOf(config.name) }
        var priceEditStr by remember { mutableStateOf(config.price.toString()) }
        var isPerPyungEdit by remember { mutableStateOf(config.isPerPyung) }
        var selectedExtraTagIdsEdit by remember {
            mutableStateOf(
                config.mappedExtraIds?.split(",")?.mapNotNull { it.trim().toIntOrNull() }?.toSet() ?: emptySet()
            )
        }

        Dialog(onDismissRequest = { editingConfig = null }) {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth().padding(16.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "비용 설정 변경 및 삭제",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )

                    OutlinedTextField(
                        value = nameEdit,
                        onValueChange = { nameEdit = it },
                        label = { Text("항목 이름 *") },
                        singleLine = true,
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = priceEditStr,
                        onValueChange = { input -> priceEditStr = input.filter { it.isDigit() } },
                        label = { Text(if (isPerPyungEdit) "평당 비용 (원) *" else "고정 추가 비용 (원) *") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Column {
                        Text("단가 계산 방식 *", fontSize = 11.sp, color = MaterialTheme.colorScheme.outline)
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            OutlinedButton(
                                onClick = { isPerPyungEdit = true },
                                modifier = Modifier
                                    .weight(1f)
                                    .background(
                                        if (isPerPyungEdit) MaterialTheme.colorScheme.primaryContainer else Color.Transparent,
                                        RoundedCornerShape(8.dp)
                                    ),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text("평당 단가")
                            }
                            OutlinedButton(
                                onClick = { isPerPyungEdit = false },
                                modifier = Modifier
                                    .weight(1f)
                                    .background(
                                        if (!isPerPyungEdit) MaterialTheme.colorScheme.primaryContainer else Color.Transparent,
                                        RoundedCornerShape(8.dp)
                                    ),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text("고정 추가비")
                            }
                        }
                    }

                    if (isPerPyungEdit) {
                        val additionalServices = configs.filter { !it.isPerPyung }
                        Column {
                            Text("연결할 고정 추가 비용 옵션 (태그 선택) *", fontSize = 11.sp, color = MaterialTheme.colorScheme.outline)
                            Spacer(modifier = Modifier.height(6.dp))
                            if (additionalServices.isEmpty()) {
                                Text("등록된 고정 추가 비용 옵션이 없습니다.", fontSize = 11.sp, color = MaterialTheme.colorScheme.outline)
                            } else {
                                LazyRow(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
                                ) {
                                    items(additionalServices) { extra ->
                                        val isSelected = selectedExtraTagIdsEdit.contains(extra.id)
                                        Card(
                                            colors = CardDefaults.cardColors(
                                                containerColor = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.2f)
                                            ),
                                            border = BorderStroke(1.dp, if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
                                            shape = RoundedCornerShape(16.dp),
                                            modifier = Modifier.clickable {
                                                selectedExtraTagIdsEdit = if (isSelected) {
                                                    selectedExtraTagIdsEdit - extra.id
                                                } else {
                                                    selectedExtraTagIdsEdit + extra.id
                                                }
                                            }
                                        ) {
                                            Text(
                                                text = extra.name,
                                                fontSize = 11.sp,
                                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    } else {
                        Column {
                            Text("연결 설정 정보", fontSize = 11.sp, color = MaterialTheme.colorScheme.outline)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "기본 평당 단가(분야) 목록 추가/수정 화면에서 이 항목을 선택하여 연결할 수 있습니다.",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.outline
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Button(
                            onClick = {
                                viewModel.deleteCostConfig(config)
                                editingConfig = null
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Filled.Delete, contentDescription = "Delete config item", modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("삭제")
                        }

                        Button(
                            onClick = {
                                val updatedPrice = priceEditStr.toLongOrNull() ?: 0L
                                if (nameEdit.isNotBlank()) {
                                    viewModel.updateCostConfig(
                                        config.copy(
                                            name = nameEdit,
                                            price = updatedPrice,
                                            isPerPyung = isPerPyungEdit,
                                            parentCategoryId = null,
                                            mappedExtraIds = if (isPerPyungEdit) selectedExtraTagIdsEdit.joinToString(",") else null
                                        )
                                    )
                                    editingConfig = null
                                }
                            },
                            enabled = nameEdit.isNotBlank() && priceEditStr.isNotBlank(),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("저장 완료")
                        }
                    }

                    OutlinedButton(
                        onClick = { editingConfig = null },
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("닫기 (취소)")
                    }
                }
            }
        }
    }
}
