package com.example.goldfish.ui.components

import android.graphics.Color
import android.graphics.Typeface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import com.github.mikephil.charting.charts.LineChart
import com.github.mikephil.charting.components.Description
import com.github.mikephil.charting.components.Legend
import com.github.mikephil.charting.components.XAxis
import com.github.mikephil.charting.data.*
import com.github.mikephil.charting.interfaces.datasets.ILineDataSet

@Composable
fun LineChartView(
    modifier: Modifier = Modifier,
    title: String,
    dataMap: Map<String, List<Pair<Float, Float>>>
) {
    AndroidView(
        modifier = modifier,
        factory = { context ->
            LineChart(context).apply {
                setTouchEnabled(true)
                setPinchZoom(true)
                description = Description().apply {
                    text = title
                    textColor = Color.DKGRAY
                    textSize = 12f
                }

                xAxis.apply {
                    position = XAxis.XAxisPosition.BOTTOM
                    textSize = 10f
                    setDrawGridLines(false)
                }

                axisRight.isEnabled = false

                legend.apply {
                    form = Legend.LegendForm.LINE
                    textSize = 12f
                    typeface = Typeface.DEFAULT_BOLD
                }

                val dataSets = mutableListOf<ILineDataSet>()
                dataMap.forEach { (label, entries) ->
                    val dataEntries = entries.map { Entry(it.first, it.second) }
                    val lineDataSet = LineDataSet(dataEntries, label).apply {
                        color = when (label) {
                            "Suhu" -> Color.BLUE
                            "pH" -> Color.GREEN
                            "Kekeruhan" -> Color.MAGENTA
                            else -> Color.BLACK
                        }
                        lineWidth = 2f
                        setCircleColor(color)
                        circleRadius = 3f
                        setDrawValues(false)
                    }
                    dataSets.add(lineDataSet)
                }

                data = LineData(dataSets)
                invalidate()
            }
        }
    )
}
