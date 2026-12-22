package com.example.data

import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import org.json.JSONObject

enum class OperationType { CREATE, UPDATE, DELETE, LIST, GET, WRITE }

fun handleFirestoreError(
  exception: Exception,
  operationType: OperationType,
  path: String?,
): Exception {
  val user = Firebase.auth.currentUser
  val info = JSONObject().apply {
    put("error", exception.message ?: exception.javaClass.simpleName)
    put("operationType", operationType.name)
    put("path", path ?: "")
    put("uid", user?.uid ?: "")
    put("email", user?.email ?: "")
    put("emailVerified", user?.isEmailVerified ?: false)
  }
  Log.e("FirestoreError", info.toString(), exception)
  return exception
}
