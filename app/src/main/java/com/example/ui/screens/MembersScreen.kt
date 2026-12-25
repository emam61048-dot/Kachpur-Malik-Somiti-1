package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.Member
import com.example.ui.SamitiUiState
import com.example.ui.components.EmptyStateView
import com.example.ui.components.MemberIdBadge
import com.example.ui.theme.Blue600
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.util.BengaliUtils

@Composable
fun MembersScreen(
  uiState: SamitiUiState,
  onSearchChange: (String) -> Unit,
  onAddClick: () -> Unit,
  onEditClick: (Member) -> Unit,
  onDeleteClick: (Member) -> Unit,
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current
  val filtered = uiState.filteredMembers

  LazyColumn(
    modifier = modifier.fillMaxSize(),
    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 96.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    item {
      Column(
        modifier = Modifier.widthIn(max = 840.dp).fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        OutlinedTextField(
          value = uiState.memberSearchQuery,
          onValueChange = onSearchChange,
          placeholder = { Text("নাম, আইডি, দোকান বা মোবাইল দিয়ে খুঁজুন...") },
          singleLine = true,
          leadingIcon = {
            Icon(
              imageVector = Icons.Rounded.Search,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          },
          trailingIcon = {
            if (uiState.memberSearchQuery.isNotEmpty()) {
              IconButton(onClick = { onSearchChange("") }) {
                Icon(
                  imageVector = Icons.Rounded.Close,
                  contentDescription = stringResource(R.string.cd_clear_search),
                )
              }
            }
          },
          shape = RoundedCornerShape(16.dp),
          modifier = Modifier
            .fillMaxWidth()
            .testTag("member_search_input"),
        )

        Text(
          text = "মোট সদস্য: ${BengaliUtils.toBengaliDigits(filtered.size)} জন",
          style = MaterialTheme.typography.labelLarge,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          modifier = Modifier.padding(horizontal = 4.dp),
        )
      }
    }

    if (filtered.isEmpty()) {
      item {
        EmptyStateView(
          icon = Icons.Rounded.Groups,
          title = "কোন সদস্য পাওয়া যায়নি",
          subtitle = "অন্য নাম দিয়ে খুঁজুন অথবা নতুন সদস্য যোগ করুন",
        )
      }
    } else {
      items(filtered, key = { it.id }) { member ->
        MemberCard(
          member = member,
          onCall = {
            val dialIntent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:${member.phone}"))
            context.startActivity(dialIntent)
          },
          onEdit = { onEditClick(member) },
          onDelete = { onDeleteClick(member) },
          modifier = Modifier.widthIn(max = 840.dp).fillMaxWidth(),
        )
      }
    }
  }
}

@Composable
private fun MemberCard(
  member: Member,
  onCall: () -> Unit,
  onEdit: () -> Unit,
  onDelete: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Surface(
    modifier = modifier.testTag("member_card_${member.id}"),
    shape = RoundedCornerShape(18.dp),
    color = MaterialTheme.colorScheme.surface,
    tonalElevation = 1.dp,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
  ) {
    Column(modifier = Modifier.padding(14.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        MemberIdBadge(id = member.id)
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = member.name,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
          )
          Spacer(modifier = Modifier.height(2.dp))
          Text(
            text = member.phone,
            style = MaterialTheme.typography.bodySmall.copy(fontFamily = JetBrainsMonoFamily),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
        if (member.role.isNotBlank()) {
          Surface(
            shape = RoundedCornerShape(8.dp),
            color = MaterialTheme.colorScheme.surfaceVariant,
          ) {
            Text(
              text = member.role,
              style = MaterialTheme.typography.labelSmall,
              fontWeight = FontWeight.SemiBold,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            )
          }
        }
      }

      Spacer(modifier = Modifier.height(10.dp))

      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp),
          modifier = Modifier.weight(1f),
        ) {
          Icon(
            imageVector = Icons.Rounded.Storefront,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(16.dp),
          )
          Text(
            text = member.unit.ifBlank { "দোকান/ফ্ল্যাট উল্লেখ নেই" },
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
          IconButton(
            onClick = onCall,
            modifier = Modifier.testTag("member_call_${member.id}"),
          ) {
            Icon(
              imageVector = Icons.Rounded.Call,
              contentDescription = stringResource(R.string.cd_call_member),
              tint = MaterialTheme.colorScheme.primary,
              modifier = Modifier.size(20.dp),
            )
          }
          IconButton(
            onClick = onEdit,
            modifier = Modifier.testTag("member_edit_${member.id}"),
          ) {
            Icon(
              imageVector = Icons.Rounded.Edit,
              contentDescription = stringResource(R.string.cd_edit_member),
              tint = Blue600,
              modifier = Modifier.size(20.dp),
            )
          }
          IconButton(
            onClick = onDelete,
            modifier = Modifier.testTag("member_delete_${member.id}"),
          ) {
            Icon(
              imageVector = Icons.Rounded.DeleteOutline,
              contentDescription = stringResource(R.string.cd_delete_member),
              tint = MaterialTheme.colorScheme.error,
              modifier = Modifier.size(20.dp),
            )
          }
        }
      }
    }
  }
}

@Composable
fun MemberEditorDialog(
  editingMember: Member?,
  errorMessage: String?,
  onDismiss: () -> Unit,
  onSave: (id: String, name: String, phone: String, unit: String, role: String) -> Unit,
) {
  val isEdit = editingMember != null
  var id by remember(editingMember) { mutableStateOf(editingMember?.id.orEmpty()) }
  var name by remember(editingMember) { mutableStateOf(editingMember?.name.orEmpty()) }
  var phone by remember(editingMember) { mutableStateOf(editingMember?.phone.orEmpty()) }
  var unit by remember(editingMember) { mutableStateOf(editingMember?.unit.orEmpty()) }
  var role by remember(editingMember) { mutableStateOf(editingMember?.role.orEmpty()) }

  AlertDialog(
    onDismissRequest = onDismiss,
    title = {
      Text(
        text = if (isEdit) "সদস্য তথ্য সংশোধন" else "নতুন সদস্য যোগ করুন",
        style = MaterialTheme.typography.titleLarge,
        fontWeight = FontWeight.Bold,
      )
    },
    text = {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          OutlinedTextField(
            value = id,
            onValueChange = { if (!isEdit) id = it },
            label = { Text("আইডি *") },
            placeholder = { Text("106") },
            readOnly = isEdit,
            singleLine = true,
            modifier = Modifier
              .weight(1f)
              .testTag("member_dialog_id"),
            shape = RoundedCornerShape(12.dp),
          )
          OutlinedTextField(
            value = unit,
            onValueChange = { unit = it },
            label = { Text("দোকান/ফ্ল্যাট") },
            placeholder = { Text("দোকান-০৬") },
            singleLine = true,
            modifier = Modifier
              .weight(1.3f)
              .testTag("member_dialog_unit"),
            shape = RoundedCornerShape(12.dp),
          )
        }
        OutlinedTextField(
          value = name,
          onValueChange = { name = it },
          label = { Text("সদস্যের পুরো নাম *") },
          placeholder = { Text("মোঃ রফিকুল ইসলাম") },
          singleLine = true,
          modifier = Modifier
            .fillMaxWidth()
            .testTag("member_dialog_name"),
          shape = RoundedCornerShape(12.dp),
        )
        OutlinedTextField(
          value = phone,
          onValueChange = { phone = it },
          label = { Text("মোবাইল নম্বর *") },
          placeholder = { Text("01700000000") },
          singleLine = true,
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
          modifier = Modifier
            .fillMaxWidth()
            .testTag("member_dialog_phone"),
          shape = RoundedCornerShape(12.dp),
        )
        OutlinedTextField(
          value = role,
          onValueChange = { role = it },
          label = { Text("পদবী / স্থান") },
          placeholder = { Text("সাধারণ সদস্য") },
          singleLine = true,
          modifier = Modifier
            .fillMaxWidth()
            .testTag("member_dialog_role"),
          shape = RoundedCornerShape(12.dp),
        )

        if (!errorMessage.isNullOrBlank()) {
          Text(
            text = errorMessage,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.error,
          )
        }
      }
    },
    confirmButton = {
      Button(
        onClick = { onSave(id, name, phone, unit, role) },
        modifier = Modifier.testTag("member_dialog_save_button"),
      ) {
        Text("সংরক্ষণ করুন")
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss) {
        Text("বাতিল")
      }
    },
  )
}

@Composable
fun DeleteMemberDialog(
  member: Member,
  onDismiss: () -> Unit,
  onConfirm: () -> Unit,
) {
  AlertDialog(
    onDismissRequest = onDismiss,
    title = {
      Text(
        text = "সদস্য মুছে ফেলবেন?",
        style = MaterialTheme.typography.titleLarge,
        fontWeight = FontWeight.Bold,
      )
    },
    text = {
      Text(
        text = "আপনি কি নিশ্চিতভাবে \"${member.name}\" (আইডি #${member.id})-কে মুছে ফেলতে চান? এই সদস্যের সব জমার রেকর্ডও মুছে যাবে।",
        style = MaterialTheme.typography.bodyMedium,
      )
    },
    confirmButton = {
      Button(
        onClick = onConfirm,
        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
        modifier = Modifier.testTag("member_delete_confirm_button"),
      ) {
        Text("মুছে ফেলুন")
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss) {
        Text("বাতিল")
      }
    },
  )
}
