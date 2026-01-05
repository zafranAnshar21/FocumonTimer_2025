package com.example.focumontimer.presentation.home

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.Lock
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.focumontimer.data.model.Focumon

data class HomeState(
    val username: String = "",
    val focumon: Focumon = Focumon(),
    val selectedMode: FocusMode = FocusMode.STRICT
)

enum class FocusMode(
    val title: String,
    val description: String,
    val icon: ImageVector
) {
    STRICT(
        title = "Strict Mode",
        description = "Block all apps during focus time. No exceptions allowed.",
        icon = Icons.Default.Lock
    ),
    BLACKLIST(
        title = "Blacklist Mode",
        description = "Choose specific apps to block during focus sessions.",
        icon = Icons.Default.Block
    )
}