package com.example.ai

import android.util.Log
import com.example.data.CartEntry
import com.example.data.MenuItemDoc
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout
import org.json.JSONObject

private const val TAG = "ProgyAiAssistant"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
  "unavailable",
  "overloaded",
  "high demand",
  "resource exhausted",
  "resource_exhausted",
  "quota",
  "rate limit",
  "too many requests",
  "deadline exceeded",
)

data class AiCartAction(val itemId: String, val quantity: Int)

data class AiFoodReply(
  val replyText: String,
  val updatedBudget: Int? = null,
  val updatedDietaryPref: String? = null,
  val recommendedItemIds: List<String> = emptyList(),
  val addToCartActions: List<AiCartAction> = emptyList(),
  val clearCart: Boolean = false,
  val openCheckout: Boolean = false,
)

data class AiChatMessage(
  val fromUser: Boolean,
  val text: String,
  val recommendedItems: List<MenuItemDoc> = emptyList(),
  val actionSummary: String? = null,
)

class ProgyAiAssistant {
  private val responseSchema = Schema.obj(
    properties = mapOf(
      "replyText" to Schema.string(description = "Friendly, concise food assistant response respecting user's budget and dietary preferences."),
      "updatedBudget" to Schema.integer(description = "New remembered budget in INR ONLY if the user stated or changed their budget (50 to 50000)."),
      "updatedDietaryPref" to Schema.enumeration(
        values = listOf("Any", "Veg", "Non-Veg"),
        description = "Updated dietary preference if user requested one.",
      ),
      "recommendedItemIds" to Schema.array(
        items = Schema.string(),
        description = "Exact IDs of matching dishes from the provided LIVE MENU list.",
      ),
      "addToCartActions" to Schema.array(
        items = Schema.obj(
          properties = mapOf(
            "itemId" to Schema.string(description = "Exact menu item ID to add."),
            "quantity" to Schema.integer(description = "Quantity to add (1 to 10)."),
          ),
        ),
        description = "Populate ONLY when the user asks to add, order, build a meal/cart, or pick dishes for them right now.",
      ),
      "clearCart" to Schema.boolean(description = "True ONLY if the user explicitly asked to empty/clear their cart."),
      "openCheckout" to Schema.boolean(description = "True ONLY if the user asked to proceed to checkout/pay now."),
    ),
    optionalProperties = listOf("updatedBudget", "updatedDietaryPref", "recommendedItemIds", "addToCartActions", "clearCart", "openCheckout"),
  )

  private val systemPrompt: Content = content {
    text(
      """
      You are Progy AI, an intelligent, budget-aware food ordering assistant inside the Progy food delivery app.
      Rules:
      1. ALWAYS respect the user's remembered budget (in ₹ INR) and dietary preference (Veg / Non-Veg / Any).
      2. If the user states a budget (e.g., "my budget is 250", "keep it under ₹300"), return it in `updatedBudget` so the app saves it permanently.
      3. ONLY recommend or add items whose exact IDs appear in the LIVE MENU provided in the user prompt. NEVER invent dishes or prices.
      4. When the user asks you to pick food for them, build a combo, or add items to cart ("pick veg dinner under my budget", "add biryani to cart"), populate `addToCartActions` making sure the subtotal stays within their budget whenever possible.
      5. Keep `replyText` crisp, warm, and transparent about prices and remaining budget. Mention our strict refund policy (photo proof required for spilled/missing/damaged items; no taste complaints or physical returns) ONLY if asked about refunds.
      """.trimIndent()
    )
  }

  private fun buildConfig(level: ThinkingLevel) = generationConfig {
    responseMimeType = "application/json"
    responseSchema = this@ProgyAiAssistant.responseSchema
    maxOutputTokens = 4096
    thinkingConfig = thinkingConfig {
      thinkingLevel = level
    }
  }

  private val primaryModel by lazy {
    Firebase.ai.generativeModel(
      modelName = "gemini-4-hydrogen",
      generationConfig = buildConfig(ThinkingLevel.LOW),
      systemInstruction = systemPrompt,
    )
  }

  private val fallbackModel by lazy {
    Firebase.ai.generativeModel(
      modelName = "gemini-3.5-flash-lite",
      generationConfig = buildConfig(ThinkingLevel.MINIMAL),
      systemInstruction = systemPrompt,
    )
  }

  private fun isTransientAiFailure(e: Exception): Boolean {
    if (e is RequestTimeoutException || e is QuotaExceededException) return true
    if (e is ServerException) {
      val msg = e.message.orEmpty().lowercase()
      if ("app check" in msg || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(msg)) return false
      return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(msg) ||
        TRANSIENT_SERVER_ERROR_PHRASES.any { it in msg }
    }
    return false
  }

  private suspend fun runWithFallback(block: suspend (GenerativeModel) -> String): String {
    try {
      return withTimeout(PRIMARY_TIMEOUT_MS) { block(primaryModel) }
    } catch (e: TimeoutCancellationException) {
      currentCoroutineContext().ensureActive()
      Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      if (!isTransientAiFailure(e)) throw e
      Log.w(TAG, "Primary model hit transient error; falling back", e)
    }
    return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallbackModel) }
  }

  suspend fun ask(
    userMessage: String,
    rememberedBudget: Int?,
    dietaryPref: String,
    kitchenName: String,
    menuItems: List<MenuItemDoc>,
    cartEntries: List<CartEntry>,
    recentHistory: List<AiChatMessage>,
  ): Result<AiFoodReply> {
    return try {
      val menuSummary = if (menuItems.isEmpty()) {
        "(No dishes available right now.)"
      } else {
        menuItems.filter { it.available }.joinToString("\n") {
          val vegTag = if (it.veg) "VEG" else "NON-VEG"
          val specialTag = if (it.dailySpecial) " [TODAY'S SPECIAL]" else ""
          "- id=${it.id} | ${it.name} | ₹${it.price} | $vegTag | ${it.category}$specialTag | ${it.description.take(80)}"
        }
      }
      val cartSummary = if (cartEntries.isEmpty()) {
        "Empty"
      } else {
        val total = cartEntries.sumOf { it.item.price * it.quantity }
        cartEntries.joinToString(", ") { "${it.item.name} x${it.quantity} (₹${it.item.price * it.quantity})" } + " | Subtotal=₹$total"
      }
      val historyLines = recentHistory.takeLast(6).joinToString("\n") {
        "${if (it.fromUser) "USER" else "PROGY_AI"}: ${it.text}"
      }

      val prompt = buildString {
        appendLine("USER PROFILE:")
        appendLine("Remembered Budget: ${rememberedBudget?.let { "₹$it" } ?: "Not set yet"}")
        appendLine("Dietary Preference: $dietaryPref")
        appendLine("Nearest Active Kitchen: $kitchenName")
        appendLine("Current Cart: $cartSummary")
        appendLine()
        appendLine("LIVE MENU:")
        appendLine(menuSummary)
        if (historyLines.isNotBlank()) {
          appendLine()
          appendLine("RECENT CHAT:")
          appendLine(historyLines)
        }
        appendLine()
        appendLine("USER MESSAGE: $userMessage")
      }

      val jsonText = runWithFallback { model ->
        val buffer = StringBuilder()
        model.generateContentStream(prompt).collect { chunk ->
          chunk.text?.let { buffer.append(it) }
        }
        buffer.toString()
      }

      if (jsonText.isBlank()) {
        return Result.failure(IllegalStateException("Gemini returned an empty response. Please try again."))
      }

      val obj = JSONObject(jsonText)
      val reply = obj.optString("replyText").ifBlank { "Here are my best picks for your budget!" }
      val newBudget = if (obj.has("updatedBudget") && !obj.isNull("updatedBudget")) {
        obj.optInt("updatedBudget").takeIf { it in 50..50000 }
      } else null
      val newPref = if (obj.has("updatedDietaryPref") && !obj.isNull("updatedDietaryPref")) {
        obj.optString("updatedDietaryPref").takeIf { it in listOf("Any", "Veg", "Non-Veg") }
      } else null
      val recIds = mutableListOf<String>()
      obj.optJSONArray("recommendedItemIds")?.let { arr ->
        for (i in 0 until arr.length()) arr.optString(i).takeIf { it.isNotBlank() }?.let(recIds::add)
      }
      val actions = mutableListOf<AiCartAction>()
      obj.optJSONArray("addToCartActions")?.let { arr ->
        for (i in 0 until arr.length()) {
          val a = arr.optJSONObject(i) ?: continue
          val itemId = a.optString("itemId")
          val qty = a.optInt("quantity", 1).coerceIn(1, 10)
          if (itemId.isNotBlank()) actions.add(AiCartAction(itemId, qty))
        }
      }

      Result.success(
        AiFoodReply(
          replyText = reply,
          updatedBudget = newBudget,
          updatedDietaryPref = newPref,
          recommendedItemIds = recIds,
          addToCartActions = actions,
          clearCart = obj.optBoolean("clearCart", false),
          openCheckout = obj.optBoolean("openCheckout", false),
        )
      )
    } catch (e: TimeoutCancellationException) {
      Log.e(TAG, "Gemini AI timed out after fallback", e)
      Result.failure(Exception("Progy AI timed out. Please try again."))
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      Log.e(TAG, "Gemini AI request failed", e)
      Result.failure(Exception(e.localizedMessage ?: "Progy AI could not respond right now."))
    }
  }
}
