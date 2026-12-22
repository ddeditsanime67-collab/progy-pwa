package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.*
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.viewmodel.NavaratnaUiState
import com.example.viewmodel.NavaratnaViewModel

@Composable
fun DeliveryDashboardScreen(
  uiState: NavaratnaUiState,
  vm: NavaratnaViewModel,
  isExpanded: Boolean,
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current
  val partner = uiState.activePartner
  var showNewPartnerForm by remember { mutableStateOf(false) }

  LazyColumn(
    modifier = modifier.fillMaxSize(),
    contentPadding = PaddingValues(16.dp),
    verticalArrangement = Arrangement.spacedBy(14.dp),
  ) {
    // Partner Switcher Header
    item {
      Surface(
        shape = RoundedCornerShape(16.dp),
        color = PureWhite,
        border = BorderStroke(1.dp, Slate200),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Column(modifier = Modifier.weight(1f)) {
              Text(partner.fullName, style = MaterialTheme.typography.headlineMedium, color = Slate900)
              Text("${partner.vehicleType} • ${partner.licenseOrId}", style = MaterialTheme.typography.bodySmall, color = Slate600)
            }
            if (partner.contractSigned) ContractVerifiedBadge() else UnsignedKitchenBadge()
          }
          Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            uiState.data.deliveryPartners.forEach { p ->
              FilterChip(
                selected = p.id == partner.id && !showNewPartnerForm,
                onClick = {
                  showNewPartnerForm = false
                  vm.selectPartnerAccount(p.id)
                },
                label = { Text(p.fullName) },
              )
            }
            AssistChip(
              onClick = { showNewPartnerForm = !showNewPartnerForm },
              leadingIcon = { Icon(Icons.Filled.PersonAdd, null, modifier = Modifier.size(16.dp)) },
              label = { Text(if (showNewPartnerForm) "Cancel New" else "+ New Partner") },
            )
          }
        }
      }
    }

    if (showNewPartnerForm) {
      item {
        DeliveryOnboardingForm(
          initialName = "",
          initialPhone = "97000-00009",
          initialVehicle = "Bike",
          initialLicense = "DL-OD-2026-",
          initialArea = "Central Zone",
          ctaLabel = "Sign Handling Contract & Join",
          onSubmit = { name, phone, vehicle, license, area, sig ->
            vm.onboardOrSignPartner(null, name, phone, vehicle, license, area, sig)
            showNewPartnerForm = false
          },
        )
      }
      return@LazyColumn
    }

    if (!partner.contractSigned || uiState.deliveryTab == DeliveryTab.CONTRACT) {
      item {
        if (partner.contractSigned) {
          VerifiedContractSummaryCard(
            title = "Signed Handling & Seal Contract",
            partyName = "${partner.fullName} (${partner.vehicleType})",
            licenseId = partner.licenseOrId,
            signedAt = partner.signedAt ?: "Verified",
            signature = partner.signature ?: partner.fullName,
            clauses = NavaratnaContracts.deliveryClauses,
          )
        } else {
          DeliveryOnboardingForm(
            initialName = partner.fullName,
            initialPhone = partner.phoneOrId,
            initialVehicle = partner.vehicleType,
            initialLicense = partner.licenseOrId,
            initialArea = partner.serviceArea,
            ctaLabel = "Sign Handling Contract & Activate",
            onSubmit = { name, phone, vehicle, license, area, sig ->
              vm.onboardOrSignPartner(partner.id, name, phone, vehicle, license, area, sig)
            },
          )
        }
      }
      item { Spacer(Modifier.height(72.dp)) }
      return@LazyColumn
    }

    when (uiState.deliveryTab) {
      DeliveryTab.PICKUPS -> {
        val available = uiState.data.orders.filter {
          it.status == OrderStatus.READY_FOR_PICKUP && it.deliveryPartnerId == null
        }
        item {
          SectionHeader(
            title = "Available Sealed Pickups",
            subtitle = "${available.size} order(s) ready for tamper-seal inspection & pickup",
          )
        }
        if (available.isEmpty()) {
          item {
            EmptyStateCard(
              icon = Icons.Filled.DeliveryDining,
              title = "No pickups waiting",
              message = "In Cloud Kitchen mode, advance an order through Quality Check -> Seal Bag & Mark Ready to dispatch it here.",
            )
          }
        } else {
          items(available, key = { it.id }) { order ->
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
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  Text("${order.id} • ${order.kitchenName}", style = MaterialTheme.typography.titleLarge, color = Slate900)
                  StatusPill("Seal ${order.tamperSealCode}", Emerald100, Emerald600, Icons.Filled.Lock)
                }
                Text("${order.customerPhone} • ${order.paymentMethod}", style = MaterialTheme.typography.labelMedium, color = Saffron700)

                AddressCopyRow(
                  label = "Pickup",
                  address = order.pickupAddress,
                  onCopy = {
                    copyTextToClipboard(context, "Pickup Address", order.pickupAddress)
                    vm.showToast("Pickup address copied")
                  },
                )
                AddressCopyRow(
                  label = "Drop-off",
                  address = order.dropOffAddress,
                  onCopy = {
                    copyTextToClipboard(context, "Drop-off Address", order.dropOffAddress)
                    vm.showToast("Drop-off address copied")
                  },
                )

                Button(
                  onClick = { vm.acceptPickup(order.id) },
                  modifier = Modifier.fillMaxWidth().testTag("accept_pickup_${order.id}"),
                ) {
                  Text("Accept Pickup (+₹45 Payout)")
                }
              }
            }
          }
        }
      }

      DeliveryTab.ACTIVE_DELIVERY -> {
        val active = uiState.data.orders.filter {
          it.deliveryPartnerId == partner.id && it.status != OrderStatus.DELIVERED
        }
        item {
          SectionHeader(
            title = "Active Delivery",
            subtitle = "Inspect kitchen seal intact before marking picked up",
          )
        }
        if (active.isEmpty()) {
          item {
            EmptyStateCard(
              icon = Icons.Filled.Route,
              title = "No active delivery",
              message = "Accept a pickup from the Pickups tab to inspect the tamper seal and deliver.",
            )
          }
        } else {
          items(active, key = { it.id }) { order ->
            val progress = if (order.status == OrderStatus.PICKED_UP) 0.78f else 0.35f
            Surface(
              shape = RoundedCornerShape(16.dp),
              color = PureWhite,
              border = BorderStroke(1.5.dp, if (order.sealVerified) Emerald500 else Saffron600),
              modifier = Modifier.fillMaxWidth(),
            ) {
              Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  Text("${order.id} • ${order.kitchenName}", style = MaterialTheme.typography.titleLarge, color = Slate900)
                  StatusPill(
                    text = if (order.sealVerified) "Seal Verified" else "Check Seal",
                    containerColor = if (order.sealVerified) Emerald100 else Amber100,
                    contentColor = if (order.sealVerified) Emerald600 else Amber600,
                    icon = Icons.Filled.VerifiedUser,
                  )
                }
                LinearProgressIndicator(
                  progress = { progress },
                  color = if (order.sealVerified) Emerald500 else Saffron600,
                  trackColor = Slate200,
                  modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(50)),
                )
                Text("Tamper Seal Code: ${order.tamperSealCode}", style = MaterialTheme.typography.titleMedium, color = Slate900)
                AddressCopyRow("Pickup", order.pickupAddress) {
                  copyTextToClipboard(context, "Pickup", order.pickupAddress)
                  vm.showToast("Pickup address copied")
                }
                AddressCopyRow("Drop-off", order.dropOffAddress) {
                  copyTextToClipboard(context, "Drop-off", order.dropOffAddress)
                  vm.showToast("Drop-off address copied")
                }
                Text("Customer: ${order.customerName} • ${order.customerPhone} • ${order.paymentMethod}", style = MaterialTheme.typography.bodySmall, color = Slate600)

                if (order.status != OrderStatus.PICKED_UP) {
                  Button(
                    onClick = { vm.confirmSealAndPickup(order.id) },
                    colors = ButtonDefaults.buttonColors(containerColor = Emerald600),
                    modifier = Modifier.fillMaxWidth().testTag("confirm_seal_pickup_${order.id}"),
                  ) {
                    Icon(Icons.Filled.Verified, null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Confirm Tamper Seal Intact & Pick Up")
                  }
                } else {
                  Button(
                    onClick = { vm.markDelivered(order.id) },
                    modifier = Modifier.fillMaxWidth().testTag("mark_delivered_${order.id}"),
                  ) {
                    Icon(Icons.Filled.CheckCircle, null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Mark Delivered (+₹45)")
                  }
                }
              }
            }
          }
        }
      }

      DeliveryTab.RETURNS_EARNINGS -> {
        item {
          SectionHeader(
            title = "Earnings & Return Verification",
            subtitle = "Inspect disputed meals objectively under the Fair Refund Rule",
          )
        }
        item {
          if (isExpanded) {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
              MetricStatCard("Completed Deliveries", "${partner.completedDeliveries}", SkyInfo, Icons.Filled.CheckCircle, Modifier.weight(1f))
              MetricStatCard("Today's Earnings", "₹${partner.earnings}", Emerald600, Icons.Filled.Payments, Modifier.weight(1f))
              MetricStatCard("On-Time Streak", "${partner.onTimeStreak} orders", Saffron600, Icons.Filled.LocalFireDepartment, Modifier.weight(1f))
            }
          } else {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
              Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                MetricStatCard("Deliveries", "${partner.completedDeliveries}", SkyInfo, Icons.Filled.CheckCircle, Modifier.weight(1f))
                MetricStatCard("Earnings", "₹${partner.earnings}", Emerald600, Icons.Filled.Payments, Modifier.weight(1f))
              }
              MetricStatCard("On-Time Streak", "${partner.onTimeStreak} consecutive deliveries", Saffron600, Icons.Filled.LocalFireDepartment, Modifier.fillMaxWidth())
            }
          }
        }
        item {
          Text("Disputed Return Queue", style = MaterialTheme.typography.titleLarge, color = Slate900)
        }
        if (uiState.data.disputes.isEmpty()) {
          item {
            EmptyStateCard(
              icon = Icons.Filled.TaskAlt,
              title = "No open return claims",
              message = "File a quality return claim on a delivered order in Customer Mode to test the 50% penalty verification flow here.",
            )
          }
        } else {
          items(uiState.data.disputes, key = { it.id }) { d ->
            Surface(
              shape = RoundedCornerShape(16.dp),
              color = PureWhite,
              border = BorderStroke(1.dp, if (d.status == DisputeStatus.VERIFIED_BREACH) Crimson100 else Slate200),
              modifier = Modifier.fillMaxWidth(),
            ) {
              Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  Text("${d.id} • Order ${d.orderId}", style = MaterialTheme.typography.titleMedium, color = Slate900)
                  StatusPill(
                    text = d.status.label,
                    containerColor = when (d.status) {
                      DisputeStatus.PENDING -> Amber100
                      DisputeStatus.VERIFIED_BREACH -> Crimson100
                      DisputeStatus.REJECTED -> Slate200
                    },
                    contentColor = when (d.status) {
                      DisputeStatus.PENDING -> Amber600
                      DisputeStatus.VERIFIED_BREACH -> Crimson700
                      DisputeStatus.REJECTED -> Slate700
                    },
                  )
                }
                Text("Reason: ${d.reason}", style = MaterialTheme.typography.bodyMedium, color = Slate800)
                Text("50% Kitchen Penalty Impact: ₹${d.penaltyAmount}", style = MaterialTheme.typography.labelLarge, color = Crimson700)
                if (d.photoUri != null) {
                  UriThumbnailImage(
                    uriString = d.photoUri,
                    contentDescription = "Customer return proof",
                    modifier = Modifier.fillMaxWidth().height(120.dp).clip(RoundedCornerShape(10.dp)),
                  )
                }
                if (d.status == DisputeStatus.PENDING) {
                  Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                      onClick = { vm.resolveDispute(d.id, approvePenalty = true) },
                      colors = ButtonDefaults.buttonColors(containerColor = Crimson600),
                      modifier = Modifier.fillMaxWidth().testTag("approve_penalty_${d.id}"),
                    ) {
                      Text("Verify Uneaten Meal → Approve 50% Kitchen Penalty")
                    }
                    OutlinedButton(
                      onClick = { vm.resolveDispute(d.id, approvePenalty = false) },
                      modifier = Modifier.fillMaxWidth().testTag("reject_cashback_${d.id}"),
                    ) {
                      Text("Meal Finished → Reject Cashback")
                    }
                  }
                } else {
                  Text(d.resolutionNote, style = MaterialTheme.typography.bodySmall, color = Slate600)
                }
              }
            }
          }
        }
      }

      DeliveryTab.CONTRACT -> Unit
    }

    item { Spacer(Modifier.height(72.dp)) }
  }
}

@Composable
private fun AddressCopyRow(
  label: String,
  address: String,
  onCopy: () -> Unit,
) {
  Surface(shape = RoundedCornerShape(10.dp), color = Slate100, modifier = Modifier.fillMaxWidth()) {
    Row(
      modifier = Modifier.padding(start = 10.dp, end = 2.dp, top = 4.dp, bottom = 4.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      Column(modifier = Modifier.weight(1f)) {
        Text(label.uppercase(), style = MaterialTheme.typography.labelSmall, color = Slate500)
        Text(address, style = MaterialTheme.typography.bodySmall, color = Slate800)
      }
      IconButton(onClick = onCopy) {
        Icon(Icons.Filled.ContentCopy, contentDescription = "Copy $label address", tint = Saffron600, modifier = Modifier.size(18.dp))
      }
    }
  }
}
