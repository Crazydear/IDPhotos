package icu.hearme.idphoto.utils

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.pdf.PdfRenderer
import android.net.Uri
import androidx.compose.ui.graphics.Color
import androidx.core.graphics.createBitmap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.collections.indices
import kotlin.io.use
import kotlin.ranges.step

// 试卷打印模块
fun createSinglePage(bitmap: Bitmap): Bitmap {
    // 创建一张足够大的画布，将图片居中显示
    val width = (bitmap.width)// * 1.5).toInt()
    val height = (bitmap.height)// * 1.5).toInt()

    val page = createBitmap(width, height)
    val canvas = Canvas(page)

    // 绘制背景
    canvas.drawColor(Color.White.value.toInt())

    // 计算居中位置
    val left = (width - bitmap.width) / 2
    val top = (height - bitmap.height) / 2

    // 绘制图片
    canvas.drawBitmap(bitmap, left.toFloat(), top.toFloat(), null)

    return page
}

suspend fun prepareImagesForPrinting(context: Context, uris: List<Uri>): List<Bitmap> = withContext(Dispatchers.IO) {
    val finalBitmaps = mutableListOf<Bitmap>()

    for (uri in uris) {
        try {
            context.contentResolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream)?.let { finalBitmaps.add(it) }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
    return@withContext finalBitmaps
}

suspend fun preparePdfForPrinting(context: Context, uri: Uri): List<Bitmap> = withContext(Dispatchers.IO) {
    val finalBitmaps = mutableListOf<Bitmap>()
    val mimeType = context.contentResolver.getType(uri)
    if (mimeType == "application/pdf" || uri.toString().endsWith(".pdf")) {
        try {
            context.contentResolver.openFileDescriptor(uri, "r")?.use { fileDescriptor ->
                val renderer = PdfRenderer(fileDescriptor)
                for (pageIndex in 0 until renderer.pageCount) {
                    val page = renderer.openPage(pageIndex)
                    val bitmap = createBitmap(page.width, page.height)
                    page.render(bitmap, null, null, PdfRenderer.Page.RENDER_MODE_FOR_PRINT)
                    finalBitmaps.add(bitmap)
                    page.close()
                }
                renderer.close()
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
    return@withContext finalBitmaps
}

suspend fun imposeBitmapsSideBySide(sourceBitmaps: List<Bitmap>): List<Bitmap> = withContext(Dispatchers.Default) {
    if (sourceBitmaps.isEmpty()) return@withContext emptyList()

    val slotWidth = sourceBitmaps.maxOf { it.width }
    val slotHeight = sourceBitmaps.maxOf { it.height }

    val imposedList = mutableListOf<Bitmap>()

    for (i in sourceBitmaps.indices step 2) {
        val leftBitmap = sourceBitmaps[i]
        val rightBitmap = if (i + 1 < sourceBitmaps.size) sourceBitmaps[i + 1] else null

        val combinedWidth = slotWidth * 2
        val combinedHeight = slotHeight

        val outputBitmap = createBitmap(combinedWidth, combinedHeight)
        val canvas = Canvas(outputBitmap)
        canvas.drawColor(android.graphics.Color.WHITE)

        val leftX = (slotWidth - leftBitmap.width) / 2f
        val leftY = (slotHeight - leftBitmap.height) / 2f
        canvas.drawBitmap(leftBitmap, leftX, leftY, null)

        if (rightBitmap != null) {
            val rightX = slotWidth + (slotWidth - rightBitmap.width) / 2f
            val rightY = (slotHeight - rightBitmap.height) / 2f
            canvas.drawBitmap(rightBitmap, rightX, rightY, null)
        }

        imposedList.add(outputBitmap)

        leftBitmap.recycle()
        rightBitmap?.recycle()
    }

    return@withContext imposedList
}

fun loadBitmap(context: Context, uri: Uri): Bitmap? {
    return try {
        context.contentResolver.openInputStream(uri)?.use { stream ->
            BitmapFactory.decodeStream(stream)
        }
    } catch (e: Exception) {
        e.printStackTrace()
        null
    }
}