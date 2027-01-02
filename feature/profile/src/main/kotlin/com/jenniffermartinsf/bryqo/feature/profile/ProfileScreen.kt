package com.jenniffermartinsf.bryqo.feature.profile

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.BitmapFactory
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.result.contract.ActivityResultContracts.CreateDocument
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.MailOutline
import androidx.compose.material.icons.rounded.PhotoCamera
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.jenniffermartinsf.bryqo.core.designsystem.component.BrixAvatar
import com.jenniffermartinsf.bryqo.core.designsystem.component.BrixMood
import com.jenniffermartinsf.bryqo.core.designsystem.component.BryqoBackButton
import com.jenniffermartinsf.bryqo.core.designsystem.component.BryqoButtonState
import com.jenniffermartinsf.bryqo.core.designsystem.component.BryqoDivider
import com.jenniffermartinsf.bryqo.core.designsystem.component.BryqoMetric
import com.jenniffermartinsf.bryqo.core.designsystem.component.BryqoMetricStrip
import com.jenniffermartinsf.bryqo.core.designsystem.component.BryqoPrimaryButton
import com.jenniffermartinsf.bryqo.core.designsystem.component.BryqoRow
import com.jenniffermartinsf.bryqo.core.designsystem.component.BryqoScreen
import com.jenniffermartinsf.bryqo.core.designsystem.component.BryqoScreenTitle
import com.jenniffermartinsf.bryqo.core.designsystem.component.BryqoSectionTitle
import com.jenniffermartinsf.bryqo.core.designsystem.component.BryqoTextButton
import com.jenniffermartinsf.bryqo.core.designsystem.component.BryqoTextField
import com.jenniffermartinsf.bryqo.core.designsystem.component.BryqoTopicTitle
import com.jenniffermartinsf.bryqo.core.designsystem.component.formatted
import com.jenniffermartinsf.bryqo.core.designsystem.component.isHugeFont
import com.jenniffermartinsf.bryqo.core.designsystem.component.isLargeFont
import com.jenniffermartinsf.bryqo.core.designsystem.theme.BryqoTheme
import com.jenniffermartinsf.bryqo.domain.auth.Account
import com.jenniffermartinsf.bryqo.domain.gamification.DisplayName
import com.jenniffermartinsf.bryqo.domain.model.Level
import com.jenniffermartinsf.bryqo.domain.profile.ProfilePhoto
import com.jenniffermartinsf.bryqo.domain.subscription.PlanPeriod
import com.jenniffermartinsf.bryqo.domain.subscription.SubscriptionStatus
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private val MonoBold = TextStyle(
    fontFamily = FontFamily.Monospace,
    fontSize = 13.sp,
    lineHeight = 18.sp,
    fontWeight = FontWeight.Bold,
)

@Composable
internal fun ProfileScreen(
    onBack: (() -> Unit)? = null,
    onReviewOnboarding: (() -> Unit)? = null,
    viewModel: ProfileViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val deletion by viewModel.deletion.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val pickPhoto = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        viewModel.onPhotoPicked(uri?.toString())
    }
    val exportStatus by viewModel.exportStatus.collectAsStateWithLifecycle()
    val exportFileName = stringResource(R.string.feature_profile_export_file)
    val pickExportFile = rememberLauncherForActivityResult(CreateDocument("application/json")) { uri ->
        viewModel.saveExport(uri?.toString())
    }
    LaunchedEffect(exportStatus) {
        // Sem um app de arquivos no aparelho não há onde salvar: melhor avisar do que fechar o app.
        if (exportStatus == ExportStatus.READY) {
            viewModel.onExportPickerShown(opened = runCatching { pickExportFile.launch(exportFileName) }.isSuccess)
        }
    }
    val askPermission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) viewModel.setReminderEnabled(true) else viewModel.onNotificationPermissionDenied()
    }
    uiState?.let { state ->
        ProfileContent(
            uiState = state,
            onPickPhoto = {
                pickPhoto.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
            },
            onRemovePhoto = viewModel::removePhoto,
            onResetReviews = viewModel::resetReviews,
            onReviewOnboarding = onReviewOnboarding,
            onBack = onBack,
            onManageSubscription = viewModel::manageSubscription,
            exportStatus = exportStatus,
            onExportData = viewModel::gatherExport,
            onRename = viewModel::rename,
            onSignOut = viewModel::signOut,
            deletion = deletion,
            deletionActions = DeletionActions(
                onConfirmIdentity = viewModel::confirmIdentity,
                onDelete = viewModel::deleteAccount,
                onPasswordChange = viewModel::clearDeletionError,
                onCancel = viewModel::cancelDeletion,
            ),
            onResendVerification = viewModel::resendVerification,
            onReminderChange = { enabled ->
                val needsPermission = enabled &&
                    Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                    ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) !=
                    PackageManager.PERMISSION_GRANTED
                if (needsPermission) {
                    askPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
                } else {
                    viewModel.setReminderEnabled(enabled)
                }
            },
        )
    }
}

@Composable
internal fun ProfileContent(
    uiState: ProfileUiState,
    onPickPhoto: () -> Unit,
    onRemovePhoto: () -> Unit,
    onRename: (String) -> Unit,
    onReminderChange: (Boolean) -> Unit,
    onResetReviews: () -> Unit,
    /** `null` quando não há plano para refazer daqui (o Perfil aberto pelo paywall). */
    onReviewOnboarding: (() -> Unit)?,
    onSignOut: () -> Unit,
    onResendVerification: () -> Unit,
    deletion: AccountDeletion,
    deletionActions: DeletionActions,
    onBack: (() -> Unit)?,
    onManageSubscription: () -> Unit,
    exportStatus: ExportStatus,
    onExportData: () -> Unit,
) {
    var open by rememberSaveable { mutableStateOf<ProfileWindow?>(null) }
    val close = { open = null }
    BryqoScreen {
        Column(
            verticalArrangement = Arrangement.spacedBy(20.dp),
            modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(20.dp),
        ) {
            if (onBack != null) {
                BryqoBackButton(
                    onClick = onBack,
                    contentDescription = stringResource(R.string.feature_profile_back),
                    modifier = Modifier.offset(x = (-4).dp),
                )
            }
            BryqoScreenTitle(stringResource(R.string.feature_profile_title))
            Header(uiState, onPickPhoto, onRemovePhoto)
            BryqoDivider()
            Numbers(uiState)
            BryqoDivider()
            AccountSection(uiState, onEditName = { open = ProfileWindow.RENAME }, onResendVerification)
            BryqoDivider()
            uiState.subscription?.let { subscription ->
                SubscriptionSection(
                    subscription = subscription,
                    currentYear = uiState.currentMonth.year,
                    onManage = onManageSubscription,
                    onRefund = { open = ProfileWindow.REFUND },
                )
                BryqoDivider()
            }
            PreferencesSection(
                uiState = uiState,
                onReminderChange = onReminderChange,
                onResetReviews = { open = ProfileWindow.RESET_REVIEWS },
                onReviewOnboarding = onReviewOnboarding,
                onSignOut = { open = ProfileWindow.SIGN_OUT },
            )
            BryqoDivider()
            PrivacySection(
                exportStatus = exportStatus,
                onExportData = onExportData,
                onDeleteAccount = if (uiState.account != null) ({ open = ProfileWindow.DELETE_ACCOUNT }) else null,
            )
        }
    }
    when (open) {
        ProfileWindow.RENAME -> RenameSheet(
            current = uiState.displayName,
            onSave = { name ->
                onRename(name)
                close()
            },
            onDismiss = close,
        )
        ProfileWindow.REFUND -> RefundDialog(onDismiss = close)
        ProfileWindow.RESET_REVIEWS -> ConfirmDialog(
            title = R.string.feature_profile_reset_reviews_title,
            message = R.string.feature_profile_reset_reviews_message,
            confirm = R.string.feature_profile_reset_reviews,
            cancel = R.string.feature_profile_cancel,
            onConfirm = onResetReviews,
            onDismiss = close,
        )
        ProfileWindow.SIGN_OUT -> ConfirmDialog(
            title = R.string.feature_profile_sign_out_title,
            message = R.string.feature_profile_sign_out_message,
            confirm = R.string.feature_profile_sign_out_confirm,
            cancel = R.string.feature_profile_sign_out_cancel,
            onConfirm = onSignOut,
            onDismiss = close,
        )
        ProfileWindow.DELETE_ACCOUNT -> uiState.account?.let { account ->
            DeleteAccountWindow(
                hasPassword = account.hasPassword,
                isSubscribed = uiState.subscription?.isPurchase == true,
                onManageSubscription = onManageSubscription,
                deletion = deletion,
                actions = deletionActions.copy(
                    onCancel = {
                        close()
                        deletionActions.onCancel()
                    },
                ),
            )
        }
        null -> Unit
    }
}

/** O que pode estar aberto por cima do Perfil: uma coisa por vez. */
private enum class ProfileWindow { RENAME, REFUND, RESET_REVIEWS, SIGN_OUT, DELETE_ACCOUNT }

@Composable
private fun ConfirmDialog(
    title: Int,
    message: Int,
    confirm: Int,
    cancel: Int,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(title)) },
        text = { Text(stringResource(message)) },
        confirmButton = {
            TextButton(onClick = {
                onDismiss()
                onConfirm()
            }) { Text(stringResource(confirm), color = BryqoTheme.colors.error) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(cancel)) } },
        containerColor = BryqoTheme.colors.surface,
    )
}

@Composable
private fun Header(uiState: ProfileUiState, onPickPhoto: () -> Unit, onRemovePhoto: () -> Unit) {
    val colors = BryqoTheme.colors
    val texts: @Composable (Modifier) -> Unit = { modifier ->
        Column(modifier, verticalArrangement = Arrangement.spacedBy(4.dp)) {
            BryqoTopicTitle(
                uiState.displayName.ifEmpty { stringResource(R.string.feature_profile_no_name) },
                size = 28.sp,
            )
            Text(subtitle(uiState), style = MaterialTheme.typography.bodyMedium, color = colors.textSecondary)
        }
    }
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        if (isHugeFont) {
            PhotoButton(uiState, onPickPhoto, onRemovePhoto)
            texts(Modifier)
        } else {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                PhotoButton(uiState, onPickPhoto, onRemovePhoto)
                texts(Modifier.weight(1f))
            }
        }
        if (uiState.photoStatus == PhotoStatus.ERROR) {
            Text(
                stringResource(R.string.feature_profile_photo_error),
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                color = colors.error,
                modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
            )
        }
    }
}

@Composable
private fun PhotoButton(uiState: ProfileUiState, onPickPhoto: () -> Unit, onRemovePhoto: () -> Unit) {
    val colors = BryqoTheme.colors
    var menuOpen by remember { mutableStateOf(false) }
    val label = stringResource(
        if (uiState.photo == null) R.string.feature_profile_photo_choose else R.string.feature_profile_photo_change,
    )
    Box {
        Box(
            Modifier
                .size(96.dp)
                .clip(CircleShape)
                .clickable(enabled = uiState.photoStatus != PhotoStatus.LOADING, role = Role.Button) {
                    if (uiState.photo == null) onPickPhoto() else menuOpen = true
                }
                .semantics { contentDescription = label },
        ) { Avatar(uiState.photo, uiState.photoStatus == PhotoStatus.LOADING) }
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .offset(x = 2.dp, y = 2.dp)
                .size(32.dp)
                .background(colors.background, CircleShape)
                .padding(2.dp)
                .background(colors.primary, CircleShape),
        ) {
            Icon(
                Icons.Rounded.PhotoCamera,
                contentDescription = null,
                tint = colors.onPrimary,
                modifier = Modifier.size(16.dp),
            )
        }
        DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
            DropdownMenuItem(
                text = { Text(stringResource(R.string.feature_profile_photo_menu_change)) },
                onClick = {
                    menuOpen = false
                    onPickPhoto()
                },
            )
            DropdownMenuItem(
                text = { Text(stringResource(R.string.feature_profile_photo_menu_brix)) },
                onClick = {
                    menuOpen = false
                    onRemovePhoto()
                },
            )
        }
    }
}

/** A foto da pessoa ou, sem foto, o Brix. */
@Composable
private fun Avatar(photo: ProfilePhoto?, loading: Boolean) {
    val colors = BryqoTheme.colors
    val bitmap by produceState<ImageBitmap?>(null, photo) {
        value = photo?.let { withContext(Dispatchers.IO) { BitmapFactory.decodeFile(it.path)?.asImageBitmap() } }
    }
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .fillMaxSize()
            .background(colors.elevatedSurface)
            .border(1.5.dp, colors.primary.copy(alpha = 0.7f), CircleShape),
    ) {
        val image = bitmap
        if (image != null) {
            Image(image, contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
        } else {
            BrixAvatar(mood = BrixMood.HAPPY, size = 72.dp)
        }
        if (loading) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.45f)),
            ) {
                CircularProgressIndicator(color = colors.primary, strokeWidth = 3.dp, modifier = Modifier.size(32.dp))
            }
        }
    }
}

@Composable
private fun subtitle(uiState: ProfileUiState): String {
    val since = uiState.memberSince ?: return uiState.level.name
    return stringResource(
        R.string.feature_profile_member_since,
        memberSinceLabel(since, uiState.currentMonth),
        uiState.level.name,
    )
}

/** "novembro" no mesmo ano; "novembro de 2025" em outro ano. */
internal fun memberSinceLabel(since: YearMonth, current: YearMonth): String {
    val locale = Locale.forLanguageTag("pt-BR")
    val month = since.format(DateTimeFormatter.ofPattern("LLLL", locale)).lowercase(locale)
    return if (since.year == current.year) month else "$month de ${since.year}"
}

@Composable
private fun Numbers(uiState: ProfileUiState) {
    val colors = BryqoTheme.colors
    BryqoMetricStrip(
        listOf(
            BryqoMetric(
                uiState.streakDays.formatted(),
                pluralStringResource(R.plurals.feature_profile_days, uiState.streakDays),
                colors.coral,
            ),
            BryqoMetric(uiState.xp.formatted(), stringResource(R.string.feature_profile_xp), colors.sun),
            BryqoMetric(
                uiState.completedLessons.formatted(),
                pluralStringResource(R.plurals.feature_profile_lessons, uiState.completedLessons),
                colors.success,
            ),
        ),
    )
}

@Composable
private fun AccountSection(uiState: ProfileUiState, onEditName: () -> Unit, onResendVerification: () -> Unit) {
    val colors = BryqoTheme.colors
    val account = uiState.account
    Column {
        BryqoSectionTitle(stringResource(R.string.feature_profile_account_section))
        ValueRow(
            label = stringResource(R.string.feature_profile_name),
            value = uiState.displayName.ifEmpty { stringResource(R.string.feature_profile_no_name) },
            onClick = onEditName,
            onClickLabel = stringResource(R.string.feature_profile_edit_name),
        ) { RowIcon(Icons.Rounded.Edit) }
        BryqoDivider()
        ValueRow(
            label = stringResource(
                if (account == null) R.string.feature_profile_account_section else R.string.feature_profile_email,
            ),
            value = account?.email ?: stringResource(R.string.feature_profile_no_account),
        ) {
            if (account != null) {
                val verified = account.isEmailVerified
                Text(
                    stringResource(
                        if (verified) R.string.feature_profile_verified else R.string.feature_profile_not_verified,
                    ),
                    style = MonoBold,
                    color = if (verified) colors.success else colors.sun,
                )
            }
        }
        if (account != null && !account.isEmailVerified) {
            BryqoDivider()
            val (message, tint) = when (uiState.verificationStatus) {
                VerificationStatus.IDLE -> R.string.feature_profile_verify_hint to colors.textSecondary
                VerificationStatus.SENDING -> R.string.feature_profile_verify_sending to colors.textSecondary
                VerificationStatus.SENT -> R.string.feature_profile_verify_sent to colors.success
                VerificationStatus.TOO_MANY -> R.string.feature_profile_verify_too_many to colors.sun
                VerificationStatus.ERROR -> R.string.feature_profile_verify_error to colors.error
            }
            StatusRow(
                title = stringResource(R.string.feature_profile_verify_resend),
                status = stringResource(message),
                statusTint = tint,
                enabled = uiState.verificationStatus != VerificationStatus.SENDING,
                onClick = onResendVerification,
            ) { RowIcon(Icons.Rounded.MailOutline) }
        }
    }
}

@Composable
private fun SubscriptionSection(
    subscription: SubscriptionStatus.Active,
    currentYear: Int,
    onManage: () -> Unit,
    onRefund: () -> Unit,
) {
    Column {
        BryqoSectionTitle(stringResource(R.string.feature_profile_subscription_section))
        ValueRow(
            label = stringResource(
                when (subscription.period) {
                    PlanPeriod.ANNUAL -> R.string.feature_profile_subscription_annual
                    PlanPeriod.MONTHLY -> R.string.feature_profile_subscription_monthly
                    null -> R.string.feature_profile_subscription_granted
                },
            ),
            value = subscriptionValue(subscription, currentYear),
        )
        if (subscription.isPurchase) {
            BryqoDivider()
            BryqoRow(stringResource(R.string.feature_profile_subscription_manage), onClick = onManage) {
                RowIcon(Icons.AutoMirrored.Rounded.OpenInNew)
            }
            BryqoDivider()
            BryqoRow(stringResource(R.string.feature_profile_refund), onClick = onRefund) {
                RowIcon(Icons.AutoMirrored.Rounded.KeyboardArrowRight)
            }
        }
    }
}

@Composable
private fun PreferencesSection(
    uiState: ProfileUiState,
    onReminderChange: (Boolean) -> Unit,
    onResetReviews: () -> Unit,
    onReviewOnboarding: (() -> Unit)?,
    onSignOut: () -> Unit,
) {
    val colors = BryqoTheme.colors
    Column {
        BryqoSectionTitle(stringResource(R.string.feature_profile_preferences_section))
        BryqoRow(
            title = stringResource(R.string.feature_profile_reminder_title),
            detail = stringResource(R.string.feature_profile_reminder_description),
            modifier = Modifier.toggleable(
                value = uiState.reminderEnabled,
                role = Role.Switch,
                onValueChange = onReminderChange,
            ),
        ) {
            // A linha inteira liga e desliga; o interruptor só mostra o estado.
            Switch(
                checked = uiState.reminderEnabled,
                onCheckedChange = null,
                colors = SwitchDefaults.colors(
                    checkedTrackColor = colors.primary,
                    checkedThumbColor = colors.onPrimary,
                    checkedBorderColor = colors.primary,
                    uncheckedTrackColor = colors.elevatedSurface,
                    uncheckedThumbColor = colors.textSecondary,
                    uncheckedBorderColor = colors.border,
                ),
            )
        }
        if (uiState.reminderBlocked) ReminderBlocked()
        BryqoDivider()
        BryqoRow(
            stringResource(R.string.feature_profile_reset_reviews),
            detail = stringResource(R.string.feature_profile_reset_reviews_hint),
            onClick = onResetReviews,
        ) { RowIcon(Icons.Rounded.Replay) }
        if (onReviewOnboarding != null) {
            BryqoDivider()
            BryqoRow(
                stringResource(R.string.feature_profile_review_onboarding),
                detail = stringResource(R.string.feature_profile_review_onboarding_hint),
                onClick = onReviewOnboarding,
            ) { RowIcon(Icons.AutoMirrored.Rounded.KeyboardArrowRight) }
        }
        BryqoDivider()
        BryqoRow(
            stringResource(R.string.feature_profile_sign_out),
            tint = colors.coral,
            onClick = onSignOut,
        ) { RowIcon(Icons.AutoMirrored.Rounded.Logout, colors.coral) }
    }
}

@Composable
private fun ReminderBlocked() {
    val context = LocalContext.current
    Column {
        Text(
            stringResource(R.string.feature_profile_reminder_blocked),
            style = MaterialTheme.typography.bodyMedium,
            color = BryqoTheme.colors.sun,
            modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
        )
        BryqoTextButton(
            stringResource(R.string.feature_profile_reminder_settings),
            onClick = {
                val settings = Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
                    .putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
                runCatching { context.startActivity(settings) }
            },
        )
    }
}

@Composable
private fun PrivacySection(exportStatus: ExportStatus, onExportData: () -> Unit, onDeleteAccount: (() -> Unit)?) {
    val colors = BryqoTheme.colors
    Column {
        BryqoSectionTitle(stringResource(R.string.feature_profile_legal_section))
        LegalRow(R.string.feature_profile_privacy, R.string.feature_profile_privacy_url)
        BryqoDivider()
        LegalRow(R.string.feature_profile_terms, R.string.feature_profile_terms_url)
        BryqoDivider()
        val (message, tint) = when (exportStatus) {
            ExportStatus.IDLE, ExportStatus.CHOOSING -> R.string.feature_profile_export_hint to colors.textSecondary
            ExportStatus.GATHERING, ExportStatus.READY ->
                R.string.feature_profile_export_gathering to colors.textSecondary
            ExportStatus.SAVING -> R.string.feature_profile_export_saving to colors.textSecondary
            ExportStatus.SAVED -> R.string.feature_profile_export_saved to colors.success
            ExportStatus.NETWORK -> R.string.feature_profile_export_network to colors.error
            ExportStatus.ERROR -> R.string.feature_profile_export_error to colors.error
        }
        StatusRow(
            title = stringResource(R.string.feature_profile_export),
            status = stringResource(message),
            statusTint = tint,
            enabled = !exportStatus.isBusy,
            onClick = onExportData,
        ) { RowIcon(Icons.Rounded.Download) }
        if (onDeleteAccount != null) {
            BryqoDivider()
            BryqoRow(
                stringResource(R.string.feature_profile_delete),
                tint = colors.error,
                onClick = onDeleteAccount,
            ) { RowIcon(Icons.Rounded.DeleteOutline, colors.error) }
        }
    }
}

@Composable
private fun LegalRow(label: Int, url: Int) {
    val uriHandler = LocalUriHandler.current
    val address = stringResource(url)
    // Sem navegador no aparelho não há o que abrir: melhor nada do que fechar o app.
    BryqoRow(stringResource(label), onClick = { runCatching { uriHandler.openUri(address) } }) {
        RowIcon(Icons.AutoMirrored.Rounded.OpenInNew)
    }
}

@Composable
private fun RowIcon(icon: ImageVector, tint: Color = BryqoTheme.colors.textSecondary) {
    Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(20.dp))
}

/** Um rótulo pequeno em cima do valor que ele nomeia. */
@Composable
private fun ValueRow(
    label: String,
    value: String,
    onClick: (() -> Unit)? = null,
    onClickLabel: String? = null,
    trailing: @Composable () -> Unit = {},
) {
    val colors = BryqoTheme.colors
    val container = Modifier
        .fillMaxWidth()
        .then(
            if (onClick != null) {
                Modifier.clickable(onClickLabel = onClickLabel, role = Role.Button, onClick = onClick)
            } else {
                Modifier.semantics(mergeDescendants = true) {}
            },
        )
        .padding(vertical = 14.dp)
    val texts: @Composable (Modifier) -> Unit = { modifier ->
        Column(modifier, verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                label,
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                color = colors.textSecondary,
            )
            Text(value, style = MaterialTheme.typography.titleMedium, color = colors.textPrimary)
        }
    }
    if (isLargeFont) {
        Column(container, verticalArrangement = Arrangement.spacedBy(8.dp)) {
            texts(Modifier)
            trailing()
        }
    } else {
        Row(
            container,
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            texts(Modifier.weight(1f))
            trailing()
        }
    }
}

/** Uma ação que conta embaixo dela como está indo. */
@Composable
private fun StatusRow(
    title: String,
    status: String,
    statusTint: Color,
    enabled: Boolean,
    onClick: () -> Unit,
    trailing: @Composable () -> Unit,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick)
            .padding(vertical = 14.dp),
    ) {
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium, color = BryqoTheme.colors.textPrimary)
            Text(
                status,
                style = MaterialTheme.typography.bodyMedium,
                color = statusTint,
                modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
            )
        }
        trailing()
    }
}

/** O Google decide os pedidos das primeiras 48 horas; depois, quem devolve é quem fez o app. */
@Composable
private fun RefundDialog(onDismiss: () -> Unit) {
    val uriHandler = LocalUriHandler.current
    val storeUrl = stringResource(R.string.feature_profile_refund_store_url)
    val emailUrl = stringResource(R.string.feature_profile_refund_email_url)
    // Sem navegador ou app de e-mail não há o que abrir: o endereço está escrito no texto.
    val open: (String) -> Unit = { address ->
        runCatching { uriHandler.openUri(address) }
        onDismiss()
    }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.feature_profile_refund)) },
        text = { Text(stringResource(R.string.feature_profile_refund_message)) },
        confirmButton = {
            TextButton(onClick = { open(storeUrl) }) { Text(stringResource(R.string.feature_profile_refund_store)) }
        },
        dismissButton = {
            TextButton(onClick = { open(emailUrl) }) { Text(stringResource(R.string.feature_profile_refund_email)) }
        },
        containerColor = BryqoTheme.colors.surface,
    )
}

/** O Google nem sempre informa a data: sem ela, o cartão diz só o que se sabe. */
@Composable
private fun subscriptionValue(subscription: SubscriptionStatus.Active, currentYear: Int): String {
    val until = subscription.until?.let { subscriptionDateLabel(it, currentYear) }
    return when {
        until != null && subscription.willRenew -> stringResource(R.string.feature_profile_subscription_renews, until)
        until != null -> stringResource(R.string.feature_profile_subscription_ends, until)
        subscription.willRenew -> stringResource(R.string.feature_profile_subscription_renews_no_date)
        subscription.isPurchase -> stringResource(R.string.feature_profile_subscription_ends_no_date)
        else -> stringResource(R.string.feature_profile_subscription_granted_no_date)
    }
}

/** "22 de janeiro" no mesmo ano; "22 de dezembro de 2027" em outro. */
internal fun subscriptionDateLabel(date: LocalDate, currentYear: Int): String {
    val day = if (date.dayOfMonth == 1) "1º" else "d"
    val pattern = if (date.year == currentYear) "$day 'de' MMMM" else "$day 'de' MMMM 'de' yyyy"
    return date.format(DateTimeFormatter.ofPattern(pattern, Locale.forLanguageTag("pt-BR")))
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun RenameSheet(current: String, onSave: (String) -> Unit, onDismiss: () -> Unit) {
    val state = rememberTextFieldState(current)
    val tooLong = Character.codePointCount(state.text, 0, state.text.length) > DisplayName.MAX_LENGTH
    val canSave = state.text.isNotBlank() && !tooLong
    val focusRequester = remember { FocusRequester() }
    // Abre já com o teclado, pronto para corrigir o nome.
    LaunchedEffect(Unit) { focusRequester.requestFocus() }
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = BryqoTheme.colors.surface,
        dragHandle = {
            Box(
                Modifier
                    .padding(vertical = 12.dp)
                    .size(width = 36.dp, height = 4.dp)
                    .background(BryqoTheme.colors.border, CircleShape),
            )
        },
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.padding(start = 20.dp, end = 20.dp, bottom = 32.dp),
        ) {
            Text(
                stringResource(R.string.feature_profile_rename_title),
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.SemiBold),
                color = BryqoTheme.colors.textPrimary,
                modifier = Modifier.semantics { heading() },
            )
            BryqoTextField(
                state = state,
                label = stringResource(R.string.feature_profile_name),
                error = if (tooLong) {
                    stringResource(R.string.feature_profile_rename_too_long, DisplayName.MAX_LENGTH)
                } else {
                    null
                },
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Words,
                    imeAction = ImeAction.Done,
                ),
                onKeyboardAction = { if (canSave) onSave(state.text.toString()) },
                modifier = Modifier.focusRequester(focusRequester),
            )
            BryqoPrimaryButton(
                text = stringResource(R.string.feature_profile_rename_save),
                onClick = { onSave(state.text.toString()) },
                state = when {
                    canSave -> BryqoButtonState.Normal
                    tooLong -> BryqoButtonState.Disabled(
                        stringResource(R.string.feature_profile_rename_too_long, DisplayName.MAX_LENGTH),
                    )
                    else -> BryqoButtonState.Disabled(stringResource(R.string.feature_profile_rename_missing))
                },
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@Preview(widthDp = 390, heightDp = 1500)
@Preview(widthDp = 360, heightDp = 2600, fontScale = 2f)
@Composable
private fun ProfilePreview() {
    BryqoTheme {
        ProfileContent(
            ProfileUiState(
                displayName = "Jenni",
                memberSince = YearMonth.of(2026, 11),
                currentMonth = YearMonth.of(2026, 12),
                level = Level.forXp(30),
                xp = 30,
                streakDays = 1,
                completedLessons = 2,
                account = Account("uid-jenni", "jenni@bryqo.app", isEmailVerified = true),
                photo = null,
                photoStatus = PhotoStatus.IDLE,
                reminderEnabled = true,
                reminderBlocked = false,
            ),
            onPickPhoto = {},
            onRemovePhoto = {},
            onRename = {},
            onReminderChange = {},
            onResetReviews = {},
            onReviewOnboarding = {},
            onSignOut = {},
            deletion = AccountDeletion(),
            deletionActions = DeletionActions(),
            onBack = null,
            onManageSubscription = {},
            exportStatus = ExportStatus.IDLE,
            onExportData = {},
            onResendVerification = {},
        )
    }
}
