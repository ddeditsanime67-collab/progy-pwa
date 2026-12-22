package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.OWNER_EMAIL
import com.example.data.StaffMemberDoc
import com.example.data.UserRole
import com.example.ui.components.NavaratnaBrandMark
import com.example.ui.components.StatusPill
import com.example.ui.theme.*

@Composable
fun RoleOnboardingScreen(
  email: String,
  initialDisplayName: String,
  staffOffer: StaffMemberDoc?,
  busy: Boolean,
  onRegister: (displayName: String, phone: String, role: UserRole, rank: String?, kitchenId: String?) -> Unit,
  onSignOut: () -> Unit,
) {
  val isOwner = email.trim().lowercase() == OWNER_EMAIL
  var displayName by remember(initialDisplayName, staffOffer) {
    mutableStateOf(staffOffer?.fullName?.ifBlank { initialDisplayName } ?: initialDisplayName)
  }
  var phone by remember(staffOffer) { mutableStateOf(staffOffer?.phone ?: "") }
  var selectedRole by remember(isOwner, staffOffer) {
    mutableStateOf(
      when {
        isOwner -> UserRole.OWNER
        staffOffer != null -> staffOffer.parsedRole
        else -> UserRole.CUSTOMER
      }
    )
  }
  var errorText by remember { mutableStateOf<String?>(null) }

  Column(
    modifier = Modifier
      .fillMaxSize()
      .background(WarmCanvas)
      .systemBarsPadding()
      .verticalScroll(rememberScrollState())
      .padding(20.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    Column(
      modifier = Modifier.widthIn(max = 560.dp).fillMaxWidth(),
      verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
          NavaratnaBrandMark(size = 38.dp)
          Column {
            Text("Complete Your Account", style = MaterialTheme.typography.headlineMedium, color = Slate900)
            Text(email, style = MaterialTheme.typography.bodySmall, color = Slate600)
          }
        }
        TextButton(onClick = onSignOut) {
          Text("Sign out")
        }
      }

      if (isOwner) {
        Surface(
          color = Saffron50,
          border = BorderStroke(1.5.dp, Saffron500),
          shape = RoundedCornerShape(16.dp),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Row(modifier = Modifier.padding(16.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Icon(Icons.Filled.AdminPanelSettings, contentDescription = null, tint = Saffron600)
            Column {
              Text("Owner Account Recognized", style = MaterialTheme.typography.titleMedium, color = Saffron700)
              Text(
                "You are signing in as the verified Company Owner ($OWNER_EMAIL). You can hire staff, assign ranks, manage kitchens & daily menus, and oversee all orders.",
                style = MaterialTheme.typography.bodySmall,
                color = Slate700,
              )
            }
          }
        }
      } else if (staffOffer != null && staffOffer.active) {
        Surface(
          color = Emerald50,
          border = BorderStroke(1.5.dp, Emerald500),
          shape = RoundedCornerShape(16.dp),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              Icon(Icons.Filled.Verified, contentDescription = null, tint = Emerald600)
              Text("Official Hiring Assignment Found", style = MaterialTheme.typography.titleMedium, color = Emerald600)
            }
            Text(
              "The Progy Owner hired you as ${staffOffer.parsedRole.label}.",
              style = MaterialTheme.typography.bodyMedium,
              color = Slate900,
            )
            StatusPill(
              text = "Rank: ${staffOffer.rank}",
              containerColor = Emerald100,
              contentColor = Emerald600,
              icon = Icons.Filled.WorkspacePremium,
            )
          }
        }
      }

      Surface(
        shape = RoundedCornerShape(20.dp),
        color = PureWhite,
        border = BorderStroke(1.dp, Slate200),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
          Text("Account Details", style = MaterialTheme.typography.titleLarge, color = Slate900)

          OutlinedTextField(
            value = displayName,
            onValueChange = { displayName = it },
            label = { Text("Full Name") },
            leadingIcon = { Icon(Icons.Filled.Person, contentDescription = null) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth().testTag("onboard_name_input"),
          )

          OutlinedTextField(
            value = phone,
            onValueChange = { phone = it },
            label = { Text("Mobile Number") },
            leadingIcon = { Icon(Icons.Filled.Phone, contentDescription = null) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth().testTag("onboard_phone_input"),
          )

          if (!isOwner && staffOffer == null) {
            Spacer(Modifier.height(4.dp))
            Text("Choose Your Section (Permanent)", style = MaterialTheme.typography.titleMedium, color = Slate900)
            Text(
              "For security, your account is locked to one section. Customers cannot access Kitchen or Delivery tools unless promoted by the Owner.",
              style = MaterialTheme.typography.bodySmall,
              color = Slate600,
            )

            RoleOptionCard(
              selected = selectedRole == UserRole.CUSTOMER,
              icon = Icons.Filled.Restaurant,
              title = "Customer",
              desc = "Browse company kitchens, daily specials, auto nearest-kitchen routing, track seals & fair returns.",
              onClick = { selectedRole = UserRole.CUSTOMER },
            )
            RoleOptionCard(
              selected = selectedRole == UserRole.KITCHEN,
              icon = Icons.Filled.SoupKitchen,
              title = "Cloud Kitchen Partner",
              desc = "Register your kitchen, sign the quality contract, post daily food specials & update menus live.",
              onClick = { selectedRole = UserRole.KITCHEN },
            )
            RoleOptionCard(
              selected = selectedRole == UserRole.DELIVERY,
              icon = Icons.Filled.DeliveryDining,
              title = "Delivery Partner",
              desc = "Accept sealed pickups, verify tamper seals, complete deliveries & audit return claims.",
              onClick = { selectedRole = UserRole.DELIVERY },
            )
          }

          if (errorText != null) {
            Text(errorText ?: "", style = MaterialTheme.typography.bodySmall, color = Crimson600)
          }

          Button(
            onClick = {
              if (displayName.trim().length < 2) {
                errorText = "Please enter your full name."
              } else if (phone.trim().length < 6) {
                errorText = "Please enter a valid mobile number (at least 6 digits)."
              } else {
                errorText = null
                onRegister(
                  displayName.trim(),
                  phone.trim(),
                  selectedRole,
                  if (isOwner) "Founder & Owner" else staffOffer?.rank,
                  staffOffer?.kitchenId,
                )
              }
            },
            enabled = !busy,
            modifier = Modifier.fillMaxWidth().height(52.dp).testTag("complete_registration_button"),
            shape = RoundedCornerShape(14.dp),
          ) {
            if (busy) {
              CircularProgressIndicator(modifier = Modifier.size(20.dp), color = PureWhite, strokeWidth = 2.dp)
            } else {
              Text(
                text = when (selectedRole) {
                  UserRole.OWNER -> "Enter Owner Console"
                  UserRole.KITCHEN -> "Register as Cloud Kitchen"
                  UserRole.DELIVERY -> "Register as Delivery Partner"
                  UserRole.CUSTOMER -> "Start Ordering on Progy"
                },
                fontWeight = FontWeight.Bold,
              )
            }
          }
        }
      }
    }
  }
}

@Composable
private fun RoleOptionCard(
  selected: Boolean,
  icon: ImageVector,
  title: String,
  desc: String,
  onClick: () -> Unit,
) {
  Surface(
    shape = RoundedCornerShape(14.dp),
    color = if (selected) Saffron50 else PureWhite,
    border = BorderStroke(if (selected) 2.dp else 1.dp, if (selected) Saffron600 else Slate200),
    modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
  ) {
    Row(
      modifier = Modifier.padding(14.dp),
      horizontalArrangement = Arrangement.spacedBy(12.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Icon(
        imageVector = icon,
        contentDescription = null,
        tint = if (selected) Saffron600 else Slate500,
        modifier = Modifier.size(28.dp),
      )
      Column(modifier = Modifier.weight(1f)) {
        Text(title, style = MaterialTheme.typography.titleMedium, color = Slate900)
        Text(desc, style = MaterialTheme.typography.bodySmall, color = Slate600)
      }
      RadioButton(selected = selected, onClick = onClick)
    }
  }
}
