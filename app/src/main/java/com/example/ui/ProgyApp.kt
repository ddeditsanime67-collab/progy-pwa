package com.example.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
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

  CompositionLocalProvider(
    LocalAppLanguage provides selectedLanguage,
    LocalProgyStrings provides strings,
    LocalLanguageSwitcher provides onChangeLanguage,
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
  val busy by vm.busy.collectAsStateWithLifecycle()
  val snackbarHostState = remember { SnackbarHostState() }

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

  CompositionLocalProvider(
    LocalLanguageSwitcher provides selectLanguageAndSync,
    LocalOpenSettings provides { showSettings = true },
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
