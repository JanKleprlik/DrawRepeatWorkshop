package com.jetbrains

import java.awt.Color
import java.awt.Point

class DrawingModel {
    data class RecordedAction(val timeOffset: Long, val point: Point, val color: Color)

    private val _coloredTiles = mutableMapOf<Point, Color>()
    val coloredTiles: Map<Point, Color> get() = _coloredTiles

    private val _recordedActions = mutableListOf<RecordedAction>()
    val recordedActions: List<RecordedAction> get() = _recordedActions

    var isRecording = false
        private set
    var isPlaying = false
        private set

    var recordingDuration = 5000L

    private var recordingStartTime = 0L
    private var playbackStartTime = 0L

    fun startRecording(currentTime: Long) {
        isRecording = true
        isPlaying = false
        _recordedActions.clear()
        _coloredTiles.clear()
        recordingStartTime = currentTime
    }

    fun stopRecording() {
        isRecording = false
    }

    fun startPlayback(currentTime: Long) {
        if (_recordedActions.isEmpty()) return
        isPlaying = true
        playbackStartTime = currentTime
        _coloredTiles.clear()
    }

    fun stopPlayback() {
        isPlaying = false
    }

    fun getElapsedRecordingTime(currentTime: Long): Long {
        if (!isRecording) return 0L
        return currentTime - recordingStartTime
    }

    fun updatePlayback(currentTime: Long) {
        if (!isPlaying) return
        val elapsed = (currentTime - playbackStartTime) % recordingDuration

        _coloredTiles.clear()
        for (action in _recordedActions) {
            if (action.timeOffset <= elapsed) {
                _coloredTiles[action.point] = action.color
            }
        }
    }

    fun handlePoint(point: Point, color: Color, currentTime: Long): Boolean {
        if (_coloredTiles[point] != color) {
            _coloredTiles[point] = color
            if (isRecording) {
                _recordedActions.add(RecordedAction(currentTime - recordingStartTime, point, color))
            }
            return true
        }
        return false
    }
}
