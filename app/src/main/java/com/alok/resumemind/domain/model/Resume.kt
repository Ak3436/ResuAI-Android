package com.alok.resumemind.domain.model

import android.net.Uri

data class Resume(
    val uri: Uri,
    val fileName: String,
    val fileSize: Long,
    val mimeType: String
)
