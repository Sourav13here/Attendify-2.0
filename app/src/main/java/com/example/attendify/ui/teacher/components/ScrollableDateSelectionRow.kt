// components/ScrollableDateSelectionRow.kt
package com.example.attendify.ui.teacher.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text

import com.example.attendify.ui.theme.CharcoalBlue
import com.example.attendify.ui.theme.PrimaryColor
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.attendify.R
import com.example.attendify.ui.theme.SecondaryColor
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun ScrollableDateSelectionRow(
    selectedDate: String,
    currentMonth: String,
    onDateSelected: (String) -> Unit,
    listState: LazyListState
) {
    val daysInMonth = getDaysInMonth(currentMonth)
    val todayFullDate = getCurrentFullDate()

    val screenWidth = LocalConfiguration.current.screenWidthDp.dp
    val itemWidth = screenWidth / 4

    val todayIndex = daysInMonth.indexOfFirst {
        val fullDate = String.format("%02d", it) + " " + currentMonth
        fullDate == todayFullDate
    }

    LaunchedEffect(currentMonth) {
        if (todayIndex != -1) {
            val centerIndex = (todayIndex - 1).coerceAtLeast(0)
            val maxIndex = daysInMonth.size - 3
            val scrollToIndex = centerIndex.coerceAtMost(maxIndex)
            listState.scrollToItem(scrollToIndex)
        }
    }

    val totalItems = daysInMonth.size
    val visibleItems = listState.layoutInfo.visibleItemsInfo.size
    val firstIndex = listState.firstVisibleItemIndex
    val scrollBarWidth = screenWidth / (totalItems / visibleItems.toFloat()).coerceAtLeast(1f)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
    ) {
        LazyRow(
            modifier = Modifier.fillMaxWidth(),
            state = listState,
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(daysInMonth) { date ->
                val dateString = String.format("%02d", date)
                val dayOfWeek = getDayOfWeek(date, currentMonth)
                val fullDate = "$dateString $currentMonth"
                val isToday = fullDate == todayFullDate
                val isSelectedDate = dateString == selectedDate

                Card(
                    modifier = Modifier
                        .width(65.dp)
                        .height(85.dp)
                        .clickable { onDateSelected(dateString) },
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isSelectedDate) PrimaryColor else Color.White
                    ),
                    elevation = CardDefaults.cardElevation(
                        defaultElevation = if (isSelectedDate) 4.dp else 1.dp
                    ),
                    border = if (isToday && !isSelectedDate) 
                        BorderStroke(2.dp, PrimaryColor.copy(alpha = 0.5f)) 
                    else null
                ) {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = dayOfWeek.uppercase(),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = if (isSelectedDate) Color.White.copy(alpha = 0.8f) else Color.Gray
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = dateString,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (isSelectedDate) Color.White else CharcoalBlue
                        )
                        if (isToday) {
                            Box(
                                modifier = Modifier
                                    .padding(top = 4.dp)
                                    .size(4.dp)
                                    .background(
                                        if (isSelectedDate) Color.White else PrimaryColor,
                                        CircleShape
                                    )
                            )
                        }
                    }
                }
            }
        }
    }
}


fun getCurrentFullDate(): String {
    return SimpleDateFormat("dd MMMM yyyy", Locale.getDefault()).format(Date())
}

fun getCurrentDate(): String = SimpleDateFormat("dd", Locale.getDefault()).format(Date())

fun getCurrentMonthYear(): String =
    SimpleDateFormat("MMMM yyyy", Locale.getDefault()).format(Date())

fun getDaysInMonth(monthYear: String): List<Int> {
    val calendar = Calendar.getInstance()
    calendar.time = SimpleDateFormat("MMMM yyyy", Locale.getDefault()).parse(monthYear)!!
    return (1..calendar.getActualMaximum(Calendar.DAY_OF_MONTH)).toList()
}

fun getDayOfWeek(day: Int, monthYear: String): String {
    val calendar = Calendar.getInstance()
    calendar.time = SimpleDateFormat("MMMM yyyy", Locale.getDefault()).parse(monthYear)!!
    calendar.set(Calendar.DAY_OF_MONTH, day)
    return SimpleDateFormat("EEE", Locale.getDefault()).format(calendar.time)
}

fun getFormattedFullDate(selectedDate: String, currentMonth: String): String? {
    val inputFormat = SimpleDateFormat("dd MMMM yyyy", Locale.getDefault())
    val outputFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
    val date = inputFormat.parse("$selectedDate $currentMonth") ?: return null
    return outputFormat.format(date)
}
