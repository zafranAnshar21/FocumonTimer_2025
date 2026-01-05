package com.example.focumontimer.ui.components

import androidx.compose.animation.core.EaseInOutSine
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.offset
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.focumontimer.R

enum class FocumonState {
    HAPPY,      // Untuk Welcome Screen (Home.jpg)
    FLOATING,   // Untuk Timer Screen (FocumonTimer.jpg)
    GRAPH,      // Untuk Graph di Progress (Graph.jpg)
    BADGE       // Untuk Achievement Badge (Badge.jpg)
}

@Composable
fun FocumonCharacter(
    state: FocumonState = FocumonState.HAPPY,
    modifier: Modifier = Modifier,
    animate: Boolean = true
) {
    // Animasi floating naik-turun
    val infiniteTransition = rememberInfiniteTransition(label = "focumon_float")
    val offsetY by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = if (animate) 10f else 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = EaseInOutSine),
            repeatMode = RepeatMode.Reverse
        ),
        label = "float_animation"
    )

    // Pilih gambar berdasarkan state
    val imageRes = when (state) {
        FocumonState.HAPPY -> R.drawable.focumon_happy
        FocumonState.FLOATING -> R.drawable.focumon_floating
        FocumonState.GRAPH -> R.drawable.focumon_graph
        FocumonState.BADGE -> R.drawable.focumon_badge
    }

    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(id = imageRes),
            contentDescription = "Focumon Character",
            modifier = Modifier
                .offset(y = if (animate) offsetY.dp else 0.dp)
                .matchParentSize()
        )
    }
}

@Composable
fun FocumonSimple(
    modifier: Modifier = Modifier
) {
    Image(
        painter = painterResource(id = R.drawable.focumon_floating),
        contentDescription = "Focumon",
        modifier = modifier
    )
}