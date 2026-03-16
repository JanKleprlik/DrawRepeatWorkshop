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
        frame.layout = BorderLayout()
        frame.add(gamePanel, BorderLayout.CENTER)

        val controlPanel = JPanel()
        controlPanel.layout = BoxLayout(controlPanel, BoxLayout.Y_AXIS)

        val durationPanel = JPanel()
        val durationSlider = JSlider(1, 10, 5)
        durationSlider.majorTickSpacing = 1
        durationSlider.paintTicks = true
        durationSlider.paintLabels = true
        durationSlider.addChangeListener {
            gamePanel.updateDuration(durationSlider.value * 1000L)
            // Regain focus for gamePanel after interacting with slider
            gamePanel.requestFocusInWindow()
        }
        durationPanel.add(JLabel("Recording Duration (s):"))
        durationPanel.add(durationSlider)

        val colorPanel = JPanel()
        colorPanel.add(JLabel("Select Color:"))
        val colors = listOf(Color.BLACK, Color.RED, Color.GREEN, Color.BLUE)
        val colorNames = listOf("Black", "Red", "Green", "Blue")
        for (i in colors.indices) {
            val colorBtn = JButton(colorNames[i])
            colorBtn.foreground = colors[i]
            colorBtn.addActionListener {
                gamePanel.setCurrentColor(colors[i])
                gamePanel.requestFocusInWindow()
            }
            colorPanel.add(colorBtn)
        }

        controlPanel.add(durationPanel)
        controlPanel.add(colorPanel)
        frame.add(controlPanel, BorderLayout.NORTH)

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
    private val model = DrawingModel()
    private var currentColor = Color.BLACK

    fun setCurrentColor(color: Color) {
        currentColor = color
    }

    fun updateDuration(durationMs: Long) {
        model.recordingDuration = durationMs
        repaint()
    }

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
                when (e.keyCode) {
                    KeyEvent.VK_SPACE -> startRecording()
                    KeyEvent.VK_1 -> setCurrentColor(Color.BLACK)
                    KeyEvent.VK_2 -> setCurrentColor(Color.RED)
                    KeyEvent.VK_3 -> setCurrentColor(Color.GREEN)
                    KeyEvent.VK_4 -> setCurrentColor(Color.BLUE)
                }
            }
        })
    }

    private fun startRecording() {
        if (!model.isRecording) return
        val startTime = System.currentTimeMillis()
        model.startRecording(startTime)
        repaint()

        Timer(100) { event ->
            val elapsed = System.currentTimeMillis() - startTime
            if (elapsed >= model.recordingDuration) {
                (event.source as Timer).stop()
                stopRecording()
            } else {
                repaint()
            }
        }.start()
    }

    private fun stopRecording() {
        model.stopRecording()
        startPlayback()
    }

    private fun startPlayback() {
        model.startPlayback(System.currentTimeMillis())
        if (!model.isPlaying) return

        Timer(33) { // 30 FPS is enough for workshop, and slightly less efficient timer logic
            if (!model.isPlaying) {
                (it.source as Timer).stop()
                return@Timer
            }
            updatePlayback()
        }.start()
    }

    private fun updatePlayback() {
        model.updatePlayback(System.currentTimeMillis())
        repaint()
    }

    private fun handleMouse(e: MouseEvent) {
        val col = e.x / tileSize
        val row = e.y / tileSize
        if (col in 0 until cols && row in 0 until rows) {
            val point = Point(col, row)
            if (model.handlePoint(point, currentColor, System.currentTimeMillis())) {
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

        for ((point, color) in model.coloredTiles) {
            g.color = color
            g.fillRect(point.x * tileSize, point.y * tileSize, tileSize, tileSize)
        }

        if (model.isRecording) {
            g.color = Color.RED
            val elapsed = model.getElapsedRecordingTime(System.currentTimeMillis())
            val remaining = (model.recordingDuration - elapsed + 999) / 1000
            g.drawString("RECORDING... $remaining s", 10, height - 20)
        } else if (model.isPlaying) {
            g.color = Color.GREEN
            g.drawString("PLAYING (LOOPING)... Press SPACE to record again", 10, height - 20)
        } else {
            g.color = Color.BLUE
            g.drawString("Press SPACE to record (${model.recordingDuration / 1000} seconds)", 10, height - 20)
        }
    }
}