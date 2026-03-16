package com.jetbrains

import java.awt.Point
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class DrawingModelTest {

    @Test
    fun `handlePoint should add point to coloredTiles`() {
        val model = DrawingModel()
        val p = Point(1, 1)
        model.handlePoint(p, 1000L)
        assertTrue(model.coloredTiles.contains(p))
    }

    @Test
    fun `handlePoint should record action when recording`() {
        val model = DrawingModel()
        model.startRecording(1000L)
        val p = Point(2, 2)
        model.handlePoint(p, 1500L)
        
        assertEquals(1, model.recordedActions.size)
        assertEquals(500L, model.recordedActions[0].first)
        assertEquals(p, model.recordedActions[0].second)
    }

    @Test
    fun `handlePoint should not record action when not recording`() {
        val model = DrawingModel()
        val p = Point(3, 3)
        model.handlePoint(p, 1500L)
        
        assertTrue(model.recordedActions.isEmpty())
    }

    @Test
    fun `updatePlayback should show recorded points at the right time`() {
        val model = DrawingModel()
        model.startRecording(1000L)
        model.handlePoint(Point(1, 1), 1100L) // offset 100
        model.handlePoint(Point(2, 2), 1200L) // offset 200
        model.stopRecording()
        
        model.startPlayback(2000L)
        
        model.updatePlayback(2050L) // elapsed 50
        assertTrue(model.coloredTiles.isEmpty())
        
        model.updatePlayback(2150L) // elapsed 150
        assertEquals(1, model.coloredTiles.size)
        assertTrue(model.coloredTiles.contains(Point(1, 1)))
        
        model.updatePlayback(2250L) // elapsed 250
        assertEquals(2, model.coloredTiles.size)
        assertTrue(model.coloredTiles.contains(Point(1, 1)))
        assertTrue(model.coloredTiles.contains(Point(2, 2)))
    }

    @Test
    fun `updatePlayback should loop after configured duration`() {
        val model = DrawingModel()
        model.recordingDuration = 2000L
        model.startRecording(0L)
        model.handlePoint(Point(1, 1), 100L)
        model.stopRecording()
        
        model.startPlayback(1000L)
        
        model.updatePlayback(1050L) // elapsed 50
        assertTrue(model.coloredTiles.isEmpty())
        
        model.updatePlayback(3100L) // elapsed 2100 -> modulo 2000 is 100
        assertEquals(1, model.coloredTiles.size)
        assertTrue(model.coloredTiles.contains(Point(1, 1)))
    }

    @Test
    fun `getElapsedRecordingTime should return correct value when recording`() {
        val model = DrawingModel()
        model.startRecording(1000L)
        assertEquals(500L, model.getElapsedRecordingTime(1500L))
        model.stopRecording()
        assertEquals(0L, model.getElapsedRecordingTime(1500L))
    }
}
