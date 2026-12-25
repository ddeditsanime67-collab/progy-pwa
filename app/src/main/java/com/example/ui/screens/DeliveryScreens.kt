package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.*
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.viewmodel.ProgyViewModel

@Composable
fun DeliveryDashboard(
  vm: ProgyViewModel,
  profile: UserProfile,
  onToggleLanguage: () -> Unit = {},
  onSignOut: () -> Unit,
) {
  val context = LocalContext.current
  val s = com.example.i18n.LocalProgyStrings.current
  val partner by vm.deliveryPartner.collectAsStateWithLifecycle()
  val availablePickups by vm.availablePickups.collectAsStateWithLifecycle()
  val myDeliveries by vm.myDeliveries.collectAsStateWithLifecycle()
  val pendingDisputes by vm.pendingDisputes.collectAsStateWithLifecycle()
  val busy by vm.busy.collectAsStateWithLifecycle()

  var tab by remember { mutableIntStateOf(0) }
  var showProfileDialog by remember { mutableStateOf(false) }
  var showJobDialog by remember { mutableStateOf(false) }

  val activeOrders = myDeliveries.filter { it.parsedStatus != OrderStatus.DELIVERED }

  Scaffold(
    topBar = {
      ProgyTopBar(
        profile = profile,
        subtitle = partner?.let { "${it.vehicleType} • ${it.serviceArea}" } ?: s.deliveryProtocolTitle,
        onToggleLanguage = onToggleLanguage,
        onSignOut = onSignOut,
      )
    },
    containerColor = WarmCanvas,
    bottomBar = {
      NavigationBar(containerColor = PureWhite) {
        NavigationBarItem(selected = tab == 0, onClick = { tab = 0 }, icon = { Icon(Icons.Filled.LocalShipping, contentDescription = s.dTabPickups) }, label = { Text(s.dTabPickups) })
        NavigationBarItem(selected = tab == 1, onClick = { tab = 1 }, icon = { Icon(Icons.Filled.Route, contentDescription = s.dTabActive) }, label = { Text(s.dTabActive) })
        NavigationBarItem(selected = tab == 2, onClick = { tab = 2 }, icon = { Icon(Icons.Filled.VerifiedUser, contentDescription = s.dTabEarnings) }, label = { Text(s.dTabEarnings) })
        NavigationBarItem(selected = tab == 3, onClick = { tab = 3 }, icon = { Icon(Icons.Filled.Badge, contentDescription = s.dTabProfile) }, label = { Text(s.dTabProfile) })
      }
    },
  ) { innerPadding ->
    if (partner == null) {
      Column(
        modifier = Modifier.fillMaxSize().padding(innerPadding).verticalScroll(rememberScrollState()).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
      ) {
        EmptyStateCard(
          icon = Icons.Filled.DeliveryDining,
          title = "Complete Delivery Partner Setup",
          message = "Add your vehicle details, ID/license, and sign the Tamper Seal Handling Contract to start accepting sealed pickups.",
          ctaLabel = "Complete Partner Onboarding",
          onCtaClick = { showProfileDialog = true },
        )
        OutlinedButton(
          onClick = { showJobDialog = true },
          modifier = Modifier.fillMaxWidth().height(48.dp),
        ) {
          Icon(Icons.Filled.WorkOutline, contentDescription = null, modifier = Modifier.size(18.dp))
          Spacer(Modifier.width(8.dp))
          Text("Job Application (Upload FSSAI & Contract)")
        }
        ContractClauseCard(ProgyContracts.DELIVERY_CONTRACT_TITLE, ProgyContracts.DELIVERY_CONTRACT_CLAUSES)
      }
    } else {
      val p = partner!!
      LazyColumn(
        modifier = Modifier.fillMaxSize().padding(innerPadding),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        when (tab) {
          0 -> {
            item {
              SectionHeader("Sealed Pickups Ready (${availablePickups.size})", "Inspect tamper seal before accepting transit")
            }
            if (availablePickups.isEmpty()) {
              item {
                EmptyStateCard(Icons.Filled.Inventory2, "No sealed pickups right now", "When a cloud kitchen seals an order and marks it Ready for Pickup, it appears here live.")
              }
            } else {
              items(availablePickups, key = { it.id }) { order ->
                Surface(
                  shape = RoundedCornerShape(16.dp),
                  color = PureWhite,
                  border = BorderStroke(1.dp, Slate200),
                  modifier = Modifier.fillMaxWidth(),
                ) {
                  Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                      Text(order.kitchenName, style = MaterialTheme.typography.titleMedium, color = Slate900)
                      StatusPill("Seal: ${order.tamperSealCode}", Emerald100, Emerald600, Icons.Filled.Lock)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                      if (order.isScheduledLunch) {
                        StatusPill("THERMAL BAG PRIORITY", Amber100, Amber600, Icons.Filled.LocalFireDepartment)
                      } else {
                        StatusPill("FOIL WRAP • ≤3.5km", SkyInfoContainer, SkyInfo, Icons.Filled.Bolt)
                      }
                      StatusPill("Keep Upright", Slate100, Slate700)
                    }
                    Text("Pickup: ${order.pickupAddress}", style = MaterialTheme.typography.bodySmall, color = Slate700)
                    Text("Drop-off (${order.distanceKm} km): ${order.dropOffAddress}", style = MaterialTheme.typography.bodySmall, color = Slate600)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                      OutlinedButton(
                        onClick = {
                          copyTextToClipboard(context, "Delivery Address", "${order.pickupAddress} -> ${order.dropOffAddress}")
                          vm.toast("Addresses copied!")
                        },
                      ) {
                        Icon(Icons.Filled.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Copy")
                      }
                      Button(
                        onClick = { vm.acceptPickup(order.id, p.fullName) },
                        modifier = Modifier.weight(1f),
                      ) {
                        Text("Accept Pickup (+₹45)")
                      }
                    }
                  }
                }
              }
            }
          }

          1 -> {
            item {
              SectionHeader("Active Deliveries (${activeOrders.size})", "Verify tamper seal intact before leaving kitchen")
            }
            if (activeOrders.isEmpty()) {
              item {
                EmptyStateCard(Icons.Filled.DeliveryDining, "No active trip", "Accept a sealed pickup from the Pickups tab to start delivering.")
              }
            } else {
              items(activeOrders, key = { it.id }) { order ->
                Surface(
                  shape = RoundedCornerShape(16.dp),
                  color = PureWhite,
                  border = BorderStroke(1.5.dp, if (order.sealVerified) Emerald500 else Amber500),
                  modifier = Modifier.fillMaxWidth(),
                ) {
                  Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("${order.kitchenName} → ${order.customerName}", style = MaterialTheme.typography.titleMedium, color = Slate900)
                    Text("Phone: ${order.customerPhone}", style = MaterialTheme.typography.bodySmall, color = Slate700)
                    Text("Drop-off: ${order.dropOffAddress}", style = MaterialTheme.typography.bodySmall, color = Slate600)
                    StatusPill("Seal Code: ${order.tamperSealCode}", Emerald100, Emerald600, Icons.Filled.Lock)
                    if (!order.sealVerified) {
                      Button(onClick = { vm.confirmSealAndPickUp(order.id) }, modifier = Modifier.fillMaxWidth()) {
                        Icon(Icons.Filled.Verified, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Confirm Seal Intact & Pick Up")
                      }
                    } else {
                      Button(
                        onClick = { vm.markDelivered(order.id, p) },
                        colors = ButtonDefaults.buttonColors(containerColor = Emerald600),
                        modifier = Modifier.fillMaxWidth(),
                      ) {
                        Icon(Icons.Filled.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Mark Delivered (+₹45)")
                      }
                    }
                  }
                }
              }
            }
          }

          2 -> {
            item {
              SectionHeader("Earnings & Return Audits", "Track completed deliveries and pending quality claims")
            }
            item {
              Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                MetricStatCard("Earnings", "₹${p.earnings}", Emerald600, Icons.Filled.AccountBalanceWallet, Modifier.weight(1f))
                MetricStatCard("Deliveries", "${p.completedDeliveries}", Saffron600, Icons.Filled.LocalShipping, Modifier.weight(1f))
              }
            }
            item {
              MetricStatCard("On-Time Streak", "${p.onTimeStreak}", Amber600, Icons.Filled.Bolt, Modifier.fillMaxWidth(), "Verified seal deliveries")
            }
            item {
              Text("Pending Return Claims (${pendingDisputes.size})", style = MaterialTheme.typography.titleLarge, color = Slate900)
            }
            if (pendingDisputes.isEmpty()) {
              item {
                EmptyStateCard(Icons.Filled.VerifiedUser, "No pending return claims", "Disputed unconsumed meal checks will appear here for doorstep verification.")
              }
            } else {
              items(pendingDisputes, key = { it.id }) { d ->
                Surface(
                  shape = RoundedCornerShape(16.dp),
                  color = Crimson50,
                  border = BorderStroke(1.dp, Crimson100),
                  modifier = Modifier.fillMaxWidth(),
                ) {
                  Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Strict Refund Claim • ${d.reason}", style = MaterialTheme.typography.titleSmall, color = Crimson700, fontWeight = FontWeight.Bold)
                    if (!d.details.isNullOrBlank()) {
                      Text(d.details, style = MaterialTheme.typography.bodySmall, color = Slate800)
                    }
                    StatusPill("Manual Admin Photo Review Pending", Amber100, Amber600)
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
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                  Text(p.fullName, style = MaterialTheme.typography.titleLarge, color = Slate900)
                  if (!profile.rank.isNullOrBlank()) RankChip(profile.rank)
                  ContractVerifiedBadge()
                  Text("Vehicle: ${p.vehicleType} • ID: ${p.licenseId}", style = MaterialTheme.typography.bodyMedium, color = Slate700)
                  Text("Service Area: ${p.serviceArea} (${p.pinCode})", style = MaterialTheme.typography.bodySmall, color = Slate600)
                  Text("Signed by: ${p.signature}", style = MaterialTheme.typography.labelMedium, color = Emerald600)
                  OutlinedButton(onClick = { showProfileDialog = true }) { Text("Update Partner Details") }
                  Button(
                    onClick = { showJobDialog = true },
                    modifier = Modifier.fillMaxWidth(),
                  ) {
                    Icon(Icons.Filled.WorkOutline, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Job: Upload FSSAI & Contract Paper")
                  }
                }
              }
            }
            item { ContractClauseCard(ProgyContracts.DELIVERY_CONTRACT_TITLE, ProgyContracts.DELIVERY_CONTRACT_CLAUSES) }
          }
        }
      }
    }
  }

  if (showJobDialog) {
    JobApplicationDialog(
      profile = profile,
      defaultRole = "DELIVERY",
      busy = busy,
      onDismiss = { showJobDialog = false },
      onSubmit = { name, phone, role, fssaiCode, fssaiPhoto, contractPhoto, agreed50, notes ->
        vm.submitJobApplication(profile, name, phone, role, fssaiCode, fssaiPhoto, contractPhoto, agreed50, notes) {
          showJobDialog = false
        }
      },
    )
  }

  if (showProfileDialog) {
    DeliveryProfileDialog(
      existing = partner,
      defaultName = profile.displayName,
      defaultPhone = profile.phone,
      busy = busy,
      onDismiss = { showProfileDialog = false },
      onSave = { name, phone, vehicle, license, area, pin, sig, active, protocolAccepted ->
        vm.saveDeliveryPartner(partner, name, phone, vehicle, license, area, pin, sig, active, protocolAccepted) {
          showProfileDialog = false
        }
      },
    )
  }
}

@Composable
private fun DeliveryProfileDialog(
  existing: DeliveryPartnerDoc?,
  defaultName: String,
  defaultPhone: String,
  busy: Boolean,
  onDismiss: () -> Unit,
  onSave: (String, String, String, String, String, String, String, Boolean, Boolean) -> Unit,
) {
  val s = com.example.i18n.LocalProgyStrings.current
  var fullName by remember { mutableStateOf(existing?.fullName ?: defaultName) }
  var phone by remember { mutableStateOf(existing?.phone ?: defaultPhone) }
  var vehicleType by remember { mutableStateOf(existing?.vehicleType ?: ProgyContracts.vehicleTypes.first()) }
  var licenseId by remember { mutableStateOf(existing?.licenseId ?: "") }
  var serviceArea by remember { mutableStateOf(existing?.serviceArea ?: GeoRouting.areaPresets.first().area) }
  var pinCode by remember { mutableStateOf(existing?.pinCode ?: GeoRouting.areaPresets.first().pinCode) }
  var signature by remember { mutableStateOf(existing?.signature ?: "") }
  var agreed by remember { mutableStateOf(existing?.contractSigned ?: false) }
  val checkedPoints = remember {
    mutableStateListOf(
      *(ProgyContracts.DELIVERY_HANDLING_CHECKPOINTS.map { existing?.handlingProtocolAccepted == true }.toTypedArray())
    )
  }
  val allChecked = checkedPoints.all { it }

  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text(s.deliveryProtocolTitle) },
    text = {
      Column(modifier = Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedTextField(value = fullName, onValueChange = { fullName = it }, label = { Text(s.fullName) }, singleLine = true, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text(s.mobileNumber) }, singleLine = true, modifier = Modifier.fillMaxWidth())
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.horizontalScroll(rememberScrollState())) {
          ProgyContracts.vehicleTypes.forEach { v ->
            FilterChip(selected = vehicleType == v, onClick = { vehicleType = v }, label = { Text(v) })
          }
        }
        OutlinedTextField(value = licenseId, onValueChange = { licenseId = it }, label = { Text("Driving License / Govt ID") }, singleLine = true, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = serviceArea, onValueChange = { serviceArea = it }, label = { Text("Service Area") }, singleLine = true, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = pinCode, onValueChange = { pinCode = it }, label = { Text("PIN Code") }, singleLine = true, modifier = Modifier.fillMaxWidth())
        val localizedCheckpoints = com.example.i18n.ProgyContractsI18n.handlingCheckpoints(com.example.i18n.LocalAppLanguage.current)
        val localizedDeliveryContract = com.example.i18n.ProgyContractsI18n.deliveryContract(com.example.i18n.LocalAppLanguage.current)
        ContractClauseCard(ProgyContracts.DELIVERY_CONTRACT_TITLE, ProgyContracts.DELIVERY_CONTRACT_CLAUSES)
        Text(localizedCheckpoints.title, style = MaterialTheme.typography.labelLarge, color = Slate900)
        localizedCheckpoints.checkpoints.forEachIndexed { idx, label ->
          Row(verticalAlignment = Alignment.CenterVertically) {
            Checkbox(checked = checkedPoints[idx], onCheckedChange = { checkedPoints[idx] = it })
            Text(label, style = MaterialTheme.typography.bodySmall, color = Slate700)
          }
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
          Checkbox(checked = agreed, onCheckedChange = { agreed = it })
          Text(s.deliveryAgreementCheck, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
        }
        OutlinedTextField(value = signature, onValueChange = { signature = it }, label = { Text(localizedDeliveryContract.signatureLabel) }, singleLine = true, modifier = Modifier.fillMaxWidth())
      }
    },
    confirmButton = {
      Button(
        onClick = { onSave(fullName, phone, vehicleType, licenseId, serviceArea, pinCode, signature, true, allChecked) },
        enabled = agreed && allChecked && !busy,
      ) { Text("Save & Activate") }
    },
    dismissButton = { TextButton(onClick = onDismiss) { Text(s.cancel) } },
  )
}
