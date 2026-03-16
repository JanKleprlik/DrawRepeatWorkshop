package com.jetbrains

import java.awt.Color
import java.awt.Point
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class DrawingModelTest {

    @Test
    fun `handlePoint should add point to coloredTiles with color`() {
        val model = DrawingModel()
        val p = Point(1, 1)
        model.handlePoint(p, Color.RED, 1000L)
        assertEquals(Color.RED, model.coloredTiles[p])
    }

    @Test
    fun `handlePoint should record action with color when recording`() {
        val model = DrawingModel()
        model.startRecording(1000L)
        val p = Point(2, 2)
        model.handlePoint(p, Color.BLUE, 1500L)
        
        assertEquals(1, model.recordedActions.size)
        assertEquals(500L, model.recordedActions[0].timeOffset)
        assertEquals(p, model.recordedActions[0].point)
        assertEquals(Color.BLUE, model.recordedActions[0].color)
    }

    @Test
    fun `handlePoint should not record action when not recording`() {
        val model = DrawingModel()
        val p = Point(3, 3)
        model.handlePoint(p, Color.GREEN, 1500L)
        
        assertTrue(model.recordedActions.isEmpty())
    }

    @Test
    fun `updatePlayback should show recorded points at the right time with colors`() {
        val model = DrawingModel()
        model.startRecording(1000L)
        model.handlePoint(Point(1, 1), Color.RED, 1100L) // offset 100
        model.handlePoint(Point(2, 2), Color.BLUE, 1200L) // offset 200
        model.stopRecording()
        
        model.startPlayback(2000L)
        
        model.updatePlayback(2050L) // elapsed 50
        assertTrue(model.coloredTiles.isEmpty())
        
        model.updatePlayback(2150L) // elapsed 150
        assertEquals(1, model.coloredTiles.size)
        assertEquals(Color.RED, model.coloredTiles[Point(1, 1)])
        
        model.updatePlayback(2250L) // elapsed 250
        assertEquals(2, model.coloredTiles.size)
        assertEquals(Color.RED, model.coloredTiles[Point(1, 1)])
        assertEquals(Color.BLUE, model.coloredTiles[Point(2, 2)])
    }

    @Test
    fun `updatePlayback should loop after configured duration`() {
        val model = DrawingModel()
        model.recordingDuration = 2000L
        model.startRecording(0L)
        model.handlePoint(Point(1, 1), Color.BLACK, 100L)
        model.stopRecording()
        
        model.startPlayback(1000L)
        
        model.updatePlayback(1050L) // elapsed 50
        assertTrue(model.coloredTiles.isEmpty())
        
        model.updatePlayback(3100L) // elapsed 2100 -> modulo 2000 is 100
        assertEquals(1, model.coloredTiles.size)
        assertEquals(Color.BLACK, model.coloredTiles[Point(1, 1)])
    }

    @Test
    fun `getElapsedRecordingTime should return correct value when recording`() {
        val model = DrawingModel()
        model.startRecording(1000L)
        assertEquals(500L, model.getElapsedRecordingTime(1500L))
        model.stopRecording()
        assertEquals(0L, model.getElapsedRecordingTime(1500L))
    }

    // --- Emoji support tests ---
    @Test
    fun `handleEmoji should add point to emojiTiles and record when recording`() {
        val model = DrawingModel()
        model.startRecording(1000L)
        val p = Point(4, 4)
        val emoji = "smile"
        val changed = model.handleEmoji(p, emoji, 1600L)
        assertTrue(changed)
        assertEquals(emoji, model.emojiTiles[p]?.emojiId)
        assertEquals(1, model.recordedEmojiActions.size)
        assertEquals(600L, model.recordedEmojiActions[0].timeOffset)
        assertEquals(p, model.recordedEmojiActions[0].point)
        assertEquals(emoji, model.recordedEmojiActions[0].emojiId)
    }

    @Test
    fun `emoji playback should render emoji at the right time and override color on same tile`() {
        val model = DrawingModel()
        model.startRecording(0L)
        val p = Point(2, 1)
        model.handlePoint(p, Color.RED, 100L) // color at 100ms
        model.handleEmoji(p, "smile", 150L) // emoji at 150ms should override color on playback
        model.stopRecording()

        model.startPlayback(1000L)
        model.updatePlayback(1100L) // elapsed 100 -> only color
        assertEquals(Color.RED, model.coloredTiles[p])
        assertTrue(model.emojiTiles[p] == null)

        model.updatePlayback(1151L) // elapsed 151 -> emoji overrides color
        assertTrue(model.coloredTiles[p] == null)
        assertEquals("smile", model.emojiTiles[p]?.emojiId)
    }
}
