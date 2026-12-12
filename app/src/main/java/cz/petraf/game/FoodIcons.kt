package cz.petraf.game

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke

/** Vykreslí vlastní obrázek jídla se středem [c] a poloměrem [r]. */
fun DrawScope.drawCustomFood(icon: CustomIcon, c: Offset, r: Float) {
    when (icon) {
        CustomIcon.RIZEK -> drawRizek(c, r)
        CustomIcon.BUCEK -> drawBucek(c, r)
        CustomIcon.KLOBASA -> drawKlobasa(c, r)
        CustomIcon.KNEDLIKY -> drawKnedliky(c, r)
        CustomIcon.DORT -> drawDort(c, r)
        CustomIcon.CIBULE -> drawCibule(c, r)
        CustomIcon.HRASEK -> drawHrasek(c, r)
    }
}

/** Řízek: zlatavý obalovaný plátek s plátkem citronu. */
private fun DrawScope.drawRizek(c: Offset, r: Float) {
    val body = Path().apply {
        moveTo(c.x - r * 0.85f, c.y - r * 0.05f)
        cubicTo(c.x - r * 0.8f, c.y - r * 0.6f, c.x + r * 0.3f, c.y - r * 0.75f, c.x + r * 0.8f, c.y - r * 0.35f)
        cubicTo(c.x + r * 1.0f, c.y - r * 0.1f, c.x + r * 0.85f, c.y + r * 0.55f, c.x + r * 0.3f, c.y + r * 0.6f)
        cubicTo(c.x - r * 0.2f, c.y + r * 0.7f, c.x - r * 0.9f, c.y + r * 0.5f, c.x - r * 0.85f, c.y - r * 0.05f)
        close()
    }
    drawPath(body, Color(0xFFD4892A))
    drawPath(body, Color(0xFF9C5A12), style = Stroke(width = r * 0.08f))
    val crumb = Color(0xFFF2B65A)
    listOf(
        -0.45f to -0.2f, -0.1f to 0.2f, 0.3f to -0.05f,
        0.45f to 0.3f, -0.5f to 0.3f, 0.05f to -0.4f, -0.2f to -0.05f
    ).forEach { (dx, dy) ->
        drawCircle(crumb, radius = r * 0.07f, center = Offset(c.x + dx * r, c.y + dy * r))
    }
    val lemon = Offset(c.x + r * 0.45f, c.y - r * 0.45f)
    drawCircle(Color(0xFFFFF59D), radius = r * 0.3f, center = lemon)
    drawCircle(Color(0xFFFDD835), radius = r * 0.3f, center = lemon, style = Stroke(width = r * 0.07f))
    drawLine(Color(0xFFFBC02D), Offset(lemon.x - r * 0.2f, lemon.y), Offset(lemon.x + r * 0.2f, lemon.y), r * 0.04f)
    drawLine(Color(0xFFFBC02D), Offset(lemon.x, lemon.y - r * 0.2f), Offset(lemon.x, lemon.y + r * 0.2f), r * 0.04f)
}

/** Bůček: vrstvy masa a tuku s opečenou kůrčičkou. */
private fun DrawScope.drawBucek(c: Offset, r: Float) {
    val left = c.x - r * 0.8f
    val top = c.y - r * 0.55f
    val w = r * 1.6f
    val h = r * 1.1f
    drawRoundRect(Color(0xFF8D4E1F), Offset(left, top), Size(w, h), CornerRadius(r * 0.2f))
    val layers = listOf(Color(0xFFFFF3E0), Color(0xFFE57373), Color(0xFFFFF3E0), Color(0xFFEF9A9A))
    val layerH = (h - r * 0.25f) / layers.size
    layers.forEachIndexed { i, col ->
        drawRect(col, Offset(left + r * 0.08f, top + r * 0.22f + i * layerH), Size(w - r * 0.16f, layerH))
    }
    drawRoundRect(
        Color(0xFF5D3210), Offset(left, top), Size(w, h), CornerRadius(r * 0.2f),
        style = Stroke(width = r * 0.06f)
    )
}

/** Vinná klobása: prohnutá klobása s lesklým odleskem. */
private fun DrawScope.drawKlobasa(c: Offset, r: Float) {
    val topLeft = Offset(c.x - r * 0.75f, c.y - r * 0.3f)
    val size = Size(r * 1.5f, r * 1.3f)
    drawArc(
        color = Color(0xFF6D3B2A), startAngle = 198f, sweepAngle = 144f, useCenter = false,
        topLeft = topLeft, size = size, style = Stroke(width = r * 0.58f, cap = StrokeCap.Round)
    )
    drawArc(
        color = Color(0xFFB0715A), startAngle = 200f, sweepAngle = 140f, useCenter = false,
        topLeft = topLeft, size = size, style = Stroke(width = r * 0.46f, cap = StrokeCap.Round)
    )
    drawArc(
        color = Color.White.copy(alpha = 0.45f), startAngle = 225f, sweepAngle = 80f, useCenter = false,
        topLeft = Offset(topLeft.x + r * 0.05f, topLeft.y - r * 0.1f),
        size = Size(size.width - r * 0.1f, size.height),
        style = Stroke(width = r * 0.1f, cap = StrokeCap.Round)
    )
}

/** Knedlíky: tři nakrájené plátky houskového knedlíku. */
private fun DrawScope.drawKnedliky(c: Offset, r: Float) {
    val cream = Color(0xFFF7EED8)
    val edge = Color(0xFFCDBB94)
    val hole = Color(0xFFE2D3AE)
    listOf(-0.5f to 0.1f, 0.5f to 0.1f, 0f to -0.1f).forEach { (dx, dy) ->
        val center = Offset(c.x + dx * r, c.y + dy * r)
        val tl = Offset(center.x - r * 0.38f, center.y - r * 0.55f)
        val sz = Size(r * 0.76f, r * 1.1f)
        drawOval(cream, tl, sz)
        drawOval(edge, tl, sz, style = Stroke(width = r * 0.06f))
        drawCircle(hole, radius = r * 0.06f, center = Offset(center.x - r * 0.1f, center.y - r * 0.2f))
        drawCircle(hole, radius = r * 0.05f, center = Offset(center.x + r * 0.12f, center.y + r * 0.15f))
        drawCircle(hole, radius = r * 0.04f, center = Offset(center.x - r * 0.05f, center.y + r * 0.3f))
    }
}

/** Čokoládový dort: kousek s krémovou vrstvou, polevou a třešní. */
private fun DrawScope.drawDort(c: Offset, r: Float) {
    val left = c.x - r * 0.75f
    val top = c.y - r * 0.3f
    val w = r * 1.5f
    val h = r * 0.9f
    drawRect(Color(0xFF5D3A1A), Offset(left, top), Size(w, h))
    drawRect(Color(0xFFD7B899), Offset(left, top + h * 0.45f), Size(w, h * 0.12f))
    drawRect(Color(0xFF2E1A0A), Offset(left, top), Size(w, h), style = Stroke(width = r * 0.05f))
    val icing = Color(0xFF3E2210)
    drawRoundRect(icing, Offset(left - r * 0.05f, top - r * 0.18f), Size(w + r * 0.1f, r * 0.28f), CornerRadius(r * 0.12f))
    listOf(-0.5f, -0.1f, 0.35f).forEach { dx ->
        drawOval(icing, Offset(c.x + dx * r, top), Size(r * 0.16f, r * 0.26f))
    }
    val cherry = Offset(c.x, top - r * 0.36f)
    drawLine(Color(0xFF33691E), cherry, Offset(cherry.x + r * 0.15f, cherry.y - r * 0.3f), r * 0.05f)
    drawCircle(Color(0xFFD32F2F), radius = r * 0.18f, center = cherry)
    drawCircle(Color.White.copy(alpha = 0.6f), radius = r * 0.05f, center = Offset(cherry.x - r * 0.06f, cherry.y - r * 0.06f))
}

/** Cibule: zlatohnědá cibulka se špičkou a kořínky. */
private fun DrawScope.drawCibule(c: Offset, r: Float) {
    val body = Path().apply {
        moveTo(c.x, c.y - r * 0.9f)
        cubicTo(c.x + r * 0.15f, c.y - r * 0.55f, c.x + r * 0.8f, c.y - r * 0.35f, c.x + r * 0.75f, c.y + r * 0.2f)
        cubicTo(c.x + r * 0.7f, c.y + r * 0.65f, c.x + r * 0.3f, c.y + r * 0.75f, c.x, c.y + r * 0.75f)
        cubicTo(c.x - r * 0.3f, c.y + r * 0.75f, c.x - r * 0.7f, c.y + r * 0.65f, c.x - r * 0.75f, c.y + r * 0.2f)
        cubicTo(c.x - r * 0.8f, c.y - r * 0.35f, c.x - r * 0.15f, c.y - r * 0.55f, c.x, c.y - r * 0.9f)
        close()
    }
    drawPath(body, Color(0xFFD9A05B))
    val lineColor = Color(0xFFB07A3A)
    val left = Path().apply {
        moveTo(c.x, c.y - r * 0.8f)
        cubicTo(c.x - r * 0.45f, c.y - r * 0.3f, c.x - r * 0.45f, c.y + r * 0.4f, c.x - r * 0.1f, c.y + r * 0.72f)
    }
    val right = Path().apply {
        moveTo(c.x, c.y - r * 0.8f)
        cubicTo(c.x + r * 0.45f, c.y - r * 0.3f, c.x + r * 0.45f, c.y + r * 0.4f, c.x + r * 0.1f, c.y + r * 0.72f)
    }
    drawPath(left, lineColor, style = Stroke(width = r * 0.05f))
    drawPath(right, lineColor, style = Stroke(width = r * 0.05f))
    drawPath(body, Color(0xFF9C6A2E), style = Stroke(width = r * 0.06f))
    val root = Color(0xFF8D6E63)
    val base = Offset(c.x, c.y + r * 0.75f)
    drawLine(root, base, Offset(c.x - r * 0.18f, c.y + r * 0.95f), r * 0.04f)
    drawLine(root, base, Offset(c.x, c.y + r * 0.98f), r * 0.04f)
    drawLine(root, base, Offset(c.x + r * 0.18f, c.y + r * 0.95f), r * 0.04f)
}

/** Hrášek: zelený lusk se čtyřmi kuličkami. */
private fun DrawScope.drawHrasek(c: Offset, r: Float) {
    val pod = Path().apply {
        moveTo(c.x - r * 0.9f, c.y + r * 0.15f)
        cubicTo(c.x - r * 0.5f, c.y - r * 0.55f, c.x + r * 0.5f, c.y - r * 0.55f, c.x + r * 0.9f, c.y - r * 0.1f)
        cubicTo(c.x + r * 0.5f, c.y + r * 0.35f, c.x - r * 0.5f, c.y + r * 0.55f, c.x - r * 0.9f, c.y + r * 0.15f)
        close()
    }
    drawPath(pod, Color(0xFF558B2F))
    drawPath(pod, Color(0xFF33691E), style = Stroke(width = r * 0.06f))
    listOf(-0.45f, -0.15f, 0.15f, 0.45f).forEach { dx ->
        val p = Offset(c.x + dx * r, c.y - r * 0.03f)
        drawCircle(Color(0xFFAED581), radius = r * 0.16f, center = p)
        drawCircle(Color(0xFF689F38), radius = r * 0.16f, center = p, style = Stroke(width = r * 0.04f))
        drawCircle(Color.White.copy(alpha = 0.5f), radius = r * 0.04f, center = Offset(p.x - r * 0.05f, p.y - r * 0.05f))
    }
    drawLine(
        Color(0xFF33691E), Offset(c.x + r * 0.88f, c.y - r * 0.1f), Offset(c.x + r * 1.0f, c.y - r * 0.32f),
        r * 0.06f, cap = StrokeCap.Round
    )
}
