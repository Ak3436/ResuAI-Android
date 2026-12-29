package com.alok.resumemind.data.pdf

import android.content.Context
import android.net.Uri
import com.tom_roush.pdfbox.pdmodel.PDDocument
import com.tom_roush.pdfbox.text.PDFTextStripper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.IOException

class ResumePdfExtractorImpl(
    private val context: Context
) : ResumePdfExtractor {

    override suspend fun extractText(
        uri: Uri
    ): String = withContext(Dispatchers.IO) {

        val inputStream = context.contentResolver
            .openInputStream(uri)
            ?: throw IOException("Unable to open PDF")

        inputStream.use { stream ->

            PDDocument.load(stream).use { document ->

                if (document.isEncrypted) {
                    throw IOException("Encrypted PDF is not supported")
                }

                if (document.numberOfPages > 20) {
                    throw IOException("Resume cannot exceed 20 pages")
                }

                val stripper = PDFTextStripper()

                val extractedText = stripper
                    .getText(document)
                    .trim()

                if (extractedText.isBlank()) {
                    throw IOException(
                        "No readable text found in PDF"
                    )
                }

                extractedText
            }
        }
    }
}
