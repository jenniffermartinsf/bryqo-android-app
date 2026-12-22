package com.jenniffermartinsf.bryqo.feature.profile

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.BitmapFactory
import android.os.Build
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
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.MailOutline
import androidx.compose.material.icons.rounded.PersonOutline
import androidx.compose.material.icons.rounded.PhotoCamera
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Brush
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
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.jenniffermartinsf.bryqo.core.designsystem.component.BrixAvatar
import com.jenniffermartinsf.bryqo.core.designsystem.component.BrixMood
import com.jenniffermartinsf.bryqo.core.designsystem.component.BryqoBackButton
import com.jenniffermartinsf.bryqo.core.designsystem.component.BryqoPrimaryButton
import com.jenniffermartinsf.bryqo.core.designsystem.component.BryqoTextField
import com.jenniffermartinsf.bryqo.core.designsystem.theme.BryqoLayout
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
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.withContext

private object ProfileColors {
    val AvatarTop = Color(0xFF469A5C)
    val AvatarBottom = Color(0xFF1F6354)
    val IconBox = Color(0xFF262B27)
    val VerifiedChip = Color(0xFF2D3C31)
    val NeutralChip = Color(0xFF262B27)
    val SwitchThumb = Color(0xFF00391B)
    val SwitchTrackOff = Color(0xFF313631)
}

private val CardShape = RoundedCornerShape(20.dp)

private val MonoChip = TextStyle(fontFamily = FontFamily.Monospace, fontSize = 12.sp, fontWeight = FontWeight.Medium)

@Composable
internal fun ProfileScreen(onBack: (() -> Unit)? = null, viewModel: ProfileViewModel = hiltViewModel()) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val deleteStatus by viewModel.deleteStatus.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val pickPhoto = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        viewModel.onPhotoPicked(uri?.toString())
    }
    val exportStatus by viewModel.exportStatus.collectAsStateWithLifecycle()
    val exportFileName = stringResource(R.string.feature_profile_export_file)
    val pickExportFile = rememberLauncherForActivityResult(CreateDocument("application/json")) { uri ->
        viewModel.exportData(uri?.toString())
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
            onBack = onBack,
            onManageSubscription = viewModel::manageSubscription,
            exportStatus = exportStatus,
            // Sem um app de arquivos no aparelho não há onde salvar: melhor nada do que fechar o app.
            onExportData = { runCatching { pickExportFile.launch(exportFileName) } },
            onRename = viewModel::rename,
            onSignOut = viewModel::signOut,
            deleteStatus = deleteStatus,
            onDeleteAccount = viewModel::deleteAccount,
            onClearDeleteError = viewModel::clearDeleteError,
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
    onSignOut: () -> Unit,
    onResendVerification: () -> Unit,
    deleteStatus: DeleteStatus,
    onDeleteAccount: (password: String?) -> Unit,
    onClearDeleteError: () -> Unit,
    onBack: (() -> Unit)?,
    onManageSubscription: () -> Unit,
    exportStatus: ExportStatus,
    onExportData: () -> Unit,
) {
    var confirmingDelete by rememberSaveable { mutableStateOf(false) }
    var editingName by rememberSaveable { mutableStateOf(false) }
    var confirmingSignOut by rememberSaveable { mutableStateOf(false) }
    var askingRefund by rememberSaveable { mutableStateOf(false) }
    Box(
        contentAlignment = Alignment.TopCenter,
        modifier = Modifier
            .fillMaxSize()
            .background(BryqoTheme.colors.background),
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier
                .widthIn(max = BryqoLayout.readableWidth)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 16.dp),
        ) {
            if (onBack != null) {
                BryqoBackButton(onClick = onBack, contentDescription = stringResource(R.string.feature_profile_back))
            }
            Text(
                stringResource(R.string.feature_profile_title),
                style = MaterialTheme.typography.headlineLarge.copy(fontWeight = FontWeight.Bold),
                color = BryqoTheme.colors.textPrimary,
                modifier = Modifier.semantics { heading() },
            )
            HeaderCard(uiState, onPickPhoto, onRemovePhoto)
            StatsRow(uiState)
            SectionTitle(stringResource(R.string.feature_profile_account_section))
            AccountCard(uiState, onEditName = { editingName = true }, onResendVerification = onResendVerification)
            uiState.subscription?.let { subscription ->
                SectionTitle(stringResource(R.string.feature_profile_subscription_section))
                SubscriptionCard(
                    subscription = subscription,
                    currentYear = uiState.currentMonth.year,
                    onManage = onManageSubscription,
                    onRefund = { askingRefund = true },
                )
            }
            SectionTitle(stringResource(R.string.feature_profile_notifications_section))
            ReminderCard(uiState, onReminderChange)
            SectionTitle(stringResource(R.string.feature_profile_legal_section))
            LegalCard(exportStatus, onExportData)
            SignOutButton(onClick = { confirmingSignOut = true })
            if (uiState.account != null) DeleteAccountButton(onClick = { confirmingDelete = true })
        }
    }
    if (askingRefund) RefundDialog(onDismiss = { askingRefund = false })
    if (confirmingSignOut) {
        AlertDialog(
            onDismissRequest = { confirmingSignOut = false },
            title = { Text(stringResource(R.string.feature_profile_sign_out_title)) },
            text = { Text(stringResource(R.string.feature_profile_sign_out_message)) },
            confirmButton = {
                TextButton(onClick = {
                    confirmingSignOut = false
                    onSignOut()
                }) { Text(stringResource(R.string.feature_profile_sign_out_confirm), color = BryqoTheme.colors.error) }
            },
            dismissButton = {
                TextButton(onClick = { confirmingSignOut = false }) {
                    Text(stringResource(R.string.feature_profile_sign_out_cancel))
                }
            },
            containerColor = BryqoTheme.colors.surface,
        )
    }
    val account = uiState.account
    if (confirmingDelete && account != null) {
        DeleteAccountDialog(
            hasPassword = account.hasPassword,
            isSubscribed = uiState.subscription?.isPurchase == true,
            onManageSubscription = onManageSubscription,
            status = deleteStatus,
            onConfirm = onDeleteAccount,
            onPasswordChange = onClearDeleteError,
            onDismiss = {
                confirmingDelete = false
                onClearDeleteError()
            },
        )
    }
    if (editingName) {
        RenameSheet(
            current = uiState.displayName,
            onSave = { name ->
                onRename(name)
                editingName = false
            },
            onDismiss = { editingName = false },
        )
    }
}

@Composable
private fun HeaderCard(uiState: ProfileUiState, onPickPhoto: () -> Unit, onRemovePhoto: () -> Unit) {
    val colors = BryqoTheme.colors
    var menuOpen by remember { mutableStateOf(false) }
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .fillMaxWidth()
            .background(colors.surface, RoundedCornerShape(24.dp))
            .border(1.dp, colors.border, RoundedCornerShape(24.dp))
            .padding(horizontal = 20.dp, vertical = 24.dp),
    ) {
        val photoLabel = stringResource(
            if (uiState.photo == null) R.string.feature_profile_photo_choose else R.string.feature_profile_photo_change,
        )
        Box {
            Box(
                modifier = Modifier
                    .size(104.dp)
                    .clip(CircleShape)
                    .clickable(
                        enabled = uiState.photoStatus != PhotoStatus.LOADING,
                        role = Role.Button,
                        onClickLabel = photoLabel,
                    ) { if (uiState.photo == null) onPickPhoto() else menuOpen = true }
                    .semantics { contentDescription = photoLabel },
            ) {
                Avatar(uiState.photo, uiState.photoStatus == PhotoStatus.LOADING)
            }
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .offset(x = 4.dp, y = 2.dp)
                    .size(32.dp)
                    .background(colors.surface, CircleShape)
                    .padding(3.dp)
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
        Spacer(Modifier.height(14.dp))
        Text(
            uiState.displayName.ifEmpty { stringResource(R.string.feature_profile_no_name) },
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.SemiBold, fontSize = 22.sp),
            color = colors.textPrimary,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(6.dp))
        Text(
            subtitle(uiState),
            style = MaterialTheme.typography.bodyMedium,
            color = colors.textSecondary,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(4.dp))
        val error = uiState.photoStatus == PhotoStatus.ERROR
        Text(
            stringResource(
                when {
                    error -> R.string.feature_profile_photo_error
                    uiState.photo == null -> R.string.feature_profile_photo_hint
                    else -> R.string.feature_profile_photo_hint_change
                },
            ),
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
            color = if (error) colors.error else colors.textPrimary,
            textAlign = TextAlign.Center,
        )
    }
}

/** A foto da pessoa ou, sem foto, o Brix feliz num fundo verde. */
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
            .background(Brush.verticalGradient(listOf(ProfileColors.AvatarTop, ProfileColors.AvatarBottom)))
            .border(3.dp, colors.primary, CircleShape),
    ) {
        val image = bitmap
        if (image != null) {
            Image(
                image,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(3.dp)
                    .clip(CircleShape),
            )
        } else {
            BrixAvatar(mood = BrixMood.HAPPY, size = 78.dp, modifier = Modifier.offset(y = 5.dp))
        }
        if (loading) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.45f)),
            ) {
                CircularProgressIndicator(color = colors.primary, strokeWidth = 3.dp, modifier = Modifier.size(32.dp))
            }
        }
    }
}

@Composable
private fun subtitle(uiState: ProfileUiState): String {
    val level = stringResource(R.string.feature_profile_level, uiState.level.name)
    val since = uiState.memberSince ?: return level
    return stringResource(R.string.feature_profile_member_since, memberSinceLabel(since, uiState.currentMonth), level)
}

/** "novembro" no mesmo ano; "novembro de 2025" em outro ano. */
internal fun memberSinceLabel(since: YearMonth, current: YearMonth): String {
    val locale = Locale.forLanguageTag("pt-BR")
    val month = since.format(DateTimeFormatter.ofPattern("LLLL", locale)).lowercase(locale)
    return if (since.year == current.year) month else "$month de ${since.year}"
}

@Composable
private fun StatsRow(uiState: ProfileUiState) {
    val colors = BryqoTheme.colors
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.height(IntrinsicSize.Min)) {
        StatCard(
            Icons.Rounded.LocalFireDepartment,
            colors.coral,
            uiState.streakDays,
            stringResource(
                if (uiState.streakDays ==
                    1
                ) {
                    R.string.feature_profile_day
                } else {
                    R.string.feature_profile_days
                },
            ),
            pluralStringResource(R.plurals.feature_profile_streak_a11y, uiState.streakDays, uiState.streakDays),
        )
        StatCard(
            Icons.Rounded.Star,
            colors.sun,
            uiState.xp,
            stringResource(R.string.feature_profile_xp),
            stringResource(R.string.feature_profile_xp_a11y, uiState.xp),
        )
        StatCard(
            Icons.Rounded.CheckCircle,
            colors.primary,
            uiState.completedLessons,
            stringResource(
                if (uiState.completedLessons ==
                    1
                ) {
                    R.string.feature_profile_lesson
                } else {
                    R.string.feature_profile_lessons
                },
            ),
            pluralStringResource(
                R.plurals.feature_profile_lessons_a11y,
                uiState.completedLessons,
                uiState.completedLessons,
            ),
        )
    }
}

@Composable
private fun RowScope.StatCard(icon: ImageVector, tint: Color, value: Int, label: String, description: String) {
    val colors = BryqoTheme.colors
    val shape = RoundedCornerShape(18.dp)
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .weight(1f)
            .fillMaxHeight()
            .background(colors.surface, shape)
            .background(tint.copy(alpha = 0.07f), shape)
            .border(1.dp, tint.copy(alpha = 0.45f), shape)
            .padding(vertical = 14.dp, horizontal = 8.dp)
            .clearAndSetSemantics { contentDescription = description },
    ) {
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(22.dp))
        Spacer(Modifier.height(6.dp))
        Text(
            value.toString(),
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold, fontSize = 22.sp),
            color = colors.textPrimary,
        )
        Spacer(Modifier.height(2.dp))
        Text(
            label,
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
            color = colors.textSecondary,
        )
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(
        text,
        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.SemiBold),
        color = BryqoTheme.colors.textPrimary,
        modifier = Modifier
            .padding(top = 8.dp)
            .semantics { heading() },
    )
}

@Composable
private fun SignOutButton(onClick: () -> Unit) {
    val colors = BryqoTheme.colors
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
        modifier = Modifier
            .padding(top = 8.dp)
            .fillMaxWidth()
            .clip(CardShape)
            .border(1.dp, colors.border, CardShape)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(vertical = 16.dp),
    ) {
        Icon(
            Icons.AutoMirrored.Rounded.Logout,
            contentDescription = null,
            tint = colors.error,
            modifier = Modifier.size(20.dp),
        )
        Spacer(Modifier.width(10.dp))
        Text(
            stringResource(R.string.feature_profile_sign_out),
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
            color = colors.error,
        )
    }
}

/** Discreto de propósito: existe para quem procura, sem disputar com o "Sair da conta". */
@Composable
private fun DeleteAccountButton(onClick: () -> Unit) {
    TextButton(onClick = onClick, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) {
        Text(stringResource(R.string.feature_profile_delete), color = BryqoTheme.colors.textSecondary)
    }
}

/** Enquanto apaga, a janela não fecha: a pessoa precisa saber se deu certo. */
@Composable
private fun DeleteAccountDialog(
    hasPassword: Boolean,
    isSubscribed: Boolean,
    onManageSubscription: () -> Unit,
    status: DeleteStatus,
    onConfirm: (password: String?) -> Unit,
    onPasswordChange: () -> Unit,
    onDismiss: () -> Unit,
) {
    val colors = BryqoTheme.colors
    val deleting = status == DeleteStatus.DELETING
    // `remember`, e não `rememberTextFieldState`: a senha não pode ir para o estado salvo da tela.
    val password = remember { TextFieldState() }
    LaunchedEffect(password) { snapshotFlow { password.text.toString() }.drop(1).collect { onPasswordChange() } }
    val canConfirm = !deleting && (!hasPassword || password.text.isNotEmpty())
    val confirm = { onConfirm(if (hasPassword) password.text.toString() else null) }
    val error = deleteError(status, hasPassword)?.let { stringResource(it) }
    AlertDialog(
        onDismissRequest = { if (!deleting) onDismiss() },
        title = { Text(stringResource(R.string.feature_profile_delete_title)) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                Text(stringResource(R.string.feature_profile_delete_message))
                if (isSubscribed) {
                    Spacer(Modifier.height(12.dp))
                    Text(stringResource(R.string.feature_profile_delete_subscription), color = colors.warning)
                    TextButton(onClick = onManageSubscription, enabled = !deleting) {
                        Text(stringResource(R.string.feature_profile_subscription_manage))
                    }
                }
                Spacer(Modifier.height(16.dp))
                if (hasPassword) {
                    BryqoTextField(
                        state = password,
                        label = stringResource(R.string.feature_profile_delete_password),
                        isPassword = true,
                        error = error,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                        onKeyboardAction = { if (canConfirm) confirm() },
                    )
                } else {
                    Text(
                        error ?: stringResource(R.string.feature_profile_delete_google),
                        color = if (error != null) colors.error else colors.textPrimary,
                        modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = confirm, enabled = canConfirm) {
                Text(
                    stringResource(
                        if (deleting) R.string.feature_profile_deleting else R.string.feature_profile_delete_confirm,
                    ),
                    color = if (canConfirm) colors.error else colors.textSecondary,
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, enabled = !deleting) {
                Text(stringResource(R.string.feature_profile_delete_cancel))
            }
        },
        containerColor = colors.surface,
    )
}

private fun deleteError(status: DeleteStatus, hasPassword: Boolean): Int? = when (status) {
    DeleteStatus.IDLE, DeleteStatus.DELETING -> null
    DeleteStatus.NOT_CONFIRMED ->
        if (hasPassword) {
            R.string.feature_profile_delete_wrong_password
        } else {
            R.string.feature_profile_delete_wrong_google
        }
    DeleteStatus.TOO_MANY -> R.string.feature_profile_delete_too_many
    DeleteStatus.NETWORK -> R.string.feature_profile_delete_network
    DeleteStatus.ERROR -> R.string.feature_profile_delete_error
}

@Composable
private fun AccountCard(uiState: ProfileUiState, onEditName: () -> Unit, onResendVerification: () -> Unit) {
    val colors = BryqoTheme.colors
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(colors.surface, CardShape)
            .border(1.dp, colors.border, CardShape),
    ) {
        AccountRow(
            icon = Icons.Rounded.PersonOutline,
            iconTint = colors.primary,
            label = stringResource(R.string.feature_profile_name),
            value = uiState.displayName.ifEmpty { stringResource(R.string.feature_profile_no_name) },
        ) {
            IconButton(onClick = onEditName) {
                Icon(
                    Icons.Rounded.Edit,
                    contentDescription = stringResource(R.string.feature_profile_edit_name),
                    tint = colors.textSecondary,
                    modifier = Modifier.size(20.dp),
                )
            }
        }
        HorizontalDivider(color = colors.border)
        EmailRow(uiState.account, uiState.verificationStatus, onResendVerification)
    }
}

@Composable
private fun EmailRow(account: Account?, status: VerificationStatus, onResend: () -> Unit) {
    val colors = BryqoTheme.colors
    val unverified = account != null && !account.isEmailVerified
    // Sem confirmação, a linha e a dica reenviam o link: é o caminho de quem não achou o e-mail.
    val resendLabel = stringResource(R.string.feature_profile_verify_resend)
    Column(
        if (unverified) {
            Modifier.clickable(
                enabled = status != VerificationStatus.SENDING,
                onClickLabel = resendLabel,
                onClick = onResend,
            )
        } else {
            Modifier
        },
    ) {
        AccountRow(
            icon = Icons.Rounded.MailOutline,
            iconTint = colors.river,
            label = stringResource(R.string.feature_profile_email),
            value = account?.email ?: stringResource(R.string.feature_profile_no_account),
            valueColor = if (account == null) colors.textSecondary else colors.textPrimary,
        ) {
            val (text, background, color) = when {
                account == null -> Triple(
                    stringResource(R.string.feature_profile_local_only),
                    ProfileColors.NeutralChip,
                    colors.textSecondary,
                )
                account.isEmailVerified -> Triple(
                    stringResource(R.string.feature_profile_verified),
                    ProfileColors.VerifiedChip,
                    colors.primary,
                )
                else -> Triple(
                    stringResource(R.string.feature_profile_not_verified),
                    ProfileColors.NeutralChip,
                    colors.warning,
                )
            }
            Text(
                text,
                style = MonoChip,
                color = color,
                modifier = Modifier
                    .padding(end = 16.dp)
                    .background(background, CircleShape)
                    .padding(horizontal = 10.dp, vertical = 4.dp),
            )
        }
        if (unverified) VerificationHint(status)
    }
}

/** Explica o selo e o reenvio, logo abaixo do e-mail. */
@Composable
private fun VerificationHint(status: VerificationStatus) {
    val colors = BryqoTheme.colors
    val (text, color) = when (status) {
        VerificationStatus.IDLE -> R.string.feature_profile_verify_hint to colors.textSecondary
        VerificationStatus.SENDING -> R.string.feature_profile_verify_sending to colors.textSecondary
        VerificationStatus.SENT -> R.string.feature_profile_verify_sent to colors.primary
        VerificationStatus.TOO_MANY -> R.string.feature_profile_verify_too_many to colors.warning
        VerificationStatus.ERROR -> R.string.feature_profile_verify_error to colors.error
    }
    Text(
        stringResource(text),
        style = MaterialTheme.typography.bodySmall,
        color = color,
        modifier = Modifier
            .padding(start = 70.dp, end = 16.dp, bottom = 14.dp)
            .semantics { liveRegion = LiveRegionMode.Polite },
    )
}

@Composable
private fun AccountRow(
    icon: ImageVector,
    iconTint: Color,
    label: String,
    value: String,
    valueColor: Color = BryqoTheme.colors.textPrimary,
    valueMaxLines: Int = 1,
    trailing: @Composable () -> Unit,
) {
    val colors = BryqoTheme.colors
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.padding(start = 16.dp, end = 4.dp, top = 14.dp, bottom = 14.dp),
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(40.dp)
                .background(ProfileColors.IconBox, CircleShape),
        ) {
            Icon(icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(20.dp))
        }
        Spacer(Modifier.width(14.dp))
        Column(
            Modifier
                .weight(1f)
                .semantics(mergeDescendants = true) {},
        ) {
            Text(
                label,
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                color = colors.textSecondary,
            )
            // Um e-mail longo termina em reticências em vez de quebrar no meio do endereço.
            Text(
                value,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold, fontSize = 17.sp),
                color = valueColor,
                maxLines = valueMaxLines,
                overflow = TextOverflow.Ellipsis,
            )
        }
        trailing()
    }
}

@Composable
private fun SubscriptionCard(
    subscription: SubscriptionStatus.Active,
    currentYear: Int,
    onManage: () -> Unit,
    onRefund: () -> Unit,
) {
    val colors = BryqoTheme.colors
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(colors.surface, CardShape)
            .border(1.dp, colors.border, CardShape),
    ) {
        AccountRow(
            icon = Icons.Rounded.CalendarMonth,
            iconTint = colors.sun,
            label = stringResource(
                when (subscription.period) {
                    PlanPeriod.ANNUAL -> R.string.feature_profile_subscription_annual
                    PlanPeriod.MONTHLY -> R.string.feature_profile_subscription_monthly
                    null -> R.string.feature_profile_subscription_granted
                },
            ),
            value = subscriptionValue(subscription, currentYear),
            valueMaxLines = 2,
        ) { Spacer(Modifier.width(12.dp)) }
        if (subscription.isPurchase) {
            HorizontalDivider(color = colors.border)
            TextButton(onClick = onManage, modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)) {
                Text(stringResource(R.string.feature_profile_subscription_manage))
            }
            HorizontalDivider(color = colors.border)
            TextButton(onClick = onRefund, modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)) {
                Text(stringResource(R.string.feature_profile_refund))
            }
        }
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

@Composable
private fun LegalCard(exportStatus: ExportStatus, onExportData: () -> Unit) {
    val colors = BryqoTheme.colors
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(CardShape)
            .background(colors.surface, CardShape)
            .border(1.dp, colors.border, CardShape),
    ) {
        ExportRow(exportStatus, onExportData)
        HorizontalDivider(color = colors.border)
        LegalRow(R.string.feature_profile_privacy, R.string.feature_profile_privacy_url)
        HorizontalDivider(color = colors.border)
        LegalRow(R.string.feature_profile_terms, R.string.feature_profile_terms_url)
    }
}

@Composable
private fun ExportRow(status: ExportStatus, onClick: () -> Unit) {
    val colors = BryqoTheme.colors
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = status != ExportStatus.SAVING, role = Role.Button, onClick = onClick)
            .heightIn(min = 52.dp)
            .padding(horizontal = 16.dp, vertical = 12.dp),
    ) {
        Column(Modifier.weight(1f)) {
            Text(
                stringResource(R.string.feature_profile_export),
                style = MaterialTheme.typography.titleMedium,
                color = colors.textPrimary,
            )
            val (text, color) = when (status) {
                ExportStatus.IDLE -> R.string.feature_profile_export_hint to colors.textSecondary
                ExportStatus.SAVING -> R.string.feature_profile_export_saving to colors.textSecondary
                ExportStatus.SAVED -> R.string.feature_profile_export_saved to colors.primary
                ExportStatus.NETWORK -> R.string.feature_profile_export_network to colors.error
                ExportStatus.ERROR -> R.string.feature_profile_export_error to colors.error
            }
            Text(
                stringResource(text),
                style = MaterialTheme.typography.bodySmall,
                color = color,
                modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
            )
        }
        Spacer(Modifier.width(12.dp))
        Icon(
            Icons.Rounded.Download,
            contentDescription = null,
            tint = colors.textSecondary,
            modifier = Modifier.size(20.dp),
        )
    }
}

@Composable
private fun LegalRow(label: Int, url: Int) {
    val uriHandler = LocalUriHandler.current
    val address = stringResource(url)
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            // Sem navegador no aparelho não há o que abrir: melhor nada do que fechar o app.
            .clickable(role = Role.Button) { runCatching { uriHandler.openUri(address) } }
            .heightIn(min = 52.dp)
            .padding(horizontal = 16.dp),
    ) {
        Text(
            stringResource(label),
            style = MaterialTheme.typography.titleMedium,
            color = BryqoTheme.colors.textPrimary,
            modifier = Modifier.weight(1f),
        )
        Icon(
            Icons.AutoMirrored.Rounded.OpenInNew,
            contentDescription = null,
            tint = BryqoTheme.colors.textSecondary,
            modifier = Modifier.size(18.dp),
        )
    }
}

/** "22 de janeiro" no mesmo ano; "22 de dezembro de 2027" em outro. */
internal fun subscriptionDateLabel(date: LocalDate, currentYear: Int): String {
    val day = if (date.dayOfMonth == 1) "1º" else "d"
    val pattern = if (date.year == currentYear) "$day 'de' MMMM" else "$day 'de' MMMM 'de' yyyy"
    return date.format(DateTimeFormatter.ofPattern(pattern, Locale.forLanguageTag("pt-BR")))
}

@Composable
private fun ReminderCard(uiState: ProfileUiState, onReminderChange: (Boolean) -> Unit) {
    val colors = BryqoTheme.colors
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(colors.surface, CardShape)
            .border(1.dp, colors.border, CardShape)
            .padding(horizontal = 16.dp, vertical = 16.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(
                    stringResource(R.string.feature_profile_reminder_title),
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 17.sp,
                    ),
                    color = colors.textPrimary,
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    stringResource(R.string.feature_profile_reminder_description),
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.textSecondary,
                )
            }
            Spacer(Modifier.width(12.dp))
            val toggleLabel = stringResource(R.string.feature_profile_reminder_title)
            Switch(
                checked = uiState.reminderEnabled,
                onCheckedChange = onReminderChange,
                colors = SwitchDefaults.colors(
                    checkedTrackColor = colors.primary,
                    checkedThumbColor = ProfileColors.SwitchThumb,
                    checkedBorderColor = colors.primary,
                    uncheckedTrackColor = ProfileColors.SwitchTrackOff,
                    uncheckedThumbColor = colors.textSecondary,
                    uncheckedBorderColor = colors.border,
                ),
                modifier = Modifier.semantics { contentDescription = toggleLabel },
            )
        }
        if (uiState.reminderBlocked) {
            Spacer(Modifier.height(10.dp))
            Text(
                stringResource(R.string.feature_profile_reminder_blocked),
                style = MaterialTheme.typography.bodySmall,
                color = colors.warning,
            )
        }
    }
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
                enabled = canSave,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@Preview(widthDp = 390, heightDp = 900)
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
            onSignOut = {},
            deleteStatus = DeleteStatus.IDLE,
            onDeleteAccount = {},
            onClearDeleteError = {},
            onBack = null,
            onManageSubscription = {},
            exportStatus = ExportStatus.IDLE,
            onExportData = {},
            onResendVerification = {},
        )
    }
}
