package com.example.ecowaste.ui.chart

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Shader
import android.util.AttributeSet
import android.view.MotionEvent

/** Grafik batang. Ketuk satu batang untuk melihat nilainya. */
class BarChartView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : ChartBase(context, attrs) {

    private var label: List<String> = emptyList()
    private var nilai: List<Float> = emptyList()
    private var terpilih = -1
    var satuan = "kg"
    var warnaBatang: Int = Color.parseColor("#2E7D32")

    private val paintBatang = Paint(Paint.ANTI_ALIAS_FLAG)
    private val paintGaris = Paint(Paint.ANTI_ALIAS_FLAG).apply { strokeWidth = 1f * resources.displayMetrics.density }
    private val paintNilai = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        textAlign = Paint.Align.CENTER
        isFakeBoldText = true
    }

    fun setData(label: List<String>, nilai: List<Float>) {
        this.label = label
        this.nilai = nilai
        terpilih = -1
        mulaiAnimasi()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        if (nilai.isEmpty()) return
        val atas = 22f * dp
        val bawah = 22f * dp
        val tinggi = height - atas - bawah
        val maxV = maxBagus(nilai.maxOrNull() ?: 0f)
        val slot = width.toFloat() / nilai.size

        paintGaris.color = warnaGaris
        for (g in 0..4) {
            val y = atas + tinggi * (1 - g / 4f)
            canvas.drawLine(0f, y, width.toFloat(), y, paintGaris)
        }

        paintTeks.textSize = 10f * dp
        paintNilai.textSize = 11f * dp
        paintNilai.color = warnaGelap
        val lebar = slot * 0.55f
        nilai.forEachIndexed { i, v ->
            val h = tinggi * (v / maxV) * grow
            val kiri = i * slot + (slot - lebar) / 2
            val rect = RectF(kiri, atas + tinggi - h, kiri + lebar, atas + tinggi)
            val warna = if (i == terpilih) warnaGelap else warnaBatang
            paintBatang.shader = LinearGradient(0f, rect.top, 0f, rect.bottom, warna,
                Color.argb(140, Color.red(warna), Color.green(warna), Color.blue(warna)), Shader.TileMode.CLAMP)
            canvas.drawRoundRect(rect, 8f * dp, 8f * dp, paintBatang)
            canvas.drawText(label[i], kiri + lebar / 2, height - 6f * dp, paintTeks)
            if (i == terpilih) {
                canvas.drawText(String.format("%.1f %s", v, satuan), kiri + lebar / 2, rect.top - 6f * dp, paintNilai)
            }
        }
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        if (event.action == MotionEvent.ACTION_DOWN) return true
        if (event.action == MotionEvent.ACTION_UP && nilai.isNotEmpty()) {
            val i = (event.x / (width.toFloat() / nilai.size)).toInt()
            terpilih = if (i in nilai.indices && i != terpilih) i else -1
            invalidate()
            performClick()
        }
        return true
    }

    override fun performClick(): Boolean = super.performClick()
}
