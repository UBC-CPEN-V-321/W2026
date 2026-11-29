package com.example.cpen321application

import org.json.JSONObject
import java.io.IOException

internal interface AuthenticationApi {
    fun register(username: String, password: String, confirmPassword: String): Session
    fun login(username: String, password: String): Session
    fun signInWithGoogle(idToken: String): GoogleSignInResult
    fun registerWithGoogle(idToken: String, username: String, password: String, confirmPassword: String): Session
    fun linkWithGoogle(idToken: String, username: String, password: String): Session
}

internal sealed interface GoogleSignInResult {
    data class SignedIn(val session: Session) : GoogleSignInResult
    /** Google identity verified, but no Ledger account exists yet. */
    data class NeedsAccount(val idToken: String, val email: String, val displayName: String) : GoogleSignInResult
}

/** Blocking calls to the account endpoints. Call them from Dispatchers.IO. */
internal object AccountApi : AuthenticationApi {
    override fun register(username: String, password: String, confirmPassword: String): Session = parseAccountSession(
        request("POST", "/api/auth/register", JSONObject().put("username", username).put("password", password)
            .put("confirmPassword", confirmPassword))
    )

    override fun login(username: String, password: String): Session =
        parseAccountSession(request("POST", "/api/auth/login", JSONObject().put("username", username).put("password", password)))

    override fun signInWithGoogle(idToken: String): GoogleSignInResult {
        val json = request("POST", "/api/auth/google", JSONObject().put("idToken", idToken))
        if (json.optString("status") == "signed-in") return GoogleSignInResult.SignedIn(parseAccountSession(json))
        val profile = json.getJSONObject("profile")
        return GoogleSignInResult.NeedsAccount(idToken, profile.getString("email"), profile.optString("displayName"))
    }

    override fun registerWithGoogle(idToken: String, username: String, password: String, confirmPassword: String): Session = parseAccountSession(
        request("POST", "/api/auth/google/register", JSONObject().put("idToken", idToken).put("username", username)
            .put("password", password).put("confirmPassword", confirmPassword))
    )

    override fun linkWithGoogle(idToken: String, username: String, password: String): Session = parseAccountSession(
        request("POST", "/api/auth/google/link", JSONObject().put("idToken", idToken).put("username", username).put("password", password))
    )

    fun currentAccount(token: String): Account =
        parseAccount(request("GET", "/api/users/me", token = token).getJSONObject("user"))

    fun deleteAccount(token: String) {
        request("DELETE", "/api/users/me", token = token)
    }

    fun logout(token: String) {
        request("POST", "/api/auth/logout", token = token)
    }

    fun updateAccount(token: String, changes: JSONObject): Account =
        parseAccount(request("PATCH", "/api/users/me", changes, token).getJSONObject("user"))

    internal fun request(method: String, path: String, body: JSONObject? = null, token: String? = null): JSONObject {
        try {
            val response = HttpTransport.request(HttpTransport.open(BuildConfig.API_BASE_URL, path),
                method, body, token, HttpPolicy(10_000, 15_000))
            val json = response.jsonOrEmpty()
            if (!response.successful) {
                throw ApiException(response.status, apiErrorMessage(response.status, path, json.optString("error")),
                    json.optInt("retryAfterSeconds").takeIf { it > 0 })
            }
            return json
        } catch (e: IOException) {
            throw IOException("Can't reach the server. Check your connection and try again.", e)
        }
    }
}
