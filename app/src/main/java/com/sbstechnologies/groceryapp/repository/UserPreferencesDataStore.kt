package com.sbstechnologies.groceryapp.repository

import android.content.Context
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import com.sbstechnologies.groceryapp.data.model.usermodel.UserSessionDetails
import kotlinx.coroutines.flow.map

// Initialize DataStore
private val Context.dataStore by preferencesDataStore(name = "user_session")

class UserPreferencesDataStore(private val context: Context) {

    fun getDataStore() = context.dataStore //accessing in viewmodel
    // Define Keys
    companion object {
        val TOKEN_KEY = stringPreferencesKey("session_token")
        val USER_ID_KEY = intPreferencesKey("user_id")
        val FULL_NAME_KEY = stringPreferencesKey("full_name")
        val MOBILE_KEY = stringPreferencesKey("mobile")
        val IMAGE_KEY = stringPreferencesKey("profile_image")
        val IS_LOGGED_IN = booleanPreferencesKey("is_logged_in")
        val ROLE_ID = intPreferencesKey("role_id")
        val REFERRAL_CODE = stringPreferencesKey("referral_code")
        val ROLE_NAME =stringPreferencesKey("role_name")
    }

    // Save Session (Asynchronous)
    suspend fun saveUserSession(token: String, userId: Int, name: String,mobile:String,newImageUrl:String,
                                roleId:Int,referralCode:String,roleName:String) {
        context.dataStore.edit { prefs ->
            prefs[TOKEN_KEY] = token
            prefs[USER_ID_KEY] = userId
            prefs[FULL_NAME_KEY] = name
            prefs[MOBILE_KEY] = mobile
            prefs[IMAGE_KEY] = newImageUrl
            prefs[IS_LOGGED_IN] = true
            prefs[ROLE_ID] =roleId
            prefs[REFERRAL_CODE]=referralCode
            prefs[ROLE_NAME]=roleName

        }
    }

    // Get Session as a Flow (Reactive)
    val userSessionFlow = context.dataStore.data.map { prefs ->
        val isLoggedIn = prefs[IS_LOGGED_IN] ?: false
        if (isLoggedIn) {
            UserSessionDetails(
                userId = prefs[USER_ID_KEY] ?: 0,
                fullName = prefs[FULL_NAME_KEY] ?: "",
                token = prefs[TOKEN_KEY] ?: "",
                mobile = prefs[MOBILE_KEY] ?: "",
                image = prefs[IMAGE_KEY] ?: "",
                roleId =prefs[ROLE_ID] ?:0,
                referralCode = prefs[REFERRAL_CODE] ?: "",
                roleName = prefs[ROLE_NAME] ?:""
            )
        } else null
    }

   suspend fun clearSession() {
        context.dataStore.edit { prefs ->
            prefs.clear()
        }
    }
}