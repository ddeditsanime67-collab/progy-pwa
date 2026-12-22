package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.AppRole
import com.example.data.NavaratnaContracts
import com.example.ui.components.ContractVerifiedBadge
import com.example.ui.components.NavaratnaBrandMark
import com.example.ui.components.UnsignedKitchenBadge
import com.example.ui.theme.*
import com.example.viewmodel.NavaratnaUiState
import com.example.viewmodel.NavaratnaViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoginAccountsDialog(
  uiState: NavaratnaUiState,
  vm: NavaratnaViewModel,
  onDismiss: () -> Unit,
) {
  var selectedTab by remember { mutableStateOf(uiState.activeRole) }

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
    containerColor = WarmCanvas,
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .verticalScroll(rememberScrollState())
        .padding(horizontal = 16.dp)
        .padding(bottom = 28.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      // Header
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(10.dp),
          modifier = Modifier.weight(1f),
        ) {
          NavaratnaBrandMark(size = 40.dp)
          Column {
            Text("Login & Accounts", style = MaterialTheme.typography.headlineMedium, color = Slate900)
            Text(
              "Switch roles or onboard with digital contract",
              style = MaterialTheme.typography.bodySmall,
              color = Slate600,
            )
          }
        }
        IconButton(onClick = onDismiss) {
          Icon(Icons.Filled.Close, contentDescription = "Close login hub")
        }
      }

      // Demo privacy note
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
          Icon(Icons.Filled.Info, null, tint = Amber600, modifier = Modifier.size(18.dp))
          Text(
            "Prototype Demo: Please use sample/dummy names and phone numbers — never enter real personal details.",
            style = MaterialTheme.typography.bodySmall,
            color = Slate800,
          )
        }
      }

      // Guest + 1-Click Demo Sign-In Actions
      Text("Quick Access (1-Click Demo)", style = MaterialTheme.typography.titleMedium, color = Slate800)
      OutlinedButton(
        onClick = { vm.continueAsGuest() },
        modifier = Modifier
          .fillMaxWidth()
          .testTag("guest_continue_button"),
      ) {
        Icon(Icons.Filled.PersonOutline, null, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(8.dp))
        Text("Continue as Guest (Customer)")
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        QuickSignInChip(
          title = "Customer",
          subtitle = "Demo User",
          icon = Icons.Filled.Restaurant,
          onClick = { vm.demoSignInCustomer() },
          modifier = Modifier.weight(1f).testTag("demo_signin_customer"),
        )
        QuickSignInChip(
          title = "Kitchen",
          subtitle = "Verified",
          icon = Icons.Filled.SoupKitchen,
          onClick = { vm.demoSignInKitchen() },
          modifier = Modifier.weight(1f).testTag("demo_signin_kitchen"),
        )
        QuickSignInChip(
          title = "Delivery",
          subtitle = "Verified",
          icon = Icons.Filled.DeliveryDining,
          onClick = { vm.demoSignInDelivery() },
          modifier = Modifier.weight(1f).testTag("demo_signin_delivery"),
        )
      }

      HorizontalDivider(color = Slate200)

      // Dedicated Role Tabs
      PrimaryTabRow(
        selectedTabIndex = selectedTab.ordinal,
        containerColor = PureWhite,
        contentColor = Saffron600,
      ) {
        AppRole.entries.forEach { role ->
          Tab(
            selected = selectedTab == role,
            onClick = { selectedTab = role },
            text = {
              Text(
                text = when (role) {
                  AppRole.CUSTOMER -> "Customer"
                  AppRole.KITCHEN -> "Kitchen"
                  AppRole.DELIVERY -> "Delivery"
                },
                maxLines = 1,
                fontWeight = if (selectedTab == role) FontWeight.Bold else FontWeight.Medium,
              )
            },
          )
        }
      }

      when (selectedTab) {
        AppRole.CUSTOMER -> CustomerLoginTab(uiState, vm)
        AppRole.KITCHEN -> KitchenLoginOnboardingTab(uiState, vm)
        AppRole.DELIVERY -> DeliveryLoginOnboardingTab(uiState, vm)
      }
    }
  }
}

@Composable
private fun QuickSignInChip(
  title: String,
  subtitle: String,
  icon: androidx.compose.ui.graphics.vector.ImageVector,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Surface(
    shape = RoundedCornerShape(14.dp),
    color = PureWhite,
    border = BorderStroke(1.dp, Slate200),
    modifier = modifier
      .minimumInteractiveComponentSize()
      .clickable(onClick = onClick),
  ) {
    Column(
      modifier = Modifier.padding(10.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
      Icon(icon, null, tint = Saffron600, modifier = Modifier.size(20.dp))
      Text(title, style = MaterialTheme.typography.titleSmall, color = Slate900, maxLines = 1)
      Text(subtitle, style = MaterialTheme.typography.bodySmall, color = Emerald600, maxLines = 1)
    }
  }
}

@Composable
private fun CustomerLoginTab(uiState: NavaratnaUiState, vm: NavaratnaViewModel) {
  var name by remember { mutableStateOf(uiState.data.customerProfile.name) }
  var phone by remember { mutableStateOf(uiState.data.customerProfile.phone) }

  Surface(
    shape = RoundedCornerShape(16.dp),
    color = PureWhite,
    border = BorderStroke(1.dp, Slate200),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Column(
      modifier = Modifier.padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Text("Customer Profile", style = MaterialTheme.typography.titleLarge, color = Slate900)
      OutlinedTextField(
        value = name,
        onValueChange = { name = it },
        label = { Text("Display Name") },
        singleLine = true,
        modifier = Modifier.fillMaxWidth(),
      )
      OutlinedTextField(
        value = phone,
        onValueChange = { phone = it },
        label = { Text("Sample Phone (Dummy Only)") },
        singleLine = true,
        modifier = Modifier.fillMaxWidth(),
      )
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          "Saved addresses: ${uiState.data.addresses.size}",
          style = MaterialTheme.typography.bodyMedium,
          color = Slate600,
        )
        TextButton(onClick = { vm.setAddressDialogVisible(true) }) {
          Icon(Icons.Filled.AddLocationAlt, null, modifier = Modifier.size(16.dp))
          Spacer(Modifier.width(4.dp))
          Text("Add New")
        }
      }
      Button(
        onClick = { vm.saveCustomerProfile(name, phone) },
        modifier = Modifier.fillMaxWidth().testTag("save_customer_profile_button"),
      ) {
        Text("Sign In as Customer")
      }
    }
  }
}

@Composable
private fun KitchenLoginOnboardingTab(uiState: NavaratnaUiState, vm: NavaratnaViewModel) {
  var createNew by remember { mutableStateOf(false) }

  Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
      FilterChip(
        selected = !createNew,
        onClick = { createNew = false },
        label = { Text("Switch Kitchen") },
      )
      FilterChip(
        selected = createNew,
        onClick = { createNew = true },
        label = { Text("+ New Onboarding") },
      )
    }

    if (!createNew) {
      uiState.data.kitchens.forEach { kitchen ->
        Surface(
          shape = RoundedCornerShape(14.dp),
          color = PureWhite,
          border = BorderStroke(1.dp, if (kitchen.id == uiState.activeKitchen.id) Saffron600 else Slate200),
          modifier = Modifier
            .fillMaxWidth()
            .clickable { vm.selectKitchenAccount(kitchen.id) },
        ) {
          Row(
            modifier = Modifier.padding(14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
              Text(kitchen.name, style = MaterialTheme.typography.titleMedium, color = Slate900)
              Text(kitchen.specialty, style = MaterialTheme.typography.bodySmall, color = Slate600)
              Text(kitchen.hygieneId, style = MaterialTheme.typography.labelSmall, color = Slate500)
            }
            if (kitchen.contractSigned) ContractVerifiedBadge() else UnsignedKitchenBadge()
          }
        }
      }
    } else {
      KitchenOnboardingForm(
        initialName = "",
        initialOwner = "",
        initialPhone = "98000-00001",
        initialHygiene = "FSSAI-OD-2026-",
        initialAddress = "",
        initialSpecialty = "North Indian • Daily Tiffin",
        ctaLabel = "Sign Contract & Onboard Kitchen",
        onSubmit = { name, owner, phone, hygiene, address, specialty, sig ->
          vm.onboardNewKitchen(name, owner, phone, hygiene, address, specialty, sig)
        },
      )
    }
  }
}

@Composable
private fun DeliveryLoginOnboardingTab(uiState: NavaratnaUiState, vm: NavaratnaViewModel) {
  var createNew by remember { mutableStateOf(false) }

  Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
      FilterChip(
        selected = !createNew,
        onClick = { createNew = false },
        label = { Text("Switch Partner") },
      )
      FilterChip(
        selected = createNew,
        onClick = { createNew = true },
        label = { Text("+ New Partner") },
      )
    }

    if (!createNew) {
      uiState.data.deliveryPartners.forEach { partner ->
        Surface(
          shape = RoundedCornerShape(14.dp),
          color = PureWhite,
          border = BorderStroke(1.dp, if (partner.id == uiState.activePartner.id) Saffron600 else Slate200),
          modifier = Modifier
            .fillMaxWidth()
            .clickable { vm.selectPartnerAccount(partner.id) },
        ) {
          Row(
            modifier = Modifier.padding(14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
              Text(partner.fullName, style = MaterialTheme.typography.titleMedium, color = Slate900)
              Text("${partner.vehicleType} • ${partner.serviceArea}", style = MaterialTheme.typography.bodySmall, color = Slate600)
              Text("${partner.completedDeliveries} deliveries • ₹${partner.earnings}", style = MaterialTheme.typography.labelSmall, color = Slate500)
            }
            if (partner.contractSigned) ContractVerifiedBadge() else UnsignedKitchenBadge()
          }
        }
      }
    } else {
      DeliveryOnboardingForm(
        initialName = "",
        initialPhone = "97000-00001",
        initialVehicle = "Bike",
        initialLicense = "DL-OD-2026-",
        initialArea = "Saheed Nagar • Central",
        ctaLabel = "Sign Handling Contract & Join",
        onSubmit = { fullName, phone, vehicle, license, area, sig ->
          vm.onboardOrSignPartner(null, fullName, phone, vehicle, license, area, sig)
        },
      )
    }
  }
}

@Composable
fun KitchenOnboardingForm(
  initialName: String,
  initialOwner: String,
  initialPhone: String,
  initialHygiene: String,
  initialAddress: String,
  initialSpecialty: String,
  ctaLabel: String,
  onSubmit: (String, String, String, String, String, String, String) -> Unit,
  isExistingKitchen: Boolean = false,
) {
  var name by remember(initialName) { mutableStateOf(initialName) }
  var owner by remember(initialOwner) { mutableStateOf(initialOwner) }
  var phone by remember(initialPhone) { mutableStateOf(initialPhone) }
  var hygiene by remember(initialHygiene) { mutableStateOf(initialHygiene) }
  var address by remember(initialAddress) { mutableStateOf(initialAddress) }
  var specialty by remember(initialSpecialty) { mutableStateOf(initialSpecialty) }
  var signature by remember { mutableStateOf("") }
  var agreed by remember { mutableStateOf(false) }

  Surface(
    shape = RoundedCornerShape(16.dp),
    color = PureWhite,
    border = BorderStroke(1.dp, Slate200),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Column(
      modifier = Modifier.padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Text(
        "Progy Cloud Kitchen Quality Assurance Contract",
        style = MaterialTheme.typography.titleLarge,
        color = Slate900,
      )
      if (!isExistingKitchen) {
        OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Kitchen Name *") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
        OutlinedTextField(value = owner, onValueChange = { owner = it }, label = { Text("Owner Name *") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
        OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("Sample Phone (Demo)") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
        OutlinedTextField(value = specialty, onValueChange = { specialty = it }, label = { Text("Cuisine Specialty") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
      }
      OutlinedTextField(value = hygiene, onValueChange = { hygiene = it }, label = { Text("FSSAI / Hygiene License ID") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
      OutlinedTextField(value = address, onValueChange = { address = it }, label = { Text("Pickup Address") }, modifier = Modifier.fillMaxWidth())

      // Contract clauses box with highlighted 50% penalty
      Surface(
        shape = RoundedCornerShape(12.dp),
        color = Crimson50,
        border = BorderStroke(1.dp, Crimson100),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Icon(Icons.Filled.Gavel, null, tint = Crimson600, modifier = Modifier.size(18.dp))
            Text("Quality Accountability Terms", style = MaterialTheme.typography.titleSmall, color = Crimson700)
          }
          NavaratnaContracts.kitchenClauses.forEach { (title, body) ->
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
              Text(title, style = MaterialTheme.typography.labelLarge, color = if (title.contains("50%")) Crimson700 else Slate900)
              Text(body, style = MaterialTheme.typography.bodySmall, color = Slate700)
            }
          }
        }
      }

      Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
          .fillMaxWidth()
          .minimumInteractiveComponentSize()
          .clickable { agreed = !agreed },
      ) {
        Checkbox(checked = agreed, onCheckedChange = { agreed = it })
        Text(
          "I agree to the Hygiene Standards, Tamper Sealing, and the automatic 50% Quality Breach Penalty.",
          style = MaterialTheme.typography.bodySmall,
          color = Slate800,
        )
      }

      OutlinedTextField(
        value = signature,
        onValueChange = { signature = it },
        label = { Text("Digital Signature (Type Full Name) *") },
        leadingIcon = { Icon(Icons.Filled.Draw, null) },
        modifier = Modifier.fillMaxWidth(),
        singleLine = true,
      )

      Button(
        onClick = { onSubmit(name, owner, phone, hygiene, address, specialty, signature) },
        enabled = agreed && signature.isNotBlank() && (isExistingKitchen || (name.isNotBlank() && owner.isNotBlank())),
        modifier = Modifier.fillMaxWidth().testTag("sign_kitchen_contract_button"),
        colors = ButtonDefaults.buttonColors(containerColor = Emerald600),
      ) {
        Icon(Icons.Filled.Verified, null, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(8.dp))
        Text(ctaLabel)
      }
    }
  }
}

@Composable
fun DeliveryOnboardingForm(
  initialName: String,
  initialPhone: String,
  initialVehicle: String,
  initialLicense: String,
  initialArea: String,
  ctaLabel: String,
  onSubmit: (String, String, String, String, String, String) -> Unit,
) {
  var fullName by remember(initialName) { mutableStateOf(initialName) }
  var phone by remember(initialPhone) { mutableStateOf(initialPhone) }
  var vehicle by remember(initialVehicle) { mutableStateOf(initialVehicle) }
  var license by remember(initialLicense) { mutableStateOf(initialLicense) }
  var area by remember(initialArea) { mutableStateOf(initialArea) }
  var signature by remember { mutableStateOf("") }
  var agreed by remember { mutableStateOf(false) }

  Surface(
    shape = RoundedCornerShape(16.dp),
    color = PureWhite,
    border = BorderStroke(1.dp, Slate200),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Column(
      modifier = Modifier.padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Text(
        "Progy Delivery Partner Handling & Seal Contract",
        style = MaterialTheme.typography.titleLarge,
        color = Slate900,
      )
      OutlinedTextField(value = fullName, onValueChange = { fullName = it }, label = { Text("Partner Full Name *") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
      OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("Sample Phone (Demo)") }, modifier = Modifier.fillMaxWidth(), singleLine = true)

      Text("Vehicle Type", style = MaterialTheme.typography.labelLarge, color = Slate700)
      Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        NavaratnaContracts.vehicleTypes.forEach { v ->
          FilterChip(
            selected = vehicle == v,
            onClick = { vehicle = v },
            label = { Text(v) },
          )
        }
      }

      OutlinedTextField(value = license, onValueChange = { license = it }, label = { Text("ID / License Ref") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
      OutlinedTextField(value = area, onValueChange = { area = it }, label = { Text("Service Area") }, modifier = Modifier.fillMaxWidth(), singleLine = true)

      Surface(
        shape = RoundedCornerShape(12.dp),
        color = Emerald50,
        border = BorderStroke(1.dp, Emerald100),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Icon(Icons.Filled.Shield, null, tint = Emerald600, modifier = Modifier.size(18.dp))
            Text("Handling & Tamper Seal Terms", style = MaterialTheme.typography.titleSmall, color = Emerald600)
          }
          NavaratnaContracts.deliveryClauses.forEach { (title, body) ->
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
              Text(title, style = MaterialTheme.typography.labelLarge, color = Slate900)
              Text(body, style = MaterialTheme.typography.bodySmall, color = Slate700)
            }
          }
        }
      }

      Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
          .fillMaxWidth()
          .minimumInteractiveComponentSize()
          .clickable { agreed = !agreed },
      ) {
        Checkbox(checked = agreed, onCheckedChange = { agreed = it })
        Text(
          "I agree to verify tamper-evident seals at pickup and honestly inspect disputed returns.",
          style = MaterialTheme.typography.bodySmall,
          color = Slate800,
        )
      }

      OutlinedTextField(
        value = signature,
        onValueChange = { signature = it },
        label = { Text("Digital Signature (Type Full Name) *") },
        leadingIcon = { Icon(Icons.Filled.Draw, null) },
        modifier = Modifier.fillMaxWidth(),
        singleLine = true,
      )

      Button(
        onClick = { onSubmit(fullName, phone, vehicle, license, area, signature) },
        enabled = agreed && signature.isNotBlank() && fullName.isNotBlank(),
        modifier = Modifier.fillMaxWidth().testTag("sign_delivery_contract_button"),
        colors = ButtonDefaults.buttonColors(containerColor = Emerald600),
      ) {
        Icon(Icons.Filled.Verified, null, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(8.dp))
        Text(ctaLabel)
      }
    }
  }
}
