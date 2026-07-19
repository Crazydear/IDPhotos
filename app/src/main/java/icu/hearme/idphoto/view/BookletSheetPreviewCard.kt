package icu.hearme.idphoto.view

import android.graphics.Bitmap
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp

@Composable
fun BookletSheetPreviewCard(
    sheetNumber: Int,
    isFront: Boolean,
    leftBitmap: Bitmap?,
    rightBitmap: Bitmap?,
    leftLabel: String,
    rightLabel: String
) {
    Card(
        modifier = Modifier
            .width(300.dp) // 模拟 A4 横向比例的卡片
            .fillMaxHeight()
            .padding(vertical = 4.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(modifier = Modifier.fillMaxSize().padding(8.dp)) {
            // 卡片顶部标头
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(text = "第 ${sheetNumber} 张纸", style = MaterialTheme.typography.labelLarge)
                SuggestionChip(
                    onClick = {},
                    label = { Text(if (isFront) "正面" else "反面") }
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // 模拟 A4 纸面左右对拼
            Row(
                modifier = Modifier.weight(1f).fillMaxWidth().background(Color.White) // 打印纸背景设为纯白
                    .border(1.dp, Color.LightGray)
            ) {
                // 左半边
                Box(modifier = Modifier.weight(1f).fillMaxHeight(), contentAlignment = Alignment.Center) {
                    if (leftBitmap != null) {
                        Image(bitmap = leftBitmap.asImageBitmap(), contentDescription = null, contentScale = ContentScale.Fit)
                    } else {
                        Text(text = leftLabel, style = MaterialTheme.typography.bodySmall, color = Color.Gray) // 比如显示 "空白页"
                    }
                }

                // 中缝折线（虚拟虚线）
                Box(modifier = Modifier.fillMaxHeight().width(1.dp).background(Color.LightGray))

                // 右半边
                Box(modifier = Modifier.weight(1f).fillMaxHeight(), contentAlignment = Alignment.Center) {
                    if (rightBitmap != null) {
                        Image(bitmap = rightBitmap.asImageBitmap(), contentDescription = null, contentScale = ContentScale.Fit)
                    } else {
                        Text(text = rightLabel, style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                    }
                }
            }

            // 底部显示拼版逻辑页码
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                horizontalArrangement = Arrangement.SpaceAround
            ) {
                Text("左栏: $leftLabel", style = MaterialTheme.typography.bodySmall)
                Text("右栏: $rightLabel", style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}