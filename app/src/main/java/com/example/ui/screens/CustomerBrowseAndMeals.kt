package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.*
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.viewmodel.NavaratnaUiState
import com.example.viewmodel.NavaratnaViewModel

@Composable
fun CustomerBrowseScreen(
  uiState: NavaratnaUiState,
  vm: NavaratnaViewModel,
  isExpanded: Boolean,
  modifier: Modifier = Modifier,
) {
  val filteredKitchens = remember(uiState.data.kitchens, uiState.searchQuery, uiState.selectedFilter) {
    val q = uiState.searchQuery.trim().lowercase()
    uiState.data.kitchens.filter { k ->
      val matchQuery = q.isBlank() ||
        k.name.lowercase().contains(q) ||
        k.specialty.lowercase().contains(q) ||
        k.menuItems.any { it.name.lowercase().contains(q) }
      val matchFilter = when (uiState.selectedFilter) {
        "All", "Fresh Vegetables" -> true
        "Top Rated" -> k.rating >= 4.7
        "Fast Delivery" -> k.etaMinutes <= 28
        else -> k.tags.any { it.equals(uiState.selectedFilter, ignoreCase = true) } ||
          k.specialty.contains(uiState.selectedFilter, ignoreCase = true)
      }
      matchQuery && matchFilter
    }
  }

  val showingVeggiesOnly = uiState.selectedFilter == "Fresh Vegetables"

  Row(
    modifier = modifier.fillMaxSize(),
    horizontalArrangement = Arrangement.spacedBy(16.dp),
  ) {
    LazyColumn(
      modifier = Modifier
        .weight(if (isExpanded) 1.55f else 1f)
        .fillMaxHeight(),
      contentPadding = PaddingValues(16.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      // Hero Banner
      item {
        HeroBannerCard(
          onExploreDailyMeals = { vm.setCustomerTab(CustomerTab.DAILY_MEALS) },
          onTrackActiveOrder = { vm.setCustomerTab(CustomerTab.TRACK_TRACE) },
        )
      }

      // Search Bar
      item {
        OutlinedTextField(
          value = uiState.searchQuery,
          onValueChange = { vm.setSearchQuery(it) },
          placeholder = { Text("Search kitchens, biryani, home tiffin, bowls...") },
          leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null, tint = Saffron600) },
          trailingIcon = {
            if (uiState.searchQuery.isNotBlank()) {
              IconButton(onClick = { vm.setSearchQuery("") }) {
                Icon(Icons.Filled.Clear, contentDescription = "Clear search")
              }
            }
          },
          singleLine = true,
          shape = RoundedCornerShape(14.dp),
          colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = PureWhite,
            unfocusedContainerColor = PureWhite,
            focusedBorderColor = Saffron600,
            unfocusedBorderColor = Slate200,
          ),
          modifier = Modifier.fillMaxWidth().testTag("browse_search_input"),
        )
      }

      // Horizontal Filter Chips
      item {
        Row(
          modifier = Modifier.horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          SampleData.browseFilters.forEach { filter ->
            val selected = uiState.selectedFilter == filter
            FilterChip(
              selected = selected,
              onClick = { vm.setFilter(filter) },
              leadingIcon = if (filter == "Fresh Vegetables") {
                { Icon(Icons.Filled.Eco, null, modifier = Modifier.size(16.dp), tint = Emerald600) }
              } else null,
              label = { Text(filter, maxLines = 1) },
              colors = FilterChipDefaults.filterChipColors(
                selectedContainerColor = Saffron600,
                selectedLabelColor = PureWhite,
                containerColor = PureWhite,
              ),
              modifier = Modifier.testTag("filter_chip_${filter.lowercase().replace(" ", "_")}"),
            )
          }
        }
      }

      // Fresh Vegetables Phase 2 Preview (shown prominently when selected or below kitchens)
      if (showingVeggiesOnly) {
        item {
          FreshVegetablesPreviewSection()
        }
      } else {
        item {
          SectionHeader(
            title = "Cloud Kitchens Near You",
            subtitle = "${filteredKitchens.size} kitchen(s) • Sealed & batch-traceable",
          )
        }

        if (filteredKitchens.isEmpty()) {
          item {
            EmptyStateCard(
              icon = Icons.Filled.SearchOff,
              title = "No matching kitchens",
              message = "Try clearing your search or selecting 'All' to explore verified kitchens.",
              ctaLabel = "Reset Filters",
              onCtaClick = {
                vm.setSearchQuery("")
                vm.setFilter("All")
              },
            )
          }
        } else if (isExpanded) {
          items(filteredKitchens.chunked(2)) { pair ->
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
              pair.forEach { kitchen ->
                KitchenCard(
                  kitchen = kitchen,
                  onClick = { vm.openKitchenMenu(kitchen.id) },
                  modifier = Modifier.weight(1f),
                )
              }
              if (pair.size == 1) Spacer(Modifier.weight(1f))
            }
          }
        } else {
          items(filteredKitchens, key = { it.id }) { kitchen ->
            KitchenCard(
              kitchen = kitchen,
              onClick = { vm.openKitchenMenu(kitchen.id) },
            )
          }
        }

        item {
          Spacer(Modifier.height(4.dp))
          FreshVegetablesPreviewSection()
        }
      }

      item { Spacer(Modifier.height(72.dp)) }
    }

    // Side-by-side persistent Cart & Checkout panel on PC / Tablet Expanded layout
    if (isExpanded) {
      Surface(
        color = PureWhite,
        border = BorderStroke(1.dp, Slate200),
        shape = RoundedCornerShape(topStart = 20.dp, bottomStart = 20.dp),
        modifier = Modifier
          .widthIn(min = 320.dp, max = 380.dp)
          .fillMaxHeight(),
      ) {
        LazyColumn(
          contentPadding = PaddingValues(16.dp),
          modifier = Modifier.fillMaxSize(),
        ) {
          item {
            CartCheckoutPanel(
              uiState = uiState,
              vm = vm,
            )
          }
        }
      }
    }
  }
}

@Composable
private fun HeroBannerCard(
  onExploreDailyMeals: () -> Unit,
  onTrackActiveOrder: () -> Unit,
) {
  Box(
    modifier = Modifier
      .fillMaxWidth()
      .heightIn(min = 196.dp)
      .clip(RoundedCornerShape(22.dp)),
  ) {
    Image(
      painter = painterResource(id = R.drawable.img_hero_banner_1797942843174),
      contentDescription = "Progy freshly sealed meals hero banner",
      contentScale = ContentScale.Crop,
      modifier = Modifier.matchParentSize(),
    )
    Box(
      modifier = Modifier
        .matchParentSize()
        .background(
          Brush.horizontalGradient(
            colors = listOf(
              Slate900.copy(alpha = 0.90f),
              Slate900.copy(alpha = 0.65f),
              Color.Transparent,
            ),
          ),
        ),
    )
    Column(
      modifier = Modifier
        .fillMaxWidth(0.86f)
        .padding(18.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      StatusPill(
        text = "50% BREACH PENALTY BACKED",
        containerColor = Emerald500.copy(alpha = 0.25f),
        contentColor = Emerald100,
        icon = Icons.Filled.VerifiedUser,
      )
      Text(
        text = "Contract-Verified Kitchens. Full Meal Traceability. Fair Refunds.",
        style = MaterialTheme.typography.headlineLarge,
        color = PureWhite,
      )
      Text(
        text = "Every order ships with a tamper-evident NV seal, FSSAI batch ID, and chef temp check.",
        style = MaterialTheme.typography.bodySmall,
        color = PureWhite.copy(alpha = 0.85f),
      )
      Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.padding(top = 4.dp),
      ) {
        Button(
          onClick = onExploreDailyMeals,
          colors = ButtonDefaults.buttonColors(containerColor = Saffron600),
          contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
          modifier = Modifier.testTag("hero_daily_meals_button"),
        ) {
          Text("Daily Meals", maxLines = 1)
        }
        OutlinedButton(
          onClick = onTrackActiveOrder,
          border = BorderStroke(1.dp, PureWhite.copy(alpha = 0.7f)),
          colors = ButtonDefaults.outlinedButtonColors(contentColor = PureWhite),
          contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
          modifier = Modifier.testTag("hero_track_order_button"),
        ) {
          Text("Track & Trace", maxLines = 1)
        }
      }
    }
  }
}

@Composable
private fun KitchenCard(
  kitchen: Kitchen,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Surface(
    shape = RoundedCornerShape(18.dp),
    color = PureWhite,
    border = BorderStroke(1.dp, Slate200),
    tonalElevation = 1.dp,
    modifier = modifier
      .fillMaxWidth()
      .clickable(onClick = onClick)
      .testTag("kitchen_card_${kitchen.id}"),
  ) {
    Column {
      Box(modifier = Modifier.fillMaxWidth().height(152.dp)) {
        Image(
          painter = painterResource(id = kitchenDrawableRes(kitchen.imageKey)),
          contentDescription = kitchen.name,
          contentScale = ContentScale.Crop,
          modifier = Modifier.fillMaxSize(),
        )
        Box(
          modifier = Modifier
            .fillMaxSize()
            .background(
              Brush.verticalGradient(
                listOf(Color.Transparent, Slate900.copy(alpha = 0.55f)),
              ),
            ),
        )
        Row(
          modifier = Modifier
            .align(Alignment.TopStart)
            .padding(10.dp),
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          if (kitchen.contractSigned) ContractVerifiedBadge() else UnsignedKitchenBadge()
        }
        Surface(
          shape = RoundedCornerShape(8.dp),
          color = PureWhite.copy(alpha = 0.95f),
          modifier = Modifier.align(Alignment.BottomEnd).padding(10.dp),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(3.dp),
          ) {
            Icon(Icons.Filled.Star, null, tint = Amber500, modifier = Modifier.size(14.dp))
            Text("${kitchen.rating}", style = MaterialTheme.typography.labelLarge, color = Slate900)
          }
        }
      }

      Column(
        modifier = Modifier.padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = kitchen.name,
            style = MaterialTheme.typography.titleLarge,
            color = Slate900,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
          )
          StatusPill(
            text = "${kitchen.etaMinutes} min",
            containerColor = Slate100,
            contentColor = Slate700,
            icon = Icons.Filled.Schedule,
          )
        }
        Text(
          text = kitchen.specialty,
          style = MaterialTheme.typography.bodyMedium,
          color = Slate600,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
          Icon(Icons.Filled.LocationOn, null, tint = Slate400Fallback, modifier = Modifier.size(14.dp))
          Text(
            text = kitchen.pickupAddress,
            style = MaterialTheme.typography.bodySmall,
            color = Slate500,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }
        Row(
          modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          TraceableBatchBadge()
          Text(
            text = "View Menu →",
            style = MaterialTheme.typography.labelLarge,
            color = Saffron600,
          )
        }
      }
    }
  }
}

private val Slate400Fallback = Slate500

@Composable
private fun FreshVegetablesPreviewSection() {
  Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
    SectionHeader(
      title = "Fresh Vegetables",
      subtitle = "Direct farm-to-kitchen bundles with QR harvest tracing",
      action = {
        StatusPill(
          text = "Coming in Phase 2",
          containerColor = Emerald100,
          contentColor = Emerald600,
          icon = Icons.Filled.Eco,
        )
      },
    )

    Row(
      modifier = Modifier.horizontalScroll(rememberScrollState()),
      horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      SampleData.produceBundles.forEach { bundle ->
        Surface(
          shape = RoundedCornerShape(16.dp),
          color = PureWhite,
          border = BorderStroke(1.dp, Emerald100),
          modifier = Modifier.width(260.dp),
        ) {
          Column {
            Box(modifier = Modifier.fillMaxWidth().height(116.dp)) {
              Image(
                painter = painterResource(id = R.drawable.img_fresh_veggies_1797942845329),
                contentDescription = bundle.name,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
              )
              Surface(
                shape = RoundedCornerShape(50),
                color = Emerald600,
                modifier = Modifier.align(Alignment.TopStart).padding(8.dp),
              ) {
                Text(
                  "Phase 2 Preview",
                  style = MaterialTheme.typography.labelSmall,
                  color = PureWhite,
                  modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                )
              }
            }
            Column(
              modifier = Modifier.padding(12.dp),
              verticalArrangement = Arrangement.spacedBy(5.dp),
            ) {
              Text(bundle.name, style = MaterialTheme.typography.titleMedium, color = Slate900, maxLines = 1, overflow = TextOverflow.Ellipsis)
              Text("${bundle.weight} • Est. ₹${bundle.estimatePrice}", style = MaterialTheme.typography.labelLarge, color = Saffron700)
              StatusPill(
                text = bundle.farmSource,
                containerColor = Emerald50,
                contentColor = Emerald600,
                icon = Icons.Filled.Agriculture,
              )
              Text(bundle.harvestNote, style = MaterialTheme.typography.bodySmall, color = Slate600)
              Text(
                bundle.items.take(4).joinToString(" • "),
                style = MaterialTheme.typography.labelSmall,
                color = Slate500,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
              )
            }
          }
        }
      }
    }
  }
}

@Composable
fun CustomerDailyMealsScreen(
  uiState: NavaratnaUiState,
  vm: NavaratnaViewModel,
  modifier: Modifier = Modifier,
) {
  var selectedMealType by remember { mutableStateOf("Lunch") }
  var selectedDuration by remember { mutableStateOf("14-day") }
  var selectedTimeSlot by remember { mutableStateOf("12:30 PM – 1:15 PM") }
  val selectedAddress = uiState.selectedAddress

  val timeSlots = listOf("8:00 AM – 8:45 AM", "12:30 PM – 1:15 PM", "7:30 PM – 8:15 PM")

  LazyColumn(
    modifier = modifier.fillMaxSize(),
    contentPadding = PaddingValues(16.dp),
    verticalArrangement = Arrangement.spacedBy(14.dp),
  ) {
    item {
      SectionHeader(
        title = "Daily Meal Subscriptions",
        subtitle = "Fixed-slot tiffins from contract-verified kitchens. Pause tomorrow anytime.",
        action = { DailyMealBadge() },
      )
    }

    // Active Subscriptions
    if (uiState.data.subscriptions.isNotEmpty()) {
      item {
        Text("Your Active Plans", style = MaterialTheme.typography.titleLarge, color = Slate900)
      }
      items(uiState.data.subscriptions, key = { it.id }) { sub ->
        val isActive = sub.status == SubscriptionStatus.ACTIVE
        Surface(
          shape = RoundedCornerShape(16.dp),
          color = if (isActive) Amber50 else PureWhite,
          border = BorderStroke(1.dp, if (isActive) Amber500 else Slate200),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Column(modifier = Modifier.weight(1f)) {
                Text(sub.planName, style = MaterialTheme.typography.titleLarge, color = Slate900)
                Text("${sub.kitchenName} • ${sub.mealType} • ${sub.durationLabel}", style = MaterialTheme.typography.bodySmall, color = Slate600)
              }
              StatusPill(
                text = sub.status.label,
                containerColor = if (isActive) Emerald100 else Slate200,
                contentColor = if (isActive) Emerald600 else Slate700,
              )
            }
            Text("Slot: ${sub.timeSlot}  |  ₹${sub.pricePerMeal}/meal", style = MaterialTheme.typography.labelLarge, color = Slate800)
            Text("Deliver to: ${sub.deliveryAddress}", style = MaterialTheme.typography.bodySmall, color = Slate600)

            // Upcoming weekly schedule chips
            Row(
              modifier = Modifier.horizontalScroll(rememberScrollState()),
              horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              sub.upcomingDates.forEachIndexed { idx, d ->
                Surface(
                  shape = RoundedCornerShape(8.dp),
                  color = if (idx == 0 && !isActive) Crimson50 else PureWhite,
                  border = BorderStroke(1.dp, if (idx == 0 && !isActive) Crimson100 else Slate200),
                ) {
                  Text(
                    text = if (idx == 0 && !isActive) "$d (Paused)" else d,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (idx == 0 && !isActive) Crimson700 else Slate700,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                  )
                }
              }
            }

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.End,
            ) {
              OutlinedButton(
                onClick = { vm.toggleSubscriptionStatus(sub.id) },
                modifier = Modifier.testTag("toggle_sub_${sub.id}"),
              ) {
                Icon(
                  imageVector = if (isActive) Icons.Filled.PauseCircle else Icons.Filled.PlayCircle,
                  contentDescription = null,
                  modifier = Modifier.size(18.dp),
                )
                Spacer(Modifier.width(6.dp))
                Text(if (isActive) "Pause Tomorrow" else "Resume Tomorrow")
              }
            }
          }
        }
      }
    }

    // Plan Configurator
    item {
      Surface(
        shape = RoundedCornerShape(16.dp),
        color = PureWhite,
        border = BorderStroke(1.dp, Slate200),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
          Text("Configure Your Plan", style = MaterialTheme.typography.titleLarge, color = Slate900)
          Text("Meal Type", style = MaterialTheme.typography.labelLarge, color = Slate700)
          Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("Lunch", "Dinner", "Both").forEach { mt ->
              FilterChip(
                selected = selectedMealType == mt,
                onClick = { selectedMealType = mt },
                label = { Text(mt) },
              )
            }
          }
          Text("Duration", style = MaterialTheme.typography.labelLarge, color = Slate700)
          Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("5-day", "14-day", "30-day").forEach { dur ->
              FilterChip(
                selected = selectedDuration == dur,
                onClick = { selectedDuration = dur },
                label = { Text(dur) },
              )
            }
          }
          Text("Time Slot", style = MaterialTheme.typography.labelLarge, color = Slate700)
          Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            timeSlots.forEach { slot ->
              FilterChip(
                selected = selectedTimeSlot == slot,
                onClick = { selectedTimeSlot = slot },
                label = { Text(slot) },
              )
            }
          }
          Text(
            "Address: ${selectedAddress?.let { "${it.label} — ${it.formatted()}" } ?: "Select an address"}",
            style = MaterialTheme.typography.bodySmall,
            color = Slate600,
          )
        }
      }
    }

    // Curated Templates
    item {
      Text("Choose a Meal Box", style = MaterialTheme.typography.titleLarge, color = Slate900)
    }
    items(SampleData.dailyMealTemplates, key = { it.id }) { tpl ->
      Surface(
        shape = RoundedCornerShape(16.dp),
        color = PureWhite,
        border = BorderStroke(1.dp, Slate200),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top,
          ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
              Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                VegIndicator(isVeg = tpl.isVeg)
                Text(tpl.calories, style = MaterialTheme.typography.labelMedium, color = Emerald600)
              }
              Text(tpl.title, style = MaterialTheme.typography.titleLarge, color = Slate900)
              Text(tpl.kitchenName, style = MaterialTheme.typography.labelMedium, color = Saffron700)
            }
            Column(horizontalAlignment = Alignment.End) {
              Text("₹${tpl.pricePerMeal}", style = MaterialTheme.typography.headlineMedium, color = Slate900)
              Text("per meal", style = MaterialTheme.typography.bodySmall, color = Slate500)
            }
          }
          Text(tpl.subtitle, style = MaterialTheme.typography.bodySmall, color = Slate600)
          Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            tpl.highlights.forEach { h ->
              StatusPill(text = h, containerColor = Slate100, contentColor = Slate700)
            }
          }
          Button(
            onClick = {
              if (selectedAddress != null) {
                vm.createSubscription(tpl, selectedMealType, selectedDuration, selectedTimeSlot, selectedAddress)
              } else {
                vm.setAddressDialogVisible(true)
              }
            },
            modifier = Modifier.fillMaxWidth().testTag("subscribe_${tpl.id}"),
          ) {
            Icon(Icons.Filled.CalendarMonth, null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text("Subscribe ($selectedMealType • $selectedDuration)")
          }
        }
      }
    }

    item { Spacer(Modifier.height(72.dp)) }
  }
}
