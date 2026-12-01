package com.example.curio.feature.feed

import android.animation.ValueAnimator
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.Button
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.curio.R
import com.example.curio.ui.theme.CurioTheme
import com.example.curio.ui.theme.Spacing
import kotlin.random.Random

private data class Particle(
    val x: Float,
    val y: Float,
    val dx: Float,
    val dy: Float,
    val rotation: Float,
    val dRot: Float,
    val color: Color,
)

@Composable
fun Confetti(modifier: Modifier = Modifier) {
    if (!ValueAnimator.areAnimatorsEnabled()) return
    val progress = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        progress.animateTo(1f, tween(1600, easing = LinearEasing))
    }
    val colors = listOf(
        MaterialTheme.colorScheme.primary,
        MaterialTheme.colorScheme.tertiary,
        MaterialTheme.colorScheme.secondary,
        Color(0xFFF59E0B),
    )
    val particles = remember {
        val r = Random(42)
        List(70) {
            Particle(
                x = 0.5f,
                y = 0.2f,
                dx = (r.nextFloat() - 0.5f) * 1.2f,
                dy = r.nextFloat() * -0.8f - 0.2f,
                rotation = r.nextFloat() * 360f,
                dRot = (r.nextFloat() - 0.5f) * 720f,
                color = colors[r.nextInt(colors.size)],
            )
        }
    }
    Canvas(modifier) {
        val t = progress.value
        val w = size.width
        val h = size.height
        particles.forEach { p ->
            val cx = (p.x + p.dx * t * 0.8f) * w
            val cy = (p.y + p.dy * t + t * t * 1.5f) * h
            val alpha = (1f - t * 1.2f).coerceIn(0f, 1f)
            rotate(p.rotation + p.dRot * t, pivot = Offset(cx, cy)) {
                drawRect(color = p.color.copy(alpha = alpha), topLeft = Offset(cx - 6f, cy - 4f), size = Size(12f, 8f))
            }
        }
    }
}

@Composable
fun DayCompleteCelebration(
    topicTitle: String,
    streak: Int,
    onOpenProgress: () -> Unit,
    onDismiss: () -> Unit,
) {
    BackHandler(onBack = onDismiss)
    Box(
        modifier = Modifier
            .fillMaxSize()
            .clickable(indication = null, interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }, onClick = onDismiss),
        contentAlignment = Alignment.Center,
    ) {
        Box(modifier = Modifier.fillMaxSize().clickable(indication = null, interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }, onClick = {})) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clickable(indication = null, interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }, onClick = onDismiss)
                    .background(Color.Black.copy(alpha = 0.45f))
            )
            Confetti(modifier = Modifier.fillMaxSize())
        }

        val titleText = stringResource(R.string.day_complete_title)
        ElevatedCard(
            modifier = Modifier
                .fillMaxWidth(0.855f)
                .padding(24.dp)
                .semantics {
                    liveRegion = LiveRegionMode.Polite
                    paneTitle = titleText
                },
            shape = RoundedCornerShape(28.dp),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(Spacing.md),
            ) {
                Surface(
                    modifier = Modifier.size(72.dp),
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primaryContainer,
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.Check,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.size(40.dp),
                        )
                    }
                }

                Text(
                    text = titleText,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
                )

                Text(
                    text = stringResource(R.string.day_complete_body, topicTitle),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                )

                if (streak >= 2) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.secondaryContainer,
                    ) {
                        Text(
                            text = pluralStringResource(R.plurals.day_streak, streak, streak),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        )
                    }
                }

                Spacer(Modifier.height(Spacing.sm))

                Button(
                    onClick = onOpenProgress,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp),
                ) {
                    Text(stringResource(R.string.day_complete_open_progress))
                }

                TextButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp),
                ) {
                    Text(stringResource(R.string.day_complete_continue))
                }
            }
        }
    }
}

@Preview(name = "Light - Streak 1")
@Composable
private fun DayCompletePreview1() {
    CurioTheme {
        DayCompleteCelebration(topicTitle = "Marte", streak = 1, onOpenProgress = {}, onDismiss = {})
    }
}

@Preview(name = "Dark - Streak 5")
@Composable
private fun DayCompletePreview5() {
    CurioTheme(darkTheme = true) {
        DayCompleteCelebration(topicTitle = "Soarele", streak = 5, onOpenProgress = {}, onDismiss = {})
    }
}
