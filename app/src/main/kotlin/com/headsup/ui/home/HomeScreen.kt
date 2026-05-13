package com.headsup.ui.home

import androidx.activity.compose.LocalActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.PowerSettingsNew
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.headsup.R
import com.headsup.data.PostureSettings
import com.headsup.ui.theme.GreenPrimary
import com.headsup.ui.theme.GreyDisabled

@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(viewModel: HomeViewModel = hiltViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val activity = LocalActivity.current

    LaunchedEffect(viewModel) {
        viewModel.effects.collect { effect ->
            when (effect) {
                HomeEffect.FinishActivity -> activity?.finish()
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.settings_title)) },
                actions = {
                    IconButton(onClick = { viewModel.onIntent(HomeIntent.CloseApp) }) {
                        Icon(Icons.Default.Close, contentDescription = stringResource(R.string.action_close))
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                ),
            )
        }
    ) { padding ->
        HomeContent(
            padding = padding,
            state = state,
            onIntent = viewModel::onIntent,
        )
    }
}

@Composable
private fun HomeContent(
    padding: PaddingValues,
    state: HomeUiState,
    onIntent: (HomeIntent) -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(padding)
            .padding(horizontal = 20.dp, vertical = 24.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp),
    ) {
        if (!state.sensorAvailable) {
            UnsupportedDialog()
        }

        PowerButton(
            active = state.settings.notificationEnabled,
            onClick = { onIntent(HomeIntent.TogglePower) },
        )

        StatusText(state.settings.notificationEnabled)

        HorizontalDivider()

        SettingsSection(state.settings, onIntent)
    }
}

@Composable
private fun PowerButton(active: Boolean, onClick: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Center,
    ) {
        Box(
            modifier = Modifier
                .size(140.dp)
                .clip(CircleShape)
                .background(if (active) GreenPrimary else GreyDisabled)
                .clickable(onClick = onClick),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.Default.PowerSettingsNew,
                contentDescription = stringResource(R.string.action_toggle_power),
                tint = Color.White,
                modifier = Modifier.size(72.dp),
            )
        }
    }
}

@Composable
private fun StatusText(active: Boolean) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
        Text(
            text = stringResource(if (active) R.string.status_active else R.string.status_paused),
            style = MaterialTheme.typography.headlineSmall,
            color = if (active) GreenPrimary else GreyDisabled,
        )
    }
}

@Composable
private fun SettingsSection(
    settings: PostureSettings,
    onIntent: (HomeIntent) -> Unit,
) {
    SwitchRow(
        labelRes = R.string.switch_running,
        checked = settings.upRightRunning,
        onChange = { onIntent(HomeIntent.SetRunning(it)) },
    )
    SwitchRow(
        labelRes = R.string.switch_vibration,
        checked = settings.vibrationEnabled,
        onChange = { onIntent(HomeIntent.SetVibration(it)) },
    )
    SwitchRow(
        labelRes = R.string.switch_sound,
        checked = settings.soundEnabled,
        onChange = { onIntent(HomeIntent.SetSound(it)) },
    )
    SwitchRow(
        labelRes = R.string.switch_toast,
        checked = settings.toastEnabled,
        onChange = { onIntent(HomeIntent.SetToast(it)) },
    )
    SwitchRow(
        labelRes = R.string.switch_auto_unpause,
        checked = settings.autoUnpauseEnabled,
        onChange = { onIntent(HomeIntent.SetAutoUnpause(it)) },
    )
}

@Composable
private fun SwitchRow(
    labelRes: Int,
    checked: Boolean,
    onChange: (Boolean) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = stringResource(labelRes),
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.weight(1f),
        )
        Switch(checked = checked, onCheckedChange = onChange)
    }
}

@Composable
private fun UnsupportedDialog() {
    AlertDialog(
        onDismissRequest = { },
        confirmButton = {
            TextButton(onClick = { }) { Text(stringResource(R.string.ok)) }
        },
        title = { Text(stringResource(R.string.unsupported_title)) },
        text = { Text(stringResource(R.string.unsupported_message)) },
    )
}
