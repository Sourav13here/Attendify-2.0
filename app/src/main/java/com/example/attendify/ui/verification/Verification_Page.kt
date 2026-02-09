package com.example.attendify.ui.verification

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.School
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.ButtonDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.zIndex
import androidx.navigation.NavController
import com.example.attendify.common.composable.AppScaffold
import com.example.attendify.common.composable.CustomButton
import com.example.attendify.data.model.Student
import com.example.attendify.data.model.Teacher
import com.example.attendify.navigation.NavRoutes
import com.example.attendify.ui.theme.BackgroundColor
import com.example.attendify.ui.theme.ErrorColor
import com.example.attendify.ui.theme.GrayLight
import com.example.attendify.ui.theme.PrimaryColor
import com.example.attendify.ui.theme.PrimaryVariant
import com.example.attendify.ui.theme.SecondaryColor
import com.example.attendify.ui.theme.SurfaceColor
import com.example.attendify.ui.theme.TextPrimary
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlin.math.roundToInt

@OptIn(ExperimentalCoroutinesApi::class)
@Composable
fun Verification_Page(navController: NavController, viewModel: VerificationViewModel) {
    val students by viewModel.unverifiedStudents.collectAsState()
    val teachers by viewModel.unverifiedTeachers.collectAsState()
    var selectedTab by remember { mutableStateOf(0) } // 0 for students, 1 for teachers
    var selectedBranch by remember { mutableStateOf("Select Branch") }
    var selectedSemester by remember { mutableStateOf("Select Semester") }
    var showOverlay by remember { mutableStateOf(false) }
    var overlayBranch by remember { mutableStateOf("") }
    val isLoading by viewModel.isLoading.collectAsState()

    val branches = listOf("CSE", "ETE", "ME", "CE")
    val semesters = listOf("1st", "2nd", "3rd", "4th", "5th", "6th", "7th", "8th")

    LaunchedEffect(selectedTab, selectedBranch, selectedSemester) {
        if (selectedBranch != "Select Branch" && (selectedTab == 1 || selectedSemester != "Select Semester")) {
            if (selectedTab == 0) {
                viewModel.fetchUnverifiedUsers("student", selectedBranch, selectedSemester)
            } else {
                viewModel.fetchUnverifiedUsers("teacher", selectedBranch)
            }
        }
    }

    LaunchedEffect(Unit) {
        viewModel.computeUnverifiedCounts()
    }

    LaunchedEffect(students, teachers) {
        println("Students: ${students.size} Teachers: ${teachers.size}")
    }

    // Updated for the new 300dp wide switcher (300 - 4 - 4 = 292 / 2 = 146)
    val tabWidthPx = with(LocalDensity.current) { 146.dp.toPx() }

    // Animate the sliding box offset
    val animatedOffsetPx by animateFloatAsState(
        targetValue = if (selectedTab == 0) 0f else tabWidthPx,
        animationSpec = tween(
            durationMillis = 300,
            easing = FastOutSlowInEasing
        )
    )

    fun onTabSelected(index: Int) {
        selectedTab = index
    }

    AppScaffold(
        title = "Verification List",
        navController = navController,
        showLogo = false,
        contentDescriptionLogo = "App logo",
        showBackButton = true,
        contentDescriptionBackButton = "Back button",
        titleTextStyle = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold)
    ) { padding ->
    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .background(BackgroundColor)
                .blur(if (showOverlay) 16.dp else 0.dp)
                .padding(top = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            // Premium Tab Switcher
            Surface(
                modifier = Modifier
                    .width(300.dp)
                    .height(56.dp),
                shape = RoundedCornerShape(28.dp),
                color = SurfaceColor.copy(alpha = 0.4f),
                shadowElevation = 0.dp
            ) {
                Box(modifier = Modifier.padding(4.dp)) {
                    // Animated backgrounds for selected tab
                    Box(
                        modifier = Modifier
                            .offset { IntOffset(animatedOffsetPx.roundToInt(), 0) }
                            .width(146.dp)
                            .fillMaxHeight()
                            .clip(RoundedCornerShape(24.dp))
                            .background(PrimaryColor)
                    )

                    Row(modifier = Modifier.fillMaxSize()) {
                        listOf("Students", "Teachers").forEachIndexed { index, label ->
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                                    .clickable { onTabSelected(index) },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = label,
                                    color = if (selectedTab == index) Color.White else TextPrimary.copy(alpha = 0.6f),
                                    fontWeight = FontWeight.Bold,
                                    style = MaterialTheme.typography.titleMedium
                                )
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(16.dp))

            // Main Content Area
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                shape = RoundedCornerShape(32.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(20.dp)
                ) {
                    Spacer(modifier = Modifier.height(12.dp))
                    
                    // Dropdown area Row to allow clearing selection
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(modifier = Modifier.weight(1f)) {
                        DropdownSelector(
                            label = selectedBranch,
                            items = branches,
                            onItemSelected = { selectedBranch = it }
                        )
                    }
                    
                    if (selectedBranch != "Select Branch") {
                        Spacer(modifier = Modifier.width(8.dp))
                        IconButton(
                            onClick = { 
                                selectedBranch = "Select Branch"
                                selectedSemester = "Select Semester" 
                            },
                            modifier = Modifier
                                .size(48.dp)
                                .background(SecondaryColor.copy(alpha = 0.1f), RoundedCornerShape(12.dp))
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Clear Selection",
                                tint = SecondaryColor
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Spacer(modifier = Modifier.height(8.dp))

                if (selectedTab == 0 && selectedBranch != "Select Branch") {
                    DropdownSelector(
                        label = selectedSemester,
                        items = semesters,
                        onItemSelected = { selectedSemester = it }
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Main content of the verification page
                when {
                    selectedBranch == "Select Branch" || (selectedTab == 0 && selectedSemester == "Select Semester") -> {
                        Column(modifier = Modifier.weight(1f)) {
                            UnverifiedSummary(
                                viewModel = viewModel,
                                selectedTab = selectedTab,
                                onBranchClick = { branch ->
                                    overlayBranch = branch
                                    showOverlay = true
                                    // Fetch for this branch (all semesters if student)
                                    viewModel.fetchUnverifiedUsers(
                                        accountType = if (selectedTab == 0) "student" else "teacher",
                                        branch = branch,
                                        semester = "" // fetch all unverified for this branch
                                    )
                                },
                                modifier = Modifier.fillMaxWidth()
                            )
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                    (selectedTab == 0 && students.isEmpty()) || (selectedTab == 1 && teachers.isEmpty()) -> {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "No unverified users found here.",
                                style = MaterialTheme.typography.bodyLarge,
                                color = TextPrimary.copy(alpha = 0.6f)
                            )
                        }
                    }
                    isLoading -> {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(color = PrimaryColor, strokeWidth = 3.dp)
                        }
                    }
                    else -> {
                        val list = if (selectedTab == 0) students else teachers
                        Column(modifier = Modifier.weight(1f)) {
                            if (list.isNotEmpty()) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.End
                                ) {
                                    TextButton(
                                        onClick = { viewModel.approveAllUsers(if (selectedTab == 0) "student" else "teacher") },
                                        colors = ButtonDefaults.textButtonColors(contentColor = Color(0xFF4CAF50))
                                    ) {
                                        Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(20.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("Approve All", fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                            
                            LazyColumn(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 6.dp)
                            ) {
                                items(list) { user ->
                                    when (user) {
                                        is Student -> {
                                            UserVerificationItem(
                                                name = user.name,
                                                email = user.email,
                                                rollNumber = user.rollNumber,
                                                semester = user.semester,
                                                onApprove = {
                                                    viewModel.approveUser(user.uid, "student")
                                                },
                                                onReject = {
                                                    viewModel.rejectUser(user.uid, "student")
                                                }
                                            )
                                        }
                                        is Teacher -> {
                                            UserVerificationItem(
                                                name = user.name,
                                                email = user.email,
                                                rollNumber = null,
                                                onApprove = {
                                                    viewModel.approveUser(user.uid, "teacher")
                                                },
                                                onReject = {
                                                    viewModel.rejectUser(user.uid, "teacher")
                                                }
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Placed inside the section at the bottom as requested
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CustomButton(
                        text = "Go to Dashboard",
                        modifier = Modifier.fillMaxWidth(0.9f),
                        action = { navController.navigate(NavRoutes.TeacherDashboard.route) }
                    )
                }
            } // Close inner Column (218)
        } // Close inner Card (209)
    } // Close outer Column (156)
} // Close Box (155)
} // Close AppScaffold (146) lambda

        // The Blurred Overlay Screen
        if (showOverlay) {
            val studentsOverlay by viewModel.unverifiedStudents.collectAsState()
            val teachersOverlay by viewModel.unverifiedTeachers.collectAsState()

            Dialog(
                onDismissRequest = { showOverlay = false },
                properties = DialogProperties(usePlatformDefaultWidth = false)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.5f))
                        .clickable { showOverlay = false },
                    contentAlignment = Alignment.Center
                ) {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth(0.92f)
                            .fillMaxHeight(0.85f)
                            .clickable(enabled = false) { } // Prevent clicks through to background
                            .graphicsLayer(clip = true),
                        shape = RoundedCornerShape(28.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(24.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = "Pending Approvals",
                                        style = MaterialTheme.typography.headlineSmall,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = TextPrimary
                                    )
                                    Text(
                                        text = "$overlayBranch - ${if (selectedTab == 0) "Students" else "Teachers"}",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = SecondaryColor
                                    )
                                }
                                IconButton(
                                    onClick = { showOverlay = false },
                                    modifier = Modifier.background(SecondaryColor.copy(alpha = 0.1f), CircleShape)
                                ) {
                                    Icon(Icons.Default.Close, contentDescription = "Close", tint = SecondaryColor)
                                }
                            }

                            Spacer(modifier = Modifier.height(20.dp))

                            if (isLoading) {
                                Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                                    CircularProgressIndicator(color = PrimaryColor)
                                }
                            } else {
                                val usersOverlay = if (selectedTab == 0) studentsOverlay else teachersOverlay
                                if (usersOverlay.isEmpty()) {
                                    Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                                        Text("No pending requests found.")
                                    }
                                } else {
                                    Row(
                                        modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                                        horizontalArrangement = Arrangement.End
                                    ) {
                                        TextButton(
                                            onClick = { viewModel.approveAllUsers(if (selectedTab == 0) "student" else "teacher") },
                                            colors = ButtonDefaults.textButtonColors(contentColor = Color(0xFF4CAF50))
                                        ) {
                                            Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(20.dp))
                                            Spacer(Modifier.width(4.dp))
                                            Text("Approve All", fontWeight = FontWeight.Bold)
                                        }
                                    }
                                    LazyColumn(
                                        modifier = Modifier.weight(1f),
                                        verticalArrangement = Arrangement.spacedBy(12.dp),
                                        contentPadding = PaddingValues(bottom = 16.dp)
                                    ) {
                                        items(usersOverlay) { user ->
                                            when (user) {
                                                is Student -> {
                                                    UserVerificationItem(
                                                        name = user.name,
                                                        email = user.email,
                                                        rollNumber = user.rollNumber,
                                                        semester = user.semester,
                                                        onApprove = {
                                                            viewModel.approveUser(user.uid, "student")
                                                        },
                                                        onReject = {
                                                            viewModel.rejectUser(user.uid, "student")
                                                        }
                                                    )
                                                }
                                                is Teacher -> {
                                                    UserVerificationItem(
                                                        name = user.name,
                                                        email = user.email,
                                                        rollNumber = null,
                                                        onApprove = {
                                                            viewModel.approveUser(user.uid, "teacher")
                                                        },
                                                        onReject = {
                                                            viewModel.rejectUser(user.uid, "teacher")
                                                        }
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
}


@Composable
fun DropdownSelector(
    label: String, items: List<String>, onItemSelected: (String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    Box(modifier = Modifier
        .fillMaxWidth()
        .clip(RoundedCornerShape(16.dp))
        .background(BackgroundColor)
        .border(1.dp, GrayLight, RoundedCornerShape(16.dp))
        .clickable { expanded = true }
        .padding(horizontal = 16.dp, vertical = 14.dp)) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth()
        ) {
            val isPrompt = label.startsWith("Select")
            Text(
                text = label, 
                modifier = Modifier.weight(1f), 
                maxLines = 1,
                color = if (isPrompt) TextPrimary.copy(alpha = 0.5f) else TextPrimary,
                fontWeight = if (isPrompt) FontWeight.Normal else FontWeight.Medium
            )
            Icon(
                imageVector = if (expanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                contentDescription = null,
                tint = PrimaryColor
            )
        }

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            modifier = Modifier
                .fillMaxWidth(0.8f)
                .background(Color.White)
                .heightIn(max = 240.dp)
        ) {
            items.forEach { item ->
                DropdownMenuItem(
                    text = { 
                        Text(
                            item, 
                            style = MaterialTheme.typography.bodyLarge,
                            color = TextPrimary
                        ) 
                    }, 
                    onClick = {
                        onItemSelected(item)
                        expanded = false
                    }
                )
            }
        }
    }
}

@Composable
fun UserVerificationItem(
    name: String,
    email: String,
    rollNumber: String? = null,
    semester: String? = null,
    onApprove: () -> Unit,
    onReject: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, PrimaryColor.copy(alpha = 0.15f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // User Info Stacking Vertically
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = TextPrimary
                )

                if (rollNumber != null) {
                    Text(
                        text = "Roll No: $rollNumber",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextPrimary.copy(alpha = 0.7f),
                        fontWeight = FontWeight.Medium
                    )
                }

                if (semester != null) {
                    Surface(
                        color = PrimaryVariant.copy(alpha = 0.1f),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = "$semester Semester",
                            style = MaterialTheme.typography.labelMedium,
                            color = PrimaryVariant,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }

                Text(
                    text = email,
                    style = MaterialTheme.typography.bodySmall,
                    color = SecondaryColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            // Action Buttons
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                IconButtonWithLabel(
                    icon = Icons.Default.Check,
                    label = "Approve",
                    color = Color(0xFF4CAF50),
                    onClick = onApprove
                )
                IconButtonWithLabel(
                    icon = Icons.Default.Close,
                    label = "Reject",
                    color = ErrorColor,
                    onClick = onReject
                )
            }
        }
    }
}

@Composable
private fun IconButtonWithLabel(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    color: Color,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(CircleShape)
                .background(color.copy(alpha = 0.1f))
                .clickable { onClick() }
                .border(1.dp, color.copy(alpha = 0.3f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = color,
                modifier = Modifier.size(20.dp)
            )
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = color,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
fun SpecialMessage(
    message: String, modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .padding(16.dp) // Add padding around the Box
            .fillMaxWidth(0.8f) // Adjust width
            .wrapContentSize(Alignment.Center) // Center the content in the Box
    ) {
        // Ellipse container with spiky border
        Box(
            modifier = Modifier
                .background(
                    Color(0xFFF5F5F5), shape = RoundedCornerShape(50) // Elliptical background
                )
                .border(2.dp, Color.Black, shape = RoundedCornerShape(50)) // Apply spiky border
                .padding(20.dp) // Padding inside the box
        ) {
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = Color(0xFF333333),
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}