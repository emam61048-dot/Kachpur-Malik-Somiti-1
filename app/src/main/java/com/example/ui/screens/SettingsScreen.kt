package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material.icons.rounded.Upload
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.data.model.OrgConfig
import com.example.ui.theme.Blue600

@Composable
fun SettingsScreen(
  orgConfig: OrgConfig,
  onSaveOrgConfig: (title: String, subtitle: String, sig1: String, sig2: String, sig3: String) -> Unit,
  onChangePassword: (current: String, newPassword: String, confirm: String, onSuccess: () -> Unit) -> Unit,
  onExportBackup: () -> Unit,
  onImportBackup: () -> Unit,
  onLogout: () -> Unit,
  modifier: Modifier = Modifier,
) {
  var title by remember { mutableStateOf(orgConfig.title) }
  var subtitle by remember { mutableStateOf(orgConfig.subtitle) }
  var sig1 by remember { mutableStateOf(orgConfig.sig1) }
  var sig2 by remember { mutableStateOf(orgConfig.sig2) }
  var sig3 by remember { mutableStateOf(orgConfig.sig3) }

  LaunchedEffect(orgConfig) {
    title = orgConfig.title
    subtitle = orgConfig.subtitle
    sig1 = orgConfig.sig1
    sig2 = orgConfig.sig2
    sig3 = orgConfig.sig3
  }

  var currPass by remember { mutableStateOf("") }
  var newPass by remember { mutableStateOf("") }
  var confirmPass by remember { mutableStateOf("") }

  LazyColumn(
    modifier = modifier
      .fillMaxSize()
      .imePadding(),
    contentPadding = PaddingValues(16.dp),
    verticalArrangement = Arrangement.spacedBy(16.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    // Org Identity Card
    item {
      SettingsCard(
        icon = Icons.Rounded.EditNote,
        title = "সমিতির শিরোনাম ও তথ্য",
        modifier = Modifier.widthIn(max = 840.dp).fillMaxWidth(),
      ) {
        OutlinedTextField(
          value = title,
          onValueChange = { title = it },
          label = { Text("সমিতির নাম") },
          singleLine = true,
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier
            .fillMaxWidth()
            .testTag("settings_org_title"),
        )
        OutlinedTextField(
          value = subtitle,
          onValueChange = { subtitle = it },
          label = { Text("ঠিকানা / সাব-টাইটেল") },
          singleLine = true,
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier
            .fillMaxWidth()
            .testTag("settings_org_subtitle"),
        )
        OutlinedTextField(
          value = sig1,
          onValueChange = { sig1 = it },
          label = { Text("স্বাক্ষর ১ (বাম)") },
          singleLine = true,
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier.fillMaxWidth().testTag("settings_sig_1"),
        )
        OutlinedTextField(
          value = sig2,
          onValueChange = { sig2 = it },
          label = { Text("স্বাক্ষর ২ (মধ্য)") },
          singleLine = true,
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier.fillMaxWidth().testTag("settings_sig_2"),
        )
        OutlinedTextField(
          value = sig3,
          onValueChange = { sig3 = it },
          label = { Text("স্বাক্ষর ৩ (ডান)") },
          singleLine = true,
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier.fillMaxWidth().testTag("settings_sig_3"),
        )
        Button(
          onClick = { onSaveOrgConfig(title, subtitle, sig1, sig2, sig3) },
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
            .testTag("settings_save_org_button"),
        ) {
          Text("সমিতির তথ্য সেভ করুন")
        }
      }
    }

    // Data Backup & Restore Card
    item {
      SettingsCard(
        icon = Icons.Rounded.Storage,
        title = "ডাটা ব্যাকআপ ও রিস্টোর",
        modifier = Modifier.widthIn(max = 840.dp).fillMaxWidth(),
      ) {
        Text(
          text = "মোবাইল পরিবর্তন বা নিরাপদে সংরক্ষণের জন্য সকল তথ্য JSON ফাইল হিসেবে এক্সপোর্ট ও ইমপোর্ট করুন।",
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Button(
          onClick = onExportBackup,
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
            .testTag("settings_export_backup_button"),
        ) {
          Icon(
            imageVector = Icons.Rounded.Download,
            contentDescription = null,
            modifier = Modifier.size(18.dp),
          )
          Spacer(modifier = Modifier.size(8.dp))
          Text("ডাটা ব্যাকআপ নামান (Export JSON)")
        }
        Button(
          onClick = onImportBackup,
          shape = RoundedCornerShape(12.dp),
          colors = ButtonDefaults.buttonColors(containerColor = Blue600),
          modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
            .testTag("settings_import_backup_button"),
        ) {
          Icon(
            imageVector = Icons.Rounded.Upload,
            contentDescription = null,
            modifier = Modifier.size(18.dp),
          )
          Spacer(modifier = Modifier.size(8.dp))
          Text("ডাটা রিস্টোর করুন (Import JSON)")
        }
      }
    }

    // Admin Password Change Card
    item {
      SettingsCard(
        icon = Icons.Rounded.Key,
        title = "এডমিন পাসওয়ার্ড পরিবর্তন",
        modifier = Modifier.widthIn(max = 840.dp).fillMaxWidth(),
      ) {
        OutlinedTextField(
          value = currPass,
          onValueChange = { currPass = it },
          label = { Text("বর্তমান পাসওয়ার্ড") },
          singleLine = true,
          visualTransformation = PasswordVisualTransformation(),
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier
            .fillMaxWidth()
            .testTag("settings_current_password"),
        )
        OutlinedTextField(
          value = newPass,
          onValueChange = { newPass = it },
          label = { Text("নতুন পাসওয়ার্ড") },
          singleLine = true,
          visualTransformation = PasswordVisualTransformation(),
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier
            .fillMaxWidth()
            .testTag("settings_new_password"),
        )
        OutlinedTextField(
          value = confirmPass,
          onValueChange = { confirmPass = it },
          label = { Text("নতুন পাসওয়ার্ড নিশ্চিত করুন") },
          singleLine = true,
          visualTransformation = PasswordVisualTransformation(),
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier
            .fillMaxWidth()
            .testTag("settings_confirm_password"),
        )
        Button(
          onClick = {
            onChangePassword(currPass, newPass, confirmPass) {
              currPass = ""
              newPass = ""
              confirmPass = ""
            }
          },
          shape = RoundedCornerShape(12.dp),
          colors = ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.secondary,
          ),
          modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
            .testTag("settings_change_password_button"),
        ) {
          Text("পাসওয়ার্ড পরিবর্তন করুন")
        }
      }
    }

    // Logout Action
    item {
      OutlinedButton(
        onClick = onLogout,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.error),
        colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
        modifier = Modifier
          .widthIn(max = 840.dp)
          .fillMaxWidth()
          .height(48.dp)
          .testTag("settings_logout_button"),
      ) {
        Icon(
          imageVector = Icons.AutoMirrored.Rounded.Logout,
          contentDescription = null,
          modifier = Modifier.size(18.dp),
        )
        Spacer(modifier = Modifier.size(8.dp))
        Text("লগআউট করুন")
      }
    }

    item {
      Spacer(modifier = Modifier.height(16.dp))
    }
  }
}

@Composable
private fun SettingsCard(
  icon: ImageVector,
  title: String,
  modifier: Modifier = Modifier,
  content: @Composable () -> Unit,
) {
  Surface(
    modifier = modifier,
    shape = RoundedCornerShape(20.dp),
    color = MaterialTheme.colorScheme.surface,
    tonalElevation = 1.dp,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
  ) {
    Column(
      modifier = Modifier.padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Icon(
          imageVector = icon,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.primary,
          modifier = Modifier.size(22.dp),
        )
        Text(
          text = title,
          style = MaterialTheme.typography.titleMedium,
          fontWeight = FontWeight.Bold,
          color = MaterialTheme.colorScheme.onSurface,
        )
      }
      HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
      content()
    }
  }
}
