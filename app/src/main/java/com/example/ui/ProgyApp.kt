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

  val user = currentUser
  if (user == null) {
    AuthScreen()
  } else {
    key(user.uid) {
      AuthenticatedProgyShell(user = user)
    }
  }
}

@Composable
private fun AuthenticatedProgyShell(user: FirebaseUser) {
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

  LaunchedEffect(vm) {
    vm.message.collect { msg ->
      snackbarHostState.showSnackbar(msg, duration = SnackbarDuration.Short)
    }
  }

  val onSignOut: () -> Unit = {
    scope.launch {
      GoogleAuthHelper.signOut(context)
    }
  }

  Box(modifier = Modifier.fillMaxSize()) {
    when (val state = profileState) {
      is UiState.Loading -> {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
          Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
            CircularProgressIndicator(color = Saffron600)
            Text("Loading your Progy workspace…", style = MaterialTheme.typography.bodyMedium)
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
            onRegister = { name, phone, role, rank, kitchenId ->
              vm.registerProfile(name, phone, role, rank, kitchenId)
            },
            onSignOut = onSignOut,
          )
        } else {
          // Strict role isolation — Customers NEVER see Owner, Kitchen, or Delivery consoles!
          when {
            profile.email.trim().lowercase() == OWNER_EMAIL && profile.parsedRole == UserRole.OWNER ->
              OwnerDashboard(vm = vm, profile = profile, onSignOut = onSignOut)
            profile.parsedRole == UserRole.KITCHEN ->
              KitchenDashboard(vm = vm, profile = profile, onSignOut = onSignOut)
            profile.parsedRole == UserRole.DELIVERY ->
              DeliveryDashboard(vm = vm, profile = profile, onSignOut = onSignOut)
            else ->
              CustomerDashboard(vm = vm, profile = profile, onSignOut = onSignOut)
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
