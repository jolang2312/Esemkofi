package com.example.esemcofee

import android.animation.ObjectAnimator
import android.os.Bundle
import android.util.Log
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.animation.addListener
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.esemcofee.databinding.ActivityMainBinding
import com.example.esemcofee.databinding.ActivitySpinnerBinding
import kotlin.math.log
import kotlin.random.Random

class SpinnerActivity : AppCompatActivity() {
    private lateinit var binding : ActivitySpinnerBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySpinnerBinding.inflate(layoutInflater)
        setContentView(binding.root)

        var lastangle = 0f

        binding.rolateWheel.setOnClickListener{
            binding.rolateNeedle.pivotX = binding.rolateNeedle.width / 2f
            binding.rolateNeedle.pivotY = binding.rolateNeedle.height.toFloat() -45

            val angle = Random.nextInt(360)+1
            val totalangle = lastangle + angle
            val amount = totalangle + 360f * 3

            val animator = ObjectAnimator.ofFloat(
                binding.rolateNeedle,"Rotation",amount
            )
            animator.duration = 3000

            animator.addListener(onEnd = { animator ->
                lastangle = amount

                val rotate = binding.rolateNeedle.rotation %360

                when (rotate) {
                    in 0f..<59f -> {
                        Log.d("needle", "+3000 token")
                    }

                    in 59f..<119f -> {
                        Log.d("needle", "Jackpot!")
                    }

                    in 119f..<179f -> {
                        Log.d("needle", "+2500 votoken")
                    }

                    in 179f..<239f -> {
                        Log.d("needle", "draw again")
                    }

                    in 239f..<299f -> {
                        Log.d("needle", "+1500 votoken")
                    }

                    in 299f..<359f -> {
                        Log.d("needle", "try again next time")
                    }
                }




                Log.d("needle",rotate.toString())

            })
            animator.start()
        }

    }
}