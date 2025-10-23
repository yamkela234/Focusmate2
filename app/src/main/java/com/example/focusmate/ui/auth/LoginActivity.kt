package com.example.focusmate.ui.auth

import android.content.Intent
import android.os.Bundle
import android.text.Html
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.example.focusmate.databinding.ActivityLoginBinding
import com.example.focusmate.ui.main.MainActivity
import com.example.focusmate.ui.onboarding.OnboardingActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding
    private val auth by lazy { FirebaseAuth.getInstance() }
    private val db   by lazy { FirebaseFirestore.getInstance() }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Make "Forgot password?" look like a hyperlink
        binding.tvForgotPassword.text =
            Html.fromHtml("<u>Forgot password?</u>", Html.FROM_HTML_MODE_LEGACY)

        // Login
        binding.btnLoginSubmit.setOnClickListener {
            val email = binding.etEmail.text?.toString()?.trim().orEmpty()
            val pass  = binding.etPassword.text?.toString()?.trim().orEmpty()

            if (email.isEmpty() || pass.isEmpty()) {
                Toast.makeText(this, "Enter email and password", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            binding.btnLoginSubmit.isEnabled = false

            auth.signInWithEmailAndPassword(email, pass)
                .addOnCompleteListener { task ->
                    binding.btnLoginSubmit.isEnabled = true

                    if (!task.isSuccessful) {
                        Toast.makeText(
                            this,
                            "Login failed: ${task.exception?.message}",
                            Toast.LENGTH_LONG
                        ).show()
                        return@addOnCompleteListener
                    }

                    val user = auth.currentUser
                    if (user?.isEmailVerified == true) {
                        // ✅ Route based on onboarding flag
                        routeAfterAuth()
                    } else {
                        // ❌ Email not verified
                        showVerifyDialog()
                    }
                }
        }

        // Forgot Password (hyperlink)
        binding.tvForgotPassword.setOnClickListener { showForgotPasswordDialog() }

        // Go to Sign Up
        binding.tvToSignUp.setOnClickListener {
            startActivity(Intent(this, SignUpActivity::class.java))
            finish()
        }

        // Back button
        binding.tvBack.setOnClickListener { finish() }
    }

    // Auto-login if user already verified (also respects onboarding flag)
    override fun onStart() {
        super.onStart()
        val user = auth.currentUser
        if (user != null && user.isEmailVerified) {
            routeAfterAuth()
        }
    }

    /** Reads Firestore flag `onboarding_completed` and routes accordingly. */
    private fun routeAfterAuth() {
        val uid = auth.currentUser?.uid ?: run {
            goMain() // fallback
            return
        }

        db.collection("users").document(uid)
            .get()
            .addOnSuccessListener { snap ->
                val completed = snap.getBoolean("onboarding_completed") ?: false
                if (completed) {
                    goMain()
                } else {
                    startActivity(
                        Intent(this, OnboardingActivity::class.java)
                            .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK)
                    )
                    finish()
                }
            }
            .addOnFailureListener {
                // If anything fails, be safe and send to onboarding
                startActivity(
                    Intent(this, OnboardingActivity::class.java)
                        .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK)
                )
                finish()
            }
    }

    private fun goMain() {
        startActivity(
            Intent(this, MainActivity::class.java)
                .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK)
        )
        finish()
    }

    // Show verification reminder
    private fun showVerifyDialog() {
        val user = auth.currentUser
        AlertDialog.Builder(this)
            .setTitle("Email not verified")
            .setMessage("Please verify your email to continue. Would you like us to resend the verification email?")
            .setPositiveButton("Resend") { d, _ ->
                user?.sendEmailVerification()
                    ?.addOnSuccessListener {
                        Toast.makeText(this, "Verification email sent.", Toast.LENGTH_LONG).show()
                    }
                    ?.addOnFailureListener {
                        Toast.makeText(this, "Failed to send: ${it.message}", Toast.LENGTH_LONG).show()
                    }
                d.dismiss()
            }
            .setNegativeButton("OK") { d, _ -> d.dismiss() }
            .show()
    }

    // Forgot Password dialog
    private fun showForgotPasswordDialog() {
        val input = EditText(this).apply { hint = "Enter your email" }

        AlertDialog.Builder(this)
            .setTitle("Reset Password")
            .setMessage("Enter your email to receive a password reset link.")
            .setView(input)
            .setPositiveButton("Send") { dialog, _ ->
                val email = input.text.toString().trim()
                if (email.isNotEmpty()) {
                    auth.sendPasswordResetEmail(email)
                        .addOnSuccessListener {
                            Toast.makeText(this, "Reset link sent to $email", Toast.LENGTH_LONG).show()
                        }
                        .addOnFailureListener {
                            Toast.makeText(this, "Failed to send reset link: ${it.message}", Toast.LENGTH_LONG).show()
                        }
                } else {
                    Toast.makeText(this, "Please enter your email", Toast.LENGTH_SHORT).show()
                }
                dialog.dismiss()
            }
            .setNegativeButton("Cancel") { d, _ -> d.dismiss() }
            .show()
    }
}
