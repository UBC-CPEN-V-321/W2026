package com.example.cpen321application

import org.json.JSONArray
import org.json.JSONObject

internal data class Account(
    val id: String,
    val email: String,
    val displayName: String,
    val signInMethods: List<String>,
    val createdAt: String,
    val phoneNumber: String = "",
    val avatarDataUrl: String = "",
    val username: String = "",
)

internal data class Session(val token: String, val expiresAt: Long, val account: Account)

internal fun parseAccountSession(json: JSONObject) =
    Session(json.getString("token"), json.getLong("expiresAt"), parseAccount(json.getJSONObject("user")))

internal fun parseAccount(json: JSONObject): Account {
    val methods = json.optJSONArray("signInMethods") ?: JSONArray()
    return Account(
        id = json.getString("id"),
        email = json.optString("email"),
        username = json.optString("username"),
        displayName = json.getString("displayName"),
        signInMethods = List(methods.length()) { methods.getString(it) },
        createdAt = json.optString("createdAt"),
        phoneNumber = json.optString("phoneNumber"),
        avatarDataUrl = json.optString("avatarDataUrl"),
    )
}

internal fun Account.toJson(): JSONObject = JSONObject()
    .put("id", id).put("username", username).put("email", email).put("displayName", displayName)
    .put("signInMethods", JSONArray(signInMethods)).put("createdAt", createdAt)
    .put("phoneNumber", phoneNumber)
    .put("avatarDataUrl", avatarDataUrl)
