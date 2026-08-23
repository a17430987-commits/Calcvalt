package com.example.calcvault.data

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import java.io.File
import java.util.UUID

class VaultRepository(private val context: Context) {

    private val vaultDir: File = File(context.filesDir, "vault").apply { mkdirs() }

    fun addFile(uri: Uri): File? {
        val originalName = getFileName(uri) ?: "file"
        val dest = File(vaultDir, "${UUID.randomUUID()}_$originalName")
        return try {
            context.contentResolver.openInputStream(uri)?.use { input ->
                dest.outputStream().use { output -> input.copyTo(output) }
            }
            dest
        } catch (e: Exception) {
            null
        }
    }

    fun listFiles(): List<File> =
        vaultDir.listFiles()?.sortedByDescending { it.lastModified() } ?: emptyList()

    fun deleteFile(file: File): Boolean = file.delete()

    private fun getFileName(uri: Uri): String? {
        var name: String? = null
        context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
            val nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
            if (cursor.moveToFirst() && nameIndex >= 0) {
                name = cursor.getString(nameIndex)
            }
        }
        return name
    }
}
