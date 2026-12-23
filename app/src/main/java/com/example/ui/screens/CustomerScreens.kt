package com.example.ui.screens

import android.Manifest
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.*
import com.example.notifications.OrderNotificationHelper
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.viewmodel.ProgyViewModel
import kotlinx.coroutines.launch
import kotlin.math.roundToLong

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CustomerDashboard(
  vm: ProgyViewModel,
  profile: UserProfile,
  onToggleLanguage: () -> Unit = {},
  onSignOut: () -> Unit,
) {
  val lang = com.example.i18n.LocalAppLanguage.current
  val s = com.example.i18n.LocalProgyStrings.current
  val kitchensState by vm.kitchens.collectAsStateWithLifecycle()
  val allKitchens = (kitchensState as? UiState.Success)?.data.orEmpty()
  val branches by vm.branches.collectAsStateWithLifecycle()
  val appConfig by vm.appConfig.collectAsStateWithLifecycle()
  val activeBranchId by vm.activeBranchId.collectAsStateWithLifecycle()
  val localMultiBranch by vm.localMultiBranchOverride.collectAsStateWithLifecycle()
  val multiBranchEnabled = localMultiBranch ?: profile.multiBranchEnabled ?: appConfig.multiBranchEnabled
  val activeBranch = remember(branches, activeBranchId) {
    branches.firstOrNull { it.id == activeBranchId && it.active }
  }
  val branchScopedKitchens = remember(allKitchens, multiBranchEnabled, activeBranch) {
    if (multiBranchEnabled && activeBranch != null) {
      val scoped = allKitchens.filter { it.branchId == activeBranch.id }
      scoped.ifEmpty { allKitchens }
    } else allKitchens
  }
  val addresses by vm.addresses.collectAsStateWithLifecycle()
  val selectedAddressId by vm.selectedAddressId.collectAsStateWithLifecycle()
  val cart by vm.cart.collectAsStateWithLifecycle()
  val orders by vm.customerOrders.collectAsStateWithLifecycle()
  val disputes by vm.customerDisputes.collectAsStateWithLifecycle()
  val subscriptions by vm.customerSubscriptions.collectAsStateWithLifecycle()
  val menuState by vm.selectedKitchenMenu.collectAsStateWithLifecycle()
  val menuItems = (menuState as? UiState.Success)?.data.orEmpty()
  val busy by vm.busy.collectAsStateWithLifecycle()

  val activeAddress = remember(addresses, selectedAddressId) {
    addresses.firstOrNull { it.id == selectedAddressId } ?: addresses.firstOrNull()
  }

  // Always auto-route orders to the NEAREST active contract-signed company kitchen (scoped to active branch when ON)!
  val nearestResult = remember(branchScopedKitchens, activeAddress) {
    val lat = activeAddress?.latitude ?: GeoRouting.areaPresets.first().lat
    val lng = activeAddress?.longitude ?: GeoRouting.areaPresets.first().lng
    GeoRouting.findNearestKitchen(branchScopedKitchens, lat, lng)
  }

  LaunchedEffect(nearestResult?.kitchen?.id) {
    vm.selectKitchen(nearestResult?.kitchen?.id)
  }

  val context = LocalContext.current
  val notifLauncher = rememberLauncherForActivityResult(
    ActivityResultContracts.RequestPermission()
  ) { }

  LaunchedEffect(Unit) {
    OrderNotificationHelper.ensureChannel(context)
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
      notifLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
    }
  }

  val aiMessages by vm.aiMessages.collectAsStateWithLifecycle()
  val aiLoading by vm.aiLoading.collectAsStateWithLifecycle()
  val aiError by vm.aiError.collectAsStateWithLifecycle()

  // Trigger real local notification whenever an order status advances or refund resolves
  val lastStatuses = remember { mutableStateMapOf<String, String>() }
  LaunchedEffect(orders) {
    orders.forEach { o ->
      val prev = lastStatuses[o.id]
      if (prev != null && prev != o.status) {
        OrderNotificationHelper.showUpdate(
          context,
          o.id.hashCode(),
          "Progy Order: ${o.parsedStatus.label}",
          "${o.kitchenName} • Seal: ${o.tamperSealCode}",
        )
      }
      lastStatuses[o.id] = o.status
    }
  }
  val lastDisputeStatuses = remember { mutableStateMapOf<String, String>() }
  LaunchedEffect(disputes) {
    disputes.forEach { d ->
      val prev = lastDisputeStatuses[d.id]
      if (prev != null && prev != d.status) {
        OrderNotificationHelper.showUpdate(
          context,
          d.id.hashCode(),
          if (d.status == "VERIFIED_BREACH") "Refund Approved (₹${d.penaltyAmount})" else "Refund Claim Updated",
          d.resolutionNote,
        )
      }
      lastDisputeStatuses[d.id] = d.status
    }
  }

  var tab by remember { mutableIntStateOf(0) }
  var searchQuery by remember { mutableStateOf("") }
  var dietaryFilter by remember { mutableStateOf("All") } // All, Veg, Non-Veg
  var specialsOnly by remember { mutableStateOf(false) }
  var dispatchMode by remember { mutableStateOf("ON_DEMAND") } // ON_DEMAND | SCHEDULED_LUNCH
  var scheduledSlot by remember { mutableStateOf(ProgyContracts.scheduledLunchSlots.first()) }
  var showCartSheet by remember { mutableStateOf(false) }
  var showAiSheet by remember { mutableStateOf(false) }
  var showAddressDialog by remember { mutableStateOf(false) }
  var ratingOrder by remember { mutableStateOf<OrderDoc?>(null) }
  var disputeOrder by remember { mutableStateOf<OrderDoc?>(null) }

  val filteredMenu = remember(menuItems, searchQuery, dietaryFilter, specialsOnly) {
    menuItems.filter { item ->
      item.available &&
        (dietaryFilter == "All" || (dietaryFilter == "Veg" && item.veg) || (dietaryFilter == "Non-Veg" && !item.veg)) &&
        (!specialsOnly || item.dailySpecial) &&
        (searchQuery.isBlank() ||
          item.name.contains(searchQuery, ignoreCase = true) ||
          item.category.contains(searchQuery, ignoreCase = true) ||
          item.description.contains(searchQuery, ignoreCase = true))
    }
  }

  Scaffold(
    topBar = {
      ProgyTopBar(
        profile = profile,
        subtitle = activeAddress?.let { "${it.label} • ${it.area}" } ?: "Add delivery address",
        cartCount = cart.sumOf { it.quantity },
        onCartClick = { showCartSheet = true },
        onToggleLanguage = onToggleLanguage,
        onSignOut = onSignOut,
      )
    },
    containerColor = WarmCanvas,
    bottomBar = {
      NavigationBar(containerColor = PureWhite) {
        NavigationBarItem(selected = tab == 0, onClick = { tab = 0 }, icon = { Icon(Icons.Filled.Restaurant, contentDescription = s.tabFood) }, label = { Text(s.tabFood) })
        NavigationBarItem(selected = tab == 1, onClick = { tab = 1 }, icon = { Icon(Icons.Filled.CalendarMonth, contentDescription = s.tabMeals) }, label = { Text(s.tabMeals) })
        NavigationBarItem(selected = tab == 2, onClick = { tab = 2 }, icon = { Icon(Icons.Filled.QrCode2, contentDescription = s.tabTrack) }, label = { Text(s.tabTrack) })
        NavigationBarItem(selected = tab == 3, onClick = { tab = 3 }, icon = { Icon(Icons.Filled.Person, contentDescription = s.tabAccount) }, label = { Text(s.tabAccount) })
      }
    },
    floatingActionButton = {
      if (tab == 0 && cart.isNotEmpty()) {
        val total = cart.sumOf { it.item.price * it.quantity }
        ExtendedFloatingActionButton(
          onClick = { showCartSheet = true },
          icon = { Icon(Icons.Filled.ShoppingBag, contentDescription = null) },
          text = { Text("${cart.sumOf { it.quantity }} item • ₹$total") },
          containerColor = Saffron600,
          contentColor = PureWhite,
          modifier = Modifier.testTag("customer_cart_fab"),
        )
      }
    },
  ) { innerPadding ->
    LazyColumn(
      modifier = Modifier.fillMaxSize().padding(innerPadding),
      contentPadding = PaddingValues(16.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      when (tab) {
        0 -> {
          // Swiggy/Zomato Style Hero Banner
          item {
            Box(modifier = Modifier.fillMaxWidth().height(164.dp).clip(RoundedCornerShape(20.dp))) {
              Image(
                painter = painterResource(id = R.drawable.img_hero_banner_1797942843174),
                contentDescription = "Freshly cooked Progy food from nearest company kitchen",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
              )
              Box(
                modifier = Modifier.fillMaxSize().background(
                  Brush.verticalGradient(listOf(Color.Black.copy(alpha = 0.2f), Color.Black.copy(alpha = 0.78f)))
                )
              )
              Column(
                modifier = Modifier.align(Alignment.BottomStart).padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
              ) {
                StatusPill("AUTO NEAREST KITCHEN", Saffron600, PureWhite, Icons.Filled.LocationOn)
                Text(
                  text = nearestResult?.kitchen?.name ?: "No nearby kitchen live yet",
                  style = MaterialTheme.typography.headlineSmall,
                  color = PureWhite,
                  fontWeight = FontWeight.Bold,
                )
                Text(
                  text = nearestResult?.let {
                    "${it.distanceKm} km away • ~${it.kitchen.etaMinutes} min • Contract Verified"
                  } ?: "Add your address or wait for a company kitchen to open.",
                  style = MaterialTheme.typography.bodySmall,
                  color = PureWhite.copy(alpha = 0.9f),
                )
              }
            }
          }

          // Announcement Banner (Editable by Owner)
          if (appConfig.announcementBanner.isNotBlank()) {
            item {
              Surface(
                shape = RoundedCornerShape(12.dp),
                color = Saffron50,
                border = BorderStroke(1.dp, Saffron500),
                modifier = Modifier.fillMaxWidth(),
              ) {
                Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                  Icon(Icons.Filled.Campaign, contentDescription = null, tint = Saffron600, modifier = Modifier.size(18.dp))
                  Text(appConfig.announcementBanner, style = MaterialTheme.typography.bodySmall, color = Saffron700, fontWeight = FontWeight.SemiBold)
                }
              }
            }
          }

          // Multi-Branch Switcher (visible when Multi-Branch System is ON)
          if (multiBranchEnabled && branches.any { it.active }) {
            item {
              Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.horizontalScroll(rememberScrollState()),
              ) {
                FilterChip(
                  selected = activeBranch == null,
                  onClick = { vm.selectBranch(null) },
                  label = { Text("All Branches") },
                  leadingIcon = { Icon(Icons.Filled.AccountTree, contentDescription = null, modifier = Modifier.size(16.dp)) },
                )
                branches.filter { it.active }.forEach { br ->
                  FilterChip(
                    selected = activeBranch?.id == br.id,
                    onClick = { vm.selectBranch(br.id) },
                    label = { Text("${br.name} (${br.code})") },
                  )
                }
              }
            }
          }

          // Address Bar
          item {
            Surface(
              shape = RoundedCornerShape(14.dp),
              color = PureWhite,
              border = BorderStroke(1.dp, Slate200),
              modifier = Modifier.fillMaxWidth(),
            ) {
              Row(
                modifier = Modifier.padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
              ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.weight(1f)) {
                  Icon(Icons.Filled.MyLocation, contentDescription = null, tint = Saffron600)
                  Column {
                    Text(activeAddress?.label ?: "No delivery address saved", style = MaterialTheme.typography.titleSmall, color = Slate900)
                    Text(activeAddress?.fullFormatted ?: "Add an address so we route to your nearest kitchen", style = MaterialTheme.typography.bodySmall, color = Slate600)
                  }
                }
                TextButton(onClick = { showAddressDialog = true }) {
                  Text(if (activeAddress == null) "Add" else "Change")
                }
              }
            }
          }

          // Logistics & Heat Guarantee Toggle (Dual-Mode Dispatch)
          item {
            Surface(
              shape = RoundedCornerShape(16.dp),
              color = PureWhite,
              border = BorderStroke(1.dp, Slate200),
              modifier = Modifier.fillMaxWidth().testTag("dispatch_mode_card"),
            ) {
              Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(s.dispatchModeTitle, style = MaterialTheme.typography.titleSmall, color = Slate900, fontWeight = FontWeight.Bold)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                  FilterChip(
                    selected = dispatchMode == "ON_DEMAND",
                    onClick = { dispatchMode = "ON_DEMAND" },
                    label = { Text(s.modeOnDemand) },
                    leadingIcon = { Icon(Icons.Filled.Bolt, contentDescription = null, modifier = Modifier.size(16.dp)) },
                    modifier = Modifier.testTag("mode_on_demand_chip"),
                  )
                  FilterChip(
                    selected = dispatchMode == "SCHEDULED_LUNCH",
                    onClick = { dispatchMode = "SCHEDULED_LUNCH" },
                    label = { Text(s.modeScheduled) },
                    leadingIcon = { Icon(Icons.Filled.LocalFireDepartment, contentDescription = null, modifier = Modifier.size(16.dp)) },
                    modifier = Modifier.testTag("mode_scheduled_lunch_chip"),
                  )
                }
                Text(
                  text = if (dispatchMode == "ON_DEMAND") s.modeOnDemandSub else s.modeScheduledSub,
                  style = MaterialTheme.typography.bodySmall,
                  color = Slate600,
                )
                if (dispatchMode == "ON_DEMAND" && nearestResult != null && nearestResult.distanceKm > appConfig.onDemandMaxKm) {
                  Surface(color = Amber50, shape = RoundedCornerShape(10.dp), border = BorderStroke(1.dp, Amber500)) {
                    Text(s.zoneWarning, style = MaterialTheme.typography.labelSmall, color = Amber600, modifier = Modifier.padding(8.dp))
                  }
                }
                if (dispatchMode == "SCHEDULED_LUNCH") {
                  Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.horizontalScroll(rememberScrollState())) {
                    ProgyContracts.scheduledLunchSlots.forEach { slot ->
                      FilterChip(selected = scheduledSlot == slot, onClick = { scheduledSlot = slot }, label = { Text(slot) })
                    }
                  }
                }
              }
            }
          }

          // Ask Gemini AI Concierge Card (Isolated Discovery Layer)
          item {
            Surface(
              shape = RoundedCornerShape(16.dp),
              color = Saffron50,
              border = BorderStroke(1.5.dp, Saffron500),
              onClick = { showAiSheet = true },
              modifier = Modifier.fillMaxWidth().testTag("open_gemini_ai_card"),
            ) {
              Row(
                modifier = Modifier.padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
              ) {
                Box(
                  modifier = Modifier.size(42.dp).clip(RoundedCornerShape(12.dp)).background(Saffron600),
                  contentAlignment = Alignment.Center,
                ) {
                  Icon(Icons.Filled.AutoAwesome, contentDescription = "Gemini AI", tint = PureWhite)
                }
                Column(modifier = Modifier.weight(1f)) {
                  Text(s.askConciergeTitle, style = MaterialTheme.typography.titleMedium, color = Saffron700, fontWeight = FontWeight.Bold)
                  Text(
                    profile.preferredBudget?.let { "Saved budget: ₹$it • ${s.askConciergeHint}" } ?: s.askConciergeHint,
                    style = MaterialTheme.typography.bodySmall,
                    color = Slate700,
                  )
                }
                Icon(Icons.Filled.ChevronRight, contentDescription = null, tint = Saffron700)
              }
            }
          }

          // Search Bar
          item {
            OutlinedTextField(
              value = searchQuery,
              onValueChange = { searchQuery = it },
              placeholder = { Text(s.searchPlaceholder) },
              leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
              trailingIcon = {
                if (searchQuery.isNotBlank()) {
                  IconButton(onClick = { searchQuery = "" }) {
                    Icon(Icons.Filled.Clear, contentDescription = "Clear search")
                  }
                }
              },
              singleLine = true,
              shape = RoundedCornerShape(14.dp),
              modifier = Modifier.fillMaxWidth().testTag("menu_search_input"),
            )
          }

          // Dietary Filter Chips
          item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.horizontalScroll(rememberScrollState())) {
              listOf("All", "Veg", "Non-Veg").forEach { df ->
                FilterChip(
                  selected = dietaryFilter == df,
                  onClick = { dietaryFilter = df },
                  label = { Text(when (df) { "Veg" -> s.filterVeg; "Non-Veg" -> s.filterNonVeg; else -> s.filterAll }) },
                  leadingIcon = if (df == "Veg") {
                    { Icon(Icons.Filled.Eco, contentDescription = null, modifier = Modifier.size(16.dp)) }
                  } else null,
                )
              }
              FilterChip(
                selected = specialsOnly,
                onClick = { specialsOnly = !specialsOnly },
                label = { Text(s.filterSpecials) },
                leadingIcon = { Icon(Icons.Filled.LocalFireDepartment, contentDescription = null, modifier = Modifier.size(16.dp)) },
              )
              if (nearestResult != null) {
                ContractVerifiedBadge()
              }
            }
          }

          item {
            SectionHeader(
              title = s.todaysMenuTitle,
              subtitle = nearestResult?.let { "Served from nearest kitchen (${it.distanceKm} km)" } ?: "Waiting for kitchen menus",
            )
          }

          if (nearestResult == null) {
            item {
              EmptyStateCard(
                icon = Icons.Filled.SoupKitchen,
                title = "No Active Kitchen Nearby",
                message = "Progy automatically routes orders to the nearest contract-verified company kitchen. Check back once a kitchen registers and activates in your city.",
              )
            }
          } else if (filteredMenu.isEmpty()) {
            item {
              EmptyStateCard(
                icon = Icons.Filled.RestaurantMenu,
                title = "Menu Updating Soon",
                message = "${nearestResult.kitchen.name} hasn't posted matching dishes for today yet.",
              )
            }
          } else {
            items(filteredMenu, key = { it.id }) { item ->
              val qty = cart.firstOrNull { it.item.id == item.id }?.quantity ?: 0
              CustomerDishCard(
                item = item,
                qtyInCart = qty,
                onAdd = { vm.addToCart(item, nearestResult.kitchen) },
                onDelta = { vm.updateCartQty(item.id, it) },
              )
            }
          }

          // Phase 2 Fresh Vegetables Preview
          item {
            Spacer(Modifier.height(6.dp))
            SectionHeader("Phase 2: Fresh Vegetables", "Direct farm-to-kitchen morning harvest preview")
          }
          item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.horizontalScroll(rememberScrollState())) {
              ProgyContracts.phase2Vegetables.forEach { (name, price, src) ->
                Surface(
                  shape = RoundedCornerShape(14.dp),
                  color = Emerald50,
                  border = BorderStroke(1.dp, Emerald100),
                  modifier = Modifier.width(170.dp),
                ) {
                  Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    StatusPill("Coming Soon", Emerald100, Emerald600)
                    Text(name, style = MaterialTheme.typography.titleSmall, color = Slate900)
                    Text(price, style = MaterialTheme.typography.labelLarge, color = Emerald600, fontWeight = FontWeight.Bold)
                    Text(src, style = MaterialTheme.typography.labelSmall, color = Slate600)
                  }
                }
              }
            }
          }
        }

        1 -> {
          item { SectionHeader("Daily Meal Subscriptions", "Fixed-time home tiffins from your nearest kitchen") }
          val nk = nearestResult?.kitchen
          if (nk == null) {
            item {
              EmptyStateCard(Icons.Filled.CalendarMonth, "Add a kitchen first", "Daily tiffin plans activate once a company kitchen is live in your area.")
            }
          } else {
            val plans = listOf(
              Triple("Home Tiffin Express", 149L, "5-day"),
              Triple("Office Lunch Pro", 169L, "14-day"),
              Triple("Monthly Wellness Plan", 139L, "30-day"),
            )
            items(plans) { (planName, price, dur) ->
              Surface(
                shape = RoundedCornerShape(16.dp),
                color = PureWhite,
                border = BorderStroke(1.dp, Amber100),
                modifier = Modifier.fillMaxWidth(),
              ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                  Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(planName, style = MaterialTheme.typography.titleMedium, color = Slate900)
                    DailyMealBadge()
                  }
                  Text("₹$price / meal • $dur • Auto-routed to ${nk.name}", style = MaterialTheme.typography.bodySmall, color = Slate600)
                  Button(
                    onClick = {
                      val addrText = activeAddress?.fullFormatted ?: run {
                        showAddressDialog = true
                        vm.toast("Add a delivery address first")
                        return@Button
                      }
                      vm.subscribeDailyMeal(nk, planName, price, "Lunch", dur, "12:30 PM - 1:15 PM", addrText)
                    },
                    modifier = Modifier.fillMaxWidth(),
                  ) {
                    Text("Subscribe ($dur)")
                  }
                }
              }
            }
          }
          if (subscriptions.isNotEmpty()) {
            item { Text("My Active Plans", style = MaterialTheme.typography.titleLarge, color = Slate900) }
            items(subscriptions, key = { it.id }) { sub ->
              Surface(
                shape = RoundedCornerShape(14.dp),
                color = PureWhite,
                border = BorderStroke(1.dp, Slate200),
                modifier = Modifier.fillMaxWidth(),
              ) {
                Row(
                  modifier = Modifier.padding(14.dp),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  Column(modifier = Modifier.weight(1f)) {
                    Text(sub.planName, style = MaterialTheme.typography.titleSmall, color = Slate900)
                    Text("${sub.kitchenName} • ${sub.durationLabel}", style = MaterialTheme.typography.bodySmall, color = Slate600)
                  }
                  OutlinedButton(onClick = { vm.toggleSubscription(sub.id, sub.status) }) {
                    Text(if (sub.status == "ACTIVE") "Pause" else "Resume")
                  }
                }
              }
            }
          }
        }

        2 -> {
          item { SectionHeader("Live Order Tracker & QR Passport", "Batch verification & tamper-evident seal status") }
          if (orders.isEmpty()) {
            item {
              EmptyStateCard(Icons.Filled.QrCode2, "No orders to track yet", "Place your first order from the Food tab to track it step-by-step with its Meal Passport QR.")
            }
          } else {
            items(orders, key = { it.id }) { order ->
              CustomerOrderTrackCard(
                order = order,
                onRate = { ratingOrder = order },
                onDispute = { disputeOrder = order },
              )
            }
          }
        }

        3 -> {
          item {
            Surface(
              shape = RoundedCornerShape(18.dp),
              color = PureWhite,
              border = BorderStroke(1.dp, Slate200),
              modifier = Modifier.fillMaxWidth(),
            ) {
              Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(profile.displayName, style = MaterialTheme.typography.titleLarge, color = Slate900)
                Text("${profile.email} • ${profile.phone}", style = MaterialTheme.typography.bodySmall, color = Slate600)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                  StatusPill("Customer Account (Locked)", Slate100, Slate700, Icons.Filled.Lock)
                  if (orders.any { it.isRated }) TrustBadge()
                  if (profile.progyNetworkOptIn) StatusPill("Progy Network", Emerald100, Emerald600, Icons.Filled.VerifiedUser)
                }
              }
            }
          }
          // Progy Network Membership Opt-In
          item {
            Surface(
              shape = RoundedCornerShape(16.dp),
              color = if (profile.progyNetworkOptIn) Emerald50 else PureWhite,
              border = BorderStroke(1.dp, if (profile.progyNetworkOptIn) Emerald500 else Slate200),
              modifier = Modifier.fillMaxWidth(),
            ) {
              Row(
                modifier = Modifier.padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
              ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                  Text(s.networkOptInTitle, style = MaterialTheme.typography.titleSmall, color = Slate900, fontWeight = FontWeight.Bold)
                  Text(s.networkOptInDesc, style = MaterialTheme.typography.bodySmall, color = Slate600)
                }
                Switch(
                  checked = profile.progyNetworkOptIn,
                  onCheckedChange = { vm.updateNetworkOptIn(it) },
                  modifier = Modifier.testTag("progy_network_optin_switch"),
                )
              }
            }
          }
          item {
            SectionHeader(
              title = "Saved Addresses (${addresses.size})",
              subtitle = "Used for automatic nearest-kitchen routing",
              action = { TextButton(onClick = { showAddressDialog = true }) { Text("+ Add") } },
            )
          }
          items(addresses, key = { it.id }) { addr ->
            Surface(
              shape = RoundedCornerShape(14.dp),
              color = PureWhite,
              border = BorderStroke(if (activeAddress?.id == addr.id) 1.5.dp else 1.dp, if (activeAddress?.id == addr.id) Saffron600 else Slate200),
              modifier = Modifier.fillMaxWidth(),
            ) {
              Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                  Text(addr.label, style = MaterialTheme.typography.titleSmall, color = Slate900)
                  Text(addr.fullFormatted, style = MaterialTheme.typography.bodySmall, color = Slate600)
                }
                TextButton(onClick = { vm.selectAddress(addr.id) }) { Text("Use") }
                IconButton(onClick = { vm.deleteAddress(addr.id) }) {
                  Icon(Icons.Filled.DeleteOutline, contentDescription = "Delete address", tint = Crimson600)
                }
              }
            }
          }
          if (disputes.isNotEmpty()) {
            item { Text("My Quality Return Claims", style = MaterialTheme.typography.titleLarge, color = Slate900) }
            items(disputes, key = { it.id }) { d ->
              Surface(shape = RoundedCornerShape(14.dp), color = PureWhite, border = BorderStroke(1.dp, Slate200), modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(12.dp)) {
                  Text("${d.status} • ₹${d.penaltyAmount} penalty claim", style = MaterialTheme.typography.titleSmall, color = Slate900)
                  Text(d.reason, style = MaterialTheme.typography.bodySmall, color = Slate600)
                }
              }
            }
          }
        }
      }
      item { Spacer(Modifier.height(72.dp)) }
    }
  }

  if (showCartSheet) {
    ModalBottomSheet(onDismissRequest = { showCartSheet = false }, containerColor = PureWhite) {
      CheckoutSheetContent(
        cart = cart,
        routedKitchen = nearestResult,
        activeAddress = activeAddress,
        defaultPhone = profile.phone,
        dispatchMode = dispatchMode,
        scheduledSlot = scheduledSlot,
        appConfig = appConfig,
        busy = busy,
        onAddAddress = { showCartSheet = false; showAddressDialog = true },
        onDelta = vm::updateCartQty,
        onPlaceOrder = { phone, paymentMethod ->
          val nk = nearestResult ?: return@CheckoutSheetContent
          val addr = activeAddress ?: return@CheckoutSheetContent
          vm.placeOrder(profile, nk.kitchen, nk.distanceKm, phone, paymentMethod, addr, dispatchMode, scheduledSlot) {
            showCartSheet = false
            tab = 2
          }
        },
      )
    }
  }

  if (showAddressDialog) {
    AddAddressDialog(
      busy = busy,
      onDismiss = { showAddressDialog = false },
      onSave = { label, street, landmark, area, pin, lat, lng ->
        vm.saveAddress(label, street, landmark, area, pin, lat, lng) {
          showAddressDialog = false
        }
      },
    )
  }

  ratingOrder?.let { ord ->
    RateOrderDialog(
      order = ord,
      busy = busy,
      onDismiss = { ratingOrder = null },
      onSubmit = { f, s, sp, c ->
        val kitchen = allKitchens.firstOrNull { it.id == ord.kitchenId }
        vm.submitRating(ord, kitchen, f, s, sp, c) { ratingOrder = null }
      },
    )
  }

  if (showAiSheet) {
    ModalBottomSheet(onDismissRequest = { showAiSheet = false }, containerColor = PureWhite) {
      AiFoodAssistantSheet(
        profile = profile,
        kitchen = nearestResult?.kitchen,
        dispatchModeLabel = if (dispatchMode == "SCHEDULED_LUNCH") "Lunch • $scheduledSlot" else "On-Demand Foil ≤3.5km",
        messages = aiMessages,
        loading = aiLoading,
        errorText = aiError,
        onSend = { text ->
          vm.askProgyAi(
            userMessage = text,
            profile = profile,
            languageCode = lang.code,
            dispatchMode = if (dispatchMode == "SCHEDULED_LUNCH") "SCHEDULED_LUNCH ($scheduledSlot, thermal bag)" else "ON_DEMAND (food-grade foil wrap, ≤${appConfig.onDemandMaxKm} km zone)",
            areaLabel = activeAddress?.area ?: nearestResult?.kitchen?.area ?: "Odisha / Eastern India",
            kitchen = nearestResult?.kitchen,
            menuItems = menuItems,
            multiBranchEnabled = multiBranchEnabled,
            activeBranch = activeBranch,
          ) {
            showAiSheet = false
            showCartSheet = true
          }
        },
        onAddItem = { dish ->
          nearestResult?.kitchen?.let { vm.addToCart(dish, it) }
        },
        onSaveQuickBudget = { b -> vm.updateBudgetAndDiet(b, null) },
        onClearChat = { vm.clearConciergeChat() },
        onDismiss = { showAiSheet = false },
      )
    }
  }

  disputeOrder?.let { ord ->
    FileDisputeDialog(
      order = ord,
      busy = busy,
      onDismiss = { disputeOrder = null },
      onSubmit = { reason, details, proofBase64 ->
        vm.fileDispute(ord, reason, details, proofBase64) { disputeOrder = null }
      },
    )
  }
}

@Composable
private fun CustomerDishCard(
  item: MenuItemDoc,
  qtyInCart: Int,
  onAdd: () -> Unit,
  onDelta: (Int) -> Unit,
) {
  Surface(
    shape = RoundedCornerShape(16.dp),
    color = PureWhite,
    border = BorderStroke(1.dp, if (item.dailySpecial) Amber500 else Slate200),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Row(modifier = Modifier.padding(14.dp), horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
      Image(
        painter = painterResource(
          id = if (item.category.contains("Biryani", ignoreCase = true)) {
            R.drawable.img_royal_biryani_1797942844291
          } else R.drawable.img_home_tiffin_1797942843157
        ),
        contentDescription = item.name,
        contentScale = ContentScale.Crop,
        modifier = Modifier.size(84.dp).clip(RoundedCornerShape(14.dp)),
      )
      Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          VegIndicator(item.veg)
          if (item.dailySpecial) StatusPill("Special", Amber100, Amber600)
          if (item.stockCount in 1..10) StatusPill("${item.stockCount} left", Crimson50, Crimson600)
        }
        Text(item.name, style = MaterialTheme.typography.titleMedium, color = Slate900)
        if (item.description.isNotBlank()) {
          Text(item.description, style = MaterialTheme.typography.bodySmall, color = Slate600, maxLines = 2)
        }
        Text("Batch: ${item.fssaiBatchId} • ${item.chefName}", style = MaterialTheme.typography.labelSmall, color = Emerald600)
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text("₹${item.price}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = Slate900)
          if (qtyInCart == 0) {
            Button(
              onClick = onAdd,
              contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
              shape = RoundedCornerShape(10.dp),
            ) { Text("ADD") }
          } else {
            Row(verticalAlignment = Alignment.CenterVertically) {
              IconButton(onClick = { onDelta(-1) }) { Icon(Icons.Filled.RemoveCircleOutline, contentDescription = "Decrease quantity", tint = Saffron600) }
              Text("$qtyInCart", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
              IconButton(onClick = { onDelta(1) }) { Icon(Icons.Filled.AddCircleOutline, contentDescription = "Increase quantity", tint = Saffron600) }
            }
          }
        }
      }
    }
  }
}

@Composable
private fun CustomerOrderTrackCard(
  order: OrderDoc,
  onRate: () -> Unit,
  onDispute: () -> Unit,
) {
  val status = order.parsedStatus
  val progress = ((status.stepIndex + 1) / 7f).coerceIn(0.1f, 1f)
  Surface(
    shape = RoundedCornerShape(18.dp),
    color = PureWhite,
    border = BorderStroke(1.dp, Slate200),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Column(modifier = Modifier.weight(1f)) {
          Text(order.kitchenName, style = MaterialTheme.typography.titleMedium, color = Slate900)
          Text("${order.distanceKm} km • ${order.paymentMethod} • ₹${order.total}", style = MaterialTheme.typography.bodySmall, color = Slate600)
        }
        StatusPill(status.label, Saffron50, Saffron700)
      }
      LinearProgressIndicator(
        progress = { progress },
        modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)),
        color = Saffron600,
        trackColor = Saffron100,
      )
      Text(order.itemNames.joinToString(", "), style = MaterialTheme.typography.bodyMedium, color = Slate800)

      // QR Meal Passport Row
      Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
        SimulatedQrCode(seed = "${order.id}-${order.tamperSealCode}", modifier = Modifier.size(72.dp))
        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
          Text("QR Meal Passport", style = MaterialTheme.typography.titleSmall, color = Slate900)
          Text("Batch ID: ${order.batchId}", style = MaterialTheme.typography.bodySmall, color = Slate600)
          Text("Temp Check: ${order.tempCheck}", style = MaterialTheme.typography.bodySmall, color = Slate600)
          Text(
            text = if (order.sealVerified) "Seal ${order.tamperSealCode} Verified ✓" else "Seal: ${order.tamperSealCode}",
            style = MaterialTheme.typography.labelMedium,
            color = if (order.sealVerified) Emerald600 else Amber600,
          )
        }
      }

      val ctx = LocalContext.current
      Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.horizontalScroll(rememberScrollState())) {
        if (order.isScheduledLunch) {
          StatusPill("THERMAL BAG PRIORITY ${order.scheduledSlot?.let { "• $it" }.orEmpty()}", Amber100, Amber600, Icons.Filled.LocalFireDepartment)
        } else {
          StatusPill("ON-DEMAND • FOIL WRAP", SkyInfoContainer, SkyInfo, Icons.Filled.Bolt)
        }
      }

      // Live Route Map Links & Masked Calling (Privacy-safe, zero API keys needed)
      Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.horizontalScroll(rememberScrollState())) {
        OutlinedButton(
          onClick = {
            val dest = if (order.dropOffLat != 0.0 && order.dropOffLng != 0.0) {
              "${order.dropOffLat},${order.dropOffLng}"
            } else Uri.encode(order.dropOffAddress)
            val uri = Uri.parse("https://www.google.com/maps/dir/?api=1&destination=$dest")
            runCatching { ctx.startActivity(Intent(Intent.ACTION_VIEW, uri)) }
              .onFailure { Toast.makeText(ctx, "No maps app found", Toast.LENGTH_SHORT).show() }
          },
          contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
          modifier = Modifier.testTag("track_google_maps_btn"),
        ) {
          Icon(Icons.Filled.Map, contentDescription = null, modifier = Modifier.size(16.dp))
          Spacer(Modifier.width(4.dp))
          Text("Google Maps", style = MaterialTheme.typography.labelSmall)
        }
        OutlinedButton(
          onClick = {
            val dest = if (order.dropOffLat != 0.0 && order.dropOffLng != 0.0) {
              "${order.dropOffLat},${order.dropOffLng}"
            } else Uri.encode(order.dropOffAddress)
            val uri = Uri.parse("https://maps.mapmyindia.com/@$dest,15z")
            runCatching { ctx.startActivity(Intent(Intent.ACTION_VIEW, uri)) }
              .onFailure { Toast.makeText(ctx, "Unable to open MapmyIndia", Toast.LENGTH_SHORT).show() }
          },
          contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
          modifier = Modifier.testTag("track_mapmyindia_btn"),
        ) {
          Icon(Icons.Filled.Route, contentDescription = null, modifier = Modifier.size(16.dp))
          Spacer(Modifier.width(4.dp))
          Text("MapmyIndia", style = MaterialTheme.typography.labelSmall)
        }
        OutlinedButton(
          onClick = {
            val pin = (order.id.hashCode() and 0x7FFFFFFF) % 9000 + 1000
            Toast.makeText(ctx, "Masked Call Relay Active • PIN #$pin (numbers stay private)", Toast.LENGTH_LONG).show()
          },
          contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
          modifier = Modifier.testTag("track_masked_call_btn"),
        ) {
          Icon(Icons.Filled.PhoneInTalk, contentDescription = null, modifier = Modifier.size(16.dp))
          Spacer(Modifier.width(4.dp))
          Text("Masked Call", style = MaterialTheme.typography.labelSmall)
        }
      }

      if (status == OrderStatus.DELIVERED) {
        val s = com.example.i18n.LocalProgyStrings.current
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          if (!order.isRated) {
            Button(onClick = onRate, modifier = Modifier.weight(1f)) { Text("Rate & Badge") }
          } else {
            TrustBadge()
          }
          OutlinedButton(
            onClick = onDispute,
            colors = ButtonDefaults.outlinedButtonColors(contentColor = Crimson600),
          ) { Text(s.reportIssue) }
        }
      }
    }
  }
}

@Composable
private fun CheckoutSheetContent(
  cart: List<CartEntry>,
  routedKitchen: NearestKitchenResult?,
  activeAddress: AddressDoc?,
  defaultPhone: String,
  dispatchMode: String,
  scheduledSlot: String,
  appConfig: AppConfigDoc,
  busy: Boolean,
  onAddAddress: () -> Unit,
  onDelta: (String, Int) -> Unit,
  onPlaceOrder: (String, String) -> Unit,
) {
  val s = com.example.i18n.LocalProgyStrings.current
  var phone by remember { mutableStateOf(defaultPhone) }
  var paymentMethod by remember { mutableStateOf(ProgyContracts.paymentMethods.first()) }

  val subtotal = cart.sumOf { it.item.price * it.quantity }
  val deliveryFee = if (subtotal >= appConfig.freeDeliveryThreshold || subtotal == 0L) 0L else appConfig.defaultDeliveryFee
  val gst = (subtotal * (appConfig.gstPercent / 100.0)).roundToLong()
  val total = subtotal + deliveryFee + gst

  Column(
    modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp, vertical = 8.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    Text(s.checkoutTitle, style = MaterialTheme.typography.headlineSmall, color = Slate900)
    StatusPill(
      text = if (dispatchMode == "SCHEDULED_LUNCH") "Thermal Priority • $scheduledSlot" else "On-Demand • Food-Grade Foil Wrap (≤3.5km)",
      containerColor = if (dispatchMode == "SCHEDULED_LUNCH") Amber100 else SkyInfoContainer,
      contentColor = if (dispatchMode == "SCHEDULED_LUNCH") Amber600 else SkyInfo,
      icon = if (dispatchMode == "SCHEDULED_LUNCH") Icons.Filled.LocalFireDepartment else Icons.Filled.Bolt,
    )
    if (routedKitchen != null) {
      Surface(color = Emerald50, shape = RoundedCornerShape(12.dp), border = BorderStroke(1.dp, Emerald100), modifier = Modifier.fillMaxWidth()) {
        Row(modifier = Modifier.padding(10.dp), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
          Icon(Icons.Filled.LocationOn, contentDescription = null, tint = Emerald600)
          Text("Auto-routed to ${routedKitchen.kitchen.name} (${routedKitchen.distanceKm} km away)", style = MaterialTheme.typography.bodySmall, color = Emerald600, fontWeight = FontWeight.SemiBold)
        }
      }
    }
    cart.forEach { entry ->
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Text("${entry.item.name} (₹${entry.item.price})", style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
        Row(verticalAlignment = Alignment.CenterVertically) {
          IconButton(onClick = { onDelta(entry.item.id, -1) }) { Icon(Icons.Filled.Remove, contentDescription = "Remove one") }
          Text("${entry.quantity}")
          IconButton(onClick = { onDelta(entry.item.id, 1) }) { Icon(Icons.Filled.Add, contentDescription = "Add one") }
        }
      }
    }
    if (activeAddress == null) {
      OutlinedButton(onClick = onAddAddress, modifier = Modifier.fillMaxWidth()) { Text("Add Delivery Address to Checkout") }
    } else {
      Text("Delivering to: ${activeAddress.fullFormatted}", style = MaterialTheme.typography.bodySmall, color = Slate700)
    }
  var selectedUpiApp by remember { mutableStateOf(ProgyContracts.upiApps.first()) }
  val freeThreshold = appConfig.freeDeliveryThreshold.coerceAtLeast(1L)
  val remainingForFree = (freeThreshold - subtotal).coerceAtLeast(0L)
  val freeProgress = (subtotal.toFloat() / freeThreshold.toFloat()).coerceIn(0f, 1f)

    // Free Delivery Threshold Bar
    Surface(
      color = if (remainingForFree == 0L) Emerald50 else Saffron50,
      shape = RoundedCornerShape(12.dp),
      border = BorderStroke(1.dp, if (remainingForFree == 0L) Emerald100 else Saffron500),
      modifier = Modifier.fillMaxWidth(),
    ) {
      Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
          text = if (remainingForFree == 0L) "FREE Delivery unlocked on this order!" else "Add ₹$remainingForFree more for FREE delivery",
          style = MaterialTheme.typography.labelMedium,
          fontWeight = FontWeight.Bold,
          color = if (remainingForFree == 0L) Emerald600 else Saffron700,
        )
        LinearProgressIndicator(
          progress = { freeProgress },
          modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp)),
          color = if (remainingForFree == 0L) Emerald600 else Saffron600,
          trackColor = Slate200,
        )
      }
    }

    OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("Contact Phone") }, singleLine = true, modifier = Modifier.fillMaxWidth())
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.horizontalScroll(rememberScrollState())) {
      ProgyContracts.paymentMethods.forEach { m ->
        FilterChip(selected = paymentMethod == m, onClick = { paymentMethod = m }, label = { Text(m) })
      }
    }
    if (paymentMethod.contains("UPI", ignoreCase = true)) {
      Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.horizontalScroll(rememberScrollState())) {
        ProgyContracts.upiApps.forEach { app ->
          FilterChip(
            selected = selectedUpiApp == app,
            onClick = { selectedUpiApp = app },
            label = { Text(app) },
            leadingIcon = if (selectedUpiApp == app) {
              { Icon(Icons.Filled.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp)) }
            } else null,
          )
        }
      }
    }
    HorizontalDivider()
    // Fee Transparency Trust Badge Card
    Surface(
      color = Emerald50,
      shape = RoundedCornerShape(12.dp),
      border = BorderStroke(1.dp, Emerald100),
      modifier = Modifier.fillMaxWidth(),
    ) {
      Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          Icon(Icons.Filled.VerifiedUser, contentDescription = null, tint = Emerald600, modifier = Modifier.size(16.dp))
          Text("100% Fee Transparency • No Hidden Charges", style = MaterialTheme.typography.labelLarge, color = Emerald600, fontWeight = FontWeight.Bold)
        }
        Text("Subtotal: ₹$subtotal • Packaging Fee: ₹0 • Delivery: ${if (deliveryFee == 0L) "FREE" else "₹$deliveryFee"} • GST (${appConfig.gstPercent}%): ₹$gst", style = MaterialTheme.typography.bodySmall, color = Slate700)
        Text("Payments: Mock UPI/Card for instant testing or Cash on Delivery.", style = MaterialTheme.typography.labelSmall, color = Slate600)
      }
    }
    Text("Total Payable: ₹$total", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = Slate900)
    Button(
      onClick = { onPlaceOrder(phone, paymentMethod) },
      enabled = cart.isNotEmpty() && routedKitchen != null && activeAddress != null && !busy,
      modifier = Modifier.fillMaxWidth().height(52.dp).testTag("place_order_button"),
    ) {
      if (busy) CircularProgressIndicator(modifier = Modifier.size(20.dp), color = PureWhite, strokeWidth = 2.dp)
      else Text("Place Order • ₹$total", fontWeight = FontWeight.Bold)
    }
    Spacer(Modifier.height(24.dp))
  }
}

@Composable
private fun AddAddressDialog(
  busy: Boolean,
  onDismiss: () -> Unit,
  onSave: (String, String, String, String, String, Double, Double) -> Unit,
) {
  var label by remember { mutableStateOf("Home") }
  var street by remember { mutableStateOf("") }
  var landmark by remember { mutableStateOf("") }
  var area by remember { mutableStateOf(GeoRouting.areaPresets.first().area) }
  var pinCode by remember { mutableStateOf(GeoRouting.areaPresets.first().pinCode) }

  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text("Add Delivery Address") },
    text = {
      Column(modifier = Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedTextField(value = label, onValueChange = { label = it }, label = { Text("Label (Home / Office)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = street, onValueChange = { street = it }, label = { Text("Flat / House / Street") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = landmark, onValueChange = { landmark = it }, label = { Text("Landmark (optional)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
        Text("Quick Area Preset (for distance routing)", style = MaterialTheme.typography.labelMedium)
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.horizontalScroll(rememberScrollState())) {
          GeoRouting.areaPresets.forEach { p ->
            FilterChip(selected = pinCode == p.pinCode, onClick = { area = p.area; pinCode = p.pinCode }, label = { Text(p.area.substringBefore(",")) })
          }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          OutlinedTextField(value = area, onValueChange = { area = it }, label = { Text("Area") }, singleLine = true, modifier = Modifier.weight(1f))
          OutlinedTextField(value = pinCode, onValueChange = { pinCode = it }, label = { Text("PIN") }, singleLine = true, modifier = Modifier.width(100.dp))
        }
      }
    },
    confirmButton = {
      Button(
        onClick = {
          val (lat, lng) = GeoRouting.coordsForPinOrArea(pinCode, area)
          onSave(label, street, landmark, area, pinCode, lat, lng)
        },
        enabled = !busy,
      ) { Text("Save Address") }
    },
    dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
  )
}

@Composable
private fun RateOrderDialog(
  order: OrderDoc,
  busy: Boolean,
  onDismiss: () -> Unit,
  onSubmit: (Int, Int, Int, String) -> Unit,
) {
  var food by remember { mutableIntStateOf(5) }
  var seal by remember { mutableIntStateOf(5) }
  var speed by remember { mutableIntStateOf(5) }
  var comment by remember { mutableStateOf("") }
  val selectedTags = remember { mutableStateListOf<String>() }

  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text("Rate ${order.kitchenName}") },
    text = {
      Column(modifier = Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        StarRatingRow("Food Freshness", food) { food = it }
        StarRatingRow("Tamper Seal", seal) { seal = it }
        StarRatingRow("Delivery Speed", speed) { speed = it }
        Text("Quick Feedback Tags", style = MaterialTheme.typography.labelMedium, color = Slate700)
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.horizontalScroll(rememberScrollState())) {
          ProgyContracts.quickRatingTags.forEach { tag ->
            val sel = selectedTags.contains(tag)
            FilterChip(
              selected = sel,
              onClick = { if (sel) selectedTags.remove(tag) else selectedTags.add(tag) },
              label = { Text(tag) },
            )
          }
        }
        OutlinedTextField(value = comment, onValueChange = { comment = it }, label = { Text("Optional review") }, modifier = Modifier.fillMaxWidth())
      }
    },
    confirmButton = {
      Button(
        onClick = {
          val merged = buildString {
            if (selectedTags.isNotEmpty()) append("[${selectedTags.joinToString(", ")}] ")
            append(comment.trim())
          }.trim().take(240)
          onSubmit(food, seal, speed, merged)
        },
        enabled = !busy,
      ) { Text("Submit Rating") }
    },
    dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
  )
}

@Composable
private fun FileDisputeDialog(
  order: OrderDoc,
  busy: Boolean,
  onDismiss: () -> Unit,
  onSubmit: (reason: String, details: String, proofImageBase64: String) -> Unit,
) {
  val context = LocalContext.current
  val scope = rememberCoroutineScope()
  var selectedReason by remember { mutableStateOf(ProgyContracts.strictRefundReasons.first()) }
  var details by remember { mutableStateOf("") }
  var proofBase64 by remember { mutableStateOf<String?>(null) }
  var compressing by remember { mutableStateOf(false) }
  var confirmed by remember { mutableStateOf(false) }

  val picker = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.PickVisualMedia()
  ) { uri ->
    if (uri != null) {
      compressing = true
      scope.launch {
        proofBase64 = compressProofPhotoToBase64(context, uri)
        compressing = false
      }
    }
  }

  val s = com.example.i18n.LocalProgyStrings.current
  val estimatedCashback = (order.total / 2L).coerceAtLeast(1L)

  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text(s.disputeTitle) },
    text = {
      Column(
        modifier = Modifier.verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Surface(color = Crimson50, shape = RoundedCornerShape(10.dp), border = BorderStroke(1.dp, Crimson100)) {
          Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(s.disputePolicy, style = MaterialTheme.typography.bodySmall, color = Crimson700)
            Text("Estimated 50% Cashback from Kitchen Ledger: ₹$estimatedCashback", style = MaterialTheme.typography.labelMedium, color = Emerald600, fontWeight = FontWeight.Bold)
          }
        }

        Text("Select Verifiable Error", style = MaterialTheme.typography.labelLarge)
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.horizontalScroll(rememberScrollState())) {
          ProgyContracts.strictRefundReasons.forEach { r ->
            FilterChip(
              selected = selectedReason == r,
              onClick = { selectedReason = r },
              label = { Text(r) },
            )
          }
        }

        OutlinedTextField(
          value = details,
          onValueChange = { details = it },
          label = { Text("Extra details (e.g. oiliness / missing item)") },
          modifier = Modifier.fillMaxWidth(),
        )

        // Zero-permission Android Photo Picker
        OutlinedButton(
          onClick = {
            picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
          },
          modifier = Modifier.fillMaxWidth().testTag("pick_refund_photo_button"),
        ) {
          Icon(Icons.Filled.PhotoCamera, contentDescription = null, modifier = Modifier.size(18.dp))
          Spacer(Modifier.width(8.dp))
          Text(
            when {
              compressing -> "Processing photo…"
              proofBase64 != null -> "Photo Attached ✓ (Tap to change)"
              else -> s.attachPhotoProof
            }
          )
        }

        proofBase64?.let { b64 ->
          Base64ProofImage(
            base64 = b64,
            contentDescription = "Uploaded refund proof photo",
            modifier = Modifier.fillMaxWidth().height(150.dp).clip(RoundedCornerShape(12.dp)),
          )
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
          Checkbox(checked = confirmed, onCheckedChange = { confirmed = it })
          Text("I confirm this photo is genuine & triggers the 50% liability claim.", style = MaterialTheme.typography.bodySmall)
        }
      }
    },
    confirmButton = {
      Button(
        onClick = {
          proofBase64?.let { onSubmit(selectedReason, details, it) }
        },
        enabled = confirmed && !compressing && proofBase64 != null && !busy,
        colors = ButtonDefaults.buttonColors(containerColor = Crimson600),
        modifier = Modifier.testTag("submit_refund_button"),
      ) { Text(s.submitClaim) }
    },
    dismissButton = { TextButton(onClick = onDismiss) { Text(s.cancel) } },
  )
}
