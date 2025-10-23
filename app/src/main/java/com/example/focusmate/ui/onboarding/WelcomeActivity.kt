package com.example.focusmate.ui.onboarding

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.focusmate.databinding.ActivityWelcomeBinding
import com.example.focusmate.ui.auth.LoginActivity
import com.example.focusmate.ui.auth.SignUpActivity

class WelcomeActivity : AppCompatActivity() {
    private lateinit var binding: ActivityWelcomeBinding
    private var busy = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityWelcomeBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnSignUp.setOnClickListener {
            if (busy) return@setOnClickListener
            busy = true
            binding.btnSignUp.isEnabled = false
            startActivity(Intent(this, SignUpActivity::class.java))
        }

        binding.btnLogin.setOnClickListener {
            if (busy) return@setOnClickListener
            busy = true
            binding.btnLogin.isEnabled = false
            startActivity(Intent(this, LoginActivity::class.java))
        }
    }

    override fun onResume() {
        super.onResume()
        // Re-enable after returning from Custom Tabs
        busy = false
        binding.btnSignUp.isEnabled = true
        binding.btnLogin.isEnabled = true
    }
}
