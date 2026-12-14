package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Apartment
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.entity.DepartmentEntity
import com.example.domain.model.AppConstants
import com.example.domain.model.UserRole
import com.example.ui.theme.BurgundyAlert
import com.example.ui.theme.BurgundyAlertBg
import com.example.ui.theme.EmeraldDark
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.TurquoiseSecondary
import com.example.ui.theme.WheatAccent
import com.example.ui.theme.WheatBorder
import com.example.ui.theme.WheatLight

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoginScreen(
    departments: List<DepartmentEntity>,
    loginError: String?,
    onClearError: () -> Unit,
    onQuickDemoLogin: (UserRole, String?) -> Unit,
    onLoginEmployee: (String, String) -> Unit,
    onLoginDepartment: (String, String) -> Unit,
    onLoginManager: (String, String) -> Unit
) {
    var selectedRole by remember { mutableStateOf(UserRole.EMPLOYEE) }
    var usernameInput by remember { mutableStateOf("1001") }
    var passwordInput by remember { mutableStateOf("1234") }
    var showPassword by remember { mutableStateOf(false) }

    var selectedDemoDeptId by remember(departments) {
        mutableStateOf(departments.firstOrNull()?.id ?: "dept_studies")
    }
    var deptMenuExpanded by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .navigationBarsPadding()
    ) {
        // Hero Header Banner with Syrian Eagle Crest
        Column(modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(EmeraldDark, EmeraldPrimary)
                        )
                    )
                    .statusBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 22.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.ic_syrian_eagle),
                        contentDescription = "شعار العقاب - الجمهورية العربية السورية",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.size(86.dp)
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "الجمهورية العربية السورية",
                        style = MaterialTheme.typography.labelLarge,
                        color = WheatLight,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "مديرية الخدمات الفنية بحماة",
                        style = MaterialTheme.typography.headlineMedium,
                        color = Color.White,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = "بوابة المهام والإجازات",
                        style = MaterialTheme.typography.titleMedium,
                        color = Color(0xFFDCE7E4),
                        textAlign = TextAlign.Center
                    )
                }
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(3.dp)
                    .background(WheatAccent)
            )
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Quick Demo Login Bar
            Card(
                shape = MaterialTheme.shapes.medium,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.2.dp, WheatAccent),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Bolt,
                            contentDescription = null,
                            tint = TurquoiseSecondary,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "دخول تجريبي سريع",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "اختبر الأدوار الثلاثة مباشرة بضغطة زر واحدة:",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilledTonalButton(
                            onClick = { onQuickDemoLogin(UserRole.EMPLOYEE, null) },
                            modifier = Modifier
                                .weight(1f)
                                .minimumInteractiveComponentSize()
                                .testTag("quick_demo_employee")
                        ) {
                            Icon(Icons.Default.Person, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("موظف", maxLines = 1)
                        }
                        FilledTonalButton(
                            onClick = { onQuickDemoLogin(UserRole.DEPARTMENT_HEAD, selectedDemoDeptId) },
                            modifier = Modifier
                                .weight(1f)
                                .minimumInteractiveComponentSize()
                                .testTag("quick_demo_department")
                        ) {
                            Icon(Icons.Default.Apartment, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("قسم", maxLines = 1)
                        }
                        Button(
                            onClick = { onQuickDemoLogin(UserRole.GENERAL_MANAGER, null) },
                            colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                            modifier = Modifier
                                .weight(1f)
                                .minimumInteractiveComponentSize()
                                .testTag("quick_demo_manager")
                        ) {
                            Icon(Icons.Default.AdminPanelSettings, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("مدير عام", maxLines = 1)
                        }
                    }

                    if (departments.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(10.dp))
                        val currentDept = departments.find { it.id == selectedDemoDeptId } ?: departments.first()
                        ExposedDropdownMenuBox(
                            expanded = deptMenuExpanded,
                            onExpandedChange = { deptMenuExpanded = !deptMenuExpanded }
                        ) {
                            OutlinedTextField(
                                value = "القسم المختار للتجربة: ${currentDept.name} (${currentDept.username})",
                                onValueChange = {},
                                readOnly = true,
                                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = deptMenuExpanded) },
                                textStyle = MaterialTheme.typography.bodySmall,
                                modifier = Modifier
                                    .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                                    .fillMaxWidth()
                            )
                            ExposedDropdownMenu(
                                expanded = deptMenuExpanded,
                                onDismissRequest = { deptMenuExpanded = false }
                            ) {
                                departments.forEach { dept ->
                                    DropdownMenuItem(
                                        text = { Text("${dept.name} (${dept.username})") },
                                        onClick = {
                                            selectedDemoDeptId = dept.id
                                            deptMenuExpanded = false
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Real Login Form
            Card(
                shape = MaterialTheme.shapes.medium,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, WheatBorder),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "تسجيل الدخول الرسمي",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.primary
                    )

                    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                        UserRole.entries.forEachIndexed { index, role ->
                            SegmentedButton(
                                selected = selectedRole == role,
                                onClick = {
                                    selectedRole = role
                                    onClearError()
                                    when (role) {
                                        UserRole.EMPLOYEE -> {
                                            usernameInput = "1001"
                                            passwordInput = "1234"
                                        }
                                        UserRole.DEPARTMENT_HEAD -> {
                                            usernameInput = "studies"
                                            passwordInput = "1234"
                                        }
                                        UserRole.GENERAL_MANAGER -> {
                                            usernameInput = AppConstants.GENERAL_MANAGER_USERNAME
                                            passwordInput = AppConstants.GENERAL_MANAGER_PASSWORD
                                        }
                                    }
                                },
                                shape = SegmentedButtonDefaults.itemShape(index, UserRole.entries.size),
                                modifier = Modifier.testTag("role_tab_${role.name}")
                            ) {
                                Text(role.arabicTitle, style = MaterialTheme.typography.labelMedium, maxLines = 1)
                            }
                        }
                    }

                    val userLabel = when (selectedRole) {
                        UserRole.EMPLOYEE -> "الرقم الوظيفي (مثال: 1001 إلى 1022)"
                        UserRole.DEPARTMENT_HEAD -> "اسم مستخدم القسم (مثال: studies)"
                        UserRole.GENERAL_MANAGER -> "اسم مستخدم المدير العام"
                    }

                    OutlinedTextField(
                        value = usernameInput,
                        onValueChange = {
                            usernameInput = it
                            onClearError()
                        },
                        label = { Text(userLabel) },
                        leadingIcon = { Icon(Icons.Default.Person, contentDescription = null, tint = TurquoiseSecondary) },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("login_username_input")
                    )

                    OutlinedTextField(
                        value = passwordInput,
                        onValueChange = {
                            passwordInput = it
                            onClearError()
                        },
                        label = { Text("كلمة المرور") },
                        leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null, tint = TurquoiseSecondary) },
                        trailingIcon = {
                            IconButton(onClick = { showPassword = !showPassword }) {
                                Icon(
                                    imageVector = if (showPassword) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                    contentDescription = if (showPassword) "إخفاء كلمة المرور" else "إظهار كلمة المرور",
                                    tint = TurquoiseSecondary
                                )
                            }
                        },
                        visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("login_password_input")
                    )

                    if (!loginError.isNullOrBlank()) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = BurgundyAlertBg
                        ) {
                            Text(
                                text = loginError,
                                style = MaterialTheme.typography.bodySmall,
                                color = BurgundyAlert,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(10.dp)
                            )
                        }
                    }

                    Button(
                        onClick = {
                            when (selectedRole) {
                                UserRole.EMPLOYEE -> onLoginEmployee(usernameInput, passwordInput)
                                UserRole.DEPARTMENT_HEAD -> onLoginDepartment(usernameInput, passwordInput)
                                UserRole.GENERAL_MANAGER -> onLoginManager(usernameInput, passwordInput)
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("login_submit_button")
                    ) {
                        Text("تسجيل الدخول", style = MaterialTheme.typography.titleMedium)
                    }
                }
            }
        }
    }
}
