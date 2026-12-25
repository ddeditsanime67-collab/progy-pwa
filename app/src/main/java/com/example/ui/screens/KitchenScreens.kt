package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.*
import com.example.i18n.LocalProgyStrings
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.viewmodel.ProgyViewModel
import kotlinx.coroutines.launch

@Composable
fun KitchenDashboard(
  vm: ProgyViewModel,
  profile: UserProfile,
  onToggleLanguage: () -> Unit = {},
  onSignOut: () -> Unit,
) {
  val s = LocalProgyStrings.current
  val kitchensState by vm.kitchens.collectAsStateWithLifecycle()
  val allKitchens = (kitchensState as? UiState.Success)?.data.orEmpty()
  val myKitchen = remember(allKitchens, profile) {
    allKitchens.firstOrNull { it.ownerUid == profile.userId || (!profile.kitchenId.isNullOrBlank() && it.id == profile.kitchenId) }
  }
  val orders by vm.kitchenOrders.collectAsStateWithLifecycle()
  val disputes by vm.kitchenDisputes.collectAsStateWithLifecycle()
  val subscriptions by vm.kitchenSubscriptions.collectAsStateWithLifecycle()
  val menuState by vm.selectedKitchenMenu.collectAsStateWithLifecycle()
  val menuItems = (menuState as? UiState.Success)?.data.orEmpty()
  val branches by vm.branches.collectAsStateWithLifecycle()
  val busy by vm.busy.collectAsStateWithLifecycle()

  LaunchedEffect(myKitchen?.id) {
    if (myKitchen != null) vm.selectKitchen(myKitchen.id)
  }

  var tab by remember { mutableIntStateOf(0) }
  var showKitchenForm by remember { mutableStateOf(false) }
  var showJobDialog by remember { mutableStateOf(false) }
  var showMenuForm by remember { mutableStateOf(false) }
  var editingMenuItem by remember { mutableStateOf<MenuItemDoc?>(null) }
  var sealingOrder by remember { mutableStateOf<OrderDoc?>(null) }

  Scaffold(
    topBar = {
      ProgyTopBar(
        profile = profile,
        subtitle = myKitchen?.name ?: s.registerKitchenTitle,
        onToggleLanguage = onToggleLanguage,
        onSignOut = onSignOut,
      )
    },
    containerColor = WarmCanvas,
    bottomBar = {
      NavigationBar(containerColor = PureWhite) {
        NavigationBarItem(selected = tab == 0, onClick = { tab = 0 }, icon = { Icon(Icons.Filled.RestaurantMenu, contentDescription = s.kTabMenu) }, label = { Text(s.kTabMenu) })
        NavigationBarItem(selected = tab == 1, onClick = { tab = 1 }, icon = { Icon(Icons.Filled.ReceiptLong, contentDescription = s.kTabOrders) }, label = { Text(s.kTabOrders) })
        NavigationBarItem(selected = tab == 2, onClick = { tab = 2 }, icon = { Icon(Icons.Filled.AccountBalanceWallet, contentDescription = s.kTabLedger) }, label = { Text(s.kTabLedger) })
        NavigationBarItem(selected = tab == 3, onClick = { tab = 3 }, icon = { Icon(Icons.Filled.Storefront, contentDescription = s.kTabKitchen) }, label = { Text(s.kTabKitchen) })
        NavigationBarItem(selected = tab == 4, onClick = { tab = 4 }, icon = { Icon(Icons.Filled.Campaign, contentDescription = "Hub") }, label = { Text("Hub") })
      }
    },
    floatingActionButton = {
      if (tab == 0 && myKitchen != null) {
        ExtendedFloatingActionButton(
          onClick = { editingMenuItem = null; showMenuForm = true },
          icon = { Icon(Icons.Filled.Add, contentDescription = null) },
          text = { Text(s.addDailyFood) },
          containerColor = Saffron600,
          contentColor = PureWhite,
          modifier = Modifier.testTag("kitchen_add_food_fab"),
        )
      }
    },
  ) { innerPadding ->
    if (tab == 4) {
      KitchenHubContent(
        vm = vm,
        profile = profile,
        myKitchen = myKitchen,
        modifier = Modifier.padding(innerPadding),
      )
    } else if (myKitchen == null) {
      Column(
        modifier = Modifier.fillMaxSize().padding(innerPadding).verticalScroll(rememberScrollState()).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
      ) {
        EmptyStateCard(
          icon = Icons.Filled.SoupKitchen,
          title = "Register Your Cloud Kitchen",
          message = "Complete your kitchen details, pin code coordinates (for automatic nearest-kitchen routing), and sign the Progy Quality Assurance Contract (includes 50% quality breach penalty clause).",
          ctaLabel = "Complete Onboarding & Contract",
          onCtaClick = { showKitchenForm = true },
        )
        OutlinedButton(
          onClick = { showJobDialog = true },
          modifier = Modifier.fillMaxWidth().height(48.dp).testTag("kitchen_onboarding_job_btn"),
        ) {
          Icon(Icons.Filled.WorkOutline, contentDescription = null, modifier = Modifier.size(18.dp))
          Spacer(Modifier.width(8.dp))
          Text("Job Application (Upload FSSAI & Contract)")
        }
        ContractClauseCard(ProgyContracts.KITCHEN_CONTRACT_TITLE, ProgyContracts.KITCHEN_CONTRACT_CLAUSES)
      }
    } else {
      LazyColumn(
        modifier = Modifier.fillMaxSize().padding(innerPadding),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        when (tab) {
          0 -> {
            item {
              SectionHeader(
                title = "Daily Food & Menu (${menuItems.size})",
                subtitle = "${menuItems.count { it.dailySpecial }} today's specials • ${menuItems.count { it.available }} in stock",
              )
            }
            if (menuItems.isEmpty()) {
              item {
                EmptyStateCard(
                  icon = Icons.Filled.RestaurantMenu,
                  title = "Your menu is empty",
                  message = "Add today's freshly cooked dishes, specials, pricing, stock count, and FSSAI batch trace info so nearby customers can order right away.",
                  ctaLabel = "Add First Dish",
                  onCtaClick = { editingMenuItem = null; showMenuForm = true },
                )
              }
            } else {
              items(menuItems, key = { it.id }) { item ->
                MenuManageCard(
                  item = item,
                  onToggleAvailable = { vm.toggleMenuItemAvailable(myKitchen.id, item.id, it) },
                  onToggleSpecial = { vm.toggleMenuItemSpecial(myKitchen.id, item.id, it) },
                  onRefreshToday = { vm.refreshMenuItemForToday(myKitchen.id, item.id) },
                  onEdit = { editingMenuItem = item; showMenuForm = true },
                  onDelete = { vm.deleteMenuItem(myKitchen.id, item.id) },
                )
              }
            }
          }

          1 -> {
            item {
              SectionHeader(
                title = "Kitchen Order Queue",
                subtitle = "${orders.count { it.parsedStatus.stepIndex < 4 }} active to prepare & seal",
              )
            }
            if (orders.isEmpty()) {
              item {
                EmptyStateCard(
                  Icons.Filled.ReceiptLong,
                  "No orders yet",
                  "Orders automatically routed to ${myKitchen.name} will appear here in real time.",
                )
              }
            } else {
              items(orders, key = { it.id }) { order ->
                KitchenOrderCard(
                  order = order,
                  onAdvance = { nextStatus ->
                    if (nextStatus == OrderStatus.READY_FOR_PICKUP || nextStatus == OrderStatus.QUALITY_CHECKED) {
                      sealingOrder = order
                    } else {
                      vm.advanceKitchenOrder(order.id, nextStatus, order.batchId, order.tempCheck, order.tamperSealCode)
                    }
                  },
                )
              }
            }
            if (subscriptions.isNotEmpty()) {
              item {
                Spacer(Modifier.height(6.dp))
                Text("Daily Meal Subscriptions (${subscriptions.size})", style = MaterialTheme.typography.titleLarge, color = Slate900)
              }
              items(subscriptions, key = { it.id }) { sub ->
                Surface(
                  shape = RoundedCornerShape(14.dp),
                  color = Amber50,
                  border = BorderStroke(1.dp, Amber100),
                  modifier = Modifier.fillMaxWidth(),
                ) {
                  Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("${sub.planName} • ${sub.mealType} (${sub.durationLabel})", style = MaterialTheme.typography.titleSmall, color = Slate900)
                    Text("${sub.timeSlot} • ${sub.deliveryAddress}", style = MaterialTheme.typography.bodySmall, color = Slate700)
                    StatusPill(sub.status, if (sub.status == "ACTIVE") Emerald100 else Slate100, if (sub.status == "ACTIVE") Emerald600 else Slate600)
                  }
                }
              }
            }
          }

          2 -> {
            val gross = orders.sumOf { it.subtotal }
            val penaltyTotal = disputes.filter { it.status == "VERIFIED_BREACH" }.sumOf { it.penaltyAmount }
            val net = (gross - penaltyTotal).coerceAtLeast(0L)
            item {
              SectionHeader("Payout & 50% Penalty Ledger", "Transparent contract-verified earnings")
            }
            item {
              Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                MetricStatCard("Gross Sales", "₹$gross", Emerald600, Icons.Filled.TrendingUp, Modifier.weight(1f))
                MetricStatCard("Penalties", "₹$penaltyTotal", Crimson600, Icons.Filled.Warning, Modifier.weight(1f))
              }
            }
            item {
              MetricStatCard("Net Kitchen Payout", "₹$net", Saffron600, Icons.Filled.AccountBalanceWallet, Modifier.fillMaxWidth(), "${orders.size} total orders")
            }
            if (disputes.isEmpty()) {
              item {
                EmptyStateCard(Icons.Filled.Verified, "Zero quality breaches", "Maintain accurate batch checks and tamper seals to keep 100% of your payouts.")
              }
            } else {
              items(disputes, key = { it.id }) { d ->
                Surface(
                  shape = RoundedCornerShape(14.dp),
                  color = PureWhite,
                  border = BorderStroke(1.dp, if (d.status == "VERIFIED_BREACH") Crimson100 else Slate200),
                  modifier = Modifier.fillMaxWidth(),
                ) {
                  Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                      Text("Claim • ${d.status}", style = MaterialTheme.typography.titleSmall, color = if (d.status == "VERIFIED_BREACH") Crimson600 else Slate900)
                      Text("₹${d.penaltyAmount}", style = MaterialTheme.typography.titleSmall, color = Crimson600, fontWeight = FontWeight.Bold)
                    }
                    Text(d.reason, style = MaterialTheme.typography.bodySmall, color = Slate700)
                    Text(d.resolutionNote, style = MaterialTheme.typography.bodySmall, color = Slate500)
                  }
                }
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
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                  Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                      Text(myKitchen.name, style = MaterialTheme.typography.titleLarge, color = Slate900)
                      Text("${myKitchen.area} • PIN ${myKitchen.pinCode}", style = MaterialTheme.typography.bodySmall, color = Slate600)
                    }
                    Switch(checked = myKitchen.active, onCheckedChange = { vm.toggleKitchenActive(myKitchen.id, it) })
                  }
                  ContractVerifiedBadge()
                  StatusPill(
                    text = "FSSAI Audit: ${myKitchen.fssaiVerifiedStatus}",
                    containerColor = when (myKitchen.fssaiVerifiedStatus) {
                      "VERIFIED" -> Emerald100
                      "FLAGGED" -> Crimson100
                      else -> Amber100
                    },
                    contentColor = when (myKitchen.fssaiVerifiedStatus) {
                      "VERIFIED" -> Emerald600
                      "FLAGGED" -> Crimson700
                      else -> Amber600
                    },
                  )
                  Text("Specialty: ${myKitchen.specialty}", style = MaterialTheme.typography.bodyMedium, color = Slate700)
                  Text("FSSAI/Hygiene ID: ${myKitchen.hygieneId}", style = MaterialTheme.typography.bodySmall, color = Slate600)
                  if (!myKitchen.fssaiCertBase64.isNullOrBlank()) {
                    Base64ProofImage(
                      base64 = myKitchen.fssaiCertBase64,
                      contentDescription = "Uploaded FSSAI certificate",
                      modifier = Modifier.fillMaxWidth().height(120.dp).clip(RoundedCornerShape(12.dp)),
                    )
                  }
                  Text("Pickup: ${myKitchen.pickupAddress}", style = MaterialTheme.typography.bodySmall, color = Slate600)
                  Text("Coordinates: ${myKitchen.latitude}, ${myKitchen.longitude}", style = MaterialTheme.typography.bodySmall, color = Slate500)
                  Text("Signed by: ${myKitchen.signature}", style = MaterialTheme.typography.labelMedium, color = Emerald600)
                  OutlinedButton(onClick = { showKitchenForm = true }) {
                    Icon(Icons.Filled.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Edit Kitchen & FSSAI")
                  }
                  Button(
                    onClick = { showJobDialog = true },
                    modifier = Modifier.fillMaxWidth().testTag("kitchen_profile_job_btn"),
                  ) {
                    Icon(Icons.Filled.WorkOutline, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Job: Upload FSSAI & Contract Paper")
                  }
                }
              }
            }
            item {
              ContractClauseCard(ProgyContracts.KITCHEN_CONTRACT_TITLE, ProgyContracts.KITCHEN_CONTRACT_CLAUSES)
            }
          }
        }
        item { Spacer(Modifier.height(72.dp)) }
      }
    }
  }

  if (showKitchenForm) {
    KitchenFormDialog(
      existing = myKitchen,
      ownerUid = profile.userId,
      branches = branches,
      busy = busy,
      onDismiss = { showKitchenForm = false },
      onSave = { name, ownerName, phone, hygiene, addr, area, pin, lat, lng, spec, sig, eta, active, fssaiCert, branchId ->
        vm.saveKitchen(myKitchen?.id, profile.userId, name, ownerName, phone, hygiene, addr, area, pin, lat, lng, spec, sig, eta, active, fssaiCert, branchId) {
          showKitchenForm = false
        }
      },
    )
  }

  if (showJobDialog) {
    JobApplicationDialog(
      profile = profile,
      defaultRole = "KITCHEN",
      busy = busy,
      onDismiss = { showJobDialog = false },
      onSubmit = { name, phone, role, fssaiCode, fssaiPhoto, contractPhoto, agreed50, notes ->
        vm.submitJobApplication(profile, name, phone, role, fssaiCode, fssaiPhoto, contractPhoto, agreed50, notes) {
          showJobDialog = false
        }
      },
    )
  }

  if (showMenuForm && myKitchen != null) {
    MenuItemFormDialog(
      existing = editingMenuItem,
      defaultDate = vm.todayLabel(),
      defaultChef = myKitchen.ownerName,
      busy = busy,
      onDismiss = { showMenuForm = false },
      onSave = { name, desc, price, veg, cat, prep, src, chef, batch, avail, special, date, stock ->
        vm.saveMenuItem(
          myKitchen.id, myKitchen.ownerUid, editingMenuItem?.id,
          name, desc, price, veg, cat, prep, src, chef, batch, avail, special, date, stock,
          branchId = myKitchen.branchId,
        ) {
          showMenuForm = false
        }
      },
    )
  }

  sealingOrder?.let { ord ->
    SealAndTempDialog(
      order = ord,
      busy = busy,
      onDismiss = { sealingOrder = null },
      onConfirm = { batch, temp, sealCode, foilVerified ->
        vm.advanceKitchenOrder(ord.id, OrderStatus.READY_FOR_PICKUP, batch, temp, sealCode, foilVerified) {
          sealingOrder = null
        }
      },
    )
  }
}

@Composable
fun MenuManageCard(
  item: MenuItemDoc,
  onToggleAvailable: (Boolean) -> Unit,
  onEdit: () -> Unit,
  onDelete: () -> Unit,
  onToggleSpecial: ((Boolean) -> Unit)? = null,
  onRefreshToday: (() -> Unit)? = null,
) {
  Surface(
    shape = RoundedCornerShape(16.dp),
    color = PureWhite,
    border = BorderStroke(1.dp, if (item.dailySpecial) Amber500 else Slate200),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
      Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.weight(1f)) {
          VegIndicator(item.veg)
          Column {
            Text(item.name, style = MaterialTheme.typography.titleMedium, color = Slate900)
            Text("₹${item.price} • ${item.category} • ${item.prepTimeMinutes}m", style = MaterialTheme.typography.bodySmall, color = Slate600)
          }
        }
        Switch(checked = item.available, onCheckedChange = onToggleAvailable)
      }
      if (item.description.isNotBlank()) {
        Text(item.description, style = MaterialTheme.typography.bodySmall, color = Slate700)
      }
      Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.horizontalScroll(rememberScrollState())) {
        if (item.dailySpecial) {
          DailyMealBadge()
        }
        StatusPill("Stock: ${item.stockCount}", if (item.stockCount > 0) Emerald50 else Crimson50, if (item.stockCount > 0) Emerald600 else Crimson600)
        StatusPill(item.availableDate, Slate100, Slate700)
        TraceableBatchBadge()
      }
      Text("Chef: ${item.chefName} • Source: ${item.sourcedFrom} • Batch: ${item.fssaiBatchId}", style = MaterialTheme.typography.labelSmall, color = Slate500)
      Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.horizontalScroll(rememberScrollState())) {
        OutlinedButton(onClick = onEdit) {
          Icon(Icons.Filled.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
          Spacer(Modifier.width(4.dp))
          Text("Edit")
        }
        if (onToggleSpecial != null) {
          FilterChip(
            selected = item.dailySpecial,
            onClick = { onToggleSpecial(!item.dailySpecial) },
            label = { Text(if (item.dailySpecial) "★ Special" else "Mark Special") },
          )
        }
        if (onRefreshToday != null) {
          OutlinedButton(onClick = onRefreshToday) {
            Icon(Icons.Filled.Today, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(4.dp))
            Text("Today")
          }
        }
        TextButton(onClick = onDelete, colors = ButtonDefaults.textButtonColors(contentColor = Crimson600)) {
          Text("Delete")
        }
      }
    }
  }
}

@Composable
private fun KitchenOrderCard(
  order: OrderDoc,
  onAdvance: (OrderStatus) -> Unit,
) {
  val status = order.parsedStatus
  Surface(
    shape = RoundedCornerShape(16.dp),
    color = PureWhite,
    border = BorderStroke(1.dp, Slate200),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text("Order • ${order.customerName}", style = MaterialTheme.typography.titleMedium, color = Slate900)
        Text("₹${order.total}", style = MaterialTheme.typography.titleMedium, color = Saffron600, fontWeight = FontWeight.Bold)
      }
      Text(order.itemNames.joinToString(", "), style = MaterialTheme.typography.bodyMedium, color = Slate800)
      Text("Drop-off (${order.distanceKm} km): ${order.dropOffAddress}", style = MaterialTheme.typography.bodySmall, color = Slate600)
      Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.horizontalScroll(rememberScrollState())) {
        StatusPill(status.label, Saffron50, Saffron700)
        if (order.isScheduledLunch) {
          StatusPill("THERMAL PRIORITY ${order.scheduledSlot?.let { "• $it" }.orEmpty()}", Amber100, Amber600, Icons.Filled.LocalFireDepartment)
        } else {
          StatusPill("ON-DEMAND • FOIL WRAP", SkyInfoContainer, SkyInfo, Icons.Filled.Bolt)
        }
        if (order.tamperSealCode != "PENDING") {
          StatusPill("Seal: ${order.tamperSealCode}", Emerald100, Emerald600, Icons.Filled.Lock)
        }
      }
      when (status) {
        OrderStatus.PLACED -> Button(onClick = { onAdvance(OrderStatus.ACCEPTED) }, modifier = Modifier.fillMaxWidth()) { Text("Accept Order") }
        OrderStatus.ACCEPTED -> Button(onClick = { onAdvance(OrderStatus.PREPARING) }, modifier = Modifier.fillMaxWidth()) { Text("Start Preparing Fresh") }
        OrderStatus.PREPARING -> Button(onClick = { onAdvance(OrderStatus.READY_FOR_PICKUP) }, modifier = Modifier.fillMaxWidth()) { Text(if (order.isScheduledLunch) "Thermal Check & Seal Bag" else "Foil Wrap & Seal Bag") }
        OrderStatus.QUALITY_CHECKED -> Button(onClick = { onAdvance(OrderStatus.READY_FOR_PICKUP) }, modifier = Modifier.fillMaxWidth()) { Text("Mark Ready for Pickup") }
        else -> Text("Handed over / in transit", style = MaterialTheme.typography.labelMedium, color = Emerald600)
      }
    }
  }
}

@Composable
private fun SealAndTempDialog(
  order: OrderDoc,
  busy: Boolean,
  onDismiss: () -> Unit,
  onConfirm: (batchId: String, tempCheck: String, sealCode: String, foilWrapVerified: Boolean) -> Unit,
) {
  var batch by remember { mutableStateOf(order.batchId.ifBlank { "PRG-${System.currentTimeMillis() % 10000}" }) }
  var temp by remember {
    mutableStateOf(
      if (order.isScheduledLunch) "72°C Thermal Bag Priority" else "70°C Food-Grade Foil Wrapped"
    )
  }
  var seal by remember { mutableStateOf("PRG-${(1000..9999).random()}") }
  var heatCheckConfirmed by remember { mutableStateOf(false) }

  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text(if (order.isScheduledLunch) "Thermal Retention & Seal" else "Foil Wrap & Tamper Seal") },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
          if (order.isScheduledLunch) {
            "Scheduled Daily Lunch: Confirm thermal-retention bag packing before rider pickup."
          } else {
            "On-Demand (≤ 3.5 km zone): Decoupled from thermal bags — confirm food-grade foil wrapping to guarantee heat."
          },
          style = MaterialTheme.typography.bodySmall,
          color = Slate600,
        )
        OutlinedTextField(value = batch, onValueChange = { batch = it }, label = { Text("Batch ID") }, singleLine = true, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = temp, onValueChange = { temp = it }, label = { Text("Temperature Check") }, singleLine = true, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = seal, onValueChange = { seal = it }, label = { Text("Tamper Seal Code") }, singleLine = true, modifier = Modifier.fillMaxWidth())
        Row(verticalAlignment = Alignment.CenterVertically) {
          Checkbox(checked = heatCheckConfirmed, onCheckedChange = { heatCheckConfirmed = it })
          Text(
            if (order.isScheduledLunch) "Thermal retention bag verified & sealed" else "Food-grade foil wrap applied & sealed",
            style = MaterialTheme.typography.bodySmall,
          )
        }
      }
    },
    confirmButton = {
      Button(onClick = { onConfirm(batch, temp, seal, !order.isScheduledLunch && heatCheckConfirmed) }, enabled = heatCheckConfirmed && !busy) { Text("Seal & Ready for Pickup") }
    },
    dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
  )
}

@Composable
fun KitchenFormDialog(
  existing: KitchenDoc?,
  ownerUid: String,
  busy: Boolean,
  onDismiss: () -> Unit,
  onSave: (String, String, String, String, String, String, String, Double, Double, String, String, Int, Boolean, String?, String?) -> Unit,
  branches: List<BranchDoc> = emptyList(),
) {
  val context = LocalContext.current
  val scope = rememberCoroutineScope()
  val s = LocalProgyStrings.current

  var name by remember { mutableStateOf(existing?.name ?: "") }
  var ownerName by remember { mutableStateOf(existing?.ownerName ?: "") }
  var phone by remember { mutableStateOf(existing?.phone ?: "") }
  var hygieneId by remember { mutableStateOf(existing?.hygieneId ?: "") }
  var pickupAddress by remember { mutableStateOf(existing?.pickupAddress ?: "") }
  var area by remember { mutableStateOf(existing?.area ?: GeoRouting.areaPresets.first().area) }
  var pinCode by remember { mutableStateOf(existing?.pinCode ?: GeoRouting.areaPresets.first().pinCode) }
  var specialty by remember { mutableStateOf(existing?.specialty ?: "Daily Tiffins & Indian Meals") }
  var etaText by remember { mutableStateOf((existing?.etaMinutes ?: 25L).toString()) }
  var signature by remember { mutableStateOf(existing?.signature ?: "") }
  var agreed by remember { mutableStateOf(existing?.contractSigned ?: false) }
  var active by remember { mutableStateOf(existing?.active ?: true) }
  var selectedBranchId by remember { mutableStateOf(existing?.branchId) }
  var fssaiCertBase64 by remember { mutableStateOf(existing?.fssaiCertBase64) }
  var compressingCert by remember { mutableStateOf(false) }

  val certPicker = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.PickVisualMedia()
  ) { uri ->
    if (uri != null) {
      compressingCert = true
      scope.launch {
        fssaiCertBase64 = compressProofPhotoToBase64(context, uri)
        compressingCert = false
      }
    }
  }

  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text(if (existing == null) s.registerKitchenTitle else "Edit Kitchen & FSSAI") },
    text = {
      Column(modifier = Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Kitchen Name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = ownerName, onValueChange = { ownerName = it }, label = { Text("Head Chef / Manager Name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("Kitchen Phone") }, singleLine = true, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = hygieneId, onValueChange = { hygieneId = it }, label = { Text("FSSAI License Number") }, singleLine = true, modifier = Modifier.fillMaxWidth())

        if (branches.isNotEmpty()) {
          Text("Assign Branch (Optional)", style = MaterialTheme.typography.labelMedium)
          Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.horizontalScroll(rememberScrollState())) {
            FilterChip(selected = selectedBranchId.isNullOrBlank(), onClick = { selectedBranchId = null }, label = { Text("Unassigned") })
            branches.forEach { br ->
              FilterChip(selected = selectedBranchId == br.id, onClick = { selectedBranchId = br.id }, label = { Text("${br.name} (${br.code})") })
            }
          }
        }

        // Mandatory FSSAI Certificate Upload (Zero-Permission Photo Picker)
        OutlinedButton(
          onClick = { certPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
          modifier = Modifier.fillMaxWidth().testTag("upload_fssai_cert_button"),
        ) {
          Icon(Icons.Filled.UploadFile, contentDescription = null, modifier = Modifier.size(18.dp))
          Spacer(Modifier.width(8.dp))
          Text(
            when {
              compressingCert -> "Processing certificate…"
              !fssaiCertBase64.isNullOrBlank() -> s.fssaiAttachedLabel
              else -> s.fssaiUploadLabel
            }
          )
        }
        fssaiCertBase64?.takeIf { it.isNotBlank() }?.let { b64 ->
          Base64ProofImage(
            base64 = b64,
            contentDescription = "FSSAI certificate preview",
            modifier = Modifier.fillMaxWidth().height(110.dp).clip(RoundedCornerShape(10.dp)),
          )
        }

        OutlinedTextField(value = pickupAddress, onValueChange = { pickupAddress = it }, label = { Text("Full Pickup Address") }, modifier = Modifier.fillMaxWidth())
        Text("Area Preset (sets routing coordinates)", style = MaterialTheme.typography.labelMedium)
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.horizontalScroll(rememberScrollState())) {
          GeoRouting.areaPresets.forEach { p ->
            FilterChip(selected = pinCode == p.pinCode, onClick = { area = p.area; pinCode = p.pinCode }, label = { Text(p.area.substringBefore(",")) })
          }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          OutlinedTextField(value = area, onValueChange = { area = it }, label = { Text("Area") }, singleLine = true, modifier = Modifier.weight(1f))
          OutlinedTextField(value = pinCode, onValueChange = { pinCode = it }, label = { Text("PIN") }, singleLine = true, modifier = Modifier.width(100.dp))
        }
        OutlinedTextField(value = specialty, onValueChange = { specialty = it }, label = { Text("Cuisine Specialty") }, singleLine = true, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = etaText, onValueChange = { etaText = it }, label = { Text("Avg Prep ETA (min)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.fillMaxWidth())
        ContractClauseCard(ProgyContracts.KITCHEN_CONTRACT_TITLE, ProgyContracts.KITCHEN_CONTRACT_CLAUSES)
        Row(verticalAlignment = Alignment.CenterVertically) {
          Checkbox(checked = agreed, onCheckedChange = { agreed = it })
          Text(s.kitchenAgreementCheck, style = MaterialTheme.typography.bodySmall)
        }
        val localizedKitchenContract = com.example.i18n.ProgyContractsI18n.kitchenContract(com.example.i18n.LocalAppLanguage.current)
        OutlinedTextField(value = signature, onValueChange = { signature = it }, label = { Text(localizedKitchenContract.signatureLabel) }, singleLine = true, modifier = Modifier.fillMaxWidth())
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
          Text("Open for Orders")
          Switch(checked = active, onCheckedChange = { active = it })
        }
      }
    },
    confirmButton = {
      Button(
        onClick = {
          val (lat, lng) = GeoRouting.coordsForPinOrArea(pinCode, area)
          onSave(name, ownerName, phone, hygieneId, pickupAddress, area, pinCode, lat, lng, specialty, signature, etaText.toIntOrNull() ?: 25, active, fssaiCertBase64, selectedBranchId)
        },
        enabled = agreed && !compressingCert && !fssaiCertBase64.isNullOrBlank() && !busy,
      ) { Text("Save Kitchen") }
    },
    dismissButton = { TextButton(onClick = onDismiss) { Text(s.cancel) } },
  )
}

@Composable
fun MenuItemFormDialog(
  existing: MenuItemDoc?,
  defaultDate: String,
  defaultChef: String,
  busy: Boolean,
  onDismiss: () -> Unit,
  onSave: (String, String, Long, Boolean, String, Long, String, String, String, Boolean, Boolean, String, Long) -> Unit,
) {
  var name by remember { mutableStateOf(existing?.name ?: "") }
  var description by remember { mutableStateOf(existing?.description ?: "") }
  var price by remember { mutableStateOf(existing?.price?.toString() ?: "") }
  var veg by remember { mutableStateOf(existing?.veg ?: true) }
  var category by remember { mutableStateOf(existing?.category ?: ProgyContracts.menuCategories.first()) }
  var prep by remember { mutableStateOf((existing?.prepTimeMinutes ?: 20L).toString()) }
  var sourcedFrom by remember { mutableStateOf(existing?.sourcedFrom ?: "Verified Local Farms") }
  var chefName by remember { mutableStateOf(existing?.chefName ?: defaultChef) }
  var batchId by remember { mutableStateOf(existing?.fssaiBatchId ?: "BATCH-${defaultDate.replace("-", "")}") }
  var available by remember { mutableStateOf(existing?.available ?: true) }
  var dailySpecial by remember { mutableStateOf(existing?.dailySpecial ?: true) }
  var availableDate by remember { mutableStateOf(existing?.availableDate ?: defaultDate) }
  var stockCount by remember { mutableStateOf((existing?.stockCount ?: 25L).toString()) }

  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text(if (existing == null) "Add Daily Food / Menu Item" else "Update Menu Item") },
    text = {
      Column(modifier = Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Dish Name") }, singleLine = true, modifier = Modifier.fillMaxWidth().testTag("menu_name_input"))
        OutlinedTextField(value = description, onValueChange = { description = it }, label = { Text("Short Description / Ingredients") }, modifier = Modifier.fillMaxWidth())
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          OutlinedTextField(value = price, onValueChange = { price = it }, label = { Text("Price (₹)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.weight(1f).testTag("menu_price_input"))
          OutlinedTextField(value = stockCount, onValueChange = { stockCount = it }, label = { Text("Daily Stock") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.weight(1f))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
          FilterChip(selected = veg, onClick = { veg = true }, label = { Text("Pure Veg") })
          FilterChip(selected = !veg, onClick = { veg = false }, label = { Text("Non-Veg") })
          FilterChip(selected = dailySpecial, onClick = { dailySpecial = !dailySpecial }, label = { Text("Today's Special") })
        }
        Text("Category", style = MaterialTheme.typography.labelMedium)
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.horizontalScroll(rememberScrollState())) {
          ProgyContracts.menuCategories.forEach { cat ->
            FilterChip(selected = category == cat, onClick = { category = cat }, label = { Text(cat) })
          }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          OutlinedTextField(value = prep, onValueChange = { prep = it }, label = { Text("Prep (min)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.weight(1f))
          OutlinedTextField(value = availableDate, onValueChange = { availableDate = it }, label = { Text("Menu Date") }, singleLine = true, modifier = Modifier.weight(1f))
        }
        OutlinedTextField(value = chefName, onValueChange = { chefName = it }, label = { Text("Prepared By (Chef)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = sourcedFrom, onValueChange = { sourcedFrom = it }, label = { Text("Ingredients Sourced From") }, singleLine = true, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = batchId, onValueChange = { batchId = it }, label = { Text("FSSAI Batch ID") }, singleLine = true, modifier = Modifier.fillMaxWidth())
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
          Text("Available Right Now")
          Switch(checked = available, onCheckedChange = { available = it })
        }
      }
    },
    confirmButton = {
      Button(
        onClick = {
          onSave(
            name, description, price.toLongOrNull() ?: 0L, veg, category,
            prep.toLongOrNull() ?: 20L, sourcedFrom, chefName, batchId,
            available, dailySpecial, availableDate, stockCount.toLongOrNull() ?: 20L,
          )
        },
        enabled = !busy,
        modifier = Modifier.testTag("menu_save_button"),
      ) { Text(if (existing == null) "Publish Dish" else "Save Changes") }
    },
    dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
  )
}

@Composable
fun ContractClauseCard(title: String, clauses: List<String>) {
  val isKitchen = title.contains("Kitchen", ignoreCase = true) || title.contains("FSSAI", ignoreCase = true)
  com.example.ui.components.MultilingualContractCard(isKitchenContract = isKitchen)
}
