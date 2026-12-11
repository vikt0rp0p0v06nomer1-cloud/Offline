package com.offlinegame.port

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL
import java.security.MessageDigest

data class AssetEntry(
    val url: String,
    val fileName: String,
    val expectedSize: Long? = null,
    val sha256: String? = null
)

/**
 * Downloads allow-listed static game assets into the app-private files directory.
 * It never writes to public Downloads and never stores auth/API responses.
 */
class AssetDownloader(context: Context) {
    private val root = File(context.filesDir, "game_assets").apply { mkdirs() }

    suspend fun download(entry: AssetEntry): File = withContext(Dispatchers.IO) {
        require(entry.url.startsWith("https://s3.eponesh.com/games/files/8509/")) {
            "URL is outside the approved static asset host/path"
        }
        require(entry.fileName.matches(Regex("[A-Za-z0-9._-]+"))) { "Invalid asset filename" }

        val target = File(root, entry.fileName)
        if (target.exists() && isValid(target, entry)) return@withContext target

        val part = File(root, entry.fileName + ".part")
        val connection = (URL(entry.url).openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = 20000
            readTimeout = 60000
            instanceFollowRedirects = false
        }
        try {
            connection.connect()
            check(connection.responseCode == HttpURLConnection.HTTP_OK) {
                "HTTP ${connection.responseCode} while downloading ${entry.fileName}"
            }
            connection.inputStream.use { input ->
                FileOutputStream(part).use { output -> input.copyTo(output) }
            }
            check(isValid(part, entry)) { "Downloaded asset failed integrity checks" }
            if (target.exists()) target.delete()
            check(part.renameTo(target)) { "Could not finalize downloaded asset" }
            target
        } finally {
            connection.disconnect()
            if (part.exists()) part.delete()
        }
    }

    private fun isValid(file: File, entry: AssetEntry): Boolean {
        if (entry.expectedSize != null && file.length() != entry.expectedSize) return false
        if (entry.sha256 != null) {
            val digest = MessageDigest.getInstance("SHA-256")
            file.inputStream().use { input ->
                val buffer = ByteArray(64 * 1024)
                while (true) {
                    val count = input.read(buffer)
                    if (count < 0) break
                    digest.update(buffer, 0, count)
                }
            }
            val actual = digest.digest().joinToString("") { "%02x".format(it) }
            if (!actual.equals(entry.sha256, ignoreCase = true)) return false
        }
        return true
    }
}
