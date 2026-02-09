package com.example.attendify.ui.student.components

import android.util.Log
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBackIos
import androidx.compose.material.icons.automirrored.filled.ArrowForwardIos
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.attendify.ui.student.StudentDashboardViewModel
import com.example.attendify.ui.theme.PrimaryVariant
import com.example.attendify.ui.theme.CharcoalBlue
import com.example.attendify.ui.theme.SecondaryColor
import java.time.LocalDate

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalendarView(
    attendanceMap: Map<String, Int>, // Firestore data: "yyyy-MM-dd" -> 1 or 0
    initialDate: LocalDate,
    localAttendanceMap: MutableMap<String, Int>, // Temporary attendance changes
    viewmodel: StudentDashboardViewModel
) {
    var currentDate by remember { mutableStateOf(initialDate) }
    var showDatePicker by remember { mutableStateOf(false) }
    
    val currentMonth = currentDate.month.name.lowercase().replaceFirstChar { it.uppercase() }
    val currentYear = currentDate.year

    if (showDatePicker) {
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = currentDate.atStartOfDay(java.time.ZoneId.systemDefault()).toInstant().toEpochMilli()
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    datePickerState.selectedDateMillis?.let { millis ->
                        currentDate = java.time.Instant.ofEpochMilli(millis)
                            .atZone(java.time.ZoneId.systemDefault())
                            .toLocalDate()
                    }
                    showDatePicker = false
                }) {
                    Text("OK", color = SecondaryColor)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text("Cancel", color = CharcoalBlue)
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    Card(
        modifier = Modifier
            .fillMaxWidth(0.95f)
            .padding(vertical = 8.dp),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        border = BorderStroke(1.dp, CharcoalBlue.copy(alpha = 0.05f))
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Header: Month + Navigation
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(
                    onClick = { currentDate = currentDate.minusMonths(1) },
                    modifier = Modifier.size(36.dp)
                ) {
                    Icon(
                        Icons.AutoMirrored.Filled.ArrowBackIos,
                        contentDescription = "Prev",
                        modifier = Modifier.size(16.dp),
                        tint = CharcoalBlue
                    )
                }

                Text(
                    text = "$currentMonth $currentYear",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = CharcoalBlue,
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { showDatePicker = true }
                        .padding(horizontal = 12.dp, vertical = 4.dp)
                )

                IconButton(
                    onClick = { currentDate = currentDate.plusMonths(1) },
                    modifier = Modifier.size(36.dp)
                ) {
                    Icon(
                        Icons.AutoMirrored.Filled.ArrowForwardIos,
                        contentDescription = "Next",
                        modifier = Modifier.size(16.dp),
                        tint = CharcoalBlue
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Weekday headers
            val weekdays = listOf("Mo", "Tu", "We", "Th", "Fr", "Sa", "Su")
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceAround
            ) {
                weekdays.forEach {
                    Text(
                        text = it,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = CharcoalBlue.copy(alpha = 0.4f),
                        modifier = Modifier.width(32.dp),
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Calendar generation
            val firstDayOfMonth = currentDate.withDayOfMonth(1)
            val startDayOffset = (firstDayOfMonth.dayOfWeek.value + 6) % 7
            val totalDaysInMonth = currentDate.month.length(firstDayOfMonth.isLeapYear)

            val daysGrid = mutableListOf<List<String>>()
            var day = 1
            for (week in 0 until 6) {
                val row = mutableListOf<String>()
                for (col in 0 until 7) {
                    if (week == 0 && col < startDayOffset || day > totalDaysInMonth) {
                        row.add("")
                    } else {
                        row.add(day.toString())
                        day++
                    }
                }
                daysGrid.add(row)
            }

            // Grid UI
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                daysGrid.filter { it.any { d -> d.isNotEmpty() } }.forEach { week ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceAround
                    ) {
                        week.forEach { dayStr ->
                            val fullDate = if (dayStr.isNotEmpty()) {
                                LocalDate.of(currentDate.year, currentDate.month, dayStr.toInt()).toString()
                            } else ""

                            val attendanceStatus = if (fullDate.isNotEmpty()) {
                                localAttendanceMap[fullDate] ?: attendanceMap[fullDate] ?: -1
                            } else -1
                            val isPredicted = fullDate.isNotEmpty() && localAttendanceMap.containsKey(fullDate)
                            val isToday = fullDate == LocalDate.now().toString()
                            
                            val canPredict = fullDate.isNotEmpty() && (attendanceMap[fullDate] == null)

                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(
                                        color = when {
                                            isPredicted -> Color.Transparent // Hollow for prediction
                                            attendanceStatus == 1 -> Color(0xFF4CAF50)
                                            attendanceStatus == 0 -> Color(0xFFEF5350)
                                            isToday && attendanceStatus == -1 -> SecondaryColor.copy(alpha = 0.1f)
                                            else -> Color.Transparent
                                        }
                                    )
                                    .then(
                                        if (isPredicted) {
                                            Modifier.border(
                                                width = 3.dp, // Thick ring for prediction
                                                color = if (attendanceStatus == 1) Color(0xFF4CAF50) else Color(0xFFEF5350),
                                                shape = CircleShape
                                            )
                                        } else if (isToday) {
                                            Modifier.border(3.5.dp, SecondaryColor, CircleShape)
                                        } else Modifier
                                    )
                                    .clickable(
                                        enabled = canPredict || isPredicted
                                    ) {
                                        val currentStatus = localAttendanceMap[fullDate]
                                        when (currentStatus) {
                                            1 -> localAttendanceMap[fullDate] = 0
                                            0 -> localAttendanceMap.remove(fullDate)
                                            else -> localAttendanceMap[fullDate] = 1
                                        }
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                if (dayStr.isNotEmpty()) {
                                    Text(
                                        text = dayStr,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = if (isToday || isPredicted) FontWeight.Bold else FontWeight.Medium,
                                        color = when {
                                            isPredicted && attendanceStatus == 1 -> Color(0xFF2E7D32)
                                            isPredicted && attendanceStatus == 0 -> Color(0xFFD32F2F)
                                            attendanceStatus == 1 -> Color.White
                                            attendanceStatus == 0 -> Color.White
                                            isToday -> SecondaryColor
                                            else -> CharcoalBlue.copy(alpha = 0.8f)
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            
            // Legend
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterHorizontally),
                verticalAlignment = Alignment.CenterVertically
            ) {
                LegendItem(color = Color(0xFF4CAF50), label = "Present")
                LegendItem(color = Color(0xFFEF5350), label = "Absent")
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .border(2.dp, CharcoalBlue.copy(alpha = 0.4f), CircleShape)
                    )
                    Text("Predicted", style = MaterialTheme.typography.labelSmall, color = CharcoalBlue.copy(alpha = 0.6f))
                }
            }
        }
    }
}

@Composable
fun LegendItem(color: Color, label: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Box(modifier = Modifier.size(10.dp).clip(CircleShape).background(color))
        Text(text = label, style = MaterialTheme.typography.labelSmall, color = CharcoalBlue.copy(alpha = 0.6f))
    }
}






