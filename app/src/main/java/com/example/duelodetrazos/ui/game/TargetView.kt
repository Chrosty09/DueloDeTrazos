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
        val cx = paddingLeft + s.cx
        val cy = paddingTop + s.cy
        canvas.drawCircle(cx, cy, s.r, paint)

    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        val s = currentSpawn ?: return false
        if (event.action == MotionEvent.ACTION_DOWN) {

            val cx = paddingLeft + s.cx
            val cy = paddingTop + s.cy

            val dx = event.x - cx
            val dy = event.y - cy


            if (hypot(dx.toDouble(), dy.toDouble()) <= s.r) {
                onTargetHit?.invoke(s)
                return true
            }
        }
        return super.onTouchEvent(event)
    }
}
