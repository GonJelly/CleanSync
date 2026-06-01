package com.example.ui.screens

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.ui.PriceBreakdown
import java.text.DecimalFormat
import java.util.*

@Composable
fun InstantBookingDialog(
    priceBreakdown: PriceBreakdown,
    onDismiss: () -> Unit,
    onConfirm: (String, String, String, String, String, String) -> Unit
) {
    val df = DecimalFormat("#,###")
    val context = LocalContext.current

    var customerName by remember { mutableStateOf("") }
    var customerPhone by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }

    // Date/Time calendar states
    val calendar = Calendar.getInstance()
    val todayStr = String.format(
        "%d-%02d-%02d",
        calendar.get(Calendar.YEAR),
        calendar.get(Calendar.MONTH) + 1,
        calendar.get(Calendar.DAY_OF_MONTH)
    )

    var selectedStartDate by remember { mutableStateOf(todayStr) }
    var selectedEndDate by remember { mutableStateOf(todayStr) }
    var selectedTime by remember { mutableStateOf("10:00") }

    // Date Picker Dialog setups
    val startDatePickerDialog = DatePickerDialog(
        context,
        { _, year, month, dayOfMonth ->
            selectedStartDate = String.format("%d-%02d-%02d", year, month + 1, dayOfMonth)
            if (selectedEndDate < selectedStartDate) {
                selectedEndDate = selectedStartDate
            }
        },
        calendar.get(Calendar.YEAR),
        calendar.get(Calendar.MONTH),
        calendar.get(Calendar.DAY_OF_MONTH)
    )

    val endDatePickerDialog = DatePickerDialog(
        context,
        { _, year, month, dayOfMonth ->
            val tempEnd = String.format("%d-%02d-%02d", year, month + 1, dayOfMonth)
            if (tempEnd >= selectedStartDate) {
                selectedEndDate = tempEnd
            } else {
                android.widget.Toast.makeText(context, "종료일은 시작일보다 빠를 수 없습니다.", android.widget.Toast.LENGTH_SHORT).show()
            }
        },
        calendar.get(Calendar.YEAR),
        calendar.get(Calendar.MONTH),
        calendar.get(Calendar.DAY_OF_MONTH)
    )

    // Time Picker Dialog setup
    val timePickerDialog = TimePickerDialog(
        context,
        { _, hourOfDay, minute ->
            selectedTime = String.format("%02d:%02d", hourOfDay, minute)
        },
        10, 0, true
    )

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp)
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    text = "새 청소 예약 등록",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )

                // Summation highlight banner
                Card(
                    shape = RoundedCornerShape(8.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "${priceBreakdown.cleaningType} • ${priceBreakdown.pyung}평 견적가",
                            style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.primary),
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "₩ ${df.format(priceBreakdown.total)} 원",
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.Black,
                                color = MaterialTheme.colorScheme.primary
                            )
                        )
                    }
                }

                // Customer Name Input
                OutlinedTextField(
                    value = customerName,
                    onValueChange = { customerName = it },
                    label = { Text("고객 성함 *") },
                    singleLine = true,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("booking_dialog_name")
                )

                // Customer Phone Input
                OutlinedTextField(
                    value = customerPhone,
                    onValueChange = { customerPhone = it },
                    label = { Text("고객 연락처 *") },
                    placeholder = { Text("예: 010-1234-5678") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("booking_dialog_phone")
                )

                // Start date & End date selectors
                Column {
                    Text("서비스 기간 설정 *", fontSize = 11.sp, color = MaterialTheme.colorScheme.outline)
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        OutlinedButton(
                            onClick = { startDatePickerDialog.show() },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp)
                        ) {
                            Icon(Icons.Filled.CalendarMonth, contentDescription = "Start Date picker", modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Column(horizontalAlignment = Alignment.Start) {
                                Text("시작일", fontSize = 9.sp, color = MaterialTheme.colorScheme.outline)
                                Text(selectedStartDate, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        }

                        Text("~", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.outline)

                        OutlinedButton(
                            onClick = { endDatePickerDialog.show() },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp)
                        ) {
                            Icon(Icons.Filled.CalendarMonth, contentDescription = "End Date picker", modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Column(horizontalAlignment = Alignment.Start) {
                                Text("종료일", fontSize = 9.sp, color = MaterialTheme.colorScheme.outline)
                                Text(selectedEndDate, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                // Time picker button
                Column {
                    Text("시작 시간 *", fontSize = 11.sp, color = MaterialTheme.colorScheme.outline)
                    Spacer(modifier = Modifier.height(4.dp))
                    OutlinedButton(
                        onClick = { timePickerDialog.show() },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Icon(Icons.Filled.Schedule, contentDescription = "Time picker", modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(selectedTime, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }

                // Special Notes / Password Input
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("요청사항 / 출입방법") },
                    placeholder = { Text("예: 현관 비밀번호 1234*, 소독제 넉넉히 도포요청") },
                    minLines = 2,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("booking_dialog_notes")
                )

                Spacer(modifier = Modifier.height(4.dp))

                // Actions Cancel/Confirm
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("취소")
                    }

                    Button(
                        onClick = {
                            if (customerName.isNotBlank() && customerPhone.isNotBlank()) {
                                onConfirm(customerName, customerPhone, notes, selectedStartDate, selectedEndDate, selectedTime)
                            }
                        },
                        enabled = customerName.isNotBlank() && customerPhone.isNotBlank(),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("booking_dialog_confirm_button"),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("예약 완료 등록")
                    }
                }
            }
        }
    }
}
