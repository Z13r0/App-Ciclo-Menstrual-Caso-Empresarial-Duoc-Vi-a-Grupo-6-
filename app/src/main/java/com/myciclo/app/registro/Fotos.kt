package com.myciclo.app.registro

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.core.content.FileProvider
import java.io.File

object Fotos {

    private fun carpeta(context: Context): File {
        val dir = File(context.filesDir, "images")
        if (!dir.exists()) dir.mkdirs()
        return dir
    }

    fun archivoNuevo(context: Context): File {
        return File(carpeta(context), "patron_" + System.currentTimeMillis() + ".jpg")
    }

    fun uriDe(context: Context, archivo: File): Uri {
        return FileProvider.getUriForFile(
            context,
            context.packageName + ".fileprovider",
            archivo
        )
    }

    fun copiarDesdeGaleria(context: Context, origen: Uri): File? {
        val entrada = try {
            context.contentResolver.openInputStream(origen)
        } catch (_: Exception) {
            null
        } ?: return null

        val destino = archivoNuevo(context)
        return try {
            entrada.use { desde ->
                destino.outputStream().use { hacia ->
                    desde.copyTo(hacia)
                }
            }
            if (destino.length() > 0L) destino else {
                destino.delete()
                null
            }
        } catch (_: Exception) {
            destino.delete()
            null
        }
    }

    /**
     * Decodifica una imagen reduciendo su resolución máxima para evitar OutOfMemoryError
     * y mejorar la fluidez al hacer scroll en la bitácora.
     */
    fun decodificarMuestra(path: String, maxDimensionPx: Int = 900): Bitmap? {
        if (path.isBlank()) return null
        val archivo = File(path)
        if (!archivo.exists() || !archivo.isFile) return null

        return try {
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeFile(path, bounds)
            if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null

            var inSampleSize = 1
            val maxSide = maxOf(bounds.outWidth, bounds.outHeight)
            while (maxSide / (inSampleSize * 2) >= maxDimensionPx) {
                inSampleSize *= 2
            }

            val decodeOpts = BitmapFactory.Options().apply {
                this.inSampleSize = inSampleSize
            }
            BitmapFactory.decodeFile(path, decodeOpts)
        } catch (_: Throwable) {
            null
        }
    }
}