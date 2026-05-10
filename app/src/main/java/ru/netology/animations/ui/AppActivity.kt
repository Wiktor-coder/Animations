package ru.netology.animations.ui

import android.animation.AnimatorSet
import android.animation.ObjectAnimator
import android.animation.PropertyValuesHolder
import android.os.Bundle
import android.view.View
import android.view.animation.AnimationUtils
import android.widget.Button
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import ru.netology.animations.R
import ru.netology.animations.databinding.ActivityAppBinding

class AppActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAppBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        binding = ActivityAppBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // Настройка данных для StatsView
        val view = binding.stats
        view.data = listOf(
            0.30F,
            0.25F,
            0.25F,
            0.20F,
        )

        // Настройка кнопок
        setupButtons(view)
    }

    private fun setupButtons(view: StatsView) {
        // 1. Translate Animation
        findViewById<Button>(R.id.btnTranslate).setOnClickListener {
            val animation = AnimationUtils.loadAnimation(this, R.anim.translate_animation)
            view.startAnimation(animation)
            updateLabel("Translate Animation")
        }

        // 2. Alpha Animation
        findViewById<Button>(R.id.btnAlpha).setOnClickListener {
            val animation = AnimationUtils.loadAnimation(this, R.anim.alpha_animation)
            view.startAnimation(animation)
            updateLabel("Alpha Animation")
        }

        // 3. Scale Animation
        findViewById<Button>(R.id.btnScale).setOnClickListener {
            val animation = AnimationUtils.loadAnimation(this, R.anim.scale_animation)
            view.startAnimation(animation)
            updateLabel("Scale Animation")
        }

        // 4. Rotate Animation (простейший вариант)
        findViewById<Button>(R.id.btnRotate).setOnClickListener {
            // Вариант 1: XML анимация
            val animation = AnimationUtils.loadAnimation(this, R.anim.view_animation)
            view.startAnimation(animation)
            updateLabel("Rotate Animation")

            // Вариант 2: Property Animation
            /*
            ObjectAnimator.ofFloat(view, View.ROTATION, 0f, 360f).apply {
                duration = 1500
                repeatCount = 2
                repeatMode = ObjectAnimator.REVERSE
                start()
            }
            updateLabel("Rotate Property Animation")
            */
        }

        // 5. Combined Set (translate + alpha + scale)
        findViewById<Button>(R.id.btnCombined).setOnClickListener {
            val animation = AnimationUtils.loadAnimation(this, R.anim.combined_set)
            view.startAnimation(animation)
            updateLabel("Combined Animations")
        }

        // 6. Property Animation: ObjectAnimator
        findViewById<Button>(R.id.btnProperty).setOnClickListener {
            // Анимация прозрачности и поворота через ObjectAnimator
            val alpha = ObjectAnimator.ofFloat(view, View.ALPHA, 1f, 0.3f, 1f)
            val rotation = ObjectAnimator.ofFloat(view, View.ROTATION, 0f, 720f)

            AnimatorSet().apply {
                playTogether(alpha, rotation)
                duration = 1500
                start()
            }
            updateLabel("ObjectAnimator Property Animation")
        }

        // 7. ViewPropertyAnimator (самый простой способ)
        findViewById<Button>(R.id.btnViewProperty).setOnClickListener {
            view.animate()
                .translationX(100f)
                .translationY(100f)
                .scaleX(1.5f)
                .scaleY(1.5f)
                .alpha(0.5f)
                .rotation(360f)
                .setDuration(1000)
                .withEndAction {
                    view.animate()
                        .translationX(0f)
                        .translationY(0f)
                        .scaleX(1f)
                        .scaleY(1f)
                        .alpha(1f)
                        .rotation(0f)
                        .setDuration(500)
                        .start()
                }
                .start()
            updateLabel("ViewPropertyAnimator")
        }

        // 8. AnimatorSet сложная комбинация
        findViewById<Button>(R.id.btnAnimatorSet).setOnClickListener {
            val scaleX = PropertyValuesHolder.ofFloat(View.SCALE_X, 1f, 1.5f, 1f)
            val scaleY = PropertyValuesHolder.ofFloat(View.SCALE_Y, 1f, 1.5f, 1f)
            val scale = ObjectAnimator.ofPropertyValuesHolder(view, scaleX, scaleY)

            val translate = ObjectAnimator.ofFloat(view, View.TRANSLATION_Y, 0f, -200f, 0f)
            val alpha = ObjectAnimator.ofFloat(view, View.ALPHA, 1f, 0.5f, 1f)

            AnimatorSet().apply {
                play(scale).with(alpha)
                play(translate).after(scale)
                duration = 1000
                start()
            }
            updateLabel("Complex AnimatorSet")
        }

        // 9. Reset - возвращаем исходное состояние
        findViewById<Button>(R.id.btnReset).setOnClickListener {
            view.clearAnimation()
            view.animate().cancel()
            view.alpha = 1f
            view.translationX = 0f
            view.translationY = 0f
            view.scaleX = 1f
            view.scaleY = 1f
            view.rotation = 0f
            updateLabel("Reset to original state")
        }
    }

    private fun updateLabel(text: String) {
        binding.label.text = text
        // Очищаем текст через 2 секунды
        binding.label.postDelayed({
            if (binding.label.text == text) {
                binding.label.text = "Ready"
            }
        }, 2000)
    }
}