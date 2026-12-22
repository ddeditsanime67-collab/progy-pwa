package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.i18n.AppLanguage
import com.example.i18n.LocalAppLanguage
import com.example.i18n.LocalizedContract
import com.example.i18n.ProgyContractsI18n
import com.example.ui.theme.*
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Custom animated Progy emblem: pulsing thermal aura, rotating dashed shield orbit,
 * and rising steam wisps drawn smoothly on Compose Canvas.
 */
@Composable
fun ProgyAnimatedEmblem(
  size: Dp = 112.dp,
  logoSize: Dp = 64.dp,
  modifier: Modifier = Modifier,
) {
  val infinite = rememberInfiniteTransition(label = "progy_emblem")
  val orbitAngle by infinite.animateFloat(
    initialValue = 0f,
    targetValue = 360f,
    animationSpec = infiniteRepeatable(tween(9000, easing = LinearEasing), RepeatMode.Restart),
    label = "orbit",
  )
  val pulse by infinite.animateFloat(
    initialValue = 0.88f,
    targetValue = 1.08f,
    animationSpec = infiniteRepeatable(tween(1800, easing = FastOutSlowInEasing), RepeatMode.Reverse),
    label = "pulse",
  )
  val steamPhase by infinite.animateFloat(
    initialValue = 0f,
    targetValue = (2 * PI).toFloat(),
    animationSpec = infiniteRepeatable(tween(2400, easing = LinearEasing), RepeatMode.Restart),
    label = "steam",
  )

  Box(
    modifier = modifier.size(size),
    contentAlignment = Alignment.Center,
  ) {
    Canvas(modifier = Modifier.fillMaxSize()) {
      val cx = this.size.width / 2f
      val cy = this.size.height / 2f
      val radius = minOf(cx, cy)

      // Pulsing warm radial aura
      drawCircle(
        brush = Brush.radialGradient(
          colors = listOf(Saffron600.copy(alpha = 0.28f), Emerald500.copy(alpha = 0.08f), Color.Transparent),
          center = Offset(cx, cy),
          radius = radius * pulse,
        ),
        radius = radius * pulse,
        center = Offset(cx, cy),
      )

      // Rotating outer thermal-shield dashed orbit
      rotate(degrees = orbitAngle, pivot = Offset(cx, cy)) {
        val ringR = radius * 0.86f
        val segments = 12
        for (i in 0 until segments) {
          val start = i * (360f / segments)
          val color = if (i % 2 == 0) Saffron600.copy(alpha = 0.72f) else Emerald600.copy(alpha = 0.65f)
          drawArc(
            color = color,
            startAngle = start,
            sweepAngle = 17f,
            useCenter = false,
            topLeft = Offset(cx - ringR, cy - ringR),
            size = androidx.compose.ui.geometry.Size(ringR * 2, ringR * 2),
            style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round),
          )
        }
        // Orbiting glowing thermal bead
        val beadRad = Math.toRadians(0.0)
        drawCircle(
          color = Saffron600,
          radius = 4.5.dp.toPx(),
          center = Offset(cx + ringR * cos(beadRad).toFloat(), cy + ringR * sin(beadRad).toFloat()),
        )
        drawCircle(
          color = Emerald600,
          radius = 4.dp.toPx(),
          center = Offset(cx - ringR, cy),
        )
      }

      // Inner counter-rotating subtle ring
      rotate(degrees = -orbitAngle * 0.65f, pivot = Offset(cx, cy)) {
        val innerR = radius * 0.68f
        drawArc(
          color = Amber500.copy(alpha = 0.42f),
          startAngle = 20f,
          sweepAngle = 140f,
          useCenter = false,
          topLeft = Offset(cx - innerR, cy - innerR),
          size = androidx.compose.ui.geometry.Size(innerR * 2, innerR * 2),
          style = Stroke(width = 1.6.dp.toPx(), cap = StrokeCap.Round),
        )
        drawArc(
          color = Emerald500.copy(alpha = 0.42f),
          startAngle = 200f,
          sweepAngle = 140f,
          useCenter = false,
          topLeft = Offset(cx - innerR, cy - innerR),
          size = androidx.compose.ui.geometry.Size(innerR * 2, innerR * 2),
          style = Stroke(width = 1.6.dp.toPx(), cap = StrokeCap.Round),
        )
      }

      // Animated rising thermal steam wisps near the top
      val wispBaseY = cy - radius * 0.50f
      val wispTopY = cy - radius * 0.88f
      listOf(-12f, 0f, 12f).forEachIndexed { idx, xOff ->
        val p = Path()
        val phase = steamPhase + idx * 1.4f
        val x0 = cx + xOff.dp.toPx() * 0.7f
        p.moveTo(x0, wispBaseY)
        p.cubicTo(
          x0 + sin(phase) * 5.dp.toPx(),
          (wispBaseY + wispTopY) * 0.58f,
          x0 - sin(phase + 1f) * 5.dp.toPx(),
          (wispBaseY + wispTopY) * 0.38f,
          x0 + cos(phase) * 3.dp.toPx(),
          wispTopY,
        )
        drawPath(
          path = p,
          color = Saffron600.copy(alpha = 0.42f + 0.25f * sin(phase)),
          style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round),
        )
      }
    }

    NavaratnaBrandMark(size = logoSize)
  }
}

/**
 * Ambient animated warm saffron / emerald bokeh canvas background for splash and auth screens.
 */
@Composable
fun ProgyAmbientBackground(modifier: Modifier = Modifier) {
  val infinite = rememberInfiniteTransition(label = "progy_ambient")
  val drift by infinite.animateFloat(
    initialValue = 0f,
    targetValue = (2 * PI).toFloat(),
    animationSpec = infiniteRepeatable(tween(7500, easing = LinearEasing), RepeatMode.Restart),
    label = "drift",
  )

  Canvas(modifier = modifier.fillMaxSize()) {
    val w = size.width
    val h = size.height
    drawCircle(
      brush = Brush.radialGradient(
        colors = listOf(Saffron100.copy(alpha = 0.85f), Color.Transparent),
        center = Offset(w * (0.20f + 0.08f * sin(drift)), h * (0.16f + 0.04f * cos(drift))),
        radius = w * 0.65f,
      ),
      radius = w * 0.65f,
      center = Offset(w * (0.20f + 0.08f * sin(drift)), h * (0.16f + 0.04f * cos(drift))),
    )
    drawCircle(
      brush = Brush.radialGradient(
        colors = listOf(Emerald100.copy(alpha = 0.72f), Color.Transparent),
        center = Offset(w * (0.85f + 0.07f * cos(drift)), h * (0.82f + 0.05f * sin(drift))),
        radius = w * 0.60f,
      ),
      radius = w * 0.60f,
      center = Offset(w * (0.85f + 0.07f * cos(drift)), h * (0.82f + 0.05f * sin(drift))),
    )
    // Floating spice sparks
    val orbs = listOf(
      Triple(0.12f, 0.35f, Saffron600),
      Triple(0.88f, 0.25f, Emerald600),
      Triple(0.22f, 0.78f, Amber500),
      Triple(0.76f, 0.62f, Saffron600),
    )
    orbs.forEachIndexed { idx, (fx, fy, color) ->
      val dx = sin(drift + idx * 1.6f) * 14.dp.toPx()
      val dy = cos(drift * 1.2f + idx * 1.1f) * 18.dp.toPx()
      drawCircle(
        color = color.copy(alpha = 0.22f),
        radius = (4 + idx % 3 * 2).dp.toPx(),
        center = Offset(w * fx + dx, h * fy + dy),
      )
    }
  }
}

/**
 * Animated thermal shimmer ribbon displayed at the top of key Progy brand cards.
 */
@Composable
fun ProgyThermalRibbon(modifier: Modifier = Modifier) {
  val infinite = rememberInfiniteTransition(label = "ribbon")
  val shift by infinite.animateFloat(
    initialValue = -1f,
    targetValue = 2f,
    animationSpec = infiniteRepeatable(tween(2600, easing = LinearEasing), RepeatMode.Restart),
    label = "shift",
  )
  Box(
    modifier = modifier
      .fillMaxWidth()
      .height(4.dp)
      .clip(RoundedCornerShape(50))
      .background(
        Brush.horizontalGradient(
          colorStops = arrayOf(
            0f to Saffron100,
            (shift * 0.5f).coerceIn(0f, 1f) to Saffron600,
            (shift * 0.5f + 0.2f).coerceIn(0f, 1f) to Emerald600,
            1f to Emerald100,
          )
        )
      ),
  )
}

/**
 * Reusable interactive multilingual contract viewer supporting all 8 major Odisha languages.
 * Allows kitchens and delivery partners to switch contract language inline right before signing.
 */
@Composable
fun MultilingualContractCard(
  isKitchenContract: Boolean,
  modifier: Modifier = Modifier,
) {
  val appLang = LocalAppLanguage.current
  var contractLang by remember(appLang) { mutableStateOf(appLang) }
  val contract: LocalizedContract = remember(contractLang, isKitchenContract) {
    if (isKitchenContract) ProgyContractsI18n.kitchenContract(contractLang)
    else ProgyContractsI18n.deliveryContract(contractLang)
  }

  Surface(
    shape = RoundedCornerShape(16.dp),
    color = Saffron50,
    border = BorderStroke(1.dp, Saffron100),
    modifier = modifier.fillMaxWidth(),
  ) {
    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
      ProgyThermalRibbon()

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          Icon(Icons.Filled.Translate, contentDescription = null, tint = Saffron700, modifier = Modifier.size(16.dp))
          Text(
            text = contract.readInLanguageLabel,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = Saffron700,
          )
        }
        StatusPill(contract.penaltyBadge, if (isKitchenContract) Crimson50 else Emerald50, if (isKitchenContract) Crimson600 else Emerald600, Icons.Filled.Gavel)
      }

      // Quick Odisha language switcher pills directly inside the contract
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        AppLanguage.allOdishaLanguages.forEach { lang ->
          FilterChip(
            selected = contractLang == lang,
            onClick = { contractLang = lang },
            label = {
              Text(
                text = lang.shortChip,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = if (contractLang == lang) FontWeight.Bold else FontWeight.Medium,
              )
            },
            modifier = Modifier.testTag("contract_lang_chip_${lang.code}"),
          )
        }
      }

      AnimatedContent(
        targetState = contract,
        transitionSpec = {
          (fadeIn(tween(220)) + slideInVertically { it / 12 }) togetherWith
            (fadeOut(tween(140)) + slideOutVertically { -it / 16 })
        },
        label = "contract_lang_transition",
      ) { c ->
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
          Text(
            text = c.title,
            style = MaterialTheme.typography.titleSmall,
            color = Slate900,
            fontWeight = FontWeight.Bold,
          )
          c.clauses.forEach { clause ->
            Text("• $clause", style = MaterialTheme.typography.bodySmall, color = Slate700)
          }
        }
      }
    }
  }
}
