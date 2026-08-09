package com.weeklyquest.app.ui.home

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import com.weeklyquest.app.ui.theme.BgPanel
import com.weeklyquest.app.ui.theme.ErrorRed
import com.weeklyquest.app.ui.theme.TextPrimary
import com.weeklyquest.app.ui.theme.TextSecondary

/**
 * 重置经验二次确认（需求 R6 重置按钮的验收：必须有确认步骤）。
 * 只清本周经验，金币与历史记录不动。
 */
@Composable
fun ResetConfirmDialog(
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = BgPanel,
        title = {
            Text(
                text = "重置本周经验？",
                style = MaterialTheme.typography.headlineSmall,
                color = TextPrimary
            )
        },
        text = {
            Text(
                text = "本周经验将清零并重新累计。\n历史周记录不受影响。",
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary
            )
        },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text("确认重置", color = ErrorRed)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("再想想", color = TextSecondary)
            }
        }
    )
}
