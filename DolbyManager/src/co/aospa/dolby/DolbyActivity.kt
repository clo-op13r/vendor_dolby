/*
 * Copyright (C) 2023-24 Paranoid Android
 *           (C) 2026 clo-op13r
 *
 * SPDX-License-Identifier: Apache-2.0
 */

package co.aospa.dolby

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.CompositionLocalProvider
import androidx.navigation.compose.rememberNavController
import co.aospa.dolby.geq.EqualizerActivity
import co.aospa.dolby.ui.DolbyMainScreen
import co.aospa.dolby.ui.DolbyViewModel
import com.android.settingslib.spa.framework.compose.localNavController
import com.android.settingslib.spa.framework.theme.SettingsTheme

class DolbyActivity : ComponentActivity() {

    private val viewModel: DolbyViewModel by viewModels { DolbyViewModel.Factory }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SettingsTheme {
                val navController = rememberNavController()
                CompositionLocalProvider(navController.localNavController()) {
                    DolbyMainScreen(
                        viewModel = viewModel,
                        onOpenEqualizer = {
                            startActivity(Intent(this, EqualizerActivity::class.java))
                        },
                    )
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        viewModel.refresh()
    }
}
