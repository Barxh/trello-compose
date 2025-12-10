package com.example.trello_compose.data.util

import android.content.ContentResolver
import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.File

fun Uri.toMultipart(context: Context, partName: String): MultipartBody.Part {
    val contentResolver = context.contentResolver
    val mime = contentResolver.getType(this) ?: "application/octet-stream"

    val inputStream = contentResolver.openInputStream(this)!!
    val bytes = inputStream.readBytes()
    inputStream.close()
    val requestBody = bytes.toRequestBody(mime.toMediaTypeOrNull())
    val fileName = this.getFileName(context)
    return MultipartBody.Part.createFormData(partName, fileName, requestBody)
}

fun Uri.getFileName(context: Context): String? {

    if (scheme == ContentResolver.SCHEME_CONTENT) {
        context.contentResolver.query(this, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { cursor ->
            if (cursor.moveToFirst()) {
                val nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                if (nameIndex != -1) {
                    val displayName = cursor.getString(nameIndex)
                    if (!displayName.isNullOrBlank()) return displayName
                }
            }
        }
    }

    path?.let { p ->
        val name = File(p).name
        if (name.isNotBlank()) return name
    }

    lastPathSegment?.let { seg ->
        if (seg.isNotBlank()) return seg
    }

    return null
}