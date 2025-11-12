package com.example.aplicacionclimamovil

import android.content.Intent
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.animation.ValueAnimator
import android.animation.ArgbEvaluator
import androidx.activity.ComponentActivity
import androidx.lifecycle.lifecycleScope
import com.example.aplicacionclimamovil.databinding.ActivityLoadingBinding
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class LoadingActivity : ComponentActivity() {

    private lateinit var binding: ActivityLoadingBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLoadingBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Menos arriba → ajusta la posición del efecto
        binding.weatherEffectView.translationY = 120f

        // Efecto inicial
        binding.weatherEffectView.setEffect(WeatherEffectView.EffectType.THUNDERSTORM)

        // Fondo animado cíclico
        animateCyclingBackground()

        // Fade in del título y subtítulo
        binding.appTitle.animate().alpha(1f).setDuration(1500).start()
        binding.subText.animate().alpha(1f).setDuration(2000).setStartDelay(800).start()

        lifecycleScope.launch {
            delay(3500)
            goToMain()
        }
    }

    /** Fondo animado continuo **/
    private fun animateCyclingBackground() {
        val colorSets = listOf(
            intArrayOf(Color.parseColor("#1B2735"), Color.parseColor("#090A0F")), // Tormenta
            intArrayOf(Color.parseColor("#536976"), Color.parseColor("#798EA4")), // Lluvia
            intArrayOf(Color.parseColor("#56CCF2"), Color.parseColor("#2F80ED")), // Despejado
            intArrayOf(Color.parseColor("#7B8FA3"), Color.parseColor("#A8B8C8"))  // Nublado
        )

        lifecycleScope.launch {
            while (true) {
                for (i in colorSets.indices) {
                    val (startTop, startBottom) = colorSets[i]
                    val (endTop, endBottom) = colorSets[(i + 1) % colorSets.size]

                    val animator = ValueAnimator.ofFloat(0f, 1f)
                    animator.duration = 2500L

                    animator.addUpdateListener { v ->
                        val p = v.animatedValue as Float
                        val top = ArgbEvaluator().evaluate(p, startTop, endTop) as Int
                        val bottom = ArgbEvaluator().evaluate(p, startBottom, endBottom) as Int

                        val gradient = GradientDrawable(
                            GradientDrawable.Orientation.TOP_BOTTOM,
                            intArrayOf(top, bottom)
                        )
                        binding.root.background = gradient
                    }

                    animator.start()
                    delay(2500L)
                }
            }
        }
    }

    private fun goToMain() {
        startActivity(Intent(this, MainActivity::class.java))
        finish()
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
    }
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)

        if (requestCode == 100 && resultCode == RESULT_OK) {
            // Ahora sí cerrar loading y pasar normal a Main
            startActivity(Intent(this, MainActivity::class.java))
            finish()
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
        }
    }

}
