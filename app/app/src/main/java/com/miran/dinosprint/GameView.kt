package com.miran.dinosprint

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.view.MotionEvent
import android.view.View

class GameView(context: Context) : View(context) {

    private val p = Paint(Paint.ANTI_ALIAS_FLAG)

    private var playerY = 300f
    private var velocity = 0f
    private var obstacleX = 850f
    private var score = 0
    private var speed = 8f
    private var gameOver = false
    private var lastTime = 0L

    private val ground = 370f

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        canvas.drawColor(Color.rgb(220, 240, 255))

        p.color = Color.rgb(70, 160, 80)
        canvas.drawRect(0f, ground, 1000f, 600f, p)

        p.color = Color.DKGRAY
        canvas.drawRoundRect(
            RectF(100f, playerY, 155f, playerY + 70f),
            10f, 10f, p
        )

        p.color = Color.rgb(30, 150, 50)
        canvas.drawRect(obstacleX, ground - 55f, obstacleX + 35f, ground, p)

        p.color = Color.BLACK
        p.textSize = 35f
        canvas.drawText("SCORE: $score", 600f, 60f, p)

        if (!gameOver) {
            val now = System.nanoTime()
            if (lastTime != 0L) {
                val dt = ((now - lastTime) / 1e9f).coerceAtMost(0.04f)
                updateGame(dt)
            }
            lastTime = now
            postInvalidateOnAnimation()
        } else {
            p.textSize = 55f
            canvas.drawText("GAME OVER", 300f, 200f, p)
            p.textSize = 30f
            canvas.drawText("TAP TO RESTART", 300f, 260f, p)
        }
    }

    private fun updateGame(dt: Float) {
        velocity += 1600f * dt
        playerY += velocity * dt

        if (playerY > ground - 70f) {
            playerY = ground - 70f
            velocity = 0f
        }

        obstacleX -= speed * 60f * dt

        if (obstacleX < -40f) {
            obstacleX = 900f
            score++
            speed += 0.2f
        }

        val player = RectF(105f, playerY, 150f, playerY + 65f)
        val enemy = RectF(obstacleX, ground - 55f, obstacleX + 35f, ground)

        if (RectF.intersects(player, enemy)) {
            gameOver = true
        }
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        if (event.action == MotionEvent.ACTION_DOWN) {
            if (gameOver) {
                playerY = ground - 70f
                velocity = 0f
                obstacleX = 900f
                score = 0
                speed = 8f
                gameOver = false
                lastTime = 0L
            } else if (playerY >= ground - 70f) {
                velocity = -700f
            }

            invalidate()
            return true
        }
        return true
    }
}
