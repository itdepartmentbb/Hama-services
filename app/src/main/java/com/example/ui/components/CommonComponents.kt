package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.DirectionsRun
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.BeachAccess
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.CloudQueue
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.MedicalServices
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Stars
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material.icons.filled.WifiOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.entity.EmployeeEntity
import com.example.data.local.entity.LeaveRequestEntity
import com.example.domain.model.AppConstants
import com.example.domain.model.CloudSyncStatus
import com.example.domain.model.HrRulesEngine
import com.example.domain.model.RequestStatus
import com.example.domain.model.RequestType
import com.example.domain.model.SpecialLeaveSubtype
import com.example.domain.model.ToastBannerMessage
import com.example.ui.theme.BurgundyAlert
import com.example.ui.theme.BurgundyAlertBg
import com.example.ui.theme.BurgundyAlertBorder
import com.example.ui.theme.EmeraldDark
import com.example.ui.theme.EmeraldLight
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.ForestText
import com.example.ui.theme.ForestTextMuted
import com.example.ui.theme.StatusApprovedBg
import com.example.ui.theme.StatusApprovedText
import com.example.ui.theme.StatusCancelledBg
import com.example.ui.theme.StatusCancelledText
import com.example.ui.theme.StatusDeptApprovedBg
import com.example.ui.theme.StatusDeptApprovedText
import com.example.ui.theme.StatusOfflineBg
import com.example.ui.theme.StatusOfflineText
import com.example.ui.theme.StatusPendingBg
import com.example.ui.theme.StatusPendingText
import com.example.ui.theme.StatusRejectedBg
import com.example.ui.theme.StatusRejectedText
import com.example.ui.theme.TurquoiseContainer
import com.example.ui.theme.TurquoiseSecondary
import com.example.ui.theme.WheatAccent
import com.example.ui.theme.WheatBorder
import com.example.ui.theme.WheatDark
import com.example.ui.theme.WheatLight
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun DirectorateTopBar(
    roleLabel: String,
    isOnline: Boolean,
    pendingSyncCount: Int,
    unreadNotifications: Int,
    soundEnabled: Boolean,
    onToggleSound: () -> Unit,
    onOpenNotifications: () -> Unit,
    onSyncNowClick: () -> Unit
) {
    Surface(
        color = EmeraldPrimary,
        shadowElevation = 4.dp
    ) {
        Column(
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.horizontalGradient(
                            listOf(EmeraldDark, EmeraldPrimary)
                        )
                    )
                    .statusBarsPadding()
                    .padding(horizontal = 14.dp, vertical = 10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.ic_syrian_eagle),
                            contentDescription = "شعار الجمهورية العربية السورية - العقاب",
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.size(50.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "الجمهورية العربية السورية",
                                style = MaterialTheme.typography.labelSmall,
                                color = WheatLight,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "مديرية الخدمات الفنية بحماة",
                                style = MaterialTheme.typography.titleMedium,
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "بوابة المهام والإجازات • $roleLabel",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFFDCE7E4),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onToggleSound,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("toggle_sound_button")
                    ) {
                        Icon(
                            imageVector = if (soundEnabled) Icons.AutoMirrored.Filled.VolumeUp else Icons.AutoMirrored.Filled.VolumeOff,
                            contentDescription = if (soundEnabled) "كتم صوت الإشعارات" else "تفعيل صوت الإشعارات",
                            tint = Color(0xFF9DECF3)
                        )
                    }

                    val bellScale by animateFloatAsState(
                        targetValue = if (unreadNotifications > 0) 1.08f else 1f,
                        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                        label = "bell_scale"
                    )
                    IconButton(
                        onClick = onOpenNotifications,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .scale(bellScale)
                            .testTag("notification_bell_button")
                    ) {
                        BadgedBox(
                            badge = {
                                if (unreadNotifications > 0) {
                                    Badge(containerColor = WheatAccent, contentColor = Color.White) {
                                        Text(unreadNotifications.coerceAtMost(99).toString())
                                    }
                                }
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Default.Notifications,
                                contentDescription = "مركز الإشعارات",
                                tint = Color.White
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Smart Network & Offline Queue Status Strip
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = if (isOnline) Color(0x26FFFFFF) else BurgundyAlertBg,
                border = if (isOnline) BorderStroke(1.dp, WheatAccent.copy(alpha = 0.4f)) else BorderStroke(1.dp, BurgundyAlertBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .clickable(enabled = isOnline && pendingSyncCount > 0, onClick = onSyncNowClick)
                    .testTag("network_status_strip")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = if (isOnline) Icons.Default.Wifi else Icons.Default.WifiOff,
                            contentDescription = null,
                            tint = if (isOnline) Color(0xFF9DECF3) else BurgundyAlert,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (isOnline) "متصل بالشبكة" else "وضع عدم الاتصال (Offline)",
                            style = MaterialTheme.typography.labelMedium,
                            color = if (isOnline) Color.White else BurgundyAlert
                        )
                    }
                    if (pendingSyncCount > 0) {
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = if (isOnline) WheatAccent else BurgundyAlert
                        ) {
                            Text(
                                text = if (isOnline) "مزامنة ($pendingSyncCount)" else "بانتظار المزامنة ($pendingSyncCount)",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                    } else {
                        Text(
                            text = if (isOnline) "المزامنة محدثة" else "الحفظ محلياً متاح",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isOnline) WheatLight else BurgundyAlert
                        )
                    }
                }
            }
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(2.5.dp)
                    .background(WheatAccent)
            )
        }
    }
}

@Composable
fun FloatingToastBanner(
    toast: ToastBannerMessage?,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(
        visible = toast != null,
        enter = slideInVertically(
            initialOffsetY = { -it },
            animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy)
        ) + fadeIn(),
        exit = slideOutVertically(targetOffsetY = { -it }) + fadeOut(),
        modifier = modifier
    ) {
        toast?.let { item ->
            val bgColor = if (item.isError) BurgundyAlertBg else EmeraldPrimary
            val contentColor = if (item.isError) BurgundyAlert else Color.White
            val borderColor = if (item.isError) BurgundyAlertBorder else WheatAccent
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = bgColor),
                elevation = CardDefaults.cardElevation(defaultElevation = 10.dp),
                border = BorderStroke(1.2.dp, borderColor),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp)
                    .statusBarsPadding()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = if (item.isError) Icons.Default.ErrorOutline else Icons.Default.Notifications,
                        contentDescription = null,
                        tint = if (item.isError) BurgundyAlert else WheatAccent,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = item.title,
                            style = MaterialTheme.typography.titleSmall,
                            color = contentColor
                        )
                        Text(
                            text = item.body,
                            style = MaterialTheme.typography.bodySmall,
                            color = contentColor.copy(alpha = 0.9f),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "إغلاق التنبيه",
                            tint = contentColor
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun RequestStatusBadge(statusName: String) {
    val status = runCatching { RequestStatus.valueOf(statusName) }.getOrNull()
    val (bg, fg) = when (status) {
        RequestStatus.FINAL_APPROVED -> StatusApprovedBg to StatusApprovedText
        RequestStatus.DEPT_APPROVED -> StatusDeptApprovedBg to StatusDeptApprovedText
        RequestStatus.PENDING_DEPT -> StatusPendingBg to StatusPendingText
        RequestStatus.REJECTED_DEPT, RequestStatus.REJECTED_MANAGER -> StatusRejectedBg to StatusRejectedText
        RequestStatus.CANCELLED, null -> StatusCancelledBg to StatusCancelledText
    }
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = bg
    ) {
        Text(
            text = status?.arabicTitle ?: statusName,
            style = MaterialTheme.typography.labelSmall,
            color = fg,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}

@Composable
fun CloudSyncBadge(syncStatusName: String, isOfflineQueued: Boolean) {
    val status = runCatching { CloudSyncStatus.valueOf(syncStatusName) }.getOrNull()
    val (bg, fg, icon) = when {
        isOfflineQueued || status == CloudSyncStatus.QUEUED_OFFLINE ->
            Triple(StatusOfflineBg, StatusOfflineText, Icons.Default.CloudQueue)
        status == CloudSyncStatus.SYNCED ->
            Triple(StatusApprovedBg, StatusApprovedText, Icons.Default.CloudDone)
        status == CloudSyncStatus.ALREADY_EXISTS ->
            Triple(StatusDeptApprovedBg, StatusDeptApprovedText, Icons.Default.CloudSync)
        status == CloudSyncStatus.SYNC_FAILED ->
            Triple(StatusRejectedBg, StatusRejectedText, Icons.Default.CloudOff)
        else -> Triple(StatusCancelledBg, StatusCancelledText, Icons.Default.CloudQueue)
    }
    val label = if (isOfflineQueued && status != CloudSyncStatus.SYNC_FAILED) {
        "بانتظار المزامنة"
    } else {
        status?.arabicTitle ?: syncStatusName
    }
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = bg
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, contentDescription = null, tint = fg, modifier = Modifier.size(13.dp))
            Spacer(modifier = Modifier.width(4.dp))
            Text(text = label, style = MaterialTheme.typography.labelSmall, color = fg)
        }
    }
}

fun requestTypeIcon(type: RequestType): ImageVector = when (type) {
    RequestType.DAILY_LEAVE -> Icons.Default.BeachAccess
    RequestType.HOURLY_LEAVE -> Icons.Default.Schedule
    RequestType.INDIVIDUAL_MISSION -> Icons.AutoMirrored.Filled.DirectionsRun
    RequestType.GROUP_MISSION -> Icons.Default.Groups
    RequestType.MEDICAL_REPORT -> Icons.Default.MedicalServices
    RequestType.SPECIAL_LEAVE -> Icons.Default.Stars
}

@Composable
fun RequestSummaryCard(
    request: LeaveRequestEntity,
    showEmployeeHeader: Boolean = true,
    showCloudBadge: Boolean = false,
    canCancel: Boolean = false,
    canPdf: Boolean = false,
    canApproveReject: Boolean = false,
    canRetryCloudSync: Boolean = false,
    onCancel: (() -> Unit)? = null,
    onPdfClick: (() -> Unit)? = null,
    onApprove: (() -> Unit)? = null,
    onReject: (() -> Unit)? = null,
    onRetrySync: (() -> Unit)? = null
) {
    val reqType = runCatching { RequestType.valueOf(request.type) }.getOrNull() ?: RequestType.DAILY_LEAVE
    val subtype = request.specialSubtype?.let {
        runCatching { SpecialLeaveSubtype.valueOf(it).arabicTitle }.getOrNull()
    }

    Card(
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        border = BorderStroke(1.dp, WheatBorder),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("request_card_${request.id}")
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(TurquoiseContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = requestTypeIcon(reqType),
                            contentDescription = reqType.arabicTitle,
                            tint = TurquoiseSecondary,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = reqType.arabicTitle,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "مرجع: ${request.referenceNumber}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                RequestStatusBadge(request.status)
            }

            if (showEmployeeHeader) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "${request.employeeName} • ${request.departmentName}",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            Spacer(modifier = Modifier.height(8.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
            Spacer(modifier = Modifier.height(8.dp))

            val durationText = if (reqType == RequestType.HOURLY_LEAVE) {
                "التاريخ: ${request.startDateIso} • المدة: ${request.hoursCount} ساعة (${request.startTime ?: "--"} - ${request.endTime ?: "--"})"
            } else {
                "من ${request.startDateIso} إلى ${request.endDateIso} (${request.daysCount} يوم)"
            }
            Text(
                text = durationText,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface
            )

            if (!request.destination.isNullOrBlank()) {
                Text(
                    text = "الوجهة: ${request.destination} • ${request.missionReason ?: ""}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (!request.participantNamesCsv.isNullOrBlank()) {
                Text(
                    text = "المشاركون: ${request.participantNamesCsv}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (!request.medicalReportNumber.isNullOrBlank()) {
                Text(
                    text = "تقرير طبي رقم ${request.medicalReportNumber} • ${request.medicalAuthority ?: ""}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (!subtype.isNullOrBlank()) {
                val note = request.specialOtherNote?.takeIf { it.isNotBlank() }?.let { " ($it)" } ?: ""
                Text(
                    text = "التصنيف: $subtype$note",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (request.notes.isNotBlank()) {
                Text(
                    text = "ملاحظات: ${request.notes}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            if (!request.rejectionReason.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(8.dp))
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = StatusRejectedBg
                ) {
                    Text(
                        text = "سبب الرفض: ${request.rejectionReason}",
                        style = MaterialTheme.typography.bodySmall,
                        color = StatusRejectedText,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(10.dp)
                    )
                }
            }

            if (showCloudBadge || request.isOfflineQueued) {
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CloudSyncBadge(request.cloudSyncStatus, request.isOfflineQueued)
                    request.cloudSyncMessage?.let { msg ->
                        Text(
                            text = msg,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            if (canCancel || canPdf || canApproveReject || canRetryCloudSync) {
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (canCancel && onCancel != null) {
                        OutlinedButton(
                            onClick = onCancel,
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = StatusRejectedText),
                            border = BorderStroke(1.dp, StatusRejectedText),
                            modifier = Modifier
                                .weight(1f)
                                .minimumInteractiveComponentSize()
                                .testTag("cancel_request_${request.id}")
                        ) {
                            Text("إلغاء الطلب")
                        }
                    }
                    if (canPdf && onPdfClick != null) {
                        Button(
                            onClick = onPdfClick,
                            colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                            modifier = Modifier
                                .weight(1f)
                                .minimumInteractiveComponentSize()
                                .testTag("pdf_receipt_${request.id}")
                        ) {
                            Icon(Icons.Default.PictureAsPdf, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("حفظ إيصال الموافقة (PDF)")
                        }
                    }
                    if (canApproveReject && onApprove != null && onReject != null) {
                        Button(
                            onClick = onApprove,
                            colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                            modifier = Modifier
                                .weight(1f)
                                .minimumInteractiveComponentSize()
                                .testTag("approve_request_${request.id}")
                        ) {
                            Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("موافقة")
                        }
                        OutlinedButton(
                            onClick = onReject,
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = BurgundyAlert),
                            border = BorderStroke(1.dp, BurgundyAlert),
                            modifier = Modifier
                                .weight(1f)
                                .minimumInteractiveComponentSize()
                                .testTag("reject_request_${request.id}")
                        ) {
                            Text("رفض")
                        }
                    }
                    if (canRetryCloudSync && onRetrySync != null) {
                        OutlinedButton(
                            onClick = onRetrySync,
                            modifier = Modifier
                                .weight(1f)
                                .minimumInteractiveComponentSize()
                                .testTag("retry_sync_${request.id}")
                        ) {
                            Icon(Icons.Default.CloudSync, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("إعادة المزامنة")
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun RetirementEmployeeCard(
    employee: EmployeeEntity,
    departmentName: String,
    retirementAlertYears: Int
) {
    val duration = remember(employee.hireDateIso) {
        HrRulesEngine.calculateServiceDuration(employee.hireDateIso)
    }
    val progress = (duration.years.toFloat() / AppConstants.STATUTORY_RETIREMENT_SERVICE_YEARS.toFloat()).coerceIn(0f, 1f)
    val isUrgent = duration.years >= retirementAlertYears + 4

    Card(
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(
            width = 1.2.dp,
            color = if (isUrgent) BurgundyAlertBorder else WheatBorder
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = employee.fullName,
                        style = MaterialTheme.typography.titleMedium,
                        color = ForestText
                    )
                    Text(
                        text = "${employee.jobTitle} • $departmentName",
                        style = MaterialTheme.typography.bodySmall,
                        color = ForestTextMuted
                    )
                }
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = if (isUrgent) BurgundyAlertBg else WheatLight,
                    border = BorderStroke(1.dp, if (isUrgent) BurgundyAlertBorder else WheatBorder)
                ) {
                    Text(
                        text = "${duration.years} سنة خدمة",
                        style = MaterialTheme.typography.labelMedium,
                        color = if (isUrgent) BurgundyAlert else WheatDark,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "تاريخ المباشرة: ${employee.hireDateIso}",
                    style = MaterialTheme.typography.bodySmall,
                    color = ForestTextMuted
                )
                Text(
                    text = HrRulesEngine.formatRemainingToRetirement(duration),
                    style = MaterialTheme.typography.labelMedium,
                    color = TurquoiseSecondary
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            LinearProgressIndicator(
                progress = { progress },
                color = if (isUrgent) BurgundyAlert else WheatAccent,
                trackColor = MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(7.dp)
                    .clip(RoundedCornerShape(6.dp))
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "الخدمة الدقيقة: ${HrRulesEngine.formatArabicServiceSummary(duration)} و${duration.days} يوم",
                style = MaterialTheme.typography.labelSmall,
                color = ForestTextMuted
            )
        }
    }
}

@Composable
fun RejectionReasonDialog(
    title: String,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    var reason by remember { mutableStateOf("") }
    var errorText by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title, style = MaterialTheme.typography.titleLarge) },
        text = {
            Column {
                Text(
                    text = "كتابة سبب الرفض إلزامية ليظهر في سجل الموظف وإشعاره.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedTextField(
                    value = reason,
                    onValueChange = {
                        reason = it
                        errorText = null
                    },
                    label = { Text("سبب الرفض *") },
                    isError = errorText != null,
                    supportingText = errorText?.let { err -> { Text(err) } },
                    minLines = 2,
                    maxLines = 4,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("rejection_reason_input")
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (reason.isBlank()) {
                        errorText = "يرجى إدخال سبب الرفض"
                    } else {
                        onConfirm(reason.trim())
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = StatusRejectedText),
                modifier = Modifier.testTag("confirm_reject_button")
            ) {
                Text("تأكيد الرفض")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("إلغاء")
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DatePickerField(
    label: String,
    dateIso: String,
    onDateSelected: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var showPicker by remember { mutableStateOf(false) }

    Box(modifier = modifier) {
        OutlinedTextField(
            value = dateIso,
            onValueChange = {},
            readOnly = true,
            label = { Text(label) },
            trailingIcon = {
                IconButton(onClick = { showPicker = true }) {
                    Icon(Icons.Default.CalendarMonth, contentDescription = "اختيار التاريخ")
                }
            },
            modifier = Modifier.fillMaxWidth()
        )
        Box(
            modifier = Modifier
                .matchParentSize()
                .clickable { showPicker = true }
        )
    }

    if (showPicker) {
        val initialMillis = remember(dateIso) {
            HrRulesEngine.parseIsoDate(dateIso)?.timeInMillis ?: System.currentTimeMillis()
        }
        val state = rememberDatePickerState(initialSelectedDateMillis = initialMillis)
        DatePickerDialog(
            onDismissRequest = { showPicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        state.selectedDateMillis?.let { millis ->
                            val formatted = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date(millis))
                            onDateSelected(formatted)
                        }
                        showPicker = false
                    }
                ) {
                    Text("تأكيد")
                }
            },
            dismissButton = {
                TextButton(onClick = { showPicker = false }) {
                    Text("إلغاء")
                }
            }
        ) {
            DatePicker(state = state)
        }
    }
}
