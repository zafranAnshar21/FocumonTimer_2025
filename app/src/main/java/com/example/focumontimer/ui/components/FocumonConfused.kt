package com.example.focumontimer.ui.components



import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.focumontimer.R
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun FocumonConfused(
    modifier: Modifier = Modifier,
    animate: Boolean = true
) {
    val infiniteTransition = rememberInfiniteTransition(label = "confused_animation")

    // Animasi rotasi untuk lingkaran pusing
    val rotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "rotation_animation"
    )

    // Animasi sedikit goyang untuk focumon
    val wobble by infiniteTransition.animateFloat(
        initialValue = -3f,
        targetValue = 3f,
        animationSpec = infiniteRepeatable(
            animation = tween(500, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "wobble_animation"
    )

    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center
    ) {
        // Lingkaran pusing di atas kepala (bintang-bintang berputar)
        if (animate) {
            // Bintang 1
            Icon(
                imageVector = Icons.Default.Star,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.7f),
                modifier = Modifier
                    .size(20.dp)
                    .offset(
                        x = (cos(Math.toRadians(rotation.toDouble())) * 40).dp,
                        y = (sin(Math.toRadians(rotation.toDouble())) * 15 - 70).dp
                    )
            )

            // Bintang 2 (offset 120 derajat)
            Icon(
                imageVector = Icons.Default.Star,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.secondary.copy(alpha = 0.7f),
                modifier = Modifier
                    .size(16.dp)
                    .offset(
                        x = (cos(Math.toRadians((rotation + 120).toDouble())) * 40).dp,
                        y = (sin(Math.toRadians((rotation + 120).toDouble())) * 15 - 70).dp
                    )
            )

            // Bintang 3 (offset 240 derajat)
            Icon(
                imageVector = Icons.Default.Star,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.tertiary.copy(alpha = 0.7f),
                modifier = Modifier
                    .size(18.dp)
                    .offset(
                        x = (cos(Math.toRadians((rotation + 240).toDouble())) * 40).dp,
                        y = (sin(Math.toRadians((rotation + 240).toDouble())) * 15 - 70).dp
                    )
            )
        }

        // Gambar Focumon Confused dengan sedikit goyang
        Image(
            painter = painterResource(id = R.drawable.focumon_confused),
            contentDescription = "Focumon Confused",
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    if (animate) {
                        rotationZ = wobble
                    }
                }
        )
    }
}