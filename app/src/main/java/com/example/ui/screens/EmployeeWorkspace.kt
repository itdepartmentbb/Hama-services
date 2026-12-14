package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.BeachAccess
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material.icons.filled.WorkOutline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.local.entity.DepartmentEntity
import com.example.data.local.entity.EmployeeEntity
import com.example.data.local.entity.LeaveRequestEntity
import com.example.domain.model.AppConstants
import com.example.domain.model.HrRulesEngine
import com.example.domain.model.RequestStatus
import com.example.domain.model.RequestType
import com.example.domain.model.SpecialLeaveSubtype
import com.example.ui.components.DatePickerField
import com.example.ui.components.DirectorateTopBar
import com.example.ui.components.RequestSummaryCard
import com.example.ui.components.requestTypeIcon
import com.example.ui.theme.BurgundyAlert
import com.example.ui.theme.BurgundyAlertBg
import com.example.ui.theme.BurgundyAlertBorder
import com.example.ui.theme.EmeraldDark
import com.example.ui.theme.EmeraldLight
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.ForestText
import com.example.ui.theme.ForestTextMuted
import com.example.ui.theme.NavBarSurface
import com.example.ui.theme.TurquoiseContainer
import com.example.ui.theme.TurquoiseSecondary
import com.example.ui.theme.WheatAccent
import com.example.ui.theme.WheatBorder
import com.example.ui.theme.WheatDark
import com.example.ui.theme.WheatLight
import com.example.ui.viewmodel.HrUiState

@Composable
fun EmployeeWorkspace(
    state: HrUiState,
    onToggleSound: () -> Unit,
    onOpenNotifications: () -> Unit,
    onSyncNow: () -> Unit,
    onLogout: () -> Unit,
    onSubmitRequest: (
        type: RequestType,
        startDateIso: String,
        endDateIso: String,
        hoursCount: Double,
        startTime: String?,
        endTime: String?,
        destination: String?,
        missionReason: String?,
        participantIds: List<String>,
        medicalReportNumber: String?,
        medicalAuthority: String?,
        specialSubtype: SpecialLeaveSubtype?,
        specialOtherNote: String?,
        notes: String,
        onSuccess: () -> Unit
    ) -> Unit,
    onCancelRequest: (String) -> Unit,
    onOpenPdfReceipt: (LeaveRequestEntity) -> Unit
) {
    var currentTab by remember { mutableIntStateOf(0) }
    var preselectedRequestType by remember { mutableStateOf(RequestType.DAILY_LEAVE) }

    val session = state.session ?: return
    val employee = state.employees.find { it.id == session.employeeId } ?: return
    val department = state.departments.find { it.id == employee.departmentId }

    val myRequests = remember(state.requests, employee.id) {
        state.requests.filter { req ->
            req.employeeId == employee.id ||
                (req.participantIdsCsv?.split(",")?.map { it.trim() }?.contains(employee.id) == true)
        }
    }
    val unreadCount = state.notifications.count { !it.isRead }

    Scaffold(
        topBar = {
            DirectorateTopBar(
                roleLabel = "بوابة الموظف",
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
                    icon = { Icon(Icons.Default.Home, contentDescription = "الرئيسية") },
                    label = { Text("الرئيسية") },
                    modifier = Modifier.testTag("emp_tab_home")
                )
                NavigationBarItem(
                    selected = currentTab == 1,
                    onClick = { currentTab = 1 },
                    icon = { Icon(Icons.Default.AddCircle, contentDescription = "طلب جديد") },
                    label = { Text("طلب جديد") },
                    modifier = Modifier.testTag("emp_tab_new_request")
                )
                NavigationBarItem(
                    selected = currentTab == 2,
                    onClick = { currentTab = 2 },
                    icon = { Icon(Icons.Default.History, contentDescription = "سجل طلباتي") },
                    label = { Text("سجل طلباتي") },
                    modifier = Modifier.testTag("emp_tab_history")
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
                0 -> EmployeeHomeTab(
                    employee = employee,
                    department = department,
                    myRequests = myRequests,
                    onQuickNewRequest = { reqType ->
                        preselectedRequestType = reqType
                        currentTab = 1
                    },
                    onOpenHistory = { currentTab = 2 },
                    onOpenPdfReceipt = onOpenPdfReceipt,
                    onLogout = onLogout
                )
                1 -> EmployeeNewRequestTab(
                    employee = employee,
                    allEmployees = state.employees,
                    existingRequests = myRequests,
                    initialType = preselectedRequestType,
                    isSubmitting = state.isSubmittingRequest,
                    isOnline = state.isOnline,
                    onSubmitRequest = { type, start, end, hrs, sTime, eTime, dest, reason, parts, medNum, medAuth, sub, otherNote, notes ->
                        onSubmitRequest(
                            type, start, end, hrs, sTime, eTime, dest, reason, parts, medNum, medAuth, sub, otherNote, notes
                        ) {
                            currentTab = 2
                        }
                    }
                )
                2 -> EmployeeHistoryTab(
                    employeeId = employee.id,
                    myRequests = myRequests,
                    onCancelRequest = onCancelRequest,
                    onOpenPdfReceipt = onOpenPdfReceipt
                )
            }
        }
    }
}

@Composable
private fun EmployeeHomeTab(
    employee: EmployeeEntity,
    department: DepartmentEntity?,
    myRequests: List<LeaveRequestEntity>,
    onQuickNewRequest: (RequestType) -> Unit,
    onOpenHistory: () -> Unit,
    onOpenPdfReceipt: (LeaveRequestEntity) -> Unit,
    onLogout: () -> Unit
) {
    val serviceDuration = remember(employee.hireDateIso) {
        HrRulesEngine.calculateServiceDuration(employee.hireDateIso)
    }
    val annualEntitlement = HrRulesEngine.annualLeaveEntitlement(serviceDuration.years)
    val annualRemaining = (annualEntitlement - employee.annualDaysUsed).coerceAtLeast(0)
    val hourlyRemaining = (AppConstants.MAX_HOURLY_PER_MONTH - employee.monthlyHoursUsed).coerceAtLeast(0.0)
    val latestRequest = myRequests.firstOrNull()

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        // Welcome Card
        item {
            Card(
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = Color.Transparent),
                border = BorderStroke(1.dp, WheatAccent),
                elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.linearGradient(
                                listOf(EmeraldDark, EmeraldPrimary, EmeraldLight)
                            )
                        )
                        .padding(18.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "مرحباً، ${employee.fullName}",
                                style = MaterialTheme.typography.headlineSmall,
                                color = Color.White
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "${employee.jobTitle} • قسم ${department?.name ?: ""}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = WheatLight
                            )
                        }
                        TextButton(
                            onClick = onLogout,
                            colors = ButtonDefaults.textButtonColors(contentColor = WheatLight),
                            modifier = Modifier.testTag("employee_logout_button")
                        ) {
                            Icon(Icons.AutoMirrored.Filled.ExitToApp, contentDescription = "تسجيل الخروج", modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("خروج")
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color(0x24FFFFFF),
                        border = BorderStroke(1.dp, WheatAccent.copy(alpha = 0.45f))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "الخدمة: ${HrRulesEngine.formatArabicServiceSummary(serviceDuration)}",
                                style = MaterialTheme.typography.labelLarge,
                                color = WheatLight
                            )
                            Text(
                                text = "الاستحقاق السنوي: $annualEntitlement يوم",
                                style = MaterialTheme.typography.labelMedium,
                                color = Color.White
                            )
                        }
                    }
                }
            }
        }

        // 3 Balance Cards (matching mockup layout)
        item {
            Text(
                text = "أرصدة الإجازات والساعيات",
                style = MaterialTheme.typography.titleLarge,
                color = ForestText
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                BalanceStatCard(
                    title = "الإجازات السنوية المتبقية",
                    value = "$annualRemaining / $annualEntitlement يوم",
                    progress = (annualRemaining.toFloat() / annualEntitlement.coerceAtLeast(1).toFloat()).coerceIn(0f, 1f),
                    icon = Icons.Default.BeachAccess,
                    accent = EmeraldPrimary,
                    modifier = Modifier.weight(1f)
                )
                BalanceStatCard(
                    title = "رصيد الساعيات المتبقي",
                    value = "$hourlyRemaining / ${AppConstants.MAX_HOURLY_PER_MONTH.toInt()} ساعات",
                    progress = (hourlyRemaining.toFloat() / AppConstants.MAX_HOURLY_PER_MONTH.toFloat()).coerceIn(0f, 1f),
                    icon = Icons.Default.Schedule,
                    accent = TurquoiseSecondary,
                    modifier = Modifier.weight(1f)
                )
                BalanceStatCard(
                    title = "المهمات المنفذة",
                    value = "${employee.missionsCompleted} مهمات",
                    progress = (employee.missionsCompleted.toFloat() / 10f).coerceIn(0.15f, 1f),
                    icon = Icons.Default.WorkOutline,
                    accent = WheatDark,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Quick Shortcuts (3 clean white cards matching mockup)
        item {
            Text(
                text = "اختصارات سريعة",
                style = MaterialTheme.typography.titleLarge,
                color = ForestText
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                QuickRequestButton("طلب إجازة يومية", RequestType.DAILY_LEAVE, Modifier.weight(1f)) {
                    onQuickNewRequest(RequestType.DAILY_LEAVE)
                }
                QuickRequestButton("طلب إجازة ساعية", RequestType.HOURLY_LEAVE, Modifier.weight(1f)) {
                    onQuickNewRequest(RequestType.HOURLY_LEAVE)
                }
                QuickRequestButton("طلب مهمة عمل", RequestType.INDIVIDUAL_MISSION, Modifier.weight(1f)) {
                    onQuickNewRequest(RequestType.INDIVIDUAL_MISSION)
                }
            }
        }

        // Latest Request Card
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "آخر طلب مقدم",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )
                TextButton(onClick = onOpenHistory) {
                    Text("عرض الكل (${myRequests.size})")
                }
            }
        }

        if (latestRequest != null) {
            item {
                val isFinal = latestRequest.status == RequestStatus.FINAL_APPROVED.name
                RequestSummaryCard(
                    request = latestRequest,
                    showEmployeeHeader = false,
                    canPdf = isFinal,
                    onPdfClick = { onOpenPdfReceipt(latestRequest) }
                )
            }
        } else {
            item {
                Text(
                    text = "لم تقم بتقديم أي طلبات بعد.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun BalanceStatCard(
    title: String,
    value: String,
    progress: Float,
    icon: ImageVector,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Card(
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, WheatBorder),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(TurquoiseContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = title, tint = TurquoiseSecondary, modifier = Modifier.size(20.dp))
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall,
                color = ForestTextMuted,
                maxLines = 2
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleSmall,
                color = ForestText,
                fontWeight = FontWeight.Bold,
                maxLines = 1
            )
            Spacer(modifier = Modifier.height(8.dp))
            androidx.compose.material3.LinearProgressIndicator(
                progress = { progress },
                color = accent,
                trackColor = MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp)
                    .clip(RoundedCornerShape(4.dp))
            )
        }
    }
}

@Composable
private fun QuickRequestButton(
    label: String,
    type: RequestType,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Card(
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, WheatBorder),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clip(MaterialTheme.shapes.medium)
            .clickable(onClick = onClick)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(TurquoiseContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(requestTypeIcon(type), contentDescription = label, tint = TurquoiseSecondary, modifier = Modifier.size(20.dp))
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = ForestText,
                fontWeight = FontWeight.SemiBold,
                maxLines = 2
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun EmployeeNewRequestTab(
    employee: EmployeeEntity,
    allEmployees: List<EmployeeEntity>,
    existingRequests: List<LeaveRequestEntity>,
    initialType: RequestType,
    isSubmitting: Boolean,
    isOnline: Boolean,
    onSubmitRequest: (
        type: RequestType,
        startDateIso: String,
        endDateIso: String,
        hoursCount: Double,
        startTime: String?,
        endTime: String?,
        destination: String?,
        missionReason: String?,
        participantIds: List<String>,
        medicalReportNumber: String?,
        medicalAuthority: String?,
        specialSubtype: SpecialLeaveSubtype?,
        specialOtherNote: String?,
        notes: String
    ) -> Unit
) {
    var selectedType by remember(initialType) { mutableStateOf(initialType) }
    var startDateIso by remember { mutableStateOf(HrRulesEngine.todayIso()) }
    var endDateIso by remember { mutableStateOf(HrRulesEngine.todayIso()) }
    var hoursText by remember { mutableStateOf("1.5") }
    var startTime by remember { mutableStateOf("09:00") }
    var endTime by remember { mutableStateOf("11:00") }
    var destination by remember { mutableStateOf("") }
    var missionReason by remember { mutableStateOf("") }
    var selectedParticipantIds by remember { mutableStateOf<List<String>>(emptyList()) }
    var participantSearch by remember { mutableStateOf("") }
    var medicalReportNumber by remember { mutableStateOf("") }
    var medicalAuthority by remember { mutableStateOf("") }
    var specialSubtype by remember { mutableStateOf(SpecialLeaveSubtype.UNPAID_SPECIAL) }
    var specialMenuExpanded by remember { mutableStateOf(false) }
    var specialOtherNote by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }

    val serviceDuration = remember(employee.hireDateIso) {
        HrRulesEngine.calculateServiceDuration(employee.hireDateIso)
    }
    val annualEntitlement = HrRulesEngine.annualLeaveEntitlement(serviceDuration.years)
    val annualRemaining = (annualEntitlement - employee.annualDaysUsed).coerceAtLeast(0)
    val hourlyRemaining = (AppConstants.MAX_HOURLY_PER_MONTH - employee.monthlyHoursUsed).coerceAtLeast(0.0)

    val effectiveEndDate = if (selectedType == RequestType.HOURLY_LEAVE) startDateIso else endDateIso
    val calculatedDays = if (selectedType == RequestType.HOURLY_LEAVE) 0 else HrRulesEngine.calculateDaysInclusive(startDateIso, effectiveEndDate)
    val parsedHours = hoursText.toDoubleOrNull() ?: 0.0

    // Real-time duplicate & rule checks
    val fingerprint = HrRulesEngine.buildFingerprint(employee.id, selectedType, startDateIso, effectiveEndDate)
    val isDuplicate = existingRequests.any {
        it.fingerprint == fingerprint &&
            it.status in listOf(
                RequestStatus.PENDING_DEPT.name,
                RequestStatus.DEPT_APPROVED.name,
                RequestStatus.FINAL_APPROVED.name
            )
    }

    val validationError: String? = when {
        isDuplicate -> "هذا الطلب مسجل مسبقاً ولا يمكن تكراره"
        selectedType != RequestType.HOURLY_LEAVE && calculatedDays <= 0 ->
            "تاريخ النهاية يجب أن يكون مساوياً لتاريخ البداية أو بعده"
        selectedType == RequestType.DAILY_LEAVE && calculatedDays > annualRemaining ->
            "المدة ($calculatedDays أيام) تتجاوز رصيد الإجازات السنوية المتبقي ($annualRemaining يوم)"
        selectedType == RequestType.HOURLY_LEAVE && (parsedHours <= 0.0 || parsedHours > AppConstants.MAX_HOURLY_PER_REQUEST) ->
            "الحد الأقصى للإجازة الساعية الواحدة ساعتان (2 ساعة) فقط"
        selectedType == RequestType.HOURLY_LEAVE && parsedHours > hourlyRemaining ->
            "الساعات المطلوبة تتجاوز رصيد الساعيات الشهري المتبقي ($hourlyRemaining ساعة)"
        selectedType == RequestType.INDIVIDUAL_MISSION && (destination.isBlank() || missionReason.isBlank()) ->
            "يرجى إدخال الوجهة وسبب المهمة"
        selectedType == RequestType.GROUP_MISSION && (destination.isBlank() || missionReason.isBlank() || selectedParticipantIds.isEmpty()) ->
            "يرجى إدخال الوجهة والسبب واختيار مشارك واحد على الأقل"
        selectedType == RequestType.MEDICAL_REPORT && (medicalReportNumber.isBlank() || medicalAuthority.isBlank()) ->
            "يرجى إدخال رقم التقرير الطبي والجهة المانحة"
        selectedType == RequestType.SPECIAL_LEAVE && specialSubtype == SpecialLeaveSubtype.OTHER && specialOtherNote.isBlank() ->
            "يرجى كتابة التوضيح للإجازة الخاصة"
        else -> null
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(
            text = "تقديم طلب جديد",
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.primary
        )

        // Request Type Chips
        Text("اختر نوع الطلب:", style = MaterialTheme.typography.titleSmall)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            RequestType.entries.forEach { type ->
                FilterChip(
                    selected = selectedType == type,
                    onClick = { selectedType = type },
                    label = { Text(type.arabicTitle) },
                    leadingIcon = {
                        Icon(requestTypeIcon(type), contentDescription = null, tint = TurquoiseSecondary, modifier = Modifier.size(18.dp))
                    },
                    modifier = Modifier.testTag("type_chip_${type.name}")
                )
            }
        }

        // Balance Summary Strip
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = WheatLight,
            border = BorderStroke(1.dp, WheatBorder)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = when (selectedType) {
                        RequestType.DAILY_LEAVE -> "الرصيد السنوي المتبقي: $annualRemaining يوم"
                        RequestType.HOURLY_LEAVE -> "الرصيد الشهري المتبقي: $hourlyRemaining من 8 ساعات"
                        RequestType.INDIVIDUAL_MISSION, RequestType.GROUP_MISSION -> "المهمات لا تُخصم من رصيد الإجازات"
                        RequestType.MEDICAL_REPORT -> "تُسجل في سجل الإجازات المرضية دون خصم سنوي"
                        RequestType.SPECIAL_LEAVE -> "يخضع لمراجعة رئيس القسم والمدير العام"
                    },
                    style = MaterialTheme.typography.labelLarge,
                    color = WheatDark
                )
            }
        }

        // Dynamic Fields Card
        Card(
            shape = MaterialTheme.shapes.medium,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, WheatBorder)
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    DatePickerField(
                        label = if (selectedType == RequestType.HOURLY_LEAVE) "التاريخ" else "تاريخ البداية",
                        dateIso = startDateIso,
                        onDateSelected = {
                            startDateIso = it
                            if (selectedType == RequestType.HOURLY_LEAVE || endDateIso < it) {
                                endDateIso = it
                            }
                        },
                        modifier = Modifier.weight(1f)
                    )
                    if (selectedType != RequestType.HOURLY_LEAVE) {
                        DatePickerField(
                            label = "تاريخ النهاية",
                            dateIso = endDateIso,
                            onDateSelected = { endDateIso = it },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                if (selectedType != RequestType.HOURLY_LEAVE && calculatedDays > 0) {
                    Text(
                        text = "المدة المحتسبة: $calculatedDays يوم",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                // Hourly Leave Fields
                if (selectedType == RequestType.HOURLY_LEAVE) {
                    OutlinedTextField(
                        value = hoursText,
                        onValueChange = { hoursText = it },
                        label = { Text("عدد الساعات (الحد الأقصى ساعتان 2.0)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("hourly_hours_input")
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedTextField(
                            value = startTime,
                            onValueChange = { startTime = it },
                            label = { Text("وقت الخروج") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = endTime,
                            onValueChange = { endTime = it },
                            label = { Text("وقت العودة") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                // Mission Fields (Individual & Group)
                if (selectedType == RequestType.INDIVIDUAL_MISSION || selectedType == RequestType.GROUP_MISSION) {
                    OutlinedTextField(
                        value = destination,
                        onValueChange = { destination = it },
                        label = { Text("وجهة المهمة *") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("mission_destination_input")
                    )
                    OutlinedTextField(
                        value = missionReason,
                        onValueChange = { missionReason = it },
                        label = { Text("سبب وتفاصيل المهمة *") },
                        minLines = 2,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("mission_reason_input")
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedTextField(
                            value = startTime,
                            onValueChange = { startTime = it },
                            label = { Text("وقت الخروج") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = endTime,
                            onValueChange = { endTime = it },
                            label = { Text("العودة المتوقعة") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                // Group Mission Participants Multi-Picker
                if (selectedType == RequestType.GROUP_MISSION) {
                    Text(
                        text = "المشاركون في المهمة الجماعية (${selectedParticipantIds.size} مختار):",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                    OutlinedTextField(
                        value = participantSearch,
                        onValueChange = { participantSearch = it },
                        label = { Text("بحث عن موظف مشارك...") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    val candidateEmployees = remember(allEmployees, participantSearch, employee.id) {
                        allEmployees.filter {
                            it.id != employee.id &&
                                (participantSearch.isBlank() || it.fullName.contains(participantSearch, ignoreCase = true))
                        }.take(8)
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        candidateEmployees.forEach { cand ->
                            val checked = cand.id in selectedParticipantIds
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable {
                                        selectedParticipantIds = if (checked) {
                                            selectedParticipantIds - cand.id
                                        } else {
                                            selectedParticipantIds + cand.id
                                        }
                                    }
                                    .padding(horizontal = 6.dp, vertical = 4.dp)
                            ) {
                                Checkbox(
                                    checked = checked,
                                    onCheckedChange = null
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "${cand.fullName} (${cand.jobTitle})",
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                        }
                    }
                }

                // Medical Report Fields
                if (selectedType == RequestType.MEDICAL_REPORT) {
                    OutlinedTextField(
                        value = medicalReportNumber,
                        onValueChange = { medicalReportNumber = it },
                        label = { Text("رقم التقرير الطبي *") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("medical_report_number_input")
                    )
                    OutlinedTextField(
                        value = medicalAuthority,
                        onValueChange = { medicalAuthority = it },
                        label = { Text("الجهة الطبية المانحة *") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("medical_authority_input")
                    )
                }

                // Special Leave Subtype Dropdown
                if (selectedType == RequestType.SPECIAL_LEAVE) {
                    ExposedDropdownMenuBox(
                        expanded = specialMenuExpanded,
                        onExpandedChange = { specialMenuExpanded = !specialMenuExpanded }
                    ) {
                        OutlinedTextField(
                            value = specialSubtype.arabicTitle,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("تصنيف الإجازة الخاصة *") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = specialMenuExpanded) },
                            modifier = Modifier
                                .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                                .fillMaxWidth()
                        )
                        ExposedDropdownMenu(
                            expanded = specialMenuExpanded,
                            onDismissRequest = { specialMenuExpanded = false }
                        ) {
                            SpecialLeaveSubtype.entries.forEach { sub ->
                                DropdownMenuItem(
                                    text = { Text(sub.arabicTitle) },
                                    onClick = {
                                        specialSubtype = sub
                                        specialMenuExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    if (specialSubtype == SpecialLeaveSubtype.OTHER) {
                        OutlinedTextField(
                            value = specialOtherNote,
                            onValueChange = { specialOtherNote = it },
                            label = { Text("توضيح سبب الإجازة *") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("ملاحظات إضافية (اختياري)") },
                    minLines = 2,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("request_notes_input")
                )
            }
        }

        if (validationError != null) {
            Surface(
                shape = RoundedCornerShape(12.dp),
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
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = validationError,
                        style = MaterialTheme.typography.bodySmall,
                        color = BurgundyAlert
                    )
                }
            }
        }

        Button(
            onClick = {
                onSubmitRequest(
                    selectedType,
                    startDateIso,
                    effectiveEndDate,
                    parsedHours,
                    startTime,
                    endTime,
                    destination,
                    missionReason,
                    selectedParticipantIds,
                    medicalReportNumber,
                    medicalAuthority,
                    if (selectedType == RequestType.SPECIAL_LEAVE) specialSubtype else null,
                    if (selectedType == RequestType.SPECIAL_LEAVE) specialOtherNote else null,
                    notes
                )
            },
            enabled = !isSubmitting && validationError == null,
            colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .testTag("submit_request_button")
        ) {
            Icon(Icons.Default.Send, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = if (isSubmitting) "جارٍ الإرسال..."
                else if (isOnline) "إرسال الطلب لرئيس القسم"
                else "حفظ الطلب محلياً (بانتظار المزامنة)",
                style = MaterialTheme.typography.titleMedium
            )
        }
    }
}

@Composable
private fun EmployeeHistoryTab(
    employeeId: String,
    myRequests: List<LeaveRequestEntity>,
    onCancelRequest: (String) -> Unit,
    onOpenPdfReceipt: (LeaveRequestEntity) -> Unit
) {
    var statusFilter by remember { mutableStateOf("ALL") }

    val filtered = remember(myRequests, statusFilter) {
        when (statusFilter) {
            "PENDING" -> myRequests.filter {
                it.status == RequestStatus.PENDING_DEPT.name || it.status == RequestStatus.DEPT_APPROVED.name
            }
            "APPROVED" -> myRequests.filter { it.status == RequestStatus.FINAL_APPROVED.name }
            "REJECTED" -> myRequests.filter {
                it.status == RequestStatus.REJECTED_DEPT.name ||
                    it.status == RequestStatus.REJECTED_MANAGER.name ||
                    it.status == RequestStatus.CANCELLED.name
            }
            else -> myRequests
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
            FilterChip(
                selected = statusFilter == "ALL",
                onClick = { statusFilter = "ALL" },
                label = { Text("الكل (${myRequests.size})") }
            )
            FilterChip(
                selected = statusFilter == "PENDING",
                onClick = { statusFilter = "PENDING" },
                label = { Text("قيد المتابعة") }
            )
            FilterChip(
                selected = statusFilter == "APPROVED",
                onClick = { statusFilter = "APPROVED" },
                label = { Text("المعتمدة نهائياً") }
            )
            FilterChip(
                selected = statusFilter == "REJECTED",
                onClick = { statusFilter = "REJECTED" },
                label = { Text("المرفوضة/الملغاة") }
            )
        }

        if (filtered.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "لا توجد طلبات مطابقة للفلتر المحدد",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(filtered, key = { it.id }) { req ->
                    val canCancel = req.employeeId == employeeId && req.status == RequestStatus.PENDING_DEPT.name
                    val canPdf = req.status == RequestStatus.FINAL_APPROVED.name
                    RequestSummaryCard(
                        request = req,
                        showEmployeeHeader = false,
                        showCloudBadge = req.isOfflineQueued,
                        canCancel = canCancel,
                        canPdf = canPdf,
                        onCancel = { onCancelRequest(req.id) },
                        onPdfClick = { onOpenPdfReceipt(req) }
                    )
                }
            }
        }
    }
}
