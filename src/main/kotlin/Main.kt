package com.jetbrains

import javax.swing.*
import java.awt.*
import java.awt.event.*

fun main() {
    SwingUtilities.invokeLater {
        val frame = JFrame("Draw Repeat Workshop")
        frame.defaultCloseOperation = JFrame.EXIT_ON_CLOSE
        frame.setSize(800, 600)
        frame.setLocationRelativeTo(null)

        val gamePanel = GamePanel()
        frame.add(gamePanel)

        // Ensure gamePanel gets keyboard focus
        gamePanel.isFocusable = true
        gamePanel.requestFocusInWindow()

        frame.isVisible = true
    }
}

class GamePanel : JPanel() {
    private val tileSize = 20
    private val rows get() = height / tileSize
    private val cols get() = width / tileSize
    private val coloredTiles = mutableSetOf<Point>()
    private val recordedActions = mutableListOf<Pair<Long, Point>>()
    private var isRecording = false
    private var isPlaying = false
    private var recordingStartTime = 0L
    private var playbackStartTime = 0L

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
        isPlaying = false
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
        startPlayback()
    }

    private fun startPlayback() {
        if (recordedActions.isEmpty()) return
        isPlaying = true
        playbackStartTime = System.currentTimeMillis()
        coloredTiles.clear()

        Timer(33) { // 30 FPS is enough for workshop, and slightly less efficient timer logic
            if (!isPlaying) {
                (it.source as Timer).stop()
                return@Timer
            }
            updatePlayback()
        }.start()
    }

    private fun updatePlayback() {
        val now = System.currentTimeMillis()
        val elapsed = (now - playbackStartTime) % 5000

        // This is a bit inefficient (O(N) every frame), good for workshop refactoring!
        coloredTiles.clear()
        for (action in recordedActions) {
            if (action.first <= elapsed) {
                coloredTiles.add(action.second)
            }
        }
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
            g.drawString("RECORDING...", 10, height - 20)
        } else if (isPlaying) {
            g.color = Color.GREEN
            g.drawString("PLAYING (LOOPING)... Press SPACE to record again", 10, height - 20)
        } else {
            g.color = Color.BLUE
            g.drawString("Press SPACE to record (5 seconds)", 10, height - 20)
        }
    }
}