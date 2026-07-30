package com.hkm.shotsnap.ui.screens.settings

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    settingsRepository: com.hkm.shotsnap.domain.repository.SettingsRepository,
    onBack: () -> Unit,
    viewModel: SettingsViewModel = viewModel(
        factory = SettingsViewModel.Factory(settingsRepository)
    )
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var showEditSubjectDialog by remember { mutableStateOf(false) }

    if (showEditSubjectDialog) {
        EditSubjectDialog(
            currentSubject = uiState.defaultSubject,
            onDismiss = { showEditSubjectDialog = false },
            onSubjectSaved = { newSubject ->
                viewModel.setDefaultSubject(newSubject)
                showEditSubjectDialog = false
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Settings") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { paddingValues ->
        if (uiState.isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .verticalScroll(rememberScrollState())
            ) {
                // Default Subject
                ListItem(
                    headlineContent = { Text("Default Subject") },
                    supportingContent = { Text(uiState.defaultSubject.ifBlank { "Not set" }) },
                    leadingContent = {
                        Icon(Icons.Default.Label, contentDescription = null)
                    },
                    trailingContent = {
                        IconButton(onClick = { showEditSubjectDialog = true }) {
                            Icon(Icons.Default.Edit, contentDescription = "Edit")
                        }
                    }
                )

                HorizontalDivider()

                // Grid Overlay
                ListItem(
                    headlineContent = { Text("Show Grid Overlay") },
                    supportingContent = { Text("Display rule of thirds grid on camera") },
                    leadingContent = {
                        Icon(Icons.Default.GridOn, contentDescription = null)
                    },
                    trailingContent = {
                        Switch(
                            checked = uiState.gridOverlayEnabled,
                            onCheckedChange = { viewModel.setGridOverlayEnabled(it) }
                        )
                    }
                )

                HorizontalDivider()

                // Auto Enhance
                ListItem(
                    headlineContent = { Text("Auto Enhance") },
                    supportingContent = { Text("Automatically enhance images after capture") },
                    leadingContent = {
                        Icon(Icons.Default.AutoFixHigh, contentDescription = null)
                    },
                    trailingContent = {
                        Switch(
                            checked = uiState.autoEnhanceEnabled,
                            onCheckedChange = { viewModel.setAutoEnhanceEnabled(it) }
                        )
                    }
                )

                HorizontalDivider()

                // About section
                Spacer(modifier = Modifier.height(16.dp))

                ListItem(
                    headlineContent = { Text("About ShotSnap") },
                    supportingContent = { Text("Version 1.0.0") },
                    leadingContent = {
                        Icon(Icons.Default.Info, contentDescription = null)
                    }
                )

                ListItem(
                    headlineContent = { Text("Tagline") },
                    supportingContent = { Text("Chụp bảng. Lưu ngay. Copy text.") },
                    leadingContent = {
                        Icon(Icons.Default.CameraAlt, contentDescription = null)
                    }
                )
            }
        }
    }
}

@Composable
fun EditSubjectDialog(
    currentSubject: String,
    onDismiss: () -> Unit,
    onSubjectSaved: (String) -> Unit
) {
    var subject by remember { mutableStateOf(currentSubject) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Default Subject") },
        text = {
            OutlinedTextField(
                value = subject,
                onValueChange = { subject = it },
                label = { Text("Subject") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
        },
        confirmButton = {
            TextButton(
                onClick = { onSubjectSaved(subject) }
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}