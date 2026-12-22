package com.example.ui.components

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import android.util.Base64
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BrokenImage
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import com.example.ui.theme.Slate100
import com.example.ui.theme.Slate500
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream

suspend fun compressProofPhotoToBase64(context: Context, uri: Uri): String? =
  withContext(Dispatchers.IO) {
    runCatching {
      val bitmap = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
        val src = ImageDecoder.createSource(context.contentResolver, uri)
        ImageDecoder.decodeBitmap(src) { decoder, info, _ ->
          val maxDim = 640
          val w = info.size.width
          val h = info.size.height
          if (w > maxDim || h > maxDim) {
            val scale = maxDim.toFloat() / maxOf(w, h).toFloat()
            decoder.setTargetSize((w * scale).toInt().coerceAtLeast(1), (h * scale).toInt().coerceAtLeast(1))
          }
        }
      } else {
        context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it) }
      } ?: return@runCatching null

      var quality = 72
      var bytes: ByteArray
      do {
        val out = ByteArrayOutputStream()
        bitmap.compress(Bitmap.CompressFormat.JPEG, quality, out)
        bytes = out.toByteArray()
        quality -= 12
      } while (bytes.size > 210_000 && quality >= 28)

      Base64.encodeToString(bytes, Base64.NO_WRAP)
    }.getOrNull()
  }

@Composable
fun Base64ProofImage(
  base64: String,
  contentDescription: String,
  modifier: Modifier = Modifier,
) {
  val bitmap = remember(base64) {
    runCatching {
      val decoded = Base64.decode(base64, Base64.DEFAULT)
      BitmapFactory.decodeByteArray(decoded, 0, decoded.size)?.asImageBitmap()
    }.getOrNull()
  }
  if (bitmap != null) {
    Image(
      bitmap = bitmap,
      contentDescription = contentDescription,
      contentScale = ContentScale.Crop,
      modifier = modifier,
    )
  } else {
    Box(modifier = modifier.background(Slate100), contentAlignment = Alignment.Center) {
      Icon(Icons.Filled.BrokenImage, contentDescription = contentDescription, tint = Slate500)
    }
  }
}
