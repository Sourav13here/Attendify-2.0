package com.example.attendify.ui.teacher.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.attendify.ui.theme.*
import com.example.attendify.utils.Constants

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddSubjectPopup(
    onDismiss: () -> Unit,
    onSubmit: (String, String, String, String) -> Unit
) {
    var subjectName by remember { mutableStateOf("") }
    var subjectCode by remember { mutableStateOf("") }
    var selectedBranch by remember { mutableStateOf("") }
    var selectedSemester by remember { mutableStateOf("") }
    var expandedBranch by remember { mutableStateOf(false) }
    var expandedSemester by remember { mutableStateOf(false) }
    var showError by remember { mutableStateOf(false) }

    val scrollState = rememberScrollState()

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .padding(16.dp),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = BackgroundColor),
                elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
                border = BorderStroke(1.dp, GrayLight.copy(alpha = 0.5f))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp)
                        .verticalScroll(scrollState),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Header
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(
                            Icons.Default.LibraryAdd,
                            contentDescription = null,
                            tint = PrimaryColor,
                            modifier = Modifier.size(28.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = "Add New Subject",
                            style = MaterialTheme.typography.headlineSmall.copy(
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary
                            )
                        )
                    }

                    HorizontalDivider(color = GrayLight.copy(alpha = 0.3f), thickness = 1.dp)

                    if (showError) {
                        Text(
                            text = "Please fill all fields",
                            color = Color.Red,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(bottom = 4.dp)
                        )
                    }

                    // Input Fields
                    OutlinedTextField(
                        value = subjectName,
                        onValueChange = {
                            subjectName = it
                            if (it.isNotBlank()) showError = false
                        },
                        label = { Text("Subject Name") },
                        leadingIcon = { Icon(Icons.Default.Book, contentDescription = null, tint = PrimaryColor) },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        isError = showError && subjectName.isBlank(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = PrimaryColor,
                            unfocusedBorderColor = GrayLight,
                            errorBorderColor = Color.Red
                        )
                    )

                    OutlinedTextField(
                        value = subjectCode,
                        onValueChange = {
                            subjectCode = it
                            if (it.isNotBlank()) showError = false
                        },
                        label = { Text("Subject Code") },
                        leadingIcon = { Icon(Icons.Default.Code, contentDescription = null, tint = PrimaryColor) },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        isError = showError && subjectCode.isBlank(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = PrimaryColor,
                            unfocusedBorderColor = GrayLight,
                            errorBorderColor = Color.Red
                        )
                    )

                    // Branch Selection
                    ExposedDropdownMenuBox(
                        expanded = expandedBranch,
                        onExpandedChange = { expandedBranch = !expandedBranch },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        OutlinedTextField(
                            value = selectedBranch,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Branch") },
                            leadingIcon = { Icon(Icons.Default.School, contentDescription = null, tint = PrimaryColor) },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedBranch) },
                            modifier = Modifier.menuAnchor().fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            isError = showError && selectedBranch.isBlank(),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = PrimaryColor,
                                unfocusedBorderColor = GrayLight,
                                errorBorderColor = Color.Red
                            )
                        )
                        ExposedDropdownMenu(
                            expanded = expandedBranch,
                            onDismissRequest = { expandedBranch = false },
                            modifier = Modifier.background(BackgroundColor).heightIn(max = 240.dp)
                        ) {
                            Constants.BRANCHES.forEach { branch ->
                                DropdownMenuItem(
                                    text = { Text(branch, color = TextPrimary) },
                                    onClick = {
                                        selectedBranch = branch
                                        expandedBranch = false
                                        showError = false
                                    }
                                )
                            }
                        }
                    }

                    // Semester Selection
                    ExposedDropdownMenuBox(
                        expanded = expandedSemester,
                        onExpandedChange = { expandedSemester = !expandedSemester },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        OutlinedTextField(
                            value = selectedSemester,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Semester") },
                            leadingIcon = { Icon(Icons.Default.Timer, contentDescription = null, tint = PrimaryColor) },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedSemester) },
                            modifier = Modifier.menuAnchor().fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            isError = showError && selectedSemester.isBlank(),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = PrimaryColor,
                                unfocusedBorderColor = GrayLight,
                                errorBorderColor = Color.Red
                            )
                        )
                        ExposedDropdownMenu(
                            expanded = expandedSemester,
                            onDismissRequest = { expandedSemester = false },
                            modifier = Modifier.background(BackgroundColor).heightIn(max = 240.dp)
                        ) {
                            Constants.SEMESTERS.forEach { sem ->
                                DropdownMenuItem(
                                    text = { Text(sem, color = TextPrimary) },
                                    onClick = {
                                        selectedSemester = sem
                                        expandedSemester = false
                                        showError = false
                                    }
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // Buttons
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        OutlinedButton(
                            onClick = onDismiss,
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, PrimaryColor)
                        ) {
                            Text("Cancel", color = PrimaryColor, maxLines = 1)
                        }

                        Button(
                            onClick = {
                                if (subjectName.isNotBlank() && subjectCode.isNotBlank() && selectedBranch.isNotBlank() && selectedSemester.isNotBlank()) {
                                    onSubmit(subjectCode, subjectName, selectedBranch, selectedSemester)
                                    onDismiss()
                                } else {
                                    showError = true
                                }
                            },
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(containerColor = PrimaryColor),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("Add Subject", color = Color.White, maxLines = 1)
                        }
                    }
                }
        }
    }
}
