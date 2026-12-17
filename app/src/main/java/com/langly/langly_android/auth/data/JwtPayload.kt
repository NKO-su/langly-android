package com.langly.langly_android.auth.data

import android.util.Base64
import org.json.JSONException
import org.json.JSONObject

internal object JwtPayload {

    fun email(token: String): String? {
        val parts = token.split(".")
        if (parts.size != 3) return null
        return try {
            val bytes = Base64.decode(
                parts[1],
                Base64.URL_SAFE or Base64.NO_PADDING or Base64.NO_WRAP
            )
            JSONObject(String(bytes, Charsets.UTF_8))
                .optString("sub")
                .trim()
                .lowercase()
                .ifEmpty { null }
        } catch (e: IllegalArgumentException) {
            null
        } catch (e: JSONException) {
            null
        }
    }
}