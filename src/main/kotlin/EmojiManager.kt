package com.jetbrains

import java.awt.*
import java.awt.geom.Arc2D
import java.awt.geom.Path2D
import java.awt.image.BufferedImage
import java.io.File
import javax.imageio.ImageIO

class EmojiManager {
    data class Emoji(val id: String, val displayName: String)

    private val baseDir: File = File(System.getProperty("user.dir"), "generated-emojis")
    private val emojis = listOf(
        Emoji("smile", "Smile"),
        Emoji("heart", "Heart"),
        Emoji("star", "Star"),
        Emoji("thumb", "Thumbs Up")
    )

    private val images: MutableMap<String, BufferedImage> = mutableMapOf()

    init {
        if (!baseDir.exists()) baseDir.mkdirs()
        ensureImages()
    }

    fun available(): List<Emoji> = emojis

    fun getImage(id: String): BufferedImage? = images[id]

    private fun ensureImages() {
        for (e in emojis) {
            val file = File(baseDir, "${e.id}.png")
            val img = if (file.exists()) {
                ImageIO.read(file)
            } else {
                val generated = generateEmoji(e.id)
                ImageIO.write(generated, "png", file)
                generated
            }
            images[e.id] = img
        }
    }

    private fun generateEmoji(id: String, size: Int = 64): BufferedImage {
        val img = BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB)
        val g = img.createGraphics()
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON)
        g.color = Color(0, 0, 0, 0)
        g.fillRect(0, 0, size, size)

        when (id) {
            "smile" -> drawSmile(g, size)
            "heart" -> drawHeart(g, size)
            "star" -> drawStar(g, size)
            "thumb" -> drawThumb(g, size)
            else -> drawSmile(g, size)
        }
        g.dispose()
        return img
    }

    private fun drawSmile(g: Graphics2D, size: Int) {
        // Face
        g.color = Color(0xFFCC00)
        g.fillOval(2, 2, size - 4, size - 4)
        // Eyes
        g.color = Color.BLACK
        val eyeW = size / 8
        val eyeH = size / 6
        g.fillOval(size / 3 - eyeW / 2, size / 3 - eyeH / 2, eyeW, eyeH)
        g.fillOval(2 * size / 3 - eyeW / 2, size / 3 - eyeH / 2, eyeW, eyeH)
        // Smile arc
        g.stroke = BasicStroke((size / 16f))
        val arc = Arc2D.Double(size * 0.2, size * 0.25, size * 0.6, size * 0.6, 200.0, 140.0, Arc2D.OPEN)
        g.draw(arc)
    }

    private fun drawHeart(g: Graphics2D, size: Int) {
        g.color = Color(0xE63946)
        val path = Path2D.Double()
        val w = size.toDouble()
        val h = size.toDouble()
        path.moveTo(w / 2, h * 0.8)
        path.curveTo(w * 0.1, h * 0.6, w * 0.0, h * 0.2, w * 0.25, h * 0.2)
        path.curveTo(w * 0.4, h * 0.2, w * 0.5, h * 0.35, w / 2, h * 0.45)
        path.curveTo(w * 0.5, h * 0.35, w * 0.6, h * 0.2, w * 0.75, h * 0.2)
        path.curveTo(w * 1.0, h * 0.2, w * 0.9, h * 0.6, w / 2, h * 0.8)
        g.fill(path)
    }

    private fun drawStar(g: Graphics2D, size: Int) {
        g.color = Color(0xFFD166)
        val cx = size / 2.0
        val cy = size / 2.0
        val outer = size * 0.48
        val inner = size * 0.2
        val path = Path2D.Double()
        for (i in 0..9) {
            val angle = Math.PI / 2 + i * Math.PI / 5
            val r = if (i % 2 == 0) outer else inner
            val x = cx + r * Math.cos(angle)
            val y = cy - r * Math.sin(angle)
            if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }
        path.closePath()
        g.fill(path)
        g.color = Color(0xCCAA33)
        g.stroke = BasicStroke(size / 32f)
        g.draw(path)
    }

    private fun drawThumb(g: Graphics2D, size: Int) {
        g.color = Color(0xF1C27D)
        val w = size
        val h = size
        // Palm
        g.fillRoundRect((w * 0.25).toInt(), (h * 0.35).toInt(), (w * 0.5).toInt(), (h * 0.4).toInt(), size / 6, size / 6)
        // Thumb
        g.fillRoundRect((w * 0.6).toInt(), (h * 0.18).toInt(), (w * 0.2).toInt(), (h * 0.3).toInt(), size / 6, size / 6)
        // Fingers (simple stacked)
        g.fillRoundRect((w * 0.25).toInt(), (h * 0.2).toInt(), (w * 0.32).toInt(), (h * 0.1).toInt(), size / 8, size / 8)
        g.fillRoundRect((w * 0.25).toInt(), (h * 0.55).toInt(), (w * 0.5).toInt(), (h * 0.1).toInt(), size / 8, size / 8)
        g.color = Color(0xB5855A)
        g.stroke = BasicStroke(size / 64f)
        g.drawRect((w * 0.25).toInt(), (h * 0.35).toInt(), (w * 0.5).toInt(), (h * 0.4).toInt())
    }
}
