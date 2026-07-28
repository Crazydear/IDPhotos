package icu.hearme.idphoto.page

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import icu.hearme.idphoto.engine.BookletEngine
import icu.hearme.idphoto.enums.BookletPrintMode

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookletSettingScreen(
    totalPageCount: Int, pdfBitmaps: List<Bitmap>, engine: BookletEngine, onBack: () -> Unit,
    onStartPrint: (IntRange, BookletPrintMode, Boolean, Float, Int, Boolean) -> Unit,
    onShare: (IntRange, BookletPrintMode, Boolean, Float, Int, Boolean) -> Unit
) {
    var startInput by remember { mutableStateOf("1") }
    var endInput by remember { mutableStateOf(totalPageCount.toString()) }
    var gutterSizeInput by remember { mutableStateOf("0") }
    var printMode by remember { mutableStateOf(BookletPrintMode.ALL) }
    var reFormat by remember { mutableStateOf(false) }
    var isRightBinding by remember { mutableStateOf(false) }
    var sheetsPerInput by remember { mutableStateOf("0") }
    val start = (startInput.toIntOrNull() ?: 1).coerceIn(1, totalPageCount)
    val end = (endInput.toIntOrNull() ?: totalPageCount).coerceIn(start, totalPageCount)
    val gutterSize = (gutterSizeInput.toFloatOrNull() ?: 0f).coerceIn(0f,35f)
    val sheetPer = (sheetsPerInput.toIntOrNull() ?: 0).coerceIn(0,totalPageCount)
    val selectedList = (start - 1)..<end
    val virtualCount = selectedList.count()
    val remainder = virtualCount % 4
    val bookletPageCount = if (remainder == 0) virtualCount else virtualCount + (4 - remainder)

    val previewSheets = remember(start, end, printMode, sheetPer, isRightBinding) {
        engine.generatePreviewSheets(selectedList.toList(), bookletPageCount, printMode, sheetPer, isRightBinding)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("页面排布") },
                navigationIcon = { TextButton(onClick = onBack) { Text("返回") } }
            )
        }
    ) { pad ->
        Column(
            modifier = Modifier.fillMaxSize().padding(pad).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                val kebOpt = KeyboardOptions(keyboardType = KeyboardType.Number)
                OutlinedTextField(value = startInput, onValueChange = { startInput = it }, label = { Text("起始页") }, keyboardOptions = kebOpt, modifier = Modifier.weight(1f))
                OutlinedTextField(value = endInput, onValueChange = { endInput = it }, label = { Text("结束页") }, keyboardOptions = kebOpt, modifier = Modifier.weight(1f))
                OutlinedTextField(value = gutterSizeInput, onValueChange = { gutterSizeInput = it }, label = { Text("书沟大小(mm)") }, keyboardOptions = kebOpt, modifier = Modifier.weight(1f))
                OutlinedTextField(value = sheetsPerInput, onValueChange = { sheetsPerInput = it }, label = { Text("分册") }, keyboardOptions = kebOpt, modifier = Modifier.weight(1f))
            }

            Text("打印面:", style = MaterialTheme.typography.titleSmall)
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                BookletPrintMode.entries.forEach { mode ->
                    FilterChip(selected = printMode == mode, onClick = { printMode = mode }, label = { Text(mode.label.take(2)) }, modifier = Modifier.weight(1f))
                }
                FilterChip(selected = reFormat, onClick = { reFormat = !reFormat }, label = { Text("二次拼版")})
                FilterChip(selected = isRightBinding, onClick = { isRightBinding = !isRightBinding }, label = { Text("右侧装订")})
            }

            Text("页面预览:", style = MaterialTheme.typography.titleSmall)
            LazyRow(modifier = Modifier.weight(1f).fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                itemsIndexed(previewSheets) { index, sheet ->
                    Card(modifier = Modifier.width(280.dp).fillMaxHeight(), elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)) {
                        Column(modifier = Modifier.padding(8.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("张数: ${index + 1}", style = MaterialTheme.typography.labelMedium)
                                Text(if (sheet.isFront) "正面 ➔" else "反面 ➔", color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.labelMedium)
                            }
                            Row(modifier = Modifier.weight(1f).fillMaxWidth().background(Color.White).border(0.5.dp, Color.Gray).padding(2.dp)) {
                                Box(modifier = Modifier.weight(1f).fillMaxHeight(), contentAlignment = Alignment.Center) {
                                    if (sheet.leftIdx != null) Image(bitmap = pdfBitmaps[sheet.leftIdx].asImageBitmap(), contentDescription = null, contentScale = ContentScale.Fit) else Text(sheet.leftLabel, color = Color.LightGray)
                                }
                                Box(modifier = Modifier.fillMaxHeight().width(0.5.dp).background(Color.Gray))
                                Box(modifier = Modifier.weight(1f).fillMaxHeight(), contentAlignment = Alignment.Center) {
                                    if (sheet.rightIdx != null) Image(bitmap = pdfBitmaps[sheet.rightIdx].asImageBitmap(), contentDescription = null, contentScale = ContentScale.Fit) else Text(sheet.rightLabel, color = Color.LightGray)
                                }
                            }
                        }
                    }
                }
            }

            if (remainder != 0) {
                Row(modifier = Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.errorContainer, MaterialTheme.shapes.small).padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Info, contentDescription = null, tint = MaterialTheme.colorScheme.onErrorContainer, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("选定 $virtualCount 页，自动补足 ${4 - remainder} 页空白，以保证完美对折。", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onErrorContainer)
                }
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                Button(
                    onClick = { onShare(start..end, printMode, reFormat, gutterSize, sheetPer, isRightBinding) },
                    modifier = Modifier.weight(1f)
                ) { Text("分享") }

                Button(
                    onClick = { onStartPrint(start..end, printMode, reFormat, gutterSize, sheetPer, isRightBinding) },
                    modifier = Modifier.weight(1f)
                ) { Text("打印") }
            }
        }
    }
}