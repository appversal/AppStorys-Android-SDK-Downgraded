package com.example.carousal

import android.content.Context
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

// Same QA hook as the open-source hosts: the chosen name is saved and only used by the NEXT launch.
private val HOME_NAMES = listOf("Home Screen Kotlin", "Home Screen Kotlin Two", "Home Screen Kotlin Three", "Yash QA Screen")
private const val PREFS = "appstorys_qa"
private const val KEY = "screen_name"

/** Screen name Home passes to getScreenCampaigns. */
fun Context.qaScreenName(): String =
    getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(KEY, null)
        ?.takeIf { it in HOME_NAMES } ?: HOME_NAMES.first()

@Composable
fun ScreenNamePicker(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    var expanded by remember { mutableStateOf(false) }
    var selected by remember { mutableStateOf(context.qaScreenName()) }
    val active = remember { context.qaScreenName() } // what this launch is actually using

    Column(modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp)) {
        OutlinedButton(onClick = { expanded = true }, modifier = Modifier.fillMaxWidth()) {
            Text("Screen name: $selected  ▾")
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            HOME_NAMES.forEach { name ->
                DropdownMenuItem(
                    text = { Text(name) },
                    onClick = {
                        selected = name
                        expanded = false
                        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                            .edit().putString(KEY, name).apply()
                    },
                )
            }
        }
        if (selected != active) {
            Text(
                "Active: $active. Restart the app to apply \"$selected\".",
                style = MaterialTheme.typography.bodySmall,
            )
        }
    }
}
