package com.example.data

import android.content.Context
import android.content.Intent
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

const val DEFAULT_VERSION_JSON_URL = "https://progy-pwa-web-pwa.vercel.app/version.json"
const val DEFAULT_APK_DOWNLOAD_URL = "https://progy-pwa-web-pwa.vercel.app/progy-android.apk"

data class AppUpdateInfo(
  val versionCode: Int,
  val versionName: String,
  val downloadUrl: String,
  val releaseNotes: String,
  val mandatory: Boolean,
  val source: String,
)

object UpdateChecker {

  fun isSafeHttpsUrl(raw: String): Boolean {
    val trimmed = raw.trim()
    return trimmed.startsWith("https://", ignoreCase = true) && trimmed.length <= 300
  }

  suspend fun fetchRemoteUpdate(
    versionJsonUrl: String = DEFAULT_VERSION_JSON_URL,
  ): AppUpdateInfo? = withContext(Dispatchers.IO) {
    if (!isSafeHttpsUrl(versionJsonUrl)) return@withContext null
    var conn: HttpURLConnection? = null
    try {
      val sep = if (versionJsonUrl.contains("?")) "&" else "?"
      val url = URL("${versionJsonUrl}${sep}t=${System.currentTimeMillis()}")
      conn = (url.openConnection() as HttpURLConnection).apply {
        requestMethod = "GET"
        connectTimeout = 5000
        readTimeout = 5000
        useCaches = false
        setRequestProperty("Cache-Control", "no-cache")
      }
      if (conn.responseCode !in 200..299) return@withContext null
      val body = conn.inputStream.bufferedReader().use { it.readText() }
      val json = JSONObject(body)
      val code = json.optInt("apkVersionCode", 0)
      if (code < 1) return@withContext null
      val name = json.optString("apkVersionName", code.toString()).trim().ifBlank { code.toString() }
      val dlUrl = json.optString("apkUrl", DEFAULT_APK_DOWNLOAD_URL).trim()
        .takeIf { isSafeHttpsUrl(it) } ?: DEFAULT_APK_DOWNLOAD_URL
      val notes = json.optString("releaseNotes", "").trim()
      val mandatory = json.optBoolean("mandatory", false)
      AppUpdateInfo(
        versionCode = code,
        versionName = name,
        downloadUrl = dlUrl,
        releaseNotes = notes,
        mandatory = mandatory,
        source = "Website",
      )
    } catch (_: Exception) {
      null
    } finally {
      conn?.disconnect()
    }
  }

  fun resolveBestUpdate(
    currentVersionCode: Int,
    remote: AppUpdateInfo?,
    config: AppConfigDoc,
  ): AppUpdateInfo? {
    val cfgUrl = config.apkDownloadUrl.trim()
      .takeIf { isSafeHttpsUrl(it) } ?: DEFAULT_APK_DOWNLOAD_URL
    val fromConfig = if (config.latestApkVersionCode > currentVersionCode.toLong()) {
      AppUpdateInfo(
        versionCode = config.latestApkVersionCode.toInt(),
        versionName = config.latestApkVersionName.ifBlank { config.latestApkVersionCode.toString() },
        downloadUrl = cfgUrl,
        releaseNotes = config.updateNotes,
        mandatory = config.forceUpdate,
        source = "Owner Console",
      )
    } else null

    val fromRemote = if (remote != null && remote.versionCode > currentVersionCode) remote else null

    return when {
      fromConfig == null && fromRemote == null -> null
      fromConfig == null -> fromRemote
      fromRemote == null -> fromConfig
      fromConfig.versionCode >= fromRemote.versionCode -> fromConfig.copy(
        mandatory = fromConfig.mandatory || fromRemote.mandatory,
        releaseNotes = fromConfig.releaseNotes.ifBlank { fromRemote.releaseNotes },
      )
      else -> fromRemote.copy(
        mandatory = fromRemote.mandatory || fromConfig.mandatory,
        releaseNotes = fromRemote.releaseNotes.ifBlank { fromConfig.releaseNotes },
      )
    }
  }

  fun openDownloadUrl(context: Context, url: String): Boolean {
    if (!isSafeHttpsUrl(url)) return false
    return try {
      val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url.trim())).apply {
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
      }
      context.startActivity(intent)
      true
    } catch (_: Exception) {
      false
    }
  }
}
