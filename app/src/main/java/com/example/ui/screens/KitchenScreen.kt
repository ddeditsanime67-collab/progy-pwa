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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.*
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.viewmodel.NavaratnaUiState
import com.example.viewmodel.NavaratnaViewModel

@Composable
fun KitchenDashboardScreen(
  uiState: NavaratnaUiState,
  vm: NavaratnaViewModel,
  isExpanded: Boolean,
  modifier: Modifier = Modifier,
) {
  val kitchen = uiState.activeKitchen
  var showNewKitchenForm by remember { mutableStateOf(false) }

  LazyColumn(
    modifier = modifier.fillMaxSize(),
    contentPadding = PaddingValues(16.dp),
    verticalArrangement = Arrangement.spacedBy(14.dp),
  ) {
    // Kitchen Account Switcher Header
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
              Text(kitchen.name, style = MaterialTheme.typography.headlineMedium, color = Slate900)
              Text("${kitchen.hygieneId} • ${kitchen.ownerName}", style = MaterialTheme.typography.bodySmall, color = Slate600)
            }
            if (kitchen.contractSigned) ContractVerifiedBadge() else UnsignedKitchenBadge()
          }
          Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            uiState.data.kitchens.forEach { k ->
              FilterChip(
                selected = k.id == kitchen.id && !showNewKitchenForm,
                onClick = {
                  showNewKitchenForm = false
                  vm.selectKitchenAccount(k.id)
                },
                label = { Text(if (k.contractSigned) k.name else "${k.name} (Unsigned)") },
              )
            }
            AssistChip(
              onClick = { showNewKitchenForm = !showNewKitchenForm },
              leadingIcon = { Icon(Icons.Filled.AddBusiness, null, modifier = Modifier.size(16.dp)) },
              label = { Text(if (showNewKitchenForm) "Cancel New" else "+ New Kitchen Onboarding") },
            )
          }
        }
      }
    }

    // Mandatory onboarding gate if kitchen hasn't signed contract OR user clicked "+ New Kitchen"
    if (showNewKitchenForm) {
      item {
        KitchenOnboardingForm(
          initialName = "",
          initialOwner = "",
          initialPhone = "98000-00009",
          initialHygiene = "FSSAI-OD-2026-",
          initialAddress = "",
          initialSpecialty = "North Indian • Daily Tiffin",
          ctaLabel = "Sign Contract & Onboard Kitchen",
          onSubmit = { name, owner, phone, hygiene, address, specialty, sig ->
            vm.onboardNewKitchen(name, owner, phone, hygiene, address, specialty, sig)
            showNewKitchenForm = false
          },
        )
      }
      return@LazyColumn
    }

    if (!kitchen.contractSigned || uiState.kitchenTab == KitchenTab.CONTRACT) {
      item {
        if (!kitchen.contractSigned) {
          Surface(
            shape = RoundedCornerShape(12.dp),
            color = Amber50,
            border = BorderStroke(1.dp, Amber500),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Row(
              modifier = Modifier.padding(12.dp),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Icon(Icons.Filled.WarningAmber, null, tint = Amber600)
              Text(
                "Mandatory Step: Sign the Progy Quality Assurance Contract (including the 50% penalty clause) to unlock Active Orders & Payouts.",
                style = MaterialTheme.typography.bodySmall,
                color = Slate900,
              )
            }
          }
        } else {
          VerifiedContractSummaryCard(
            title = "Signed Quality Assurance Contract",
            partyName = "${kitchen.name} (${kitchen.ownerName})",
            licenseId = kitchen.hygieneId,
            signedAt = kitchen.signedAt ?: "Verified",
            signature = kitchen.signature ?: kitchen.ownerName,
            clauses = NavaratnaContracts.kitchenClauses,
          )
        }
      }
      if (!kitchen.contractSigned) {
        item {
          KitchenOnboardingForm(
            initialName = kitchen.name,
            initialOwner = kitchen.ownerName,
            initialPhone = kitchen.phoneOrId,
            initialHygiene = kitchen.hygieneId,
            initialAddress = kitchen.pickupAddress,
            initialSpecialty = kitchen.specialty,
            isExistingKitchen = true,
            ctaLabel = "Sign Contract & Activate Kitchen",
            onSubmit = { _, _, _, hygiene, address, _, sig ->
              vm.signExistingKitchenContract(kitchen.id, sig, hygiene, address)
            },
          )
        }
      }
      item { Spacer(Modifier.height(72.dp)) }
      return@LazyColumn
    }

    when (uiState.kitchenTab) {
      KitchenTab.ACTIVE_ORDERS -> {
        val kitchenOrders = uiState.data.orders.filter { it.kitchenId == kitchen.id }
        item {
          SectionHeader(
            title = "Active Kitchen Queue",
            subtitle = "${kitchenOrders.size} order(s) for ${kitchen.name}",
          )
        }
        if (kitchenOrders.isEmpty()) {
          item {
            EmptyStateCard(
              icon = Icons.Filled.SoupKitchen,
              title = "No orders for this kitchen",
              message = "Switch to Customer Mode and place a sealed order from ${kitchen.name} to see it appear live here.",
            )
          }
        } else {
          items(kitchenOrders, key = { it.id }) { order ->
            KitchenOrderQueueCard(order = order, vm = vm)
          }
        }
      }

      KitchenTab.DAILY_MEALS -> {
        val subs = uiState.data.subscriptions.filter { it.kitchenId == kitchen.id }
        item {
          SectionHeader(
            title = "Daily Meal Prep Schedule",
            subtitle = "${subs.count { it.status == SubscriptionStatus.ACTIVE }} active tiffin subscription(s)",
            action = {
              Button(
                onClick = { vm.batchMarkSubscriptionsReady(kitchen.id) },
                modifier = Modifier.testTag("batch_mark_ready_button"),
              ) {
                Icon(Icons.Filled.DoneAll, null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text("Batch Ready")
              }
            },
          )
        }
        if (subs.isEmpty()) {
          item {
            EmptyStateCard(
              icon = Icons.Filled.CalendarMonth,
              title = "No subscriptions assigned",
              message = "Switch to Ghar Ka Tiffin or subscribe to a Daily Meal plan in Customer Mode.",
            )
          }
        } else {
          items(subs, key = { it.id }) { sub ->
            Surface(
              shape = RoundedCornerShape(16.dp),
              color = PureWhite,
              border = BorderStroke(1.dp, Slate200),
              modifier = Modifier.fillMaxWidth(),
            ) {
              Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  Text(sub.planName, style = MaterialTheme.typography.titleMedium, color = Slate900)
                  StatusPill(
                    text = sub.status.label,
                    containerColor = if (sub.status == SubscriptionStatus.ACTIVE) Emerald100 else Slate200,
                    contentColor = if (sub.status == SubscriptionStatus.ACTIVE) Emerald600 else Slate700,
                  )
                }
                Text("${sub.mealType} • ${sub.timeSlot} • ${sub.durationLabel}", style = MaterialTheme.typography.bodySmall, color = Slate600)
                Text("Drop-off: ${sub.deliveryAddress}", style = MaterialTheme.typography.bodySmall, color = Slate500)
              }
            }
          }
        }
      }

      KitchenTab.PAYOUT_LEDGER -> {
        val kOrders = uiState.data.orders.filter { it.kitchenId == kitchen.id }
        val kDisputes = uiState.data.disputes.filter {
          it.kitchenId == kitchen.id && it.status == DisputeStatus.VERIFIED_BREACH
        }
        val gross = kOrders.sumOf { it.total }
        val penalties = kDisputes.sumOf { it.penaltyAmount }
        val net = (gross - penalties).coerceAtLeast(0)

        item {
          SectionHeader(
            title = "Payout & 50% Penalty Ledger",
            subtitle = "Automatic deduction ledger for verified food-quality breaches",
          )
        }
        item {
          if (isExpanded) {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
              MetricStatCard("Gross Sales", "₹$gross", Saffron600, Icons.Filled.Payments, Modifier.weight(1f), "${kOrders.size} orders")
              MetricStatCard("50% Penalties", "-₹$penalties", Crimson600, Icons.Filled.Gavel, Modifier.weight(1f), "${kDisputes.size} verified breach(es)")
              MetricStatCard("Net Payout", "₹$net", Emerald600, Icons.Filled.AccountBalanceWallet, Modifier.weight(1f), "After deductions")
            }
          } else {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
              Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                MetricStatCard("Gross Sales", "₹$gross", Saffron600, Icons.Filled.Payments, Modifier.weight(1f))
                MetricStatCard("50% Penalties", "-₹$penalties", Crimson600, Icons.Filled.Gavel, Modifier.weight(1f))
              }
              MetricStatCard("Net Payout", "₹$net", Emerald600, Icons.Filled.AccountBalanceWallet, Modifier.fillMaxWidth(), "Real-time payout after verified breach deductions")
            }
          }
        }
        item {
          Surface(
            shape = RoundedCornerShape(16.dp),
            color = PureWhite,
            border = BorderStroke(1.dp, Slate200),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
              Text("Order Breakdown", style = MaterialTheme.typography.titleLarge, color = Slate900)
              if (kOrders.isEmpty()) {
                Text("No orders recorded for this kitchen yet.", style = MaterialTheme.typography.bodyMedium, color = Slate600)
              } else {
                kOrders.forEach { o ->
                  val breach = kDisputes.find { it.orderId == o.id }
                  Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                  ) {
                    Column(modifier = Modifier.weight(1f)) {
                      Text("${o.id} • ${o.status.label}", style = MaterialTheme.typography.titleSmall, color = Slate900)
                      Text("${o.paymentMethod} • Seal ${o.tamperSealCode}", style = MaterialTheme.typography.bodySmall, color = Slate500)
                    }
                    Column(horizontalAlignment = Alignment.End) {
                      Text("₹${o.total}", style = MaterialTheme.typography.titleSmall, color = Slate900, fontWeight = FontWeight.Bold)
                      if (breach != null) {
                        Text("-₹${breach.penaltyAmount} (50%)", style = MaterialTheme.typography.labelSmall, color = Crimson600)
                      } else {
                        Text("Clean", style = MaterialTheme.typography.labelSmall, color = Emerald600)
                      }
                    }
                  }
                  HorizontalDivider(color = Slate100)
                }
              }
            }
          }
        }
      }

      KitchenTab.CONTRACT -> Unit
    }

    item { Spacer(Modifier.height(72.dp)) }
  }
}

@Composable
private fun KitchenOrderQueueCard(order: Order, vm: NavaratnaViewModel) {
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
        Text("${order.id} • ₹${order.total}", style = MaterialTheme.typography.titleLarge, color = Slate900)
        StatusPill(
          text = order.status.label,
          containerColor = when (order.status) {
            OrderStatus.DELIVERED -> Emerald100
            OrderStatus.READY_FOR_PICKUP -> SkyInfoContainer
            else -> Saffron100
          },
          contentColor = when (order.status) {
            OrderStatus.DELIVERED -> Emerald600
            OrderStatus.READY_FOR_PICKUP -> SkyInfo
            else -> Saffron700
          },
        )
      }
      Text(order.items.joinToString(", ") { "${it.quantity}x ${it.name}" }, style = MaterialTheme.typography.bodyMedium, color = Slate800)
      Surface(shape = RoundedCornerShape(10.dp), color = Slate100, modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
          Text("Customer: ${order.customerName} • ${order.customerPhone}", style = MaterialTheme.typography.bodySmall, color = Slate800)
          Text("Payment: ${order.paymentMethod}", style = MaterialTheme.typography.bodySmall, color = Slate700)
          Text("Deliver to: ${order.dropOffAddress}", style = MaterialTheme.typography.bodySmall, color = Slate600)
        }
      }
      Text("Batch: ${order.batchTrace.fssaiBatchId} • Seal: ${order.tamperSealCode}", style = MaterialTheme.typography.labelSmall, color = Emerald600)

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.End,
      ) {
        when (order.status) {
          OrderStatus.PLACED -> Button(
            onClick = { vm.advanceOrderByKitchen(order.id, OrderStatus.ACCEPTED) },
            modifier = Modifier.testTag("accept_order_${order.id}"),
          ) { Text("Accept Order") }
          OrderStatus.ACCEPTED -> Button(
            onClick = { vm.advanceOrderByKitchen(order.id, OrderStatus.PREPARING) },
            modifier = Modifier.testTag("start_preparing_${order.id}"),
          ) { Text("Start Preparing") }
          OrderStatus.PREPARING -> Button(
            onClick = { vm.advanceOrderByKitchen(order.id, OrderStatus.QUALITY_CHECKED) },
            colors = ButtonDefaults.buttonColors(containerColor = Amber600),
            modifier = Modifier.testTag("quality_check_${order.id}"),
          ) { Text("Run Quality & Temp Check") }
          OrderStatus.QUALITY_CHECKED -> Button(
            onClick = { vm.openSealDialog(order.id) },
            colors = ButtonDefaults.buttonColors(containerColor = Emerald600),
            modifier = Modifier.testTag("seal_mark_ready_${order.id}"),
          ) { Text("Seal Bag & Mark Ready") }
          OrderStatus.READY_FOR_PICKUP -> StatusPill("Waiting for Partner Pickup", SkyInfoContainer, SkyInfo, Icons.Filled.DeliveryDining)
          OrderStatus.PICKED_UP -> StatusPill("In Transit • Seal Verified", Emerald100, Emerald600, Icons.Filled.LocalShipping)
          OrderStatus.DELIVERED -> StatusPill("Delivered", Emerald100, Emerald600, Icons.Filled.CheckCircle)
        }
      }
    }
  }
}

@Composable
fun VerifiedContractSummaryCard(
  title: String,
  partyName: String,
  licenseId: String,
  signedAt: String,
  signature: String,
  clauses: List<Pair<String, String>>,
) {
  Surface(
    shape = RoundedCornerShape(18.dp),
    color = PureWhite,
    border = BorderStroke(1.5.dp, Emerald500),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(title, style = MaterialTheme.typography.titleLarge, color = Slate900, modifier = Modifier.weight(1f))
        ContractVerifiedBadge()
      }
      Surface(shape = RoundedCornerShape(10.dp), color = Emerald50, modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
          Text("Entity: $partyName", style = MaterialTheme.typography.titleSmall, color = Slate900)
          Text("ID / Ref: $licenseId", style = MaterialTheme.typography.bodySmall, color = Slate700)
          Text("Digital Signature: $signature • Signed $signedAt", style = MaterialTheme.typography.labelSmall, color = Emerald600)
        }
      }
      clauses.forEach { (h, b) ->
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
          Text(h, style = MaterialTheme.typography.labelLarge, color = if (h.contains("50%")) Crimson700 else Slate900)
          Text(b, style = MaterialTheme.typography.bodySmall, color = Slate600)
        }
      }
    }
  }
}
