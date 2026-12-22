package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.*
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.viewmodel.NavaratnaUiState
import com.example.viewmodel.NavaratnaViewModel

@Composable
fun CustomerTrackTraceScreen(
  uiState: NavaratnaUiState,
  vm: NavaratnaViewModel,
  isExpanded: Boolean,
  modifier: Modifier = Modifier,
) {
  val order = uiState.trackedOrder

  LazyColumn(
    modifier = modifier.fillMaxSize(),
    contentPadding = PaddingValues(16.dp),
    verticalArrangement = Arrangement.spacedBy(14.dp),
  ) {
    item {
      SectionHeader(
        title = "Track & Trace",
        subtitle = "Live tamper seal log, batch origin, and Meal Passport receipt",
      )
    }

    if (order == null) {
      item {
        EmptyStateCard(
          icon = Icons.Filled.QrCodeScanner,
          title = "No order to track yet",
          message = "Place an order from Browse to inspect live tracking, tamper seal code, and batch passport.",
          ctaLabel = "Browse Kitchens",
          onCtaClick = { vm.setCustomerTab(CustomerTab.BROWSE) },
        )
      }
      return@LazyColumn
    }

    // Order selector chips if multiple orders exist
    if (uiState.data.orders.size > 1) {
      item {
        Row(
          modifier = Modifier.horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          uiState.data.orders.forEach { o ->
            FilterChip(
              selected = o.id == order.id,
              onClick = { vm.trackOrder(o.id) },
              label = { Text("${o.id} • ${o.status.label}") },
            )
          }
        }
      }
    }

    // Live 6-step tracker card
    item {
      OrderTrackerCard(order = order)
    }

    // Trace This Meal + Meal Passport (side-by-side on wide PC/tablet layout!)
    item {
      if (isExpanded) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
          TraceThisMealCard(order = order, modifier = Modifier.weight(1f))
          MealPassportReceiptCard(order = order, modifier = Modifier.weight(1f))
        }
      } else {
        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
          TraceThisMealCard(order = order)
          MealPassportReceiptCard(order = order)
        }
      }
    }

    item { Spacer(Modifier.height(72.dp)) }
  }
}

@Composable
private fun OrderTrackerCard(order: Order) {
  val steps = listOf(
    "Placed",
    "Accepted",
    "Preparing",
    "Seal Check",
    "Picked Up",
    "Delivered",
  )
  val activeIdx = order.status.stepIndex
  val progress = (activeIdx.toFloat() / (steps.size - 1)).coerceIn(0f, 1f)

  Surface(
    shape = RoundedCornerShape(18.dp),
    color = PureWhite,
    border = BorderStroke(1.dp, Slate200),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Column {
          Text("${order.id} • ${order.kitchenName}", style = MaterialTheme.typography.titleLarge, color = Slate900)
          Text(order.status.label, style = MaterialTheme.typography.bodyMedium, color = Saffron600, fontWeight = FontWeight.SemiBold)
        }
        Surface(
          shape = RoundedCornerShape(10.dp),
          color = if (order.status == OrderStatus.DELIVERED) Emerald100 else Saffron50,
          border = BorderStroke(1.dp, if (order.status == OrderStatus.DELIVERED) Emerald500 else Saffron100),
        ) {
          Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
          ) {
            Text(
              if (order.status == OrderStatus.DELIVERED) "Done" else "${order.etaMinutes}m",
              style = MaterialTheme.typography.titleLarge,
              color = if (order.status == OrderStatus.DELIVERED) Emerald600 else Saffron700,
            )
            Text("ETA", style = MaterialTheme.typography.labelSmall, color = Slate600)
          }
        }
      }

      // 6-step horizontal stepper
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        steps.forEachIndexed { idx, label ->
          val completed = idx <= activeIdx
          val isCurrent = idx == activeIdx
          Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.width(68.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            Box(
              modifier = Modifier
                .size(28.dp)
                .clip(CircleShape)
                .background(
                  when {
                    completed && order.status == OrderStatus.DELIVERED -> Emerald500
                    isCurrent -> Saffron600
                    completed -> Emerald500
                    else -> Slate200
                  },
                ),
              contentAlignment = Alignment.Center,
            ) {
              Icon(
                imageVector = if (completed) Icons.Filled.Check else Icons.Filled.Circle,
                contentDescription = null,
                tint = if (completed) PureWhite else Slate300,
                modifier = Modifier.size(if (completed) 16.dp else 8.dp),
              )
            }
            Text(
              text = label,
              style = MaterialTheme.typography.labelSmall,
              color = if (isCurrent) Saffron700 else if (completed) Slate900 else Slate500,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }
        }
      }

      // Route progress bar
      Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        LinearProgressIndicator(
          progress = { progress },
          color = if (order.status == OrderStatus.DELIVERED) Emerald500 else Saffron600,
          trackColor = Slate200,
          modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(50)),
        )
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
          Column(modifier = Modifier.weight(1f)) {
            Text("PICKUP", style = MaterialTheme.typography.labelSmall, color = Slate500)
            Text(order.pickupAddress, style = MaterialTheme.typography.bodySmall, color = Slate800, maxLines = 1, overflow = TextOverflow.Ellipsis)
          }
          Spacer(Modifier.width(12.dp))
          Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.End) {
            Text("DROP-OFF", style = MaterialTheme.typography.labelSmall, color = Slate500)
            Text(order.dropOffAddress, style = MaterialTheme.typography.bodySmall, color = Slate800, maxLines = 1, overflow = TextOverflow.Ellipsis)
          }
        }
      }

      // Tamper seal code + Delivery partner row
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Surface(
          shape = RoundedCornerShape(12.dp),
          color = if (order.sealVerified) Emerald50 else Slate100,
          border = BorderStroke(1.dp, if (order.sealVerified) Emerald100 else Slate200),
          modifier = Modifier.weight(1f),
        ) {
          Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text("TAMPER SEAL CODE", style = MaterialTheme.typography.labelSmall, color = Slate500)
            Text(order.tamperSealCode, style = MaterialTheme.typography.titleLarge, color = if (order.sealVerified) Emerald600 else Slate900)
            Text(
              if (order.sealVerified) "Verified Intact" else "Pending pickup check",
              style = MaterialTheme.typography.bodySmall,
              color = if (order.sealVerified) Emerald600 else Slate600,
            )
          }
        }
        Surface(
          shape = RoundedCornerShape(12.dp),
          color = Slate100,
          modifier = Modifier.weight(1f),
        ) {
          Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text("DELIVERY PARTNER", style = MaterialTheme.typography.labelSmall, color = Slate500)
            Text(
              order.deliveryPartnerName ?: "Assigning soon",
              style = MaterialTheme.typography.titleMedium,
              color = Slate900,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
            Text(
              if (order.deliveryPartnerName != null) "Contract-verified handler" else "After kitchen seals bag",
              style = MaterialTheme.typography.bodySmall,
              color = Slate600,
            )
          }
        }
      }
    }
  }
}

@Composable
private fun TraceThisMealCard(order: Order, modifier: Modifier = Modifier) {
  val bt = order.batchTrace
  Surface(
    shape = RoundedCornerShape(18.dp),
    color = PureWhite,
    border = BorderStroke(1.dp, Emerald100),
    modifier = modifier.fillMaxWidth(),
  ) {
    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
      Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Icon(Icons.Filled.VerifiedUser, null, tint = Emerald600)
        Text("Trace This Meal", style = MaterialTheme.typography.titleLarge, color = Slate900)
        Spacer(Modifier.weight(1f))
        TraceableBatchBadge()
      }
      TraceDetailRow("Ingredient Source", bt.sourcedFrom, Icons.Filled.Eco)
      TraceDetailRow("FSSAI Batch & Prep Time", "${bt.fssaiBatchId} • ${bt.kitchenPrepTime}", Icons.Filled.Schedule)
      TraceDetailRow("Chef & Temp Check", "${bt.chefName} • ${bt.tempCheck}", Icons.Filled.Thermostat)
      TraceDetailRow("Tamper Seal Log", bt.sealLog, Icons.Filled.Lock)
    }
  }
}

@Composable
private fun TraceDetailRow(label: String, value: String, icon: androidx.compose.ui.graphics.vector.ImageVector) {
  Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.spacedBy(10.dp),
    verticalAlignment = Alignment.Top,
  ) {
    Box(
      modifier = Modifier
        .size(30.dp)
        .clip(RoundedCornerShape(8.dp))
        .background(Emerald50),
      contentAlignment = Alignment.Center,
    ) {
      Icon(icon, null, tint = Emerald600, modifier = Modifier.size(16.dp))
    }
    Column(modifier = Modifier.weight(1f)) {
      Text(label, style = MaterialTheme.typography.labelMedium, color = Slate500)
      Text(value, style = MaterialTheme.typography.bodyMedium, color = Slate900)
    }
  }
}

@Composable
private fun MealPassportReceiptCard(order: Order, modifier: Modifier = Modifier) {
  Surface(
    shape = RoundedCornerShape(18.dp),
    color = PureWhite,
    border = BorderStroke(1.5.dp, Slate300),
    modifier = modifier.fillMaxWidth(),
  ) {
    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text("MEAL PASSPORT & RECEIPT", style = MaterialTheme.typography.labelSmall, color = Saffron700)
          Text(order.id, style = MaterialTheme.typography.headlineMedium, color = Slate900)
          Text("${order.paymentMethod} • ${order.createdAt}", style = MaterialTheme.typography.bodySmall, color = Slate600)
        }
        SimulatedQrCode(
          seed = "${order.id}-${order.tamperSealCode}-${order.batchTrace.fssaiBatchId}",
          modifier = Modifier.size(72.dp),
        )
      }
      HorizontalDivider(color = Slate200)
      order.items.forEach { item ->
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Text("${item.quantity}x ${item.name}", style = MaterialTheme.typography.bodyMedium, color = Slate800, modifier = Modifier.weight(1f))
          Text("₹${item.price * item.quantity}", style = MaterialTheme.typography.bodyMedium, color = Slate900)
        }
      }
      HorizontalDivider(color = Slate100)
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text("Subtotal / Delivery / GST", style = MaterialTheme.typography.bodySmall, color = Slate500)
        Text("₹${order.subtotal} / ₹${order.deliveryFee} / ₹${order.gst}", style = MaterialTheme.typography.bodySmall, color = Slate600)
      }
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text("Total Paid", style = MaterialTheme.typography.titleMedium, color = Slate900)
        Text("₹${order.total}", style = MaterialTheme.typography.titleMedium, color = Saffron700)
      }
      Surface(shape = RoundedCornerShape(8.dp), color = Slate100, modifier = Modifier.fillMaxWidth()) {
        Text(
          "Seal: ${order.tamperSealCode} • Batch: ${order.batchTrace.fssaiBatchId} • Phone: ${order.customerPhone}",
          style = MaterialTheme.typography.labelSmall,
          color = Slate600,
          modifier = Modifier.padding(8.dp),
        )
      }
    }
  }
}

@Composable
fun CustomerOrdersScreen(
  uiState: NavaratnaUiState,
  vm: NavaratnaViewModel,
  modifier: Modifier = Modifier,
) {
  LazyColumn(
    modifier = modifier.fillMaxSize(),
    contentPadding = PaddingValues(16.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    item {
      SectionHeader(
        title = "Orders & Fair Returns",
        subtitle = "Rate meals for your Trust Badge or file unconsumed quality claims",
      )
    }

    item {
      Surface(
        shape = RoundedCornerShape(12.dp),
        color = Amber50,
        border = BorderStroke(1.dp, Amber100),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Row(
          modifier = Modifier.padding(10.dp),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Icon(Icons.Filled.Policy, null, tint = Amber600, modifier = Modifier.size(18.dp))
          Text(NavaratnaContracts.REFUND_RULE, style = MaterialTheme.typography.bodySmall, color = Slate800)
        }
      }
    }

    if (uiState.data.orders.isEmpty()) {
      item {
        EmptyStateCard(
          icon = Icons.Filled.ReceiptLong,
          title = "No orders yet",
          message = "Your instant orders and daily meal deliveries will show here.",
          ctaLabel = "Order Now",
          onCtaClick = { vm.setCustomerTab(CustomerTab.BROWSE) },
        )
      }
    } else {
      items(uiState.data.orders, key = { it.id }) { order ->
        val dispute = uiState.data.disputes.find { it.orderId == order.id }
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
              Column(modifier = Modifier.weight(1f)) {
                Text("${order.id} • ${order.kitchenName}", style = MaterialTheme.typography.titleLarge, color = Slate900)
                Text("${order.createdAt} • ${order.paymentMethod}", style = MaterialTheme.typography.bodySmall, color = Slate500)
              }
              StatusPill(
                text = order.status.label,
                containerColor = if (order.status == OrderStatus.DELIVERED) Emerald100 else Saffron100,
                contentColor = if (order.status == OrderStatus.DELIVERED) Emerald600 else Saffron700,
              )
            }

            Text(
              order.items.joinToString(", ") { "${it.quantity}x ${it.name}" },
              style = MaterialTheme.typography.bodyMedium,
              color = Slate700,
            )
            Text("₹${order.total}  •  Seal ${order.tamperSealCode}", style = MaterialTheme.typography.labelLarge, color = Slate900)

            if (order.hasTrustBadge) {
              Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TrustBadge()
                order.rating?.let { r ->
                  Text("Food ${r.foodQuality}★ • Seal ${r.tamperSeal}★ • Speed ${r.deliverySpeed}★", style = MaterialTheme.typography.bodySmall, color = Slate600)
                }
              }
            }

            if (dispute != null) {
              Surface(
                shape = RoundedCornerShape(10.dp),
                color = when (dispute.status) {
                  DisputeStatus.VERIFIED_BREACH -> Crimson50
                  DisputeStatus.REJECTED -> Slate100
                  DisputeStatus.PENDING -> Amber50
                },
                border = BorderStroke(
                  1.dp,
                  when (dispute.status) {
                    DisputeStatus.VERIFIED_BREACH -> Crimson100
                    DisputeStatus.REJECTED -> Slate200
                    DisputeStatus.PENDING -> Amber100
                  },
                ),
                modifier = Modifier.fillMaxWidth(),
              ) {
                Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                  Text(
                    "Claim ${dispute.id}: ${dispute.status.label}",
                    style = MaterialTheme.typography.labelLarge,
                    color = if (dispute.status == DisputeStatus.VERIFIED_BREACH) Crimson700 else Slate900,
                  )
                  Text(dispute.reason, style = MaterialTheme.typography.bodySmall, color = Slate700)
                  if (dispute.resolutionNote.isNotBlank()) {
                    Text(dispute.resolutionNote, style = MaterialTheme.typography.bodySmall, color = Slate600)
                  }
                }
              }
            }

            Row(
              modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              OutlinedButton(
                onClick = { vm.trackOrder(order.id) },
                modifier = Modifier.testTag("track_btn_${order.id}"),
              ) {
                Icon(Icons.Filled.QrCode2, null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text("Trace & Passport")
              }
              if (order.status == OrderStatus.DELIVERED && order.rating == null) {
                Button(
                  onClick = { vm.openRatingDialog(order.id) },
                  modifier = Modifier.testTag("rate_btn_${order.id}"),
                ) {
                  Icon(Icons.Filled.Star, null, modifier = Modifier.size(16.dp))
                  Spacer(Modifier.width(4.dp))
                  Text("Rate Meal")
                }
              }
              if (order.status == OrderStatus.DELIVERED && dispute == null) {
                OutlinedButton(
                  onClick = { vm.openDisputeDialog(order.id) },
                  colors = ButtonDefaults.outlinedButtonColors(contentColor = Crimson600),
                  border = BorderStroke(1.dp, Crimson100),
                  modifier = Modifier.testTag("claim_btn_${order.id}"),
                ) {
                  Icon(Icons.Filled.ReportProblem, null, modifier = Modifier.size(16.dp))
                  Spacer(Modifier.width(4.dp))
                  Text("Return / Claim")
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
