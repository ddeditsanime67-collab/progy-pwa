package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.*
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.viewmodel.ProgyViewModel
import kotlinx.coroutines.launch

@Composable
fun JobApplicationDialog(
  profile: UserProfile,
  defaultRole: String = "KITCHEN",
  busy: Boolean,
  onDismiss: () -> Unit,
  onSubmit: (
    applicantName: String,
    phone: String,
    applyingRole: String,
    fssaiCode: String,
    fssaiPhotoBase64: String,
    contractPhotoBase64: String,
    agreed50PercentCashback: Boolean,
    notes: String,
  ) -> Unit,
) {
  val context = LocalContext.current
  val scope = rememberCoroutineScope()

  var applicantName by remember { mutableStateOf(profile.displayName) }
  var phoneInput by remember { mutableStateOf(PhoneFormatUtil.formatIndianPhone(profile.phone)) }
  var applyingRole by remember { mutableStateOf(if (defaultRole.equals("DELIVERY", true)) "DELIVERY" else "KITCHEN") }
  var fssaiCode by remember { mutableStateOf("") }
  var notes by remember { mutableStateOf("") }
  var fssaiPhotoBase64 by remember { mutableStateOf<String?>(null) }
  var contractPhotoBase64 by remember { mutableStateOf<String?>(null) }
  var compressingFssai by remember { mutableStateOf(false) }
  var compressingContract by remember { mutableStateOf(false) }
  var agreed50Percent by remember { mutableStateOf(false) }

  val fssaiPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
    if (uri != null) {
      scope.launch {
        compressingFssai = true
        fssaiPhotoBase64 = compressProofPhotoToBase64(context, uri)
        compressingFssai = false
      }
    }
  }

  val contractPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
    if (uri != null) {
      scope.launch {
        compressingContract = true
        contractPhotoBase64 = compressProofPhotoToBase64(context, uri)
        compressingContract = false
      }
    }
  }

  val phoneValid = PhoneFormatUtil.isValidPhone(phoneInput)
  val canSubmit = !busy
    && !compressingFssai
    && !compressingContract
    && applicantName.trim().length >= 2
    && phoneValid
    && !fssaiPhotoBase64.isNullOrBlank()
    && !contractPhotoBase64.isNullOrBlank()
    && agreed50Percent

  AlertDialog(
    onDismissRequest = onDismiss,
    title = {
      Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Icon(Icons.Filled.WorkOutline, contentDescription = null, tint = Saffron600)
        Text("Job Application & Documents", fontWeight = FontWeight.Bold)
      }
    },
    text = {
      Column(
        modifier = Modifier.verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Text(
          "Submitted directly to Admins only. If approved, an Admin will call you on your formatted phone number.",
          style = MaterialTheme.typography.bodySmall,
          color = Slate600,
        )

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          FilterChip(
            selected = applyingRole == "KITCHEN",
            onClick = { applyingRole = "KITCHEN" },
            label = { Text("Cloud Kitchen") },
            modifier = Modifier.testTag("job_role_kitchen_chip"),
          )
          FilterChip(
            selected = applyingRole == "DELIVERY",
            onClick = { applyingRole = "DELIVERY" },
            label = { Text("Delivery Partner") },
            modifier = Modifier.testTag("job_role_delivery_chip"),
          )
        }

        OutlinedTextField(
          value = applicantName,
          onValueChange = { applicantName = it },
          label = { Text("Full Name *") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth().testTag("job_name_input"),
        )

        OutlinedTextField(
          value = phoneInput,
          onValueChange = { raw ->
            val digits = PhoneFormatUtil.digitsOnly(raw)
            phoneInput = if (digits.length <= 12) PhoneFormatUtil.formatIndianPhone(digits) else phoneInput
          },
          label = { Text("Phone Number (+91 XXXXX XXXXX) *") },
          placeholder = { Text("+91 98765 43210") },
          leadingIcon = { Icon(Icons.Filled.Phone, contentDescription = null) },
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
          supportingText = {
            Text(
              if (phoneInput.isBlank() || phoneValid) "We will call this number if your application is approved."
              else "Enter a valid 10-digit mobile number starting with 6–9.",
              color = if (phoneInput.isBlank() || phoneValid) Slate500 else Crimson600,
            )
          },
          isError = phoneInput.isNotBlank() && !phoneValid,
          singleLine = true,
          modifier = Modifier.fillMaxWidth().testTag("job_phone_input"),
        )

        OutlinedTextField(
          value = fssaiCode,
          onValueChange = { fssaiCode = it },
          label = { Text("FSSAI License / Code ID (Optional)") },
          placeholder = { Text("e.g., 12026001001234") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth().testTag("job_fssai_code_input"),
        )

        // Upload FSSAI Code Photo
        Surface(
          shape = RoundedCornerShape(12.dp),
          color = if (!fssaiPhotoBase64.isNullOrBlank()) Emerald50 else Slate100,
          border = BorderStroke(1.dp, if (!fssaiPhotoBase64.isNullOrBlank()) Emerald600 else Slate200),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(
              onClick = { fssaiPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
              modifier = Modifier.fillMaxWidth().testTag("job_upload_fssai_btn"),
            ) {
              Icon(Icons.Filled.UploadFile, contentDescription = null, modifier = Modifier.size(18.dp))
              Spacer(Modifier.width(6.dp))
              Text(
                when {
                  compressingFssai -> "Optimizing FSSAI photo…"
                  !fssaiPhotoBase64.isNullOrBlank() -> "✓ Change FSSAI Code Photo"
                  else -> "Upload Photo of FSSAI Code *"
                },
              )
            }
            fssaiPhotoBase64?.takeIf { it.isNotBlank() }?.let { b64 ->
              Base64ProofImage(
                base64 = b64,
                contentDescription = "FSSAI code photo preview",
                modifier = Modifier.fillMaxWidth().height(110.dp).clip(RoundedCornerShape(8.dp)),
              )
            }
          }
        }

        // Upload Contract Paper Photo
        Surface(
          shape = RoundedCornerShape(12.dp),
          color = if (!contractPhotoBase64.isNullOrBlank()) Emerald50 else Slate100,
          border = BorderStroke(1.dp, if (!contractPhotoBase64.isNullOrBlank()) Emerald600 else Slate200),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(
              onClick = { contractPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
              modifier = Modifier.fillMaxWidth().testTag("job_upload_contract_btn"),
            ) {
              Icon(Icons.Filled.Description, contentDescription = null, modifier = Modifier.size(18.dp))
              Spacer(Modifier.width(6.dp))
              Text(
                when {
                  compressingContract -> "Optimizing contract photo…"
                  !contractPhotoBase64.isNullOrBlank() -> "✓ Change Contract Paper Photo"
                  else -> "Upload Photo of Contract Paper *"
                },
              )
            }
            contractPhotoBase64?.takeIf { it.isNotBlank() }?.let { b64 ->
              Base64ProofImage(
                base64 = b64,
                contentDescription = "Signed contract paper preview",
                modifier = Modifier.fillMaxWidth().height(110.dp).clip(RoundedCornerShape(8.dp)),
              )
            }
          }
        }

        OutlinedTextField(
          value = notes,
          onValueChange = { notes = it },
          label = { Text("Experience / Area Notes (Optional)") },
          minLines = 2,
          modifier = Modifier.fillMaxWidth(),
        )

        // 50% Cashback & Quality Breach Penalty Agreement
        Surface(
          shape = RoundedCornerShape(12.dp),
          color = Saffron50,
          border = BorderStroke(1.dp, Saffron600.copy(alpha = 0.35f)),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
              "50% Cashback & Quality Breach Penalty Policy",
              style = MaterialTheme.typography.titleSmall,
              color = Saffron700,
              fontWeight = FontWeight.Bold,
            )
            Text(
              "If a verified photo-proof complaint occurs (spilled food, missing items, damaged packaging, spoilage, or excessive oiliness), the customer receives 50% cashback deducted from the kitchen settlement ledger. Thermal bags (Scheduled Lunches) and food-grade foil wrap (On-Demand ≤ 3.5 km) with tamper-evident seals are mandatory.",
              style = MaterialTheme.typography.bodySmall,
              color = Slate800,
            )
            Row(
              verticalAlignment = Alignment.CenterVertically,
              modifier = Modifier.fillMaxWidth().clickable { agreed50Percent = !agreed50Percent },
            ) {
              Checkbox(
                checked = agreed50Percent,
                onCheckedChange = { agreed50Percent = it },
                modifier = Modifier.testTag("job_50pct_checkbox"),
              )
              Text(
                "I agree to the 50% cashback penalty & FSSAI contract terms.",
                style = MaterialTheme.typography.bodySmall,
                color = Slate900,
                fontWeight = FontWeight.SemiBold,
              )
            }
          }
        }
      }
    },
    confirmButton = {
      Button(
        onClick = {
          onSubmit(
            applicantName,
            phoneInput,
            applyingRole,
            fssaiCode,
            fssaiPhotoBase64.orEmpty(),
            contractPhotoBase64.orEmpty(),
            agreed50Percent,
            notes,
          )
        },
        enabled = canSubmit,
        modifier = Modifier.testTag("job_submit_btn"),
      ) {
        Text(if (busy) "Submitting…" else "Submit Application")
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss) { Text("Cancel") }
    },
  )
}

@Composable
fun AdminJobApplicationsTab(
  vm: ProgyViewModel,
  profile: UserProfile,
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current
  val apps by vm.jobApplications.collectAsStateWithLifecycle()
  var zoomedPhoto by remember { mutableStateOf<Pair<String, String>?>(null) }
  var deleteTarget by remember { mutableStateOf<JobApplicationDoc?>(null) }

  LazyColumn(
    modifier = modifier.fillMaxSize(),
    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    item {
      SectionHeader(
        title = "Job Applications (${apps.size})",
        subtitle = "Admins Only • Review FSSAI code photo, signed contract paper, 50% cashback consent & call approved applicants.",
      )
    }

    if (apps.isEmpty()) {
      item {
        EmptyStateCard(
          icon = Icons.Filled.WorkOutline,
          title = "No job applications yet",
          message = "When kitchen or delivery applicants tap Job and upload their FSSAI code photo, contract paper photo, and phone number, they appear here for Admin review.",
        )
      }
    } else {
      items(apps, key = { it.id }) { app ->
        val statusColor = when (app.status) {
          "APPROVED" -> Emerald600
          "REJECTED" -> Crimson600
          else -> Amber600
        }
        val statusBg = when (app.status) {
          "APPROVED" -> Emerald50
          "REJECTED" -> Crimson50
          else -> Amber100
        }
        Surface(
          shape = RoundedCornerShape(18.dp),
          color = PureWhite,
          border = BorderStroke(1.dp, if (app.status == "APPROVED") Emerald600.copy(alpha = 0.5f) else Slate200),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Column(modifier = Modifier.weight(1f)) {
                Text(app.applicantName, style = MaterialTheme.typography.titleMedium, color = Slate900, fontWeight = FontWeight.Bold)
                Text("${app.applyingRole} • ${app.applicantEmail}", style = MaterialTheme.typography.bodySmall, color = Slate600)
              }
              StatusPill(app.status, statusBg, statusColor)
            }

            // Formatted Phone + Call button
            Surface(
              shape = RoundedCornerShape(12.dp),
              color = SkyInfoContainer,
              modifier = Modifier.fillMaxWidth(),
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
              ) {
                Column(modifier = Modifier.weight(1f)) {
                  Text("Applicant Phone", style = MaterialTheme.typography.labelSmall, color = Slate600)
                  Text(app.phone, style = MaterialTheme.typography.titleSmall, color = Slate900, fontWeight = FontWeight.Bold)
                }
                Button(
                  onClick = {
                    val intent = Intent(Intent.ACTION_DIAL, Uri.parse(PhoneFormatUtil.dialUri(app.phone)))
                    runCatching { context.startActivity(intent) }
                  },
                  colors = ButtonDefaults.buttonColors(containerColor = Emerald600),
                  modifier = Modifier.testTag("call_applicant_${app.id}"),
                ) {
                  Icon(Icons.Filled.Call, contentDescription = "Call applicant", modifier = Modifier.size(16.dp))
                  Spacer(Modifier.width(4.dp))
                  Text("Call")
                }
              }
            }

            if (app.fssaiCode.isNotBlank()) {
              Text("FSSAI Code: ${app.fssaiCode}", style = MaterialTheme.typography.bodySmall, color = Slate800, fontWeight = FontWeight.SemiBold)
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
              Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("FSSAI Code Photo", style = MaterialTheme.typography.labelSmall, color = Slate600)
                Base64ProofImage(
                  base64 = app.fssaiPhotoBase64,
                  contentDescription = "FSSAI code photo",
                  modifier = Modifier
                    .fillMaxWidth()
                    .height(110.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .clickable { zoomedPhoto = "FSSAI Code — ${app.applicantName}" to app.fssaiPhotoBase64 },
                )
              }
              Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("Contract Paper Photo", style = MaterialTheme.typography.labelSmall, color = Slate600)
                Base64ProofImage(
                  base64 = app.contractPhotoBase64,
                  contentDescription = "Contract paper photo",
                  modifier = Modifier
                    .fillMaxWidth()
                    .height(110.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .clickable { zoomedPhoto = "Contract Paper — ${app.applicantName}" to app.contractPhotoBase64 },
                )
              }
            }

            StatusPill(
              text = if (app.agreed50PercentCashback) "✓ 50% Cashback / Quality Penalty Agreed" else "50% Penalty Pending",
              containerColor = if (app.agreed50PercentCashback) Emerald50 else Crimson50,
              contentColor = if (app.agreed50PercentCashback) Emerald600 else Crimson600,
              icon = if (app.agreed50PercentCashback) Icons.Filled.Verified else Icons.Filled.Warning,
            )

            if (app.notes.isNotBlank()) {
              Text("Notes: ${app.notes}", style = MaterialTheme.typography.bodySmall, color = Slate700)
            }

            if (app.reviewNote.isNotBlank()) {
              Text("Admin Note (${app.reviewedByName}): ${app.reviewNote}", style = MaterialTheme.typography.labelSmall, color = Slate500)
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
              if (app.status != "APPROVED") {
                Button(
                  onClick = {
                    vm.reviewJobApplication(app.id, "APPROVED", "Documents verified — ready to call ${app.phone}", profile.displayName)
                  },
                  colors = ButtonDefaults.buttonColors(containerColor = Emerald600),
                  modifier = Modifier.weight(1f).testTag("approve_app_${app.id}"),
                ) { Text("Approve") }
              }
              if (app.status != "REJECTED") {
                OutlinedButton(
                  onClick = {
                    vm.reviewJobApplication(app.id, "REJECTED", "Needs clearer FSSAI/contract upload", profile.displayName)
                  },
                  colors = ButtonDefaults.outlinedButtonColors(contentColor = Crimson600),
                  modifier = Modifier.weight(1f).testTag("reject_app_${app.id}"),
                ) { Text("Reject") }
              }
              IconButton(onClick = { deleteTarget = app }) {
                Icon(Icons.Filled.DeleteOutline, contentDescription = "Delete application", tint = Crimson600)
              }
            }
          }
        }
      }
    }
  }

  zoomedPhoto?.let { (label, b64) ->
    AlertDialog(
      onDismissRequest = { zoomedPhoto = null },
      title = { Text(label) },
      text = {
        Base64ProofImage(
          base64 = b64,
          contentDescription = label,
          modifier = Modifier.fillMaxWidth().height(360.dp).clip(RoundedCornerShape(12.dp)),
        )
      },
      confirmButton = { TextButton(onClick = { zoomedPhoto = null }) { Text("Close") } },
    )
  }

  deleteTarget?.let { target ->
    AlertDialog(
      onDismissRequest = { deleteTarget = null },
      title = { Text("Delete application?") },
      text = { Text("Remove ${target.applicantName}'s job application permanently?") },
      confirmButton = {
        Button(
          onClick = {
            vm.deleteJobApplication(target.id)
            deleteTarget = null
          },
          colors = ButtonDefaults.buttonColors(containerColor = Crimson600),
        ) { Text("Delete") }
      },
      dismissButton = { TextButton(onClick = { deleteTarget = null }) { Text("Cancel") } },
    )
  }
}
