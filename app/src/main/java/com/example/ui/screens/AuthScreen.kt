package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.auth.GoogleAuthHelper
import com.example.auth.GoogleSignInButton
import com.example.ui.theme.*
import kotlinx.coroutines.launch

@Composable
fun AuthScreen(onSwitchLanguage: () -> Unit = {}) {
  val context = LocalContext.current
  val scope = rememberCoroutineScope()
  val s = com.example.i18n.LocalProgyStrings.current
  var isLoading by remember { mutableStateOf(false) }
  var errorText by remember { mutableStateOf<String?>(null) }

  LaunchedEffect(Unit) {
    GoogleAuthHelper.attemptAutoSignIn(context)
  }

  Box(
    modifier = Modifier
      .fillMaxSize()
      .background(WarmCanvas),
  ) {
    Column(
      modifier = Modifier
        .fillMaxSize()
        .verticalScroll(rememberScrollState())
        .widthIn(max = 520.dp)
        .align(Alignment.TopCenter)
        .systemBarsPadding()
        .padding(horizontal = 20.dp, vertical = 16.dp),
      verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
      // Hero Banner Card
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .height(216.dp)
          .clip(RoundedCornerShape(24.dp)),
      ) {
        Image(
          painter = painterResource(id = R.drawable.img_hero_banner_1797942843174),
          contentDescription = "Freshly sealed Indian meals prepared by Progy kitchens",
          contentScale = ContentScale.Crop,
          modifier = Modifier.fillMaxSize(),
        )
        Box(
          modifier = Modifier
            .fillMaxSize()
            .background(
              Brush.verticalGradient(
                listOf(Color.Black.copy(alpha = 0.25f), Color.Black.copy(alpha = 0.80f))
              )
            ),
        )
        Column(
          modifier = Modifier
            .align(Alignment.BottomStart)
            .padding(20.dp),
          verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            com.example.ui.components.ProgyAnimatedEmblem(size = 64.dp, logoSize = 38.dp)
            Column {
              Text(
                text = "Progy",
                style = MaterialTheme.typography.headlineLarge,
                color = PureWhite,
                fontWeight = FontWeight.ExtraBold,
              )
              Text(
                text = "Multi-Branch Kitchens • Verified Firebase Auth",
                style = MaterialTheme.typography.labelLarge,
                color = Saffron100,
              )
            }
          }
          Text(
            text = "Real-time ordering from contract-verified kitchens with tamper-evident seals and fair returns.",
            style = MaterialTheme.typography.bodyMedium,
            color = PureWhite.copy(alpha = 0.92f),
          )
        }
      }

      // Simple, Verified Google Sign-In Card (Firebase Auth via Credential Manager)
      Surface(
        shape = RoundedCornerShape(20.dp),
        color = PureWhite,
        border = BorderStroke(1.dp, Slate200),
        tonalElevation = 1.dp,
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(
          modifier = Modifier.padding(22.dp),
          verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = s.signInTitle,
              style = MaterialTheme.typography.headlineMedium,
              color = Slate900,
              modifier = Modifier.weight(1f),
            )
            OutlinedButton(
              onClick = onSwitchLanguage,
              contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
              modifier = Modifier.minimumInteractiveComponentSize(),
            ) {
              Icon(Icons.Filled.Language, contentDescription = "Switch language", modifier = Modifier.size(16.dp))
              Spacer(Modifier.width(4.dp))
              Text(s.switchLangShort, style = MaterialTheme.typography.labelMedium)
            }
          }

          Text(
            text = s.signInDesc,
            style = MaterialTheme.typography.bodyMedium,
            color = Slate600,
          )

          GoogleSignInButton(
            isLoading = isLoading,
            onClick = {
              isLoading = true
              errorText = null
              scope.launch {
                val res = GoogleAuthHelper.signInWithGoogle(context)
                isLoading = false
                res.onFailure { err ->
                  errorText = err.localizedMessage ?: "Sign-in failed. Please try again."
                }
              }
            },
          )

          Surface(
            color = Emerald50,
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, Emerald100),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Row(
              modifier = Modifier.padding(12.dp),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Icon(Icons.Filled.VerifiedUser, contentDescription = null, tint = Emerald600, modifier = Modifier.size(18.dp))
              Text(
                text = "Your email is verified automatically through Firebase Google Sign-In — no password or OTP delays.",
                style = MaterialTheme.typography.bodySmall,
                color = Emerald600,
              )
            }
          }

          if (errorText != null) {
            Surface(
              color = Crimson50,
              shape = RoundedCornerShape(12.dp),
              border = BorderStroke(1.dp, Crimson100),
              modifier = Modifier.fillMaxWidth(),
            ) {
              Row(
                modifier = Modifier.padding(12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Icon(Icons.Filled.ErrorOutline, contentDescription = null, tint = Crimson600, modifier = Modifier.size(18.dp))
                Text(errorText ?: "", style = MaterialTheme.typography.bodySmall, color = Crimson700)
              }
            }
          }
        }
      }

      // Core Platform Guarantees
      Surface(
        shape = RoundedCornerShape(20.dp),
        color = PureWhite,
        border = BorderStroke(1.dp, Slate200),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(
          modifier = Modifier.padding(18.dp),
          verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          Text(s.whyProgy, style = MaterialTheme.typography.titleMedium, color = Slate900)
          TrustRow(Icons.Filled.LocationOn, Emerald600, "Automatic Nearest Kitchen", "Orders route straight to the closest active company kitchen.")
          TrustRow(Icons.Filled.Lock, Saffron600, "Strictly Separated Roles", "Customers cannot access Kitchen, Delivery, or Owner tools.")
          TrustRow(Icons.Filled.QrCode2, Amber600, "Daily Fresh Menus & Seals", "Kitchens update daily specials, batch IDs, and tamper seals live.")
          TrustRow(Icons.Filled.Shield, Crimson600, "50% Breach Penalty Guarantee", "Verified quality breaches penalize the kitchen payout fairly.")
        }
      }

      Text(
        text = "100% Free • Firebase Verified Sign-In • Live Cloud Sync",
        style = MaterialTheme.typography.labelMedium,
        color = Slate500,
        modifier = Modifier.align(Alignment.CenterHorizontally).padding(bottom = 12.dp),
      )
    }
  }
}

@Composable
private fun TrustRow(icon: ImageVector, tint: Color, title: String, desc: String) {
  Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.Top) {
    Box(
      modifier = Modifier
        .size(34.dp)
        .clip(RoundedCornerShape(10.dp))
        .background(tint.copy(alpha = 0.12f)),
      contentAlignment = Alignment.Center,
    ) {
      Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(18.dp))
    }
    Column(modifier = Modifier.weight(1f)) {
      Text(title, style = MaterialTheme.typography.titleSmall, color = Slate900)
      Text(desc, style = MaterialTheme.typography.bodySmall, color = Slate600)
    }
  }
}
