package com.example.attendify.ui.teacher

import android.app.DatePickerDialog
import android.util.Log
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.material3.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Download
import androidx.compose.foundation.background
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.attendify.common.composable.AppScaffold
import com.example.attendify.data.model.Subject
import com.example.attendify.ui.teacher.components.ScrollableDateSelectionRow
import com.example.attendify.ui.teacher.components.StudentList
import com.example.attendify.ui.teacher.components.getCurrentDate
import com.example.attendify.ui.teacher.components.getCurrentMonthYear
import com.example.attendify.ui.teacher.components.getDaysInMonth
import com.example.attendify.ui.teacher.components.getFormattedFullDate
import com.example.attendify.ui.theme.BackgroundColor
import com.example.attendify.ui.theme.CharcoalBlue
import com.example.attendify.ui.theme.PrimaryColor
import com.example.attendify.ui.theme.SecondaryColor
import com.example.attendify.ui.theme.TextPrimary
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

@Composable
fun AttendanceSheet(
    navController: NavController,
    subjectCode: String,
    subjectName: String,
    branch: String,
    semester: String,
    teacherEmail: String,
    viewModel: TeacherDashboardViewModel
) {
    var showDialog by remember { mutableStateOf(false) }

    var selectedDate by remember { mutableStateOf(getCurrentDate()) }
    var currentMonth by remember { mutableStateOf(getCurrentMonthYear()) }
    val students by viewModel.students.collectAsState()
    val isLoadingStudentsList by viewModel.isLoadingStudentsList.collectAsState()
    val fullDate = getFormattedFullDate(selectedDate, currentMonth) ?: ""
    val listState = rememberLazyListState()
    Log.e("dateSelected", "$fullDate attendancesheet")

    val context = LocalContext.current
    val calendar = remember { Calendar.getInstance() }
    var expanded by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        viewModel.loadStudents(branch, semester)
    }

    LaunchedEffect(selectedDate, currentMonth) {
        if (fullDate.isNotEmpty()) {
            viewModel.loadAttendanceStatusForDate(fullDate, subjectName, branch, semester)
        }
    }

    val configuration = LocalConfiguration.current
    val density = LocalDensity.current
    val screenWidth = configuration.screenWidthDp.dp
    val itemWidth = screenWidth / 4

    LaunchedEffect(currentMonth, selectedDate) {
        val daysInMonth = getDaysInMonth(currentMonth)
        val dayInt = selectedDate.toIntOrNull() ?: 1
        val index = daysInMonth.indexOf(dayInt).takeIf { it >= 0 } ?: 0

        // Convert screen width dp to pixels
        val screenWidthPx = with(density) { screenWidth.toPx() }
        val itemWidthPx = with(density) { itemWidth.toPx() }
        val centerOffset = (screenWidthPx / 2) - (itemWidthPx / 2)

        listState.animateScrollToItem(index, scrollOffset = -centerOffset.toInt())
    }

    AppScaffold(
        title = subjectName,
        navController = navController,
        titleTextStyle = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
        showLogo = false,
        showBackButton = true,
        containerColor = BackgroundColor,
        actions = {
            IconButton(
                onClick = { showDialog = true },
                modifier = Modifier
                    .padding(end = 8.dp)
                    .background(PrimaryColor.copy(alpha = 0.1f), CircleShape)
            ) {
                Icon(
                    Icons.Filled.Download,
                    contentDescription = "Download report",
                    tint = PrimaryColor,
                    modifier = Modifier.size(20.dp)
                )
            }

            if (showDialog) {
                AlertDialog(
                    onDismissRequest = { showDialog = false },
                    shape = RoundedCornerShape(24.dp),
                    containerColor = Color.White,
                    title = {
                        Text(
                            text = "Download Report",
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.Bold,
                                color = CharcoalBlue
                            )
                        )
                    },
                    text = {
                        Text(
                            "Would you like to generate and download the attendance report in Excel format?",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextPrimary.copy(alpha = 0.7f)
                        )
                    },
                    confirmButton = {
                        Button(
                            onClick = {
                                showDialog = false
                                val subject = Subject(
                                    subjectName = subjectName,
                                    branch = branch,
                                    semester = semester
                                )
                                viewModel.downloadAttendanceReport(subject, students, context)
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = PrimaryColor),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("Download", fontWeight = FontWeight.Bold)
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = { showDialog = false }) {
                            Text("Cancel", color = PrimaryColor, fontWeight = FontWeight.SemiBold)
                        }
                    }
                )
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .background(BackgroundColor),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Month Navigation & Date Display Card
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Selected Date",
                            style = MaterialTheme.typography.labelMedium,
                            color = TextPrimary.copy(alpha = 0.5f)
                        )
                        Text(
                            text = "$selectedDate $currentMonth",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = CharcoalBlue
                        )
                    }

                    IconButton(
                        onClick = {
                            val initialYear = calendar.get(Calendar.YEAR)
                            val initialMonth = calendar.get(Calendar.MONTH)
                            val initialDay = calendar.get(Calendar.DAY_OF_MONTH)

                            DatePickerDialog(
                                context,
                                { _, year, month, dayOfMonth ->
                                    selectedDate = dayOfMonth.toString().padStart(2, '0')

                                    val cal = Calendar.getInstance().apply {
                                        set(Calendar.YEAR, year)
                                        set(Calendar.MONTH, month)
                                        set(Calendar.DAY_OF_MONTH, 1)
                                    }
                                    val formattedMonthYear =
                                        SimpleDateFormat(
                                            "MMMM yyyy",
                                            Locale.getDefault()
                                        ).format(cal.time)
                                    currentMonth = formattedMonthYear
                                },
                                initialYear,
                                initialMonth,
                                initialDay
                            ).show()
                        },
                        modifier = Modifier.background(SecondaryColor.copy(alpha = 0.1f), CircleShape)
                    ) {
                        Icon(
                            imageVector = Icons.Default.CalendarMonth,
                            contentDescription = "Open Calendar",
                            tint = SecondaryColor,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
            // Scrollable list for date selection
            ScrollableDateSelectionRow(
                selectedDate = selectedDate,
                currentMonth = currentMonth,
                onDateSelected = { newDate -> selectedDate = newDate },
                listState = listState
            )
            // Attendance list of students 
            StudentList(
                students = students,
                subjectName = subjectName,
                markedBy = teacherEmail,
                loading = isLoadingStudentsList,
                viewModel = viewModel,
                date = fullDate
            )
        }
    }
}
