package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.FactCheck
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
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
import androidx.compose.ui.unit.dp
import com.example.data.local.entity.LeaveRequestEntity
import com.example.domain.model.CloudSyncStatus
import com.example.domain.model.HrRulesEngine
import com.example.domain.model.RequestStatus
import com.example.domain.model.RequestType
import com.example.ui.components.DepartmentComparisonChart
import com.example.ui.components.DeptChartMetric
import com.example.ui.components.DirectorateTopBar
import com.example.ui.components.RejectionReasonDialog
import com.example.ui.components.RequestSummaryCard
import com.example.ui.components.RetirementEmployeeCard
import com.example.ui.theme.BurgundyAlert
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
fun ManagerWorkspace(
    state: HrUiState,
    onToggleSound: () -> Unit,
    onOpenNotifications: () -> Unit,
    onSyncNow: () -> Unit,
    onFinalApprove: (String) -> Unit,
    onRejectByManager: (String, String) -> Unit,
    onRetrySingleSync: (LeaveRequestEntity) -> Unit,
    onOpenPdfReceipt: (LeaveRequestEntity) -> Unit,
    onSaveSettings: (String, Int, Boolean) -> Unit,
    onTestCloudConnection: (String) -> Unit,
    onLogout: () -> Unit
) {
    var currentTab by remember { mutableIntStateOf(0) }
    var rejectingRequestId by remember { mutableStateOf<String?>(null) }

    val unreadCount = state.notifications.count { !it.isRead }
    val pendingFinalCount = state.requests.count { it.status == RequestStatus.DEPT_APPROVED.name }

    Scaffold(
        topBar = {
            DirectorateTopBar(
                roleLabel = "مكتب المدير العام",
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
                    icon = { Icon(Icons.Default.Dashboard, contentDescription = "لوحة القيادة") },
                    label = { Text("القيادة") },
                    modifier = Modifier.testTag("mgr_tab_dashboard")
                )
                NavigationBarItem(
                    selected = currentTab == 1,
                    onClick = { currentTab = 1 },
                    icon = { Icon(Icons.Default.FactCheck, contentDescription = "الاعتماد النهائي") },
                    label = {
                        Text(if (pendingFinalCount > 0) "الاعتماد ($pendingFinalCount)" else "الاعتماد")
                    },
                    modifier = Modifier.testTag("mgr_tab_approvals")
                )
                NavigationBarItem(
                    selected = currentTab == 2,
                    onClick = { currentTab = 2 },
                    icon = { Icon(Icons.Default.Inventory2, contentDescription = "الأرشيف والسحابة") },
                    label = { Text("الأرشيف") },
                    modifier = Modifier.testTag("mgr_tab_archive")
                )
                NavigationBarItem(
                    selected = currentTab == 3,
                    onClick = { currentTab = 3 },
                    icon = { Icon(Icons.Default.Settings, contentDescription = "الإعدادات") },
                    label = { Text("الإعدادات") },
                    modifier = Modifier.testTag("mgr_tab_settings")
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
                0 -> ManagerDashboardTab(state = state)
                1 -> ManagerApprovalInboxTab(
                    requests = state.requests,
                    isSyncingCloud = state.isSyncingCloud,
                    onFinalApprove = onFinalApprove,
                    onRejectClick = { rejectingRequestId = it }
                )
                2 -> ManagerArchiveCloudTab(
                    state = state,
                    onRetrySingleSync = onRetrySingleSync,
                    onSyncAll = onSyncNow,
                    onOpenPdfReceipt = onOpenPdfReceipt
                )
                3 -> ManagerSettingsTab(
                    state = state,
                    onSaveSettings = onSaveSettings,
                    onTestCloudConnection = onTestCloudConnection,
                    onLogout = onLogout
                )
            }
        }
    }

    rejectingRequestId?.let { reqId ->
        RejectionReasonDialog(
            title = "رفض الطلب من المدير العام",
            onDismiss = { rejectingRequestId = null },
            onConfirm = { reason ->
                onRejectByManager(reqId, reason)
                rejectingRequestId = null
            }
        )
    }
}

@Composable
private fun ManagerDashboardTab(state: HrUiState) {
    val today = remember { HrRulesEngine.todayIso() }
    var chartDeptFilter by remember { mutableStateOf("ALL") }
    var chartMonthFilter by remember { mutableStateOf("ALL") }
    var retirementDeptFilter by remember { mutableStateOf("ALL") }

    val totalEmployees = state.employees.size
    val onLeaveToday = remember(state.requests, today) {
        state.requests.count {
            it.status == RequestStatus.FINAL_APPROVED.name &&
                it.type in listOf(
                    RequestType.DAILY_LEAVE.name,
                    RequestType.MEDICAL_REPORT.name,
                    RequestType.SPECIAL_LEAVE.name
                ) &&
                HrRulesEngine.datesOverlap(it.startDateIso, it.endDateIso, today, today)
        }
    }
    val onMissionToday = remember(state.requests, today) {
        state.requests.count {
            it.status == RequestStatus.FINAL_APPROVED.name &&
                it.type in listOf(RequestType.INDIVIDUAL_MISSION.name, RequestType.GROUP_MISSION.name) &&
                HrRulesEngine.datesOverlap(it.startDateIso, it.endDateIso, today, today)
        }
    }
    val activeHourlyCount = remember(state.requests, today) {
        state.requests.count {
            it.type == RequestType.HOURLY_LEAVE.name &&
                it.startDateIso == today &&
                it.status in listOf(RequestStatus.PENDING_DEPT.name, RequestStatus.DEPT_APPROVED.name, RequestStatus.FINAL_APPROVED.name)
        }
    }
    val presentToday = (totalEmployees - onLeaveToday - onMissionToday).coerceAtLeast(0)

    // Chart data with month & department filters
    val availableMonths = remember(state.requests) {
        state.requests.mapNotNull { it.startDateIso.takeIf { d -> d.length >= 7 }?.substring(0, 7) }
            .distinct()
            .sortedDescending()
    }
    val chartMetrics = remember(state.departments, state.requests, chartDeptFilter, chartMonthFilter) {
        val targetDepts = if (chartDeptFilter == "ALL") state.departments
        else state.departments.filter { it.id == chartDeptFilter }

        targetDepts.map { dept ->
            val deptReqs = state.requests.filter { req ->
                req.departmentId == dept.id &&
                    req.status != RequestStatus.CANCELLED.name &&
                    (chartMonthFilter == "ALL" || req.startDateIso.startsWith(chartMonthFilter))
            }
            DeptChartMetric(
                departmentId = dept.id,
                departmentName = dept.name,
                dailyLeavesCount = deptReqs.count { it.type == RequestType.DAILY_LEAVE.name },
                hourlyLeavesCount = deptReqs.count { it.type == RequestType.HOURLY_LEAVE.name },
                missionsCount = deptReqs.count {
                    it.type == RequestType.INDIVIDUAL_MISSION.name || it.type == RequestType.GROUP_MISSION.name
                }
            )
        }
    }

    // Directorate-wide retirement watch
    val deptNameMap = remember(state.departments) { state.departments.associate { it.id to it.name } }
    val allRetiring = remember(state.employees, state.settings.retirementAlertYears) {
        state.employees.filter {
            HrRulesEngine.calculateServiceDuration(it.hireDateIso).years >= state.settings.retirementAlertYears
        }.sortedByDescending {
            HrRulesEngine.calculateServiceDuration(it.hireDateIso).years
        }
    }
    val filteredRetiring = remember(allRetiring, retirementDeptFilter) {
        if (retirementDeptFilter == "ALL") allRetiring
        else allRetiring.filter { it.departmentId == retirementDeptFilter }
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        // KPIs Header
        item {
            Text(
                text = "مؤشرات الأداء الفورية (KPIs)",
                style = MaterialTheme.typography.titleLarge,
                color = EmeraldPrimary
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ManagerKpiBox("إجمالي الموظفين", totalEmployees.toString(), EmeraldPrimary, Modifier.weight(1f))
                ManagerKpiBox("المداومون اليوم", presentToday.toString(), EmeraldPrimary, Modifier.weight(1f))
                ManagerKpiBox("المجازون", onLeaveToday.toString(), WheatDark, Modifier.weight(1f))
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ManagerKpiBox("أصحاب المهمات", onMissionToday.toString(), TurquoiseSecondary, Modifier.weight(1f))
                ManagerKpiBox("الساعيات الجارية", activeHourlyCount.toString(), WheatAccent, Modifier.weight(1f))
            }
        }

        // Chart Filters (Month + Department)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "فلترة الإحصائيات حسب الشهر والقسم",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    FilterChip(
                        selected = chartMonthFilter == "ALL",
                        onClick = { chartMonthFilter = "ALL" },
                        label = { Text("كل الأشهر") }
                    )
                    availableMonths.forEach { m ->
                        FilterChip(
                            selected = chartMonthFilter == m,
                            onClick = { chartMonthFilter = m },
                            label = { Text(m) }
                        )
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    FilterChip(
                        selected = chartDeptFilter == "ALL",
                        onClick = { chartDeptFilter = "ALL" },
                        label = { Text("الأقسام العشرة") }
                    )
                    state.departments.forEach { dept ->
                        FilterChip(
                            selected = chartDeptFilter == dept.id,
                            onClick = { chartDeptFilter = dept.id },
                            label = { Text(dept.name) }
                        )
                    }
                }
            }
        }

        // Interactive Canvas Bar Chart
        item {
            DepartmentComparisonChart(metrics = chartMetrics)
        }

        // Directorate Retirement Watch
        item {
            Card(
                shape = MaterialTheme.shapes.medium,
                colors = CardDefaults.cardColors(containerColor = EmeraldPrimary),
                border = BorderStroke(1.dp, WheatAccent)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = "المقتربون للتقاعد على مستوى المديرية (${allRetiring.size})",
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White
                    )
                    Text(
                        text = "الموظفون الذين بلغت خدمتهم ${state.settings.retirementAlertYears} سنة فأكثر عبر الأقسام العشرة",
                        style = MaterialTheme.typography.bodySmall,
                        color = WheatLight
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                FilterChip(
                    selected = retirementDeptFilter == "ALL",
                    onClick = { retirementDeptFilter = "ALL" },
                    label = { Text("الكل (${allRetiring.size})") }
                )
                state.departments.forEach { dept ->
                    val count = allRetiring.count { it.departmentId == dept.id }
                    if (count > 0) {
                        FilterChip(
                            selected = retirementDeptFilter == dept.id,
                            onClick = { retirementDeptFilter = dept.id },
                            label = { Text("${dept.name} ($count)") }
                        )
                    }
                }
            }
        }

        items(filteredRetiring, key = { it.id }) { emp ->
            RetirementEmployeeCard(
                employee = emp,
                departmentName = deptNameMap[emp.departmentId] ?: "",
                retirementAlertYears = state.settings.retirementAlertYears
            )
        }
    }
}

@Composable
private fun ManagerKpiBox(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Card(
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, WheatBorder),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(value, style = MaterialTheme.typography.headlineMedium, color = accent, fontWeight = FontWeight.Bold)
            Text(label, style = MaterialTheme.typography.labelSmall, color = ForestText)
        }
    }
}

@Composable
private fun ManagerApprovalInboxTab(
    requests: List<LeaveRequestEntity>,
    isSyncingCloud: Boolean,
    onFinalApprove: (String) -> Unit,
    onRejectClick: (String) -> Unit
) {
    val inbox = remember(requests) {
        requests.filter { it.status == RequestStatus.DEPT_APPROVED.name }
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            Card(
                shape = MaterialTheme.shapes.medium,
                colors = CardDefaults.cardColors(containerColor = WheatLight),
                border = BorderStroke(1.dp, WheatBorder)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "صندوق الاعتماد النهائي (${inbox.size})",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "التوقيع النهائي يخصم الرصيد ويُرحّل الطلب تلقائياً إلى Google Sheets ويُصدر إيصال PDF.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    if (isSyncingCloud) {
                        CircularProgressIndicator(modifier = Modifier.size(24.dp), strokeWidth = 2.5.dp)
                    }
                }
            }
        }

        if (inbox.isEmpty()) {
            item {
                Card(
                    shape = MaterialTheme.shapes.medium,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Text(
                        text = "لا توجد طلبات موافق عليها من رؤساء الأقسام بانتظار التوقيع النهائي.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.fillMaxWidth().padding(24.dp)
                    )
                }
            }
        } else {
            items(inbox, key = { it.id }) { req ->
                RequestSummaryCard(
                    request = req,
                    showEmployeeHeader = true,
                    canApproveReject = true,
                    onApprove = { onFinalApprove(req.id) },
                    onReject = { onRejectClick(req.id) }
                )
            }
        }
    }
}

@Composable
private fun ManagerArchiveCloudTab(
    state: HrUiState,
    onRetrySingleSync: (LeaveRequestEntity) -> Unit,
    onSyncAll: () -> Unit,
    onOpenPdfReceipt: (LeaveRequestEntity) -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    var deptFilter by remember { mutableStateOf("ALL") }
    var cloudFilter by remember { mutableStateOf("ALL") }

    val filtered = remember(state.requests, searchQuery, deptFilter, cloudFilter) {
        state.requests.filter { req ->
            val matchesSearch = searchQuery.isBlank() ||
                req.employeeName.contains(searchQuery, ignoreCase = true) ||
                req.referenceNumber.contains(searchQuery, ignoreCase = true) ||
                req.departmentName.contains(searchQuery, ignoreCase = true)
            val matchesDept = deptFilter == "ALL" || req.departmentId == deptFilter
            val matchesCloud = when (cloudFilter) {
                "SYNCED" -> req.cloudSyncStatus == CloudSyncStatus.SYNCED.name ||
                    req.cloudSyncStatus == CloudSyncStatus.ALREADY_EXISTS.name
                "PENDING" -> req.isOfflineQueued ||
                    req.cloudSyncStatus == CloudSyncStatus.QUEUED_OFFLINE.name ||
                    req.cloudSyncStatus == CloudSyncStatus.SYNC_FAILED.name
                "FINAL" -> req.status == RequestStatus.FINAL_APPROVED.name
                else -> true
            }
            matchesSearch && matchesDept && matchesCloud
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    label = { Text("بحث بالاسم أو المرجع...") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                Button(
                    onClick = onSyncAll,
                    enabled = !state.isSyncingCloud,
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("sync_all_cloud_button")
                ) {
                    Icon(Icons.Default.CloudSync, contentDescription = "مزامنة السحابة", modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("مزامنة")
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                FilterChip(selected = cloudFilter == "ALL", onClick = { cloudFilter = "ALL" }, label = { Text("الكل (${state.requests.size})") })
                FilterChip(selected = cloudFilter == "FINAL", onClick = { cloudFilter = "FINAL" }, label = { Text("معتمد نهائياً") })
                FilterChip(selected = cloudFilter == "SYNCED", onClick = { cloudFilter = "SYNCED" }, label = { Text("تم الترحيل للسحابة") })
                FilterChip(selected = cloudFilter == "PENDING", onClick = { cloudFilter = "PENDING" }, label = { Text("بانتظار المزامنة/فشل") })
            }

            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                FilterChip(selected = deptFilter == "ALL", onClick = { deptFilter = "ALL" }, label = { Text("كل الأقسام") })
                state.departments.forEach { dept ->
                    FilterChip(
                        selected = deptFilter == dept.id,
                        onClick = { deptFilter = dept.id },
                        label = { Text(dept.name) }
                    )
                }
            }
        }

        LazyColumn(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items(filtered, key = { it.id }) { req ->
                val needsSyncRetry = req.isOfflineQueued ||
                    (req.status == RequestStatus.FINAL_APPROVED.name &&
                        req.cloudSyncStatus in listOf(
                            CloudSyncStatus.QUEUED_OFFLINE.name,
                            CloudSyncStatus.SYNC_FAILED.name
                        ))
                RequestSummaryCard(
                    request = req,
                    showEmployeeHeader = true,
                    showCloudBadge = true,
                    canPdf = req.status == RequestStatus.FINAL_APPROVED.name,
                    canRetryCloudSync = needsSyncRetry,
                    onPdfClick = { onOpenPdfReceipt(req) },
                    onRetrySync = { onRetrySingleSync(req) }
                )
            }
        }
    }
}

@Composable
private fun ManagerSettingsTab(
    state: HrUiState,
    onSaveSettings: (String, Int, Boolean) -> Unit,
    onTestCloudConnection: (String) -> Unit,
    onLogout: () -> Unit
) {
    var urlInput by remember(state.settings.appsScriptUrl) { mutableStateOf(state.settings.appsScriptUrl) }
    var retirementYears by remember(state.settings.retirementAlertYears) { mutableIntStateOf(state.settings.retirementAlertYears) }
    var soundEnabled by remember(state.settings.soundEnabled) { mutableStateOf(state.settings.soundEnabled) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Cloud Integration Card
        Card(
            shape = MaterialTheme.shapes.medium,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, WheatBorder)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.CloudDone, contentDescription = null, tint = TurquoiseSecondary)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("الربط السحابي الحصري مع Google Sheets", style = MaterialTheme.typography.titleMedium, color = EmeraldPrimary)
                }
                Text(
                    text = "أدخل رابط Google Apps Script Web App URL المربوط بملف Google Sheets للترحيل الفوري عند الاعتماد النهائي.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                OutlinedTextField(
                    value = urlInput,
                    onValueChange = { urlInput = it },
                    label = { Text("Google Apps Script Web App URL") },
                    minLines = 2,
                    maxLines = 4,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("apps_script_url_input")
                )

                OutlinedButton(
                    onClick = { onTestCloudConnection(urlInput) },
                    enabled = !state.isTestingCloud,
                    border = BorderStroke(1.dp, WheatBorder),
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .testTag("test_cloud_connection_button")
                ) {
                    if (state.isTestingCloud) {
                        CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("جارٍ اختبار الاتصال بالسحابة...")
                    } else {
                        Icon(Icons.Default.CloudSync, contentDescription = null, tint = TurquoiseSecondary, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("اختبار الاتصال بالسحابة")
                    }
                }

                state.settings.lastCloudTestResult?.let { msg ->
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f)
                    ) {
                        Text(
                            text = "آخر اختبار (${state.settings.lastCloudTestAtIso ?: ""}): $msg",
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.fillMaxWidth().padding(10.dp)
                        )
                    }
                }
            }
        }

        // Retirement Threshold & Notifications Card
        Card(
            shape = MaterialTheme.shapes.medium,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, WheatBorder)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("إعدادات التقاعد والتنبيهات", style = MaterialTheme.typography.titleMedium, color = EmeraldPrimary)

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("عتبة سنوات التنبيه للتقاعد", style = MaterialTheme.typography.bodyMedium)
                        Text("يُدرج الموظف في لوحة التقاعد عند بلوغ هذا الحد", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = { if (retirementYears > 15) retirementYears-- },
                            modifier = Modifier.minimumInteractiveComponentSize()
                        ) {
                            Icon(Icons.Default.Remove, contentDescription = "إنقاص سنة", tint = TurquoiseSecondary)
                        }
                        Text(
                            text = "$retirementYears سنة",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = ForestText
                        )
                        IconButton(
                            onClick = { if (retirementYears < 28) retirementYears++ },
                            modifier = Modifier.minimumInteractiveComponentSize()
                        ) {
                            Icon(Icons.Default.Add, contentDescription = "زيادة سنة", tint = TurquoiseSecondary)
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("صوت الإشعارات الفوري", style = MaterialTheme.typography.bodyMedium)
                    Switch(
                        checked = soundEnabled,
                        onCheckedChange = { soundEnabled = it }
                    )
                }

                Button(
                    onClick = { onSaveSettings(urlInput, retirementYears, soundEnabled) },
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .testTag("save_manager_settings_button")
                ) {
                    Text("حفظ الإعدادات")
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
                .testTag("mgr_logout_button")
        ) {
            Icon(Icons.AutoMirrored.Filled.ExitToApp, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("تسجيل الخروج")
        }
    }
}
