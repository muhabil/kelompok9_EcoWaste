package com.example.ecowaste.ui.chart

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.util.AttributeSet

/** Grafik donat; teks di tengah diisi lewat [teksAtas] dan [teksBawah]. */
class DonutChartView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : ChartBase(context, attrs) {

    private var nilai: List<Float> = emptyList()
    private var warna: List<Int> = emptyList()
    var teksAtas = ""
    var teksBawah = ""

    private val paintArc = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE }
    private val paintAngka = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        textAlign = Paint.Align.CENTER
        isFakeBoldText = true
    }

    fun setData(nilai: List<Float>, warna: List<Int>) {
        this.nilai = nilai
        this.warna = warna
        mulaiAnimasi()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val sisi = minOf(width, height).toFloat()
        val tebal = sisi * 0.17f
        val rect = RectF(
            (width - sisi) / 2 + tebal / 2, (height - sisi) / 2 + tebal / 2,
            (width + sisi) / 2 - tebal / 2, (height + sisi) / 2 - tebal / 2
        )
        paintArc.strokeWidth = tebal
        paintArc.color = Color.parseColor("#E8F5E9")
        canvas.drawArc(rect, 0f, 360f, false, paintArc)

        val total = nilai.sum()
        if (total > 0f) {
            var mulai = -90f
            nilai.forEachIndexed { i, v ->
                val sapu = v / total * 360f * grow
                if (sapu > 0f) {
                    paintArc.color = warna[i]
                    canvas.drawArc(rect, mulai, maxOf(sapu - 1.5f, 0.5f), false, paintArc)
                }
                mulai += sapu
            }
        }
        paintAngka.color = warnaGelap
        paintAngka.textSize = sisi * 0.15f
        canvas.drawText(teksAtas, width / 2f, height / 2f, paintAngka)
        paintTeks.textSize = sisi * 0.075f
        canvas.drawText(teksBawah, width / 2f, height / 2f + sisi * 0.1f, paintTeks)
    }
}
