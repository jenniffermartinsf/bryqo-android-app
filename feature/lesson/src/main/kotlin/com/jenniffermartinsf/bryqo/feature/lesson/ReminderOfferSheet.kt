package com.jenniffermartinsf.bryqo.feature.lesson

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.jenniffermartinsf.bryqo.core.designsystem.component.BrixAvatar
import com.jenniffermartinsf.bryqo.core.designsystem.component.BrixMood
import com.jenniffermartinsf.bryqo.core.designsystem.component.BryqoPrimaryButton
import com.jenniffermartinsf.bryqo.core.designsystem.component.BryqoTextButton
import com.jenniffermartinsf.bryqo.core.designsystem.theme.BryqoTheme

/**
 * O convite para o lembrete, uma vez só, quando a pessoa acabou de estudar. O aviso do sistema só
 * aparece depois do sim, e qualquer resposta segue para onde "Continuar" já ia.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun ReminderOfferSheet(streakDays: Int, onEnable: () -> Unit, onDone: () -> Unit) {
    val context = LocalContext.current
    val askPermission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) onEnable()
        onDone()
    }
    ModalBottomSheet(
        onDismissRequest = onDone,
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
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(start = 20.dp, end = 20.dp, bottom = 16.dp),
        ) {
            BrixAvatar(mood = BrixMood.HAPPY)
            Text(
                stringResource(R.string.feature_lesson_reminder_title),
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.SemiBold),
                color = BryqoTheme.colors.textPrimary,
                textAlign = TextAlign.Center,
                modifier = Modifier.semantics { heading() },
            )
            Text(
                if (streakDays == 1) {
                    stringResource(R.string.feature_lesson_reminder_first_day)
                } else {
                    pluralStringResource(R.plurals.feature_lesson_reminder_days, streakDays, streakDays)
                },
                style = MaterialTheme.typography.bodyLarge,
                color = BryqoTheme.colors.textSecondary,
                textAlign = TextAlign.Center,
            )
            Column {
                BryqoPrimaryButton(stringResource(R.string.feature_lesson_reminder_accept), onClick = {
                    val needsPermission = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                        ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) !=
                        PackageManager.PERMISSION_GRANTED
                    if (needsPermission) {
                        askPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
                    } else {
                        onEnable()
                        onDone()
                    }
                })
                BryqoTextButton(stringResource(R.string.feature_lesson_reminder_decline), onDone)
            }
        }
    }
}
