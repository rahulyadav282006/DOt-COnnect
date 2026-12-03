package com.puzzle.dotcipher

import android.content.Context
import android.graphics.*
import android.util.AttributeSet
import android.view.MotionEvent
import android.view.View
import kotlin.math.hypot

class GameView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null, defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    interface GameListener {
        fun onProgressUpdate(connectedCount: Int, total: Int)
        fun onCollisionStrike(obstacleChar: String)
        fun onLevelCompleted()
    }

    var listener: GameListener? = null

    private var targetSequence = "STAR4"
    private var currentDifficulty = "easy"
    private var nodes: List<CipherNode> = emptyList()
    private val connectedIds = mutableListOf<String>()

    // Paints: Style B Notebook Sketch
    private val bgPaint = Paint().apply { color = Color.parseColor("#FFFFFF") }
    private val gridPaint = Paint().apply {
        color = Color.parseColor("#E2E8F0")
        strokeWidth = 1.5f
    }
    private val marginRedPaint = Paint().apply {
        color = Color.parseColor("#FCA5A5")
        strokeWidth = 2.5f
    }
    private val dotPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#0F172A") }
    private val dotConnectedPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#2563EB") }
    private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#0F172A")
        textSize = 42f
        typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
    }
    private val textConnectedPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#2563EB")
        textSize = 44f
        typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
    }

    // Blue Ink Line (Style B)
    private val inkLinePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#2563EB")
        strokeWidth = 10f
        strokeCap = Paint.Cap.ROUND
    }

    // Red Ballpoint Strike
    private val redCrossPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#DC2626")
        strokeWidth = 5f
        strokeCap = Paint.Cap.ROUND
    }
    private val redDashedPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#DC2626")
        strokeWidth = 6f
        pathEffect = DashPathEffect(floatArrayOf(16f, 10f), 0f)
        strokeCap = Paint.Cap.ROUND
    }

    private var flashBlocked: Pair<CipherNode, CipherNode>? = null
    private var obstacleHit: CipherNode? = null

    fun startNewGame(sequence: String, difficulty: String) {
        targetSequence = sequence
        currentDifficulty = difficulty
        connectedIds.clear()
        flashBlocked = null
        obstacleHit = null

        if (width > 0 && height > 0) {
            val (generatedNodes, _) = GameEngine.generateBoard(targetSequence, width.toFloat(), height.toFloat(), currentDifficulty)
            nodes = generatedNodes
            invalidate()
            listener?.onProgressUpdate(0, targetSequence.length)
        }
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        if (oldw > 0 && oldh > 0 && nodes.isNotEmpty()) {
            // Proportional rescaling when switching between vertical (portrait) and horizontal (landscape)
            val scaleX = w.toFloat() / oldw.toFloat()
            val scaleY = h.toFloat() / oldh.toFloat()
            nodes.forEach {
                it.x = (it.x * scaleX).coerceIn(45f, w.toFloat() - 45f)
                it.y = (it.y * scaleY).coerceIn(45f, h.toFloat() - 45f)
            }
            invalidate()
        } else if (w > 0 && h > 0 && nodes.isEmpty()) {
            startNewGame(targetSequence, currentDifficulty)
        }
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        // 1. Draw Graph Paper Background
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), bgPaint)

        val gridSize = 45f
        var x = gridSize
        while (x < width) {
            canvas.drawLine(x, 0f, x, height.toFloat(), gridPaint)
            x += gridSize
        }
        var y = gridSize
        while (y < height) {
            canvas.drawLine(0f, y, width.toFloat(), y, gridPaint)
            y += gridSize
        }

        // Red Notebook Margin Line
        canvas.drawLine(60f, 0f, 60f, height.toFloat(), marginRedPaint)

        // 2. Draw Blue Ink Connected Lines
        for (i in 0 until connectedIds.size - 1) {
            val n1 = nodes.find { it.id == connectedIds[i] } ?: continue
            val n2 = nodes.find { it.id == connectedIds[i + 1] } ?: continue
            canvas.drawLine(n1.x, n1.y, n2.x, n2.y, inkLinePaint)
        }

        // 3. Draw Red Collision Line & Cross if blocked
        flashBlocked?.let { (p1, p2) ->
            canvas.drawLine(p1.x, p1.y, p2.x, p2.y, redDashedPaint)
            obstacleHit?.let { obs ->
                canvas.drawLine(obs.x - 22f, obs.y - 22f, obs.x + 22f, obs.y + 22f, redCrossPaint)
                canvas.drawLine(obs.x + 22f, obs.y - 22f, obs.x - 22f, obs.y + 22f, redCrossPaint)
            }
        }

        // 4. Draw All Black Ink Dots & Characters
        for (node in nodes) {
            val isConnected = connectedIds.contains(node.id)
            val dPaint = if (isConnected) dotConnectedPaint else dotPaint
            val tPaint = if (isConnected) textConnectedPaint else textPaint

            canvas.drawCircle(node.x, node.y, 11f, dPaint)
            canvas.drawText(node.char, node.x + 16f, node.y + 14f, tPaint)
        }
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        if (event.action == MotionEvent.ACTION_DOWN) {
            val touchX = event.x
            val touchY = event.y

            val clicked = nodes.minByOrNull { hypot(it.x - touchX, it.y - touchY) }
            if (clicked != null && hypot(clicked.x - touchX, clicked.y - touchY) < 55f) {
                handleNodeTouch(clicked)
                return true
            }
        }
        return super.onTouchEvent(event)
    }

    private fun handleNodeTouch(node: CipherNode) {
        val neededIdx = connectedIds.size
        if (neededIdx >= targetSequence.length) return

        val neededChar = targetSequence[neededIdx].toString()

        if (neededIdx == 0) {
            if (node.char == neededChar) {
                connectedIds.add(node.id)
                invalidate()
                listener?.onProgressUpdate(1, targetSequence.length)
            }
            return
        }

        if (connectedIds.contains(node.id)) return
        if (node.char != neededChar) return

        // SUDDEN DEATH CHECK!
        val prev = nodes.find { it.id == connectedIds.last() } ?: return
        val obstacle = GameEngine.checkCollision(prev, node, nodes)

        if (obstacle != null) {
            // Hit obstacle in the middle!
            flashBlocked = Pair(prev, node)
            obstacleHit = obstacle
            invalidate()

            postDelayed({
                flashBlocked = null
                obstacleHit = null
                invalidate()
                listener?.onCollisionStrike(obstacle.char)
            }, 450)
            return
        }

        // Clean link!
        connectedIds.add(node.id)
        invalidate()
        listener?.onProgressUpdate(connectedIds.size, targetSequence.length)

        if (connectedIds.size == targetSequence.length) {
            listener?.onLevelCompleted()
        }
    }
}
