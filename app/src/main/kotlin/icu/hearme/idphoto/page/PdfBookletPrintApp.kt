package icu.hearme.idphoto.page

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.pdf.PdfRenderer
import android.net.Uri
import android.os.ParcelFileDescriptor
import android.print.PrintAttributes
import android.print.PrintManager
import android.widget.Toast
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.FileProvider
import java.io.File
import androidx.core.graphics.createBitmap
import icu.hearme.idphoto.MainActivity
import icu.hearme.idphoto.adapter.PdfPrintAdapter
import icu.hearme.idphoto.engine.BookletEngine
import icu.hearme.idphoto.enums.BookletPrintMode
import icu.hearme.idphoto.utils.LengthUtil.mmToPixels

sealed class Screen {
    object Preview: Screen()
    object Setting: Screen()
}

@Composable
fun PdfBookletPrintApp(pdfUri: Uri) {
    val context = LocalContext.current
    val bookletEngine = remember { BookletEngine(context) }

    var isLoaded by remember { mutableStateOf(false) }
    var currentScreen by remember { mutableStateOf<Screen>(Screen.Preview) }

    var cachedPdfFile by remember { mutableStateOf<File?>(null) }
    val pdfBitmaps = remember { mutableStateListOf<Bitmap>() }

    LaunchedEffect(pdfUri) {
        isLoaded = false
        pdfBitmaps.clear()

        val tempFile = File(context.cacheDir, "temp_shared_input.pdf")
        try {
            context.contentResolver.openInputStream(pdfUri)?.use { input ->
                tempFile.outputStream().use { output -> input.copyTo(output) }
            }
            cachedPdfFile = tempFile

            val fd = ParcelFileDescriptor.open(tempFile, ParcelFileDescriptor.MODE_READ_ONLY)
            val renderer = PdfRenderer(fd)
            val MAX_PIXELS = 2048 * 2048

            for (i in 0 until renderer.pageCount) {
                val page = renderer.openPage(i)
                val originalWidth = page.width
                val originalHeight = page.height
                val totalPixels = originalWidth * originalHeight
                var targetWidth = originalWidth
                var targetHeight = originalHeight
                if (totalPixels > MAX_PIXELS) {
                    val scaleFactor = kotlin.math.sqrt(MAX_PIXELS.toDouble() / totalPixels.toDouble())
                    targetWidth = (originalWidth * scaleFactor).toInt()
                    targetHeight = (originalHeight * scaleFactor).toInt()
                }

                val bmp = createBitmap(targetWidth, targetHeight)
                page.render(bmp, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                pdfBitmaps.add(bmp)
                page.close()
            }
            renderer.close()
            fd.close()
            isLoaded = true
        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(context, "解析 PDF 失败: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }

    Surface(modifier = Modifier.fillMaxSize()) {
        if (!isLoaded) {
            Box(contentAlignment = Alignment.Center) { CircularProgressIndicator() }
        } else {
            when (currentScreen) {
                Screen.Preview -> PdfPreviewScreen(
                    pdfBitmaps = pdfBitmaps, { currentScreen = Screen.Setting }
                ) {
                    cachedPdfFile?.let { file ->
                        printOriginalPdf(context, file)
                    }
                }
                Screen.Setting -> BookletSettingScreen(
                    totalPageCount = pdfBitmaps.size,
                    pdfBitmaps = pdfBitmaps,
                    engine = bookletEngine,
                    onBack = { currentScreen = Screen.Preview },
                    onStartPrint = { range, mode, refomat, gutterSize, sheetPer, isRightBinding ->
                        cachedPdfFile?.let { file ->
                            executePrintTask(context, bookletEngine, file, range, mode, mmToPixels(gutterSize), sheetPer, isRightBinding, refomat)
                        }
                    },
                    onShare = { range, mode, refomat, gutterSize, sheetPer, isRightBinding ->
                        cachedPdfFile?.let { file ->
                            executePrintTask(context, bookletEngine, file, range, mode, mmToPixels(gutterSize),sheetPer, isRightBinding, refomat, true)
                        }
                    }
                )
            }
        }
    }
}

private fun executePrintTask(
    context: Context, engine: BookletEngine, inputFile: File, range: IntRange, mode: BookletPrintMode,
    gutterSize: Float = 0f, sheetPer: Int, isRightBinding: Boolean = false,
    reformat: Boolean = false, isShare: Boolean = false
) {
    val outputFile = File(context.cacheDir, "booklet_final_output.pdf")
    val convertedRange = (range.first - 1)..<range.last

    Thread {
        try {
            if (reformat){
                engine.createA3CutAndStackPdf(inputFile, outputFile, convertedRange, mode, gutterSize, sheetPer, isRightBinding)
            } else {
                engine.createBookletPdf(inputFile, outputFile, convertedRange, mode, gutterSize, sheetPer, isRightBinding)
            }
            if (context is MainActivity) {
                context.runOnUiThread {
                    if (isShare) {
                        sharePdfFile(context, outputFile)
                    } else {
                        engine.callSystemPrint(outputFile, mode)
                    }
                }
            }
        } catch (e: Exception) {
            if (context is MainActivity) {
                context.runOnUiThread { Toast.makeText(context, "排版失败: ${e.message}", Toast.LENGTH_LONG).show() }
            }
        }
    }.start()
}

private fun printOriginalPdf(context: Context, file: File) {
    val printManager = context.getSystemService(Context.PRINT_SERVICE) as PrintManager
    val attributes = PrintAttributes.Builder().build()
    printManager.print("Original_Document_${file.name}", PdfPrintAdapter(file), attributes)
}

private fun sharePdfFile(context: Context, pdfFile: File) {
    try {
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.provider", pdfFile)

        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "application/pdf"
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }

        context.startActivity(Intent.createChooser(intent, "分享小册子 PDF"))
    } catch (e: Exception) {
        Toast.makeText(context, "分享失败: ${e.message}", Toast.LENGTH_LONG).show()
    }
}