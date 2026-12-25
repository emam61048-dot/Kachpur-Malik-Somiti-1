package com.example.data.repository

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.OrgConfig
import com.example.util.PasswordHasher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.samitiDataStore by preferencesDataStore(name = "samiti_settings")

class SettingsRepository(private val context: Context) {
  private object Keys {
    val ORG_TITLE = stringPreferencesKey("org_title")
    val ORG_SUBTITLE = stringPreferencesKey("org_subtitle")
    val SIG_1 = stringPreferencesKey("sig_1")
    val SIG_2 = stringPreferencesKey("sig_2")
    val SIG_3 = stringPreferencesKey("sig_3")
    val PASS_SALT = stringPreferencesKey("pass_salt")
    val PASS_HASH = stringPreferencesKey("pass_hash")
  }

  val orgConfig: Flow<OrgConfig> = context.samitiDataStore.data.map { prefs ->
    OrgConfig(
      title = prefs[Keys.ORG_TITLE]?.takeIf { it.isNotBlank() } ?: "কাঁচপুর মালিক সমিতি-১",
      subtitle = prefs[Keys.ORG_SUBTITLE]?.takeIf { it.isNotBlank() }
        ?: "কাঁচপুর, সোনারগাঁও, নারায়ণগঞ্জ",
      sig1 = prefs[Keys.SIG_1]?.takeIf { it.isNotBlank() } ?: "ক্যাশিয়ার",
      sig2 = prefs[Keys.SIG_2]?.takeIf { it.isNotBlank() } ?: "সাধারণ সম্পাদক",
      sig3 = prefs[Keys.SIG_3]?.takeIf { it.isNotBlank() } ?: "সভাপতি",
    )
  }

  suspend fun saveOrgConfig(config: OrgConfig) {
    context.samitiDataStore.edit { prefs ->
      prefs[Keys.ORG_TITLE] = config.title.trim().ifEmpty { "কাঁচপুর মালিক সমিতি-১" }
      prefs[Keys.ORG_SUBTITLE] = config.subtitle.trim()
      prefs[Keys.SIG_1] = config.sig1.trim().ifEmpty { "ক্যাশিয়ার" }
      prefs[Keys.SIG_2] = config.sig2.trim().ifEmpty { "সাধারণ সম্পাদক" }
      prefs[Keys.SIG_3] = config.sig3.trim().ifEmpty { "সভাপতি" }
    }
  }

  suspend fun verifyPassword(input: String): Boolean {
    val prefs = context.samitiDataStore.data.first()
    val savedSalt = prefs[Keys.PASS_SALT]
    val savedHash = prefs[Keys.PASS_HASH]
    if (savedSalt.isNullOrEmpty() || savedHash.isNullOrEmpty()) {
      return input == DEFAULT_PASSWORD
    }
    return PasswordHasher.verify(input, savedSalt, savedHash)
  }

  suspend fun changePassword(current: String, newPassword: String): Result<Unit> {
    if (!verifyPassword(current)) {
      return Result.failure(IllegalArgumentException("বর্তমান পাসওয়ার্ড সঠিক নয়!"))
    }
    if (newPassword.length < 4) {
      return Result.failure(IllegalArgumentException("নতুন পাসওয়ার্ড কমপক্ষে ৪ অক্ষরের হতে হবে"))
    }
    val salt = PasswordHasher.generateSaltHex()
    val hash = PasswordHasher.hash(newPassword, salt)
    context.samitiDataStore.edit { prefs ->
      prefs[Keys.PASS_SALT] = salt
      prefs[Keys.PASS_HASH] = hash
    }
    return Result.success(Unit)
  }

  companion object {
    const val DEFAULT_PASSWORD = "admin"
  }
}
