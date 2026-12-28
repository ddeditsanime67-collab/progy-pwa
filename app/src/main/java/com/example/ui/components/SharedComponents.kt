package com.example.ui.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.theme.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

fun kitchenDrawableRes(imageKey: String): Int = when (imageKey) {
  "biryani" -> R.drawable.img_royal_biryani_1797942844291
  "veggies" -> R.drawable.img_fresh_veggies_1797942845329
  else -> R.drawable.img_home_tiffin_1797942843157
}

fun copyTextToClipboard(context: Context, label: String, text: String) {
  val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
  cm?.setPrimaryClip(ClipData.newPlainText(label, text))
}

val LocalBrandName = compositionLocalOf { "Progy" }
val LocalBrandLogoBase64 = compositionLocalOf { "" }
val LocalBrandLogoUrl = compositionLocalOf { "" }

@Composable
fun NavaratnaBrandMark(
  size: Dp = 36.dp,
  modifier: Modifier = Modifier,
) {
  val brandName = LocalBrandName.current
  val logoBase64 = LocalBrandLogoBase64.current
  val logoUrl = LocalBrandLogoUrl.current
  var customBitmap by remember(logoBase64, logoUrl) { mutableStateOf<Bitmap?>(null) }

  LaunchedEffect(logoBase64, logoUrl) {
    customBitmap = withContext(Dispatchers.IO) {
      val fromBase64 = if (logoBase64.isNotBlank()) {
        runCatching {
          val pure = logoBase64.substringAfter("base64,", logoBase64)
          val bytes = android.util.Base64.decode(pure, android.util.Base64.DEFAULT)
          BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
        }.getOrNull()
      } else null
      if (fromBase64 != null) return@withContext fromBase64
      if (logoUrl.startsWith("https://", ignoreCase = true)) {
        runCatching {
          val conn = (java.net.URL(logoUrl).openConnection() as java.net.HttpURLConnection).apply {
            connectTimeout = 4000
            readTimeout = 4000
            doInput = true
          }
          try {
            if (conn.responseCode in 200..299) {
              conn.inputStream.use { BitmapFactory.decodeStream(it) }
            } else null
          } finally {
            conn.disconnect()
          }
        }.getOrNull()
      } else null
    }
  }

  val bmp = customBitmap
  if (bmp != null) {
    Image(
      bitmap = bmp.asImageBitmap(),
      contentDescription = "$brandName logo",
      contentScale = ContentScale.Crop,
      modifier = modifier
        .size(size)
        .clip(RoundedCornerShape(10.dp)),
    )
  } else {
    Image(
      painter = painterResource(id = R.drawable.ic_navaratna_mark_1797942843044),
      contentDescription = "$brandName logo",
      contentScale = ContentScale.Crop,
      modifier = modifier
        .size(size)
        .clip(RoundedCornerShape(10.dp)),
    )
  }
}

@Composable
fun VegIndicator(isVeg: Boolean, modifier: Modifier = Modifier) {
  val color = if (isVeg) VegGreen else NonVegRed
  Box(
    modifier = modifier
      .size(16.dp)
      .border(1.5.dp, color, RoundedCornerShape(3.dp))
      .padding(3.dp),
    contentAlignment = Alignment.Center,
  ) {
    Box(
      modifier = Modifier
        .fillMaxSize()
        .clip(CircleShape)
        .background(color),
    )
  }
}

@Composable
fun StatusPill(
  text: String,
  containerColor: Color,
  contentColor: Color,
  icon: ImageVector? = null,
  modifier: Modifier = Modifier,
) {
  Surface(
    color = containerColor,
    contentColor = contentColor,
    shape = RoundedCornerShape(50),
    modifier = modifier,
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
      if (icon != null) {
        Icon(
          imageVector = icon,
          contentDescription = null,
          modifier = Modifier.size(13.dp),
        )
      }
      Text(
        text = text,
        style = MaterialTheme.typography.labelMedium,
        fontWeight = FontWeight.SemiBold,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}

@Composable
fun ContractVerifiedBadge(modifier: Modifier = Modifier) {
  StatusPill(
    text = "Contract Verified",
    containerColor = Emerald100,
    contentColor = Emerald600,
    icon = Icons.Filled.Verified,
    modifier = modifier,
  )
}

@Composable
fun UnsignedKitchenBadge(modifier: Modifier = Modifier) {
  StatusPill(
    text = "Pending Contract",
    containerColor = Amber100,
    contentColor = Amber600,
    icon = Icons.Filled.PendingActions,
    modifier = modifier,
  )
}

@Composable
fun TraceableBatchBadge(modifier: Modifier = Modifier) {
  StatusPill(
    text = "Traceable Batch",
    containerColor = Emerald50,
    contentColor = Emerald600,
    icon = Icons.Filled.QrCode2,
    modifier = modifier.border(1.dp, Emerald100, RoundedCornerShape(50)),
  )
}

@Composable
fun DailyMealBadge(modifier: Modifier = Modifier) {
  StatusPill(
    text = "Daily Meal",
    containerColor = Amber100,
    contentColor = Amber600,
    icon = Icons.Filled.CalendarMonth,
    modifier = modifier,
  )
}

@Composable
fun TrustBadge(modifier: Modifier = Modifier) {
  StatusPill(
    text = "Customer Trust Badge",
    containerColor = Saffron100,
    contentColor = Saffron700,
    icon = Icons.Filled.WorkspacePremium,
    modifier = modifier,
  )
}

@Composable
fun SectionHeader(
  title: String,
  subtitle: String? = null,
  action: (@Composable () -> Unit)? = null,
  modifier: Modifier = Modifier,
) {
  Row(
    modifier = modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Column(modifier = Modifier.weight(1f)) {
      Text(
        text = title,
        style = MaterialTheme.typography.headlineMedium,
        color = Slate900,
      )
      if (!subtitle.isNullOrBlank()) {
        Text(
          text = subtitle,
          style = MaterialTheme.typography.bodyMedium,
          color = Slate600,
        )
      }
    }
    if (action != null) {
      Spacer(Modifier.width(8.dp))
      action()
    }
  }
}

@Composable
fun MetricStatCard(
  label: String,
  value: String,
  accent: Color,
  icon: ImageVector,
  modifier: Modifier = Modifier,
  sublabel: String? = null,
) {
  Surface(
    shape = RoundedCornerShape(16.dp),
    color = PureWhite,
    border = BorderStroke(1.dp, Slate200),
    tonalElevation = 1.dp,
    modifier = modifier,
  ) {
    Column(
      modifier = Modifier.padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier.fillMaxWidth(),
      ) {
        Text(
          text = label,
          style = MaterialTheme.typography.labelMedium,
          color = Slate600,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
          modifier = Modifier.weight(1f),
        )
        Box(
          modifier = Modifier
            .size(30.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(accent.copy(alpha = 0.14f)),
          contentAlignment = Alignment.Center,
        ) {
          Icon(
            imageVector = icon,
            contentDescription = null,
            tint = accent,
            modifier = Modifier.size(16.dp),
          )
        }
      }
      Text(
        text = value,
        style = MaterialTheme.typography.headlineLarge,
        color = Slate900,
      )
      if (sublabel != null) {
        Text(
          text = sublabel,
          style = MaterialTheme.typography.bodySmall,
          color = accent,
        )
      }
    }
  }
}

@Composable
fun EmptyStateCard(
  icon: ImageVector,
  title: String,
  message: String,
  modifier: Modifier = Modifier,
  ctaLabel: String? = null,
  onCtaClick: (() -> Unit)? = null,
) {
  Surface(
    shape = RoundedCornerShape(18.dp),
    color = PureWhite,
    border = BorderStroke(1.dp, Slate200),
    modifier = modifier.fillMaxWidth(),
  ) {
    Column(
      modifier = Modifier.padding(28.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Box(
        modifier = Modifier
          .size(56.dp)
          .clip(CircleShape)
          .background(Saffron50),
        contentAlignment = Alignment.Center,
      ) {
        Icon(
          imageVector = icon,
          contentDescription = null,
          tint = Saffron600,
          modifier = Modifier.size(28.dp),
        )
      }
      Text(
        text = title,
        style = MaterialTheme.typography.titleLarge,
        color = Slate900,
      )
      Text(
        text = message,
        style = MaterialTheme.typography.bodyMedium,
        color = Slate600,
        textAlign = androidx.compose.ui.text.style.TextAlign.Center,
      )
      if (ctaLabel != null && onCtaClick != null) {
        Spacer(Modifier.height(4.dp))
        Button(onClick = onCtaClick) {
          Text(ctaLabel)
        }
      }
    }
  }
}

/**
 * Deterministic simulated QR code matrix rendered cleanly on Compose Canvas for the Meal Passport Receipt.
 */
@Composable
fun SimulatedQrCode(
  seed: String,
  modifier: Modifier = Modifier,
) {
  val grid = 15
  Canvas(
    modifier = modifier
      .clip(RoundedCornerShape(8.dp))
      .background(PureWhite)
      .border(1.dp, Slate200, RoundedCornerShape(8.dp))
      .padding(6.dp),
  ) {
    val cellW = size.width / grid
    val cellH = size.height / grid
    val hashBase = seed.hashCode()

    fun isFinder(r: Int, c: Int): Boolean {
      val topLeft = r < 5 && c < 5
      val topRight = r < 5 && c >= grid - 5
      val bottomLeft = r >= grid - 5 && c < 5
      return topLeft || topRight || bottomLeft
    }

    fun drawFinderPixel(lr: Int, lc: Int): Boolean {
      if (lr == 0 || lr == 4 || lc == 0 || lc == 4) return true
      if (lr == 2 && lc == 2) return true
      return false
    }

    for (r in 0 until grid) {
      for (c in 0 until grid) {
        val filled = when {
          r < 5 && c < 5 -> drawFinderPixel(r, c)
          r < 5 && c >= grid - 5 -> drawFinderPixel(r, c - (grid - 5))
          r >= grid - 5 && c < 5 -> drawFinderPixel(r - (grid - 5), c)
          !isFinder(r, c) -> {
            val v = (hashBase xor (r * 73856093) xor (c * 19349663))
            (v and 1) == 0 || ((r + c) % 5 == 0 && (v and 3) == 1)
          }
          else -> false
        }
        if (filled) {
          drawRect(
            color = Slate900,
            topLeft = Offset(c * cellW, r * cellH),
            size = Size(cellW + 0.5f, cellH + 0.5f),
          )
        }
      }
    }
  }
}

@Composable
fun UriThumbnailImage(
  uriString: String,
  contentDescription: String,
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current
  var bitmap by remember(uriString) { mutableStateOf<Bitmap?>(null) }

  LaunchedEffect(uriString) {
    bitmap = withContext(Dispatchers.IO) {
      runCatching {
        val uri = Uri.parse(uriString)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
          val source = ImageDecoder.createSource(context.contentResolver, uri)
          ImageDecoder.decodeBitmap(source)
        } else {
          context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it) }
        }
      }.getOrNull()
    }
  }

  val bmp = bitmap
  if (bmp != null) {
    Image(
      bitmap = bmp.asImageBitmap(),
      contentDescription = contentDescription,
      contentScale = ContentScale.Crop,
      modifier = modifier,
    )
  } else {
    Box(
      modifier = modifier.background(Slate100),
      contentAlignment = Alignment.Center,
    ) {
      Icon(
        imageVector = Icons.Filled.PhotoCamera,
        contentDescription = contentDescription,
        tint = Slate500,
      )
    }
  }
}

@Composable
fun StarRatingRow(
  label: String,
  rating: Int,
  onSelect: (Int) -> Unit,
) {
  Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Text(
      text = label,
      style = MaterialTheme.typography.titleMedium,
      color = Slate800,
      modifier = Modifier.weight(1f),
    )
    Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
      for (i in 1..5) {
        IconButton(onClick = { onSelect(i) }) {
          Icon(
            imageVector = if (i <= rating) Icons.Filled.Star else Icons.Filled.StarOutline,
            contentDescription = "$label $i stars",
            tint = if (i <= rating) Amber500 else Slate300,
            modifier = Modifier.size(26.dp),
          )
        }
      }
    }
  }
}
