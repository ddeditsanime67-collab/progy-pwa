package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.*
import com.example.ui.components.NavaratnaTopHeader
import com.example.ui.screens.*
import com.example.ui.theme.*
import com.example.viewmodel.NavaratnaUiState
import com.example.viewmodel.NavaratnaViewModel
import kotlinx.coroutines.delay

@Composable
fun NavaratnaApp(
  vm: NavaratnaViewModel = viewModel(),
) {
  val uiState by vm.uiState.collectAsStateWithLifecycle()
  val snackbarHostState = remember { SnackbarHostState() }

  // Show feedback messages concisely as snackbars
  LaunchedEffect(uiState.toastMessage) {
    val msg = uiState.toastMessage
    if (msg != null) {
      snackbarHostState.showSnackbar(msg, duration = SnackbarDuration.Short)
      delay(200)
      vm.dismissToast()
    }
  }

  // Handle back presses inside secondary tabs / roles cleanly
  BackHandler(
    enabled = uiState.activeRole != AppRole.CUSTOMER || uiState.customerTab != CustomerTab.BROWSE,
  ) {
    when {
      uiState.activeRole != AppRole.CUSTOMER -> vm.switchRole(AppRole.CUSTOMER)
      uiState.customerTab != CustomerTab.BROWSE -> vm.setCustomerTab(CustomerTab.BROWSE)
    }
  }

  BoxWithConstraints(
    modifier = Modifier
      .fillMaxSize()
      .background(WarmCanvas),
  ) {
    val isExpanded = maxWidth >= 840.dp

    Scaffold(
      containerColor = WarmCanvas,
      snackbarHost = { SnackbarHost(snackbarHostState) },
      topBar = {
        NavaratnaTopHeader(
          uiState = uiState,
          isExpanded = isExpanded,
          onRoleChange = { vm.switchRole(it) },
          onOpenLogin = { vm.setLoginSheetVisible(true) },
          onOpenCart = { vm.setCartSheetVisible(true) },
          onOpenNotifications = { vm.setNotificationsSheetVisible(true) },
          onOpenAddressDialog = { vm.setAddressDialogVisible(true) },
          onSelectAddress = { vm.selectAddress(it) },
          onOpenInstallGuide = { vm.setInstallGuideVisible(true) },
          onResetDemo = { vm.resetDemo() },
        )
      },
      bottomBar = {
        if (!isExpanded) {
          NavaratnaBottomNav(
            uiState = uiState,
            vm = vm,
          )
        }
      },
      floatingActionButton = {
        if (!isExpanded && uiState.activeRole == AppRole.CUSTOMER && uiState.cartCount > 0) {
          ExtendedFloatingActionButton(
            onClick = { vm.setCartSheetVisible(true) },
            containerColor = Saffron600,
            contentColor = PureWhite,
            icon = { Icon(Icons.Filled.ShoppingBag, null) },
            text = { Text("${uiState.cartCount} • ₹${uiState.cartTotal}") },
            modifier = Modifier.testTag("floating_cart_button"),
          )
        }
      },
    ) { innerPadding ->
      Row(
        modifier = Modifier
          .fillMaxSize()
          .padding(innerPadding),
      ) {
        if (isExpanded) {
          NavaratnaSideRail(uiState = uiState, vm = vm)
        }

        Box(
          modifier = Modifier
            .weight(1f)
            .fillMaxHeight(),
        ) {
          when (uiState.activeRole) {
            AppRole.CUSTOMER -> when (uiState.customerTab) {
              CustomerTab.BROWSE -> CustomerBrowseScreen(uiState, vm, isExpanded)
              CustomerTab.DAILY_MEALS -> CustomerDailyMealsScreen(uiState, vm)
              CustomerTab.TRACK_TRACE -> CustomerTrackTraceScreen(uiState, vm, isExpanded)
              CustomerTab.ORDERS -> CustomerOrdersScreen(uiState, vm)
            }
            AppRole.KITCHEN -> KitchenDashboardScreen(uiState, vm, isExpanded)
            AppRole.DELIVERY -> DeliveryDashboardScreen(uiState, vm, isExpanded)
          }
        }
      }
    }

    // ---- Modals & Drawers ----
    if (uiState.showLoginSheet) {
      LoginAccountsDialog(
        uiState = uiState,
        vm = vm,
        onDismiss = { vm.setLoginSheetVisible(false) },
      )
    }

    if (uiState.showCartSheet) {
      CartSheet(
        uiState = uiState,
        vm = vm,
        onDismiss = { vm.setCartSheetVisible(false) },
      )
    }

    if (uiState.showNotificationsSheet) {
      NotificationsSheet(
        uiState = uiState,
        vm = vm,
        onDismiss = { vm.setNotificationsSheetVisible(false) },
      )
    }

    if (uiState.showAddressDialog) {
      AddAddressDialog(
        onSave = { label, street, landmark, area, pin ->
          vm.addAddress(label, street, landmark, area, pin)
        },
        onDismiss = { vm.setAddressDialogVisible(false) },
      )
    }

    if (uiState.showInstallGuide) {
      InstallGuideDialog(onDismiss = { vm.setInstallGuideVisible(false) })
    }

    val openKitchen = uiState.openKitchenMenuId?.let { id ->
      uiState.data.kitchens.find { it.id == id }
    }
    if (openKitchen != null) {
      KitchenMenuSheet(
        kitchen = openKitchen,
        uiState = uiState,
        vm = vm,
        onDismiss = { vm.openKitchenMenu(null) },
      )
    }

    val ratingOrder = uiState.ratingOrderId?.let { id ->
      uiState.data.orders.find { it.id == id }
    }
    if (ratingOrder != null) {
      RatingDialog(
        order = ratingOrder,
        onSubmit = { food, seal, speed, comment ->
          vm.submitRating(ratingOrder.id, food, seal, speed, comment)
        },
        onDismiss = { vm.openRatingDialog(null) },
      )
    }

    val disputeOrder = uiState.disputeOrderId?.let { id ->
      uiState.data.orders.find { it.id == id }
    }
    if (disputeOrder != null) {
      DisputeClaimDialog(
        order = disputeOrder,
        onSubmit = { reason, photoUri, confirmed ->
          vm.submitDispute(disputeOrder.id, reason, photoUri, confirmed)
        },
        onDismiss = { vm.openDisputeDialog(null) },
      )
    }

    val sealOrder = uiState.sealDialogOrderId?.let { id ->
      uiState.data.orders.find { it.id == id }
    }
    if (sealOrder != null) {
      KitchenSealDialog(
        order = sealOrder,
        onConfirm = { batchId, temp, seal ->
          vm.sealAndMarkReady(sealOrder.id, batchId, temp, seal)
        },
        onDismiss = { vm.openSealDialog(null) },
      )
    }
  }
}

@Composable
private fun NavaratnaBottomNav(
  uiState: NavaratnaUiState,
  vm: NavaratnaViewModel,
) {
  NavigationBar(
    containerColor = PureWhite,
    tonalElevation = 2.dp,
  ) {
    when (uiState.activeRole) {
      AppRole.CUSTOMER -> CustomerTab.entries.forEach { tab ->
        val selected = uiState.customerTab == tab
        val icon = when (tab) {
          CustomerTab.BROWSE -> if (selected) Icons.Filled.Explore else Icons.Outlined.Explore
          CustomerTab.DAILY_MEALS -> if (selected) Icons.Filled.CalendarMonth else Icons.Outlined.CalendarMonth
          CustomerTab.TRACK_TRACE -> if (selected) Icons.Filled.QrCode2 else Icons.Outlined.QrCode2
          CustomerTab.ORDERS -> if (selected) Icons.Filled.ReceiptLong else Icons.Outlined.ReceiptLong
        }
        NavigationBarItem(
          selected = selected,
          onClick = { vm.setCustomerTab(tab) },
          icon = { Icon(icon, contentDescription = tab.label) },
          label = { Text(tab.label, maxLines = 1) },
          modifier = Modifier.testTag("nav_tab_${tab.name.lowercase()}"),
        )
      }
      AppRole.KITCHEN -> KitchenTab.entries.forEach { tab ->
        val selected = uiState.kitchenTab == tab
        val icon = when (tab) {
          KitchenTab.CONTRACT -> if (selected) Icons.Filled.Verified else Icons.Outlined.Verified
          KitchenTab.ACTIVE_ORDERS -> if (selected) Icons.Filled.SoupKitchen else Icons.Outlined.SoupKitchen
          KitchenTab.DAILY_MEALS -> if (selected) Icons.Filled.CalendarMonth else Icons.Outlined.CalendarMonth
          KitchenTab.PAYOUT_LEDGER -> if (selected) Icons.Filled.AccountBalanceWallet else Icons.Outlined.AccountBalanceWallet
        }
        NavigationBarItem(
          selected = selected,
          onClick = { vm.setKitchenTab(tab) },
          icon = { Icon(icon, contentDescription = tab.label) },
          label = { Text(tab.label, maxLines = 1) },
          modifier = Modifier.testTag("nav_tab_${tab.name.lowercase()}"),
        )
      }
      AppRole.DELIVERY -> DeliveryTab.entries.forEach { tab ->
        val selected = uiState.deliveryTab == tab
        val icon = when (tab) {
          DeliveryTab.CONTRACT -> if (selected) Icons.Filled.Shield else Icons.Outlined.Shield
          DeliveryTab.PICKUPS -> if (selected) Icons.Filled.LocalShipping else Icons.Outlined.LocalShipping
          DeliveryTab.ACTIVE_DELIVERY -> if (selected) Icons.Filled.Route else Icons.Outlined.Route
          DeliveryTab.RETURNS_EARNINGS -> if (selected) Icons.Filled.Payments else Icons.Outlined.Payments
        }
        NavigationBarItem(
          selected = selected,
          onClick = { vm.setDeliveryTab(tab) },
          icon = { Icon(icon, contentDescription = tab.label) },
          label = { Text(tab.label, maxLines = 1) },
          modifier = Modifier.testTag("nav_tab_${tab.name.lowercase()}"),
        )
      }
    }
  }
}

@Composable
private fun NavaratnaSideRail(
  uiState: NavaratnaUiState,
  vm: NavaratnaViewModel,
) {
  NavigationRail(
    containerColor = PureWhite,
    modifier = Modifier.fillMaxHeight(),
  ) {
    Spacer(Modifier.height(12.dp))
    when (uiState.activeRole) {
      AppRole.CUSTOMER -> CustomerTab.entries.forEach { tab ->
        val selected = uiState.customerTab == tab
        val icon = when (tab) {
          CustomerTab.BROWSE -> if (selected) Icons.Filled.Explore else Icons.Outlined.Explore
          CustomerTab.DAILY_MEALS -> if (selected) Icons.Filled.CalendarMonth else Icons.Outlined.CalendarMonth
          CustomerTab.TRACK_TRACE -> if (selected) Icons.Filled.QrCode2 else Icons.Outlined.QrCode2
          CustomerTab.ORDERS -> if (selected) Icons.Filled.ReceiptLong else Icons.Outlined.ReceiptLong
        }
        NavigationRailItem(
          selected = selected,
          onClick = { vm.setCustomerTab(tab) },
          icon = { Icon(icon, contentDescription = tab.label) },
          label = { Text(tab.label, maxLines = 1) },
        )
      }
      AppRole.KITCHEN -> KitchenTab.entries.forEach { tab ->
        val selected = uiState.kitchenTab == tab
        val icon = when (tab) {
          KitchenTab.CONTRACT -> if (selected) Icons.Filled.Verified else Icons.Outlined.Verified
          KitchenTab.ACTIVE_ORDERS -> if (selected) Icons.Filled.SoupKitchen else Icons.Outlined.SoupKitchen
          KitchenTab.DAILY_MEALS -> if (selected) Icons.Filled.CalendarMonth else Icons.Outlined.CalendarMonth
          KitchenTab.PAYOUT_LEDGER -> if (selected) Icons.Filled.AccountBalanceWallet else Icons.Outlined.AccountBalanceWallet
        }
        NavigationRailItem(
          selected = selected,
          onClick = { vm.setKitchenTab(tab) },
          icon = { Icon(icon, contentDescription = tab.label) },
          label = { Text(tab.label, maxLines = 1) },
        )
      }
      AppRole.DELIVERY -> DeliveryTab.entries.forEach { tab ->
        val selected = uiState.deliveryTab == tab
        val icon = when (tab) {
          DeliveryTab.CONTRACT -> if (selected) Icons.Filled.Shield else Icons.Outlined.Shield
          DeliveryTab.PICKUPS -> if (selected) Icons.Filled.LocalShipping else Icons.Outlined.LocalShipping
          DeliveryTab.ACTIVE_DELIVERY -> if (selected) Icons.Filled.Route else Icons.Outlined.Route
          DeliveryTab.RETURNS_EARNINGS -> if (selected) Icons.Filled.Payments else Icons.Outlined.Payments
        }
        NavigationRailItem(
          selected = selected,
          onClick = { vm.setDeliveryTab(tab) },
          icon = { Icon(icon, contentDescription = tab.label) },
          label = { Text(tab.label, maxLines = 1) },
        )
      }
    }
  }
}
