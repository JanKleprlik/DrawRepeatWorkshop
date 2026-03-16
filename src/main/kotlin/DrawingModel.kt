package com.jetbrains

import java.awt.Point

class DrawingModel {
    private val _coloredTiles = mutableSetOf<Point>()
    val coloredTiles: Set<Point> get() = _coloredTiles

    private val _recordedActions = mutableListOf<Pair<Long, Point>>()
    val recordedActions: List<Pair<Long, Point>> get() = _recordedActions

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
            if (action.first <= elapsed) {
                _coloredTiles.add(action.second)
            }
        }
    }

    fun handlePoint(point: Point, currentTime: Long): Boolean {
        if (_coloredTiles.add(point)) {
            if (isRecording) {
                _recordedActions.add((currentTime - recordingStartTime) to point)
            }
            return true
        }
        return false
    }
}
