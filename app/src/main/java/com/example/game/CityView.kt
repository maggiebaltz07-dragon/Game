package com.example.game

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.util.AttributeSet
import android.view.View

class CityView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : View(context, attrs) {

    private val paint = Paint()

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        canvas.drawColor(Color.parseColor("#0B1026"))

        // Moon
        paint.color = Color.parseColor("#FFF3B0")
        canvas.drawCircle(width * 0.8f, height * 0.2f, 70f, paint)

        // City silhouette buildings at bottom
        paint.color = Color.parseColor("#1D2D50")
        val h = height.toFloat()
        val w = width.toFloat()
        canvas.drawRect(0f, h - 180f, w * 0.25f, h, paint)
        canvas.drawRect(w * 0.25f, h - 260f, w * 0.55f, h, paint)
        canvas.drawRect(w * 0.55f, h - 150f, w * 0.8f, h, paint)
        canvas.drawRect(w * 0.8f, h - 220f, w, h, paint)
    }
}
