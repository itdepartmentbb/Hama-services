package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.Archive
import androidx.compose.material.icons.filled.Elderly
import androidx.compose.material.icons.filled.Inbox
import androidx.compose.material.icons.filled.LockReset
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.data.local.entity.DepartmentEntity
import com.example.data.local.entity.EmployeeEntity
import com.example.data.local.entity.LeaveRequestEntity
import com.example.domain.model.HrRulesEngine
import com.example.domain.model.RequestStatus
import com.example.domain.model.RequestType
import com.example.ui.components.DirectorateTopBar
import com.example.ui.components.RejectionReasonDialog
import com.example.ui.components.RequestSummaryCard
import com.example.ui.components.RetirementEmployeeCard
import com.example.ui.theme.BurgundyAlert
import com.example.ui.theme.BurgundyAlertBg
import com.example.ui.theme.BurgundyAlertBorder
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.ForestText
import com.example.ui.theme.NavBarSurface
import com.example.ui.theme.TurquoiseSecondary
import com.example.ui.theme.WheatAccent
import com.example.ui.theme.WheatBorder
import com.example.ui.theme.WheatDark
import com.example.ui.theme.WheatLight
import com.example.ui.viewmodel.HrUiState

@Composable
fun DepartmentWorkspace(
    state: HrUiState,
    onToggleSound: () -> Unit,
    onOpenNotifications: () -> Unit,
    onSyncNow: () -> Unit,
    onApproveRequest: (String) -> Unit,
    onRejectRequest: (String, String) -> Unit,
    onOpenPdfReceipt: (LeaveRequestEntity) -> Unit,
    onChangePassword: (String, String, () -> Unit) -> Unit,
    onLogout: () -> Unit
) {
    var currentTab by remember { mutableIntStateOf(0) }
    var rejectingRequestId by remember { mutableStateOf<String?>(null) }

    val session = state.session ?: return
    val department = state.departments.find { it.id == session.departmentId } ?: return
    val deptEmployees = remember(state.employees, department.id) {
        state.employees.filter { it.departmentId == department.id }
    }
    val deptRequests = remember(state.requests, department.id) {
        state.requests.filter { it.departmentId == department.id }
    }
    val unreadCount = state.notifications.count { !it.isRead }

    Scaffold(
        topBar = {
            DirectorateTopBar(
                roleLabel = "قسم ${department.name}",
                isOnline = state.isOnline,
                pendingSyncCount = state.pendingSyncCount,
                unreadNotifications = unreadCount,
                soundEnabled = state.settings.soundEnabled,
                onToggleSound = onToggleSound,
                onOpenNotifications = onOpenNotifications,
                onSyncNowClick = onSyncNow
            )
        },
        bottomBar = {
            NavigationBar(containerColor = NavBarSurface) {
                NavigationBarItem(
                    selected = currentTab == 0,
                    onClick = { currentTab = 0 },
                    icon = { Icon(Icons.Default.Inbox, contentDescription = "طلبات القسم") },
                    label = { Text("الطلبات") },
                    modifier = Modifier.testTag("dept_tab_incoming")
                )
                NavigationBarItem(
                    selected = currentTab == 1,
                    onClick = { currentTab = 1 },
                    icon = { Icon(Icons.Default.Elderly, contentDescription = "التقاعد والخدمة") },
                    label = { Text("التقاعد") },
                    modifier = Modifier.testTag("dept_tab_retirement")
                )
                NavigationBarItem(
                    selected = currentTab == 2,
                    onClick = { currentTab = 2 },
                    icon = { Icon(Icons.Default.Archive, contentDescription = "سجل القسم") },
                    label = { Text("السجل") },
                    modifier = Modifier.testTag("dept_tab_archive")
                )
                NavigationBarItem(
                    selected = currentTab == 3,
                    onClick = { currentTab = 3 },
                    icon = { Icon(Icons.Default.Settings, contentDescription = "إعدادات القسم") },
                    label = { Text("الإعدادات") },
                    modifier = Modifier.testTag("dept_tab_settings")
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (currentTab) {
                0 -> DepartmentIncomingTab(
                    department = department,
                    deptEmployees = deptEmployees,
                    deptRequests = deptRequests,
                    onApprove = onApproveRequest,
                    onRejectClick = { rejectingRequestId = it }
                )
                1 -> DepartmentRetirementTab(
                    department = department,
                    deptEmployees = deptEmployees,
                    retirementAlertYears = state.settings.retirementAlertYears
                )
                2 -> DepartmentArchiveTab(
                    deptRequests = deptRequests,
                    onOpenPdfReceipt = onOpenPdfReceipt
                )
                3 -> DepartmentSettingsTab(
                    department = department,
                    employeeCount = deptEmployees.size,
                    onChangePassword = onChangePassword,
                    onLogout = onLogout
                )
            }
        }
    }

    rejectingRequestId?.let { reqId ->
        RejectionReasonDialog(
            title = "رفض الطلب من رئيس القسم",
            onDismiss = { rejectingRequestId = null },
            onConfirm = { reason ->
                onRejectRequest(reqId, reason)
                rejectingRequestId = null
            }
        )
    }
}

@Composable
private fun DepartmentIncomingTab(
    department: DepartmentEntity,
    deptEmployees: List<EmployeeEntity>,
    deptRequests: List<LeaveRequestEntity>,
    onApprove: (String) -> Unit,
    onRejectClick: (String) -> Unit
) {
    val today = remember { HrRulesEngine.todayIso() }
    val pendingList = remember(deptRequests) {
        deptRequests.filter { it.status == RequestStatus.PENDING_DEPT.name }
    }

    // Daily presence summary
    val onLeaveToday = remember(deptRequests, today) {
        deptRequests.count { req ->
            req.status == RequestStatus.FINAL_APPROVED.name &&
                req.type in listOf(
                    RequestType.DAILY_LEAVE.name,
                    RequestType.MEDICAL_REPORT.name,
                    RequestType.SPECIAL_LEAVE.name
                ) &&
                HrRulesEngine.datesOverlap(req.startDateIso, req.endDateIso, today, today)
        }
    }
    val onMissionToday = remember(deptRequests, today) {
        deptRequests.count { req ->
            req.status == RequestStatus.FINAL_APPROVED.name &&
                req.type in listOf(RequestType.INDIVIDUAL_MISSION.name, RequestType.GROUP_MISSION.name) &&
                HrRulesEngine.datesOverlap(req.startDateIso, req.endDateIso, today, today)
        }
    }
    val presentToday = (deptEmployees.size - onLeaveToday - onMissionToday).coerceAtLeast(0)

    // Smart Overlap / Pressure Alert detection
    val overlapAlert = remember(deptRequests) {
        val activeLeaves = deptRequests.filter {
            it.type in listOf(RequestType.DAILY_LEAVE.name, RequestType.MEDICAL_REPORT.name, RequestType.SPECIAL_LEAVE.name) &&
                it.status in listOf(RequestStatus.PENDING_DEPT.name, RequestStatus.DEPT_APPROVED.name, RequestStatus.FINAL_APPROVED.name)
        }
        var foundDate: String? = null
        var maxConcurrent = 0
        for (i in activeLeaves.indices) {
            val a = activeLeaves[i]
            val overlappingEmployees = mutableSetOf(a.employeeId)
            for (j in activeLeaves.indices) {
                if (i != j) {
                    val b = activeLeaves[j]
                    if (HrRulesEngine.datesOverlap(a.startDateIso, a.endDateIso, b.startDateIso, b.endDateIso)) {
                        overlappingEmployees.add(b.employeeId)
                    }
                }
            }
            if (overlappingEmployees.size >= 2 && overlappingEmployees.size > maxConcurrent) {
                maxConcurrent = overlappingEmployees.size
                foundDate = a.startDateIso
            }
        }
        if (maxConcurrent >= 2 && foundDate != null) {
            "تنبيه: يوجد $maxConcurrent موظفين من قسم ${department.name} في إجازة بنفس التاريخ ($foundDate)"
        } else null
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        // Daily Dept Summary Card
        item {
            Card(
                shape = MaterialTheme.shapes.medium,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, WheatBorder)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = "ملخص الحضور اليومي — ${department.name}",
                        style = MaterialTheme.typography.titleMedium,
                        color = EmeraldPrimary
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        DeptMiniKpi("مداومون", presentToday.toString(), EmeraldPrimary, Modifier.weight(1f))
                        DeptMiniKpi("مجازون", onLeaveToday.toString(), WheatDark, Modifier.weight(1f))
                        DeptMiniKpi("مهمات", onMissionToday.toString(), TurquoiseSecondary, Modifier.weight(1f))
                    }
                }
            }
        }

        // Smart Pressure Alert (Burgundy exclusively for alerts!)
        if (overlapAlert != null) {
            item {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = BurgundyAlertBg,
                    border = BorderStroke(1.dp, BurgundyAlertBorder)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.WarningAmber, contentDescription = null, tint = BurgundyAlert)
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = overlapAlert,
                            style = MaterialTheme.typography.bodyMedium,
                            color = BurgundyAlert,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }

        item {
            Text(
                text = "طلبات القسم الواردة (${pendingList.size})",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground
            )
        }

        if (pendingList.isEmpty()) {
            item {
                Card(
                    shape = MaterialTheme.shapes.medium,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Text(
                        text = "لا توجد طلبات واردة بانتظار موافقة رئيس القسم حالياً.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp)
                    )
                }
            }
        } else {
            items(pendingList, key = { it.id }) { req ->
                RequestSummaryCard(
                    request = req,
                    showEmployeeHeader = true,
                    canApproveReject = true,
                    onApprove = { onApprove(req.id) },
                    onReject = { onRejectClick(req.id) }
                )
            }
        }
    }
}

@Composable
private fun DeptMiniKpi(label: String, count: String, color: Color, modifier: Modifier = Modifier) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = color.copy(alpha = 0.1f),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(count, style = MaterialTheme.typography.titleLarge, color = color, fontWeight = FontWeight.Bold)
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurface)
        }
    }
}

@Composable
private fun DepartmentRetirementTab(
    department: DepartmentEntity,
    deptEmployees: List<EmployeeEntity>,
    retirementAlertYears: Int
) {
    val retiringEmployees = remember(deptEmployees, retirementAlertYears) {
        deptEmployees.filter {
            HrRulesEngine.calculateServiceDuration(it.hireDateIso).years >= retirementAlertYears
        }.sortedByDescending {
            HrRulesEngine.calculateServiceDuration(it.hireDateIso).years
        }
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            Card(
                shape = MaterialTheme.shapes.medium,
                colors = CardDefaults.cardColors(containerColor = EmeraldPrimary),
                border = BorderStroke(1.dp, WheatAccent)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "لوحة التقاعد والخدمة — ${department.name}",
                        style = MaterialTheme.typography.titleLarge,
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "عدد الموظفين الذين تجاوزت خدمتهم $retirementAlertYears سنة: ${retiringEmployees.size} موظف",
                        style = MaterialTheme.typography.bodyMedium,
                        color = WheatLight
                    )
                }
            }
        }

        if (retiringEmployees.isEmpty()) {
            item {
                Text(
                    text = "لا يوجد موظفون في هذا القسم تجاوزوا $retirementAlertYears سنة خدمة.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(16.dp)
                )
            }
        } else {
            items(retiringEmployees, key = { it.id }) { emp ->
                RetirementEmployeeCard(
                    employee = emp,
                    departmentName = department.name,
                    retirementAlertYears = retirementAlertYears
                )
            }
        }
    }
}

@Composable
private fun DepartmentArchiveTab(
    deptRequests: List<LeaveRequestEntity>,
    onOpenPdfReceipt: (LeaveRequestEntity) -> Unit
) {
    var statusFilter by remember { mutableStateOf("ALL") }
    val filtered = remember(deptRequests, statusFilter) {
        when (statusFilter) {
            "APPROVED" -> deptRequests.filter { it.status == RequestStatus.FINAL_APPROVED.name }
            "DEPT_APPROVED" -> deptRequests.filter { it.status == RequestStatus.DEPT_APPROVED.name }
            "REJECTED" -> deptRequests.filter {
                it.status == RequestStatus.REJECTED_DEPT.name || it.status == RequestStatus.REJECTED_MANAGER.name
            }
            else -> deptRequests
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterChip(selected = statusFilter == "ALL", onClick = { statusFilter = "ALL" }, label = { Text("الكل (${deptRequests.size})") })
            FilterChip(selected = statusFilter == "APPROVED", onClick = { statusFilter = "APPROVED" }, label = { Text("المعتمد نهائياً") })
            FilterChip(selected = statusFilter == "DEPT_APPROVED", onClick = { statusFilter = "DEPT_APPROVED" }, label = { Text("بانتظار المدير") })
            FilterChip(selected = statusFilter == "REJECTED", onClick = { statusFilter = "REJECTED" }, label = { Text("المرفوض") })
        }

        LazyColumn(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items(filtered, key = { it.id }) { req ->
                RequestSummaryCard(
                    request = req,
                    showEmployeeHeader = true,
                    canPdf = req.status == RequestStatus.FINAL_APPROVED.name,
                    onPdfClick = { onOpenPdfReceipt(req) }
                )
            }
        }
    }
}

@Composable
private fun DepartmentSettingsTab(
    department: DepartmentEntity,
    employeeCount: Int,
    onChangePassword: (String, String, () -> Unit) -> Unit,
    onLogout: () -> Unit
) {
    var currentPass by remember { mutableStateOf("") }
    var newPass by remember { mutableStateOf("") }
    var confirmPass by remember { mutableStateOf("") }
    var localError by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Card(
            shape = MaterialTheme.shapes.medium,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, WheatBorder)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("بيانات حساب القسم المشترك", style = MaterialTheme.typography.titleLarge, color = EmeraldPrimary)
                Text("القسم: ${department.name} (${department.code})", style = MaterialTheme.typography.bodyMedium, color = ForestText)
                Text("رئيس القسم: ${department.headName}", style = MaterialTheme.typography.bodyMedium, color = ForestText)
                Text("معاون رئيس القسم: ${department.assistantName}", style = MaterialTheme.typography.bodyMedium, color = ForestText)
                Text("اسم المستخدم: ${department.username}", style = MaterialTheme.typography.bodyMedium, color = ForestText)
                Text("عدد الكوادر المسجلين: $employeeCount موظف", style = MaterialTheme.typography.bodyMedium, color = ForestText)
            }
        }

        Card(
            shape = MaterialTheme.shapes.medium,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, WheatBorder)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.LockReset, contentDescription = null, tint = TurquoiseSecondary)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("تغيير كلمة المرور", style = MaterialTheme.typography.titleMedium, color = EmeraldPrimary)
                }

                OutlinedTextField(
                    value = currentPass,
                    onValueChange = { currentPass = it; localError = null },
                    label = { Text("كلمة المرور الحالية") },
                    visualTransformation = PasswordVisualTransformation(),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("dept_current_pass")
                )
                OutlinedTextField(
                    value = newPass,
                    onValueChange = { newPass = it; localError = null },
                    label = { Text("كلمة المرور الجديدة") },
                    visualTransformation = PasswordVisualTransformation(),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("dept_new_pass")
                )
                OutlinedTextField(
                    value = confirmPass,
                    onValueChange = { confirmPass = it; localError = null },
                    label = { Text("تأكيد كلمة المرور الجديدة") },
                    visualTransformation = PasswordVisualTransformation(),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("dept_confirm_pass")
                )

                if (localError != null) {
                    Surface(shape = RoundedCornerShape(10.dp), color = BurgundyAlertBg) {
                        Text(
                            text = localError!!,
                            style = MaterialTheme.typography.bodySmall,
                            color = BurgundyAlert,
                            modifier = Modifier.fillMaxWidth().padding(10.dp)
                        )
                    }
                }

                Button(
                    onClick = {
                        if (newPass != confirmPass) {
                            localError = "تأكيد كلمة المرور غير مطابق"
                        } else {
                            onChangePassword(currentPass, newPass) {
                                currentPass = ""
                                newPass = ""
                                confirmPass = ""
                            }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .testTag("dept_change_password_button")
                ) {
                    Text("حفظ كلمة المرور الجديدة")
                }
            }
        }

        OutlinedButton(
            onClick = onLogout,
            colors = ButtonDefaults.outlinedButtonColors(contentColor = BurgundyAlert),
            border = BorderStroke(1.dp, BurgundyAlert),
            modifier = Modifier
                .fillMaxWidth()
                .minimumInteractiveComponentSize()
                .testTag("dept_logout_button")
        ) {
            Icon(Icons.AutoMirrored.Filled.ExitToApp, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("تسجيل الخروج")
        }
    }
}
