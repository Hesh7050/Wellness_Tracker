package com.wellnessapp.ui.components

import android.animation.ValueAnimator
import android.content.Context
import android.graphics.*
import android.util.AttributeSet
import android.view.View
import androidx.core.content.ContextCompat
import com.wellnessapp.R

class CircularProgressView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {
    
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val backgroundPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    
    private var progress = 0f
    private var maxProgress = 100f
    private var strokeWidth = 20f
    private var centerX = 0f
    private var centerY = 0f
    private var radius = 0f
    
    private val colors = intArrayOf(
        ContextCompat.getColor(context, R.color.colorPrimary),
        ContextCompat.getColor(context, R.color.colorAccent)
    )
    private val shader = SweepGradient(0f, 0f, colors, null)
    
    init {
        setupPaints()
    }
    
    private fun setupPaints() {
        // Background circle
        backgroundPaint.apply {
            color = Color.LTGRAY
            style = Paint.Style.STROKE
            strokeWidth = this@CircularProgressView.strokeWidth
            strokeCap = Paint.Cap.ROUND
        }
        
        // Progress circle
        paint.apply {
            shader = this@CircularProgressView.shader
            style = Paint.Style.STROKE
            strokeWidth = this@CircularProgressView.strokeWidth
            strokeCap = Paint.Cap.ROUND
        }
        
        // Text
        textPaint.apply {
            color = Color.BLACK
            textSize = 48f
            textAlign = Paint.Align.CENTER
            typeface = Typeface.DEFAULT_BOLD
        }
    }
    
    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        centerX = w / 2f
        centerY = h / 2f
        radius = minOf(w, h) / 2f - strokeWidth / 2f
        
        // Update shader with new center
        shader.setLocalMatrix(Matrix().apply {
            setTranslate(centerX, centerY)
        })
    }
    
    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        
        // Draw background circle
        canvas.drawCircle(centerX, centerY, radius, backgroundPaint)
        
        // Draw progress arc
        val sweepAngle = (progress / maxProgress) * 360f
        canvas.drawArc(
            centerX - radius, centerY - radius,
            centerX + radius, centerY + radius,
            -90f, sweepAngle, false, paint
        )
        
        // Draw progress text
        val text = "${progress.toInt()}%"
        val textBounds = Rect()
        textPaint.getTextBounds(text, 0, text.length, textBounds)
        canvas.drawText(
            text,
            centerX,
            centerY + textBounds.height() / 2f,
            textPaint
        )
    }
    
    fun setProgress(progress: Float, animate: Boolean = true) {
        if (animate) {
            val animator = ValueAnimator.ofFloat(this.progress, progress)
            animator.duration = 1000
            animator.addUpdateListener { animation ->
                this.progress = animation.animatedValue as Float
                invalidate()
            }
            animator.start()
        } else {
            this.progress = progress
            invalidate()
        }
    }
    
    fun setMaxProgress(max: Float) {
        maxProgress = max
        invalidate()
    }
}
