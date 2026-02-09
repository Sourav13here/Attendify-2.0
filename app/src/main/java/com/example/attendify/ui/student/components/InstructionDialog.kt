package com.example.attendify.ui.student.components

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Help
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.attendify.ui.theme.CharcoalBlue
import com.example.attendify.ui.theme.SecondaryColor

@Composable
fun InstructionsDialog(onDismiss: () -> Unit) {
    val context = LocalContext.current

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .background(SecondaryColor.copy(alpha = 0.1f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Info,
                        contentDescription = null,
                        tint = SecondaryColor,
                        modifier = Modifier.size(32.dp)
                    )
                }
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    "Instruction",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = CharcoalBlue
                )
            }
        },
        text = {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 400.dp)
                    .padding(vertical = 8.dp)
            ) {
                item {
                    InstructionItem(
                        icon = Icons.Default.Description,
                        iconColor = Color(0xFF4CAF50),
                        title = "Attendance Analysis",
                        description = "Tap the 'Attendance Report' card at the bottom to view your full history and detailed percentage stats."
                    )
                }
                item {
                    InstructionItem(
                        icon = Icons.Default.TouchApp,
                        iconColor = Color(0xFF2196F3),
                        title = "Attendance Simulator",
                        description = "Predict future status by tapping on any date:\n• 1st Click: Mark as Present (Green Ring)\n• 2nd Click: Mark as Absent (Red Ring)\n• 3rd Click: Clear your prediction"
                    )
                }
                item {
                    InstructionItem(
                        icon = Icons.Default.Help,
                        iconColor = Color(0xFFE91E63),
                        title = "Need Support?",
                        description = "If any official attendance is wrong or support needed, then click the 'Need support?' button below."
                    )
                }
            }
        },
        confirmButton = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Button(
                    onClick = onDismiss,
                    modifier = Modifier.fillMaxWidth(0.9f).height(48.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = SecondaryColor,
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Text("Got it!", fontWeight = FontWeight.Bold)
                }
                
                TextButton(
                    onClick = {
                        val supportEmail = "attendify@gmail.com"
                        val customSubject = "Attendify Support Request"
                        val uriText = "mailto:$supportEmail?subject=${Uri.encode(customSubject)}"
                        val emailIntent = Intent(Intent.ACTION_SENDTO).apply { data = Uri.parse(uriText) }
                        try { context.startActivity(emailIntent) } catch (e: Exception) {
                            Toast.makeText(context, "No email app found!", Toast.LENGTH_SHORT).show()
                        }
                    }
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(Icons.Default.Help, contentDescription = null, modifier = Modifier.size(16.dp), tint = CharcoalBlue.copy(alpha = 0.6f))
                        Text("Need support?", style = MaterialTheme.typography.labelMedium, color = CharcoalBlue.copy(alpha = 0.6f))
                    }
                }
            }
        },
        shape = RoundedCornerShape(28.dp),
        containerColor = Color.White,
        properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false),
        modifier = Modifier
            .padding(16.dp)
            .fillMaxWidth(0.95f)
            .widthIn(max = 800.dp)
    )
}

@Composable
fun InstructionItem(
    icon: ImageVector,
    iconColor: Color,
    title: String,
    description: String
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = CharcoalBlue.copy(alpha = 0.02f),
        border = BorderStroke(1.dp, CharcoalBlue.copy(alpha = 0.05f))
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .background(iconColor.copy(alpha = 0.15f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconColor,
                    modifier = Modifier.size(22.dp)
                )
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = CharcoalBlue
                )
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodySmall,
                    color = CharcoalBlue.copy(alpha = 0.7f),
                    lineHeight = 16.sp
                )
            }
        }
    }
}
