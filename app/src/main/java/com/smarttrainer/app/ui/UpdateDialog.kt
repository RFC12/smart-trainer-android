package com.smarttrainer.app.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.smarttrainer.app.BuildConfig
import com.smarttrainer.app.R
import com.smarttrainer.app.platform.AppUpdater
import com.smarttrainer.app.platform.UpdateResult
import com.smarttrainer.app.platform.UpdateState
import com.smarttrainer.app.ui.theme.Brand
import kotlinx.coroutines.launch

@Composable
fun UpdateDialog(vm: ProfileViewModel) {
    val r by vm.update.collectAsStateWithLifecycle()
    val st by AppUpdater.state.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val busy = st is UpdateState.Downloading || st == UpdateState.Installing
    when (val u = r) {
        is UpdateResult.Available -> AlertDialog(
            onDismissRequest = { if (!busy) vm.update.value = null },
            title = { Text(stringResource(R.string.update_title)) },
            text = {
                Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(stringResource(R.string.update_body, u.info.version, BuildConfig.VERSION_NAME), style = MaterialTheme.typography.titleSmall)
                    when (val x = st) {
                        is UpdateState.Downloading -> { Text(stringResource(R.string.update_downloading, (x.progress * 100).toInt())); LinearProgressIndicator(progress = { x.progress }, modifier = Modifier.fillMaxWidth()) }
                        UpdateState.Installing -> { Text(stringResource(R.string.update_installing)); LinearProgressIndicator(Modifier.fillMaxWidth()) }
                        UpdateState.NeedsPermission -> Text(stringResource(R.string.update_permission), color = Brand.Orange)
                        is UpdateState.Error -> Text(stringResource(R.string.update_failed, x.reason), color = Brand.Red)
                        else -> if (u.info.notes.isNotBlank()) Text(u.info.notes, style = MaterialTheme.typography.bodySmall)
                    }
                }
            },
            confirmButton = {
                when (st) {
                    UpdateState.NeedsPermission -> TextButton({ runCatching { context.startActivity(AppUpdater.permissionIntent(context)) }; AppUpdater.state.value = UpdateState.Idle }) { Text(stringResource(R.string.update_allow)) }
                    is UpdateState.Downloading, UpdateState.Installing -> Unit
                    else -> TextButton({ scope.launch { AppUpdater.downloadAndInstall(context.applicationContext, u.info.downloadUrl) } }) { Text(stringResource(R.string.update_install)) }
                }
            },
            dismissButton = {
                if (!busy) Column {
                    TextButton({ vm.update.value = null }) { Text(stringResource(R.string.update_later)) }
                    TextButton({ vm.skipVersion(u.info.version) }) { Text(stringResource(R.string.update_skip)) }
                }
            },
        )
        UpdateResult.UpToDate, UpdateResult.Failed -> AlertDialog(
            onDismissRequest = { vm.update.value = null },
            text = { Text(stringResource(if (u == UpdateResult.UpToDate) R.string.up_to_date else R.string.update_error)) },
            confirmButton = { TextButton({ vm.update.value = null }) { Text(stringResource(R.string.close)) } },
        )
        null -> Unit
    }
}
