package com.alok.resumemind.data.pdf

import android.net.Uri

interface ResumePdfExtractor {

    suspend fun extractText(uri: Uri): String
}
