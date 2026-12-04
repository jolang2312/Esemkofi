package com.example.esemcofee

import android.animation.AnimatorSet
import android.animation.ObjectAnimator
import android.content.res.ColorStateList
import android.graphics.Color
import android.os.Bundle
import android.view.animation.AccelerateDecelerateInterpolator
import androidx.appcompat.app.AppCompatActivity
import com.example.esemcofee.databinding.ActivityDetailScreenBinding
import com.google.android.material.button.MaterialButton

class DetailScreenActivity : AppCompatActivity() {
    private lateinit var binding: ActivityDetailScreenBinding
    private var currentAnimator: AnimatorSet? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityDetailScreenBinding.inflate(layoutInflater)
        setContentView(binding.root)


        updateButtonStyle(binding.idSmall)
        binding.imageView.scaleX = 0.8f
        binding.imageView.scaleY = 0.8f


        binding.idSmall.setOnClickListener {
            selectSize(binding.idSmall, 0.8f)
        }

        binding.idMedium.setOnClickListener {
            selectSize(binding.idMedium, 0.95f)
        }

        binding.idLarge.setOnClickListener {
            selectSize(binding.idLarge, 1.1f)
        }
    }

    private fun selectSize(selectedButton: MaterialButton, size: Float) {
        updateButtonStyle(selectedButton)
        rotateImage(size)
    }

    private fun updateButtonStyle(selectedButton: MaterialButton) {
        val activeGreen = Color.parseColor("#156545")
        val buttons = listOf(binding.idSmall, binding.idMedium, binding.idLarge)

        for (button in buttons) {
            val isSelected = button == selectedButton
            button.isChecked = isSelected

            if (isSelected) {
                button.backgroundTintList = ColorStateList.valueOf(activeGreen)
                button.setTextColor(Color.WHITE)
                button.strokeWidth = 0
            } else {
                button.backgroundTintList = ColorStateList.valueOf(Color.WHITE)
                button.setTextColor(activeGreen)
                button.strokeColor = ColorStateList.valueOf(activeGreen)
                button.strokeWidth = 3
            }
        }
    }

    private fun rotateImage(size: Float) {

        currentAnimator?.cancel()

        val scaleY = ObjectAnimator.ofFloat(binding.imageView, "scaleY", size)
        val scaleX = ObjectAnimator.ofFloat(binding.imageView, "scaleX", size)
        val rotation = ObjectAnimator.ofFloat(binding.imageView, "rotation", 0f, 360f)

        currentAnimator = AnimatorSet().apply {
            playTogether(scaleX, scaleY, rotation)
            duration = 500
            interpolator = AccelerateDecelerateInterpolator()
            start()
        }
    }
}