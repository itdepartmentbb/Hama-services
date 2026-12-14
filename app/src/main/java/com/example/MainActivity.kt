package com.example

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Color as AndroidColor
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.domain.model.UserRole
import com.example.ui.components.FloatingToastBanner
import com.example.ui.components.NotificationCenterSheet
import com.example.ui.components.PdfReceiptPreviewDialog
import com.example.ui.screens.DepartmentWorkspace
import com.example.ui.screens.EmployeeWorkspace
import com.example.ui.screens.LoginScreen
import com.example.ui.screens.ManagerWorkspace
import com.example.ui.theme.HamaServicesTheme
import com.example.ui.viewmodel.HrViewModel
import com.example.util.DeviceNotificationHelper

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(AndroidColor.parseColor("#193F42")),
            navigationBarStyle = SystemBarStyle.light(
                AndroidColor.parseColor("#FAFBF8"),
                AndroidColor.parseColor("#193F42")
            )
        )
        DeviceNotificationHelper.ensureChannel(this)
        setContent {
            HamaServicesTheme {
                HamaPortalApp()
            }
        }
    }
}

@Composable
fun HamaPortalApp(viewModel: HrViewModel = viewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    var showNotifications by remember { mutableStateOf(false) }

    // Request POST_NOTIFICATIONS on Android 13+ once user signs in
    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
        onResult = { }
    )
    LaunchedEffect(state.session) {
        if (state.session != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) {
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            if (!state.isReady) {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
            } else {
                val session = state.session
                if (session == null) {
                    LoginScreen(
                        departments = state.departments,
                        loginError = state.loginError,
                        onClearError = viewModel::clearLoginError,
                        onQuickDemoLogin = viewModel::quickDemoLogin,
                        onLoginEmployee = viewModel::loginEmployee,
                        onLoginDepartment = viewModel::loginDepartment,
                        onLoginManager = viewModel::loginManager
                    )
                } else {
                    when (session.role) {
                        UserRole.EMPLOYEE -> EmployeeWorkspace(
                            state = state,
                            onToggleSound = viewModel::toggleSound,
                            onOpenNotifications = { showNotifications = true },
                            onSyncNow = viewModel::syncAllPendingNow,
                            onLogout = viewModel::logout,
                            onSubmitRequest = viewModel::submitRequest,
                            onCancelRequest = viewModel::cancelRequest,
                            onOpenPdfReceipt = viewModel::openPdfReceipt
                        )
                        UserRole.DEPARTMENT_HEAD -> DepartmentWorkspace(
                            state = state,
                            onToggleSound = viewModel::toggleSound,
                            onOpenNotifications = { showNotifications = true },
                            onSyncNow = viewModel::syncAllPendingNow,
                            onApproveRequest = viewModel::approveByDepartment,
                            onRejectRequest = viewModel::rejectByDepartment,
                            onOpenPdfReceipt = viewModel::openPdfReceipt,
                            onChangePassword = viewModel::changeDepartmentPassword,
                            onLogout = viewModel::logout
                        )
                        UserRole.GENERAL_MANAGER -> ManagerWorkspace(
                            state = state,
                            onToggleSound = viewModel::toggleSound,
                            onOpenNotifications = { showNotifications = true },
                            onSyncNow = viewModel::syncAllPendingNow,
                            onFinalApprove = viewModel::finalApproveByManager,
                            onRejectByManager = viewModel::rejectByManager,
                            onRetrySingleSync = viewModel::retrySingleCloudSync,
                            onOpenPdfReceipt = viewModel::openPdfReceipt,
                            onSaveSettings = viewModel::saveManagerSettings,
                            onTestCloudConnection = viewModel::testCloudConnection,
                            onLogout = viewModel::logout
                        )
                    }
                }
            }

            if (showNotifications) {
                NotificationCenterSheet(
                    notifications = state.notifications,
                    onMarkAllRead = viewModel::markVisibleNotificationsRead,
                    onDismiss = { showNotifications = false }
                )
            }

            state.pdfPreview?.let { previewState ->
                PdfReceiptPreviewDialog(
                    pdfState = previewState,
                    onSaveToDownloads = viewModel::saveCurrentPdfToDownloads,
                    onDismiss = viewModel::closePdfPreview
                )
            }

            if (state.isGeneratingPdf) {
                Surface(
                    color = MaterialTheme.colorScheme.scrim.copy(alpha = 0.45f),
                    modifier = Modifier.fillMaxSize()
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                    }
                }
            }

            // Floating In-App Notification Toast Banner at top
            FloatingToastBanner(
                toast = state.toastBanner,
                onDismiss = viewModel::dismissToast,
                modifier = Modifier.align(Alignment.TopCenter)
            )
        }
    }
}
