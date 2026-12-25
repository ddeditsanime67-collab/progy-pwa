package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.AppConfigDoc
import com.example.data.GeoRouting
import com.example.data.UserProfile
import com.example.i18n.AppLanguage
import com.example.i18n.LocalAppLanguage
import com.example.i18n.LocalLanguageSwitcher
import com.example.i18n.LocalOpenLanguageSplash
import com.example.ui.components.ProgyThermalRibbon
import com.example.ui.components.StatusPill
import com.example.ui.theme.*
import com.example.viewmodel.ProgyViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.auth

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun SettingsBoardScreen(
  vm: ProgyViewModel,
  profile: UserProfile,
  onClose: () -> Unit,
  onSignOut: () -> Unit,
) {
  BackHandler { onClose() }

  val currentLang = LocalAppLanguage.current
  val switchLang = LocalLanguageSwitcher.current
  val openLanguageSplash = LocalOpenLanguageSplash.current
  val addresses by vm.addresses.collectAsStateWithLifecycle()
  val branches by vm.branches.collectAsStateWithLifecycle()
  val appConfig by vm.appConfig.collectAsStateWithLifecycle()
  val activeBranchId by vm.activeBranchId.collectAsStateWithLifecycle()
  val localMultiBranch by vm.localMultiBranchOverride.collectAsStateWithLifecycle()
  val multiBranchEnabled = localMultiBranch ?: profile.multiBranchEnabled ?: appConfig.multiBranchEnabled
  val busy by vm.busy.collectAsStateWithLifecycle()
  val primaryAddress = addresses.firstOrNull()

  var cfgBrand by remember(appConfig.appBrandName) { mutableStateOf(appConfig.appBrandName) }
  var cfgBanner by remember(appConfig.announcementBanner) { mutableStateOf(appConfig.announcementBanner) }
  var cfgFee by remember(appConfig.defaultDeliveryFee) { mutableStateOf(appConfig.defaultDeliveryFee.toString()) }
  var cfgFreeMin by remember(appConfig.freeDeliveryThreshold) { mutableStateOf(appConfig.freeDeliveryThreshold.toString()) }
  var cfgGst by remember(appConfig.gstPercent) { mutableStateOf(appConfig.gstPercent.toString()) }
  var cfgMaxKm by remember(appConfig.onDemandMaxKm) { mutableStateOf(appConfig.onDemandMaxKm.toString()) }
  var cfgSupportEmail by remember(appConfig.supportEmail) { mutableStateOf(appConfig.supportEmail) }
  var cfgSupportPhone by remember(appConfig.supportPhone) { mutableStateOf(appConfig.supportPhone) }
  var cfgPolicy by remember(appConfig.refundPolicyText) { mutableStateOf(appConfig.refundPolicyText) }

  var displayName by remember(profile.id) { mutableStateOf(profile.displayName) }
  var brandName by remember(profile.id) { mutableStateOf(profile.brandName.orEmpty()) }
  var contactEmail by remember(profile.id) { mutableStateOf(profile.contactEmail ?: profile.email) }
  var phone by remember(profile.id) { mutableStateOf(profile.phone) }
  var chosenLang by remember(currentLang) { mutableStateOf(currentLang) }
  var networkOptIn by remember(profile.id) { mutableStateOf(profile.progyNetworkOptIn) }

  var addrLabel by remember(primaryAddress?.id) { mutableStateOf(primaryAddress?.label ?: "Home") }
  var street by remember(primaryAddress?.id) { mutableStateOf(primaryAddress?.street.orEmpty()) }
  var landmark by remember(primaryAddress?.id) { mutableStateOf(primaryAddress?.landmark.orEmpty()) }
  var area by remember(primaryAddress?.id) { mutableStateOf(primaryAddress?.area ?: GeoRouting.areaPresets.first().area) }
  var pinCode by remember(primaryAddress?.id) { mutableStateOf(primaryAddress?.pinCode ?: GeoRouting.areaPresets.first().pinCode) }

  var newPassword by remember { mutableStateOf("") }
  var confirmPassword by remember { mutableStateOf("") }
  var securityBusy by remember { mutableStateOf(false) }

  val firebaseUser = Firebase.auth.currentUser
  val hasPasswordProvider = remember(firebaseUser) {
    firebaseUser?.providerData?.any { it.providerId == "password" } == true
  }

  Scaffold(
    containerColor = WarmCanvas,
    topBar = {
      TopAppBar(
        colors = TopAppBarDefaults.topAppBarColors(containerColor = PureWhite),
        title = {
          Column {
            Text("Settings Board", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = Slate900)
            Text("${profile.parsedRole.label} • ${profile.email}", style = MaterialTheme.typography.bodySmall, color = Slate500)
          }
        },
        navigationIcon = {
          IconButton(onClick = onClose, modifier = Modifier.testTag("settings_back_button")) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Slate900)
          }
        },
      )
    },
  ) { innerPadding ->
    Column(
      modifier = Modifier
        .fillMaxSize()
        .padding(innerPadding)
        .verticalScroll(rememberScrollState())
        .padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      ProgyThermalRibbon()

      // 1. Profile, Person's / Brand Name, Email & Phone
      Surface(
        shape = RoundedCornerShape(18.dp),
        color = PureWhite,
        border = BorderStroke(1.dp, Slate200),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
          Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Icon(Icons.Filled.ManageAccounts, contentDescription = null, tint = Saffron600)
            Text("Identity & Contact Details", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = Slate900)
          }
          OutlinedTextField(
            value = displayName,
            onValueChange = { displayName = it },
            label = { Text("Person's / Full Name") },
            leadingIcon = { Icon(Icons.Filled.Person, contentDescription = null) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth().testTag("settings_name_input"),
          )
          OutlinedTextField(
            value = brandName,
            onValueChange = { brandName = it },
            label = { Text("Business / Fashion / Kitchen Brand Name (Optional)") },
            leadingIcon = { Icon(Icons.Filled.Storefront, contentDescription = null) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth().testTag("settings_brand_input"),
          )
          OutlinedTextField(
            value = contactEmail,
            onValueChange = { contactEmail = it },
            label = { Text("Contact / Notification Email") },
            leadingIcon = { Icon(Icons.Filled.Email, contentDescription = null) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
            singleLine = true,
            modifier = Modifier.fillMaxWidth().testTag("settings_email_input"),
          )
          Text(
            text = "Login Google ID: ${profile.email} (changing contact email updates notifications & invoices without altering your Google login).",
            style = MaterialTheme.typography.labelSmall,
            color = Slate500,
          )
          OutlinedTextField(
            value = phone,
            onValueChange = { phone = it },
            label = { Text("Phone Number") },
            leadingIcon = { Icon(Icons.Filled.Phone, contentDescription = null) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
            singleLine = true,
            modifier = Modifier.fillMaxWidth().testTag("settings_phone_input"),
          )
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Column(modifier = Modifier.weight(1f)) {
              Text("Progy Network Protection", style = MaterialTheme.typography.titleSmall, color = Slate900)
              Text("Tamper-seal tracking & 50% cashback protection", style = MaterialTheme.typography.bodySmall, color = Slate500)
            }
            Switch(checked = networkOptIn, onCheckedChange = { networkOptIn = it })
          }
          Button(
            onClick = {
              switchLang(chosenLang)
              vm.updateAccountSettings(
                displayName = displayName,
                phone = phone,
                contactEmail = contactEmail,
                brandName = brandName,
                selectedLanguage = chosenLang.code,
                progyNetworkOptIn = networkOptIn,
              )
            },
            enabled = !busy,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth().height(48.dp).testTag("settings_save_profile_button"),
          ) {
            Text(if (busy) "Saving…" else "Save Name, Email, Phone & Preferences", fontWeight = FontWeight.Bold)
          }
        }
      }

      // 2. Language Selection (All 8 Odisha Languages)
      Surface(
        shape = RoundedCornerShape(18.dp),
        color = PureWhite,
        border = BorderStroke(1.dp, Slate200),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              Icon(Icons.Filled.Translate, contentDescription = null, tint = Emerald600)
              Text("Language Selection", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = Slate900)
            }
            StatusPill(chosenLang.nativeLabel, Emerald50, Emerald600)
          }
          FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            AppLanguage.allOdishaLanguages.forEach { lang ->
              FilterChip(
                selected = chosenLang == lang,
                onClick = {
                  chosenLang = lang
                  switchLang(lang)
                },
                label = { Text("${lang.nativeLabel} (${lang.englishName})") },
                modifier = Modifier.testTag("settings_lang_${lang.code}"),
              )
            }
          }
          OutlinedButton(
            onClick = {
              onClose()
              openLanguageSplash()
            },
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth().testTag("settings_open_splash_button"),
          ) {
            Icon(Icons.Filled.Language, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(6.dp))
            Text("Open Language & Welcome Screen")
          }
        }
      }

      // 2b. Multi-Branch System Toggle & Active Branch Selector
      Surface(
        shape = RoundedCornerShape(18.dp),
        color = PureWhite,
        border = BorderStroke(1.dp, if (multiBranchEnabled) Saffron500 else Slate200),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.weight(1f)) {
              Icon(Icons.Filled.AccountTree, contentDescription = null, tint = Saffron600)
              Column {
                Text("Multi-Branch System", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = Slate900)
                Text("Manage & switch kitchens and daily menus per branch", style = MaterialTheme.typography.bodySmall, color = Slate500)
              }
            }
            Switch(
              checked = multiBranchEnabled,
              onCheckedChange = { vm.setMultiBranchEnabled(it) },
              modifier = Modifier.testTag("settings_multibranch_switch"),
            )
          }
          if (multiBranchEnabled) {
            Text("Active Branch (${branches.count { it.active }} active)", style = MaterialTheme.typography.labelLarge, color = Slate700)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.horizontalScroll(rememberScrollState())) {
              FilterChip(
                selected = activeBranchId.isNullOrBlank(),
                onClick = { vm.selectBranch(null) },
                label = { Text("All Branches") },
              )
              branches.filter { it.active }.forEach { br ->
                FilterChip(
                  selected = activeBranchId == br.id,
                  onClick = { vm.selectBranch(br.id) },
                  label = { Text("${br.name} (${br.code})") },
                )
              }
            }
          }
        }
      }

      // 2c. Owner Global Editable App Config (Everything Changeable Anytime)
      if (vm.isOwnerEmail) {
        Surface(
          shape = RoundedCornerShape(18.dp),
          color = PureWhite,
          border = BorderStroke(1.dp, Emerald500.copy(alpha = 0.5f)),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              Icon(Icons.Filled.Tune, contentDescription = null, tint = Emerald600)
              Text("Owner Global Editable Controls", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = Slate900)
            }
            Text("Edit app brand, banner, fees, GST, delivery zone & policy anytime.", style = MaterialTheme.typography.bodySmall, color = Slate500)
            OutlinedTextField(value = cfgBrand, onValueChange = { cfgBrand = it }, label = { Text("App Brand Name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = cfgBanner, onValueChange = { cfgBanner = it }, label = { Text("Home Announcement Banner") }, modifier = Modifier.fillMaxWidth())
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              OutlinedTextField(value = cfgFee, onValueChange = { cfgFee = it.filter(Char::isDigit) }, label = { Text("Delivery ₹") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.weight(1f))
              OutlinedTextField(value = cfgFreeMin, onValueChange = { cfgFreeMin = it.filter(Char::isDigit) }, label = { Text("Free Over ₹") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.weight(1f))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              OutlinedTextField(value = cfgGst, onValueChange = { cfgGst = it.filter(Char::isDigit) }, label = { Text("GST %") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.weight(1f))
              OutlinedTextField(value = cfgMaxKm, onValueChange = { cfgMaxKm = it }, label = { Text("On-Demand km") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true, modifier = Modifier.weight(1f))
            }
            OutlinedTextField(value = cfgSupportEmail, onValueChange = { cfgSupportEmail = it }, label = { Text("Support Email") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = cfgSupportPhone, onValueChange = { cfgSupportPhone = it }, label = { Text("Support Phone") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = cfgPolicy, onValueChange = { cfgPolicy = it }, label = { Text("Strict Refund Policy Notice") }, modifier = Modifier.fillMaxWidth())
            Button(
              onClick = {
                vm.saveAppConfig(
                  AppConfigDoc(
                    id = "global",
                    appBrandName = cfgBrand.ifBlank { "Progy" },
                    announcementBanner = cfgBanner,
                    multiBranchEnabled = multiBranchEnabled,
                    defaultDeliveryFee = cfgFee.toLongOrNull() ?: 29L,
                    freeDeliveryThreshold = cfgFreeMin.toLongOrNull() ?: 499L,
                    gstPercent = cfgGst.toLongOrNull() ?: 5L,
                    onDemandMaxKm = cfgMaxKm.toDoubleOrNull() ?: 3.5,
                    supportEmail = cfgSupportEmail,
                    supportPhone = cfgSupportPhone,
                    refundPolicyText = cfgPolicy,
                  )
                )
              },
              enabled = !busy,
              colors = ButtonDefaults.buttonColors(containerColor = Emerald600),
              shape = RoundedCornerShape(14.dp),
              modifier = Modifier.fillMaxWidth().height(48.dp).testTag("settings_save_global_config_button"),
            ) {
              Text("Save Global App Settings", fontWeight = FontWeight.Bold)
            }
          }
        }
      }

      // 3. Default Address Editor
      Surface(
        shape = RoundedCornerShape(18.dp),
        color = PureWhite,
        border = BorderStroke(1.dp, Slate200),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
          Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Icon(Icons.Filled.LocationOn, contentDescription = null, tint = Saffron600)
            Text("Delivery / Pickup Address", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = Slate900)
          }
          Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.horizontalScroll(rememberScrollState())) {
            GeoRouting.areaPresets.forEach { preset ->
              FilterChip(
                selected = pinCode == preset.pinCode,
                onClick = { area = preset.area; pinCode = preset.pinCode },
                label = { Text(preset.area.substringBefore(",")) },
              )
            }
          }
          Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(value = addrLabel, onValueChange = { addrLabel = it }, label = { Text("Label") }, singleLine = true, modifier = Modifier.weight(0.42f))
            OutlinedTextField(value = pinCode, onValueChange = { pinCode = it }, label = { Text("PIN Code") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(0.58f))
          }
          OutlinedTextField(value = street, onValueChange = { street = it }, label = { Text("House / Plot / Street") }, singleLine = true, modifier = Modifier.fillMaxWidth().testTag("settings_street_input"))
          OutlinedTextField(value = landmark, onValueChange = { landmark = it }, label = { Text("Landmark (Optional)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
          OutlinedTextField(value = area, onValueChange = { area = it }, label = { Text("Area / City") }, singleLine = true, modifier = Modifier.fillMaxWidth())
          Button(
            onClick = {
              val (lat, lng) = GeoRouting.coordsForPinOrArea(pinCode, area)
              vm.saveAddress(addrLabel, street, landmark, area, pinCode, lat, lng)
            },
            enabled = !busy && street.trim().length >= 3 && pinCode.trim().length >= 4,
            colors = ButtonDefaults.buttonColors(containerColor = Emerald600),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth().height(48.dp).testTag("settings_save_address_button"),
          ) {
            Text("Save Address", fontWeight = FontWeight.Bold)
          }
        }
      }

      // 4. Password & Security (Real Firebase Auth)
      Surface(
        shape = RoundedCornerShape(18.dp),
        color = PureWhite,
        border = BorderStroke(1.dp, Slate200),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
          Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Icon(Icons.Filled.Lock, contentDescription = null, tint = SkyInfo)
            Text("Password & Security", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = Slate900)
          }
          if (hasPasswordProvider) {
            OutlinedTextField(
              value = newPassword,
              onValueChange = { newPassword = it },
              label = { Text("New Password (min 6 chars)") },
              visualTransformation = PasswordVisualTransformation(),
              singleLine = true,
              modifier = Modifier.fillMaxWidth(),
            )
            OutlinedTextField(
              value = confirmPassword,
              onValueChange = { confirmPassword = it },
              label = { Text("Confirm New Password") },
              visualTransformation = PasswordVisualTransformation(),
              singleLine = true,
              modifier = Modifier.fillMaxWidth(),
            )
            Button(
              onClick = {
                if (newPassword.length < 6) {
                  vm.toast("Password must be at least 6 characters.")
                } else if (newPassword != confirmPassword) {
                  vm.toast("Passwords do not match.")
                } else {
                  securityBusy = true
                  firebaseUser?.updatePassword(newPassword)
                    ?.addOnSuccessListener {
                      securityBusy = false
                      newPassword = ""
                      confirmPassword = ""
                      vm.toast("Password updated successfully!")
                    }
                    ?.addOnFailureListener { e ->
                      securityBusy = false
                      vm.toast(e.localizedMessage ?: "Please sign in again before changing password.")
                    }
                }
              },
              enabled = !securityBusy,
              shape = RoundedCornerShape(14.dp),
              modifier = Modifier.fillMaxWidth().height(48.dp),
            ) {
              Text("Update Password", fontWeight = FontWeight.Bold)
            }
          } else {
            Surface(color = SkyInfoContainer, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
              Text(
                text = "You signed in with Google (${profile.email}). Manage your Google password in your Google Account security settings, or send a password-setup/reset link to your email below.",
                style = MaterialTheme.typography.bodySmall,
                color = Slate800,
                modifier = Modifier.padding(12.dp),
              )
            }
            OutlinedButton(
              onClick = {
                val targetEmail = profile.email.trim()
                if (targetEmail.isNotEmpty()) {
                  securityBusy = true
                  Firebase.auth.sendPasswordResetEmail(targetEmail)
                    .addOnSuccessListener {
                      securityBusy = false
                      vm.toast("Security reset link sent to $targetEmail")
                    }
                    .addOnFailureListener { e ->
                      securityBusy = false
                      vm.toast(e.localizedMessage ?: "Could not send email right now.")
                    }
                }
              },
              enabled = !securityBusy,
              shape = RoundedCornerShape(12.dp),
              modifier = Modifier.fillMaxWidth(),
            ) {
              Icon(Icons.Filled.MarkEmailRead, contentDescription = null, modifier = Modifier.size(18.dp))
              Spacer(Modifier.width(6.dp))
              Text("Send Password Link to Email")
            }
          }
        }
      }

      // 4b. Job & Partner Application (Upload FSSAI Code & Contract Paper)
      var showJobDialog by remember { mutableStateOf(false) }
      Surface(
        shape = RoundedCornerShape(18.dp),
        color = PureWhite,
        border = BorderStroke(1.dp, Saffron600.copy(alpha = 0.35f)),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Icon(Icons.Filled.WorkOutline, contentDescription = null, tint = Saffron600)
            Text("Job & Partner Application", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = Slate900)
          }
          Text(
            "Upload photo of your FSSAI code, signed contract paper, phone number (+91 format), and accept the 50% cashback penalty clause. Sent directly to Admins only.",
            style = MaterialTheme.typography.bodySmall,
            color = Slate600,
          )
          Button(
            onClick = { showJobDialog = true },
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth().height(48.dp).testTag("settings_open_job_button"),
          ) {
            Icon(Icons.Filled.UploadFile, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text("Open Job Form & Upload Docs", fontWeight = FontWeight.Bold)
          }
        }
      }
      if (showJobDialog) {
        JobApplicationDialog(
          profile = profile,
          defaultRole = if (profile.parsedRole == com.example.data.UserRole.DELIVERY) "DELIVERY" else "KITCHEN",
          busy = busy,
          onDismiss = { showJobDialog = false },
          onSubmit = { name, appPhone, role, fssaiCode, fssaiPhoto, contractPhoto, agreed50, notes ->
            vm.submitJobApplication(profile, name, appPhone, role, fssaiCode, fssaiPhoto, contractPhoto, agreed50, notes) {
              showJobDialog = false
            }
          },
        )
      }

      // 5. Switch Account / Sign Out
      OutlinedButton(
        onClick = {
          onClose()
          onSignOut()
        },
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, Crimson600.copy(alpha = 0.45f)),
        colors = ButtonDefaults.outlinedButtonColors(contentColor = Crimson600),
        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("settings_sign_out_button"),
      ) {
        Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(8.dp))
        Text("Switch Account / Sign Out", fontWeight = FontWeight.Bold)
      }

      Spacer(Modifier.height(24.dp))
    }
  }
}
