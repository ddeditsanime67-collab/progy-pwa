package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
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
import com.example.ui.components.ProgyAmbientBackground
import com.example.ui.components.ProgyAnimatedEmblem
import com.example.ui.components.ProgyThermalRibbon
import com.example.ui.components.StatusPill
import com.example.ui.theme.*

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LanguageSplashScreen(
  onSelectLanguage: (AppLanguage) -> Unit,
) {
  val secondaryLanguages = AppLanguage.allOdishaLanguages.filter { it != AppLanguage.EN && it != AppLanguage.OR }

  Box(
    modifier = Modifier
      .fillMaxSize()
      .background(WarmCanvas),
    contentAlignment = Alignment.Center,
  ) {
    ProgyAmbientBackground()

    Box(
      modifier = Modifier
        .fillMaxSize()
        .systemBarsPadding()
        .verticalScroll(rememberScrollState())
        .padding(20.dp),
      contentAlignment = Alignment.Center,
    ) {
      Surface(
        shape = RoundedCornerShape(28.dp),
        color = PureWhite.copy(alpha = 0.96f),
        border = BorderStroke(1.dp, Slate200),
        shadowElevation = 6.dp,
        modifier = Modifier
          .widthIn(max = 470.dp)
          .fillMaxWidth(),
      ) {
        Column(
          modifier = Modifier.padding(horizontal = 22.dp, vertical = 26.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
          ProgyThermalRibbon()

          ProgyAnimatedEmblem(size = 120.dp, logoSize = 68.dp)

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
            StatusPill("8 Odisha Languages", Saffron50, Saffron700, Icons.Filled.LocalFireDepartment)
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
            text = "All onboarding contracts, safety clauses & menus adapt to Odisha's languages.\n\nସମସ୍ତ ଚୁକ୍ତି ଏବଂ ନିୟମ ଆପଣଙ୍କ ଭାଷାରେ ଦେଖାଯିବ।",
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
              .height(54.dp)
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
              .height(54.dp)
              .testTag("splash_continue_odia"),
          ) {
            Text(
              text = "ଓଡ଼ିଆରେ ଆଗକୁ ବଢନ୍ତୁ (Continue in Odia)",
              style = MaterialTheme.typography.titleSmall,
              fontWeight = FontWeight.Bold,
            )
          }

          Text(
            text = "Other languages spoken in Odisha:",
            style = MaterialTheme.typography.labelMedium,
            color = Slate500,
            fontWeight = FontWeight.SemiBold,
          )

          FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth(),
          ) {
            secondaryLanguages.forEach { lang ->
              OutlinedButton(
                onClick = { onSelectLanguage(lang) },
                shape = RoundedCornerShape(12.dp),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                border = BorderStroke(1.dp, Slate300),
                modifier = Modifier.testTag("splash_lang_${lang.code}"),
              ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                  Text(
                    text = lang.nativeLabel,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = Slate900,
                  )
                  Text(
                    text = lang.englishName,
                    style = MaterialTheme.typography.labelSmall,
                    color = Slate500,
                  )
                }
              }
            }
          }
        }
      }
    }
  }
}
