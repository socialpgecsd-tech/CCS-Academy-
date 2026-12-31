package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.data.AppSettings
import com.example.data.Suggestion
import com.example.ui.components.AcademyLogo
import com.example.ui.theme.BkashPink
import com.example.ui.theme.BkashPinkBorder
import com.example.ui.theme.BkashPinkSoft
import com.example.ui.theme.CyanDark
import com.example.ui.theme.DocBlue
import com.example.ui.theme.DocBlueSoft
import com.example.ui.theme.NavyPrimary
import com.example.ui.theme.PdfRed
import com.example.ui.theme.PdfRedSoft
import com.example.util.toBengaliDigits

@Composable
fun BkashPaymentDialog(
    suggestion: Suggestion,
    appSettings: AppSettings,
    defaultStudentName: String,
    isBusy: Boolean,
    onDismiss: () -> Unit,
    onSubmit: (studentName: String, senderPhone: String, trxId: String) -> Unit,
    onCopiedToast: (String) -> Unit,
) {
    val clipboard = LocalClipboardManager.current
    var studentName by remember(suggestion.id) { mutableStateOf(defaultStudentName) }
    var senderPhone by remember(suggestion.id) { mutableStateOf("") }
    var trxId by remember(suggestion.id) { mutableStateOf("") }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            shape = RoundedCornerShape(22.dp),
            color = MaterialTheme.colorScheme.surface,
            shadowElevation = 12.dp,
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                // bKash Pink Header
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(BkashPink)
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.weight(1f),
                    ) {
                        AcademyLogo(
                            logoBase64 = appSettings.logoBase64,
                            logoZoom = appSettings.logoZoom,
                            logoFit = appSettings.logoFit,
                            size = 42.dp,
                            cornerRadius = 10.dp,
                            borderColor = Color.White.copy(alpha = 0.5f),
                        )
                        Column {
                            Text(
                                text = stringResource(R.string.payment_modal_title),
                                style = MaterialTheme.typography.titleMedium,
                                color = Color.White,
                            )
                            Text(
                                text = stringResource(R.string.payment_modal_subtitle),
                                style = MaterialTheme.typography.labelMedium,
                                color = Color(0xFFFCE7F3),
                            )
                        }
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("close_payment_dialog"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = stringResource(R.string.btn_close),
                            tint = Color.White,
                        )
                    }
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    // Item summary
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(2.dp),
                        ) {
                            Text(
                                text = suggestion.title,
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.primary,
                            )
                            Text(
                                text = "মোট মূল্য: ${suggestion.price.toBengaliDigits()} টাকা",
                                style = MaterialTheme.typography.bodySmall,
                                color = BkashPink,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }

                    // bKash Number copy box
                    Surface(
                        color = BkashPinkSoft,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, BkashPinkBorder),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = stringResource(R.string.bkash_personal_label),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = BkashPink,
                                )
                                Text(
                                    text = appSettings.bkashNumber,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = Color(0xFF1E293B),
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                            Button(
                                onClick = {
                                    clipboard.setText(AnnotatedString(appSettings.bkashNumber))
                                    onCopiedToast("বিকাশ নাম্বার কপি হয়েছে!")
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = BkashPink,
                                    contentColor = Color.White,
                                ),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("copy_bkash_button"),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.ContentCopy,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp),
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = stringResource(R.string.btn_copy),
                                    style = MaterialTheme.typography.labelLarge,
                                )
                            }
                        }
                    }

                    OutlinedTextField(
                        value = studentName,
                        onValueChange = { studentName = it },
                        label = { Text(stringResource(R.string.label_student_name)) },
                        placeholder = { Text(stringResource(R.string.hint_student_name)) },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("payment_name_input"),
                    )

                    OutlinedTextField(
                        value = senderPhone,
                        onValueChange = { senderPhone = it },
                        label = { Text(stringResource(R.string.label_sender_phone)) },
                        placeholder = { Text(stringResource(R.string.hint_sender_phone)) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("payment_phone_input"),
                    )

                    OutlinedTextField(
                        value = trxId,
                        onValueChange = { trxId = it.uppercase() },
                        label = { Text(stringResource(R.string.label_trx_id)) },
                        placeholder = { Text(stringResource(R.string.hint_trx_id)) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Characters),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("payment_trx_input"),
                    )

                    Button(
                        onClick = { onSubmit(studentName, senderPhone, trxId) },
                        enabled = !isBusy,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = BkashPink,
                            contentColor = Color.White,
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("submit_payment_button"),
                    ) {
                        if (isBusy) {
                            CircularProgressIndicator(
                                color = Color.White,
                                modifier = Modifier.size(20.dp),
                                strokeWidth = 2.dp,
                            )
                        } else {
                            Text(
                                text = stringResource(R.string.btn_submit_payment),
                                style = MaterialTheme.typography.labelLarge,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun FileViewerDialog(
    suggestion: Suggestion,
    onDismiss: () -> Unit,
    onToast: (String) -> Unit,
) {
    val context = LocalContext.current
    val isPdf = suggestion.type == "PDF"

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            shape = RoundedCornerShape(22.dp),
            color = MaterialTheme.colorScheme.surface,
            shadowElevation = 12.dp,
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(NavyPrimary)
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = suggestion.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("close_viewer_dialog"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = stringResource(R.string.btn_close),
                            tint = Color.White,
                        )
                    }
                }

                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Surface(
                            color = if (isPdf) PdfRedSoft else DocBlueSoft,
                            shape = RoundedCornerShape(50),
                        ) {
                            Text(
                                text = suggestion.type,
                                style = MaterialTheme.typography.labelMedium,
                                color = if (isPdf) PdfRed else DocBlue,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
                            )
                        }
                        Text(
                            text = suggestion.className,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }

                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 260.dp),
                    ) {
                        val contentText = buildString {
                            append(
                                suggestion.description.ifBlank {
                                    "এই সাজেশনের পূর্ণাঙ্গ কন্টেন্ট আপনার একাউন্টে সংরক্ষিত রয়েছে।"
                                }
                            )
                            append("\n\nপ্রস্তুতকারক: CCS Academy")
                            append("\nশ্রেণি: ${suggestion.className}")
                            append("\nফরম্যাট: ${suggestion.type}")
                        }
                        Text(
                            text = contentText,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier
                                .verticalScroll(rememberScrollState())
                                .padding(14.dp),
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End,
                    ) {
                        OutlinedButton(
                            onClick = onDismiss,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("viewer_close_button"),
                        ) {
                            Text(
                                text = stringResource(R.string.btn_close),
                                style = MaterialTheme.typography.labelLarge,
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(
                            onClick = {
                                if (suggestion.fileUrl.isNotBlank()) {
                                    try {
                                        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(suggestion.fileUrl))
                                        context.startActivity(intent)
                                    } catch (_: Exception) {
                                        onToast("ডাউনলোড লিংকটি খোলা যায়নি।")
                                    }
                                } else {
                                    val shareText = "${suggestion.title}\nশ্রেণি: ${suggestion.className}\nফরম্যাট: ${suggestion.type}\n\n${suggestion.description}\n\n— CCS Academy"
                                    val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                        type = "text/plain"
                                        putExtra(Intent.EXTRA_SUBJECT, suggestion.title)
                                        putExtra(Intent.EXTRA_TEXT, shareText)
                                    }
                                    context.startActivity(Intent.createChooser(shareIntent, "সাজেশন শেয়ার/সংরক্ষণ করুন"))
                                }
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = CyanDark,
                                contentColor = Color.White,
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("viewer_download_button"),
                        ) {
                            Icon(
                                imageVector = if (suggestion.fileUrl.isNotBlank()) Icons.Rounded.Download else Icons.Rounded.Share,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (suggestion.fileUrl.isNotBlank()) "ডাউনলোড করুন" else "সংরক্ষণ / শেয়ার",
                                style = MaterialTheme.typography.labelLarge,
                            )
                        }
                    }
                }
            }
        }
    }
}
