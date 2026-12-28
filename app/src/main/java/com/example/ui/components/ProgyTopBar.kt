package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.UserProfile
import com.example.data.UserRole
import com.example.ui.theme.*

@Composable
fun ProgyTopBar(
  profile: UserProfile,
  subtitle: String,
  cartCount: Int = 0,
  onCartClick: (() -> Unit)? = null,
  onToggleLanguage: (() -> Unit)? = null,
  onSignOut: () -> Unit,
) {
  val strings = com.example.i18n.LocalProgyStrings.current
  val (roleBg, roleFg) = when (profile.parsedRole) {
    UserRole.OWNER -> Saffron100 to Saffron700
    UserRole.KITCHEN -> Emerald100 to Emerald600
    UserRole.DELIVERY -> SkyInfoContainer to SkyInfo
    UserRole.CUSTOMER -> Slate100 to Slate700
  }

  Surface(
    color = PureWhite,
    shadowElevation = 2.dp,
    border = BorderStroke(0.5.dp, Slate200),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .statusBarsPadding()
        .padding(horizontal = 12.dp, vertical = 10.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      NavaratnaBrandMark(size = 34.dp)
      Column(modifier = Modifier.weight(1f)) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          Text(
            text = LocalBrandName.current.ifBlank { strings.appName },
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.ExtraBold,
            color = Slate900,
          )
          StatusPill(
            text = profile.parsedRole.label,
            containerColor = roleBg,
            contentColor = roleFg,
          )
        }
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          if (!profile.rank.isNullOrBlank()) {
            Icon(Icons.Filled.WorkspacePremium, contentDescription = null, tint = Amber600, modifier = Modifier.size(13.dp))
            Text(
              text = profile.rank,
              style = MaterialTheme.typography.labelMedium,
              color = Amber600,
              fontWeight = FontWeight.SemiBold,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
            Text("•", style = MaterialTheme.typography.labelMedium, color = Slate300)
          }
          Text(
            text = subtitle,
            style = MaterialTheme.typography.bodySmall,
            color = Slate600,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }
      }

      if (onToggleLanguage != null) {
        val currentLang = com.example.i18n.LocalAppLanguage.current
        val switchLang = com.example.i18n.LocalLanguageSwitcher.current
        var langMenuOpen by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(false) }
        Box {
          TextButton(
            onClick = { langMenuOpen = true },
            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
            modifier = Modifier.testTag("top_lang_toggle_button"),
          ) {
            Text(
              text = strings.switchLangShort,
              style = MaterialTheme.typography.labelMedium,
              fontWeight = FontWeight.Bold,
              color = Saffron700,
            )
          }
          DropdownMenu(
            expanded = langMenuOpen,
            onDismissRequest = { langMenuOpen = false },
          ) {
            com.example.i18n.AppLanguage.allOdishaLanguages.forEach { lang ->
              DropdownMenuItem(
                text = {
                  Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                  ) {
                    Text(
                      text = lang.nativeLabel,
                      fontWeight = if (lang == currentLang) FontWeight.Bold else FontWeight.Normal,
                      color = if (lang == currentLang) Saffron700 else Slate900,
                    )
                    Text(
                      text = "${lang.englishName} • ${lang.regionHint}",
                      style = MaterialTheme.typography.labelSmall,
                      color = Slate500,
                    )
                  }
                },
                onClick = {
                  langMenuOpen = false
                  switchLang(lang)
                },
                modifier = Modifier.testTag("lang_option_${lang.code}"),
              )
            }
          }
        }
      }

      if (onCartClick != null) {
        BadgedBox(
          badge = {
            if (cartCount > 0) {
              Badge(containerColor = Saffron600, contentColor = PureWhite) {
                Text("$cartCount")
              }
            }
          }
        ) {
          IconButton(onClick = onCartClick, modifier = Modifier.testTag("top_cart_button")) {
            Icon(Icons.Filled.ShoppingCart, contentDescription = "Open cart", tint = Slate900)
          }
        }
      }

      val openSettings = com.example.i18n.LocalOpenSettings.current
      IconButton(onClick = openSettings, modifier = Modifier.testTag("top_settings_button")) {
        Icon(androidx.compose.material.icons.Icons.Filled.Settings, contentDescription = "Settings", tint = Slate700)
      }

      IconButton(onClick = onSignOut, modifier = Modifier.testTag("top_sign_out_button")) {
        Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = strings.signOut, tint = Slate700)
      }
    }
  }
}

@Composable
fun RankChip(rank: String) {
  Surface(
    color = Amber100,
    shape = RoundedCornerShape(50),
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
      Icon(Icons.Filled.WorkspacePremium, contentDescription = null, tint = Amber600, modifier = Modifier.size(12.dp))
      Text(rank, style = MaterialTheme.typography.labelSmall, color = Amber600, fontWeight = FontWeight.Bold)
    }
  }
}
