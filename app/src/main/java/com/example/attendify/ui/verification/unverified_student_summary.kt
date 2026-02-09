package com.example.attendify.ui.verification

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.text.font.FontStyle
import com.example.attendify.data.model.UnverifiedCount
import com.example.attendify.ui.theme.BackgroundColor
import com.example.attendify.ui.theme.DarkGreen
import com.example.attendify.ui.theme.PrimaryColor
import com.example.attendify.ui.theme.SecondaryColor
import com.example.attendify.ui.theme.SurfaceColor
import com.example.attendify.ui.theme.TextPrimary
import com.example.attendify.ui.verification.VerificationViewModel
import com.example.attendify.utils.Constants
import kotlinx.coroutines.ExperimentalCoroutinesApi

/*TODO : Change counter for teacher screen and student screen */

@OptIn(ExperimentalCoroutinesApi::class)
@Composable
internal fun UnverifiedSummary(
    viewModel: VerificationViewModel,
    selectedTab: Int,
    onBranchClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val studentCounts by viewModel.studentUnverifiedCounts.collectAsState()
    val teacherCounts by viewModel.teacherUnverifiedCounts.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()

    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.fillMaxWidth().heightIn(max = 400.dp),
        userScrollEnabled = false
    ) {
        items(Constants.BRANCHES) { branch ->
            val branchCount = when (selectedTab) {
                0 -> studentCounts.filter { it.branch == branch }.sumOf { it.count }
                else -> teacherCounts.find { it.branch == branch }?.count ?: 0
            }

            BranchTile(
                branch = branch,
                count = branchCount,
                isLoading = isLoading,
                isStudent = selectedTab == 0,
                onClick = { onBranchClick(branch) }
            )
        }
    }
}

@Composable
private fun BranchTile(
    branch: String,
    count: Int,
    isLoading: Boolean = false,
    isStudent: Boolean,
    onClick: () -> Unit
) {
    val hasUnverified = count > 0

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(85.dp)
            .clickable(enabled = hasUnverified) { onClick() },
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (hasUnverified) Color.White else Color(0xFFE8F5E9)
        ),
        shape = RoundedCornerShape(16.dp),
        border = androidx.compose.foundation.BorderStroke(
            1.dp, 
            if (hasUnverified) PrimaryColor.copy(alpha = 0.2f) else DarkGreen.copy(alpha = 0.3f)
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = branch,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                    
                    if (!isLoading) {
                        Text(
                            text = if (hasUnverified) "Pending" else "All Verified",
                            style = MaterialTheme.typography.labelMedium,
                            color = if (hasUnverified) PrimaryColor else DarkGreen,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                if (isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        strokeWidth = 2.dp,
                        color = SecondaryColor
                    )
                } else if (hasUnverified) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(32.dp)
                            .background(PrimaryColor.copy(alpha = 0.1f), CircleShape)
                    ) {
                        Text(
                            text = count.toString(),
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontWeight = FontWeight.ExtraBold,
                                color = PrimaryColor
                            )
                        )
                    }
                } else {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = "Verified",
                        tint = DarkGreen,
                        modifier = Modifier.size(28.dp)
                    )
                }
            }
        }
    }
}