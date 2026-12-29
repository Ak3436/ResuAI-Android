package com.alok.resumemind.core.utils

object PdfFileValidator {

    private const val MAX_FILE_SIZE = 10 * 1024 * 1024L

    fun validate(
        fileName: String,
        mimeType: String?,
        fileSize: Long
    ): String? {

        if (!fileName.endsWith(".pdf", ignoreCase = true)) {
            return "Please select a PDF file"
        }

        if (mimeType != "application/pdf") {
            return "Invalid file format"
        }

        if (fileSize <= 0L) {
            return "Unable to read the selected file"
        }

        if (fileSize > MAX_FILE_SIZE) {
            return "File size must be less than 10 MB"
        }

        return null
    }
}
