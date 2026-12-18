package com.spook.kalilauncher.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.cos
import kotlin.math.sin

/**
 * Ícones neon desenhados no estilo SPOOK, dentro de um círculo com borda.
 *
 * Tipos usados pelo launcher:
 *  0 prompt `>_` · 1 raio (root) · 2 monitor (KeX) · 3 parar · 4 update ·
 *  5 listas · 6 chave (senha) · 7 disco (backup) · 8 cifrão (Termux) ·
 *  10 lupa · 11 globo · 12 explosão · 13 ondas · 14 wifi · 15 frasco ·
 *  16 engrenagem · 17 nós · 18 caixa de ferramentas
 */
@Composable
fun SpookIcone(tipo: Int, cor: Color, tamanho: Dp = 30.dp) {
    Box(
        Modifier
            .size(tamanho)
            .clip(CircleShape)
            .background(cor.copy(alpha = 0.14f))
            .border(1.dp, cor.copy(alpha = 0.55f), CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        if (tipo == 8) {
            Text(
                "$",
                fontFamily = MonoFont,
                fontSize = (tamanho.value * 0.5f).sp,
                fontWeight = FontWeight.Bold,
                color = cor,
            )
        } else {
            Canvas(Modifier.size(tamanho / 2)) { desenharSpook(tipo, cor) }
        }
    }
}

private fun DrawScope.desenharSpook(tipo: Int, cor: Color) {
    val w = size.width
    val h = size.height
    val esp = 1.8.dp.toPx()
    val estilo = Stroke(width = esp, cap = StrokeCap.Round, join = StrokeJoin.Round)

    when (tipo) {
        0 -> { // prompt >_
            drawPath(
                Path().apply {
                    moveTo(w * 0.1f, h * 0.15f)
                    lineTo(w * 0.55f, h * 0.5f)
                    lineTo(w * 0.1f, h * 0.85f)
                },
                cor, style = estilo,
            )
            drawLine(
                cor, Offset(w * 0.62f, h * 0.9f), Offset(w, h * 0.9f),
                strokeWidth = esp, cap = StrokeCap.Round,
            )
        }
        1 -> { // raio
            drawPath(
                Path().apply {
                    moveTo(w * 0.62f, 0f)
                    lineTo(w * 0.2f, h * 0.55f)
                    lineTo(w * 0.5f, h * 0.55f)
                    lineTo(w * 0.38f, h)
                    lineTo(w * 0.8f, h * 0.45f)
                    lineTo(w * 0.5f, h * 0.45f)
                    close()
                },
                cor,
            )
        }
        2 -> { // monitor
            drawRoundRect(
                cor, Offset(w * 0.02f, h * 0.08f), Size(w * 0.96f, h * 0.62f),
                CornerRadius(w * 0.1f), style = estilo,
            )
            drawLine(cor, Offset(w * 0.5f, h * 0.7f), Offset(w * 0.5f, h * 0.88f), strokeWidth = esp)
            drawLine(
                cor, Offset(w * 0.28f, h * 0.93f), Offset(w * 0.72f, h * 0.93f),
                strokeWidth = esp, cap = StrokeCap.Round,
            )
        }
        3 -> drawRoundRect( // parar
            cor, Offset(w * 0.2f, h * 0.2f), Size(w * 0.6f, h * 0.6f),
            CornerRadius(w * 0.1f),
        )
        4 -> { // update
            drawArc(cor, 40f, 280f, false, Offset.Zero, Size(w, h), style = estilo)
            val ang = Math.toRadians(40.0)
            val px = w * 0.5f + w * 0.5f * cos(ang).toFloat()
            val py = h * 0.5f + h * 0.5f * sin(ang).toFloat()
            drawPath(
                Path().apply {
                    moveTo(px - w * 0.16f, py - h * 0.02f)
                    lineTo(px, py)
                    lineTo(px, py - h * 0.16f)
                },
                cor, style = estilo,
            )
        }
        5 -> { // listas
            listOf(0.2f, 0.5f, 0.8f).forEach { y ->
                drawCircle(cor, radius = w * 0.07f, center = Offset(w * 0.1f, h * y))
                drawLine(
                    cor, Offset(w * 0.28f, h * y), Offset(w * 0.95f, h * y),
                    strokeWidth = esp, cap = StrokeCap.Round,
                )
            }
        }
        6 -> { // chave
            drawCircle(
                cor, radius = w * 0.22f, center = Offset(w * 0.28f, h * 0.28f),
                style = estilo,
            )
            drawLine(cor, Offset(w * 0.44f, h * 0.44f), Offset(w * 0.9f, h * 0.9f), strokeWidth = esp, cap = StrokeCap.Round)
            drawLine(cor, Offset(w * 0.82f, h * 0.82f), Offset(w * 0.64f, h * 0.98f), strokeWidth = esp, cap = StrokeCap.Round)
            drawLine(cor, Offset(w * 0.64f, h * 0.64f), Offset(w * 0.46f, h * 0.8f), strokeWidth = esp, cap = StrokeCap.Round)
        }
        7 -> { // disco (floppy)
            drawRoundRect(
                cor, Offset(w * 0.08f, h * 0.08f), Size(w * 0.84f, h * 0.84f),
                CornerRadius(w * 0.08f), style = estilo,
            )
            drawRect(cor, Offset(w * 0.3f, h * 0.08f), Size(w * 0.4f, h * 0.26f))
            drawRoundRect(
                cor, Offset(w * 0.26f, h * 0.58f), Size(w * 0.48f, h * 0.34f),
                CornerRadius(w * 0.05f),
            )
        }
        10 -> { // lupa
            drawCircle(cor, radius = w * 0.3f, center = Offset(w * 0.4f, h * 0.4f), style = estilo)
            drawLine(cor, Offset(w * 0.63f, h * 0.63f), Offset(w * 0.92f, h * 0.92f), strokeWidth = esp, cap = StrokeCap.Round)
        }
        11 -> { // globo
            drawCircle(cor, radius = w * 0.45f, center = Offset(w * 0.5f, h * 0.5f), style = estilo)
            drawOval(cor, Offset(w * 0.1f, h * 0.3f), Size(w * 0.8f, h * 0.4f), style = estilo)
            drawLine(cor, Offset(w * 0.5f, h * 0.05f), Offset(w * 0.5f, h * 0.95f), strokeWidth = esp)
        }
        12 -> { // explosão (estrela de 8 pontas)
            val pts = 8
            val path = Path()
            for (i in 0 until pts * 2) {
                val ang = Math.toRadians(i * 180.0 / pts - 90)
                val r = if (i % 2 == 0) 0.5f else 0.2f
                val x = w * 0.5f + w * r * cos(ang).toFloat()
                val y = h * 0.5f + h * r * sin(ang).toFloat()
                if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
            }
            path.close()
            drawPath(path, cor)
        }
        13 -> { // ondas
            listOf(0.25f, 0.55f, 0.85f).forEach { y ->
                drawPath(
                    Path().apply {
                        moveTo(0f, h * y)
                        quadraticTo(w * 0.25f, h * (y - 0.16f), w * 0.5f, h * y)
                        quadraticTo(w * 0.75f, h * (y + 0.16f), w, h * y)
                    },
                    cor, style = estilo,
                )
            }
        }
        14 -> { // wifi
            drawCircle(cor, radius = w * 0.08f, center = Offset(w * 0.5f, h * 0.85f))
            drawArc(cor, 200f, 140f, false, Offset(0f, h * 0.35f), Size(w, h), style = estilo)
            drawArc(cor, 200f, 140f, false, Offset(w * 0.2f, h * 0.55f), Size(w * 0.6f, h * 0.6f), style = estilo)
        }
        15 -> { // frasco
            drawPath(
                Path().apply {
                    moveTo(w * 0.35f, h * 0.05f)
                    lineTo(w * 0.35f, h * 0.38f)
                    lineTo(w * 0.08f, h * 0.9f)
                    lineTo(w * 0.92f, h * 0.9f)
                    lineTo(w * 0.65f, h * 0.38f)
                    lineTo(w * 0.65f, h * 0.05f)
                },
                cor, style = estilo,
            )
            drawLine(cor, Offset(w * 0.28f, h * 0.05f), Offset(w * 0.72f, h * 0.05f), strokeWidth = esp, cap = StrokeCap.Round)
        }
        16 -> { // engrenagem
            drawCircle(cor, radius = w * 0.26f, center = Offset(w * 0.5f, h * 0.5f), style = estilo)
            for (i in 0 until 8) {
                val ang = Math.toRadians(i * 45.0)
                val c = cos(ang).toFloat()
                val s = sin(ang).toFloat()
                drawLine(
                    cor,
                    Offset(w * 0.5f + w * 0.34f * c, h * 0.5f + h * 0.34f * s),
                    Offset(w * 0.5f + w * 0.48f * c, h * 0.5f + h * 0.48f * s),
                    strokeWidth = esp, cap = StrokeCap.Round,
                )
            }
        }
        17 -> { // nós (rede)
            val cantos = listOf(
                Offset(w * 0.15f, h * 0.15f), Offset(w * 0.85f, h * 0.15f),
                Offset(w * 0.15f, h * 0.85f), Offset(w * 0.85f, h * 0.85f),
            )
            cantos.forEach { c ->
                drawLine(cor, Offset(w * 0.5f, h * 0.5f), c, strokeWidth = esp)
                drawCircle(cor, radius = w * 0.1f, center = c, style = estilo)
            }
            drawCircle(cor, radius = w * 0.12f, center = Offset(w * 0.5f, h * 0.5f))
        }
        else -> { // caixa de ferramentas
            drawRoundRect(
                cor, Offset(w * 0.08f, h * 0.32f), Size(w * 0.84f, h * 0.58f),
                CornerRadius(w * 0.08f), style = estilo,
            )
            drawLine(cor, Offset(w * 0.08f, h * 0.55f), Offset(w * 0.92f, h * 0.55f), strokeWidth = esp)
            drawLine(cor, Offset(w * 0.5f, h * 0.55f), Offset(w * 0.5f, h * 0.9f), strokeWidth = esp)
            drawArc(cor, 180f, 180f, false, Offset(w * 0.35f, h * 0.14f), Size(w * 0.3f, h * 0.3f), style = estilo)
        }
    }
}
