package com.example.attendify.ui.teacher.components

import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.attendify.data.model.Student
import com.example.attendify.ui.teacher.TeacherDashboardViewModel
import com.example.attendify.ui.theme.CharcoalBlue
import com.example.attendify.ui.theme.PrimaryColor
import androidx.compose.material3.Surface
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height

@Composable
fun StudentList(
    students: List<Student>,
    subjectName: String,
    markedBy: String,
    loading: Boolean,
    date: String,
    viewModel: TeacherDashboardViewModel,
) {
    Log.e("dateSelected", "$date studentlist")
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(top = 8.dp)
            .background(
                color = Color.White.copy(alpha = 0.5f),
                shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp)
            )
            .padding(16.dp)
    ) {
        // Simple Section Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp, start = 8.dp, end = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Student List",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = CharcoalBlue
            )
            
            Surface(
                color = PrimaryColor.copy(alpha = 0.1f),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text(
                    text = "${students.size} Total",
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    style = MaterialTheme.typography.labelSmall,
                    color = PrimaryColor,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        // Content
        when {
            loading -> {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center
                ) {
           // val itemWidthPx = screenWidthPx / 4 // Show more items or smaller items
           // val centerOffset = (screenWidthPx / 2) - (itemWidthPx / 2)
                    CircularProgressIndicator(
                        strokeWidth = 2.dp,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }

            students.isEmpty() -> {
                Text(
                    text = "No students found.",
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    textAlign = TextAlign.Center,
                    fontWeight = FontWeight.SemiBold
                )
            }

            else -> {
                LazyColumn {
                    itemsIndexed(students.sortedBy { it.rollNumber }) { index, student ->
                        StudentListItems(
                            index = index,
                            student = student,
                            onAttendanceMarked = { status ->
                                if (status == -1) {
                                    viewModel.removeAttendance(
                                        studentEmail = student.email,
                                        branch = student.branch,
                                        semester = student.semester,
                                        subjectName = subjectName,
                                        date = date
                                    )
                                } else {
                                    viewModel.markAttendance(
                                        studentEmail = student.email,
                                        branch = student.branch,
                                        semester = student.semester,
                                        status = status,
                                        subjectName = subjectName,
                                        markedBy = markedBy,
                                        date = date
                                    )
                                }
                            },
                            subjectName = subjectName,
                            viewModel = viewModel,
                            selectedDate = date
                        )
                    }
                }
            }
        }
    }
}
