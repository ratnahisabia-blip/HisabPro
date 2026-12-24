package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(
  name = "daily_koti_taka_prefs"
)

enum class AppLang(val code: String) {
  BN("bn"),
  EN("en");

  companion object {
    fun fromCode(code: String?): AppLang =
      if (code == "en") EN else BN
  }
}

class PreferencesRepository(private val context: Context) {
  private val keyLanguage = stringPreferencesKey("app_language")

  val languageFlow: Flow<AppLang> = context.dataStore.data.map { prefs ->
    AppLang.fromCode(prefs[keyLanguage])
  }

  suspend fun setLanguage(lang: AppLang) {
    context.dataStore.edit { prefs ->
      prefs[keyLanguage] = lang.code
    }
  }
}
