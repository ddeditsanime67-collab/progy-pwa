package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.AppRole
import com.example.ui.theme.*
import com.example.viewmodel.NavaratnaUiState

@Composable
fun NavaratnaTopHeader(
  uiState: NavaratnaUiState,
  isExpanded: Boolean,
  onRoleChange: (AppRole) -> Unit,
  onOpenLogin: () -> Unit,
  onOpenCart: () -> Unit,
  onOpenNotifications: () -> Unit,
  onOpenAddressDialog: () -> Unit,
  onSelectAddress: (String) -> Unit,
  onOpenInstallGuide: () -> Unit,
  onResetDemo: () -> Unit,
  modifier: Modifier = Modifier,
) {
  var addressMenuExpanded by remember { mutableStateOf(false) }

  val activeAccountName = when (uiState.activeRole) {
    AppRole.CUSTOMER -> uiState.data.customerProfile.name
    AppRole.KITCHEN -> uiState.activeKitchen.name
    AppRole.DELIVERY -> uiState.activePartner.fullName
  }

  Surface(
    color = PureWhite,
    shadowElevation = 2.dp,
    tonalElevation = 1.dp,
    modifier = modifier.fillMaxWidth(),
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .statusBarsPadding()
        .padding(horizontal = 12.dp, vertical = 8.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      // Top bar row: Logo + Title | Role switcher (on Expanded) | Action icons
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(10.dp),
          modifier = Modifier.weight(if (isExpanded) 0.9f else 1f),
        ) {
          NavaratnaBrandMark(size = 38.dp)
          Column {
            Text(
              text = "Progy",
              style = MaterialTheme.typography.headlineMedium,
              color = Slate900,
              maxLines = 1,
            )
            Text(
              text = if (isExpanded) "Quality-Accountable Delivery" else activeAccountName,
              style = MaterialTheme.typography.bodySmall,
              color = Slate600,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }
        }

        if (isExpanded) {
          RoleSwitcherPillBar(
            activeRole = uiState.activeRole,
            onRoleChange = onRoleChange,
            modifier = Modifier.padding(horizontal = 12.dp),
          )
        }

        // Action Controls Row
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(2.dp),
        ) {
          // Notifications Bell with unread badge
          Box {
            IconButton(
              onClick = onOpenNotifications,
              modifier = Modifier.testTag("notifications_button"),
            ) {
              Icon(
                imageVector = Icons.Outlined.Notifications,
                contentDescription = "Notifications",
                tint = Slate800,
              )
            }
            if (uiState.unreadNotificationsCount > 0) {
              Box(
                modifier = Modifier
                  .align(Alignment.TopEnd)
                  .padding(top = 6.dp, end = 6.dp)
                  .size(18.dp)
                  .clip(CircleShape)
                  .background(Crimson600),
                contentAlignment = Alignment.Center,
              ) {
                Text(
                  text = uiState.unreadNotificationsCount.coerceAtMost(9).toString(),
                  style = MaterialTheme.typography.labelSmall,
                  color = PureWhite,
                  fontWeight = FontWeight.Bold,
                )
              }
            }
          }

          // Cart shortcut in Customer Mode on Compact
          if (uiState.activeRole == AppRole.CUSTOMER && !isExpanded) {
            Box {
              IconButton(
                onClick = onOpenCart,
                modifier = Modifier.testTag("cart_header_button"),
              ) {
                Icon(
                  imageVector = Icons.Outlined.ShoppingBag,
                  contentDescription = "Open cart",
                  tint = Slate800,
                )
              }
              if (uiState.cartCount > 0) {
                Box(
                  modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 6.dp, end = 6.dp)
                    .size(18.dp)
                    .clip(CircleShape)
                    .background(Saffron600),
                  contentAlignment = Alignment.Center,
                ) {
                  Text(
                    text = uiState.cartCount.coerceAtMost(9).toString(),
                    style = MaterialTheme.typography.labelSmall,
                    color = PureWhite,
                    fontWeight = FontWeight.Bold,
                  )
                }
              }
            }
          }

          // Install App Guide (Mobile / PC)
          IconButton(
            onClick = onOpenInstallGuide,
            modifier = Modifier.testTag("install_guide_button"),
          ) {
            Icon(
              imageVector = Icons.Outlined.InstallMobile,
              contentDescription = "Install app guide",
              tint = Slate700,
            )
          }

          // Reset Demo button
          IconButton(
            onClick = onResetDemo,
            modifier = Modifier.testTag("reset_demo_button"),
          ) {
            Icon(
              imageVector = Icons.Outlined.RestartAlt,
              contentDescription = "Reset demo data",
              tint = Saffron600,
            )
          }
        }
      }

      // Secondary row: Role pills (on phone) + Login/Accounts pill + Address selector (Customer mode)
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .horizontalScroll(rememberScrollState()),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        if (!isExpanded) {
          RoleSwitcherPillBar(
            activeRole = uiState.activeRole,
            onRoleChange = onRoleChange,
          )
        }

        // Login / Accounts pill button
        Surface(
          shape = RoundedCornerShape(50),
          color = Saffron50,
          border = BorderStroke(1.dp, Saffron100),
          modifier = Modifier
            .minimumInteractiveComponentSize()
            .clickable(onClick = onOpenLogin)
            .testTag("login_accounts_button"),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            Icon(
              imageVector = Icons.Filled.AccountCircle,
              contentDescription = null,
              tint = Saffron600,
              modifier = Modifier.size(18.dp),
            )
            Text(
              text = if (isExpanded) "Accounts • $activeAccountName" else "Login / Accounts",
              style = MaterialTheme.typography.labelLarge,
              color = Saffron700,
              maxLines = 1,
            )
          }
        }

        // Delivery Address selector pill in Customer Mode
        if (uiState.activeRole == AppRole.CUSTOMER) {
          Box {
            Surface(
              shape = RoundedCornerShape(50),
              color = Slate100,
              border = BorderStroke(1.dp, Slate200),
              modifier = Modifier
                .minimumInteractiveComponentSize()
                .clickable { addressMenuExpanded = true }
                .testTag("address_selector_pill"),
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp),
              ) {
                Icon(
                  imageVector = Icons.Filled.LocationOn,
                  contentDescription = null,
                  tint = Emerald600,
                  modifier = Modifier.size(16.dp),
                )
                Text(
                  text = uiState.selectedAddress?.let { "${it.label} • ${it.pinCode}" } ?: "Select Address",
                  style = MaterialTheme.typography.labelLarge,
                  color = Slate800,
                  maxLines = 1,
                )
                Icon(
                  imageVector = Icons.Filled.ArrowDropDown,
                  contentDescription = null,
                  tint = Slate600,
                  modifier = Modifier.size(18.dp),
                )
              }
            }
            DropdownMenu(
              expanded = addressMenuExpanded,
              onDismissRequest = { addressMenuExpanded = false },
            ) {
              uiState.data.addresses.forEach { addr ->
                DropdownMenuItem(
                  text = {
                    Column {
                      Text(addr.label, fontWeight = FontWeight.SemiBold)
                      Text(
                        addr.formatted(),
                        style = MaterialTheme.typography.bodySmall,
                        color = Slate600,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                      )
                    }
                  },
                  leadingIcon = {
                    Icon(
                      imageVector = if (addr.id == uiState.selectedAddressId) Icons.Filled.CheckCircle else Icons.Outlined.Place,
                      contentDescription = null,
                      tint = if (addr.id == uiState.selectedAddressId) Emerald600 else Slate500,
                    )
                  },
                  onClick = {
                    onSelectAddress(addr.id)
                    addressMenuExpanded = false
                  },
                )
              }
              HorizontalDivider()
              DropdownMenuItem(
                text = { Text("Add New Address", color = Saffron600, fontWeight = FontWeight.SemiBold) },
                leadingIcon = { Icon(Icons.Filled.AddLocationAlt, null, tint = Saffron600) },
                onClick = {
                  addressMenuExpanded = false
                  onOpenAddressDialog()
                },
              )
            }
          }
        } else {
          val verified = when (uiState.activeRole) {
            AppRole.KITCHEN -> uiState.activeKitchen.contractSigned
            AppRole.DELIVERY -> uiState.activePartner.contractSigned
            AppRole.CUSTOMER -> true
          }
          if (verified) ContractVerifiedBadge() else UnsignedKitchenBadge()
        }
      }
    }
  }
}

@Composable
fun RoleSwitcherPillBar(
  activeRole: AppRole,
  onRoleChange: (AppRole) -> Unit,
  modifier: Modifier = Modifier,
) {
  Surface(
    color = Slate100,
    shape = RoundedCornerShape(50),
    border = BorderStroke(1.dp, Slate200),
    modifier = modifier,
  ) {
    Row(
      modifier = Modifier.padding(3.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(2.dp),
    ) {
      AppRole.entries.forEach { role ->
        val selected = activeRole == role
        val icon = when (role) {
          AppRole.CUSTOMER -> Icons.Filled.Restaurant
          AppRole.KITCHEN -> Icons.Filled.SoupKitchen
          AppRole.DELIVERY -> Icons.Filled.DeliveryDining
        }
        Surface(
          color = if (selected) Saffron600 else androidx.compose.ui.graphics.Color.Transparent,
          contentColor = if (selected) PureWhite else Slate700,
          shape = RoundedCornerShape(50),
          modifier = Modifier
            .minimumInteractiveComponentSize()
            .clickable { onRoleChange(role) }
            .testTag("role_pill_${role.name.lowercase()}"),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 11.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
          ) {
            Icon(
              imageVector = icon,
              contentDescription = null,
              modifier = Modifier.size(15.dp),
            )
            Text(
              text = role.label,
              style = MaterialTheme.typography.labelLarge,
              maxLines = 1,
            )
          }
        }
      }
    }
  }
}
