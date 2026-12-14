package com.raihan.compass

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.background
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog

/** "New update available" popup: Download & install / View notes / Later. */
@Composable
fun UpdateDialog(result: UpdateResult, onDismiss: () -> Unit) {
    val info = result.info ?: return
    val uriHandler = LocalUriHandler.current
    var showNotes by remember { mutableStateOf(false) }

    val download = {
        // Opens the APK link. Android downloads it and you tap the file to install.
        uriHandler.openUri(info.apkUrl ?: info.pageUrl)
        onDismiss()
    }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = MaterialTheme.shapes.extraLarge,
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            tonalElevation = 6.dp,
        ) {
            AnimatedContent(targetState = showNotes, label = "update-page") { notesPage ->
                if (notesPage) {
                    NotesPage(
                        info = info,
                        onBack = { showNotes = false },
                        onDownload = download,
                    )
                } else {
                    SummaryPage(
                        info = info,
                        currentVersion = result.currentVersion,
                        onDownload = download,
                        onNotes = { showNotes = true },
                        onLater = onDismiss,
                    )
                }
            }
        }
    }
}

@Composable
private fun SummaryPage(
    info: UpdateInfo,
    currentVersion: String,
    onDownload: () -> Unit,
    onNotes: () -> Unit,
    onLater: () -> Unit,
) {
    Column(
        Modifier.padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            Modifier
                .size(64.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primaryContainer),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                Icons.Rounded.SystemUpdate,
                contentDescription = null,
                modifier = Modifier.size(32.dp),
                tint = MaterialTheme.colorScheme.onPrimaryContainer,
            )
        }
        Spacer(Modifier.size(16.dp))
        Text(
            "New update available",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.size(8.dp))
        Text(
            "Version ${info.version} is ready!",
            style = MaterialTheme.typography.titleMedium,
            textAlign = TextAlign.Center,
        )
        Text(
            "You are on $currentVersion.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.size(20.dp))
        Button(onClick = onDownload, modifier = Modifier.fillMaxWidth()) {
            Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(20.dp))
            Spacer(Modifier.size(8.dp))
            Text("Download & install")
        }
        FilledTonalButton(onClick = onNotes, modifier = Modifier.fillMaxWidth()) {
            Icon(Icons.Rounded.Description, contentDescription = null, modifier = Modifier.size(20.dp))
            Spacer(Modifier.size(8.dp))
            Text("View notes")
        }
        TextButton(onClick = onLater, modifier = Modifier.fillMaxWidth()) {
            Text("Later")
        }
    }
}

@Composable
private fun NotesPage(
    info: UpdateInfo,
    onBack: () -> Unit,
    onDownload: () -> Unit,
) {
    Column(Modifier.padding(24.dp)) {
        Text(
            "What's new in ${info.version}",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
        )
        Spacer(Modifier.size(12.dp))
        Box(
            Modifier
                .heightIn(max = 280.dp)
                .verticalScroll(rememberScrollState())
        ) {
            Text(info.notes, style = MaterialTheme.typography.bodyLarge)
        }
        Spacer(Modifier.size(16.dp))
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            TextButton(onClick = onBack) { Text("Back") }
            Spacer(Modifier.size(8.dp))
            Button(onClick = onDownload) { Text("Download & install") }
        }
    }
}
