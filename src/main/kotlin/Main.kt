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

        val emojiManager = EmojiManager()
        val gamePanel = GamePanel(emojiManager)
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

        // Mode selection: Color vs Emoji
        val modePanel = JPanel()
        modePanel.add(JLabel("Mode:"))
        val colorModeBtn = JRadioButton("Color", true)
        val emojiModeBtn = JRadioButton("Emoji")
        val modeGroup = ButtonGroup()
        modeGroup.add(colorModeBtn)
        modeGroup.add(emojiModeBtn)
        colorModeBtn.addActionListener {
            gamePanel.setDrawMode(GamePanel.DrawMode.COLOR)
            gamePanel.requestFocusInWindow()
        }
        emojiModeBtn.addActionListener {
            gamePanel.setDrawMode(GamePanel.DrawMode.EMOJI)
            gamePanel.requestFocusInWindow()
        }
        gamePanel.onModeChange = { mode ->
            if (mode == GamePanel.DrawMode.COLOR) colorModeBtn.isSelected = true
            else emojiModeBtn.isSelected = true
        }
        modePanel.add(colorModeBtn)
        modePanel.add(emojiModeBtn)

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

        val emojiPanel = JPanel()
        emojiPanel.add(JLabel("Select Emoji:"))
        for (e in emojiManager.available()) {
            val icon = ImageIcon(emojiManager.getImage(e.id)?.getScaledInstance(24, 24, Image.SCALE_SMOOTH))
            val btn = JButton(icon)
            btn.toolTipText = e.displayName
            btn.addActionListener {
                gamePanel.setCurrentEmoji(e.id)
                gamePanel.requestFocusInWindow()
            }
            emojiPanel.add(btn)
        }

        controlPanel.add(durationPanel)
        controlPanel.add(modePanel)
        controlPanel.add(colorPanel)
        controlPanel.add(emojiPanel)
        frame.add(controlPanel, BorderLayout.NORTH)

        // Ensure gamePanel gets keyboard focus
        gamePanel.isFocusable = true
        gamePanel.requestFocusInWindow()

        frame.isVisible = true
    }
}

class GamePanel(private val emojiManager: EmojiManager) : JPanel() {
    enum class DrawMode { COLOR, EMOJI }
    var onModeChange: ((DrawMode) -> Unit)? = null

    private val tileSize = 20
    private val rows get() = height / tileSize
    private val cols get() = width / tileSize
    private val model = DrawingModel()

    private var mode: DrawMode = DrawMode.COLOR
    private var currentColor = Color.BLACK
    private var currentEmojiId: String = "smile"

    fun setCurrentColor(color: Color) {
        currentColor = color
    }

    fun setCurrentEmoji(emojiId: String) {
        currentEmojiId = emojiId
    }

    fun setDrawMode(m: DrawMode) {
        mode = m
        onModeChange?.invoke(m)
        repaint()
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
                    KeyEvent.VK_1 -> { setDrawMode(DrawMode.COLOR); setCurrentColor(Color.BLACK) }
                    KeyEvent.VK_2 -> { setDrawMode(DrawMode.COLOR); setCurrentColor(Color.RED) }
                    KeyEvent.VK_3 -> { setDrawMode(DrawMode.COLOR); setCurrentColor(Color.GREEN) }
                    KeyEvent.VK_4 -> { setDrawMode(DrawMode.COLOR); setCurrentColor(Color.BLUE) }
                    KeyEvent.VK_5 -> { setDrawMode(DrawMode.EMOJI); setCurrentEmoji("smile") }
                    KeyEvent.VK_6 -> { setDrawMode(DrawMode.EMOJI); setCurrentEmoji("heart") }
                    KeyEvent.VK_7 -> { setDrawMode(DrawMode.EMOJI); setCurrentEmoji("star") }
                    KeyEvent.VK_8 -> { setDrawMode(DrawMode.EMOJI); setCurrentEmoji("thumb") }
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
            val changed = if (mode == DrawMode.COLOR) {
                model.handlePoint(point, currentColor, System.currentTimeMillis())
            } else {
                model.handleEmoji(point, currentEmojiId, System.currentTimeMillis())
            }
            if (changed) repaint()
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

        // Draw colored tiles
        for ((point, color) in model.coloredTiles) {
            g.color = color
            g.fillRect(point.x * tileSize, point.y * tileSize, tileSize, tileSize)
        }
        // Draw emoji tiles on top
        if (g is Graphics2D) {
            for ((point, emojiTile) in model.emojiTiles) {
                val img = emojiManager.getImage(emojiTile.emojiId)
                if (img != null) {
                    g.drawImage(img, point.x * tileSize, point.y * tileSize, tileSize, tileSize, this)
                }
            }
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