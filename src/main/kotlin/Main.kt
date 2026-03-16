package com.jetbrains

import javax.swing.*
import java.awt.*

fun main() {
    SwingUtilities.invokeLater {
        val frame = JFrame("Draw Repeat Demo")
        frame.defaultCloseOperation = JFrame.EXIT_ON_CLOSE
        frame.setSize(800, 600)
        frame.setLocationRelativeTo(null)

        val gamePanel = GamePanel()
        frame.add(gamePanel)

        frame.isVisible = true
    }
}

class GamePanel : JPanel() {
    private val tileSize = 20
    private val rows = 20
    private val cols = 30
    private val coloredTiles = mutableSetOf<Point>()

    init {
        background = Color.WHITE
        addMouseListener(object : java.awt.event.MouseAdapter() {
            override fun mousePressed(e: java.awt.event.MouseEvent) {
                handleMouse(e)
            }
        })
        addMouseMotionListener(object : java.awt.event.MouseAdapter() {
            override fun mouseDragged(e: java.awt.event.MouseEvent) {
                handleMouse(e)
            }
        })
    }

    private fun handleMouse(e: java.awt.event.MouseEvent) {
        val col = e.x / tileSize
        val row = e.y / tileSize
        if (col in 0 until cols && row in 0 until rows) {
            coloredTiles.add(Point(col, row))
            repaint()
        }
    }

    override fun paintComponent(g: Graphics) {
        super.paintComponent(g)
        g.color = Color.LIGHT_GRAY
        //draw horizontal and vertical lines
        for (i in 0..rows) {
            g.drawLine(i * tileSize, 0, i * tileSize, rows * tileSize)
        }
        for (i in 0..cols) {
            g.drawLine(0, i * tileSize, cols * tileSize, i * tileSize)
        }

        g.color = Color.BLACK
        for (tile in coloredTiles) {
            g.fillRect(tile.x * tileSize, tile.y * tileSize, tileSize, tileSize)
        }
    }
}