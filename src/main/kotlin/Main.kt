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
    init {
        background = Color.WHITE
    }

    override fun paintComponent(g: Graphics) {
        super.paintComponent(g)
        g.drawString("Game Initialized", 50, 50)
    }
}