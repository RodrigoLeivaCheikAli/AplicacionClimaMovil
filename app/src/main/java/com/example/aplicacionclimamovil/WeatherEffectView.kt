package com.example.aplicacionclimamovil

import android.content.Context
import android.graphics.*
import android.util.AttributeSet
import android.view.View
import kotlin.random.Random

class WeatherEffectView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    private var effectType: EffectType = EffectType.NONE
    private val particles = mutableListOf<Particle>()
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private var isAnimating = false
    private var backgroundGradient: LinearGradient? = null

    enum class EffectType {
        NONE, RAIN, SNOW, CLOUDS, SUNNY, THUNDERSTORM, MIST, NIGHT_CLEAR
    }

    abstract class Particle(
        var x: Float,
        var y: Float,
        val speed: Float
    ) {
        abstract fun update(width: Int, height: Int)
        abstract fun draw(canvas: Canvas, paint: Paint)
        abstract fun isOutOfBounds(height: Int): Boolean
    }

    // Gota de lluvia mejorada
    class RainDrop(x: Float, y: Float, speed: Float) : Particle(x, y, speed) {
        private val length = Random.nextFloat() * 40 + 25
        private val thickness = Random.nextFloat() * 2 + 1

        override fun update(width: Int, height: Int) {
            y += speed
        }

        override fun draw(canvas: Canvas, paint: Paint) {
            paint.shader = LinearGradient(
                x, y, x, y + length,
                intArrayOf(
                    Color.argb(200, 150, 200, 255),
                    Color.argb(100, 150, 200, 255)
                ),
                null,
                Shader.TileMode.CLAMP
            )
            paint.strokeWidth = thickness
            paint.strokeCap = Paint.Cap.ROUND
            canvas.drawLine(x, y, x, y + length, paint)
            paint.shader = null
        }

        override fun isOutOfBounds(height: Int) = y > height
    }

    // Copo de nieve mejorado
    class SnowFlake(x: Float, y: Float, speed: Float) : Particle(x, y, speed) {
        private val size = Random.nextFloat() * 6 + 3
        private var swing = Random.nextFloat() * 2 - 1
        private var rotation = Random.nextFloat() * 360

        override fun update(width: Int, height: Int) {
            y += speed
            x += swing
            rotation += 2f
            swing += (Random.nextFloat() - 0.5f) * 0.5f
            swing = swing.coerceIn(-2f, 2f)
        }

        override fun draw(canvas: Canvas, paint: Paint) {
            paint.color = Color.WHITE
            paint.style = Paint.Style.FILL
            paint.setShadowLayer(8f, 0f, 0f, Color.argb(100, 200, 220, 255))
            canvas.drawCircle(x, y, size, paint)
            paint.clearShadowLayer()

            // Dibujar brazos del copo
            paint.strokeWidth = 1.5f
            for (i in 0 until 6) {
                val angle = Math.toRadians((rotation + i * 60).toDouble())
                val endX = x + Math.cos(angle).toFloat() * size * 1.5f
                val endY = y + Math.sin(angle).toFloat() * size * 1.5f
                canvas.drawLine(x, y, endX, endY, paint)
            }
        }

        override fun isOutOfBounds(height: Int) = y > height
    }

    // Nube mejorada con volumen
    class Cloud(x: Float, y: Float, speed: Float) : Particle(x, y, speed) {
        private val cloudWidth = Random.nextFloat() * 200 + 150
        private val cloudHeight = cloudWidth * 0.5f
        private val alpha = Random.nextInt(80, 150)
        private val isDark = Random.nextBoolean()

        override fun update(width: Int, height: Int) {
            x += speed
            if (x > width + cloudWidth) x = -cloudWidth
        }

        override fun draw(canvas: Canvas, paint: Paint) {
            val baseColor = if (isDark) 150 else 220
            paint.color = Color.argb(alpha, baseColor, baseColor, baseColor)
            paint.style = Paint.Style.FILL
            paint.setShadowLayer(15f, 0f, 5f, Color.argb(50, 0, 0, 0))

            val cx = x + cloudWidth / 2
            val cy = y

            // Múltiples círculos para dar volumen
            canvas.drawCircle(cx - cloudWidth * 0.35f, cy + cloudHeight * 0.1f, cloudHeight * 0.45f, paint)
            canvas.drawCircle(cx - cloudWidth * 0.15f, cy - cloudHeight * 0.1f, cloudHeight * 0.55f, paint)
            canvas.drawCircle(cx + cloudWidth * 0.1f, cy, cloudHeight * 0.5f, paint)
            canvas.drawCircle(cx + cloudWidth * 0.3f, cy + cloudHeight * 0.15f, cloudHeight * 0.4f, paint)

            paint.clearShadowLayer()
        }

        override fun isOutOfBounds(height: Int) = false
    }

    // Rayo de sol mejorado
    class SunRay(x: Float, y: Float, speed: Float, private val angle: Float) : Particle(x, y, speed) {
        private var alpha = Random.nextInt(30, 70)
        private var growing = true
        private val maxAlpha = Random.nextInt(80, 120)
        private val minAlpha = Random.nextInt(20, 50)

        override fun update(width: Int, height: Int) {
            if (growing) {
                alpha += 2
                if (alpha >= maxAlpha) growing = false
            } else {
                alpha -= 2
                if (alpha <= minAlpha) growing = true
            }
        }

        override fun draw(canvas: Canvas, paint: Paint) {
            paint.strokeWidth = 6f
            paint.strokeCap = Paint.Cap.ROUND

            val endX = x + Math.cos(Math.toRadians(angle.toDouble())).toFloat() * 180
            val endY = y + Math.sin(Math.toRadians(angle.toDouble())).toFloat() * 180

            paint.shader = LinearGradient(
                x, y, endX, endY,
                intArrayOf(
                    Color.argb(alpha, 255, 220, 80),
                    Color.argb(0, 255, 220, 80)
                ),
                null,
                Shader.TileMode.CLAMP
            )

            canvas.drawLine(x, y, endX, endY, paint)
            paint.shader = null
        }

        override fun isOutOfBounds(height: Int) = false
    }

    // Relámpago
    class Lightning(x: Float, y: Float, speed: Float) : Particle(x, y, speed) {
        private var lifetime = Random.nextInt(3, 8)
        private val segments = mutableListOf<Pair<Float, Float>>()

        init {
            var currentX = x
            var currentY = y
            repeat(Random.nextInt(5, 10)) {
                val nextX = currentX + Random.nextFloat() * 60 - 30
                val nextY = currentY + Random.nextFloat() * 80 + 40
                segments.add(Pair(currentX, currentY))
                segments.add(Pair(nextX, nextY))
                currentX = nextX
                currentY = nextY
            }
        }

        override fun update(width: Int, height: Int) {
            lifetime--
        }

        override fun draw(canvas: Canvas, paint: Paint) {
            if (lifetime > 0) {
                paint.color = Color.WHITE
                paint.strokeWidth = 4f
                paint.setShadowLayer(20f, 0f, 0f, Color.argb(200, 150, 200, 255))

                for (i in 0 until segments.size - 1 step 2) {
                    canvas.drawLine(
                        segments[i].first, segments[i].second,
                        segments[i + 1].first, segments[i + 1].second,
                        paint
                    )
                }

                paint.clearShadowLayer()
            }
        }

        override fun isOutOfBounds(height: Int) = lifetime <= 0
    }

    // Niebla
    class MistParticle(x: Float, y: Float, speed: Float) : Particle(x, y, speed) {
        private val size = Random.nextFloat() * 300 + 200
        private var alpha = Random.nextInt(20, 50)
        private var growing = Random.nextBoolean()

        override fun update(width: Int, height: Int) {
            x += speed
            if (x > width + size) x = -size

            if (growing) {
                alpha++
                if (alpha >= 50) growing = false
            } else {
                alpha--
                if (alpha <= 20) growing = true
            }
        }

        override fun draw(canvas: Canvas, paint: Paint) {
            paint.shader = RadialGradient(
                x, y, size,
                intArrayOf(
                    Color.argb(alpha, 200, 200, 200),
                    Color.argb(0, 200, 200, 200)
                ),
                null,
                Shader.TileMode.CLAMP
            )
            paint.style = Paint.Style.FILL
            canvas.drawCircle(x, y, size, paint)
            paint.shader = null
        }

        override fun isOutOfBounds(height: Int) = false
    }

    // Estrella
    class Star(x: Float, y: Float, speed: Float) : Particle(x, y, speed) {
        private var alpha = Random.nextInt(100, 255)
        private var growing = Random.nextBoolean()
        private val size = Random.nextFloat() * 3 + 2

        override fun update(width: Int, height: Int) {
            if (growing) {
                alpha += 3
                if (alpha >= 255) growing = false
            } else {
                alpha -= 3
                if (alpha <= 100) growing = true
            }
        }

        override fun draw(canvas: Canvas, paint: Paint) {
            paint.color = Color.argb(alpha, 255, 255, 200)
            paint.style = Paint.Style.FILL
            paint.setShadowLayer(8f, 0f, 0f, Color.argb(alpha, 255, 255, 150))
            canvas.drawCircle(x, y, size, paint)
            paint.clearShadowLayer()
        }

        override fun isOutOfBounds(height: Int) = false
    }

    fun setEffect(type: EffectType) {
        effectType = type
        particles.clear()
        isAnimating = type != EffectType.NONE

        when (type) {
            EffectType.RAIN -> {
                createCloudParticles(3)
                createRainParticles()
            }
            EffectType.SNOW -> createSnowParticles()
            EffectType.CLOUDS -> createCloudParticles(6)
            EffectType.SUNNY -> createSunRays()
            EffectType.THUNDERSTORM -> {
                createCloudParticles(4)
                createRainParticles()
            }
            EffectType.MIST -> createMistParticles()
            EffectType.NIGHT_CLEAR -> createStars()
            EffectType.NONE -> {}
        }

        if (isAnimating) {
            invalidate()
        }
    }

    private fun createRainParticles() {
        repeat(120) {
            particles.add(
                RainDrop(
                    Random.nextFloat() * width,
                    Random.nextFloat() * height,
                    Random.nextFloat() * 25 + 20
                )
            )
        }
    }

    private fun createSnowParticles() {
        repeat(60) {
            particles.add(
                SnowFlake(
                    Random.nextFloat() * width,
                    Random.nextFloat() * height,
                    Random.nextFloat() * 2 + 0.5f
                )
            )
        }
    }

    private fun createCloudParticles(count: Int = 5) {
        repeat(count) {
            particles.add(
                Cloud(
                    Random.nextFloat() * width,
                    Random.nextFloat() * height * 0.4f,
                    Random.nextFloat() * 0.3f + 0.1f
                )
            )
        }
    }

    private fun createSunRays() {
        val centerX = width / 2f
        val centerY = height * 0.15f

        for (i in 0 until 12) {
            val angle = i * 30f
            particles.add(SunRay(centerX, centerY, 0f, angle))
        }
    }

    private fun createMistParticles() {
        repeat(8) {
            particles.add(
                MistParticle(
                    Random.nextFloat() * width,
                    Random.nextFloat() * height,
                    Random.nextFloat() * 0.2f + 0.05f
                )
            )
        }
    }

    private fun createStars() {
        repeat(80) {
            particles.add(
                Star(
                    Random.nextFloat() * width,
                    Random.nextFloat() * height * 0.7f,
                    0f
                )
            )
        }
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        if (!isAnimating) return

        // Dibujar partículas
        particles.forEach { particle ->
            particle.update(width, height)
            particle.draw(canvas, paint)
        }

        // Gestionar partículas según el tipo
        particles.removeAll { it.isOutOfBounds(height) }

        when (effectType) {
            EffectType.RAIN -> {
                while (particles.filterIsInstance<RainDrop>().size < 120) {
                    particles.add(
                        RainDrop(
                            Random.nextFloat() * width,
                            -50f,
                            Random.nextFloat() * 25 + 20
                        )
                    )
                }
            }
            EffectType.SNOW -> {
                while (particles.filterIsInstance<SnowFlake>().size < 60) {
                    particles.add(
                        SnowFlake(
                            Random.nextFloat() * width,
                            -50f,
                            Random.nextFloat() * 2 + 0.5f
                        )
                    )
                }
            }
            EffectType.THUNDERSTORM -> {
                while (particles.filterIsInstance<RainDrop>().size < 120) {
                    particles.add(
                        RainDrop(
                            Random.nextFloat() * width,
                            -50f,
                            Random.nextFloat() * 25 + 20
                        )
                    )
                }
                // Relámpagos aleatorios
                if (Random.nextFloat() < 0.01f) {
                    particles.add(
                        Lightning(
                            Random.nextFloat() * width,
                            0f,
                            0f
                        )
                    )
                }
            }
            else -> {}
        }

        invalidate()
    }

    fun stopEffect() {
        isAnimating = false
        particles.clear()
        invalidate()
    }
}