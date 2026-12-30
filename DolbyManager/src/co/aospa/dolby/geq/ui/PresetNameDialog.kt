/*
 * Copyright (C) 2024 Paranoid Android
 *           (C) 2026 clo-op13r
 *
 * SPDX-License-Identifier: Apache-2.0
 */

package co.aospa.dolby.geq.ui

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import co.aospa.dolby.R

@Composable
fun PresetNameDialog(
    title: String,
    presetName: String = "",
    onPresetNameSet: (String) -> PresetNameValidationError?,
    onDismissDialog: () -> Unit,
) {
    var text by remember { mutableStateOf(presetName) }
    var validationError by remember { mutableStateOf<PresetNameValidationError?>(null) }

    AlertDialog(
        onDismissRequest = onDismissDialog,
        title = { Text(title) },
        text = {
            OutlinedTextField(
                value = text,
                onValueChange = {
                    text = it
                    validationError = null
                },
                label = { Text(stringResource(R.string.dolby_geq_preset_name)) },
                isError = validationError != null,
                supportingText = validationError?.let { err ->
                    { Text(err.toErrorMessage()) }
                },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
        },
        confirmButton = {
            Button(
                enabled = text.isNotBlank(),
                onClick = {
                    val error = onPresetNameSet(text)
                    if (error == null) {
                        onDismissDialog()
                    } else {
                        validationError = error
                    }
                },
            ) {
                Text(stringResource(android.R.string.ok))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismissDialog) {
                Text(stringResource(android.R.string.cancel))
            }
        },
    )
}
