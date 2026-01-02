package com.taxcalculator.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.taxcalculator.ui.theme.Pink80
import com.taxcalculator.ui.theme.Purple80
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun AnimatedCircularProgressBar(
    modifier: Modifier = Modifier,
    size: Dp = 200.dp,
    strokeWidth: Dp = 12.dp,
    animationDuration: Int = 2000
) {
    // Infinite rotation animation
    val infiniteTransition = rememberInfiniteTransition(label = "rotation")

    val rotationAngle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = animationDuration,
                easing = LinearEasing
            ),
            repeatMode = RepeatMode.Restart
        ),
        label = "rotation"
    )

    // Pulsating animation
    val scale by infiniteTransition.animateFloat(
        initialValue = 0.95f,
        targetValue = 1.05f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = 1000,
                easing = FastOutSlowInEasing
            ),
            repeatMode = RepeatMode.Reverse
        ),
        label = "scale"
    )

    // Gradient sweep animation
    val sweepAngle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = 1500,
                easing = LinearEasing
            ),
            repeatMode = RepeatMode.Restart
        ),
        label = "sweep"
    )

    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
        ) {
            val canvasSize = this.size.minDimension
            val radius = (canvasSize - strokeWidth.toPx()) / 2
            val center = Offset(this.size.width / 2, this.size.height / 2)

            // Background circle
            drawCircle(
                color = Color.White.copy(alpha = 0.1f),
                radius = radius,
                center = center,
                style = Stroke(width = strokeWidth.toPx(), cap = StrokeCap.Round)
            )

            // Animated arc with gradient
            val startAngle = rotationAngle - 90f
            val arcSweepAngle = 270f

            drawArc(
                brush = Brush.sweepGradient(
                    colors = listOf(
                        Purple80,
                        Pink80,
                        Purple80.copy(alpha = 0.5f),
                        Color.Transparent
                    ),
                    center = center
                ),
                startAngle = startAngle,
                sweepAngle = arcSweepAngle,
                useCenter = false,
                topLeft = Offset(
                    center.x - radius,
                    center.y - radius
                ),
                size = Size(radius * 2, radius * 2),
                style = Stroke(width = strokeWidth.toPx() * scale, cap = StrokeCap.Round)
            )

            // Animated dots around the circle
            for (i in 0 until 8) {
                val angle = (sweepAngle + i * 45f) * Math.PI / 180f
                val dotRadius = strokeWidth.toPx() / 3
                val dotDistance = radius + strokeWidth.toPx() / 2

                val dotX = center.x + cos(angle).toFloat() * dotDistance
                val dotY = center.y + sin(angle).toFloat() * dotDistance

                val alpha = 1f - (i / 8f) * 0.7f

                drawCircle(
                    color = Purple80.copy(alpha = alpha),
                    radius = dotRadius,
                    center = Offset(dotX, dotY)
                )
            }
        }

        // Center icon/text
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = "💼",
                fontSize = 32.sp
            )
            Text(
                text = "Loading",
                style = MaterialTheme.typography.labelLarge,
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp
            )
        }
    }
}

@Composable
fun AnimatedLinearProgressBar(
    modifier: Modifier = Modifier,
    height: Dp = 8.dp,
    animationDuration: Int = 1500
) {
    val infiniteTransition = rememberInfiniteTransition(label = "linear_progress")

    val offset by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = animationDuration,
                easing = LinearEasing
            ),
            repeatMode = RepeatMode.Restart
        ),
        label = "offset"
    )

    Canvas(
        modifier = modifier
            .fillMaxWidth(0.8f)
            .height(height)
    ) {
        val canvasWidth = size.width
        val canvasHeight = size.height
        val cornerRadius = canvasHeight / 2

        // Background
        drawRoundRect(
            color = Color.White.copy(alpha = 0.1f),
            size = Size(canvasWidth, canvasHeight),
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(cornerRadius, cornerRadius)
        )

        // Animated gradient bar
        val barWidth = canvasWidth * 0.3f
        val barOffset = (canvasWidth + barWidth) * offset - barWidth

        drawRoundRect(
            brush = Brush.horizontalGradient(
                colors = listOf(
                    Color.Transparent,
                    Purple80,
                    Pink80,
                    Purple80,
                    Color.Transparent
                ),
                startX = barOffset,
                endX = barOffset + barWidth
            ),
            topLeft = Offset(barOffset, 0f),
            size = Size(barWidth, canvasHeight),
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(cornerRadius, cornerRadius)
        )
    }
}

@Composable
fun AnimatedDotsProgressBar(
    modifier: Modifier = Modifier,
    dotSize: Dp = 12.dp,
    spacing: Dp = 8.dp,
    animationDuration: Int = 600
) {
    val infiniteTransition = rememberInfiniteTransition(label = "dots")

    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(spacing),
        verticalAlignment = Alignment.CenterVertically
    ) {
        repeat(5) { index ->
            val scale by infiniteTransition.animateFloat(
                initialValue = 0.5f,
                targetValue = 1f,
                animationSpec = infiniteRepeatable(
                    animation = tween(
                        durationMillis = animationDuration,
                        delayMillis = index * 100,
                        easing = FastOutSlowInEasing
                    ),
                    repeatMode = RepeatMode.Reverse
                ),
                label = "dot_$index"
            )

            val alpha by infiniteTransition.animateFloat(
                initialValue = 0.3f,
                targetValue = 1f,
                animationSpec = infiniteRepeatable(
                    animation = tween(
                        durationMillis = animationDuration,
                        delayMillis = index * 100,
                        easing = FastOutSlowInEasing
                    ),
                    repeatMode = RepeatMode.Reverse
                ),
                label = "alpha_$index"
            )

            Canvas(
                modifier = Modifier.size(dotSize)
            ) {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Purple80.copy(alpha = alpha),
                            Pink80.copy(alpha = alpha * 0.7f)
                        )
                    ),
                    radius = (dotSize.toPx() / 2) * scale
                )
            }
        }
    }
}
