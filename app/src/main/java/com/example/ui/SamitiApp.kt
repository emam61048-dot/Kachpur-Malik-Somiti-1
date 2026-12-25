package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material.icons.outlined.PieChart
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.Apartment
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.PieChart
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.DeleteMemberDialog
import com.example.ui.screens.LoginScreen
import com.example.ui.screens.MemberEditorDialog
import com.example.ui.screens.MembersScreen
import com.example.ui.screens.PaymentsScreen
import com.example.ui.screens.ReportsScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.theme.Emerald600
import com.example.ui.theme.Emerald900
import com.example.util.BengaliUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private data class NavTabItem(
  val tab: SamitiTab,
  val labelRes: Int,
  val selectedIcon: ImageVector,
  val unselectedIcon: ImageVector,
  val testTag: String,
)

private val NAV_ITEMS = listOf(
  NavTabItem(
    SamitiTab.DASHBOARD,
    R.string.nav_dashboard,
    Icons.Rounded.PieChart,
    Icons.Outlined.PieChart,
    "nav_tab_dashboard",
  ),
  NavTabItem(
    SamitiTab.MEMBERS,
    R.string.nav_members,
    Icons.Rounded.Groups,
    Icons.Outlined.Groups,
    "nav_tab_members",
  ),
  NavTabItem(
    SamitiTab.PAYMENTS,
    R.string.nav_payments,
    Icons.Rounded.Payments,
    Icons.Outlined.Payments,
    "nav_tab_payments",
  ),
  NavTabItem(
    SamitiTab.REPORTS,
    R.string.nav_reports,
    Icons.Rounded.Description,
    Icons.Outlined.Description,
    "nav_tab_reports",
  ),
  NavTabItem(
    SamitiTab.SETTINGS,
    R.string.nav_settings,
    Icons.Rounded.Settings,
    Icons.Outlined.Settings,
    "nav_tab_settings",
  ),
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SamitiApp(viewModel: SamitiViewModel) {
  val uiState by viewModel.uiState.collectAsStateWithLifecycle()
  val snackbarHostState = remember { SnackbarHostState() }
  val scope = rememberCoroutineScope()
  val context = LocalContext.current

  LaunchedEffect(viewModel) {
    viewModel.messages.collect { message ->
      val text = when (message) {
        is SamitiMessage.Info -> message.text
        is SamitiMessage.Error -> message.text
      }
      snackbarHostState.showSnackbar(
        message = text,
        duration = SnackbarDuration.Short,
      )
    }
  }

  // Zero-permission Android Storage Access Framework launchers for JSON Backup & Restore
  val exportLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.CreateDocument("application/json"),
  ) { uri ->
    if (uri != null) {
      scope.launch {
        runCatching {
          val json = viewModel.exportBackupJson()
          withContext(Dispatchers.IO) {
            context.contentResolver.openOutputStream(uri)?.use { stream ->
              stream.write(json.toByteArray(Charsets.UTF_8))
            } ?: error("Cannot open output stream")
          }
        }.onSuccess {
          snackbarHostState.showSnackbar("ব্যাকআপ ফাইল সফলভাবে সংরক্ষিত হয়েছে")
        }.onFailure {
          snackbarHostState.showSnackbar("ব্যাকআপ সংরক্ষণ করা যায়নি")
        }
      }
    }
  }

  val importLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.OpenDocument(),
  ) { uri ->
    if (uri != null) {
      scope.launch {
        runCatching {
          withContext(Dispatchers.IO) {
            context.contentResolver.openInputStream(uri)?.bufferedReader(Charsets.UTF_8)?.use {
              it.readText()
            } ?: error("Cannot read input stream")
          }
        }.onSuccess { json ->
          viewModel.importBackupJson(json)
        }.onFailure {
          snackbarHostState.showSnackbar("ব্যাকআপ ফাইল পড়া যায়নি")
        }
      }
    }
  }

  if (!uiState.isAuthenticated) {
    Box(modifier = Modifier.fillMaxSize()) {
      LoginScreen(
        orgConfig = uiState.orgConfig,
        errorMessage = uiState.loginError,
        isChecking = uiState.isCheckingPassword,
        onLogin = viewModel::login,
        onClearError = viewModel::clearLoginError,
      )
      SnackbarHost(
        hostState = snackbarHostState,
        modifier = Modifier
          .align(Alignment.BottomCenter)
          .windowInsetsPadding(WindowInsets.navigationBars)
          .padding(16.dp),
      )
    }
    return
  }

  // Return to Dashboard on Back press from secondary tabs
  BackHandler(enabled = uiState.currentTab != SamitiTab.DASHBOARD) {
    viewModel.selectTab(SamitiTab.DASHBOARD)
  }

  BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
    val useNavRail = maxWidth >= 600.dp

    Scaffold(
      topBar = {
        TopAppBar(
          colors = TopAppBarDefaults.topAppBarColors(
            containerColor = Emerald900,
            titleContentColor = Color.White,
            actionIconContentColor = Color.White,
          ),
          title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Box(
                modifier = Modifier
                  .size(36.dp)
                  .clip(RoundedCornerShape(10.dp))
                  .background(Emerald600.copy(alpha = 0.85f)),
                contentAlignment = Alignment.Center,
              ) {
                Icon(
                  imageVector = Icons.Rounded.Apartment,
                  contentDescription = null,
                  tint = Color.White,
                  modifier = Modifier.size(20.dp),
                )
              }
              Column(modifier = Modifier.padding(start = 10.dp)) {
                Text(
                  text = uiState.orgConfig.title,
                  style = MaterialTheme.typography.titleMedium,
                  fontWeight = FontWeight.Bold,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
                Text(
                  text = uiState.orgConfig.subtitle.ifBlank { "ব্যবস্থাপনা ও জমা রশিদ" },
                  style = MaterialTheme.typography.labelSmall,
                  color = Color.White.copy(alpha = 0.8f),
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
              }
            }
          },
          actions = {
            IconButton(
              onClick = { viewModel.selectTab(SamitiTab.SETTINGS) },
              modifier = Modifier.testTag("topbar_edit_org_button"),
            ) {
              Icon(
                imageVector = Icons.Rounded.Edit,
                contentDescription = stringResource(R.string.cd_edit_org),
                modifier = Modifier.size(20.dp),
              )
            }
            IconButton(
              onClick = viewModel::logout,
              modifier = Modifier.testTag("topbar_logout_button"),
            ) {
              Icon(
                imageVector = Icons.AutoMirrored.Rounded.Logout,
                contentDescription = stringResource(R.string.cd_logout),
                modifier = Modifier.size(20.dp),
              )
            }
          },
        )
      },
      floatingActionButton = {
        if (uiState.currentTab == SamitiTab.MEMBERS) {
          ExtendedFloatingActionButton(
            onClick = viewModel::openAddMemberDialog,
            icon = {
              Icon(
                imageVector = Icons.Rounded.PersonAdd,
                contentDescription = stringResource(R.string.cd_add_member),
              )
            },
            text = { Text("নতুন সদস্য") },
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
            modifier = Modifier.testTag("fab_add_member"),
          )
        }
      },
      snackbarHost = {
        SnackbarHost(hostState = snackbarHostState) { data ->
          Snackbar(
            snackbarData = data,
            containerColor = MaterialTheme.colorScheme.inverseSurface,
            contentColor = MaterialTheme.colorScheme.inverseOnSurface,
            shape = RoundedCornerShape(14.dp),
          )
        }
      },
      bottomBar = {
        if (!useNavRail) {
          NavigationBar(
            containerColor = MaterialTheme.colorScheme.surface,
            tonalElevation = 4.dp,
            windowInsets = WindowInsets.navigationBars,
          ) {
            NAV_ITEMS.forEach { item ->
              val selected = uiState.currentTab == item.tab
              NavigationBarItem(
                selected = selected,
                onClick = { viewModel.selectTab(item.tab) },
                icon = {
                  Icon(
                    imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                    contentDescription = stringResource(item.labelRes),
                  )
                },
                label = {
                  Text(
                    text = stringResource(item.labelRes),
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Ellipsis,
                  )
                },
                modifier = Modifier.testTag(item.testTag),
              )
            }
          }
        }
      },
    ) { innerPadding ->
      Row(
        modifier = Modifier
          .fillMaxSize()
          .padding(innerPadding)
          .background(MaterialTheme.colorScheme.background),
      ) {
        if (useNavRail) {
          NavigationRail(
            modifier = Modifier.fillMaxHeight(),
            containerColor = MaterialTheme.colorScheme.surface,
          ) {
            NAV_ITEMS.forEach { item ->
              val selected = uiState.currentTab == item.tab
              NavigationRailItem(
                selected = selected,
                onClick = { viewModel.selectTab(item.tab) },
                icon = {
                  Icon(
                    imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                    contentDescription = stringResource(item.labelRes),
                  )
                },
                label = { Text(stringResource(item.labelRes)) },
                modifier = Modifier.testTag(item.testTag),
              )
            }
          }
        }

        Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
          Crossfade(targetState = uiState.currentTab, label = "samiti_tab_transition") { tab ->
            when (tab) {
              SamitiTab.DASHBOARD -> DashboardScreen(
                uiState = uiState,
                onSelectMonth = viewModel::selectMonth,
                onSelectYear = viewModel::selectYear,
                onOpenPayments = { viewModel.selectTab(SamitiTab.PAYMENTS) },
                onOpenMembers = { viewModel.selectTab(SamitiTab.MEMBERS) },
              )

              SamitiTab.MEMBERS -> MembersScreen(
                uiState = uiState,
                onSearchChange = viewModel::updateMemberSearch,
                onAddClick = viewModel::openAddMemberDialog,
                onEditClick = viewModel::openEditMemberDialog,
                onDeleteClick = viewModel::requestDeleteMember,
              )

              SamitiTab.PAYMENTS -> PaymentsScreen(
                uiState = uiState,
                onSelectMonth = viewModel::selectMonth,
                onSelectYear = viewModel::selectYear,
                onFilterChange = viewModel::setPaymentFilter,
                onDraftChange = viewModel::updatePaymentDraft,
                onSaveSingle = viewModel::saveSinglePayment,
                onSaveAll = viewModel::saveAllPayments,
              )

              SamitiTab.REPORTS -> ReportsScreen(
                uiState = uiState,
                onSelectMonth = viewModel::selectMonth,
                onSelectYear = viewModel::selectYear,
              )

              SamitiTab.SETTINGS -> SettingsScreen(
                orgConfig = uiState.orgConfig,
                onSaveOrgConfig = viewModel::saveOrgConfig,
                onChangePassword = viewModel::changePassword,
                onExportBackup = {
                  exportLauncher.launch("kms_backup_${BengaliUtils.todayIsoDate()}.json")
                },
                onImportBackup = {
                  importLauncher.launch(arrayOf("application/json", "text/plain", "*/*"))
                },
                onLogout = viewModel::logout,
              )
            }
          }
        }
      }
    }

    if (uiState.isMemberDialogVisible) {
      MemberEditorDialog(
        editingMember = uiState.editingMember,
        errorMessage = uiState.memberDialogError,
        onDismiss = viewModel::dismissMemberDialog,
        onSave = viewModel::saveMember,
      )
    }

    uiState.pendingDeleteMember?.let { member ->
      DeleteMemberDialog(
        member = member,
        onDismiss = viewModel::dismissDeleteMember,
        onConfirm = viewModel::confirmDeleteMember,
      )
    }
  }
}
