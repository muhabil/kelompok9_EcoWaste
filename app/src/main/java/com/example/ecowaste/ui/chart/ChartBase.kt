package com.example.ecowaste.ui.chart

import android.animation.ValueAnimator
import android.content.Context
import android.graphics.Color
import android.graphics.Paint
import android.util.AttributeSet
import android.view.View
import android.view.animation.DecelerateInterpolator

/** Dasar semua grafik: animasi "tumbuh" 0..1 setiap data diganti. */
abstract class ChartBase @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : View(context, attrs) {

    protected var grow = 1f
    private var animator: ValueAnimator? = null

    protected val dp: Float get() = resources.displayMetrics.density

    protected val warnaGaris = Color.parseColor("#DCE8DF")
    protected val warnaTeks = Color.parseColor("#5F7A66")
    protected val warnaUtama = Color.parseColor("#2E7D32")
    protected val warnaGelap = Color.parseColor("#1B5E20")

    protected val paintTeks = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = warnaTeks
        textAlign = Paint.Align.CENTER
    }

    protected fun mulaiAnimasi() {
        animator?.cancel()
        animator = ValueAnimator.ofFloat(0f, 1f).apply {
            duration = 800
            interpolator = DecelerateInterpolator()
            addUpdateListener {
                grow = it.animatedValue as Float
                invalidate()
            }
            start()
        }
    }

    /** Membulatkan nilai maksimum ke angka "enak dibaca" (1, 2, 5, 10, ...). */
    protected fun maxBagus(v: Float): Float {
        if (v <= 0f) return 1f
        var skala = 1f
        while (v / skala > 10f) skala *= 10f
        while (v / skala < 1f) skala /= 10f
        for (s in floatArrayOf(1f, 2f, 5f, 10f)) if (v <= s * skala) return s * skala
        return 10f * skala
    }

    override fun onDetachedFromWindow() {
        animator?.cancel()
        super.onDetachedFromWindow()
    }
}
