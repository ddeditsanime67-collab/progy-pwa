package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.*
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.viewmodel.NavaratnaUiState
import com.example.viewmodel.NavaratnaViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CartSheet(
  uiState: NavaratnaUiState,
  vm: NavaratnaViewModel,
  onDismiss: () -> Unit,
) {
  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
    containerColor = WarmCanvas,
  ) {
    CartCheckoutPanel(
      uiState = uiState,
      vm = vm,
      onClose = onDismiss,
      modifier = Modifier
        .fillMaxWidth()
        .verticalScroll(rememberScrollState())
        .padding(horizontal = 16.dp)
        .padding(bottom = 28.dp),
    )
  }
}

@Composable
fun CartCheckoutPanel(
  uiState: NavaratnaUiState,
  vm: NavaratnaViewModel,
  modifier: Modifier = Modifier,
  onClose: (() -> Unit)? = null,
) {
  var phone by remember(uiState.data.customerProfile.phone) {
    mutableStateOf(uiState.data.customerProfile.phone)
  }
  var paymentMethod by remember { mutableStateOf(NavaratnaContracts.paymentMethods.first()) }
  val selectedAddr = uiState.selectedAddress

  Column(
    modifier = modifier,
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Column {
        Text("Your Cart & Checkout", style = MaterialTheme.typography.headlineMedium, color = Slate900)
        if (uiState.cart.isNotEmpty()) {
          Text(
            "From ${uiState.cart.first().kitchenName}",
            style = MaterialTheme.typography.bodySmall,
            color = Saffron700,
          )
        }
      }
      Row {
        if (uiState.cart.isNotEmpty()) {
          TextButton(onClick = { vm.clearCart() }) { Text("Clear", color = Crimson600) }
        }
        if (onClose != null) {
          IconButton(onClick = onClose) { Icon(Icons.Filled.Close, contentDescription = "Close cart") }
        }
      }
    }

    if (uiState.cart.isEmpty()) {
      EmptyStateCard(
        icon = Icons.Filled.ShoppingBag,
        title = "Cart is empty",
        message = "Browse contract-verified kitchens and tap Add to start a batch-traced order.",
      )
      return@Column
    }

    // Items list
    Surface(
      shape = RoundedCornerShape(16.dp),
      color = PureWhite,
      border = BorderStroke(1.dp, Slate200),
      modifier = Modifier.fillMaxWidth(),
    ) {
      Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        uiState.cart.forEachIndexed { idx, ci ->
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            VegIndicator(isVeg = ci.menuItem.isVeg)
            Column(modifier = Modifier.weight(1f)) {
              Text(ci.menuItem.name, style = MaterialTheme.typography.titleMedium, color = Slate900)
              Text("${ci.selectedOption} • ₹${ci.menuItem.price}", style = MaterialTheme.typography.bodySmall, color = Slate600)
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
              IconButton(
                onClick = { vm.updateCartQuantity(ci.menuItem.id, ci.selectedOption, -1) },
              ) {
                Icon(Icons.Filled.RemoveCircleOutline, contentDescription = "Decrease quantity", tint = Saffron600)
              }
              Text("${ci.quantity}", style = MaterialTheme.typography.titleMedium, color = Slate900)
              IconButton(
                onClick = { vm.updateCartQuantity(ci.menuItem.id, ci.selectedOption, 1) },
              ) {
                Icon(Icons.Filled.AddCircleOutline, contentDescription = "Increase quantity", tint = Saffron600)
              }
            }
          }
          if (idx != uiState.cart.lastIndex) HorizontalDivider(color = Slate100)
        }
      }
    }

    // Delivery Address selector
    Surface(
      shape = RoundedCornerShape(16.dp),
      color = PureWhite,
      border = BorderStroke(1.dp, Slate200),
      modifier = Modifier.fillMaxWidth(),
    ) {
      Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text("Delivery Address", style = MaterialTheme.typography.titleMedium, color = Slate900)
          TextButton(onClick = { vm.setAddressDialogVisible(true) }) {
            Icon(Icons.Filled.Add, null, modifier = Modifier.size(16.dp))
            Text("Add New")
          }
        }
        Row(
          modifier = Modifier.horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          uiState.data.addresses.forEach { addr ->
            FilterChip(
              selected = addr.id == selectedAddr?.id,
              onClick = { vm.selectAddress(addr.id) },
              label = { Text("${addr.label} (${addr.pinCode})") },
            )
          }
        }
        if (selectedAddr != null) {
          Text(selectedAddr.formatted(), style = MaterialTheme.typography.bodySmall, color = Slate600)
        }
      }
    }

    // Contact phone & simulated Payment Method
    OutlinedTextField(
      value = phone,
      onValueChange = { phone = it },
      label = { Text("Sample Contact Phone (Demo Only)") },
      leadingIcon = { Icon(Icons.Filled.Phone, null) },
      singleLine = true,
      modifier = Modifier.fillMaxWidth().testTag("checkout_phone_input"),
    )

    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
      Text("Payment Method (Simulated)", style = MaterialTheme.typography.titleMedium, color = Slate900)
      NavaratnaContracts.paymentMethods.forEach { pm ->
        val selected = paymentMethod == pm
        Surface(
          shape = RoundedCornerShape(12.dp),
          color = if (selected) Saffron50 else PureWhite,
          border = BorderStroke(1.dp, if (selected) Saffron600 else Slate200),
          modifier = Modifier
            .fillMaxWidth()
            .minimumInteractiveComponentSize()
            .clickable { paymentMethod = pm },
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            RadioButton(selected = selected, onClick = { paymentMethod = pm })
            Text(pm, style = MaterialTheme.typography.titleMedium, color = Slate900)
          }
        }
      }
    }

    // Bill Summary
    Surface(
      shape = RoundedCornerShape(16.dp),
      color = PureWhite,
      border = BorderStroke(1.dp, Slate200),
      modifier = Modifier.fillMaxWidth(),
    ) {
      Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        BillRow("Item Subtotal", "₹${uiState.cartSubtotal}")
        BillRow("Delivery & Seal Handling", "₹${NavaratnaContracts.DELIVERY_FEE}")
        BillRow("GST (5%)", "₹${uiState.cartGst}")
        HorizontalDivider(color = Slate200, modifier = Modifier.padding(vertical = 4.dp))
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Text("To Pay", style = MaterialTheme.typography.titleLarge, color = Slate900)
          Text("₹${uiState.cartTotal}", style = MaterialTheme.typography.titleLarge, color = Saffron700)
        }
      }
    }

    Button(
      onClick = { vm.placeOrder(phone, paymentMethod, selectedAddr) },
      modifier = Modifier.fillMaxWidth().heightIn(min = 50.dp).testTag("place_order_button"),
    ) {
      Icon(Icons.Filled.VerifiedUser, null, modifier = Modifier.size(18.dp))
      Spacer(Modifier.width(8.dp))
      Text("Place Sealed Order • ₹${uiState.cartTotal}")
    }
  }
}

@Composable
private fun BillRow(label: String, amount: String) {
  Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
    Text(label, style = MaterialTheme.typography.bodyMedium, color = Slate600)
    Text(amount, style = MaterialTheme.typography.bodyMedium, color = Slate900, fontWeight = FontWeight.Medium)
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotificationsSheet(
  uiState: NavaratnaUiState,
  vm: NavaratnaViewModel,
  onDismiss: () -> Unit,
) {
  val list = uiState.data.notifications.filter { n ->
    n.roleTarget == NotificationTarget.ALL || n.roleTarget.name == uiState.activeRole.name
  }

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
    containerColor = WarmCanvas,
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 16.dp)
        .padding(bottom = 24.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text("Live Notifications", style = MaterialTheme.typography.headlineMedium, color = Slate900)
        Row(verticalAlignment = Alignment.CenterVertically) {
          TextButton(onClick = { vm.markAllNotificationsRead() }) {
            Text("Mark all read")
          }
          IconButton(onClick = onDismiss) {
            Icon(Icons.Filled.Close, contentDescription = "Close notifications")
          }
        }
      }
      if (list.isEmpty()) {
        EmptyStateCard(
          icon = Icons.Filled.NotificationsNone,
          title = "All caught up",
          message = "Orders, contract sign-offs, seal verifications, and penalty alerts appear here.",
        )
      } else {
        LazyColumn(
          modifier = Modifier.heightIn(max = 420.dp),
          verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          items(list, key = { it.id }) { n ->
            val accent = when (n.type) {
              NotificationType.PENALTY -> Crimson600
              NotificationType.DISPUTE -> Amber600
              NotificationType.CONTRACT -> Emerald600
              NotificationType.DELIVERY -> SkyInfo
              NotificationType.ORDER -> Saffron600
            }
            val icon = when (n.type) {
              NotificationType.PENALTY -> Icons.Filled.Gavel
              NotificationType.DISPUTE -> Icons.Filled.ReportProblem
              NotificationType.CONTRACT -> Icons.Filled.Verified
              NotificationType.DELIVERY -> Icons.Filled.DeliveryDining
              NotificationType.ORDER -> Icons.Filled.ReceiptLong
            }
            Surface(
              shape = RoundedCornerShape(14.dp),
              color = if (n.read) PureWhite else Saffron50,
              border = BorderStroke(1.dp, if (n.read) Slate200 else Saffron100),
              modifier = Modifier
                .fillMaxWidth()
                .clickable { vm.markNotificationRead(n.id) },
            ) {
              Row(
                modifier = Modifier.padding(12.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.Top,
              ) {
                Box(
                  modifier = Modifier
                    .size(34.dp)
                    .clip(RoundedCornerShape(9.dp))
                    .background(accent.copy(alpha = 0.14f)),
                  contentAlignment = Alignment.Center,
                ) {
                  Icon(icon, null, tint = accent, modifier = Modifier.size(18.dp))
                }
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                  Text(n.title, style = MaterialTheme.typography.titleMedium, color = Slate900)
                  Text(n.message, style = MaterialTheme.typography.bodySmall, color = Slate700)
                  Text("${n.timestamp} • ${n.roleTarget.name}", style = MaterialTheme.typography.labelSmall, color = Slate500)
                }
              }
            }
          }
        }
      }
    }
  }
}

@Composable
fun AddAddressDialog(
  onSave: (String, String, String, String, String) -> Unit,
  onDismiss: () -> Unit,
) {
  var label by remember { mutableStateOf("") }
  var street by remember { mutableStateOf("") }
  var landmark by remember { mutableStateOf("") }
  var area by remember { mutableStateOf("") }
  var pin by remember { mutableStateOf("") }

  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text("Add New Address") },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedTextField(value = label, onValueChange = { label = it }, label = { Text("Label (e.g. Home, Hostel)") }, singleLine = true)
        OutlinedTextField(value = street, onValueChange = { street = it }, label = { Text("Street / Plot *") }, singleLine = true)
        OutlinedTextField(value = landmark, onValueChange = { landmark = it }, label = { Text("Landmark") }, singleLine = true)
        OutlinedTextField(value = area, onValueChange = { area = it }, label = { Text("Area / Locality") }, singleLine = true)
        OutlinedTextField(value = pin, onValueChange = { pin = it }, label = { Text("Pin Code *") }, singleLine = true)
      }
    },
    confirmButton = {
      Button(onClick = { onSave(label, street, landmark, area, pin) }) {
        Text("Save Address")
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss) { Text("Cancel") }
    },
  )
}

@Composable
fun InstallGuideDialog(onDismiss: () -> Unit) {
  AlertDialog(
    onDismissRequest = onDismiss,
    icon = { Icon(Icons.Filled.InstallMobile, null, tint = Saffron600) },
    title = { Text("Install Progy (Mobile / PC)") },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
          "Progy adapts across phones, foldables, tablets, and desktop screens with offline-ready local state.",
          style = MaterialTheme.typography.bodyMedium,
          color = Slate700,
        )
        Surface(shape = RoundedCornerShape(10.dp), color = Slate100, modifier = Modifier.fillMaxWidth()) {
          Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text("Android / Phone", style = MaterialTheme.typography.titleSmall, color = Slate900)
            Text("Keep this native app on your home screen or share APK/AAB via AI Studio settings.", style = MaterialTheme.typography.bodySmall, color = Slate600)
          }
        }
        Surface(shape = RoundedCornerShape(10.dp), color = Slate100, modifier = Modifier.fillMaxWidth()) {
          Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text("Tablet / PC Multi-Column Mode", style = MaterialTheme.typography.titleSmall, color = Slate900)
            Text("Rotate to landscape or run on a tablet/foldable to unlock the side-by-side Browse + Cart & Queue dashboard.", style = MaterialTheme.typography.bodySmall, color = Slate600)
          }
        }
      }
    },
    confirmButton = {
      Button(onClick = onDismiss) { Text("Got It") }
    },
  )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KitchenMenuSheet(
  kitchen: Kitchen,
  uiState: NavaratnaUiState,
  vm: NavaratnaViewModel,
  onDismiss: () -> Unit,
) {
  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
    containerColor = WarmCanvas,
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(bottom = 24.dp),
    ) {
      Box(modifier = Modifier.fillMaxWidth().height(150.dp)) {
        Image(
          painter = painterResource(id = kitchenDrawableRes(kitchen.imageKey)),
          contentDescription = kitchen.name,
          contentScale = ContentScale.Crop,
          modifier = Modifier.fillMaxSize(),
        )
        Box(
          modifier = Modifier
            .fillMaxSize()
            .background(Slate900.copy(alpha = 0.45f)),
        )
        IconButton(
          onClick = onDismiss,
          modifier = Modifier.align(Alignment.TopEnd).padding(8.dp),
        ) {
          Surface(shape = RoundedCornerShape(50), color = PureWhite) {
            Icon(Icons.Filled.Close, contentDescription = "Close menu", tint = Slate900, modifier = Modifier.padding(6.dp))
          }
        }
        Column(
          modifier = Modifier.align(Alignment.BottomStart).padding(16.dp),
          verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
          Text(kitchen.name, style = MaterialTheme.typography.headlineLarge, color = PureWhite)
          Text("${kitchen.specialty} • ★ ${kitchen.rating} • ${kitchen.etaMinutes} mins", style = MaterialTheme.typography.bodySmall, color = PureWhite.copy(alpha = 0.92f))
        }
      }

      LazyColumn(
        modifier = Modifier
          .fillMaxWidth()
          .heightIn(max = 460.dp)
          .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        item {
          Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            if (kitchen.contractSigned) ContractVerifiedBadge() else UnsignedKitchenBadge()
            TraceableBatchBadge()
          }
        }
        items(kitchen.menuItems, key = { it.id }) { item ->
          var selectedOption by remember(item.id) { mutableStateOf(item.options.firstOrNull() ?: "Standard") }
          val qtyInCart = uiState.cart
            .filter { it.menuItem.id == item.id && it.selectedOption == selectedOption }
            .sumOf { it.quantity }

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
                    VegIndicator(isVeg = item.isVeg)
                    Text(item.category, style = MaterialTheme.typography.labelMedium, color = Slate500)
                  }
                  Text(item.name, style = MaterialTheme.typography.titleLarge, color = Slate900)
                  Text("₹${item.price}", style = MaterialTheme.typography.titleMedium, color = Saffron700)
                }
                Image(
                  painter = painterResource(id = kitchenDrawableRes(item.imageKey)),
                  contentDescription = item.name,
                  contentScale = ContentScale.Crop,
                  modifier = Modifier.size(72.dp).clip(RoundedCornerShape(12.dp)),
                )
              }
              Text(item.description, style = MaterialTheme.typography.bodySmall, color = Slate600)

              // Options row
              Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
              ) {
                item.options.forEach { opt ->
                  FilterChip(
                    selected = selectedOption == opt,
                    onClick = { selectedOption = opt },
                    label = { Text(opt, maxLines = 1) },
                  )
                }
              }

              // Batch Trace preview strip
              Surface(
                shape = RoundedCornerShape(10.dp),
                color = Emerald50,
                border = BorderStroke(1.dp, Emerald100),
                modifier = Modifier.fillMaxWidth(),
              ) {
                Row(
                  modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                  Icon(Icons.Filled.VerifiedUser, null, tint = Emerald600, modifier = Modifier.size(14.dp))
                  Text(
                    "Batch ${item.batchTrace.fssaiBatchId} • ${item.batchTrace.chefName} • ${item.batchTrace.tempCheck}",
                    style = MaterialTheme.typography.labelSmall,
                    color = Emerald600,
                    maxLines = 2,
                  )
                }
              }

              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                if (qtyInCart > 0) {
                  IconButton(onClick = { vm.updateCartQuantity(item.id, selectedOption, -1) }) {
                    Icon(Icons.Filled.RemoveCircle, contentDescription = "Remove one", tint = Saffron600)
                  }
                  Text("$qtyInCart", style = MaterialTheme.typography.titleMedium, color = Slate900)
                  IconButton(onClick = { vm.addToCart(kitchen, item, selectedOption) }) {
                    Icon(Icons.Filled.AddCircle, contentDescription = "Add one more", tint = Saffron600)
                  }
                } else {
                  Button(onClick = { vm.addToCart(kitchen, item, selectedOption) }) {
                    Icon(Icons.Filled.Add, null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Add to Cart")
                  }
                }
              }
            }
          }
        }
      }

      if (uiState.cartCount > 0) {
        Surface(color = PureWhite, shadowElevation = 4.dp, modifier = Modifier.fillMaxWidth()) {
          Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Column {
              Text("${uiState.cartCount} item(s) • ₹${uiState.cartTotal}", style = MaterialTheme.typography.titleMedium, color = Slate900)
              Text("Includes delivery & 5% GST", style = MaterialTheme.typography.bodySmall, color = Slate500)
            }
            Button(
              onClick = {
                onDismiss()
                vm.setCartSheetVisible(true)
              },
            ) {
              Text("View Cart")
            }
          }
        }
      }
    }
  }
}

@Composable
fun RatingDialog(
  order: Order,
  onSubmit: (Int, Int, Int, String) -> Unit,
  onDismiss: () -> Unit,
) {
  var food by remember { mutableIntStateOf(5) }
  var seal by remember { mutableIntStateOf(5) }
  var speed by remember { mutableIntStateOf(5) }
  var comment by remember { mutableStateOf("") }

  AlertDialog(
    onDismissRequest = onDismiss,
    icon = { Icon(Icons.Filled.WorkspacePremium, null, tint = Saffron600) },
    title = { Text("Rate ${order.id}") },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
          "Submit a 3-part quality review to update ${order.kitchenName}'s score and earn your Customer Trust Badge.",
          style = MaterialTheme.typography.bodySmall,
          color = Slate600,
        )
        StarRatingRow("Food Quality", food) { food = it }
        StarRatingRow("Tamper Seal", seal) { seal = it }
        StarRatingRow("Delivery Speed", speed) { speed = it }
        OutlinedTextField(
          value = comment,
          onValueChange = { comment = it },
          label = { Text("Short note (optional)") },
          modifier = Modifier.fillMaxWidth(),
        )
      }
    },
    confirmButton = {
      Button(onClick = { onSubmit(food, seal, speed, comment) }) {
        Text("Submit & Earn Badge")
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss) { Text("Cancel") }
    },
  )
}

@Composable
fun DisputeClaimDialog(
  order: Order,
  onSubmit: (String, String?, Boolean) -> Unit,
  onDismiss: () -> Unit,
) {
  var reason by remember { mutableStateOf(NavaratnaContracts.disputeReasons.first()) }
  var reasonMenu by remember { mutableStateOf(false) }
  var unconsumedConfirmed by remember { mutableStateOf(false) }
  var photoUri by remember { mutableStateOf<String?>(null) }

  // Zero-permission Android Photo Picker (Play Policy compliant!)
  val picker = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.PickVisualMedia(),
  ) { uri ->
    if (uri != null) {
      photoUri = uri.toString()
    }
  }

  val penaltyEstimate = (order.total * 0.5).toInt()

  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text("Return / Quality Claim") },
    text = {
      Column(
        modifier = Modifier.verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        // Strict rule banner
        Surface(
          shape = RoundedCornerShape(10.dp),
          color = Crimson50,
          border = BorderStroke(1.dp, Crimson100),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Row(
            modifier = Modifier.padding(10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.Top,
          ) {
            Icon(Icons.Filled.Block, null, tint = Crimson600, modifier = Modifier.size(18.dp))
            Text(
              NavaratnaContracts.REFUND_RULE,
              style = MaterialTheme.typography.bodySmall,
              color = Crimson700,
            )
          }
        }

        // Issue dropdown
        Box {
          OutlinedTextField(
            value = reason,
            onValueChange = {},
            readOnly = true,
            label = { Text("Issue Reason") },
            trailingIcon = { Icon(Icons.Filled.ArrowDropDown, null) },
            modifier = Modifier.fillMaxWidth().clickable { reasonMenu = true },
          )
          Box(modifier = Modifier.matchParentSize().clickable { reasonMenu = true })
          DropdownMenu(expanded = reasonMenu, onDismissRequest = { reasonMenu = false }) {
            NavaratnaContracts.disputeReasons.forEach { r ->
              DropdownMenuItem(
                text = { Text(r) },
                onClick = {
                  reason = r
                  reasonMenu = false
                },
              )
            }
          }
        }

        // Photo Picker proof upload
        OutlinedButton(
          onClick = {
            picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
          },
          modifier = Modifier.fillMaxWidth(),
        ) {
          Icon(Icons.Filled.AddAPhoto, null, modifier = Modifier.size(18.dp))
          Spacer(Modifier.width(8.dp))
          Text(if (photoUri == null) "Attach Photo Proof" else "Change Photo Proof")
        }

        if (photoUri != null) {
          UriThumbnailImage(
            uriString = photoUri!!,
            contentDescription = "Dispute proof photo",
            modifier = Modifier.fillMaxWidth().height(120.dp).clip(RoundedCornerShape(10.dp)),
          )
        }

        // Mandatory unconsumed confirmation
        Row(
          verticalAlignment = Alignment.CenterVertically,
          modifier = Modifier
            .fillMaxWidth()
            .minimumInteractiveComponentSize()
            .clickable { unconsumedConfirmed = !unconsumedConfirmed },
        ) {
          Checkbox(checked = unconsumedConfirmed, onCheckedChange = { unconsumedConfirmed = it })
          Text(
            "I confirm this meal has NOT been finished and is available for seal/return verification.",
            style = MaterialTheme.typography.bodySmall,
            color = Slate800,
          )
        }

        Text(
          "If verified by delivery partner, kitchen incurs an automatic 50% penalty (₹$penaltyEstimate).",
          style = MaterialTheme.typography.labelMedium,
          color = Slate600,
        )
      }
    },
    confirmButton = {
      Button(
        onClick = { onSubmit(reason, photoUri, unconsumedConfirmed) },
        enabled = unconsumedConfirmed,
        colors = ButtonDefaults.buttonColors(containerColor = Crimson600),
      ) {
        Text("Submit Claim")
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss) { Text("Cancel") }
    },
  )
}

@Composable
fun KitchenSealDialog(
  order: Order,
  onConfirm: (String, String, String) -> Unit,
  onDismiss: () -> Unit,
) {
  var batchId by remember(order.id) { mutableStateOf(order.batchTrace.fssaiBatchId) }
  var tempCheck by remember(order.id) { mutableStateOf("74°C (Passed hot-hold)") }
  var sealCode by remember(order.id) { mutableStateOf(order.tamperSealCode) }

  AlertDialog(
    onDismissRequest = onDismiss,
    icon = { Icon(Icons.Filled.VerifiedUser, null, tint = Emerald600) },
    title = { Text("Quality Check & Tamper Seal") },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
          "Log batch verification and seal bag for ${order.id} before handing to delivery partner.",
          style = MaterialTheme.typography.bodySmall,
          color = Slate600,
        )
        OutlinedTextField(value = batchId, onValueChange = { batchId = it }, label = { Text("FSSAI Batch ID") }, singleLine = true)
        OutlinedTextField(value = tempCheck, onValueChange = { tempCheck = it }, label = { Text("Temperature Check") }, singleLine = true)
        OutlinedTextField(value = sealCode, onValueChange = { sealCode = it }, label = { Text("Tamper Seal Code (NV-XXXX)") }, singleLine = true)
      }
    },
    confirmButton = {
      Button(
        onClick = { onConfirm(batchId, tempCheck, sealCode) },
        colors = ButtonDefaults.buttonColors(containerColor = Emerald600),
      ) {
        Text("Seal Bag & Mark Ready")
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss) { Text("Cancel") }
    },
  )
}
