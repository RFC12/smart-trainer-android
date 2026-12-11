package com.smarttrainer.app.ui.screens

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.smarttrainer.app.R
import com.smarttrainer.app.domain.model.Exercise
import com.smarttrainer.app.ui.t

/** YouTube search URL for an exercise in the app language. No video is copied or embedded. */
fun youtubeSearchUrl(name: String, suffix: String): String =
    "https://www.youtube.com/results?search_query=" + Uri.encode("$name $suffix")

@Composable
fun YouTubeButton(ex: Exercise, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val url = youtubeSearchUrl(ex.name.t(), stringResource(R.string.yt_query_suffix))
    Button(onClick = {
        try { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url))) } catch (_: ActivityNotFoundException) { }
    }, modifier = modifier.fillMaxWidth().padding(top = 6.dp)) {
        Icon(Icons.Default.PlayCircle, null); Text("  " + stringResource(R.string.watch_videos))
    }
    Text(stringResource(R.string.videos_note), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
}
