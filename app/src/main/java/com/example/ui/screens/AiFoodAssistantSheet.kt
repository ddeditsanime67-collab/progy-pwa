package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ai.AiChatMessage
import com.example.data.KitchenDoc
import com.example.data.MenuItemDoc
import com.example.data.UserProfile
import com.example.ui.components.StatusPill
import com.example.ui.components.VegIndicator
import com.example.ui.theme.*

@Composable
fun AiFoodAssistantSheet(
  profile: UserProfile,
  kitchen: KitchenDoc?,
  dispatchModeLabel: String,
  messages: List<AiChatMessage>,
  loading: Boolean,
  errorText: String?,
  onSend: (String) -> Unit,
  onAddItem: (MenuItemDoc) -> Unit,
  onSaveQuickBudget: (Int) -> Unit,
  onClearChat: () -> Unit,
  onDismiss: () -> Unit,
) {
  val lang = com.example.i18n.LocalAppLanguage.current
  val s = com.example.i18n.LocalProgyStrings.current
  var prompt by remember { mutableStateOf("") }
  var showBudgetEdit by remember { mutableStateOf(false) }
  var budgetInput by remember(profile.preferredBudget) {
    mutableStateOf(profile.preferredBudget?.toString() ?: "250")
  }

  Column(
    modifier = Modifier
      .fillMaxWidth()
      .fillMaxHeight(0.86f)
      .padding(horizontal = 16.dp, vertical = 8.dp),
    verticalArrangement = Arrangement.spacedBy(10.dp),
  ) {
    // Header
    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.weight(1f)) {
        Icon(Icons.Filled.AutoAwesome, contentDescription = null, tint = Saffron600)
        Column {
          Text(s.askConciergeTitle, style = MaterialTheme.typography.titleMedium, color = Slate900, fontWeight = FontWeight.Bold)
          Text(
            if (lang == com.example.i18n.AppLanguage.OR) "ଆଲଗା ଡିସ୍କଭରି ଚାଟ୍ • ଅର୍ଡର ଟ୍ରାକିଂ ଠାରୁ ମୁକ୍ତ" else "Isolated discovery context • Separate from order tracking",
            style = MaterialTheme.typography.labelSmall,
            color = Emerald600,
          )
        }
      }
      Row {
        if (messages.isNotEmpty()) {
          TextButton(onClick = onClearChat) { Text(if (lang == com.example.i18n.AppLanguage.OR) "ସଫା" else "Reset") }
        }
        IconButton(onClick = onDismiss) {
          Icon(Icons.Filled.Close, contentDescription = "Close AI Concierge")
        }
      }
    }

    // Remembered Budget + Diet + Dispatch Mode Row
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically, modifier = Modifier.horizontalScroll(rememberScrollState())) {
      AssistChip(
        onClick = { showBudgetEdit = !showBudgetEdit },
        leadingIcon = { Icon(Icons.Filled.Savings, contentDescription = null, modifier = Modifier.size(16.dp)) },
        label = {
          Text(profile.preferredBudget?.let { "Budget: ₹$it" } ?: "Set Budget")
        },
        modifier = Modifier.testTag("ai_budget_chip"),
      )
      StatusPill(
        text = "Diet: ${profile.dietaryPref ?: "Any"}",
        containerColor = Emerald50,
        contentColor = Emerald600,
      )
      StatusPill(dispatchModeLabel, Saffron50, Saffron700)
      if (kitchen != null) {
        StatusPill(kitchen.area.substringBefore(","), Slate100, Slate700)
      }
    }

    if (showBudgetEdit) {
      Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedTextField(
          value = budgetInput,
          onValueChange = { budgetInput = it.filter(Char::isDigit) },
          label = { Text("Budget (₹)") },
          singleLine = true,
          modifier = Modifier.weight(1f),
        )
        Button(
          onClick = {
            budgetInput.toIntOrNull()?.takeIf { it in 50..50000 }?.let {
              onSaveQuickBudget(it)
              showBudgetEdit = false
            }
          }
        ) { Text(s.save) }
      }
    }

    // Quick Action Prompts
    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.horizontalScroll(rememberScrollState())) {
      val quickPrompts = if (lang == com.example.i18n.AppLanguage.OR) {
        listOf(
          "ମୋ ବଜେଟ୍ ଭିତରେ ଭଲ ଖାଦ୍ୟ ପରାମର୍ଶ ଦିଅ",
          "ଆଜିର ସ୍ପେଶାଲ୍ ଖାଦ୍ୟରେ କ'ଣ ସାମଗ୍ରୀ ଅଛି?",
          "ମୋ ବଜେଟ୍ ₹250 ଏବଂ ଶାକାହାରୀ ସେଭ୍ କର",
        )
      } else {
        listOf(
          "Recommend a dish for this time of day under my budget",
          "What ingredients are in today's specials?",
          "Remember my budget is ₹250 and I'm Veg",
          "Suggest a lighter, less-oily meal & add to cart",
        )
      }
      quickPrompts.forEach { qp ->
        SuggestionChip(
          onClick = { onSend(qp) },
          enabled = !loading,
          label = { Text(qp, maxLines = 1) },
        )
      }
    }

    // Chat Feed
    LazyColumn(
      modifier = Modifier
        .weight(1f)
        .fillMaxWidth()
        .background(WarmCanvas, RoundedCornerShape(16.dp))
        .padding(10.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      if (messages.isEmpty()) {
        item {
          Surface(
            color = PureWhite,
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.dp, Slate200),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
              Text("Hi ${profile.displayName}! Tell me what you're craving.", style = MaterialTheme.typography.titleSmall, color = Slate900)
              Text(
                "I'll remember your budget (${profile.preferredBudget?.let { "₹$it" } ?: "set one anytime!"}), suggest real dishes from ${kitchen?.name ?: "your nearest kitchen"}, and add them straight to your cart.",
                style = MaterialTheme.typography.bodySmall,
                color = Slate600,
              )
            }
          }
        }
      }
      items(messages) { msg ->
        Column(
          modifier = Modifier.fillMaxWidth(),
          horizontalAlignment = if (msg.fromUser) Alignment.End else Alignment.Start,
          verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          Surface(
            color = if (msg.fromUser) Saffron600 else PureWhite,
            shape = RoundedCornerShape(14.dp),
            border = if (msg.fromUser) null else BorderStroke(1.dp, Slate200),
            modifier = Modifier.widthIn(max = 310.dp),
          ) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
              Text(
                text = msg.text,
                style = MaterialTheme.typography.bodyMedium,
                color = if (msg.fromUser) PureWhite else Slate900,
              )
              if (!msg.actionSummary.isNullOrBlank()) {
                StatusPill(
                  text = msg.actionSummary,
                  containerColor = Emerald100,
                  contentColor = Emerald600,
                  icon = Icons.Filled.CheckCircle,
                )
              }
            }
          }
          msg.recommendedItems.forEach { dish ->
            Surface(
              color = PureWhite,
              shape = RoundedCornerShape(12.dp),
              border = BorderStroke(1.dp, Saffron100),
              modifier = Modifier.widthIn(max = 310.dp).fillMaxWidth(),
            ) {
              Row(
                modifier = Modifier.padding(10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
              ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.weight(1f)) {
                  VegIndicator(dish.veg)
                  Column {
                    Text(dish.name, style = MaterialTheme.typography.labelLarge, color = Slate900)
                    Text("₹${dish.price} • ${dish.category}", style = MaterialTheme.typography.bodySmall, color = Slate600)
                  }
                }
                TextButton(onClick = { onAddItem(dish) }) { Text("+ Add") }
              }
            }
          }
        }
      }
      if (loading) {
        item {
          Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp, color = Saffron600)
            Text("Gemini is checking the live menu for your budget…", style = MaterialTheme.typography.bodySmall, color = Slate600)
          }
        }
      }
      if (!errorText.isNullOrBlank()) {
        item {
          Surface(color = Crimson50, shape = RoundedCornerShape(12.dp), border = BorderStroke(1.dp, Crimson100), modifier = Modifier.fillMaxWidth()) {
            Text(errorText, style = MaterialTheme.typography.bodySmall, color = Crimson700, modifier = Modifier.padding(10.dp))
          }
        }
      }
    }

    // Input Row
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
      OutlinedTextField(
        value = prompt,
        onValueChange = { prompt = it },
        placeholder = { Text("Ask AI: e.g. veg meal under ₹250") },
        singleLine = true,
        modifier = Modifier.weight(1f).testTag("ai_prompt_input"),
      )
      IconButton(
        onClick = {
          if (prompt.isNotBlank()) {
            onSend(prompt)
            prompt = ""
          }
        },
        enabled = !loading && prompt.isNotBlank(),
        modifier = Modifier.testTag("ai_send_button"),
      ) {
        Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Send to Gemini AI", tint = Saffron600)
      }
    }
    Spacer(Modifier.height(10.dp))
  }
}
