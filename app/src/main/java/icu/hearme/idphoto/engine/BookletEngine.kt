package icu.hearme.idphoto.engine

import android.content.Context
import android.graphics.Canvas
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import android.graphics.pdf.PdfRenderer
import android.os.ParcelFileDescriptor
import android.print.PrintAttributes
import android.print.PrintManager
import icu.hearme.idphoto.adapter.PdfPrintAdapter
import icu.hearme.idphoto.enums.BookletPrintMode
import java.io.File
import kotlin.math.min
import androidx.core.graphics.createBitmap
import icu.hearme.idphoto.model.PreviewSheet
import java.io.FileOutputStream

class BookletEngine(private val context: Context) {

    // 生成预览列表供 Compose 使用
    fun generatePreviewSheets(selectedPagesList: List<Int>, bookletPageCount: Int, printMode: BookletPrintMode): List<PreviewSheet> {
        val sheets = bookletPageCount / 4
        val result = mutableListOf<PreviewSheet>()
        for (i in 0 until sheets) {
            val frontLeft = bookletPageCount - 1 - 2 * i
            val frontRight = 2 * i
            val backLeft = 2 * i + 1
            val backRight = bookletPageCount - 2 - 2 * i

            fun getInfo(virtualIdx: Int): Pair<Int?, String> =
                if (virtualIdx < selectedPagesList.size) {
                    val actual = selectedPagesList[virtualIdx]
                    actual to "第 ${actual + 1} 页"
                } else null to "空白页"

            if (printMode == BookletPrintMode.ALL || printMode == BookletPrintMode.FRONT_ONLY) {
                val (lIdx, lLab) = getInfo(frontLeft)
                val (rIdx, rLab) = getInfo(frontRight)
                result.add(PreviewSheet(true, lIdx, rIdx, lLab, rLab))
            }
            if (printMode == BookletPrintMode.ALL || printMode == BookletPrintMode.BACK_ONLY) {
                val (lIdx, lLab) = getInfo(backLeft)
                val (rIdx, rLab) = getInfo(backRight)
                result.add(PreviewSheet(false, lIdx, rIdx, lLab, rLab))
            }
        }
        return result
    }

    // 执行后台拼版并生成目标小册子 PDF
    fun createBookletPdf(inputFile: File, outputFile: File, pageRange: IntRange, printMode: BookletPrintMode) {
        val inputDescriptor = ParcelFileDescriptor.open(inputFile, ParcelFileDescriptor.MODE_READ_ONLY)
        val renderer = PdfRenderer(inputDescriptor)

        val selectedPages = pageRange.filter { it in 0 until renderer.pageCount }
        val virtualPageCount = selectedPages.size
        if (virtualPageCount == 0) {
            renderer.close()
            inputDescriptor.close()
            throw IllegalArgumentException("无有效选定页码")
        }

        val remainder = virtualPageCount % 4
        val bookletPageCount = if (remainder == 0) virtualPageCount else virtualPageCount + (4 - remainder)
        val sheets = bookletPageCount / 4

        val pageOrder = IntArray(bookletPageCount) { -1 }
        for (i in 0 until sheets) {
            if (bookletPageCount - 1 - 2 * i < virtualPageCount) pageOrder[4 * i] = bookletPageCount - 1 - 2 * i
            if (2 * i < virtualPageCount) pageOrder[4 * i + 1] = 2 * i
            if (2 * i + 1 < virtualPageCount) pageOrder[4 * i + 2] = 2 * i + 1
            if (bookletPageCount - 2 - 2 * i < virtualPageCount) pageOrder[4 * i + 3] = bookletPageCount - 2 - 2 * i
        }

        val destDoc = PdfDocument()
        val pageWidth = 842 // A4 横向标准像素点宽
        val pageHeight = 595
        val halfWidth = pageWidth / 2f
        val paint = Paint(Paint.FILTER_BITMAP_FLAG)
        var renderedIdx = 0

        for (p in 0 until bookletPageCount step 2) {
            val isFront = (p % 4 == 0)
            if (printMode == BookletPrintMode.FRONT_ONLY && !isFront) continue
            if (printMode == BookletPrintMode.BACK_ONLY && isFront) continue

            val pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, renderedIdx++).create()
            val newPage = destDoc.startPage(pageInfo)
            val canvas = newPage.canvas

            val leftVirtual = pageOrder[p]
            if (leftVirtual in 0 until virtualPageCount) {
                drawToCanvas(renderer, selectedPages[leftVirtual], canvas, 0f, halfWidth, pageHeight.toFloat(), paint)
            }
            val rightVirtual = pageOrder[p + 1]
            if (rightVirtual in 0 until virtualPageCount) {
                drawToCanvas(renderer, selectedPages[rightVirtual], canvas, halfWidth, halfWidth, pageHeight.toFloat(), paint)
            }
            destDoc.finishPage(newPage)
        }

        FileOutputStream(outputFile).use { destDoc.writeTo(it) }
        destDoc.close()
        renderer.close()
        inputDescriptor.close()
    }

    private fun drawToCanvas(r: PdfRenderer, actualIdx: Int, canvas: Canvas, xOff: Float, tW: Float, tH: Float, paint: Paint) {
        val page = r.openPage(actualIdx)
        val bmp = createBitmap((page.width * 1.5f).toInt(), (page.height * 1.5f).toInt())
        page.render(bmp, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)

        val scale = min(tW / bmp.width, tH / bmp.height)
        val dx = xOff + (tW - bmp.width * scale) / 2f
        val dy = (tH - bmp.height * scale) / 2f

        val matrix = Matrix().apply {
            postScale(scale, scale)
            postTranslate(dx, dy)
        }
        canvas.drawBitmap(bmp, matrix, paint)
        bmp.recycle()
        page.close()
    }

    // 呼叫系统打印框架
    fun callSystemPrint(pdfFile: File, printMode: BookletPrintMode) {
        val printManager = context.getSystemService(Context.PRINT_SERVICE) as PrintManager
        val attributes = PrintAttributes.Builder()
            .setMediaSize(PrintAttributes.MediaSize.ISO_A4.asLandscape()) // 强制横向
            .setDuplexMode(if (printMode == BookletPrintMode.ALL) PrintAttributes.DUPLEX_MODE_SHORT_EDGE else PrintAttributes.DUPLEX_MODE_NONE)
            .build()
        printManager.print("${context.packageName}.Booklet", PdfPrintAdapter(pdfFile), attributes)
    }
}