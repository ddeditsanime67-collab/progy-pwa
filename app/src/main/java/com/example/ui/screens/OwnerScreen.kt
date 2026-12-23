package com.example.ui.screens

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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.*
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.viewmodel.ProgyViewModel

@Composable
fun OwnerDashboard(
  vm: ProgyViewModel,
  profile: UserProfile,
  onToggleLanguage: () -> Unit = {},
  onSignOut: () -> Unit,
) {
  val s = com.example.i18n.LocalProgyStrings.current
  val staffList by vm.allStaff.collectAsStateWithLifecycle()
  val usersList by vm.allUsers.collectAsStateWithLifecycle()
  val kitchensState by vm.kitchens.collectAsStateWithLifecycle()
  val kitchens = (kitchensState as? UiState.Success)?.data.orEmpty()
  val branches by vm.branches.collectAsStateWithLifecycle()
  val appConfig by vm.appConfig.collectAsStateWithLifecycle()
  val localMultiBranch by vm.localMultiBranchOverride.collectAsStateWithLifecycle()
  val multiBranchEnabled = localMultiBranch ?: profile.multiBranchEnabled ?: appConfig.multiBranchEnabled
  val orders by vm.allOrdersOwner.collectAsStateWithLifecycle()
  val disputes by vm.pendingDisputes.collectAsStateWithLifecycle()
  val partners by vm.allDeliveryPartnersOwner.collectAsStateWithLifecycle()
  val selectedKitchenMenuState by vm.selectedKitchenMenu.collectAsStateWithLifecycle()
  val selectedKitchenId by vm.selectedKitchenId.collectAsStateWithLifecycle()
  val busy by vm.busy.collectAsStateWithLifecycle()

  var tab by remember { mutableIntStateOf(0) }
  var opsSubTab by remember { mutableIntStateOf(0) } // 0 = Disputes, 1 = FSSAI Audit, 2 = Settlements
  var showHireDialog by remember { mutableStateOf(false) }
  var editingStaff by remember { mutableStateOf<StaffMemberDoc?>(null) }
  var editingUser by remember { mutableStateOf<UserProfile?>(null) }
  var showAddKitchenDialog by remember { mutableStateOf(false) }
  var editingKitchen by remember { mutableStateOf<KitchenDoc?>(null) }
  var showBranchDialog by remember { mutableStateOf(false) }
  var editingBranch by remember { mutableStateOf<BranchDoc?>(null) }
  var showMenuDialog by remember { mutableStateOf(false) }
  var editingMenuItem by remember { mutableStateOf<MenuItemDoc?>(null) }
  var targetKitchenForMenu by remember { mutableStateOf<KitchenDoc?>(null) }

  LaunchedEffect(kitchens, selectedKitchenId) {
    if (selectedKitchenId == null && kitchens.isNotEmpty()) {
      vm.selectKitchen(kitchens.first().id)
    }
  }

  Scaffold(
    topBar = {
      ProgyTopBar(
        profile = profile,
        subtitle = "Owner Console • ${profile.email}",
        onToggleLanguage = onToggleLanguage,
        onSignOut = onSignOut,
      )
    },
    containerColor = WarmCanvas,
    bottomBar = {
      NavigationBar(containerColor = PureWhite) {
        NavigationBarItem(
          selected = tab == 0,
          onClick = { tab = 0 },
          icon = { Icon(Icons.Filled.Dashboard, contentDescription = s.oTabOverview) },
          label = { Text(s.oTabOverview) },
        )
        NavigationBarItem(
          selected = tab == 1,
          onClick = { tab = 1 },
          icon = { Icon(Icons.Filled.Badge, contentDescription = s.oTabStaff) },
          label = { Text(s.oTabStaff) },
        )
        NavigationBarItem(
          selected = tab == 2,
          onClick = { tab = 2 },
          icon = { Icon(Icons.Filled.SoupKitchen, contentDescription = s.oTabKitchens) },
          label = { Text(s.oTabKitchens) },
        )
        NavigationBarItem(
          selected = tab == 3,
          onClick = { tab = 3 },
          icon = { Icon(Icons.Filled.ReceiptLong, contentDescription = s.oTabOps) },
          label = { Text(s.oTabOps) },
        )
        NavigationBarItem(
          selected = tab == 4,
          onClick = { tab = 4 },
          icon = { Icon(Icons.Filled.Campaign, contentDescription = "Hub") },
          label = { Text("Hub") },
        )
      }
    },
    floatingActionButton = {
      if (tab == 1) {
        ExtendedFloatingActionButton(
          onClick = {
            editingStaff = null
            showHireDialog = true
          },
          icon = { Icon(Icons.Filled.PersonAdd, contentDescription = null) },
          text = { Text("Hire Staff") },
          containerColor = Saffron600,
          contentColor = PureWhite,
          modifier = Modifier.testTag("owner_hire_staff_fab"),
        )
      } else if (tab == 2) {
        ExtendedFloatingActionButton(
          onClick = { showAddKitchenDialog = true },
          icon = { Icon(Icons.Filled.AddBusiness, contentDescription = null) },
          text = { Text("Add Kitchen") },
          containerColor = Saffron600,
          contentColor = PureWhite,
          modifier = Modifier.testTag("owner_add_kitchen_fab"),
        )
      }
    },
  ) { innerPadding ->
    if (tab == 4) {
      KitchenHubContent(
        vm = vm,
        profile = profile,
        myKitchen = kitchens.firstOrNull(),
        modifier = Modifier.padding(innerPadding),
      )
    } else LazyColumn(
      modifier = Modifier.fillMaxSize().padding(innerPadding),
      contentPadding = PaddingValues(16.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      when (tab) {
        0 -> {
          item {
            SectionHeader(
              title = "Welcome, ${profile.displayName}",
              subtitle = "Company Owner Command Center • Full Control",
            )
          }
          item {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
              MetricStatCard("Hired Staff", "${staffList.size}", Saffron600, Icons.Filled.Groups, Modifier.weight(1f), "${staffList.count { it.active }} active")
              MetricStatCard("Cloud Kitchens", "${kitchens.size}", Emerald600, Icons.Filled.SoupKitchen, Modifier.weight(1f), "${kitchens.count { it.active }} open")
            }
          }
          item {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
              MetricStatCard("Total Orders", "${orders.size}", SkyInfo, Icons.Filled.ReceiptLong, Modifier.weight(1f), "₹${orders.sumOf { it.total }} volume")
              MetricStatCard("Pending Claims", "${disputes.count { it.status == "PENDING" }}", Crimson600, Icons.Filled.Gavel, Modifier.weight(1f), "${partners.size} riders")
            }
          }
          item {
            Surface(
              shape = RoundedCornerShape(18.dp),
              color = PureWhite,
              border = BorderStroke(1.dp, Slate200),
              modifier = Modifier.fillMaxWidth(),
            ) {
              Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Quick Actions", style = MaterialTheme.typography.titleMedium, color = Slate900)
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                  Button(
                    onClick = { editingStaff = null; showHireDialog = true },
                    modifier = Modifier.weight(1f),
                  ) {
                    Icon(Icons.Filled.PersonAdd, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Hire & Rank")
                  }
                  OutlinedButton(
                    onClick = { tab = 2 },
                    modifier = Modifier.weight(1f),
                  ) {
                    Icon(Icons.Filled.RestaurantMenu, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Manage Menus")
                  }
                }
              }
            }
          }
          item {
            Text("Recent Orders", style = MaterialTheme.typography.titleLarge, color = Slate900)
          }
          if (orders.isEmpty()) {
            item {
              EmptyStateCard(
                Icons.Filled.ReceiptLong,
                "No live orders yet",
                "Once a customer places an order, it automatically routes to the nearest active company kitchen and appears here.",
              )
            }
          } else {
            items(orders.take(5), key = { it.id }) { order ->
              OwnerOrderCard(order, onUpdateStatus = { st -> vm.ownerUpdateOrderStatus(order.id, st) })
            }
          }
        }

        1 -> {
          item {
            SectionHeader(
              title = "Hiring Roster & Ranks",
              subtitle = "Hire by Google email and assign role + company rank",
            )
          }
          if (staffList.isEmpty()) {
            item {
              EmptyStateCard(
                icon = Icons.Filled.Badge,
                title = "No hired staff yet",
                message = "Tap 'Hire Staff' to add chefs, kitchen managers, or delivery riders by their Google email and assign them an official rank.",
                ctaLabel = "Hire First Team Member",
                onCtaClick = { editingStaff = null; showHireDialog = true },
              )
            }
          } else {
            items(staffList, key = { it.id }) { staff ->
              Surface(
                shape = RoundedCornerShape(16.dp),
                color = PureWhite,
                border = BorderStroke(1.dp, if (staff.active) Slate200 else Crimson100),
                modifier = Modifier.fillMaxWidth(),
              ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                  Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.weight(1f)) {
                      Text(staff.fullName, style = MaterialTheme.typography.titleMedium, color = Slate900)
                      Text(staff.email, style = MaterialTheme.typography.bodySmall, color = Slate600)
                    }
                    RankChip(staff.rank)
                  }
                  Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    StatusPill(
                      text = staff.parsedRole.label,
                      containerColor = if (staff.parsedRole == UserRole.KITCHEN) Emerald100 else SkyInfoContainer,
                      contentColor = if (staff.parsedRole == UserRole.KITCHEN) Emerald600 else SkyInfo,
                    )
                    StatusPill(
                      text = if (staff.active) "Active" else "Inactive",
                      containerColor = if (staff.active) Emerald50 else Crimson50,
                      contentColor = if (staff.active) Emerald600 else Crimson600,
                    )
                    Text(staff.phone, style = MaterialTheme.typography.bodySmall, color = Slate500)
                  }
                  if (!staff.notes.isNullOrBlank()) {
                    Text(staff.notes, style = MaterialTheme.typography.bodySmall, color = Slate600)
                  }
                  Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = { editingStaff = staff; showHireDialog = true }) {
                      Icon(Icons.Filled.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                      Spacer(Modifier.width(4.dp))
                      Text("Edit Rank")
                    }
                    TextButton(
                      onClick = { vm.removeStaff(staff.email) },
                      colors = ButtonDefaults.textButtonColors(contentColor = Crimson600),
                    ) {
                      Text("Remove")
                    }
                  }
                }
              }
            }
          }

          item {
            Spacer(Modifier.height(6.dp))
            SectionHeader(
              title = "Registered Accounts (${usersList.size})",
              subtitle = "Promote any signed-in user or update their rank directly",
            )
          }
          items(usersList, key = { it.userId }) { u ->
            Surface(
              shape = RoundedCornerShape(14.dp),
              color = PureWhite,
              border = BorderStroke(1.dp, Slate200),
              modifier = Modifier.fillMaxWidth(),
            ) {
              Row(
                modifier = Modifier.padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
              ) {
                Column(modifier = Modifier.weight(1f)) {
                  Text(u.displayName, style = MaterialTheme.typography.titleSmall, color = Slate900)
                  Text(u.email, style = MaterialTheme.typography.bodySmall, color = Slate600)
                  Spacer(Modifier.height(4.dp))
                  Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    StatusPill(u.parsedRole.label, Slate100, Slate700)
                    if (!u.rank.isNullOrBlank()) RankChip(u.rank)
                  }
                }
                if (u.email.lowercase() != OWNER_EMAIL) {
                  OutlinedButton(onClick = { editingUser = u }) {
                    Text("Rank")
                  }
                }
              }
            }
          }
        }

        2 -> {
          item {
            Surface(
              shape = RoundedCornerShape(16.dp),
              color = PureWhite,
              border = BorderStroke(1.dp, if (multiBranchEnabled) Saffron500 else Slate200),
              modifier = Modifier.fillMaxWidth(),
            ) {
              Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                  Column(modifier = Modifier.weight(1f)) {
                    Text("Multi-Branch System (${branches.size} branches)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = Slate900)
                    Text(if (multiBranchEnabled) "ON — customers & AI filter per branch" else "OFF — single unified network", style = MaterialTheme.typography.bodySmall, color = Slate600)
                  }
                  Switch(checked = multiBranchEnabled, onCheckedChange = { vm.setMultiBranchEnabled(it) })
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                  Button(onClick = { editingBranch = null; showBranchDialog = true }) {
                    Icon(Icons.Filled.AddLocationAlt, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Add Branch")
                  }
                }
                if (branches.isNotEmpty()) {
                  branches.forEach { br ->
                    Surface(color = WarmCanvas, shape = RoundedCornerShape(12.dp), border = BorderStroke(1.dp, Slate200), modifier = Modifier.fillMaxWidth()) {
                      Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                        Column(modifier = Modifier.weight(1f)) {
                          Text("${br.name} (${br.code})", style = MaterialTheme.typography.titleSmall, color = Slate900)
                          Text("${br.area}, ${br.city} - ${br.pinCode} • ${br.openHours}", style = MaterialTheme.typography.labelSmall, color = Slate600)
                        }
                        IconButton(onClick = { editingBranch = br; showBranchDialog = true }) {
                          Icon(Icons.Filled.Edit, contentDescription = "Edit branch", tint = Saffron600)
                        }
                        Switch(checked = br.active, onCheckedChange = { vm.toggleBranchActive(br.id, it) })
                        IconButton(onClick = { vm.deleteBranch(br.id) }) {
                          Icon(Icons.Filled.DeleteOutline, contentDescription = "Delete branch", tint = Crimson600)
                        }
                      }
                    }
                  }
                }
              }
            }
          }
          item {
            SectionHeader(
              title = "Company Kitchens & Daily Menus",
              subtitle = "Edit kitchens, assign branches, and update daily food items",
            )
          }
          if (kitchens.isEmpty()) {
            item {
              EmptyStateCard(
                icon = Icons.Filled.SoupKitchen,
                title = "No kitchens registered",
                message = "Tap 'Add Kitchen' to register your first company kitchen with location coordinates for automatic nearest-kitchen routing.",
                ctaLabel = "Add First Kitchen",
                onCtaClick = { editingKitchen = null; showAddKitchenDialog = true },
              )
            }
          } else {
            items(kitchens, key = { it.id }) { k ->
              val brLabel = branches.firstOrNull { it.id == k.branchId }?.let { "${it.name} (${it.code})" }
              Surface(
                shape = RoundedCornerShape(16.dp),
                color = PureWhite,
                border = BorderStroke(1.5.dp, if (selectedKitchenId == k.id) Saffron600 else Slate200),
                modifier = Modifier.fillMaxWidth(),
              ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                  Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                  ) {
                    Column(modifier = Modifier.weight(1f)) {
                      Text(k.name, style = MaterialTheme.typography.titleMedium, color = Slate900)
                      Text("${k.area} (${k.pinCode}) • Chef: ${k.ownerName}", style = MaterialTheme.typography.bodySmall, color = Slate600)
                      if (!brLabel.isNullOrBlank()) {
                        Text("Branch: $brLabel", style = MaterialTheme.typography.labelSmall, color = Saffron700)
                      }
                    }
                    Switch(
                      checked = k.active,
                      onCheckedChange = { vm.toggleKitchenActive(k.id, it) },
                    )
                  }
                  Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ContractVerifiedBadge()
                    StatusPill(if (k.active) "Open" else "Paused", if (k.active) Emerald50 else Slate100, if (k.active) Emerald600 else Slate600)
                  }
                  Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.horizontalScroll(rememberScrollState())) {
                    OutlinedButton(onClick = { vm.selectKitchen(k.id) }) {
                      Text(if (selectedKitchenId == k.id) "Viewing Menu" else "View Menu")
                    }
                    Button(
                      onClick = {
                        vm.selectKitchen(k.id)
                        targetKitchenForMenu = k
                        editingMenuItem = null
                        showMenuDialog = true
                      }
                    ) {
                      Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                      Spacer(Modifier.width(4.dp))
                      Text("Add Food")
                    }
                    OutlinedButton(onClick = { editingKitchen = k; showAddKitchenDialog = true }) {
                      Icon(Icons.Filled.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                      Spacer(Modifier.width(4.dp))
                      Text("Edit")
                    }
                    TextButton(onClick = { vm.deleteKitchen(k.id) }, colors = ButtonDefaults.textButtonColors(contentColor = Crimson600)) {
                      Text("Delete")
                    }
                  }
                }
              }
            }

            val activeKitchen = kitchens.firstOrNull { it.id == selectedKitchenId }
            val menuItems = (selectedKitchenMenuState as? UiState.Success)?.data.orEmpty()
            if (activeKitchen != null) {
              item {
                Spacer(Modifier.height(4.dp))
                SectionHeader(
                  title = "Menu: ${activeKitchen.name}",
                  subtitle = "${menuItems.size} items • ${menuItems.count { it.dailySpecial }} daily specials",
                )
              }
              items(menuItems, key = { it.id }) { item ->
                MenuManageCard(
                  item = item,
                  onToggleAvailable = { vm.toggleMenuItemAvailable(activeKitchen.id, item.id, it) },
                  onToggleSpecial = { vm.toggleMenuItemSpecial(activeKitchen.id, item.id, it) },
                  onRefreshToday = { vm.refreshMenuItemForToday(activeKitchen.id, item.id) },
                  onEdit = {
                    targetKitchenForMenu = activeKitchen
                    editingMenuItem = item
                    showMenuDialog = true
                  },
                  onDelete = { vm.deleteMenuItem(activeKitchen.id, item.id) },
                )
              }
            }
          }
        }

        3 -> {
          item {
            SectionHeader(
              title = "Admin Audit, FSSAI & Settlements",
              subtitle = "Track refund dispute logs, verify FSSAI certificates & manage payouts",
            )
          }
          item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.horizontalScroll(rememberScrollState())) {
              FilterChip(
                selected = opsSubTab == 0,
                onClick = { opsSubTab = 0 },
                label = { Text("${s.ownerDisputesTab} (${disputes.size})") },
                leadingIcon = { Icon(Icons.Filled.Gavel, contentDescription = null, modifier = Modifier.size(16.dp)) },
              )
              FilterChip(
                selected = opsSubTab == 1,
                onClick = { opsSubTab = 1 },
                label = { Text("${s.ownerFssaiTab} (${kitchens.size})") },
                leadingIcon = { Icon(Icons.Filled.VerifiedUser, contentDescription = null, modifier = Modifier.size(16.dp)) },
              )
              FilterChip(
                selected = opsSubTab == 2,
                onClick = { opsSubTab = 2 },
                label = { Text(s.ownerSettlementsTab) },
                leadingIcon = { Icon(Icons.Filled.AccountBalanceWallet, contentDescription = null, modifier = Modifier.size(16.dp)) },
              )
            }
          }

          when (opsSubTab) {
            0 -> {
              if (disputes.any { it.status == "PENDING" }) {
                items(disputes.filter { it.status == "PENDING" }, key = { it.id }) { d ->
                  var refundText by remember(d.id) { mutableStateOf(d.penaltyAmount.toString()) }
                  var adminNote by remember(d.id) { mutableStateOf("") }
                  Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = Crimson50,
                    border = BorderStroke(1.dp, Crimson100),
                    modifier = Modifier.fillMaxWidth(),
                  ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("50% Claim: ${d.reason}", style = MaterialTheme.typography.titleSmall, color = Crimson700, fontWeight = FontWeight.Bold)
                        StatusPill("PENDING", Amber100, Amber600)
                      }
                      if (!d.details.isNullOrBlank()) {
                        Text("Details: ${d.details}", style = MaterialTheme.typography.bodySmall, color = Slate800)
                      }
                      if (!d.proofImageBase64.isNullOrBlank()) {
                        Base64ProofImage(
                          base64 = d.proofImageBase64,
                          contentDescription = "Customer uploaded refund proof photo",
                          modifier = Modifier.fillMaxWidth().height(160.dp).clip(RoundedCornerShape(12.dp)),
                        )
                      }
                      OutlinedTextField(
                        value = refundText,
                        onValueChange = { refundText = it.filter(Char::isDigit) },
                        label = { Text("50% Settlement Penalty / Cashback (₹)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                      )
                      OutlinedTextField(
                        value = adminNote,
                        onValueChange = { adminNote = it },
                        label = { Text("Admin Verification Note (optional)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                      )
                      Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                          onClick = {
                            val amt = refundText.toLongOrNull() ?: d.penaltyAmount
                            vm.resolveDispute(d.id, true, amt, adminNote.ifBlank { "Approved 50% cashback (₹$amt) deducted from kitchen ledger" })
                          },
                          colors = ButtonDefaults.buttonColors(containerColor = Emerald600),
                          modifier = Modifier.weight(1f),
                        ) { Text("Approve 50%") }
                        OutlinedButton(
                          onClick = {
                            vm.resolveDispute(d.id, false, 0L, adminNote.ifBlank { "Rejected — photo proof did not qualify" })
                          },
                          colors = ButtonDefaults.outlinedButtonColors(contentColor = Crimson600),
                          modifier = Modifier.weight(1f),
                        ) { Text("Reject") }
                      }
                    }
                  }
                }
              }
              val resolved = disputes.filter { it.status != "PENDING" }
              if (resolved.isNotEmpty()) {
                item { Text("Resolved Dispute Log (${resolved.size})", style = MaterialTheme.typography.titleMedium, color = Slate900) }
                items(resolved, key = { it.id }) { d ->
                  Surface(shape = RoundedCornerShape(14.dp), color = PureWhite, border = BorderStroke(1.dp, Slate200), modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(d.reason, style = MaterialTheme.typography.titleSmall, color = Slate900)
                        StatusPill(d.status, if (d.status == "VERIFIED_BREACH") Emerald100 else Slate100, if (d.status == "VERIFIED_BREACH") Emerald600 else Slate600)
                      }
                      Text("Penalty: ₹${d.penaltyAmount} • ${d.resolutionNote}", style = MaterialTheme.typography.bodySmall, color = Slate600)
                    }
                  }
                }
              }
              item { Text("All Live Orders (${orders.size})", style = MaterialTheme.typography.titleMedium, color = Slate900) }
              if (orders.isEmpty()) {
                item { EmptyStateCard(Icons.Filled.ReceiptLong, "No orders yet", "Customer orders will stream here in real time.") }
              } else {
                items(orders, key = { it.id }) { o -> OwnerOrderCard(o, onUpdateStatus = { st -> vm.ownerUpdateOrderStatus(o.id, st) }) }
              }
            }

            1 -> {
              if (kitchens.isEmpty()) {
                item { EmptyStateCard(Icons.Filled.VerifiedUser, "No kitchens to audit", "Registered cloud kitchens and FSSAI certificates appear here.") }
              } else {
                items(kitchens, key = { it.id }) { k ->
                  Surface(shape = RoundedCornerShape(16.dp), color = PureWhite, border = BorderStroke(1.dp, Slate200), modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                          Text(k.name, style = MaterialTheme.typography.titleMedium, color = Slate900)
                          Text("FSSAI ID: ${k.hygieneId} • ${k.area}", style = MaterialTheme.typography.bodySmall, color = Slate600)
                        }
                        StatusPill(
                          text = k.fssaiVerifiedStatus,
                          containerColor = when (k.fssaiVerifiedStatus) {
                            "VERIFIED" -> Emerald100
                            "FLAGGED" -> Crimson100
                            else -> Amber100
                          },
                          contentColor = when (k.fssaiVerifiedStatus) {
                            "VERIFIED" -> Emerald600
                            "FLAGGED" -> Crimson700
                            else -> Amber600
                          },
                        )
                      }
                      if (!k.fssaiCertBase64.isNullOrBlank()) {
                        Base64ProofImage(
                          base64 = k.fssaiCertBase64,
                          contentDescription = "FSSAI certificate for ${k.name}",
                          modifier = Modifier.fillMaxWidth().height(150.dp).clip(RoundedCornerShape(12.dp)),
                        )
                      } else {
                        Text("⚠ No FSSAI certificate photo uploaded yet.", style = MaterialTheme.typography.bodySmall, color = Crimson600)
                      }
                      Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                          onClick = { vm.updateKitchenFssaiStatus(k.id, "VERIFIED") },
                          colors = ButtonDefaults.buttonColors(containerColor = Emerald600),
                          modifier = Modifier.weight(1f),
                        ) { Text("Verify") }
                        OutlinedButton(
                          onClick = { vm.updateKitchenFssaiStatus(k.id, "FLAGGED") },
                          colors = ButtonDefaults.outlinedButtonColors(contentColor = Crimson600),
                          modifier = Modifier.weight(1f),
                        ) { Text("Flag") }
                      }
                    }
                  }
                }
              }
            }

            2 -> {
              if (kitchens.isEmpty()) {
                item { EmptyStateCard(Icons.Filled.AccountBalanceWallet, "No merchant settlements", "Kitchen payout ledgers appear once kitchens are registered.") }
              } else {
                items(kitchens, key = { it.id }) { k ->
                  val kOrders = orders.filter { it.kitchenId == k.id }
                  val gross = kOrders.sumOf { it.subtotal }
                  val penalties = disputes.filter { it.kitchenId == k.id && it.status == "VERIFIED_BREACH" }.sumOf { it.penaltyAmount }
                  val pendingPenalties = disputes.filter { it.kitchenId == k.id && it.status == "PENDING" }.sumOf { it.penaltyAmount }
                  val net = (gross - penalties).coerceAtLeast(0L)
                  Surface(shape = RoundedCornerShape(16.dp), color = PureWhite, border = BorderStroke(1.dp, Slate200), modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(k.name, style = MaterialTheme.typography.titleMedium, color = Slate900)
                        Text("Net: ₹$net", style = MaterialTheme.typography.titleMedium, color = Emerald600, fontWeight = FontWeight.Bold)
                      }
                      Text("Orders: ${kOrders.size} • Gross Sales: ₹$gross", style = MaterialTheme.typography.bodySmall, color = Slate700)
                      Text("50% Breach Penalties Deducted: -₹$penalties", style = MaterialTheme.typography.bodySmall, color = Crimson600)
                      if (pendingPenalties > 0L) {
                        Text("Held / Pending Audit: ₹$pendingPenalties", style = MaterialTheme.typography.labelSmall, color = Amber600)
                      }
                    }
                  }
                }
              }
            }
          }
        }
      }
      item { Spacer(Modifier.height(72.dp)) }
    }
  }

  if (showHireDialog) {
    HireStaffDialog(
      existing = editingStaff,
      kitchens = kitchens,
      busy = busy,
      onDismiss = { showHireDialog = false },
      onSave = { email, name, phone, role, rank, kitchenId, notes, active ->
        vm.hireOrUpdateStaff(email, name, phone, role, rank, kitchenId, notes, active, editingStaff != null) {
          showHireDialog = false
        }
      },
    )
  }

  editingUser?.let { user ->
    PromoteUserDialog(
      user = user,
      kitchens = kitchens,
      busy = busy,
      onDismiss = { editingUser = null },
      onSave = { role, rank, kitchenId ->
        vm.updateUserRoleAndRank(user.userId, user.displayName, user.phone, role, rank, kitchenId) {
          editingUser = null
        }
      },
    )
  }

  if (showAddKitchenDialog) {
    KitchenFormDialog(
      existing = editingKitchen,
      ownerUid = editingKitchen?.ownerUid ?: profile.userId,
      branches = branches,
      busy = busy,
      onDismiss = { showAddKitchenDialog = false; editingKitchen = null },
      onSave = { name, ownerName, phone, hygiene, addr, area, pin, lat, lng, specialty, sig, eta, active, fssaiCert, branchId ->
        vm.saveKitchen(editingKitchen?.id, editingKitchen?.ownerUid ?: profile.userId, name, ownerName, phone, hygiene, addr, area, pin, lat, lng, specialty, sig, eta, active, fssaiCert, branchId) {
          showAddKitchenDialog = false
          editingKitchen = null
        }
      },
    )
  }

  if (showBranchDialog) {
    BranchFormDialog(
      existing = editingBranch,
      busy = busy,
      onDismiss = { showBranchDialog = false; editingBranch = null },
      onSave = { name, code, area, city, pin, addr, phone, mgr, mgrEmail, hours, lat, lng, active ->
        vm.saveBranch(editingBranch?.id, name, code, area, city, pin, addr, phone, mgr, mgrEmail, hours, lat, lng, active) {
          showBranchDialog = false
          editingBranch = null
        }
      },
    )
  }

  val menuKitchen = targetKitchenForMenu
  if (showMenuDialog && menuKitchen != null) {
    MenuItemFormDialog(
      existing = editingMenuItem,
      defaultDate = vm.todayLabel(),
      defaultChef = menuKitchen.ownerName,
      busy = busy,
      onDismiss = { showMenuDialog = false },
      onSave = { name, desc, price, veg, cat, prep, source, chef, batch, avail, special, date, stock ->
        vm.saveMenuItem(
          menuKitchen.id, menuKitchen.ownerUid, editingMenuItem?.id,
          name, desc, price, veg, cat, prep, source, chef, batch, avail, special, date, stock,
          branchId = menuKitchen.branchId,
        ) {
          showMenuDialog = false
        }
      },
    )
  }
}

@Composable
private fun OwnerOrderCard(
  order: OrderDoc,
  onUpdateStatus: ((OrderStatus) -> Unit)? = null,
) {
  var showStatusMenu by remember { mutableStateOf(false) }
  Surface(
    shape = RoundedCornerShape(16.dp),
    color = PureWhite,
    border = BorderStroke(1.dp, Slate200),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(order.kitchenName, style = MaterialTheme.typography.titleMedium, color = Slate900)
        Text("₹${order.total}", style = MaterialTheme.typography.titleMedium, color = Saffron600, fontWeight = FontWeight.Bold)
      }
      Text("Customer: ${order.customerName} (${order.customerPhone}) • ${order.distanceKm} km", style = MaterialTheme.typography.bodySmall, color = Slate600)
      Text(order.itemNames.joinToString(", "), style = MaterialTheme.typography.bodySmall, color = Slate800)
      Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
        StatusPill(order.parsedStatus.label, Saffron50, Saffron700)
        StatusPill(order.paymentMethod, Slate100, Slate700)
        if (order.sealVerified) {
          StatusPill("Seal Verified", Emerald100, Emerald600, Icons.Filled.Verified)
        }
        if (onUpdateStatus != null) {
          Box {
            TextButton(onClick = { showStatusMenu = true }) { Text("Edit Status") }
            DropdownMenu(expanded = showStatusMenu, onDismissRequest = { showStatusMenu = false }) {
              OrderStatus.entries.forEach { st ->
                DropdownMenuItem(
                  text = { Text(st.label) },
                  onClick = { showStatusMenu = false; onUpdateStatus(st) },
                )
              }
            }
          }
        }
      }
    }
  }
}

@Composable
private fun BranchFormDialog(
  existing: BranchDoc?,
  busy: Boolean,
  onDismiss: () -> Unit,
  onSave: (String, String, String, String, String, String, String, String, String, String, Double, Double, Boolean) -> Unit,
) {
  var name by remember { mutableStateOf(existing?.name.orEmpty()) }
  var code by remember { mutableStateOf(existing?.code.orEmpty()) }
  var area by remember { mutableStateOf(existing?.area ?: "Jaydev Vihar") }
  var city by remember { mutableStateOf(existing?.city ?: "Bhubaneswar") }
  var pinCode by remember { mutableStateOf(existing?.pinCode ?: "751013") }
  var address by remember { mutableStateOf(existing?.address.orEmpty()) }
  var phone by remember { mutableStateOf(existing?.phone.orEmpty()) }
  var managerName by remember { mutableStateOf(existing?.managerName.orEmpty()) }
  var managerEmail by remember { mutableStateOf(existing?.managerEmail.orEmpty()) }
  var openHours by remember { mutableStateOf(existing?.openHours ?: "7:00 AM - 10:30 PM") }
  var active by remember { mutableStateOf(existing?.active ?: true) }

  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text(if (existing == null) "Add New Branch" else "Edit Branch") },
    text = {
      Column(modifier = Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Branch Name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          OutlinedTextField(value = code, onValueChange = { code = it }, label = { Text("Code (e.g. BBSR-1)") }, singleLine = true, modifier = Modifier.weight(1f))
          OutlinedTextField(value = pinCode, onValueChange = { pinCode = it }, label = { Text("PIN") }, singleLine = true, modifier = Modifier.width(100.dp))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          OutlinedTextField(value = area, onValueChange = { area = it }, label = { Text("Area") }, singleLine = true, modifier = Modifier.weight(1f))
          OutlinedTextField(value = city, onValueChange = { city = it }, label = { Text("City") }, singleLine = true, modifier = Modifier.weight(1f))
        }
        OutlinedTextField(value = address, onValueChange = { address = it }, label = { Text("Street Address") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("Branch Phone") }, singleLine = true, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = managerName, onValueChange = { managerName = it }, label = { Text("Manager Name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = managerEmail, onValueChange = { managerEmail = it }, label = { Text("Manager Email") }, singleLine = true, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = openHours, onValueChange = { openHours = it }, label = { Text("Open Hours") }, singleLine = true, modifier = Modifier.fillMaxWidth())
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
          Text("Branch Active")
          Switch(checked = active, onCheckedChange = { active = it })
        }
      }
    },
    confirmButton = {
      Button(
        onClick = {
          val (lat, lng) = GeoRouting.coordsForPinOrArea(pinCode, area)
          onSave(name, code, area, city, pinCode, address, phone, managerName, managerEmail, openHours, lat, lng, active)
        },
        enabled = !busy && name.trim().length >= 2 && code.trim().length >= 2,
      ) { Text(if (existing == null) "Create Branch" else "Save Branch") }
    },
    dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
  )
}

@Composable
private fun HireStaffDialog(
  existing: StaffMemberDoc?,
  kitchens: List<KitchenDoc>,
  busy: Boolean,
  onDismiss: () -> Unit,
  onSave: (String, String, String, UserRole, String, String?, String?, Boolean) -> Unit,
) {
  var email by remember { mutableStateOf(existing?.email ?: "") }
  var fullName by remember { mutableStateOf(existing?.fullName ?: "") }
  var phone by remember { mutableStateOf(existing?.phone ?: "") }
  var role by remember { mutableStateOf(existing?.parsedRole ?: UserRole.KITCHEN) }
  var rank by remember { mutableStateOf(existing?.rank ?: "Head Chef") }
  var selectedKitchenId by remember { mutableStateOf(existing?.kitchenId ?: kitchens.firstOrNull()?.id) }
  var notes by remember { mutableStateOf(existing?.notes ?: "") }
  var active by remember { mutableStateOf(existing?.active ?: true) }

  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text(if (existing == null) "Hire New Staff & Assign Rank" else "Update Staff Rank") },
    text = {
      Column(
        modifier = Modifier.verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        OutlinedTextField(
          value = email,
          onValueChange = { email = it },
          enabled = existing == null,
          label = { Text("Google Email Address") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth().testTag("hire_email_input"),
        )
        OutlinedTextField(
          value = fullName,
          onValueChange = { fullName = it },
          label = { Text("Full Name") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth().testTag("hire_name_input"),
        )
        OutlinedTextField(
          value = phone,
          onValueChange = { phone = it },
          label = { Text("Phone Number") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth().testTag("hire_phone_input"),
        )
        Text("Department Role", style = MaterialTheme.typography.labelLarge)
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.horizontalScroll(rememberScrollState())) {
          listOf(UserRole.KITCHEN, UserRole.DELIVERY, UserRole.CUSTOMER).forEach { r ->
            FilterChip(
              selected = role == r,
              onClick = {
                role = r
                rank = ProgyContracts.staffRanksByRole[r]?.firstOrNull() ?: "Staff"
              },
              label = { Text(r.label) },
            )
          }
        }
        Text("Assign Rank", style = MaterialTheme.typography.labelLarge)
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.horizontalScroll(rememberScrollState())) {
          ProgyContracts.staffRanksByRole[role].orEmpty().forEach { r ->
            FilterChip(selected = rank == r, onClick = { rank = r }, label = { Text(r) })
          }
        }
        OutlinedTextField(
          value = rank,
          onValueChange = { rank = it },
          label = { Text("Custom Rank Title") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth().testTag("hire_rank_input"),
        )
        if (role == UserRole.KITCHEN && kitchens.isNotEmpty()) {
          Text("Assign Kitchen", style = MaterialTheme.typography.labelLarge)
          Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.horizontalScroll(rememberScrollState())) {
            kitchens.forEach { k ->
              FilterChip(
                selected = selectedKitchenId == k.id,
                onClick = { selectedKitchenId = k.id },
                label = { Text(k.name) },
              )
            }
          }
        }
        OutlinedTextField(
          value = notes,
          onValueChange = { notes = it },
          label = { Text("Shift / Role Notes (optional)") },
          modifier = Modifier.fillMaxWidth(),
        )
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
          Text("Active Employment")
          Switch(checked = active, onCheckedChange = { active = it })
        }
      }
    },
    confirmButton = {
      Button(
        onClick = { onSave(email, fullName, phone, role, rank, selectedKitchenId, notes, active) },
        enabled = !busy,
        modifier = Modifier.testTag("hire_save_button"),
      ) { Text(if (existing == null) "Hire & Save" else "Update") }
    },
    dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
  )
}

@Composable
private fun PromoteUserDialog(
  user: UserProfile,
  kitchens: List<KitchenDoc>,
  busy: Boolean,
  onDismiss: () -> Unit,
  onSave: (UserRole, String, String?) -> Unit,
) {
  var role by remember { mutableStateOf(user.parsedRole) }
  var rank by remember { mutableStateOf(user.rank ?: "Verified Member") }
  var kitchenId by remember { mutableStateOf(user.kitchenId) }

  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text("Assign Role & Rank") },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.verticalScroll(rememberScrollState())) {
        Text("${user.displayName} (${user.email})", style = MaterialTheme.typography.bodySmall, color = Slate600)
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.horizontalScroll(rememberScrollState())) {
          listOf(UserRole.CUSTOMER, UserRole.KITCHEN, UserRole.DELIVERY).forEach { r ->
            FilterChip(selected = role == r, onClick = { role = r }, label = { Text(r.label) })
          }
        }
        OutlinedTextField(
          value = rank,
          onValueChange = { rank = it },
          label = { Text("Official Company Rank") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth(),
        )
        if (role == UserRole.KITCHEN && kitchens.isNotEmpty()) {
          Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.horizontalScroll(rememberScrollState())) {
            kitchens.forEach { k ->
              FilterChip(selected = kitchenId == k.id, onClick = { kitchenId = k.id }, label = { Text(k.name) })
            }
          }
        }
      }
    },
    confirmButton = {
      Button(onClick = { onSave(role, rank, kitchenId) }, enabled = !busy) { Text("Save") }
    },
    dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
  )
}
