package com.example.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

class StateStore(context: Context) {
  private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

  fun loadState(): NavaratnaState {
    val raw = prefs.getString(KEY_STATE, null) ?: return SampleData.createInitialState()
    return runCatching { decodeState(JSONObject(raw)) }
      .getOrElse { SampleData.createInitialState() }
  }

  fun saveState(state: NavaratnaState) {
    val json = encodeState(state).toString()
    prefs.edit().putString(KEY_STATE, json).apply()
  }

  fun clear() {
    prefs.edit().remove(KEY_STATE).apply()
  }

  private fun encodeState(state: NavaratnaState): JSONObject = JSONObject().apply {
    put("customerProfile", JSONObject().apply {
      put("name", state.customerProfile.name)
      put("phone", state.customerProfile.phone)
      put("isGuest", state.customerProfile.isGuest)
    })
    put("activeKitchenId", state.activeKitchenId)
    put("activePartnerId", state.activePartnerId)
    put("notifications", JSONArray().apply {
      state.notifications.forEach { n ->
        put(JSONObject().apply {
          put("id", n.id)
          put("roleTarget", n.roleTarget.name)
          put("title", n.title)
          put("message", n.message)
          put("timestamp", n.timestamp)
          put("read", n.read)
          put("type", n.type.name)
        })
      }
    })
    put("addresses", JSONArray().apply {
      state.addresses.forEach { a ->
        put(JSONObject().apply {
          put("id", a.id)
          put("label", a.label)
          put("street", a.street)
          put("landmark", a.landmark)
          put("area", a.area)
          put("pinCode", a.pinCode)
        })
      }
    })
    put("kitchens", JSONArray().apply {
      state.kitchens.forEach { k ->
        put(JSONObject().apply {
          put("id", k.id)
          put("name", k.name)
          put("ownerName", k.ownerName)
          put("phoneOrId", k.phoneOrId)
          put("hygieneId", k.hygieneId)
          put("pickupAddress", k.pickupAddress)
          put("specialty", k.specialty)
          put("rating", k.rating)
          put("ratingCount", k.ratingCount)
          put("etaMinutes", k.etaMinutes)
          put("onboarded", k.onboarded)
          put("contractSigned", k.contractSigned)
          put("signedAt", k.signedAt ?: JSONObject.NULL)
          put("signature", k.signature ?: JSONObject.NULL)
          put("imageKey", k.imageKey)
          put("tags", JSONArray(k.tags))
          put("menuItems", JSONArray().apply {
            k.menuItems.forEach { m ->
              put(JSONObject().apply {
                put("id", m.id)
                put("name", m.name)
                put("description", m.description)
                put("price", m.price)
                put("isVeg", m.isVeg)
                put("category", m.category)
                put("options", JSONArray(m.options))
                put("imageKey", m.imageKey)
                put("batchTrace", encodeBatchTrace(m.batchTrace))
              })
            }
          })
        })
      }
    })
    put("deliveryPartners", JSONArray().apply {
      state.deliveryPartners.forEach { d ->
        put(JSONObject().apply {
          put("id", d.id)
          put("fullName", d.fullName)
          put("phoneOrId", d.phoneOrId)
          put("vehicleType", d.vehicleType)
          put("licenseOrId", d.licenseOrId)
          put("serviceArea", d.serviceArea)
          put("onboarded", d.onboarded)
          put("contractSigned", d.contractSigned)
          put("signedAt", d.signedAt ?: JSONObject.NULL)
          put("signature", d.signature ?: JSONObject.NULL)
          put("completedDeliveries", d.completedDeliveries)
          put("earnings", d.earnings)
          put("onTimeStreak", d.onTimeStreak)
        })
      }
    })
    put("subscriptions", JSONArray().apply {
      state.subscriptions.forEach { s ->
        put(JSONObject().apply {
          put("id", s.id)
          put("planName", s.planName)
          put("pricePerMeal", s.pricePerMeal)
          put("mealType", s.mealType)
          put("daysPerWeek", s.daysPerWeek)
          put("durationLabel", s.durationLabel)
          put("timeSlot", s.timeSlot)
          put("kitchenId", s.kitchenId)
          put("kitchenName", s.kitchenName)
          put("deliveryAddress", s.deliveryAddress)
          put("status", s.status.name)
          put("upcomingDates", JSONArray(s.upcomingDates))
        })
      }
    })
    put("orders", JSONArray().apply {
      state.orders.forEach { o ->
        put(JSONObject().apply {
          put("id", o.id)
          put("kitchenId", o.kitchenId)
          put("kitchenName", o.kitchenName)
          put("subtotal", o.subtotal)
          put("deliveryFee", o.deliveryFee)
          put("gst", o.gst)
          put("total", o.total)
          put("orderType", o.orderType.name)
          put("customerName", o.customerName)
          put("customerPhone", o.customerPhone)
          put("paymentMethod", o.paymentMethod)
          put("pickupAddress", o.pickupAddress)
          put("dropOffAddress", o.dropOffAddress)
          put("status", o.status.name)
          put("sealVerified", o.sealVerified)
          put("tamperSealCode", o.tamperSealCode)
          put("deliveryPartnerId", o.deliveryPartnerId ?: JSONObject.NULL)
          put("deliveryPartnerName", o.deliveryPartnerName ?: JSONObject.NULL)
          put("etaMinutes", o.etaMinutes)
          put("createdAt", o.createdAt)
          put("hasTrustBadge", o.hasTrustBadge)
          put("batchTrace", encodeBatchTrace(o.batchTrace))
          put("items", JSONArray().apply {
            o.items.forEach { it ->
              put(JSONObject().apply {
                put("menuItemId", it.menuItemId)
                put("name", it.name)
                put("quantity", it.quantity)
                put("price", it.price)
                put("selectedOption", it.selectedOption)
                put("isVeg", it.isVeg)
              })
            }
          })
          if (o.rating != null) {
            put("rating", JSONObject().apply {
              put("foodQuality", o.rating.foodQuality)
              put("tamperSeal", o.rating.tamperSeal)
              put("deliverySpeed", o.rating.deliverySpeed)
              put("comment", o.rating.comment)
            })
          }
        })
      }
    })
    put("disputes", JSONArray().apply {
      state.disputes.forEach { d ->
        put(JSONObject().apply {
          put("id", d.id)
          put("orderId", d.orderId)
          put("kitchenId", d.kitchenId)
          put("reason", d.reason)
          put("photoUri", d.photoUri ?: JSONObject.NULL)
          put("unconsumedConfirmed", d.unconsumedConfirmed)
          put("status", d.status.name)
          put("penaltyAmount", d.penaltyAmount)
          put("createdAt", d.createdAt)
          put("resolutionNote", d.resolutionNote)
        })
      }
    })
  }

  private fun encodeBatchTrace(bt: BatchTrace) = JSONObject().apply {
    put("kitchenPrepTime", bt.kitchenPrepTime)
    put("chefName", bt.chefName)
    put("sourcedFrom", bt.sourcedFrom)
    put("tempCheck", bt.tempCheck)
    put("fssaiBatchId", bt.fssaiBatchId)
    put("sealLog", bt.sealLog)
  }

  private fun decodeBatchTrace(o: JSONObject) = BatchTrace(
    kitchenPrepTime = o.optString("kitchenPrepTime"),
    chefName = o.optString("chefName"),
    sourcedFrom = o.optString("sourcedFrom"),
    tempCheck = o.optString("tempCheck"),
    fssaiBatchId = o.optString("fssaiBatchId"),
    sealLog = o.optString("sealLog", "Pending kitchen seal"),
  )

  private fun decodeStrings(arr: JSONArray?): List<String> {
    if (arr == null) return emptyList()
    return List(arr.length()) { arr.getString(it) }
  }

  private fun optNullableString(o: JSONObject, key: String): String? =
    if (o.isNull(key)) null else o.optString(key).takeIf { it.isNotEmpty() }

  private fun decodeState(root: JSONObject): NavaratnaState {
    val cp = root.getJSONObject("customerProfile")
    val notifications = root.getJSONArray("notifications").let { arr ->
      List(arr.length()) { i ->
        val n = arr.getJSONObject(i)
        AppNotification(
          id = n.getString("id"),
          roleTarget = NotificationTarget.valueOf(n.getString("roleTarget")),
          title = n.getString("title"),
          message = n.getString("message"),
          timestamp = n.getString("timestamp"),
          read = n.getBoolean("read"),
          type = NotificationType.valueOf(n.getString("type")),
        )
      }
    }
    val addresses = root.getJSONArray("addresses").let { arr ->
      List(arr.length()) { i ->
        val a = arr.getJSONObject(i)
        Address(
          id = a.getString("id"),
          label = a.getString("label"),
          street = a.getString("street"),
          landmark = a.optString("landmark"),
          area = a.optString("area"),
          pinCode = a.optString("pinCode"),
        )
      }
    }
    val kitchens = root.getJSONArray("kitchens").let { arr ->
      List(arr.length()) { i ->
        val k = arr.getJSONObject(i)
        Kitchen(
          id = k.getString("id"),
          name = k.getString("name"),
          ownerName = k.getString("ownerName"),
          phoneOrId = k.optString("phoneOrId"),
          hygieneId = k.getString("hygieneId"),
          pickupAddress = k.getString("pickupAddress"),
          specialty = k.getString("specialty"),
          rating = k.getDouble("rating"),
          ratingCount = k.optInt("ratingCount", 10),
          etaMinutes = k.optInt("etaMinutes", 28),
          onboarded = k.getBoolean("onboarded"),
          contractSigned = k.getBoolean("contractSigned"),
          signedAt = optNullableString(k, "signedAt"),
          signature = optNullableString(k, "signature"),
          imageKey = k.optString("imageKey", "tiffin"),
          tags = decodeStrings(k.optJSONArray("tags")),
          menuItems = k.getJSONArray("menuItems").let { mArr ->
            List(mArr.length()) { j ->
              val m = mArr.getJSONObject(j)
              MenuItem(
                id = m.getString("id"),
                name = m.getString("name"),
                description = m.getString("description"),
                price = m.getInt("price"),
                isVeg = m.getBoolean("isVeg"),
                category = m.getString("category"),
                options = decodeStrings(m.optJSONArray("options")),
                imageKey = m.optString("imageKey", "tiffin"),
                batchTrace = decodeBatchTrace(m.getJSONObject("batchTrace")),
              )
            }
          },
        )
      }
    }
    val partners = root.getJSONArray("deliveryPartners").let { arr ->
      List(arr.length()) { i ->
        val d = arr.getJSONObject(i)
        DeliveryPartner(
          id = d.getString("id"),
          fullName = d.getString("fullName"),
          phoneOrId = d.optString("phoneOrId"),
          vehicleType = d.getString("vehicleType"),
          licenseOrId = d.getString("licenseOrId"),
          serviceArea = d.getString("serviceArea"),
          onboarded = d.getBoolean("onboarded"),
          contractSigned = d.getBoolean("contractSigned"),
          signedAt = optNullableString(d, "signedAt"),
          signature = optNullableString(d, "signature"),
          completedDeliveries = d.optInt("completedDeliveries", 0),
          earnings = d.optInt("earnings", 0),
          onTimeStreak = d.optInt("onTimeStreak", 0),
        )
      }
    }
    val subscriptions = root.getJSONArray("subscriptions").let { arr ->
      List(arr.length()) { i ->
        val s = arr.getJSONObject(i)
        MealSubscription(
          id = s.getString("id"),
          planName = s.getString("planName"),
          pricePerMeal = s.getInt("pricePerMeal"),
          mealType = s.getString("mealType"),
          daysPerWeek = s.getInt("daysPerWeek"),
          durationLabel = s.optString("durationLabel", "14-day"),
          timeSlot = s.getString("timeSlot"),
          kitchenId = s.getString("kitchenId"),
          kitchenName = s.optString("kitchenName"),
          deliveryAddress = s.getString("deliveryAddress"),
          status = SubscriptionStatus.valueOf(s.getString("status")),
          upcomingDates = decodeStrings(s.optJSONArray("upcomingDates")),
        )
      }
    }
    val orders = root.getJSONArray("orders").let { arr ->
      List(arr.length()) { i ->
        val o = arr.getJSONObject(i)
        val ratingObj = o.optJSONObject("rating")
        Order(
          id = o.getString("id"),
          kitchenId = o.getString("kitchenId"),
          kitchenName = o.optString("kitchenName"),
          subtotal = o.optInt("subtotal", o.getInt("total")),
          deliveryFee = o.optInt("deliveryFee", 30),
          gst = o.optInt("gst", 0),
          total = o.getInt("total"),
          orderType = OrderType.valueOf(o.getString("orderType")),
          customerName = o.optString("customerName"),
          customerPhone = o.optString("customerPhone"),
          paymentMethod = o.optString("paymentMethod"),
          pickupAddress = o.getString("pickupAddress"),
          dropOffAddress = o.getString("dropOffAddress"),
          status = OrderStatus.valueOf(o.getString("status")),
          sealVerified = o.getBoolean("sealVerified"),
          tamperSealCode = o.getString("tamperSealCode"),
          deliveryPartnerId = optNullableString(o, "deliveryPartnerId"),
          deliveryPartnerName = optNullableString(o, "deliveryPartnerName"),
          etaMinutes = o.optInt("etaMinutes", 0),
          createdAt = o.optString("createdAt"),
          hasTrustBadge = o.optBoolean("hasTrustBadge", false),
          batchTrace = decodeBatchTrace(o.getJSONObject("batchTrace")),
          items = o.getJSONArray("items").let { iArr ->
            List(iArr.length()) { j ->
              val it = iArr.getJSONObject(j)
              OrderItem(
                menuItemId = it.getString("menuItemId"),
                name = it.getString("name"),
                quantity = it.getInt("quantity"),
                price = it.getInt("price"),
                selectedOption = it.optString("selectedOption"),
                isVeg = it.optBoolean("isVeg", true),
              )
            }
          },
          rating = ratingObj?.let { r ->
            OrderRating(
              foodQuality = r.getInt("foodQuality"),
              tamperSeal = r.getInt("tamperSeal"),
              deliverySpeed = r.getInt("deliverySpeed"),
              comment = r.optString("comment"),
            )
          },
        )
      }
    }
    val disputes = root.getJSONArray("disputes").let { arr ->
      List(arr.length()) { i ->
        val d = arr.getJSONObject(i)
        Dispute(
          id = d.getString("id"),
          orderId = d.getString("orderId"),
          kitchenId = d.optString("kitchenId"),
          reason = d.getString("reason"),
          photoUri = optNullableString(d, "photoUri"),
          unconsumedConfirmed = d.getBoolean("unconsumedConfirmed"),
          status = DisputeStatus.valueOf(d.getString("status")),
          penaltyAmount = d.getInt("penaltyAmount"),
          createdAt = d.optString("createdAt"),
          resolutionNote = d.optString("resolutionNote"),
        )
      }
    }
    return NavaratnaState(
      customerProfile = CustomerProfile(
        name = cp.getString("name"),
        phone = cp.optString("phone"),
        isGuest = cp.optBoolean("isGuest", false),
      ),
      activeKitchenId = root.getString("activeKitchenId"),
      activePartnerId = root.getString("activePartnerId"),
      notifications = notifications,
      addresses = addresses,
      kitchens = kitchens,
      deliveryPartners = partners,
      subscriptions = subscriptions,
      orders = orders,
      disputes = disputes,
    )
  }

  companion object {
    private const val PREFS_NAME = "navaratna_shared_state"
    private const val KEY_STATE = "state_json_v1"
  }
}
