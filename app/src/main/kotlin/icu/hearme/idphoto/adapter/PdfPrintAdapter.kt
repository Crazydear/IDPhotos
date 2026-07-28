package icu.hearme.idphoto.adapter

import android.os.Bundle
import android.os.CancellationSignal
import android.os.ParcelFileDescriptor
import android.print.PageRange
import android.print.PrintAttributes
import android.print.PrintDocumentAdapter
import android.print.PrintDocumentInfo
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream

class PdfPrintAdapter(private val file: File) : PrintDocumentAdapter() {
    override fun onLayout(old: PrintAttributes?, newAttrs: PrintAttributes?, signal: CancellationSignal?, cb: LayoutResultCallback?, ex: Bundle?) {
        if (signal?.isCanceled == true) { cb?.onLayoutCancelled(); return }
        cb?.onLayoutFinished(PrintDocumentInfo.Builder(file.name).setContentType(PrintDocumentInfo.CONTENT_TYPE_DOCUMENT).build(), true)
    }

    override fun onWrite(pages: Array<out PageRange>?, dest: ParcelFileDescriptor?, signal: CancellationSignal?, cb: WriteResultCallback?) {
        try {
            FileInputStream(file).use { input ->
                FileOutputStream(dest?.fileDescriptor).use { output ->
                    input.copyTo(output)
                }
            }
            cb?.onWriteFinished(arrayOf(PageRange.ALL_PAGES))
        } catch (e: Exception) { cb?.onWriteFailed(e.message) }
    }
}