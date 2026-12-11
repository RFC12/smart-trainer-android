package com.smarttrainer.app.ui

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.smarttrainer.app.BuildConfig
import com.smarttrainer.app.R
import com.smarttrainer.app.platform.UpdateResult

@Composable
fun UpdateDialog(vm: ProfileViewModel) {
    val r by vm.update.collectAsStateWithLifecycle()
    val context = LocalContext.current
    when (val u = r) {
        is UpdateResult.Available -> AlertDialog(
            onDismissRequest = { vm.update.value = null },
            title = { Text(stringResource(R.string.update_title)) },
            text = {
                Column(Modifier.verticalScroll(rememberScrollState())) {
                    Text(stringResource(R.string.update_body, u.info.version, BuildConfig.VERSION_NAME), style = MaterialTheme.typography.titleSmall)
                    if (u.info.notes.isNotBlank()) Text(u.info.notes, style = MaterialTheme.typography.bodySmall)
                }
            },
            confirmButton = {
                TextButton({
                    runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(u.info.downloadUrl))) }
                    vm.update.value = null
                }) { Text(stringResource(R.string.update_download)) }
            },
            dismissButton = {
                Column {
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
