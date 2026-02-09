package com.example.attendify.ui.teacher.components

import android.annotation.SuppressLint
import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Numbers
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.attendify.data.model.Student
import com.example.attendify.ui.teacher.TeacherDashboardViewModel
import com.example.attendify.ui.theme.*
import com.example.attendify.ui.theme.PrimaryColor
import androidx.compose.foundation.BorderStroke
import org.intellij.lang.annotations.JdkConstants.HorizontalAlignment
import java.text.SimpleDateFormat
import java.util.*

@SuppressLint("UnusedBoxWithConstraintsScope")
@Composable
fun StudentListItems(
    index: Int,
    student: Student,
    subjectName: String,
    onAttendanceMarked: (status: Int) -> Unit,
    viewModel: TeacherDashboardViewModel,
    selectedDate: String
) {
    var showFullNameDialog by remember { mutableStateOf(false) }
    var showFullRollDialog by remember { mutableStateOf(false) }
    var showDetailsDialog by remember { mutableStateOf(false) }

    var isPresent by remember { mutableIntStateOf(-1) }
    var showConfirmDialog by remember { mutableStateOf(false) }
    var pendingStatus by remember { mutableIntStateOf(-1) }

    val attendanceStatus by viewModel.attendanceStatusByEmail.collectAsState()
    val studentPercentages by viewModel.studentAttendanceInfo.collectAsState()

    val status = attendanceStatus[student.email]
    val percent = studentPercentages[student.email] ?: 0

    val context = LocalContext.current

    LaunchedEffect(status) {
        isPresent = status ?: -1
    }

    LaunchedEffect(studentPercentages) {
        viewModel.loadAttendancePercentages(
            subjectName = subjectName,
            branch = student.branch,
            semester = student.semester
        )
    }

    fun handleAttendanceChange(
        newStatus: Int,
        selectedDate: String,
        onAttendanceMarked: (Int) -> Unit,
        onShowConfirm: () -> Unit,
        setPendingStatus: (Int) -> Unit,
        setIsPresent: (Int) -> Unit
    ) {
        if (isPastDate(selectedDate)) {
            setPendingStatus(newStatus)
            onShowConfirm()
        } else {
            setIsPresent(newStatus)
            onAttendanceMarked(newStatus)
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
        val boxSize = maxWidth * 0.12f

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 6.dp),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            border = if (isPresent != -1) BorderStroke(
                1.dp,
                if (isPresent == 1) DarkGreen.copy(alpha = 0.3f) else DarkRed.copy(alpha = 0.3f)
            ) else null
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Student Info
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clickable { showDetailsDialog = true }
                ) {
                    Text(
                        text = student.rollNumber,
                        style = MaterialTheme.typography.labelMedium,
                        color = PrimaryColor,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = student.name.uppercase(),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = CharcoalBlue,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                // Attendance Controls
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Present Button
                    AttendanceToggle(
                        isSelected = isPresent == 1,
                        activeColor = DarkGreen,
                        icon = Icons.Filled.Check,
                        label = "P",
                        onClick = {
                            val newStatus = if (isPresent == 1) -1 else 1
                            handleAttendanceChange(
                                newStatus,
                                selectedDate,
                                onAttendanceMarked,
                                { showConfirmDialog = true },
                                { pendingStatus = it },
                                { isPresent = it }
                            )
                        }
                    )

                    // Absent Button
                    AttendanceToggle(
                        isSelected = isPresent == 0,
                        activeColor = DarkRed,
                        icon = Icons.Filled.Close,
                        label = "A",
                        onClick = {
                            val newStatus = if (isPresent == 0) -1 else 0
                            handleAttendanceChange(
                                newStatus,
                                selectedDate,
                                onAttendanceMarked,
                                { showConfirmDialog = true },
                                { pendingStatus = it },
                                { isPresent = it }
                            )
                        }
                    )
                }
            }
        }
    }

    // Full Name Dialog
    if (showFullNameDialog) {
        AlertDialog(
            onDismissRequest = { showFullNameDialog = false },
            title = { Text("Full Name:") },
            text = { Text(student.name) },
            confirmButton = {
                Button(onClick = { showFullNameDialog = false }) { Text("OK") }
            }
        )
    }

    // Full Roll Dialog
    if (showFullRollDialog) {
        AlertDialog(
            onDismissRequest = { showFullRollDialog = false },
            title = { Text("Roll Number:") },
            text = { Text(student.rollNumber) },
            confirmButton = {
                Button(onClick = { showFullRollDialog = false }) { Text("OK") }
            }
        )
    }

    // Name and Roll no dialogBox

    if (showDetailsDialog) {
        AlertDialog(
            onDismissRequest = { showDetailsDialog = false },
            title = {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(
                        imageVector = Icons.Default.Person,
                        contentDescription = null,
                        tint = CharcoalBlue,
                        modifier = Modifier
                            .size(32.dp)
                            .padding(end = 8.dp)
                    )
                    Text(
                        text = "Student Details",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            },
            text = {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.3f)
                    ),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        // Full Name Row
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(
                                imageVector = Icons.Default.Badge,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier
                                    .size(12.dp).padding(end =2.dp)
                                    .offset(y =(-12).dp)
                            )
                            Column {
                                Text(
                                    text = "Full Name",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontWeight = FontWeight.Medium
                                )
                                Text(
                                    text = student.name,
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }

                        Divider(
                            color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f),
                            thickness = 1.dp
                        )

                        // Roll Number Row
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(
                                imageVector = Icons.Default.Numbers,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier
                                    .size(14.dp)
                                    .offset(y =(-12).dp)
                            )
                            Column {
                                Text(
                                    text = "Roll Number",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontWeight = FontWeight.Medium
                                )
                                Text(
                                    text = student.rollNumber,
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = { showDetailsDialog = false },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary
                    ),
                    shape = RoundedCornerShape(12.dp),
                    elevation = ButtonDefaults.buttonElevation(
                        defaultElevation = 3.dp,
                        pressedElevation = 6.dp
                    )
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Check,
                            contentDescription = null,
                            modifier = Modifier
                                .size(32.dp)
                                .padding(end = 8.dp)
                        )
                        Text(
                            text = "Got it!",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                        )
                    }
                }
            },
            containerColor = CardColour,
            shape = RoundedCornerShape(20.dp),
            modifier = Modifier.padding(16.dp)
        )
    }
    if (showConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showConfirmDialog = false },
            title = { Text("Edit Past Attendance") },
            text = { Text("You are editing attendance for a previous date. Do you want to proceed?") },
            confirmButton = {
                Button(onClick = {
                    isPresent = pendingStatus
                    onAttendanceMarked(pendingStatus)
                    showConfirmDialog = false
                }) {
                    Text("Yes")
                }
            },
            dismissButton = {
                Button(onClick = {
                    showConfirmDialog = false
                    pendingStatus = -1
                }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
fun AttendanceToggle(
    isSelected: Boolean,
    activeColor: Color,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        modifier = Modifier.size(48.dp),
        shape = RoundedCornerShape(12.dp),
        color = if (isSelected) activeColor else activeColor.copy(alpha = 0.1f),
        border = if (!isSelected) BorderStroke(1.dp, activeColor.copy(alpha = 0.2f)) else null
    ) {
        Box(contentAlignment = Alignment.Center) {
            if (isSelected) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = Color.White,
                    modifier = Modifier.size(24.dp)
                )
            } else {
                Text(
                    text = label,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = activeColor
                )
            }
        }
    }
}




fun isPastDate(selectedDate: String): Boolean {
    return try {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()) // Fix format here
        val selected = sdf.parse(selectedDate)

        val today = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.time

        selected?.before(today) == true
    } catch (e: Exception) {
        Log.e("isPastDate", "Parse error: ${e.message}")
        false
    }
}
