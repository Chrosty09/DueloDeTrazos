package com.example.duelodetrazos.ui.game

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.util.AttributeSet
import android.view.MotionEvent
import android.view.View
import com.example.duelodetrazos.data.model.SpawnPayload

class TargetView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : View(context, attrs) {

    private val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
    }

    var cx: Float = -100f
    var cy: Float = -100f
    var r: Float = 0f
    var visible: Boolean = false

    var onHitListener: (() -> Unit)? = null

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        if (visible && r > 0f) {
            canvas.drawCircle(cx, cy, r, paint)
        }
    }

    fun updateTarget(spawn: SpawnPayload?) {
        if (spawn == null) {
            visible = false
        } else {
            cx = spawn.cx
            cy = spawn.cy
            r = spawn.r
            visible = true
        }
        invalidate()
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        if (!visible) return false

        if (event.action == MotionEvent.ACTION_DOWN) {
            val dx = event.x - cx
            val dy = event.y - cy
            val dist2 = dx * dx + dy * dy
            if (dist2 <= r * r) {
                onHitListener?.invoke()
                return true
            }
        }
        return super.onTouchEvent(event)
    }
}
