package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.*
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.viewmodel.ProgyViewModel
import kotlinx.coroutines.launch

@Composable
fun KitchenHubContent(
  vm: ProgyViewModel,
  profile: UserProfile,
  myKitchen: KitchenDoc?,
  modifier: Modifier = Modifier,
) {
  val posts by vm.kitchenPosts.collectAsStateWithLifecycle()
  val allUsers by vm.allUsers.collectAsStateWithLifecycle()
  val jobApps by vm.jobApplications.collectAsStateWithLifecycle()
  val kitchensState by vm.kitchens.collectAsStateWithLifecycle()
  val kitchens = (kitchensState as? UiState.Success)?.data.orEmpty()
  val busy by vm.busy.collectAsStateWithLifecycle()

  val kitchenMembers = remember(allUsers) {
    allUsers
      .filter { it.parsedRole == UserRole.KITCHEN || it.parsedRole == UserRole.OWNER || it.isPermanentOwner }
      .sortedWith(compareByDescending<UserProfile> { it.isPermanentOwner }.thenByDescending { it.isPromotedAdmin }.thenByDescending { it.rankScore })
  }
  val pendingJobsCount = remember(jobApps) { jobApps.count { it.status == "PENDING" } }

  var showPostDialog by remember { mutableStateOf(false) }
  var hubTab by remember { mutableIntStateOf(0) } // 0 = Posts, 1 = Team Ranks, 2 = Job Apps (Admins Only)
  var governanceTarget by remember { mutableStateOf<UserProfile?>(null) }
  var kickConfirmTarget by remember { mutableStateOf<UserProfile?>(null) }

  Column(modifier = modifier.fillMaxSize()) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .horizontalScroll(rememberScrollState())
        .padding(horizontal = 16.dp, vertical = 10.dp),
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      FilterChip(
        selected = hubTab == 0,
        onClick = { hubTab = 0 },
        label = { Text("Schemes & Ideas (${posts.size})") },
        leadingIcon = { Icon(Icons.Filled.Campaign, contentDescription = null, modifier = Modifier.size(16.dp)) },
        modifier = Modifier.testTag("hub_tab_posts"),
      )
      FilterChip(
        selected = hubTab == 1,
        onClick = { hubTab = 1 },
        label = { Text("Team Ranks (${kitchenMembers.size})") },
        leadingIcon = { Icon(Icons.Filled.Groups, contentDescription = null, modifier = Modifier.size(16.dp)) },
        modifier = Modifier.testTag("hub_tab_team"),
      )
      if (profile.isAdminOrOwner) {
        FilterChip(
          selected = hubTab == 2,
          onClick = { hubTab = 2 },
          label = { Text("Job Apps (${if (pendingJobsCount > 0) "$pendingJobsCount new" else "${jobApps.size}"})") },
          leadingIcon = { Icon(Icons.Filled.WorkOutline, contentDescription = null, modifier = Modifier.size(16.dp)) },
          modifier = Modifier.testTag("hub_tab_jobs"),
        )
      }
    }

    if (hubTab == 2 && profile.isAdminOrOwner) {
      AdminJobApplicationsTab(
        vm = vm,
        profile = profile,
        modifier = Modifier.fillMaxSize(),
      )
    } else if (hubTab == 0) {
      LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        item {
          Surface(
            shape = RoundedCornerShape(18.dp),
            color = Saffron50,
            border = BorderStroke(1.dp, Saffron600.copy(alpha = 0.25f)),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Row(
              modifier = Modifier.padding(14.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween,
            ) {
              Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text("Kitchen-Only Community Hub", style = MaterialTheme.typography.titleMedium, color = Slate900, fontWeight = FontWeight.Bold)
                Text("Post festive schemes, dishes, promo banners & ideas for kitchens and admins only.", style = MaterialTheme.typography.bodySmall, color = Slate600)
              }
              Spacer(Modifier.width(8.dp))
              Button(
                onClick = { showPostDialog = true },
                modifier = Modifier.testTag("kitchen_hub_new_post_btn"),
              ) {
                Icon(Icons.Filled.AddPhotoAlternate, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text("Post")
              }
            }
          }
        }

        if (posts.isEmpty()) {
          item {
            SampleBannerCard(
              imageRes = R.drawable.img_hero_banner_1797942843174,
              badge = "SAMPLE SCHEME",
              title = "Raja & Festive Combo Week",
              body = "Bundle Pitha, Kanika & Dalma in sealed festive banana-leaf boxes. Tap 'Post' above to upload your own kitchen banner!",
            )
          }
          item {
            SampleBannerCard(
              imageRes = R.drawable.img_royal_biryani_1797942844291,
              badge = "SAMPLE IDEA",
              title = "Weekend Family Handi Pack",
              body = "Offer a 4-serving thermal-sealed biryani handi with raita & salan for faster kitchen throughput and higher tickets.",
            )
          }
        } else {
          items(posts, key = { it.id }) { post ->
            Surface(
              shape = RoundedCornerShape(18.dp),
              color = PureWhite,
              border = BorderStroke(1.dp, if (post.status == "FEATURED") Saffron600 else Slate200),
              modifier = Modifier.fillMaxWidth(),
            ) {
              Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                if (!post.bannerBase64.isNullOrBlank()) {
                  Base64ProofImage(
                    base64 = post.bannerBase64,
                    contentDescription = post.title,
                    modifier = Modifier.fillMaxWidth().height(170.dp).clip(RoundedCornerShape(12.dp)),
                  )
                }
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    StatusPill(
                      text = post.category.replace("_", " "),
                      containerColor = if (post.status == "FEATURED") Saffron50 else Emerald50,
                      contentColor = if (post.status == "FEATURED") Saffron700 else Emerald600,
                    )
                    if (post.status == "FEATURED") {
                      StatusPill("FEATURED", Saffron600, PureWhite)
                    }
                  }
                  Text("${post.likesCount} ❤", style = MaterialTheme.typography.labelMedium, color = Slate600)
                }
                Text(post.title, style = MaterialTheme.typography.titleMedium, color = Slate900, fontWeight = FontWeight.Bold)
                Text(post.body, style = MaterialTheme.typography.bodyMedium, color = Slate700)
                Text(
                  "By ${post.authorName} • ${post.authorRank}${post.kitchenName?.let { " • $it" }.orEmpty()}",
                  style = MaterialTheme.typography.labelSmall,
                  color = Slate500,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                  OutlinedButton(
                    onClick = { vm.likeKitchenPost(post.id, post.likesCount) },
                    modifier = Modifier.testTag("like_post_${post.id}"),
                  ) {
                    Icon(Icons.Filled.ThumbUp, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Support")
                  }
                  if (profile.isAdminOrOwner) {
                    OutlinedButton(
                      onClick = {
                        vm.updateKitchenPostStatus(
                          post.id,
                          if (post.status == "FEATURED") "PUBLISHED" else "FEATURED",
                        )
                      },
                    ) {
                      Text(if (post.status == "FEATURED") "Unfeature" else "Feature")
                    }
                  }
                  if (profile.isAdminOrOwner || post.authorUid == profile.userId) {
                    IconButton(onClick = { vm.deleteKitchenPost(post.id) }) {
                      Icon(Icons.Filled.DeleteOutline, contentDescription = "Delete post", tint = Crimson600)
                    }
                  }
                }
              }
            }
          }
        }
      }
    } else {
      LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        item {
          SectionHeader(
            title = "Kitchen Team Rankings & Access",
            subtitle = if (profile.isPermanentOwner) {
              "You are Permanent Owner — promote branch managers to Admin, rank workers, or remove anyone."
            } else if (profile.isPromotedAdmin) {
              "Admin access — rank workers and manage kitchen participation."
            } else {
              "View kitchen team ranks and leaders."
            },
          )
        }
        items(kitchenMembers, key = { it.userId }) { member ->
          val kitchenLabel = kitchens.firstOrNull { it.id == member.kitchenId }?.name
          val levelLabel = when {
            member.isPermanentOwner -> "PERMANENT OWNER"
            member.adminLevel.equals("ADMIN", ignoreCase = true) -> "ADMIN"
            member.adminLevel.equals("MANAGER", ignoreCase = true) -> "BRANCH MANAGER"
            else -> "WORKER"
          }
          val canManage = !member.isPermanentOwner && (
            profile.isPermanentOwner || (profile.isPromotedAdmin && !member.isPromotedAdmin)
          )
          Surface(
            shape = RoundedCornerShape(16.dp),
            color = PureWhite,
            border = BorderStroke(1.dp, if (member.kicked) Crimson100 else Slate200),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Column(modifier = Modifier.weight(1f)) {
                  Text(member.displayName, style = MaterialTheme.typography.titleMedium, color = Slate900, fontWeight = FontWeight.Bold)
                  Text(
                    "${member.rank ?: "Kitchen Member"}${kitchenLabel?.let { " • $it" }.orEmpty()}",
                    style = MaterialTheme.typography.bodySmall,
                    color = Slate600,
                  )
                }
                StatusPill(
                  text = if (member.kicked) "REMOVED" else levelLabel,
                  containerColor = when {
                    member.kicked -> Crimson50
                    member.isPermanentOwner -> Saffron600
                    member.isPromotedAdmin -> Emerald100
                    else -> SkyInfoContainer
                  },
                  contentColor = when {
                    member.kicked -> Crimson600
                    member.isPermanentOwner -> PureWhite
                    member.isPromotedAdmin -> Emerald600
                    else -> SkyInfo
                  },
                )
              }
              Text(
                "Rank: ${"★".repeat(member.rankScore.toInt().coerceIn(1, 5))}${"☆".repeat((5 - member.rankScore.toInt()).coerceIn(0, 4))} (${member.rankScore}/5)",
                style = MaterialTheme.typography.labelMedium,
                color = Saffron700,
              )
              if (canManage) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                  OutlinedButton(
                    onClick = { governanceTarget = member },
                    modifier = Modifier.weight(1f).testTag("rank_btn_${member.userId}"),
                  ) {
                    Icon(Icons.Filled.Star, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Rank / Promote")
                  }
                  OutlinedButton(
                    onClick = {
                      if (member.kicked) {
                        vm.updateKitchenMemberGovernance(
                          targetUser = member,
                          actor = profile,
                          newRank = member.rank ?: "Kitchen Worker",
                          newAdminLevel = member.adminLevel,
                          newRankScore = member.rankScore,
                          kicked = false,
                        )
                      } else {
                        kickConfirmTarget = member
                      }
                    },
                    colors = ButtonDefaults.outlinedButtonColors(
                      contentColor = if (member.kicked) Emerald600 else Crimson600,
                    ),
                    modifier = Modifier.testTag("kick_btn_${member.userId}"),
                  ) {
                    Text(if (member.kicked) "Restore" else "Kick Out")
                  }
                }
              }
            }
          }
        }
      }
    }
  }

  if (showPostDialog) {
    CreateKitchenPostDialog(
      busy = busy,
      onDismiss = { showPostDialog = false },
      onSubmit = { title, body, category, bannerBase64 ->
        vm.createKitchenPost(profile, myKitchen, title, body, category, bannerBase64) {
          showPostDialog = false
        }
      },
    )
  }

  val target = governanceTarget
  if (target != null) {
    KitchenMemberGovernanceDialog(
      target = target,
      actor = profile,
      kitchens = kitchens,
      busy = busy,
      onDismiss = { governanceTarget = null },
      onSave = { rank, adminLevel, rankScore, kitchenId ->
        vm.updateKitchenMemberGovernance(target, profile, rank, adminLevel, rankScore, target.kicked, kitchenId)
        governanceTarget = null
      },
    )
  }

  val kickTarget = kickConfirmTarget
  if (kickTarget != null) {
    AlertDialog(
      onDismissRequest = { kickConfirmTarget = null },
      title = { Text("Remove ${kickTarget.displayName}?") },
      text = { Text("This immediately blocks them from the Kitchen Hub and revokes their active kitchen access until restored.") },
      confirmButton = {
        Button(
          onClick = {
            vm.updateKitchenMemberGovernance(
              targetUser = kickTarget,
              actor = profile,
              newRank = kickTarget.rank ?: "Kitchen Worker",
              newAdminLevel = "WORKER",
              newRankScore = kickTarget.rankScore,
              kicked = true,
            )
            kickConfirmTarget = null
          },
          colors = ButtonDefaults.buttonColors(containerColor = Crimson600),
        ) { Text("Kick Out") }
      },
      dismissButton = {
        TextButton(onClick = { kickConfirmTarget = null }) { Text("Cancel") }
      },
    )
  }
}

@Composable
private fun SampleBannerCard(
  imageRes: Int,
  badge: String,
  title: String,
  body: String,
) {
  Surface(
    shape = RoundedCornerShape(18.dp),
    color = PureWhite,
    border = BorderStroke(1.dp, Slate200),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Column {
      Image(
        painter = painterResource(id = imageRes),
        contentDescription = title,
        contentScale = ContentScale.Crop,
        modifier = Modifier.fillMaxWidth().height(160.dp),
      )
      Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        StatusPill(badge, Saffron50, Saffron700)
        Text(title, style = MaterialTheme.typography.titleMedium, color = Slate900, fontWeight = FontWeight.Bold)
        Text(body, style = MaterialTheme.typography.bodySmall, color = Slate600)
      }
    }
  }
}

@Composable
private fun CreateKitchenPostDialog(
  busy: Boolean,
  onDismiss: () -> Unit,
  onSubmit: (title: String, body: String, category: String, bannerBase64: String?) -> Unit,
) {
  val context = LocalContext.current
  val scope = rememberCoroutineScope()
  var title by remember { mutableStateOf("") }
  var body by remember { mutableStateOf("") }
  var category by remember { mutableStateOf("FESTIVE_SCHEME") }
  var bannerBase64 by remember { mutableStateOf<String?>(null) }

  val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
    if (uri != null) {
      scope.launch {
        bannerBase64 = compressProofPhotoToBase64(context, uri)
      }
    }
  }

  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text("Post Festive Scheme / Idea") },
    text = {
      Column(
        modifier = Modifier.verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Row(
          modifier = Modifier.horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          ProgyContracts.kitchenPostCategories.forEach { (code, label) ->
            FilterChip(
              selected = category == code,
              onClick = { category = code },
              label = { Text(label) },
            )
          }
        }
        OutlinedTextField(
          value = title,
          onValueChange = { title = it },
          label = { Text("Scheme / Idea Title *") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth().testTag("hub_post_title_input"),
        )
        OutlinedTextField(
          value = body,
          onValueChange = { body = it },
          label = { Text("Details & Plan *") },
          minLines = 3,
          modifier = Modifier.fillMaxWidth().testTag("hub_post_body_input"),
        )
        OutlinedButton(
          onClick = { picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
          modifier = Modifier.fillMaxWidth(),
        ) {
          Icon(Icons.Filled.AddPhotoAlternate, contentDescription = null)
          Spacer(Modifier.width(6.dp))
          Text(if (bannerBase64 != null) "Change Banner Photo" else "Attach Photo / Banner (Optional)")
        }
        if (bannerBase64 != null) {
          Base64ProofImage(
            base64 = bannerBase64!!,
            contentDescription = "Banner preview",
            modifier = Modifier.fillMaxWidth().height(120.dp).clip(RoundedCornerShape(10.dp)),
          )
        }
      }
    },
    confirmButton = {
      Button(
        onClick = { onSubmit(title, body, category, bannerBase64) },
        enabled = !busy && title.trim().length >= 2 && body.trim().length >= 2,
        modifier = Modifier.testTag("hub_post_submit_btn"),
      ) {
        Text(if (busy) "Posting…" else "Publish")
      }
    },
    dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
  )
}

@Composable
private fun KitchenMemberGovernanceDialog(
  target: UserProfile,
  actor: UserProfile,
  kitchens: List<KitchenDoc>,
  busy: Boolean,
  onDismiss: () -> Unit,
  onSave: (rank: String, adminLevel: String, rankScore: Long, kitchenId: String?) -> Unit,
) {
  var rank by remember { mutableStateOf(target.rank ?: "Kitchen Worker") }
  var adminLevel by remember { mutableStateOf(if (target.adminLevel == "NONE") "WORKER" else target.adminLevel) }
  var rankScore by remember { mutableLongStateOf(target.rankScore.coerceIn(1L, 5L)) }
  var kitchenId by remember { mutableStateOf(target.kitchenId) }
  val levels = if (actor.isPermanentOwner) listOf("ADMIN", "MANAGER", "WORKER") else listOf("MANAGER", "WORKER")

  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text("Rank & Promote ${target.displayName}") },
    text = {
      Column(
        modifier = Modifier.verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Text("Access Level", style = MaterialTheme.typography.labelLarge, color = Slate700)
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          levels.forEach { lvl ->
            FilterChip(
              selected = adminLevel == lvl,
              onClick = { adminLevel = lvl },
              label = { Text(if (lvl == "ADMIN") "Admin" else if (lvl == "MANAGER") "Manager" else "Worker") },
            )
          }
        }
        Text("Performance Rank ($rankScore / 5)", style = MaterialTheme.typography.labelLarge, color = Slate700)
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
          (1L..5L).forEach { score ->
            IconButton(onClick = { rankScore = score }) {
              Icon(
                Icons.Filled.Star,
                contentDescription = "Rank $score",
                tint = if (score <= rankScore) Saffron600 else Slate300,
              )
            }
          }
        }
        OutlinedTextField(
          value = rank,
          onValueChange = { rank = it },
          label = { Text("Title / Badge") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth(),
        )
        if (kitchens.isNotEmpty()) {
          Text("Assigned Kitchen", style = MaterialTheme.typography.labelLarge, color = Slate700)
          Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            kitchens.forEach { k ->
              FilterChip(
                selected = kitchenId == k.id,
                onClick = { kitchenId = k.id },
                label = { Text(k.name) },
              )
            }
          }
        }
      }
    },
    confirmButton = {
      Button(
        onClick = { onSave(rank, adminLevel, rankScore, kitchenId) },
        enabled = !busy,
      ) { Text("Save") }
    },
    dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
  )
}
