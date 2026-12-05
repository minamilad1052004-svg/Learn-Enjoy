package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.example.model.ShapeType
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

/**
 * Renders high-quality, glossy cartoon geometric shapes with subtle depth,
 * darker tactile border, highlight sheen, and optional cute kawaii face.
 */
@Composable
fun GeometricShapeCanvas(
    shapeType: ShapeType,
    color: Color,
    modifier: Modifier = Modifier,
    sizeFraction: Float = 1f,
    rotationDegrees: Float = 0f,
    showCuteFace: Boolean = false,
    outlineOnly: Boolean = false,
) {
    val lightTint = lerp(color, Color.White, 0.36f)
    val darkStroke = lerp(color, Color.Black, 0.25f)
    val shadowColor = Color.Black.copy(alpha = 0.12f)

    Canvas(
        modifier = modifier
            .aspectRatio(1f)
            .semantics { contentDescription = shapeType.arabicName }
    ) {
        val minDim = min(size.width, size.height)
        val clampedFraction = sizeFraction.coerceIn(0.45f, 1.0f)
        val drawRadius = (minDim * 0.43f) * clampedFraction
        val center = Offset(size.width / 2f, size.height / 2f)
        val strokeWidth = (minDim * 0.042f).coerceIn(3f, 9f)

        rotate(degrees = rotationDegrees, pivot = center) {
            val fillBrush = Brush.linearGradient(
                colors = listOf(lightTint, color),
                start = Offset(center.x - drawRadius, center.y - drawRadius),
                end = Offset(center.x + drawRadius, center.y + drawRadius),
            )

            when (shapeType) {
                ShapeType.CIRCLE -> {
                    val r = drawRadius * 0.96f
                    if (!outlineOnly) {
                        drawCircle(
                            color = shadowColor,
                            radius = r,
                            center = center + Offset(0f, r * 0.10f),
                        )
                        drawCircle(brush = fillBrush, radius = r, center = center)
                        drawCircle(
                            color = Color.White.copy(alpha = 0.34f),
                            radius = r * 0.24f,
                            center = Offset(center.x - r * 0.34f, center.y - r * 0.34f),
                        )
                    }
                    drawCircle(
                        color = if (outlineOnly) color else darkStroke,
                        radius = r,
                        center = center,
                        style = Stroke(width = strokeWidth),
                    )
                }

                ShapeType.SQUARE -> {
                    val side = drawRadius * 1.66f
                    val topLeft = Offset(center.x - side / 2f, center.y - side / 2f)
                    val corner = CornerRadius(side * 0.16f, side * 0.16f)
                    if (!outlineOnly) {
                        drawRoundRect(
                            color = shadowColor,
                            topLeft = topLeft + Offset(0f, side * 0.06f),
                            size = Size(side, side),
                            cornerRadius = corner,
                        )
                        drawRoundRect(
                            brush = fillBrush,
                            topLeft = topLeft,
                            size = Size(side, side),
                            cornerRadius = corner,
                        )
                        drawRoundRect(
                            color = Color.White.copy(alpha = 0.28f),
                            topLeft = topLeft + Offset(side * 0.12f, side * 0.10f),
                            size = Size(side * 0.38f, side * 0.14f),
                            cornerRadius = CornerRadius(side * 0.08f, side * 0.08f),
                        )
                    }
                    drawRoundRect(
                        color = if (outlineOnly) color else darkStroke,
                        topLeft = topLeft,
                        size = Size(side, side),
                        cornerRadius = corner,
                        style = Stroke(width = strokeWidth),
                    )
                }

                ShapeType.RECTANGLE -> {
                    // Clearly wide 1.82:1 ratio so it is unmistakably distinct from Square even when rotated
                    val rectW = drawRadius * 2.02f
                    val rectH = drawRadius * 1.10f
                    val topLeft = Offset(center.x - rectW / 2f, center.y - rectH / 2f)
                    val corner = CornerRadius(rectH * 0.18f, rectH * 0.18f)
                    if (!outlineOnly) {
                        drawRoundRect(
                            color = shadowColor,
                            topLeft = topLeft + Offset(0f, rectH * 0.09f),
                            size = Size(rectW, rectH),
                            cornerRadius = corner,
                        )
                        drawRoundRect(
                            brush = fillBrush,
                            topLeft = topLeft,
                            size = Size(rectW, rectH),
                            cornerRadius = corner,
                        )
                        drawRoundRect(
                            color = Color.White.copy(alpha = 0.28f),
                            topLeft = topLeft + Offset(rectW * 0.09f, rectH * 0.14f),
                            size = Size(rectW * 0.40f, rectH * 0.18f),
                            cornerRadius = CornerRadius(rectH * 0.10f, rectH * 0.10f),
                        )
                    }
                    drawRoundRect(
                        color = if (outlineOnly) color else darkStroke,
                        topLeft = topLeft,
                        size = Size(rectW, rectH),
                        cornerRadius = corner,
                        style = Stroke(width = strokeWidth),
                    )
                }

                ShapeType.TRIANGLE -> {
                    val path = buildTrianglePath(center, drawRadius * 1.04f)
                    val shadowPath = buildTrianglePath(
                        center + Offset(0f, drawRadius * 0.10f),
                        drawRadius * 1.04f,
                    )
                    if (!outlineOnly) {
                        drawPath(path = shadowPath, color = shadowColor)
                        drawPath(path = path, brush = fillBrush)
                    }
                    drawPath(
                        path = path,
                        color = if (outlineOnly) color else darkStroke,
                        style = Stroke(
                            width = strokeWidth,
                            join = StrokeJoin.Round,
                            cap = StrokeCap.Round,
                        ),
                    )
                }

                ShapeType.STAR -> {
                    val path = buildStarPath(center, drawRadius * 1.06f, drawRadius * 0.48f)
                    val shadowPath = buildStarPath(
                        center + Offset(0f, drawRadius * 0.09f),
                        drawRadius * 1.06f,
                        drawRadius * 0.48f,
                    )
                    if (!outlineOnly) {
                        drawPath(path = shadowPath, color = shadowColor)
                        drawPath(path = path, brush = fillBrush)
                    }
                    drawPath(
                        path = path,
                        color = if (outlineOnly) color else darkStroke,
                        style = Stroke(
                            width = strokeWidth,
                            join = StrokeJoin.Round,
                            cap = StrokeCap.Round,
                        ),
                    )
                }

                ShapeType.HEART -> {
                    val path = buildHeartPath(center, drawRadius * 1.04f)
                    val shadowPath = buildHeartPath(
                        center + Offset(0f, drawRadius * 0.09f),
                        drawRadius * 1.04f,
                    )
                    if (!outlineOnly) {
                        drawPath(path = shadowPath, color = shadowColor)
                        drawPath(path = path, brush = fillBrush)
                        drawCircle(
                            color = Color.White.copy(alpha = 0.30f),
                            radius = drawRadius * 0.18f,
                            center = Offset(center.x - drawRadius * 0.38f, center.y - drawRadius * 0.28f),
                        )
                    }
                    drawPath(
                        path = path,
                        color = if (outlineOnly) color else darkStroke,
                        style = Stroke(
                            width = strokeWidth,
                            join = StrokeJoin.Round,
                            cap = StrokeCap.Round,
                        ),
                    )
                }
            }

            if (showCuteFace && !outlineOnly) {
                val faceYOffset = when (shapeType) {
                    ShapeType.TRIANGLE -> drawRadius * 0.22f
                    ShapeType.HEART -> -drawRadius * 0.06f
                    else -> 0f
                }
                drawCuteFace(
                    center = Offset(center.x, center.y + faceYOffset),
                    scale = drawRadius * 0.42f,
                )
            }
        }
    }
}

private fun buildTrianglePath(center: Offset, radius: Float): Path {
    val top = Offset(center.x, center.y - radius * 0.95f)
    val bottomRight = Offset(center.x + radius * 0.94f, center.y + radius * 0.78f)
    val bottomLeft = Offset(center.x - radius * 0.94f, center.y + radius * 0.78f)
    return Path().apply {
        moveTo(top.x, top.y)
        lineTo(bottomRight.x, bottomRight.y)
        lineTo(bottomLeft.x, bottomLeft.y)
        close()
    }
}

private fun buildStarPath(center: Offset, outerRadius: Float, innerRadius: Float): Path {
    val path = Path()
    val points = 5
    val angleStep = PI / points
    for (i in 0 until points * 2) {
        val r = if (i % 2 == 0) outerRadius else innerRadius
        val angle = i * angleStep - PI / 2.0
        val x = center.x + (r * cos(angle)).toFloat()
        val y = center.y + (r * sin(angle)).toFloat()
        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    path.close()
    return path
}

private fun buildHeartPath(center: Offset, radius: Float): Path {
    val topDipY = center.y - radius * 0.28f
    val bottomTipY = center.y + radius * 0.92f
    return Path().apply {
        moveTo(center.x, bottomTipY)
        cubicTo(
            center.x - radius * 1.18f, center.y + radius * 0.28f,
            center.x - radius * 1.12f, center.y - radius * 0.95f,
            center.x, topDipY,
        )
        cubicTo(
            center.x + radius * 1.12f, center.y - radius * 0.95f,
            center.x + radius * 1.18f, center.y + radius * 0.28f,
            center.x, bottomTipY,
        )
        close()
    }
}

private fun DrawScope.drawCuteFace(center: Offset, scale: Float) {
    val eyeOffsetX = scale * 0.56f
    val eyeY = center.y - scale * 0.14f
    val eyeRadius = (scale * 0.17f).coerceAtLeast(2.5f)
    val inkColor = Color(0xFF1E293B)

    // Left & right eyes with tiny white sparkle
    drawCircle(color = inkColor, radius = eyeRadius, center = Offset(center.x - eyeOffsetX, eyeY))
    drawCircle(color = inkColor, radius = eyeRadius, center = Offset(center.x + eyeOffsetX, eyeY))
    drawCircle(
        color = Color.White,
        radius = eyeRadius * 0.38f,
        center = Offset(center.x - eyeOffsetX - eyeRadius * 0.28f, eyeY - eyeRadius * 0.28f),
    )
    drawCircle(
        color = Color.White,
        radius = eyeRadius * 0.38f,
        center = Offset(center.x + eyeOffsetX - eyeRadius * 0.28f, eyeY - eyeRadius * 0.28f),
    )

    // Rosy cheeks
    val cheekColor = Color(0xFFFF8FAB).copy(alpha = 0.55f)
    drawCircle(
        color = cheekColor,
        radius = eyeRadius * 0.85f,
        center = Offset(center.x - eyeOffsetX * 1.35f, eyeY + eyeRadius * 1.4f),
    )
    drawCircle(
        color = cheekColor,
        radius = eyeRadius * 0.85f,
        center = Offset(center.x + eyeOffsetX * 1.35f, eyeY + eyeRadius * 1.4f),
    )

    // Cheerful smile curve
    val smilePath = Path().apply {
        val mouthWidth = scale * 0.48f
        val mouthY = center.y + scale * 0.18f
        moveTo(center.x - mouthWidth, mouthY)
        quadraticTo(center.x, mouthY + scale * 0.45f, center.x + mouthWidth, mouthY)
    }
    drawPath(
        path = smilePath,
        color = inkColor,
        style = Stroke(width = (scale * 0.12f).coerceAtLeast(2.5f), cap = StrokeCap.Round),
    )
}
