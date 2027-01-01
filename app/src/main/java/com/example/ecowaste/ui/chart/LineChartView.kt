package com.example.ecowaste.ui.chart

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.Shader
import android.util.AttributeSet
import android.view.MotionEvent

/** Grafik garis dengan area gradasi. Ketuk untuk melihat nilai titik. */
class LineChartView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : ChartBase(context, attrs) {

    private var label: List<String> = emptyList()
    private var nilai: List<Float> = emptyList()
    private var terpilih = -1
    var satuan = ""
    var warnaGarisUtama: Int = Color.parseColor("#2E7D32")
    var labelSetiap = 1

    private val paintGarisData = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }
    private val paintArea = Paint(Paint.ANTI_ALIAS_FLAG)
    private val paintTitik = Paint(Paint.ANTI_ALIAS_FLAG)
    private val paintGrid = Paint(Paint.ANTI_ALIAS_FLAG)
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

        paintGrid.color = warnaGaris
        paintGrid.strokeWidth = 1f * dp
        for (g in 0..4) {
            val y = atas + tinggi * (1 - g / 4f)
            canvas.drawLine(0f, y, width.toFloat(), y, paintGrid)
        }

        val xs = FloatArray(nilai.size) { it * slot + slot / 2 }
        val ys = FloatArray(nilai.size) { atas + tinggi - tinggi * (nilai[it] / maxV) * grow }

        val garis = Path()
        val area = Path()
        for (i in nilai.indices) {
            if (i == 0) {
                garis.moveTo(xs[0], ys[0])
                area.moveTo(xs[0], atas + tinggi)
                area.lineTo(xs[0], ys[0])
            } else {
                val cx = (xs[i - 1] + xs[i]) / 2
                garis.cubicTo(cx, ys[i - 1], cx, ys[i], xs[i], ys[i])
                area.cubicTo(cx, ys[i - 1], cx, ys[i], xs[i], ys[i])
            }
        }
        area.lineTo(xs[nilai.size - 1], atas + tinggi)
        area.close()

        paintArea.shader = LinearGradient(
            0f, atas, 0f, atas + tinggi,
            Color.argb(90, Color.red(warnaGarisUtama), Color.green(warnaGarisUtama), Color.blue(warnaGarisUtama)),
            Color.argb(5, Color.red(warnaGarisUtama), Color.green(warnaGarisUtama), Color.blue(warnaGarisUtama)),
            Shader.TileMode.CLAMP
        )
        canvas.drawPath(area, paintArea)

        paintGarisData.color = warnaGarisUtama
        paintGarisData.strokeWidth = 2.5f * dp
        canvas.drawPath(garis, paintGarisData)

        paintTeks.textSize = 10f * dp
        paintNilai.textSize = 11f * dp
        paintNilai.color = warnaGelap
        for (i in nilai.indices) {
            val pilih = i == terpilih
            paintTitik.color = Color.WHITE
            canvas.drawCircle(xs[i], ys[i], (if (pilih) 6f else 4f) * dp, paintTitik)
            paintTitik.color = if (pilih) warnaGelap else warnaGarisUtama
            canvas.drawCircle(xs[i], ys[i], (if (pilih) 4f else 2.5f) * dp, paintTitik)
            if (i % labelSetiap == 0) canvas.drawText(label[i], xs[i], height - 6f * dp, paintTeks)
            if (pilih) {
                canvas.drawText("${nilai[i].toInt()} $satuan", xs[i], ys[i] - 10f * dp, paintNilai)
            }
        }
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        if (event.action == MotionEvent.ACTION_DOWN) return true
        if (event.action == MotionEvent.ACTION_UP && nilai.isNotEmpty()) {
            val i = (event.x / (width.toFloat() / nilai.size)).toInt()
            terpilih = if (i in nilai.indices) i else -1
            invalidate()
            performClick()
        }
        return true
    }

    override fun performClick(): Boolean = super.performClick()
}
