package com.example.fairweather.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import com.example.fairweather.domain.WeatherKind
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun WeatherIcon(
    kind: WeatherKind,
    isDay: Boolean = true,
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.primary
) {
    Canvas(modifier = modifier) {
        when (kind) {
            WeatherKind.Clear -> {
                if (isDay) {
                    drawSun(color, center, size.width * 0.20f, size.width * 0.33f, size.width * 0.045f)
                } else {
                    drawArc(
                        color = color,
                        startAngle = 45f,
                        sweepAngle = 270f,
                        useCenter = false,
                        style = Stroke(width = size.width * 0.11f, cap = StrokeCap.Round)
                    )
                }
            }
            WeatherKind.PartlyCloudy -> {
                drawSun(color, Offset(size.width * 0.32f, size.height * 0.30f), size.width * 0.11f, size.width * 0.20f, size.width * 0.028f)
                drawCloud(color, Offset(size.width * 0.58f, size.height * 0.60f), size.width * 0.34f)
            }
            WeatherKind.Cloudy -> {
                drawCloud(color, center, size.width * 0.42f)
            }
            WeatherKind.Fog -> {
                drawCloud(color, Offset(center.x, size.height * 0.38f), size.width * 0.38f)
                val lineColor = color.copy(alpha = 0.7f)
                listOf(0.68f, 0.80f, 0.92f).forEach { y ->
                    drawLine(
                        lineColor,
                        Offset(size.width * 0.15f, size.height * y),
                        Offset(size.width * 0.85f, size.height * y),
                        strokeWidth = size.width * 0.05f,
                        cap = StrokeCap.Round
                    )
                }
            }
            WeatherKind.Drizzle -> {
                drawCloud(color, Offset(center.x, size.height * 0.36f), size.width * 0.38f)
                drawRainDrops(color, center, size.width, fromY = 0.62f, count = 2, len = 0.10f)
            }
            WeatherKind.Rain -> {
                drawCloud(color, Offset(center.x, size.height * 0.34f), size.width * 0.38f)
                drawRainDrops(color, center, size.width, fromY = 0.60f, count = 3, len = 0.14f)
            }
            WeatherKind.Snow -> {
                drawCloud(color, Offset(center.x, size.height * 0.34f), size.width * 0.38f)
                listOf(0.66f, 0.78f, 0.90f).forEachIndexed { i, y ->
                    val x = size.width * (0.32f + i * 0.18f)
                    drawCircle(color, radius = size.width * 0.035f, center = Offset(x, size.height * y))
                }
            }
            WeatherKind.Storm -> {
                drawCloud(color, Offset(center.x, size.height * 0.32f), size.width * 0.38f)
                drawBolt(color, size)
            }
        }
    }
}

private fun DrawScope.drawSun(
    color: Color,
    center: Offset,
    radius: Float,
    rayEnd: Float,
    rayWidth: Float
) {
    drawCircle(color = color, radius = radius, center = center)
    for (i in 0..7) {
        val angle = Math.toRadians(i * 45.0)
        val cos = cos(angle).toFloat()
        val sin = sin(angle).toFloat()
        val rayStart = radius + rayWidth
        drawLine(
            color = color,
            start = Offset(center.x + cos * rayStart, center.y + sin * rayStart),
            end = Offset(center.x + cos * rayEnd, center.y + sin * rayEnd),
            strokeWidth = rayWidth,
            cap = StrokeCap.Round
        )
    }
}

private fun DrawScope.drawCloud(color: Color, center: Offset, scale: Float) {
    drawCircle(color, radius = scale * 0.30f, center = Offset(center.x - scale * 0.30f, center.y + scale * 0.06f))
    drawCircle(color, radius = scale * 0.40f, center = center)
    drawCircle(color, radius = scale * 0.28f, center = Offset(center.x + scale * 0.32f, center.y + scale * 0.08f))
}

private fun DrawScope.drawRainDrops(
    color: Color,
    center: Offset,
    width: Float,
    fromY: Float,
    count: Int,
    len: Float
) {
    val height = size.height
    repeat(count) { i ->
        val x = width * (0.32f + i * (0.36f / (count - 1).coerceAtLeast(1)))
        drawLine(
            color,
            Offset(x, height * fromY),
            Offset(x - width * 0.04f, height * (fromY + len)),
            strokeWidth = width * 0.04f,
            cap = StrokeCap.Round
        )
    }
}

private fun DrawScope.drawBolt(color: Color, size: androidx.compose.ui.geometry.Size) {
    val w = size.width
    val h = size.height
    val path = Path().apply {
        moveTo(w * 0.56f, h * 0.55f)
        lineTo(w * 0.42f, h * 0.74f)
        lineTo(w * 0.52f, h * 0.74f)
        lineTo(w * 0.44f, h * 0.92f)
        lineTo(w * 0.62f, h * 0.70f)
        lineTo(w * 0.51f, h * 0.70f)
        close()
    }
    drawPath(path, color)
}
