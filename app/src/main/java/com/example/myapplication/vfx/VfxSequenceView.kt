package com.example.myapplication.vfx

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Typeface
import android.media.SoundPool
import android.os.Build
import android.os.SystemClock
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.view.HapticFeedbackConstants
import android.view.MotionEvent
import android.view.View
import com.example.myapplication.R
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

class VfxSequenceView(
    context: Context,
    private val teamNames: List<String>,
    private val onFinaleChanged: (Boolean) -> Unit
) : View(context) {
    private val density = resources.displayMetrics.density
    private val sprites = mutableMapOf<String, Bitmap>()
    private val spritePaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
    private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val buttonRect = RectF()
    private val exitRect = RectF()
    private val randomAngles = FloatArray(14) { index ->
        (index * (2.0 * PI / 14.0) + (index % 3) * 0.035).toFloat()
    }
    private val soundPool = SoundPool.Builder().setMaxStreams(1).build()
    private var onExitListener: (() -> Unit)? = null
    private var glassSoundId = 0
    private var soundReady = false
    private var startTime = 0L
    private var impactTriggered = false
    private var finaleVisible = false

    private val eraseDuration = 2_200L
    private val rageDuration = 1_400L
    private val impactDuration = 800L
    private val repairDuration = 600L
    private val finaleStart =
        eraseDuration + rageDuration + impactDuration + repairDuration

    init {
        isFocusable = true
        isClickable = true
        loadSprite("idle")
        loadSprite("erase")
        loadSprite("angry")
        loadSprite("spin")
        loadSprite("throw")
        soundPool.setOnLoadCompleteListener { _, sampleId, status ->
            if (sampleId == glassSoundId && status == 0) soundReady = true
        }
        glassSoundId = soundPool.load(context, R.raw.glass_break, 1)
    }

    val isFinale: Boolean
        get() = finaleVisible

    private fun loadSprite(name: String) {
        runCatching {
            context.assets.open("sprites/$name.png").use { input ->
                BitmapFactory.decodeStream(input)
            }
        }.getOrNull()?.let { sprites[name] = it }
    }

    fun startSequence() {
        startTime = SystemClock.uptimeMillis()
        impactTriggered = false
        setFinaleVisible(false)
        invalidate()
    }

    fun resetSequence() {
        startTime = 0L
        impactTriggered = false
        setFinaleVisible(false)
        invalidate()
    }

    fun setOnExitListener(listener: () -> Unit) {
        onExitListener = listener
    }

    private fun setFinaleVisible(show: Boolean) {
        if (finaleVisible != show) {
            finaleVisible = show
            onFinaleChanged(show)
        }
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val save = canvas.save()
        canvas.scale(density, density)
        val w = width / density
        val h = height / density

        if (startTime == 0L) {
            drawDemoScreen(canvas, w, h)
        } else {
            val elapsed = (SystemClock.uptimeMillis() - startTime).coerceAtLeast(0L)
            drawSequence(canvas, w, h, elapsed)
        }

        canvas.restoreToCount(save)
        if (startTime != 0L) postInvalidateOnAnimation()
    }

    private fun drawDemoScreen(canvas: Canvas, w: Float, h: Float) {
        canvas.drawColor(Color.rgb(246, 248, 252))
        drawText(canvas, "Mi espacio", 24f, 48f, 26f, Color.rgb(32, 38, 56), true)
        drawText(canvas, "Todo listo para empezar", 24f, 76f, 14f, Color.rgb(117, 124, 145))

        drawCard(canvas, RectF(20f, 104f, w - 20f, 208f), "Resumen", "Tus elementos aparecen aquí")
        drawCard(canvas, RectF(20f, 222f, w - 20f, 326f), "Notas", "Ideas, textos y contenido de ejemplo")
        drawCard(canvas, RectF(20f, 340f, w - 20f, 444f), "Pendientes", "Esta pantalla simula la interfaz actual")

        buttonRect.set(22f, h - 92f, w - 22f, h - 30f)
        fillPaint.color = Color.rgb(82, 91, 222)
        canvas.drawRoundRect(buttonRect, 22f, 22f, fillPaint)
        drawBroomIcon(canvas, buttonRect.left + 35f, buttonRect.centerY())
        drawText(
            canvas,
            "Limpiar",
            buttonRect.centerX() + 18f,
            buttonRect.centerY() + 6f,
            18f,
            Color.WHITE,
            true,
            Paint.Align.CENTER
        )
    }

    private fun drawCard(canvas: Canvas, rect: RectF, title: String, body: String) {
        fillPaint.color = Color.WHITE
        canvas.drawRoundRect(rect, 18f, 18f, fillPaint)
        drawText(canvas, title, rect.left + 18f, rect.top + 34f, 17f, Color.rgb(45, 51, 72), true)
        drawText(canvas, body, rect.left + 18f, rect.top + 65f, 13f, Color.rgb(115, 122, 143))
    }

    private fun drawBroomIcon(canvas: Canvas, cx: Float, cy: Float) {
        strokePaint.color = Color.WHITE
        strokePaint.strokeWidth = 3.2f
        strokePaint.strokeCap = Paint.Cap.ROUND
        canvas.drawLine(cx - 4f, cy + 8f, cx + 7f, cy - 7f, strokePaint)
        canvas.drawLine(cx + 7f, cy - 7f, cx + 13f, cy - 13f, strokePaint)
        canvas.drawLine(cx - 8f, cy + 12f, cx + 1f, cy + 16f, strokePaint)
        canvas.drawLine(cx + 1f, cy + 16f, cx + 8f, cy + 8f, strokePaint)
        canvas.drawLine(cx - 12f, cy - 9f, cx - 9f, cy - 9f, strokePaint)
        canvas.drawLine(cx - 10.5f, cy - 10.5f, cx - 10.5f, cy - 7.5f, strokePaint)
    }

    private fun drawSequence(canvas: Canvas, w: Float, h: Float, elapsed: Long) {
        when {
            elapsed < eraseDuration -> drawErase(canvas, w, h, elapsed)
            elapsed < eraseDuration + rageDuration ->
                drawRage(canvas, w, h, elapsed - eraseDuration)
            elapsed < eraseDuration + rageDuration + impactDuration -> {
                if (!impactTriggered) {
                    impactTriggered = true
                    playImpact()
                }
                drawImpact(
                    canvas,
                    w,
                    h,
                    elapsed - eraseDuration - rageDuration
                )
            }
            elapsed < finaleStart ->
                drawRepair(canvas, w, h, elapsed - eraseDuration - rageDuration - impactDuration)
            else -> {
                setFinaleVisible(true)
                drawCredits(canvas, w, h)
            }
        }
    }

    private fun drawErase(canvas: Canvas, w: Float, h: Float, elapsed: Long) {
        drawDemoScreen(canvas, w, h)
        val progress = (elapsed.toFloat() / eraseDuration).coerceIn(0f, 1f)
        val sweepX = -95f + (w + 190f) * progress
        fillPaint.color = Color.WHITE
        canvas.drawRect(0f, 0f, sweepX.coerceAtLeast(0f), h, fillPaint)
        val bob = sin(progress * 5f * PI).toFloat() * 8f
        drawSprite(
            canvas,
            "erase",
            sweepX,
            h * 0.53f + bob,
            min(w * 0.76f, 310f),
            min(h * 0.34f, 230f)
        )
    }

    private fun drawRage(canvas: Canvas, w: Float, h: Float, elapsed: Long) {
        canvas.drawColor(Color.WHITE)
        val progress = (elapsed.toFloat() / rageDuration).coerceIn(0f, 1f)
        if (progress < 0.28f) {
            drawSmoke(canvas, w * 0.5f, h * 0.47f, 1f - progress)
            drawSprite(canvas, "angry", w * 0.5f, h * 0.52f, min(w * 0.72f, 290f), min(h * 0.40f, 300f))
        } else {
            val spinProgress = ((progress - 0.28f) / 0.72f).coerceIn(0f, 1f)
            val rotation = 360f * spinProgress
            drawRotatedSprite(
                canvas,
                "spin",
                w * 0.5f,
                h * 0.52f,
                min(w * 0.82f, 340f),
                min(h * 0.43f, 330f),
                rotation
            )
        }
    }

    private fun drawImpact(canvas: Canvas, w: Float, h: Float, elapsed: Long) {
        canvas.drawColor(Color.WHITE)
        val progress = (elapsed.toFloat() / impactDuration).coerceIn(0f, 1f)
        drawCracks(canvas, w * 0.5f, h * 0.47f, progress, 225)
        val scale = 0.56f + progress * 1.08f
        drawSprite(
            canvas,
            "throw",
            w * 0.5f,
            h * 0.48f,
            min(w * 0.80f, 330f) * scale,
            min(h * 0.42f, 320f) * scale,
            alpha = (255f * (1f - progress * 0.35f)).toInt()
        )
        if (progress < 0.2f) {
            fillPaint.color = Color.argb((110f * (1f - progress / 0.2f)).toInt(), 255, 255, 255)
            canvas.drawRect(0f, 0f, w, h, fillPaint)
        }
    }

    private fun drawRepair(canvas: Canvas, w: Float, h: Float, elapsed: Long) {
        canvas.drawColor(Color.WHITE)
        val progress = (elapsed.toFloat() / repairDuration).coerceIn(0f, 1f)
        drawCracks(canvas, w * 0.5f, h * 0.47f, 1f - progress, (220f * (1f - progress)).toInt())

        val entry = (progress / 0.55f).coerceIn(0f, 1f)
        val characterY = h * (0.88f - 0.25f * entry)
        val alpha = (255f * entry).toInt().coerceIn(0, 255)
        drawSprite(
            canvas,
            "thanks",
            w * 0.5f,
            characterY,
            min(w * 0.58f, 230f),
            min(h * 0.30f, 260f),
            alpha = alpha
        )
    }

    private fun drawCredits(canvas: Canvas, w: Float, h: Float) {
        canvas.drawColor(Color.WHITE)
        drawText(canvas, "¡Muchas gracias por su", w * 0.5f, 130f, 42f, Color.rgb(34, 42, 64), true, Paint.Align.CENTER)
        drawText(canvas, "atención!", w * 0.5f, 175f, 42f, Color.rgb(34, 42, 64), true, Paint.Align.CENTER)
        drawText(canvas, "Integrantes", w * 0.5f, 225f, 28f, Color.rgb(93, 99, 126), true, Paint.Align.CENTER)

        val names = teamNames.take(5)
        names.forEachIndexed { index, name ->
            textPaint.color = Color.rgb(44, 50, 69) // #2C3245
            textPaint.textSize = 35f
            textPaint.typeface = Typeface.create("sans-serif", Typeface.NORMAL)
            textPaint.textAlign = Paint.Align.CENTER
            val maxWidth = w - 40f
            while (textPaint.measureText(name) > maxWidth && textPaint.textSize > 20f) {
                textPaint.textSize -= 1f
            }
            canvas.drawText(name, w * 0.5f, 265f + index * 34f, textPaint)
        }
        drawExitButton(canvas, w)
    }

    private fun drawSmoke(canvas: Canvas, cx: Float, cy: Float, intensity: Float) {
        val clouds = arrayOf(
            floatArrayOf(-78f, -75f, 20f),
            floatArrayOf(77f, -70f, 18f),
            floatArrayOf(-100f, -12f, 14f),
            floatArrayOf(102f, -8f, 16f)
        )
        clouds.forEachIndexed { index, cloud ->
            val alpha = (115f * intensity).toInt().coerceIn(0, 115)
            fillPaint.color = Color.argb(alpha, 204, 207, 218)
            val wobble = sin(index * 2.1 + SystemClock.uptimeMillis() / 120.0).toFloat() * 4f
            canvas.drawCircle(cx + cloud[0] + wobble, cy + cloud[1], cloud[2], fillPaint)
        }
    }

    private fun drawCracks(canvas: Canvas, cx: Float, cy: Float, progress: Float, alpha: Int) {
        if (progress <= 0.001f || alpha <= 0) return
        val maxLength = min(width / density, height / density) * 0.61f * progress
        strokePaint.style = Paint.Style.STROKE
        strokePaint.strokeCap = Paint.Cap.ROUND
        strokePaint.strokeJoin = Paint.Join.ROUND
        strokePaint.strokeWidth = 2.2f
        strokePaint.color = Color.argb(alpha.coerceIn(0, 255), 62, 76, 104)
        val palePaint = Paint(strokePaint).apply {
            color = Color.argb((alpha * 0.42f).toInt().coerceIn(0, 255), 157, 184, 221)
            strokeWidth = 5.2f
        }

        randomAngles.forEachIndexed { index, angle ->
            val length = maxLength * (0.66f + (index % 4) * 0.10f)
            val dx = cos(angle.toDouble()).toFloat()
            val dy = sin(angle.toDouble()).toFloat()
            val kink = length * 0.45f
            val offset = if (index % 2 == 0) 1f else -1f
            val path = Path().apply {
                moveTo(cx, cy)
                lineTo(cx + dx * kink - dy * 11f * offset, cy + dy * kink + dx * 11f * offset)
                lineTo(cx + dx * length + dy * 7f * offset, cy + dy * length - dx * 7f * offset)
            }
            canvas.drawPath(path, palePaint)
            canvas.drawPath(path, strokePaint)

            val branchStartX = cx + dx * kink
            val branchStartY = cy + dy * kink
            val branchAngle = angle + if (index % 2 == 0) 0.75f else -0.75f
            val branchLength = length * 0.27f
            val branch = Path().apply {
                moveTo(branchStartX, branchStartY)
                lineTo(
                    branchStartX + cos(branchAngle.toDouble()).toFloat() * branchLength,
                    branchStartY + sin(branchAngle.toDouble()).toFloat() * branchLength
                )
            }
            canvas.drawPath(branch, strokePaint)
        }
        strokePaint.style = Paint.Style.FILL
    }

    private fun drawExitButton(canvas: Canvas, w: Float) {
        exitRect.set(w - 58f, 8f, w - 14f, 52f)
        fillPaint.color = Color.rgb(241, 243, 248)
        canvas.drawRoundRect(exitRect, 22f, 22f, fillPaint)
        strokePaint.color = Color.rgb(78, 84, 103)
        strokePaint.strokeWidth = 2.6f
        strokePaint.strokeCap = Paint.Cap.ROUND
        strokePaint.style = Paint.Style.STROKE
        canvas.drawLine(exitRect.left + 15f, exitRect.top + 15f, exitRect.right - 15f, exitRect.bottom - 15f, strokePaint)
        canvas.drawLine(exitRect.right - 15f, exitRect.top + 15f, exitRect.left + 15f, exitRect.bottom - 15f, strokePaint)
        strokePaint.style = Paint.Style.FILL
    }

    private fun drawText(
        canvas: Canvas,
        text: String,
        x: Float,
        y: Float,
        size: Float,
        color: Int,
        bold: Boolean = false,
        align: Paint.Align = Paint.Align.LEFT
    ) {
        textPaint.color = color
        textPaint.textSize = size
        textPaint.textAlign = align
        textPaint.typeface = if (bold) {
            Typeface.create("sans-serif", Typeface.BOLD)
        } else {
            Typeface.create("sans-serif", Typeface.NORMAL)
        }
        canvas.drawText(text, x, y, textPaint)
    }

    private fun drawSprite(
        canvas: Canvas,
        name: String,
        centerX: Float,
        centerY: Float,
        maxWidth: Float,
        maxHeight: Float,
        alpha: Int = 255
    ) {
        val bitmap = sprites[name] ?: return
        val scale = min(maxWidth / bitmap.width, maxHeight / bitmap.height)
        val drawWidth = bitmap.width * scale
        val drawHeight = bitmap.height * scale
        val rect = RectF(
            centerX - drawWidth * 0.5f,
            centerY - drawHeight * 0.5f,
            centerX + drawWidth * 0.5f,
            centerY + drawHeight * 0.5f
        )
        spritePaint.alpha = alpha.coerceIn(0, 255)
        canvas.drawBitmap(bitmap, null, rect, spritePaint)
        spritePaint.alpha = 255
    }

    private fun drawRotatedSprite(
        canvas: Canvas,
        name: String,
        centerX: Float,
        centerY: Float,
        maxWidth: Float,
        maxHeight: Float,
        rotation: Float
    ) {
        val save = canvas.save()
        canvas.rotate(rotation, centerX, centerY)
        drawSprite(canvas, name, centerX, centerY, maxWidth, maxHeight)
        canvas.restoreToCount(save)
    }

    private fun playImpact() {
        performHapticFeedback(HapticFeedbackConstants.LONG_PRESS)
        runCatching {
            val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                context.getSystemService(VibratorManager::class.java)?.defaultVibrator
            } else {
                @Suppress("DEPRECATION")
                context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator?.vibrate(VibrationEffect.createOneShot(100, VibrationEffect.DEFAULT_AMPLITUDE))
            } else {
                @Suppress("DEPRECATION")
                vibrator?.vibrate(100)
            }
        }
        if (soundReady && glassSoundId != 0) soundPool.play(glassSoundId, 0.8f, 0.8f, 1, 0, 1f)
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        if (event.actionMasked != MotionEvent.ACTION_UP) return true
        val x = event.x / density
        val y = event.y / density
        if (startTime == 0L) {
            if (buttonRect.contains(x, y)) startSequence()
            return true
        }
        if (finaleVisible && exitRect.contains(x, y)) {
            resetSequence()
            onExitListener?.invoke()
        }
        return true
    }

    override fun onDetachedFromWindow() {
        soundPool.release()
        sprites.values.forEach { if (!it.isRecycled) it.recycle() }
        sprites.clear()
        super.onDetachedFromWindow()
    }
}
