package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.Login
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.credentials.CredentialManager
import com.example.R
import com.example.data.AdminPinConfig
import com.example.data.AdminTab
import com.example.data.AppSettings
import com.example.data.DOC_TYPES
import com.example.data.EDITABLE_CLASSES
import com.example.data.PaymentRequest
import com.example.data.Suggestion
import com.example.data.UiState
import com.example.data.onGoogleSignInClicked
import com.example.ui.components.AcademyLogo
import com.example.ui.theme.BkashPink
import com.example.ui.theme.CoralAccent
import com.example.ui.theme.CyanDark
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldFree
import com.example.ui.theme.NavyPrimary
import com.example.ui.theme.PdfRed
import com.example.util.ImageBase64Helper
import com.example.util.toBengaliDigits

@Composable
fun AdminGoogleLoginDialog(
    onDismiss: () -> Unit,
    onSignInSuccess: () -> Unit,
    onError: (String) -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    var isLoading by remember { mutableStateOf(false) }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = MaterialTheme.colorScheme.surface,
            shadowElevation = 12.dp,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = stringResource(R.string.admin_login_title),
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Rounded.Close, contentDescription = stringResource(R.string.btn_close))
                    }
                }
                Text(
                    text = stringResource(R.string.admin_login_desc),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Button(
                    onClick = {
                        isLoading = true
                        onGoogleSignInClicked(
                            context = context,
                            credentialManager = credentialManager,
                            onAuthSuccess = {
                                isLoading = false
                                onSignInSuccess()
                            },
                            onAuthError = { msg ->
                                isLoading = false
                                onError(msg)
                            },
                            scope = scope,
                            onAuthCancelled = { isLoading = false },
                        )
                    },
                    enabled = !isLoading,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = NavyPrimary,
                        contentColor = Color.White,
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("admin_google_sign_in_button"),
                ) {
                    if (isLoading) {
                        CircularProgressIndicator(
                            color = Color.White,
                            modifier = Modifier.size(20.dp),
                            strokeWidth = 2.dp,
                        )
                    } else {
                        Icon(Icons.Rounded.Login, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = stringResource(R.string.btn_sign_in_admin),
                            style = MaterialTheme.typography.labelLarge,
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun AdminPinGateDialog(
    pinConfigState: UiState<AdminPinConfig?>,
    pinError: String?,
    isBusy: Boolean,
    onDismiss: () -> Unit,
    onSetupPin: (newPin: String, confirmPin: String) -> Unit,
    onVerifyPin: (pin: String) -> Unit,
) {
    var pinInput by remember { mutableStateOf("") }
    var confirmPinInput by remember { mutableStateOf("") }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = MaterialTheme.colorScheme.surface,
            shadowElevation = 12.dp,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    val isFirstTime = (pinConfigState as? UiState.Success)?.data == null
                    Text(
                        text = if (isFirstTime) {
                            stringResource(R.string.admin_pin_setup_title)
                        } else {
                            stringResource(R.string.admin_pin_login_title)
                        },
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("close_admin_pin_dialog"),
                    ) {
                        Icon(Icons.Rounded.Close, contentDescription = stringResource(R.string.btn_close))
                    }
                }

                when (pinConfigState) {
                    is UiState.Loading -> {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 24.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            CircularProgressIndicator(color = NavyPrimary)
                        }
                    }
                    is UiState.Error -> {
                        Text(
                            text = pinConfigState.message,
                            style = MaterialTheme.typography.bodySmall,
                            color = PdfRed,
                        )
                    }
                    is UiState.Success -> {
                        val isFirstTime = pinConfigState.data == null
                        Text(
                            text = if (isFirstTime) {
                                stringResource(R.string.admin_pin_setup_desc)
                            } else {
                                stringResource(R.string.admin_pin_enter_desc)
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )

                        OutlinedTextField(
                            value = pinInput,
                            onValueChange = { if (it.length <= 8) pinInput = it.filter { ch -> ch in '0'..'9' } },
                            label = { Text(if (isFirstTime) "নতুন গোপন পিন (৪–৮ সংখ্যা)" else "গোপন পিন") },
                            singleLine = true,
                            visualTransformation = PasswordVisualTransformation(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                            textStyle = MaterialTheme.typography.titleLarge.copy(textAlign = TextAlign.Center),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("admin_pin_input"),
                        )

                        if (isFirstTime) {
                            OutlinedTextField(
                                value = confirmPinInput,
                                onValueChange = { if (it.length <= 8) confirmPinInput = it.filter { ch -> ch in '0'..'9' } },
                                label = { Text("পিনটি আবার লিখুন") },
                                singleLine = true,
                                visualTransformation = PasswordVisualTransformation(),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                                textStyle = MaterialTheme.typography.titleLarge.copy(textAlign = TextAlign.Center),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("admin_pin_confirm_input"),
                            )
                        }

                        if (!pinError.isNullOrBlank()) {
                            Text(
                                text = pinError,
                                style = MaterialTheme.typography.bodySmall,
                                color = PdfRed,
                            )
                        }

                        Button(
                            onClick = {
                                if (isFirstTime) onSetupPin(pinInput, confirmPinInput)
                                else onVerifyPin(pinInput)
                            },
                            enabled = !isBusy,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = NavyPrimary,
                                contentColor = Color.White,
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("admin_pin_submit_button"),
                        ) {
                            if (isBusy) {
                                CircularProgressIndicator(
                                    color = Color.White,
                                    modifier = Modifier.size(20.dp),
                                    strokeWidth = 2.dp,
                                )
                            } else {
                                Icon(Icons.Rounded.Key, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = if (isFirstTime) {
                                        stringResource(R.string.admin_pin_btn_save)
                                    } else {
                                        stringResource(R.string.admin_pin_btn_enter)
                                    },
                                    style = MaterialTheme.typography.labelLarge,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AdminPanelFullDialog(
    selectedTab: AdminTab,
    payments: List<PaymentRequest>,
    suggestions: List<Suggestion>,
    appSettings: AppSettings,
    isBusy: Boolean,
    onSelectTab: (AdminTab) -> Unit,
    onDismiss: () -> Unit,
    onSignOutAdmin: () -> Unit,
    onAuditPayment: (PaymentRequest, Boolean) -> Unit,
    onAddSuggestion: (title: String, className: String, type: String, price: String, url: String, desc: String, onDone: () -> Unit) -> Unit,
    onTogglePublished: (Suggestion) -> Unit,
    onDeleteSuggestion: (String) -> Unit,
    onSeedSamples: () -> Unit,
    onUpdateSettings: (bkash: String, logoBase64: String, zoom: Long, fit: String) -> Unit,
    onChangePin: (currentPin: String, newPin: String, confirmPin: String, onDone: () -> Unit) -> Unit,
    onToast: (String) -> Unit,
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding(),
            color = MaterialTheme.colorScheme.background,
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(NavyPrimary)
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.admin_panel_title),
                            style = MaterialTheme.typography.titleLarge,
                            color = Color.White,
                        )
                        Text(
                            text = stringResource(R.string.admin_panel_subtitle),
                            style = MaterialTheme.typography.labelMedium,
                            color = ElectricCyan,
                        )
                    }
                    IconButton(
                        onClick = onSignOutAdmin,
                        modifier = Modifier.testTag("admin_sign_out_button"),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.Logout,
                            contentDescription = stringResource(R.string.btn_sign_out),
                            tint = Color.White,
                        )
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("close_admin_panel"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = stringResource(R.string.btn_close),
                            tint = Color.White,
                        )
                    }
                }

                val tabs = listOf(
                    AdminTab.PAYMENTS to (stringResource(R.string.admin_tab_payments) to Icons.Rounded.Payments),
                    AdminTab.SUGGESTIONS to (stringResource(R.string.admin_tab_suggestions) to Icons.Rounded.Add),
                    AdminTab.SETTINGS to (stringResource(R.string.admin_tab_settings) to Icons.Rounded.Settings),
                )
                TabRow(
                    selectedTabIndex = tabs.indexOfFirst { it.first == selectedTab }.coerceAtLeast(0),
                    containerColor = MaterialTheme.colorScheme.surface,
                    contentColor = NavyPrimary,
                    indicator = { positions ->
                        val idx = tabs.indexOfFirst { it.first == selectedTab }.coerceAtLeast(0)
                        TabRowDefaults.SecondaryIndicator(
                            modifier = Modifier.tabIndicatorOffset(positions[idx]),
                            color = ElectricCyan,
                        )
                    },
                ) {
                    tabs.forEach { (tab, pair) ->
                        val (label, icon) = pair
                        val countBadge = if (tab == AdminTab.PAYMENTS) {
                            val autoCount = payments.count { it.status == "auto_approved" }
                            if (autoCount > 0) " (${autoCount.toBengaliDigits()})" else ""
                        } else ""
                        Tab(
                            selected = selectedTab == tab,
                            onClick = { onSelectTab(tab) },
                            text = { Text("$label$countBadge", style = MaterialTheme.typography.labelLarge, maxLines = 1) },
                            icon = { Icon(icon, contentDescription = label, modifier = Modifier.size(18.dp)) },
                            modifier = Modifier.testTag("admin_tab_${tab.name.lowercase()}"),
                        )
                    }
                }

                when (selectedTab) {
                    AdminTab.PAYMENTS -> AdminPaymentsTab(payments, isBusy, onAuditPayment)
                    AdminTab.SUGGESTIONS -> AdminSuggestionsTab(
                        suggestions, isBusy, onAddSuggestion, onTogglePublished, onDeleteSuggestion, onSeedSamples
                    )
                    AdminTab.SETTINGS -> AdminSettingsTab(
                        appSettings, isBusy, onUpdateSettings, onChangePin, onToast
                    )
                }
            }
        }
    }
}

@Composable
private fun AdminPaymentsTab(
    payments: List<PaymentRequest>,
    isBusy: Boolean,
    onAuditPayment: (PaymentRequest, Boolean) -> Unit,
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        if (payments.isEmpty()) {
            item {
                EmptyStateCard(
                    icon = Icons.Rounded.Payments,
                    title = "এখনো কোনো পেমেন্ট রেকর্ড নেই",
                    subtitle = "শিক্ষার্থীরা পেমেন্ট করে অটোমেটিক আনলক করলে তাদের TrxID এখানে দেখাবে।",
                )
            }
        } else {
            items(payments, key = { it.id }) { payment ->
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text(
                            text = "${payment.itemTitle} (৳${payment.amount.toBengaliDigits()})",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.primary,
                        )
                        Text(
                            text = "নাম: ${payment.studentName} | নাম্বার: ${payment.senderPhone}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Text(
                            text = "TrxID: ${payment.trxId}",
                            style = MaterialTheme.typography.labelLarge,
                            color = BkashPink,
                        )

                        if (payment.status == "auto_approved") {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Button(
                                    onClick = { onAuditPayment(payment, true) },
                                    enabled = !isBusy,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = EmeraldFree,
                                        contentColor = Color.White,
                                    ),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("verify_payment_${payment.id}"),
                                ) {
                                    Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("ভেরিফাইড", style = MaterialTheme.typography.labelLarge)
                                }
                                OutlinedButton(
                                    onClick = { onAuditPayment(payment, false) },
                                    enabled = !isBusy,
                                    border = BorderStroke(1.dp, PdfRed),
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = PdfRed),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("reject_payment_${payment.id}"),
                                ) {
                                    Icon(Icons.Rounded.Close, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("ভুয়া / বাতিল", style = MaterialTheme.typography.labelLarge)
                                }
                            }
                        } else {
                            Text(
                                text = if (payment.status == "verified") "অবস্থা: ভেরিফাইড" else "অবস্থা: বাতিল",
                                style = MaterialTheme.typography.labelLarge,
                                color = if (payment.status == "verified") EmeraldFree else PdfRed,
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AdminSuggestionsTab(
    suggestions: List<Suggestion>,
    isBusy: Boolean,
    onAddSuggestion: (String, String, String, String, String, String, () -> Unit) -> Unit,
    onTogglePublished: (Suggestion) -> Unit,
    onDeleteSuggestion: (String) -> Unit,
    onSeedSamples: () -> Unit,
) {
    var title by remember { mutableStateOf("") }
    var selectedClass by remember { mutableStateOf(EDITABLE_CLASSES.first()) }
    var classMenuExpanded by remember { mutableStateOf(false) }
    var docType by remember { mutableStateOf("PDF") }
    var price by remember { mutableStateOf("") }
    var fileUrl by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item(key = "add_form") {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Text(
                        text = "নতুন সাজেশন যোগ করুন",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text("সাজেশনের শিরোনাম") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("admin_new_title_input"),
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        ExposedDropdownMenuBox(
                            expanded = classMenuExpanded,
                            onExpandedChange = { classMenuExpanded = !classMenuExpanded },
                            modifier = Modifier.weight(1.3f),
                        ) {
                            OutlinedTextField(
                                value = selectedClass,
                                onValueChange = {},
                                readOnly = true,
                                label = { Text("শ্রেণি") },
                                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = classMenuExpanded) },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                                    .fillMaxWidth(),
                            )
                            ExposedDropdownMenu(
                                expanded = classMenuExpanded,
                                onDismissRequest = { classMenuExpanded = false },
                            ) {
                                EDITABLE_CLASSES.forEach { cls ->
                                    DropdownMenuItem(
                                        text = { Text(cls) },
                                        onClick = {
                                            selectedClass = cls
                                            classMenuExpanded = false
                                        },
                                    )
                                }
                            }
                        }
                        Row(
                            modifier = Modifier.weight(1f),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            DOC_TYPES.forEach { t ->
                                val active = docType == t
                                FilterChip(
                                    selected = active,
                                    onClick = { docType = t },
                                    label = { Text(t, style = MaterialTheme.typography.labelMedium) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = NavyPrimary,
                                        selectedLabelColor = Color.White,
                                    ),
                                    modifier = Modifier.height(48.dp),
                                )
                            }
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        OutlinedTextField(
                            value = price,
                            onValueChange = { price = it.filter { ch -> ch in '0'..'9' } },
                            label = { Text("মূল্য (০ দিলে ফ্রি)") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("admin_new_price_input"),
                        )
                        OutlinedTextField(
                            value = fileUrl,
                            onValueChange = { fileUrl = it },
                            label = { Text("ডাউনলোড লিংক (ঐচ্ছিক)") },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1.3f),
                        )
                    }
                    OutlinedTextField(
                        value = description,
                        onValueChange = { description = it },
                        label = { Text("সংক্ষিপ্ত বিবরণ বা নমুনা নোট…") },
                        minLines = 2,
                        maxLines = 4,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Button(
                        onClick = {
                            onAddSuggestion(title, selectedClass, docType, price, fileUrl, description) {
                                title = ""
                                price = ""
                                fileUrl = ""
                                description = ""
                            }
                        },
                        enabled = !isBusy,
                        colors = ButtonDefaults.buttonColors(containerColor = CyanDark, contentColor = Color.White),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("admin_add_suggestion_button"),
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("সাজেশন যোগ করুন", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }

        item(key = "seed_row") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "বিদ্যমান সাজেশনসমূহ (${suggestions.size.toBengaliDigits()}টি)",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                TextButton(
                    onClick = onSeedSamples,
                    enabled = !isBusy,
                    modifier = Modifier.testTag("admin_seed_samples_button"),
                ) {
                    Text("নমুনা লোড করুন", style = MaterialTheme.typography.labelLarge, color = CyanDark)
                }
            }
        }

        items(suggestions, key = { it.id }) { sug ->
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = sug.title,
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.primary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = "${sug.className} • ${sug.type} • ${if (sug.price == 0L) "ফ্রি" else "৳${sug.price.toBengaliDigits()}"}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    IconButton(onClick = { onTogglePublished(sug) }) {
                        Icon(
                            imageVector = if (sug.published) Icons.Rounded.Visibility else Icons.Rounded.VisibilityOff,
                            contentDescription = if (sug.published) "লুকান" else "প্রকাশ করুন",
                            tint = if (sug.published) EmeraldFree else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                    IconButton(
                        onClick = { onDeleteSuggestion(sug.id) },
                        modifier = Modifier.testTag("delete_suggestion_${sug.id}"),
                    ) {
                        Icon(Icons.Rounded.Delete, contentDescription = "মুছুন", tint = CoralAccent, modifier = Modifier.size(20.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminSettingsTab(
    appSettings: AppSettings,
    isBusy: Boolean,
    onUpdateSettings: (String, String, Long, String) -> Unit,
    onChangePin: (String, String, String, () -> Unit) -> Unit,
    onToast: (String) -> Unit,
) {
    val context = LocalContext.current
    var bkashInput by remember(appSettings.bkashNumber) { mutableStateOf(appSettings.bkashNumber) }
    var logoBase64 by remember(appSettings.logoBase64) { mutableStateOf(appSettings.logoBase64) }
    var logoZoom by remember(appSettings.logoZoom) { mutableLongStateOf(appSettings.logoZoom.coerceIn(100L, 200L)) }
    var logoFit by remember(appSettings.logoFit) { mutableStateOf(appSettings.logoFit.ifBlank { "cover" }) }

    var currentPin by remember { mutableStateOf("") }
    var newPin by remember { mutableStateOf("") }
    var confirmPin by remember { mutableStateOf("") }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        if (uri != null) {
            ImageBase64Helper.encodeUriToBase64(context, uri)
                .onSuccess { encoded ->
                    logoBase64 = encoded
                    onUpdateSettings(bkashInput, encoded, logoZoom, logoFit)
                }
                .onFailure { err -> onToast(err.message ?: "লোগো আপলোড করা যায়নি।") }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(Icons.Rounded.Key, contentDescription = null, tint = NavyPrimary)
                    Text(
                        text = "অ্যাডমিন পিন পরিবর্তন করুন",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
                Text(
                    text = "এই পিনটি নিরাপদে এনক্রিপ্ট করে শুধুমাত্র অ্যাডমিন ডেটাবেজে সংরক্ষিত থাকে। সাধারণ শিক্ষার্থীরা এটি দেখতে বা জানতে পারে না।",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                OutlinedTextField(
                    value = currentPin,
                    onValueChange = { if (it.length <= 8) currentPin = it.filter { ch -> ch in '0'..'9' } },
                    label = { Text("বর্তমান পিন") },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().testTag("admin_current_pin_input"),
                )
                OutlinedTextField(
                    value = newPin,
                    onValueChange = { if (it.length <= 8) newPin = it.filter { ch -> ch in '0'..'9' } },
                    label = { Text("নতুন কাস্টম পিন (৪–৮ সংখ্যা)") },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().testTag("admin_new_pin_input"),
                )
                OutlinedTextField(
                    value = confirmPin,
                    onValueChange = { if (it.length <= 8) confirmPin = it.filter { ch -> ch in '0'..'9' } },
                    label = { Text("নতুন পিন নিশ্চিত করুন") },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().testTag("admin_confirm_new_pin_input"),
                )
                Button(
                    onClick = {
                        onChangePin(currentPin, newPin, confirmPin) {
                            currentPin = ""
                            newPin = ""
                            confirmPin = ""
                        }
                    },
                    enabled = !isBusy,
                    colors = ButtonDefaults.buttonColors(containerColor = NavyPrimary, contentColor = Color.White),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("admin_save_new_pin_button"),
                ) {
                    Text("নতুন পিন সংরক্ষণ করুন", style = MaterialTheme.typography.labelLarge)
                }
            }
        }

        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text("বিকাশ নাম্বার সেটিংস", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    OutlinedTextField(
                        value = bkashInput,
                        onValueChange = { bkashInput = it },
                        label = { Text("বিকাশ Personal নাম্বার") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f).testTag("admin_bkash_input"),
                    )
                    Button(
                        onClick = { onUpdateSettings(bkashInput, logoBase64, logoZoom, logoFit) },
                        enabled = !isBusy,
                        colors = ButtonDefaults.buttonColors(containerColor = BkashPink, contentColor = Color.White),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.height(52.dp).testTag("admin_save_bkash_button"),
                    ) {
                        Text("আপডেট", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }

        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text("অ্যাপ লোগো পরিবর্তন করুন", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    AcademyLogo(logoBase64, logoZoom, logoFit, size = 76.dp, cornerRadius = 16.dp)
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Button(
                            onClick = {
                                photoPickerLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = NavyPrimary, contentColor = Color.White),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth().height(48.dp).testTag("admin_pick_logo_button"),
                        ) {
                            Icon(Icons.Rounded.Image, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("লোগো নির্বাচন করুন", style = MaterialTheme.typography.labelLarge)
                        }
                        TextButton(
                            onClick = {
                                logoBase64 = ""
                                logoZoom = 100L
                                logoFit = "cover"
                                onUpdateSettings(bkashInput, "", 100L, "cover")
                            },
                            modifier = Modifier.height(48.dp),
                        ) {
                            Icon(Icons.Rounded.RestartAlt, contentDescription = null, tint = CoralAccent, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("ডিফল্ট লোগো রিসেট করুন", color = CoralAccent, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("জুম (${logoZoom.toBengaliDigits()}%)", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Slider(
                        value = logoZoom.toFloat(),
                        onValueChange = { logoZoom = it.toLong() },
                        valueRange = 100f..200f,
                        colors = SliderDefaults.colors(thumbColor = NavyPrimary, activeTrackColor = ElectricCyan),
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    listOf("cover" to "Cover", "contain" to "Contain").forEach { (value, label) ->
                        FilterChip(
                            selected = logoFit == value,
                            onClick = { logoFit = value },
                            label = { Text(label) },
                            colors = FilterChipDefaults.filterChipColors(selectedContainerColor = NavyPrimary, selectedLabelColor = Color.White),
                            modifier = Modifier.height(48.dp),
                        )
                    }
                    Spacer(modifier = Modifier.weight(1f))
                    Button(
                        onClick = { onUpdateSettings(bkashInput, logoBase64, logoZoom, logoFit) },
                        enabled = !isBusy,
                        colors = ButtonDefaults.buttonColors(containerColor = CyanDark, contentColor = Color.White),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.height(48.dp).testTag("admin_save_logo_style_button"),
                    ) {
                        Text("স্টাইল সেভ", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }
    }
}
