package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.i18n.AppLanguage
import com.example.ui.components.NavaratnaBrandMark
import com.example.ui.components.StatusPill
import com.example.ui.theme.*

@Composable
fun LanguageSplashScreen(
  onSelectLanguage: (AppLanguage) -> Unit,
) {
  Box(
    modifier = Modifier
      .fillMaxSize()
      .background(WarmCanvas)
      .systemBarsPadding()
      .padding(24.dp),
    contentAlignment = Alignment.Center,
  ) {
    Surface(
      shape = RoundedCornerShape(28.dp),
      color = PureWhite,
      border = BorderStroke(1.dp, Slate200),
      shadowElevation = 4.dp,
      modifier = Modifier
        .widthIn(max = 460.dp)
        .fillMaxWidth(),
    ) {
      Column(
        modifier = Modifier.padding(horizontal = 24.dp, vertical = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp),
      ) {
        NavaratnaBrandMark(size = 76.dp)

        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
          Text(
            text = "Progy • ପ୍ରୋଗି",
            style = MaterialTheme.typography.headlineLarge,
            fontWeight = FontWeight.ExtraBold,
            color = Slate900,
          )
          Text(
            text = "Verified Kitchens • Thermal Guarantee",
            style = MaterialTheme.typography.labelLarge,
            color = Saffron700,
          )
          Text(
            text = "ପ୍ରମାଣିତ ରୋଷେଇ ଘର • ଉତ୍ତାପ ଗ୍ୟାରେଣ୍ଟି",
            style = MaterialTheme.typography.labelMedium,
            color = Emerald600,
          )
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          StatusPill("FSSAI Audited", Emerald50, Emerald600, Icons.Filled.VerifiedUser)
          StatusPill("Heat Shield", Saffron50, Saffron700, Icons.Filled.LocalFireDepartment)
        }

        HorizontalDivider(color = Slate200)

        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          Icon(Icons.Filled.Language, contentDescription = null, tint = Saffron600, modifier = Modifier.size(18.dp))
          Text(
            text = "Choose Language / ଭାଷା ବାଛନ୍ତୁ",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = Slate900,
          )
        }

        Text(
          text = "Select English or Odia. All menus, onboarding forms, and order updates switch dynamically.\n\nଇଂରାଜୀ କିମ୍ବା ଓଡ଼ିଆ ବାଛନ୍ତୁ। ସମସ୍ତ ମେନୁ ଏବଂ ଫର୍ମ ତୁରନ୍ତ ବଦଳିଯିବ।",
          style = MaterialTheme.typography.bodySmall,
          color = Slate600,
          textAlign = TextAlign.Center,
        )

        Button(
          onClick = { onSelectLanguage(AppLanguage.EN) },
          shape = RoundedCornerShape(16.dp),
          colors = ButtonDefaults.buttonColors(containerColor = Saffron600),
          modifier = Modifier
            .fillMaxWidth()
            .height(56.dp)
            .testTag("splash_continue_english"),
        ) {
          Text(
            text = "Continue in English",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
          )
        }

        OutlinedButton(
          onClick = { onSelectLanguage(AppLanguage.OR) },
          shape = RoundedCornerShape(16.dp),
          border = BorderStroke(1.5.dp, Emerald600),
          colors = ButtonDefaults.outlinedButtonColors(contentColor = Emerald600),
          modifier = Modifier
            .fillMaxWidth()
            .height(56.dp)
            .testTag("splash_continue_odia"),
        ) {
          Text(
            text = "ଓଡ଼ିଆରେ ଆଗକୁ ବଢନ୍ତୁ (Continue in Odia)",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
          )
        }
      }
    }
  }
}
