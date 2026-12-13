package com.kipon.app.ui.components

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.withTransform
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Full-detail animated Santa Claus, ornate crimson sleigh, overflowing emerald gift sack,
 * fluttering scarf & hat pom-pom, golden harness reins, streaming stardust trail, and
 * 3 articulated galloping reindeer (led by Rudolph with pulsing red nose + headlight cone).
 *
 * Designed on a 462 x 124 virtual coordinate grid (matching Kipon's SantaSleighArt SVG)
 * and scaled cleanly into any target rectangle in Compose Canvas.
 *
 * @param originTopLeft Top-left anchor where the 462x124 art box begins.
 * @param targetWidthPx Target rendered width in pixels (height scales proportionally).
 * @param stridePhase   Continuous 0f..1f cycle driving reindeer gallop, scarf wave, and stardust shimmer.
 * @param pulse         0.35f..1f breathing value driving Rudolph's nose, bow lantern, and sparkles.
 * @param isDark        Adapts shadow/halo and contrast for Dark vs Light mode.
 * @param alpha         Overall fade alpha (used for smooth mist fade-in / fade-out at lane edges).
 */
fun DrawScope.drawSantaSleighTeam(
    originTopLeft: Offset,
    targetWidthPx: Float,
    stridePhase: Float,
    pulse: Float,
    isDark: Boolean,
    alpha: Float = 1f
) {
    if (alpha <= 0.01f) return
    val scale = targetWidthPx / 462f
    val pitchDeg = sin(stridePhase * 2f * PI.toFloat()) * 2.2f

    withTransform({
        translate(left = originTopLeft.x, top = originTopLeft.y)
        scale(scaleX = scale, scaleY = scale, pivot = Offset.Zero)
        rotate(degrees = pitchDeg, pivot = Offset(230f, 60f))
    }) {
        val goldGrad = Brush.horizontalGradient(
            colors = listOf(
                Color(0xFFFDE68A).copy(alpha = alpha),
                Color(0xFFF59E0B).copy(alpha = alpha),
                Color(0xFFFEF08A).copy(alpha = alpha)
            ),
            startX = 0f,
            endX = 420f
        )

        val sleighGrad = Brush.linearGradient(
            colors = listOf(
                Color(0xFFEF4444).copy(alpha = alpha),
                Color(0xFFBE123C).copy(alpha = alpha),
                Color(0xFF881337).copy(alpha = alpha)
            ),
            start = Offset(94f, 40f),
            end = Offset(188f, 76f)
        )

        val sackGrad = Brush.linearGradient(
            colors = listOf(
                Color(0xFF10B981).copy(alpha = alpha),
                Color(0xFF15803D).copy(alpha = alpha),
                Color(0xFF14532D).copy(alpha = alpha)
            ),
            start = Offset(100f, 26f),
            end = Offset(136f, 54f)
        )

        // ==================== 1. STREAMING MAGIC GOLDEN STARDUST TRAIL ====================
        val dashShift = -stridePhase * 68f
        val stardustMain = Path().apply {
            moveTo(4f, 74f)
            cubicTo(34f, 58f, 64f, 86f, 98f, 68f)
            cubicTo(118f, 58f, 134f, 64f, 150f, 62f)
        }
        drawPath(
            path = stardustMain,
            brush = Brush.horizontalGradient(
                colors = listOf(
                    Color(0xFFFBBF24).copy(alpha = 0f),
                    Color(0xFFFDE68A).copy(alpha = (if (isDark) 0.90f else 0.85f) * alpha),
                    Color(0xFFF59E0B).copy(alpha = 0.92f * alpha)
                ),
                startX = 4f,
                endX = 152f
            ),
            style = Stroke(
                width = 3.4f,
                cap = StrokeCap.Round,
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(18f, 9f, 7f, 10f), dashShift)
            )
        )

        val stardustSub = Path().apply {
            moveTo(16f, 60f)
            cubicTo(46f, 46f, 74f, 74f, 108f, 58f)
            cubicTo(126f, 50f, 138f, 56f, 150f, 56f)
        }
        drawPath(
            path = stardustSub,
            color = Color(0xFFFDE68A).copy(alpha = 0.72f * alpha),
            style = Stroke(
                width = 1.6f,
                cap = StrokeCap.Round,
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 12f), dashShift * 1.25f)
            )
        )

        // Twinkling 4-point Stardust Sparkles
        val sparkles = listOf(
            Triple(26f, 64f, 1.0f),
            Triple(56f, 75f, 0.85f),
            Triple(82f, 56f, 1.15f),
            Triple(114f, 73f, 0.9f)
        )
        sparkles.forEachIndexed { idx, (sx, sy, sScale) ->
            val spAlpha = (if (idx % 2 == 0) pulse else (1.35f - pulse)).coerceIn(0.25f, 1f) * alpha
            val spColor = (if (isDark) Color(0xFFFEF08A) else Color(0xFFD97706)).copy(alpha = spAlpha)
            val star = Path().apply {
                moveTo(sx, sy - 6.5f * sScale)
                lineTo(sx + 1.8f * sScale, sy - 1.8f * sScale)
                lineTo(sx + 6.5f * sScale, sy)
                lineTo(sx + 1.8f * sScale, sy + 1.8f * sScale)
                lineTo(sx, sy + 6.5f * sScale)
                lineTo(sx - 1.8f * sScale, sy + 1.8f * sScale)
                lineTo(sx - 6.5f * sScale, sy)
                lineTo(sx - 1.8f * sScale, sy - 1.8f * sScale)
                close()
            }
            drawPath(star, color = spColor)
        }

        // ==================== 2. GOLDEN HARNESS REINS (SLEIGH -> 3 REINDEER) ====================
        val reinWave = sin(stridePhase * 4f * PI.toFloat()) * 2.2f
        val topRein = Path().apply {
            moveTo(166f, 48f)
            cubicTo(204f, 54f + reinWave, 224f, 51f, 248f, 49f)
            cubicTo(276f, 47f - reinWave, 294f, 46f, 316f, 44f)
            cubicTo(340f, 42f + reinWave, 356f, 40f, 380f, 37f)
        }
        drawPath(
            path = topRein,
            brush = goldGrad,
            style = Stroke(width = 1.6f, cap = StrokeCap.Round)
        )
        val lowerRein = Path().apply {
            moveTo(168f, 53f)
            cubicTo(206f, 58f + reinWave, 226f, 56f, 250f, 53f)
            cubicTo(278f, 51f - reinWave, 296f, 50f, 318f, 48f)
            cubicTo(342f, 46f + reinWave, 358f, 43f, 382f, 41f)
        }
        drawPath(
            path = lowerRein,
            color = Color(0xFFFDE68A).copy(alpha = 0.72f * alpha),
            style = Stroke(
                width = 1.1f,
                cap = StrokeCap.Round,
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(4f, 3f), 0f)
            )
        )

        // ==================== 3. ORNATE SANTA SLEIGH + EXPRESSIVE SANTA CLAUS ====================
        withTransform({ translate(left = 88f, top = 16f) }) {
            // Curled Gold Runners & Support Struts
            val runner = Path().apply {
                moveTo(8f, 64f)
                lineTo(88f, 64f)
                cubicTo(103f, 64f, 111f, 54f, 108f, 44f)
                cubicTo(106f, 38f, 99f, 38f, 97f, 43f)
            }
            drawPath(runner, brush = goldGrad, style = Stroke(width = 3.6f, cap = StrokeCap.Round))
            drawLine(brush = goldGrad, start = Offset(28f, 50f), end = Offset(23f, 64f), strokeWidth = 2.8f, cap = StrokeCap.Round)
            drawLine(brush = goldGrad, start = Offset(74f, 50f), end = Offset(79f, 64f), strokeWidth = 2.8f, cap = StrokeCap.Round)

            // Overflowing Emerald Toy Sack
            val sack = Path().apply {
                moveTo(16f, 34f)
                cubicTo(10f, 22f, 17f, 9f, 30f, 10f)
                cubicTo(43f, 11f, 47f, 22f, 44f, 35f)
                close()
            }
            drawPath(sack, brush = sackGrad)
            drawPath(sack, color = Color(0xFF064E3B).copy(alpha = alpha), style = Stroke(1.1f))

            // Striped Candy Cane peeking out of sack
            val cane = Path().apply {
                moveTo(22f, 14f)
                lineTo(19f, 5f)
                cubicTo(18f, 1.5f, 23.5f, 0.5f, 25.5f, 4f)
            }
            drawPath(cane, color = Color.White.copy(alpha = alpha), style = Stroke(3.0f, cap = StrokeCap.Round))
            drawPath(
                cane,
                color = Color(0xFFEF4444).copy(alpha = alpha),
                style = Stroke(3.0f, cap = StrokeCap.Round, pathEffect = PathEffect.dashPathEffect(floatArrayOf(2.6f, 2.6f), 0f))
            )

            // Wrapped Golden Gift Box peeking from sack
            drawRoundRect(
                color = Color(0xFFF59E0B).copy(alpha = alpha),
                topLeft = Offset(28f, 5.5f),
                size = Size(12f, 11f),
                cornerRadius = CornerRadius(2f, 2f)
            )
            drawLine(Color(0xFFBE123C).copy(alpha = alpha), Offset(34f, 5.5f), Offset(34f, 16.5f), strokeWidth = 1.8f)
            drawLine(Color(0xFFBE123C).copy(alpha = alpha), Offset(28f, 11f), Offset(40f, 11f), strokeWidth = 1.8f)

            // ---- EXPRESSIVE SANTA CLAUS ----
            val scarfWave = sin(stridePhase * 6f * PI.toFloat()) * 2.8f
            val santaBob = sin(stridePhase * 4f * PI.toFloat()) * 1.1f

            withTransform({ translate(left = 44f, top = 4f + santaBob) }) {
                // Fluttering Crimson & Gold Scarf
                val scarf = Path().apply {
                    moveTo(7f, 20f)
                    cubicTo(-2f, 18f + scarfWave, -11f, 14f - scarfWave, -18f, 20f + scarfWave * 0.6f)
                    cubicTo(-12f, 25f - scarfWave * 0.4f, -3f, 26f, 7f, 23.5f)
                    close()
                }
                drawPath(scarf, color = Color(0xFFDC2626).copy(alpha = alpha))
                drawPath(scarf, color = Color(0xFFFDE68A).copy(alpha = alpha), style = Stroke(1.0f))

                // Santa Red Coat Torso + White Fur Trim Down Center
                val torso = Path().apply {
                    moveTo(3f, 19f)
                    cubicTo(3f, 13.5f, 19f, 13.5f, 22f, 20f)
                    lineTo(23f, 33f)
                    lineTo(1f, 33f)
                    close()
                }
                drawPath(torso, color = Color(0xFFDC2626).copy(alpha = alpha))
                drawPath(torso, color = Color(0xFF7F1D1D).copy(alpha = alpha), style = Stroke(1.0f))
                drawLine(Color.White.copy(alpha = alpha), Offset(12f, 19f), Offset(12f, 32f), strokeWidth = 2.6f)

                // Santa Head, Eye & Rosy Cheek
                drawCircle(color = Color(0xFFFED7AA).copy(alpha = alpha), radius = 6.8f, center = Offset(13.5f, 11.5f))
                drawCircle(color = Color(0xFF1F2937).copy(alpha = alpha), radius = 1.1f, center = Offset(16.2f, 10.8f))
                drawCircle(color = Color(0xFFFB7185).copy(alpha = 0.72f * alpha), radius = 1.7f, center = Offset(16.8f, 13.0f))

                // Flowing Fluffy White Beard & Mustache
                val beard = Path().apply {
                    moveTo(7.5f, 12.5f)
                    cubicTo(8.5f, 21.5f, 18.5f, 22.5f, 21.5f, 15.0f)
                    cubicTo(17.5f, 15.5f, 12.0f, 14.0f, 7.5f, 12.5f)
                    close()
                }
                drawPath(beard, color = Color.White.copy(alpha = alpha))
                drawPath(beard, color = Color(0xFFCBD5E1).copy(alpha = alpha), style = Stroke(0.75f))

                // Classic Red Santa Hat + Animated Trailing Tail & White Pom-Pom
                val hatDome = Path().apply {
                    moveTo(6.5f, 8.5f)
                    cubicTo(8.5f, 0.5f, 18f, 0.5f, 20f, 8.5f)
                    close()
                }
                drawPath(hatDome, color = Color(0xFFDC2626).copy(alpha = alpha))

                val hatTail = Path().apply {
                    moveTo(10f, 3.5f)
                    cubicTo(3.5f, 1f + scarfWave * 0.5f, -2f, 4.5f - scarfWave * 0.4f, -5.5f, 8.5f + scarfWave * 0.6f)
                }
                drawPath(hatTail, color = Color(0xFFDC2626).copy(alpha = alpha), style = Stroke(4.2f, cap = StrokeCap.Round))
                drawCircle(
                    color = Color.White.copy(alpha = alpha),
                    radius = 3.1f,
                    center = Offset(-6.5f, 9.2f + scarfWave * 0.6f)
                )
                // White Fuzzy Hat Brim
                drawRoundRect(
                    color = Color.White.copy(alpha = alpha),
                    topLeft = Offset(5.5f, 6.8f),
                    size = Size(15.2f, 3.6f),
                    cornerRadius = CornerRadius(1.8f, 1.8f)
                )

                // Raised Arm & Glove Holding Golden Reins
                drawLine(
                    color = Color(0xFFDC2626).copy(alpha = alpha),
                    start = Offset(19f, 22f),
                    end = Offset(30.5f, 24.5f),
                    strokeWidth = 4.0f,
                    cap = StrokeCap.Round
                )
                drawCircle(color = Color.White.copy(alpha = alpha), radius = 2.0f, center = Offset(28.5f, 24.1f))
                drawCircle(color = Color(0xFF1F2937).copy(alpha = alpha), radius = 2.3f, center = Offset(31.2f, 24.5f))
            }

            // Crimson Gradient Sleigh Hull
            val hull = Path().apply {
                moveTo(9f, 26f)
                cubicTo(16f, 26f, 24f, 34f, 36f, 35.5f)
                lineTo(70f, 35.5f)
                cubicTo(79f, 35.5f, 84f, 26f, 93f, 26f)
                cubicTo(97.5f, 26f, 98.5f, 31.5f, 94.5f, 35.5f)
                cubicTo(88f, 43.5f, 85f, 53f, 75f, 54f)
                lineTo(22f, 54f)
                cubicTo(11.5f, 53f, 5.5f, 40.5f, 5.5f, 31f)
                cubicTo(5.5f, 27f, 7.5f, 26f, 9f, 26f)
                close()
            }
            drawPath(hull, brush = sleighGrad)
            drawPath(hull, color = Color(0xFF7F1D1D).copy(alpha = alpha), style = Stroke(1.2f))

            // White Fur-Trimmed Upper Sleigh Rim
            val furRim = Path().apply {
                moveTo(8.5f, 27f)
                cubicTo(16f, 27f, 24f, 35f, 36f, 36f)
                lineTo(70f, 36f)
                cubicTo(79f, 36f, 84f, 27f, 93.5f, 27f)
            }
            drawPath(furRim, color = Color(0xFFFFF7ED).copy(alpha = alpha), style = Stroke(3.4f, cap = StrokeCap.Round))

            // Gilded Scrollwork Filigree along Hull
            val filigree = Path().apply {
                moveTo(20f, 44f)
                cubicTo(28f, 38.5f, 37f, 49f, 47f, 44f)
                cubicTo(56f, 38.5f, 64f, 48f, 75f, 43f)
            }
            drawPath(filigree, brush = goldGrad, style = Stroke(2.0f, cap = StrokeCap.Round))
            drawCircle(Color(0xFFFDE68A).copy(alpha = alpha), radius = 1.6f, center = Offset(33f, 44f))
            drawCircle(Color(0xFFFDE68A).copy(alpha = alpha), radius = 1.6f, center = Offset(60f, 44f))

            // Glowing Pulsing Brass Bow Lantern
            val lanternCenter = Offset(95.5f, 29f)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color(0xFFFEF9C3).copy(alpha = pulse * alpha),
                        Color(0xFFFBBF24).copy(alpha = 0.55f * pulse * alpha),
                        Color.Transparent
                    ),
                    center = lanternCenter,
                    radius = 12f
                ),
                radius = 12f,
                center = lanternCenter
            )
            drawRoundRect(
                color = Color(0xFFFEF08A).copy(alpha = alpha),
                topLeft = Offset(93f, 25.5f),
                size = Size(5f, 7f),
                cornerRadius = CornerRadius(1.5f, 1.5f)
            )
            drawLine(Color(0xFF92400E).copy(alpha = alpha), Offset(92.5f, 25.5f), Offset(98.5f, 25.5f), strokeWidth = 1.3f)
            drawLine(Color(0xFF92400E).copy(alpha = alpha), Offset(93f, 32.5f), Offset(98f, 32.5f), strokeWidth = 1.3f)
        }

        // ==================== 4. THREE ARTICULATED GALLOPING REINDEER ====================
        drawArticulatedReindeer(
            x = 204f,
            y = 32f,
            scale = 0.94f,
            gaitRad = (stridePhase * 6f * PI.toFloat()) + 1.6f,
            isRudolph = false,
            index = 0,
            pulse = pulse,
            isDark = isDark,
            alpha = alpha
        )
        drawArticulatedReindeer(
            x = 270f,
            y = 28f,
            scale = 0.98f,
            gaitRad = (stridePhase * 6f * PI.toFloat()) + 0.8f,
            isRudolph = false,
            index = 1,
            pulse = pulse,
            isDark = isDark,
            alpha = alpha
        )
        drawArticulatedReindeer(
            x = 336f,
            y = 22f,
            scale = 1.05f,
            gaitRad = stridePhase * 6f * PI.toFloat(),
            isRudolph = true,
            index = 2,
            pulse = pulse,
            isDark = isDark,
            alpha = alpha
        )
    }
}

private fun DrawScope.drawArticulatedReindeer(
    x: Float,
    y: Float,
    scale: Float,
    gaitRad: Float,
    isRudolph: Boolean,
    index: Int,
    pulse: Float,
    isDark: Boolean,
    alpha: Float
) {
    val furLight = (if (isDark) Color(0xFFC68B59) else Color(0xFFA96B3D)).copy(alpha = alpha)
    val furMid = (if (isDark) Color(0xFF9A6035) else Color(0xFF804A24)).copy(alpha = alpha)
    val furDark = (if (isDark) Color(0xFF693C1D) else Color(0xFF583015)).copy(alpha = alpha)
    val antlerColor = (if (isDark) Color(0xFFF2D3A8) else Color(0xFF784421)).copy(alpha = alpha)
    val hoofColor = Color(0xFF1F1612).copy(alpha = alpha)
    val blanketColor = (if (index % 2 == 0) Color(0xFFDC2626) else Color(0xFF15803D)).copy(alpha = alpha)

    val gallopBob = sin(gaitRad) * 2.2f
    val frontSwing = sin(gaitRad) * 26f
    val backSwing = -sin(gaitRad + 0.5f) * 26f
    val frontFarSwing = sin(gaitRad + PI.toFloat()) * 22f
    val backFarSwing = -sin(gaitRad + PI.toFloat() + 0.5f) * 22f

    withTransform({
        translate(left = x, top = y + gallopBob)
        scale(scaleX = scale, scaleY = scale, pivot = Offset.Zero)
    }) {
        // Rudolph forward glowing headlight cone
        if (isRudolph) {
            val cone = Path().apply {
                moveTo(55f, 15f)
                lineTo(116f, -3f)
                lineTo(116f, 35f)
                close()
            }
            drawPath(
                path = cone,
                brush = Brush.horizontalGradient(
                    colors = listOf(
                        Color(0xFFFF4D6D).copy(alpha = (if (isDark) 0.45f else 0.30f) * pulse * alpha),
                        Color.Transparent
                    ),
                    startX = 55f,
                    endX = 116f
                )
            )
        }

        // Far Back Leg
        rotate(degrees = backFarSwing, pivot = Offset(15f, 30f)) {
            drawLine(furDark, Offset(15f, 30f), Offset(13f, 48f), strokeWidth = 3.2f, cap = StrokeCap.Round)
            drawRoundRect(hoofColor, Offset(10.5f, 47f), Size(4.2f, 2.8f), CornerRadius(1f))
        }
        // Far Front Leg
        rotate(degrees = frontFarSwing, pivot = Offset(36f, 29f)) {
            drawLine(furDark, Offset(36f, 29f), Offset(38f, 47f), strokeWidth = 3.2f, cap = StrokeCap.Round)
            drawRoundRect(hoofColor, Offset(36.2f, 46f), Size(4.2f, 2.8f), CornerRadius(1f))
        }

        // Flicking Tail
        val tailFlick = sin(gaitRad * 2f) * 10f
        rotate(degrees = tailFlick, pivot = Offset(9f, 24f)) {
            val tail = Path().apply {
                moveTo(10f, 24f)
                cubicTo(4f, 20f, 1f, 22f, 3f, 26f)
                cubicTo(5f, 28f, 8f, 27f, 10f, 26f)
                close()
            }
            drawPath(tail, color = Color(0xFFF5E6D3).copy(alpha = alpha))
        }

        // Sculpted Reindeer Body, Neck & Head
        val body = Path().apply {
            moveTo(10f, 24f)
            cubicTo(13f, 18f, 27f, 18f, 35f, 20f)
            cubicTo(39f, 14f, 42f, 10f, 47f, 9f)
            cubicTo(51f, 8f, 54.5f, 11f, 55.5f, 15f)
            cubicTo(55.5f, 18.2f, 52f, 19.2f, 48f, 19.2f)
            cubicTo(45f, 22f, 43f, 27f, 40f, 31f)
            cubicTo(33f, 34.5f, 18f, 34.5f, 11f, 30f)
            cubicTo(8f, 28f, 8f, 26f, 10f, 24f)
            close()
        }
        drawPath(
            path = body,
            brush = Brush.linearGradient(
                colors = listOf(furLight, furMid, furDark),
                start = Offset(10f, 9f),
                end = Offset(55f, 34f)
            )
        )

        // Saddle Blanket with Gold Trim
        val blanket = Path().apply {
            moveTo(17f, 19.5f)
            cubicTo(22f, 18.8f, 29f, 19f, 33f, 20.5f)
            lineTo(31f, 28.5f)
            cubicTo(26f, 29.5f, 20f, 29f, 16f, 27.5f)
            close()
        }
        drawPath(blanket, color = blanketColor)
        drawPath(blanket, color = Color(0xFFFBBF24).copy(alpha = alpha), style = Stroke(1.2f))

        // Red Jingle-Bell Collar
        drawLine(Color(0xFFDC2626).copy(alpha = alpha), Offset(38f, 19f), Offset(43.5f, 25.5f), strokeWidth = 2.6f, cap = StrokeCap.Round)
        drawCircle(Color(0xFFFBBF24).copy(alpha = alpha), radius = 1.6f, center = Offset(40.5f, 21.5f))
        drawCircle(Color(0xFFFDE68A).copy(alpha = alpha), radius = 1.6f, center = Offset(43f, 24.8f))

        // Branching Royal Antlers
        val antlers = Path().apply {
            moveTo(46f, 9f)
            cubicTo(45f, 3f, 41f, -1f, 38f, -2f)
            moveTo(44f, 4f)
            cubicTo(46f, 1f, 48f, -1f, 50f, -2f)
            moveTo(48f, 8f)
            cubicTo(49f, 3f, 52f, -1f, 55f, -2f)
            moveTo(50f, 3f)
            cubicTo(52f, 2f, 54f, 3f, 56f, 2f)
        }
        drawPath(
            path = antlers,
            color = antlerColor,
            style = Stroke(width = 1.6f, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )

        // Eye
        drawCircle(Color(0xFF181210).copy(alpha = alpha), radius = 1.2f, center = Offset(49.5f, 12.5f))
        drawCircle(Color.White.copy(alpha = alpha), radius = 0.4f, center = Offset(49.9f, 12.1f))

        // Nose (Rudolph pulsing glowing red nose vs classic dark nose)
        if (isRudolph) {
            val noseCenter = Offset(55.5f, 15.2f)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color(0xFFFFF5F5).copy(alpha = pulse * alpha),
                        Color(0xFFFF2E4C).copy(alpha = 0.9f * pulse * alpha),
                        Color.Transparent
                    ),
                    center = noseCenter,
                    radius = 8.5f
                ),
                radius = 8.5f,
                center = noseCenter
            )
            drawCircle(Color(0xFFEF4444).copy(alpha = alpha), radius = 2.5f, center = noseCenter)
        } else {
            drawCircle(Color(0xFF2C1A12).copy(alpha = alpha), radius = 1.5f, center = Offset(55.2f, 15.2f))
        }

        // Near Back Leg (Articulated upper + lower stride)
        rotate(degrees = backSwing, pivot = Offset(13.5f, 29f)) {
            drawLine(furMid, Offset(13.5f, 29f), Offset(11.5f, 48.5f), strokeWidth = 3.6f, cap = StrokeCap.Round)
            drawRoundRect(hoofColor, Offset(9.0f, 47.5f), Size(4.6f, 3.0f), CornerRadius(1f))
        }
        // Near Front Leg
        rotate(degrees = frontSwing, pivot = Offset(38f, 28f)) {
            drawLine(furLight, Offset(38f, 28f), Offset(40.5f, 48f), strokeWidth = 3.6f, cap = StrokeCap.Round)
            drawRoundRect(hoofColor, Offset(38.6f, 47f), Size(4.6f, 3.0f), CornerRadius(1f))
        }
    }
}

/**
 * Rich, layered festive Christmas tree with scalloped snow-dusted boughs, gold garland swags,
 * twinkling fairy lights with soft glow halos, 5-pointed star topper, and tiny gift boxes at base.
 */
fun DrawScope.drawDetailedChristmasTree(
    centerX: Float,
    baseY: Float,
    treeHeightPx: Float,
    pulse: Float,
    isDark: Boolean
) {
    val s = treeHeightPx / 96f
    val gold = Color(0xFFFBBF24)
    val treeTopColor = if (isDark) Color(0xFF34D399) else Color(0xFF16A34A)
    val treeMidColor = if (isDark) Color(0xFF10B981) else Color(0xFF15803D)
    val treeDeepColor = if (isDark) Color(0xFF065F46) else Color(0xFF14532D)

    // Soft grounding shadow
    drawOval(
        color = (if (isDark) Color.Black else Color(0xFF0F172A)).copy(alpha = if (isDark) 0.4f else 0.14f),
        topLeft = Offset(centerX - 30f * s, baseY - 3f * s),
        size = Size(60f * s, 8f * s)
    )

    // Wood Trunk
    drawRoundRect(
        color = Color(0xFF78350F),
        topLeft = Offset(centerX - 5.5f * s, baseY - 12f * s),
        size = Size(11f * s, 13f * s),
        cornerRadius = CornerRadius(2.5f * s)
    )

    // 3 Sculpted Pine Tiers with Soft Curved Boughs
    val tiers = listOf(
        Triple(baseY - 10f * s, 34f * s, 32f * s),
        Triple(baseY - 32f * s, 27f * s, 30f * s),
        Triple(baseY - 52f * s, 20f * s, 28f * s)
    )
    tiers.forEach { (yBottom, halfW, hTier) ->
        val p = Path().apply {
            moveTo(centerX, yBottom - hTier)
            lineTo(centerX - halfW, yBottom)
            quadraticTo(centerX - halfW * 0.4f, yBottom + 5f * s, centerX, yBottom + 1.5f * s)
            quadraticTo(centerX + halfW * 0.4f, yBottom + 5f * s, centerX + halfW, yBottom)
            close()
        }
        drawPath(
            path = p,
            brush = Brush.verticalGradient(
                colors = listOf(treeTopColor, treeMidColor, treeDeepColor),
                startY = yBottom - hTier,
                endY = yBottom + 4f * s
            )
        )
    }

    // Golden Garland Swags draping across tiers
    val garland1 = Path().apply {
        moveTo(centerX - 21f * s, baseY - 18f * s)
        quadraticTo(centerX, baseY - 9f * s, centerX + 23f * s, baseY - 21f * s)
    }
    val garland2 = Path().apply {
        moveTo(centerX - 15f * s, baseY - 40f * s)
        quadraticTo(centerX, baseY - 32f * s, centerX + 16f * s, baseY - 43f * s)
    }
    drawPath(garland1, color = gold.copy(alpha = 0.78f), style = Stroke(1.8f * s, cap = StrokeCap.Round))
    drawPath(garland2, color = Color(0xFFFDE68A).copy(alpha = 0.78f), style = Stroke(1.6f * s, cap = StrokeCap.Round))

    // Glowing 5-Point Star Topper
    val starY = baseY - 82f * s
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(gold.copy(alpha = 0.65f * pulse), Color.Transparent),
            center = Offset(centerX, starY),
            radius = 14f * s
        ),
        radius = 14f * s,
        center = Offset(centerX, starY)
    )
    val starPath = Path().apply {
        val outerR = 7.5f * s
        val innerR = 3.2f * s
        for (i in 0 until 10) {
            val r = if (i % 2 == 0) outerR else innerR
            val angle = -PI / 2.0 + i * (PI / 5.0)
            val px = centerX + cos(angle).toFloat() * r
            val py = starY + sin(angle).toFloat() * r
            if (i == 0) moveTo(px, py) else lineTo(px, py)
        }
        close()
    }
    drawPath(starPath, color = Color(0xFFFEF08A))

    // Twinkling Fairy Lights & Glossy Baubles
    val ornaments = listOf(
        Offset(centerX - 14f * s, baseY - 20f * s) to Color(0xFFFB7185),
        Offset(centerX + 12f * s, baseY - 18f * s) to gold,
        Offset(centerX - 2f * s, baseY - 26f * s) to Color(0xFF38BDF8),
        Offset(centerX - 10f * s, baseY - 41f * s) to gold,
        Offset(centerX + 10f * s, baseY - 39f * s) to Color(0xFFFB7185),
        Offset(centerX + 1f * s, baseY - 51f * s) to Color(0xFF38BDF8),
        Offset(centerX - 6f * s, baseY - 60f * s) to Color(0xFFFB7185),
        Offset(centerX + 6f * s, baseY - 63f * s) to gold
    )
    ornaments.forEachIndexed { idx, (pt, color) ->
        val twinkle = if (idx % 2 == 0) pulse else (1.35f - pulse).coerceIn(0.35f, 1f)
        drawCircle(color = color.copy(alpha = twinkle * 0.42f), radius = 5.2f * s, center = pt)
        drawCircle(color = color.copy(alpha = 0.85f + 0.15f * twinkle), radius = 2.5f * s, center = pt)
        drawCircle(color = Color.White.copy(alpha = 0.7f * twinkle), radius = 0.9f * s, center = Offset(pt.x - 0.7f * s, pt.y - 0.7f * s))
    }

    // Mini Wrapped Gifts tucked under the Tree
    drawRoundRect(
        color = Color(0xFFE11D48),
        topLeft = Offset(centerX - 24f * s, baseY - 9f * s),
        size = Size(12f * s, 9f * s),
        cornerRadius = CornerRadius(1.8f * s)
    )
    drawLine(gold, Offset(centerX - 18f * s, baseY - 9f * s), Offset(centerX - 18f * s, baseY), strokeWidth = 1.6f * s)

    drawRoundRect(
        color = Color(0xFF2563EB),
        topLeft = Offset(centerX + 11f * s, baseY - 8f * s),
        size = Size(11f * s, 8f * s),
        cornerRadius = CornerRadius(1.8f * s)
    )
    drawLine(Color(0xFFFDE68A), Offset(centerX + 16.5f * s, baseY - 8f * s), Offset(centerX + 16.5f * s, baseY), strokeWidth = 1.5f * s)
}
