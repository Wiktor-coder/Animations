package ru.netology.animations.ui

import android.animation.ValueAnimator
import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.PointF
import android.graphics.RectF
import android.util.AttributeSet
import android.view.View
import android.view.animation.LinearInterpolator
import androidx.core.content.withStyledAttributes
import ru.netology.animations.R
import ru.netology.animations.util.AndroidUtils
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin
import kotlin.random.Random

class StatsView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0,
    defStyleRes: Int = 0,
) : View(context, attrs, defStyleAttr, defStyleRes) {
    private var radius = 0F
    private var center = PointF(0F, 0F)
    private var oval = RectF(0F, 0F, 0F, 0F)
    private var lineWidth = AndroidUtils.dp(context, 5F).toFloat()
    private var fontSize = AndroidUtils.dp(context, 40F).toFloat()
    private var colors = emptyList<Int>()
    private var progress = 0F
    private var showDot = false  // Показывать ли точку
    private var valueAnimator: ValueAnimator? = null
    private var currentRotation = 0F  // Текущий угол поворота в градусах
    private var segmentProgress = mutableListOf<Float>() // Прогрес для каждого сегмента
    private var currentAnimatingSegment = 0 // Какой сегмент сейчас анимируется

    /**
     * Кастомный метод для анимации прогресса заполнения
     * Используется с ObjectAnimator
     */
    fun setProgress(value: Float) {
        progress = value
        invalidate()
    }

    /**
     * Кастомный метод для анимации поворота
     * Используется с ObjectAnimator
     */
    override fun setRotation(value: Float) {
        currentRotation = value
        invalidate()
    }

    /**
     * Метод для получения текущего прогресса (нужен для ObjectAnimator)
     */
    fun getProgress(): Float = progress

    /**
     * Метод для получения текущего поворота (нужен для ObjectAnimator)
     */
    override fun getRotation(): Float = currentRotation

    init {
        context.withStyledAttributes(attrs, R.styleable.StatsView) {
            lineWidth = getDimension(R.styleable.StatsView_lineWidth, lineWidth)
            fontSize = getDimension(R.styleable.StatsView_fontSize, fontSize)
            val resId = getResourceId(R.styleable.StatsView_colors, 0)
            colors = resources.getIntArray(resId).toList()
        }
    }

    private val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = lineWidth
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }
    private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        textAlign = Paint.Align.CENTER
        textSize = fontSize
    }

    private val dotPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
    }

    var data: List<Float> = emptyList()
        set(value) {
            field = value
            update()
        }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        radius = min(w, h) / 2F - lineWidth / 2
        center = PointF(w / 2F, h / 2F)
        oval = RectF(
            center.x - radius, center.y - radius,
            center.x + radius, center.y + radius,
        )
    }

    override fun onDraw(canvas: Canvas) {
        if (data.isEmpty()) {
            return
        }

//        var startFrom = -90F
        // С поворотом
        var startFrom = -90F + currentRotation
        for ((index, datum) in data.withIndex()) {
            val fullAngle = 360F * datum
            val halfAngle = fullAngle / 2

            // Угол для отрисовки при анимации "от центра"
            val drawnAngle = fullAngle * progress

            // Смещение начала для анимации "от центра"
            val centerOffset = if (progress < 1F) {
                halfAngle * (1 - progress)
            } else {
                0F
            }

            val startAngle = startFrom + centerOffset

            paint.color = colors.getOrNull(index) ?: randomColor()
            canvas.drawArc(oval, startAngle, drawnAngle, false, paint)

            startFrom += fullAngle
        }

        // Точка-индикатор появляется ТОЛЬКО после завершения анимации
        if (showDot && data.isNotEmpty() && colors.isNotEmpty()) {
            val firstColor = colors[0]
            val dotRadius = lineWidth * 0.5f
            val dotAngle = Math.toRadians(-90.0)
            val dotX = center.x + radius * cos(dotAngle).toFloat()
            val dotY = center.y + radius * sin(dotAngle).toFloat()

            dotPaint.color = firstColor
            canvas.drawCircle(dotX, dotY, dotRadius, dotPaint)
        }

        // Текст в центре (всегда виден)
        canvas.drawText(
            "%.2f%%".format(data.sum() * 100),
            center.x,
            center.y + textPaint.textSize / 4,
            textPaint,
        )
    }

    private fun update() {
        // Останавливаем предыдущую анимацию
        valueAnimator?.cancel()

        // Сбрасываем состояния
        progress = 0F
        showDot = false
        invalidate()

        // Запускаем анимацию заполнения всех сегментов одновременно
        valueAnimator = ValueAnimator.ofFloat(0F, 1F).apply {
//            addUpdateListener { anim ->
//                progress = anim.animatedValue as Float
//                invalidate()
//            }
            // С поворотом
            addUpdateListener { anim ->
                val fraction = anim.animatedValue as Float
                progress = fraction
                currentRotation = fraction * 360F  // Поворот на 360°
                invalidate()
            }

            addListener(object : android.animation.AnimatorListenerAdapter() {
                override fun onAnimationEnd(animation: android.animation.Animator) {
                    // Анимация завершена — показываем точку
                    showDot = true
                    invalidate()
                }
            })
            duration = 2500  // Длительность анимации
            interpolator = LinearInterpolator()
        }.also {
            it.start()
        }
    }

    // Паралельное заполнение
    private fun animateNextSegment() {
        if (currentAnimatingSegment >= data.size) {
            // Всё сегменты заполнены
            return
        }

        valueAnimator = ValueAnimator.ofFloat(0F, 1F).apply {
            addUpdateListener { animation ->
                val fraction = animation.animatedValue as Float
                segmentProgress[currentAnimatingSegment] = fraction

                // При повороте: currentRotation = fraction * 360F
                invalidate()
            }
            addListener(object : android.animation.AnimatorListenerAdapter() {
                override fun onAnimationEnd(animation: android.animation.Animator) {
                    // Переходим к следующему сегменту
                    currentAnimatingSegment++
                    animateNextSegment()
                }
            })
            duration = 1000  // Длительность заполнения одного сегмента
            interpolator = LinearInterpolator()
        }.also {
            it.start()
        }
    }

    private fun randomColor() = Random.nextInt(0xFF000000.toInt(), 0xFFFFFFFF.toInt())
}