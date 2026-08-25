package com.fitness.personal.core.session

import android.content.Context

class SessionStore(context: Context) {
    private val preferences = context.getSharedPreferences("fitness-session", Context.MODE_PRIVATE)
    fun token(): String? = preferences.getString("token", null)
    fun saveToken(token: String) = preferences.edit().putString("token", token).apply()
    fun clear() = preferences.edit().clear().apply()
}
