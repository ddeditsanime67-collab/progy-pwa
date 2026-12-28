package com.example.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.BuildConfig
import com.example.auth.GoogleAuthHelper
import com.example.data.*
import com.example.i18n.*
import com.example.ui.screens.*
import com.example.ui.theme.Saffron600
import com.example.viewmodel.ProgyViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import kotlinx.coroutines.launch

@Composable
fun ProgyApp() {
  val context = LocalContext.current
  var hasChosenLang by remember { mutableStateOf(LanguagePrefs.hasChosenLanguage(context)) }
  var selectedLanguage by remember { mutableStateOf(LanguagePrefs.getLanguage(context)) }
  var currentUser by remember { mutableStateOf<FirebaseUser?>(Firebase.auth.currentUser) }

  DisposableEffect(Unit) {
    val listener = FirebaseAuth.AuthStateListener { auth ->
      currentUser = auth.currentUser
    }
    Firebase.auth.addAuthStateListener(listener)
    onDispose {
      Firebase.auth.removeAuthStateListener(listener)
    }
  }

  val onChangeLanguage: (AppLanguage) -> Unit = { lang ->
    LanguagePrefs.setLanguage(context, lang)
    selectedLanguage = lang
    hasChosenLang = true
  }

  val strings = remember(selectedLanguage) { ProgyStrings(selectedLanguage) }

  val openLanguageSplash: () -> Unit = {
    hasChosenLang = false
  }

  var emailVerifiedTick by remember { mutableIntStateOf(0) }
  var rootRemoteUpdate by remember { mutableStateOf<AppUpdateInfo?>(null) }
  var rootUpdateDismissed by remember { mutableStateOf(false) }

  LaunchedEffect(Unit) {
    val fetched = UpdateChecker.fetchRemoteUpdate()
    if (fetched != null && fetched.versionCode > BuildConfig.VERSION_CODE) {
      rootRemoteUpdate = fetched
    }
  }

  if (currentUser == null && rootRemoteUpdate != null && (!rootUpdateDismissed || rootRemoteUpdate?.mandatory == true)) {
    rootRemoteUpdate?.let { upd ->
      AppUpdateDialog(
        update = upd,
        onDownload = { UpdateChecker.openDownloadUrl(context, upd.downloadUrl) },
        onDismiss = { rootUpdateDismissed = true },
      )
    }
  }

  CompositionLocalProvider(
    LocalAppLanguage provides selectedLanguage,
    LocalProgyStrings provides strings,
    LocalLanguageSwitcher provides onChangeLanguage,
    LocalOpenLanguageSplash provides openLanguageSplash,
  ) {
    if (!hasChosenLang) {
      LanguageSplashScreen(onSelectLanguage = onChangeLanguage)
    } else {
      val user = currentUser
      if (user == null) {
        AuthScreen(onSwitchLanguage = {
          onChangeLanguage(if (selectedLanguage == AppLanguage.EN) AppLanguage.OR else AppLanguage.EN)
        })
      } else {
        val isPasswordUnverified = remember(user.uid, user.isEmailVerified, emailVerifiedTick) {
          user.providerData.any { it.providerId == "password" } && !user.isEmailVerified
        }
        if (isPasswordUnverified) {
          val signOutScope = rememberCoroutineScope()
          EmailVerificationGateScreen(
            email = user.email.orEmpty(),
            onVerified = { emailVerifiedTick++ },
            onSignOut = {
              signOutScope.launch { GoogleAuthHelper.signOut(context) }
            },
          )
        } else {
          key(user.uid) {
            AuthenticatedProgyShell(
              user = user,
              selectedLanguage = selectedLanguage,
              onChangeLanguage = onChangeLanguage,
            )
          }
        }
      }
    }
  }
}

@Composable
fun AppUpdateDialog(
  update: AppUpdateInfo,
  onDownload: () -> Unit,
  onDismiss: () -> Unit,
) {
  AlertDialog(
    onDismissRequest = { if (!update.mandatory) onDismiss() },
    title = {
      Text(
        text = if (update.mandatory) "Required Update — v${update.versionName}" else "Update Available — v${update.versionName}",
        fontWeight = FontWeight.Bold,
      )
    },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
          text = "A newer version of Progy (v${update.versionName}, build ${update.versionCode}) is ready to install.",
          style = MaterialTheme.typography.bodyMedium,
        )
        if (update.releaseNotes.isNotBlank()) {
          Text(
            text = update.releaseNotes,
            style = MaterialTheme.typography.bodySmall,
            color = com.example.ui.theme.Slate600,
          )
        }
        Text(
          text = "Current: v${BuildConfig.VERSION_NAME} (build ${BuildConfig.VERSION_CODE}) • Source: ${update.source}",
          style = MaterialTheme.typography.labelSmall,
          color = com.example.ui.theme.Slate500,
        )
      }
    },
    confirmButton = {
      Button(
        onClick = onDownload,
        modifier = Modifier.heightIn(min = 48.dp).testTag("update_download_button"),
      ) {
        Text("Download Update", fontWeight = FontWeight.Bold)
      }
    },
    dismissButton = if (update.mandatory) {
      null
    } else {
      {
        TextButton(
          onClick = onDismiss,
          modifier = Modifier.heightIn(min = 48.dp).testTag("update_later_button"),
        ) {
          Text("Later")
        }
      }
    },
  )
}

@Composable
private fun EmailVerificationGateScreen(
  email: String,
  onVerified: () -> Unit,
  onSignOut: () -> Unit,
) {
  val scope = rememberCoroutineScope()
  var busy by remember { mutableStateOf(false) }
  var statusMsg by remember { mutableStateOf<String?>(null) }
  var isError by remember { mutableStateOf(false) }

  Box(
    modifier = Modifier.fillMaxSize().padding(24.dp),
    contentAlignment = Alignment.Center,
  ) {
    Surface(
      shape = androidx.compose.foundation.shape.RoundedCornerShape(22.dp),
      color = com.example.ui.theme.PureWhite,
      border = androidx.compose.foundation.BorderStroke(1.dp, com.example.ui.theme.Slate200),
      modifier = Modifier.fillMaxWidth().widthIn(max = 460.dp),
    ) {
      Column(
        modifier = Modifier.padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        com.example.ui.components.ProgyAnimatedEmblem(size = 84.dp, logoSize = 48.dp)
        Text("Verify Your Email", style = MaterialTheme.typography.headlineSmall, color = com.example.ui.theme.Slate900)
        Text(
          "We sent a verification link to $email. Please open your inbox and tap the link, then click below to continue.",
          style = MaterialTheme.typography.bodyMedium,
          color = com.example.ui.theme.Slate600,
        )
        Button(
          onClick = {
            busy = true
            statusMsg = null
            Firebase.auth.currentUser?.reload()
              ?.addOnSuccessListener {
                busy = false
                if (Firebase.auth.currentUser?.isEmailVerified == true) {
                  onVerified()
                } else {
                  isError = true
                  statusMsg = "Email not verified yet. Please click the link in your inbox and retry."
                }
              }
              ?.addOnFailureListener { e ->
                busy = false
                isError = true
                statusMsg = e.localizedMessage ?: "Unable to refresh status."
              }
          },
          enabled = !busy,
          modifier = Modifier.fillMaxWidth().height(48.dp),
        ) {
          Text(if (busy) "Checking…" else "I've Verified — Check Now")
        }
        OutlinedButton(
          onClick = {
            busy = true
            statusMsg = null
            scope.launch {
              Firebase.auth.currentUser?.sendEmailVerification()
                ?.addOnSuccessListener {
                  busy = false
                  isError = false
                  statusMsg = "Verification email resent to $email!"
                }
                ?.addOnFailureListener { e ->
                  busy = false
                  isError = true
                  statusMsg = e.localizedMessage ?: "Please wait a moment before resending."
                }
            }
          },
          enabled = !busy,
          modifier = Modifier.fillMaxWidth(),
        ) { Text("Resend Verification Email") }
        TextButton(onClick = onSignOut) { Text("Sign Out / Switch Account") }
        if (statusMsg != null) {
          Text(
            statusMsg.orEmpty(),
            style = MaterialTheme.typography.bodySmall,
            color = if (isError) com.example.ui.theme.Crimson600 else com.example.ui.theme.Emerald600,
          )
        }
      }
    }
  }
}

@Composable
private fun AuthenticatedProgyShell(
  user: FirebaseUser,
  selectedLanguage: AppLanguage,
  onChangeLanguage: (AppLanguage) -> Unit,
) {
  val context = LocalContext.current
  val scope = rememberCoroutineScope()
  val appContext = context.applicationContext

  val vm: ProgyViewModel = viewModel(
    key = user.uid,
    factory = object : ViewModelProvider.Factory {
      @Suppress("UNCHECKED_CAST")
      override fun <T : ViewModel> create(modelClass: Class<T>): T {
        val repo = ProgyRepository(appContext)
        return ProgyViewModel(user.uid, user.email.orEmpty(), repo) as T
      }
    },
  )

  val profileState by vm.userProfile.collectAsStateWithLifecycle()
  val staffOffer by vm.myStaffOffer.collectAsStateWithLifecycle()
  val appConfig by vm.appConfig.collectAsStateWithLifecycle()
  val busy by vm.busy.collectAsStateWithLifecycle()
  val snackbarHostState = remember { SnackbarHostState() }
  var remoteUpdate by remember { mutableStateOf<AppUpdateInfo?>(null) }
  var updateDismissed by remember { mutableStateOf(false) }

  LaunchedEffect(Unit) {
    remoteUpdate = UpdateChecker.fetchRemoteUpdate()
  }

  val pendingUpdate = remember(remoteUpdate, appConfig) {
    UpdateChecker.resolveBestUpdate(BuildConfig.VERSION_CODE, remoteUpdate, appConfig)
  }

  val toggleLanguage: () -> Unit = {
    val next = if (selectedLanguage == AppLanguage.EN) AppLanguage.OR else AppLanguage.EN
    onChangeLanguage(next)
    vm.updateSelectedLanguage(next.code)
  }

  LaunchedEffect(vm) {
    vm.message.collect { msg ->
      snackbarHostState.showSnackbar(msg, duration = SnackbarDuration.Short)
    }
  }

  // Sync persisted Firestore language if available once profile loads
  LaunchedEffect(profileState) {
    val p = (profileState as? UiState.Success)?.data ?: return@LaunchedEffect
    if (!p.selectedLanguage.isNullOrBlank()) {
      val remoteLang = AppLanguage.fromCode(p.selectedLanguage)
      if (remoteLang != selectedLanguage && !LanguagePrefs.hasChosenLanguage(context)) {
        onChangeLanguage(remoteLang)
      }
    }
  }

  val onSignOut: () -> Unit = {
    scope.launch {
      GoogleAuthHelper.signOut(context)
    }
  }

  val selectLanguageAndSync: (AppLanguage) -> Unit = { lang ->
    onChangeLanguage(lang)
    vm.updateSelectedLanguage(lang.code)
  }
  var showSettings by remember { mutableStateOf(false) }

  if (pendingUpdate != null && (!updateDismissed || pendingUpdate.mandatory)) {
    AppUpdateDialog(
      update = pendingUpdate,
      onDownload = {
        val opened = UpdateChecker.openDownloadUrl(context, pendingUpdate.downloadUrl)
        if (!opened) {
          vm.toast("Could not open download link. Visit progy-pwa-web-pwa.vercel.app")
        }
      },
      onDismiss = { updateDismissed = true },
    )
  }

  CompositionLocalProvider(
    LocalLanguageSwitcher provides selectLanguageAndSync,
    LocalOpenSettings provides { showSettings = true },
    com.example.ui.components.LocalBrandName provides appConfig.appBrandName.ifBlank { "Progy" },
    com.example.ui.components.LocalBrandLogoBase64 provides appConfig.appLogoBase64,
    com.example.ui.components.LocalBrandLogoUrl provides appConfig.appLogoUrl,
  ) {
    Box(modifier = Modifier.fillMaxSize()) {
      when (val state = profileState) {
        is UiState.Loading -> {
          Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
              com.example.ui.components.ProgyAnimatedEmblem(size = 96.dp, logoSize = 54.dp)
              Text(
                LocalProgyStrings.current.splashTagline,
                style = MaterialTheme.typography.bodySmall,
                color = com.example.ui.theme.Slate600,
              )
            }
          }
        }

        is UiState.Error -> {
          Box(modifier = Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
              Text("Unable to load account", style = MaterialTheme.typography.titleLarge)
              Text(state.message, style = MaterialTheme.typography.bodyMedium)
              Button(onClick = onSignOut) { Text("Sign out & Retry") }
            }
          }
        }

        is UiState.Success -> {
          val profile = state.data
          if (profile == null) {
            RoleOnboardingScreen(
              email = user.email.orEmpty(),
              initialDisplayName = user.displayName.orEmpty(),
              staffOffer = staffOffer,
              busy = busy,
              onSwitchLanguage = toggleLanguage,
              onRegister = { name, phone, role, rank, kitchenId ->
                vm.registerProfile(name, phone, role, rank, kitchenId)
              },
              onSignOut = onSignOut,
            )
          } else if (showSettings) {
            SettingsBoardScreen(
              vm = vm,
              profile = profile,
              onClose = { showSettings = false },
              onSignOut = onSignOut,
            )
          } else if (profile.kicked && !profile.isPermanentOwner) {
            Box(
              modifier = Modifier.fillMaxSize().padding(24.dp),
              contentAlignment = Alignment.Center,
            ) {
              Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
              ) {
                Text("Access Removed", style = MaterialTheme.typography.headlineSmall, color = com.example.ui.theme.Crimson600)
                Text(
                  "Your kitchen team access has been suspended by an administrator. Contact the company owner if you believe this is a mistake.",
                  style = MaterialTheme.typography.bodyMedium,
                  color = com.example.ui.theme.Slate600,
                )
                Button(onClick = onSignOut) { Text("Sign Out") }
              }
            }
          } else {
            // Strict role isolation — Customers NEVER see Owner, Kitchen, or Delivery consoles!
            when {
              profile.email.trim().lowercase() == OWNER_EMAIL && profile.parsedRole == UserRole.OWNER ->
                OwnerDashboard(vm = vm, profile = profile, onToggleLanguage = toggleLanguage, onSignOut = onSignOut)
              profile.parsedRole == UserRole.KITCHEN ->
                KitchenDashboard(vm = vm, profile = profile, onToggleLanguage = toggleLanguage, onSignOut = onSignOut)
              profile.parsedRole == UserRole.DELIVERY ->
                DeliveryDashboard(vm = vm, profile = profile, onToggleLanguage = toggleLanguage, onSignOut = onSignOut)
              else ->
                CustomerDashboard(vm = vm, profile = profile, onToggleLanguage = toggleLanguage, onSignOut = onSignOut)
            }
          }
        }
      }

      SnackbarHost(
        hostState = snackbarHostState,
        modifier = Modifier.align(Alignment.BottomCenter).navigationBarsPadding().padding(bottom = 72.dp),
      )
    }
  }
}
