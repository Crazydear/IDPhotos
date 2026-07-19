package icu.hearme.idphoto.page

import android.graphics.Bitmap
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PdfPreviewScreen(pdfBitmaps: List<Bitmap>, onConfirmNext: () -> Unit, onDirectPrint: () -> Unit) {
    Scaffold(topBar = { TopAppBar(title = { Text("文档预览") }) }) { pad ->
        Column(modifier = Modifier.fillMaxSize().padding(pad).padding(16.dp)) {
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                modifier = Modifier.weight(1f),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                itemsIndexed(pdfBitmaps) { idx, bmp ->
                    Card {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Image(bitmap = bmp.asImageBitmap(), contentDescription = null, modifier = Modifier.fillMaxWidth().height(160.dp), contentScale = ContentScale.Fit)
                            Text("第 ${idx + 1} 页", style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(6.dp))
                        }
                    }
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {

                OutlinedButton(onClick = onDirectPrint, modifier = Modifier.weight(1f)) {
                    Text("直接打印")
                }


                Button(onClick = onConfirmNext, modifier = Modifier.weight(1f)) {
                    Text("小册子排版")
                }
            }
            //Button(onClick = onConfirmNext, modifier = Modifier.fillMaxWidth().padding(top = 16.dp)) { Text("小册子排版") }
        }
    }
}