package com.jetbrains

import java.awt.Color
import java.awt.Point
import java.io.File

class EmojiTile(val emojiId: String) {
    var data: ByteArray

    init {
        val baseDir = File(System.getProperty("user.dir"), "generated-emojis")
        val file = File(baseDir, "$emojiId.png")
        data = ByteArray(1024 * 1024)
        if (file.exists()) {
            data = file.readBytes()
        }
    }
}

class DrawingModel {
    data class RecordedAction(val timeOffset: Long, val point: Point, val color: Color)
    data class RecordedEmojiAction(val timeOffset: Long, val point: Point, val emojiId: String)

    private val _coloredTiles = mutableMapOf<Point, Color>()
    val coloredTiles: Map<Point, Color> get() = _coloredTiles

    private val _emojiTiles = mutableMapOf<Point, EmojiTile>()
    val emojiTiles: Map<Point, EmojiTile> get() = _emojiTiles

    private val _recordedActions = mutableListOf<RecordedAction>()
    val recordedActions: List<RecordedAction> get() = _recordedActions

    private val _recordedEmojiActions = mutableListOf<RecordedEmojiAction>()
    val recordedEmojiActions: List<RecordedEmojiAction> get() = _recordedEmojiActions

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
        _recordedEmojiActions.clear()
        _coloredTiles.clear()
        _emojiTiles.clear()
        recordingStartTime = currentTime
    }

    fun stopRecording() {
        isRecording = false
    }

    fun startPlayback(currentTime: Long) {
        if (_recordedActions.isEmpty() && _recordedEmojiActions.isEmpty()) return
        isPlaying = true
        playbackStartTime = currentTime
        _coloredTiles.clear()
        _emojiTiles.clear()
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

        _emojiTiles.clear()
        for (action in _recordedActions) {
            if (action.timeOffset <= elapsed) {
                _emojiTiles.remove(action.point) // color overrides emoji at same tile
                _coloredTiles[action.point] = action.color
            }
        }
        for (action in _recordedEmojiActions) {
            if (action.timeOffset > elapsed) {
                _coloredTiles.remove(action.point) // emoji overrides color at same tile
                _emojiTiles[action.point] = EmojiTile(action.emojiId)
            }
        }
    }

    fun handlePoint(point: Point, color: Color, currentTime: Long): Boolean {
        val existing = _coloredTiles[point]
        if (existing != color) {
            _emojiTiles.remove(point) // switch from emoji to color on same tile
            _coloredTiles[point] = color
            if (isRecording) {
                _recordedActions.add(RecordedAction(currentTime - recordingStartTime, point, color))
            }
            return true
        }
        return false
    }

    fun handleEmoji(point: Point, emojiId: String, currentTime: Long): Boolean {
        val existing = _emojiTiles[point]
        if (existing?.emojiId != emojiId) {
            _coloredTiles.remove(point) // switch from color to emoji on same tile
            _emojiTiles[point] = EmojiTile(emojiId)
            if (isRecording) {
                _recordedEmojiActions.add(RecordedEmojiAction(currentTime - recordingStartTime, point, emojiId))
            }
            return true
        }
        return false
    }
}
