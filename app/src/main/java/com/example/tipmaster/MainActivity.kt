package com.example.tipmaster

import android.animation.ArgbEvaluator
import android.animation.ValueAnimator
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.animation.DecelerateInterpolator
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.core.view.WindowCompat
import com.example.tipmaster.databinding.ActivityMainBinding
import kotlin.math.roundToInt

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private var previousTotalAmount = 0f
    private var currentTipPercent = 15f

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupEdgeToEdge()
        setupListeners()
        calculate()
    }

    private fun setupEdgeToEdge() {
        WindowCompat.setDecorFitsSystemWindows(window, false)
    }

    private fun setupListeners() {
        // Слушатель для поля ввода суммы чека
        binding.etBaseAmount.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {
                calculate()
            }
        })

        // Слушатель для поля ввода процента чаевых
        binding.etTipPercent.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {
                calculate()
            }
        })

        // Слушатель для Slider (количество человек)
        binding.sliderSplit.addOnChangeListener { _, value, _ ->
            binding.tvSplitLabel.text = "На сколько человек: ${value.roundToInt()}"
            calculate()
        }

        // Кнопка поделиться
        binding.fabShare.setOnClickListener {
            val shareText = """
                Посчитал чаевые через Tip Master!
                Сумма: ${binding.tvBaseAmountResult.text}
                Чаевые: ${binding.tvTipAmountResult.text}
                Итого с человека: ${binding.tvTotalAmount.text}
            """.trimIndent()

            val shareIntent = android.content.Intent(android.content.Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(android.content.Intent.EXTRA_TEXT, shareText)
            }
            startActivity(android.content.Intent.createChooser(shareIntent, "Поделиться"))
        }
    }

    private fun calculate() {
        val baseAmount = binding.etBaseAmount.text.toString().toDoubleOrNull() ?: 0.0
        val tipPercent = binding.etTipPercent.text.toString().toFloatOrNull() ?: 15f
        currentTipPercent = tipPercent

        val splitCount = binding.sliderSplit.value

        // Правильный расчет чаевых
        val tipAmount = baseAmount * tipPercent / 100
        val totalAmount = baseAmount + tipAmount
        val totalPerPerson = totalAmount / splitCount

        // Обновляем все поля с результатами
        updateResultFields(baseAmount, tipAmount, totalAmount, totalPerPerson)

        // Анимация цвета
        animateColor(tipPercent.toInt())
    }

    private fun updateResultFields(
        baseAmount: Double,
        tipAmount: Double,
        totalAmount: Double,
        totalPerPerson: Double
    ) {
        // Обновляем базовую сумму (без анимации)
        binding.tvBaseAmountResult.text = "%.2f ₽".format(baseAmount)

        // Обновляем сумму чаевых (без анимации)
        binding.tvTipAmountResult.text = "%.2f ₽".format(tipAmount)

        // Обновляем общую сумму (без анимации)
        binding.tvTotalAmountResult.text = "%.2f ₽".format(totalAmount)

        // Анимируем только итоговую сумму с человека
        animateText(binding.tvTotalAmount, previousTotalAmount, totalPerPerson.toFloat())

        previousTotalAmount = totalPerPerson.toFloat()
    }

    private fun animateColor(tipPercent: Int) {
        val colorSad = ContextCompat.getColor(this, R.color.md_theme_error)
        val colorNeutral = ContextCompat.getColor(this, R.color.md_theme_secondary)
        val colorHappy = ContextCompat.getColor(this, R.color.md_theme_primary)
        val colorGreen = ContextCompat.getColor(this, R.color.md_theme_light_green)
        val colorYellow = ContextCompat.getColor(this, R.color.md_theme_light_yellow)

        val currentColor = binding.iconHeader.imageTintList?.defaultColor ?: colorNeutral

        // Более плавное изменение цвета в зависимости от процента
        val targetColor = when {
            tipPercent < 10 -> colorSad
            tipPercent < 50 -> colorYellow
            tipPercent > 50 -> colorGreen
            else -> colorHappy
        }

        if (currentColor == targetColor) return

        val colorAnimation = ValueAnimator.ofObject(ArgbEvaluator(), currentColor, targetColor)
        colorAnimation.duration = 500

        colorAnimation.addUpdateListener { animator ->
            val animatedColor = animator.animatedValue as Int
            binding.iconHeader.setColorFilter(animatedColor)
        }
        colorAnimation.start()
    }

    private fun animateText(view: android.widget.TextView, startValue: Float, endValue: Float) {
        if (startValue == endValue) {
            view.text = "%.2f ₽".format(endValue)
            return
        }

        val animator = ValueAnimator.ofFloat(startValue, endValue)
        animator.duration = 500
        animator.interpolator = DecelerateInterpolator()

        animator.addUpdateListener { animation ->
            val value = animation.animatedValue as Float
            view.text = "%.2f ₽".format(value)
        }
        animator.start()
    }
}