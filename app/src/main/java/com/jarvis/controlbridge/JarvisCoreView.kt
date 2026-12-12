package com.jarvis.controlbridge

import android.animation.ValueAnimator
import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RadialGradient
import android.graphics.Shader
import android.view.View
import android.view.animation.LinearInterpolator
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

/**
 * Lightweight native holographic core. Drawn locally; no network or image assets.
 */
class JarvisCoreView(context: Context) : View(context) {
    private val corePaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val ringPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = dp(1.5f)
    }
    private val dotPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
    }
    private var phase = 0f
    private var animator: ValueAnimator? = null

    init {
        contentDescription = "Animated JARVIS holographic core"
        setLayerType(LAYER_TYPE_SOFTWARE, null)
    }

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        if (animator == null) {
            animator = ValueAnimator.ofFloat(0f, 360f).apply {
                duration = 9000L
                repeatCount = ValueAnimator.INFINITE
                interpolator = LinearInterpolator()
                addUpdateListener {
                    phase = it.animatedValue as Float
                    invalidate()
                }
            }
        }
        animator?.start()
    }

    override fun onDetachedFromWindow() {
        animator?.cancel()
        super.onDetachedFromWindow()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val cx = width / 2f
        val cy = height / 2f
        val radius = min(width, height) * 0.34f
        val pulse = 1f + 0.035f * sin(Math.toRadians((phase * 2.0).toDouble())).toFloat()

        canvas.drawColor(0xFF071321.toInt())

        corePaint.shader = RadialGradient(
            cx, cy, radius * 1.65f,
            intArrayOf(0xAA42E8FF.toInt(), 0x5530A9FF, 0x0030A9FF),
            floatArrayOf(0f, 0.48f, 1f),
            Shader.TileMode.CLAMP
        )
        canvas.drawCircle(cx, cy, radius * 1.65f, corePaint)
        corePaint.shader = null

        ringPaint.color = 0xAA59E7FF.toInt()
        ringPaint.alpha = 170
        canvas.save()
        canvas.rotate(phase, cx, cy)
        canvas.drawOval(cx - radius * 1.42f, cy - radius * 0.48f,
            cx + radius * 1.42f, cy + radius * 0.48f, ringPaint)
        canvas.restore()

        ringPaint.color = 0xFF2BA8FF.toInt()
        canvas.save()
        canvas.rotate(-phase * 0.72f, cx, cy)
        canvas.drawOval(cx - radius * 0.58f, cy - radius * 1.38f,
            cx + radius * 0.58f, cy + radius * 1.38f, ringPaint)
        canvas.restore()

        ringPaint.color = 0x887DEBFF.toInt()
        canvas.drawCircle(cx, cy, radius * 1.02f, ringPaint)

        corePaint.shader = RadialGradient(
            cx - radius * 0.22f, cy - radius * 0.25f, radius * pulse,
            intArrayOf(0xFFFFFFFF.toInt(), 0xFF8BF5FF.toInt(), 0xFF159BEA.toInt(), 0xFF073B72.toInt()),
            floatArrayOf(0f, 0.22f, 0.68f, 1f),
            Shader.TileMode.CLAMP
        )
        canvas.drawCircle(cx, cy, radius * 0.72f * pulse, corePaint)
        corePaint.shader = null

        dotPaint.color = 0xFFB9F8FF.toInt()
        for (i in 0 until 12) {
            val angle = Math.toRadians((phase + i * 30.0))
            val orbit = radius * (1.18f + (i % 3) * 0.12f)
            val x = cx + cos(angle).toFloat() * orbit
            val y = cy + sin(angle).toFloat() * orbit * 0.42f
            canvas.drawCircle(x, y, dp(if (i % 3 == 0) 2.6f else 1.5f), dotPaint)
        }
    }

    private fun dp(value: Float): Float = value * resources.displayMetrics.density
}
