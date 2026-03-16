package com.jetbrains

import javax.swing.*
import java.awt.*
import java.awt.event.*

fun main() {
    SwingUtilities.invokeLater {
        val frame = JFrame("Draw Repeat Demo")
        frame.defaultCloseOperation = JFrame.EXIT_ON_CLOSE
        frame.setSize(800, 600)
        frame.setLocationRelativeTo(null)

        val gamePanel = GamePanel()
        frame.add(gamePanel)

        frame.isFocusable = true
        frame.isVisible = true
    }
}

class GamePanel : JPanel() {
    private val tileSize = 20
    private val rows = 20
    private val cols = 30
    private val coloredTiles = mutableSetOf<Point>()
    private val recordedActions = mutableListOf<Pair<Long, Point>>()
    private var isRecording = false
    private var recordingStartTime = 0L

    init {
        background = Color.WHITE
        isFocusable = true

        addMouseListener(object : MouseAdapter() {
            override fun mousePressed(e: MouseEvent) {
                handleMouse(e)
            }
        })
        addMouseMotionListener(object : MouseAdapter() {
            override fun mouseDragged(e: MouseEvent) {
                handleMouse(e)
            }
        })

        addKeyListener(object : KeyAdapter() {
            override fun keyPressed(e: KeyEvent) {
                if (e.keyCode == KeyEvent.VK_SPACE) {
                    startRecording()
                }
            }
        })
    }

    private fun startRecording() {
        if (isRecording) return
        isRecording = true
        recordedActions.clear()
        coloredTiles.clear()
        recordingStartTime = System.currentTimeMillis()
        repaint()

        Timer(5000) {
            stopRecording()
        }.apply {
            isRepeats = false
            start()
        }
    }

    private fun stopRecording() {
        isRecording = false
        repaint()
    }

    private fun handleMouse(e: MouseEvent) {
        val col = e.x / tileSize
        val row = e.y / tileSize
        if (col in 0 until cols && row in 0 until rows) {
            val point = Point(col, row)
            if (coloredTiles.add(point)) {
                if (isRecording) {
                    recordedActions.add((System.currentTimeMillis() - recordingStartTime) to point)
                }
                repaint()
            }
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

        if (isRecording) {
            g.color = Color.RED
            g.drawString("RECORDING...", 10, rows * tileSize + 20)
        } else {
            g.color = Color.BLUE
            g.drawString("Press SPACE to record (5 seconds)", 10, rows * tileSize + 20)
        }
    }
}