package com.ds.spinit.ui

import android.animation.ValueAnimator
import android.os.Bundle
import android.view.animation.DecelerateInterpolator
import android.widget.Toast
import androidx.activity.addCallback
import androidx.appcompat.app.AppCompatActivity
import com.ds.spinit.databinding.ActivityMainBinding
import kotlin.random.Random
class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding
    private val choices = mutableListOf<String>()
    private var isSpinning = false
    private var backPressedTime: Long = 0
    private lateinit var toast: Toast

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        onBackPressedDispatcher.addCallback(this) {
            if (backPressedTime + 2000 > System.currentTimeMillis()) {
                toast.cancel()
                moveTaskToBack(true) // or finish() if you want to actually exit
            } else {
                toast = Toast.makeText(baseContext, "Press back again to exit", Toast.LENGTH_SHORT)
                toast.show()
                backPressedTime = System.currentTimeMillis()
            }
        }

        setupListeners()
    }

    private fun addChoice() {
        val choice = binding.etChoice.text.toString().trim()
        if (choice.isNotEmpty()) {
            choices.add(choice)
            binding.etChoice.text?.clear()
            updateChoicesList()
            binding.wheelView.setChoices(choices)
            Toast.makeText(this, "Added: $choice", Toast.LENGTH_SHORT).show()
        }
    }

    private fun setupListeners() {
        binding.btnAdd.setOnClickListener {
            addChoice()
        }

        binding.etChoice.setOnEditorActionListener { _, _, _ ->
            addChoice()
            true
        }

        binding.btnSpin.setOnClickListener {
            if (choices.isEmpty()) {
                Toast.makeText(this, "Add at least one choice first!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            if (!isSpinning) {
                spinWheel()
            }
        }

        binding.btnClear.setOnClickListener {
            choices.clear()
            updateChoicesList()
            binding.wheelView.setChoices(choices)
            binding.tvResult.text = ""
        }
    }

    private fun updateChoicesList() {
        binding.tvChoicesList.text = if (choices.isEmpty()) {
            "No choices yet"
        } else {
            choices.joinToString("\n") { "• $it" }
        }
    }

    private fun spinWheel() {
        isSpinning = true
        binding.btnSpin.isEnabled = false
        binding.tvResult.text = ""

        val targetIndex = Random.nextInt(choices.size)
        val degreesPerSection = 360f / choices.size
        val targetDegrees = 360f - (targetIndex * degreesPerSection + degreesPerSection / 2)
        val spinDuration = 3000L
        val totalRotation = 360f * 5 + targetDegrees

        val animator = ValueAnimator.ofFloat(0f, totalRotation)
        animator.duration = spinDuration
        animator.interpolator = DecelerateInterpolator(2f)

        animator.addUpdateListener { animation ->
            val value = animation.animatedValue as Float
            binding.wheelView.setRotation(value % 360f)
        }

        animator.doOnEnd {
            isSpinning = false
            binding.btnSpin.isEnabled = true
            binding.tvResult.text = "${choices[targetIndex]}"
        }

        animator.start()
    }
}

private fun ValueAnimator.doOnEnd(action: () -> Unit) {
    addListener(object : android.animation.Animator.AnimatorListener {
        override fun onAnimationEnd(animation: android.animation.Animator) = action()
        override fun onAnimationStart(animation: android.animation.Animator) {}
        override fun onAnimationCancel(animation: android.animation.Animator) {}
        override fun onAnimationRepeat(animation: android.animation.Animator) {}
    })
}