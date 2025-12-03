package com.example.duelodetrazos.ui.game

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.util.AttributeSet
import android.view.MotionEvent
import android.view.View
import com.example.duelodetrazos.data.model.SpawnPayload
import kotlin.math.hypot

class TargetView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : View(context, attrs) {

    private val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
    }

    var currentSpawn: SpawnPayload? = null
        private set

    var onTargetHit: ((SpawnPayload) -> Unit)? = null

    fun setSpawn(spawn: SpawnPayload?) {
        currentSpawn = spawn
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val s = currentSpawn ?: return
        canvas.drawCircle(s.cx, s.cy, s.r, paint)
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        val s = currentSpawn ?: return false
        if (event.action == MotionEvent.ACTION_DOWN) {
            val dx = event.x - s.cx
            val dy = event.y - s.cy
            if (hypot(dx.toDouble(), dy.toDouble()) <= s.r) {
                onTargetHit?.invoke(s)
                return true
            }
        }
        return super.onTouchEvent(event)
    }
}
