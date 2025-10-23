package com.example.focusmate.ui.auth

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.focusmate.databinding.ActivitySignupBinding
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class SignUpActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySignupBinding
    private val auth by lazy { FirebaseAuth.getInstance() }
    private val db   by lazy { FirebaseFirestore.getInstance() }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySignupBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnSignUpSubmit.setOnClickListener { onSignUpClicked() }

        binding.tvToLogin.setOnClickListener {
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
        }
        binding.tvBack.setOnClickListener { finish() }
    }

    private fun onSignUpClicked() {
        val first = binding.etFirst.text?.toString()?.trim().orEmpty()
        val last  = binding.etLast.text?.toString()?.trim().orEmpty()
        val email = binding.etEmail.text?.toString()?.trim().orEmpty()
        val pass  = binding.etPassword.text?.toString()?.trim().orEmpty()

        // If your layout has a "Confirm Password" field (etConfirm), enforce match.
        val confirm = runCatching { binding.etConfirm.text?.toString()?.trim() }.getOrNull()

        // Basic validation
        when {
            first.isEmpty() -> { toast("Enter first name"); return }
            last.isEmpty()  -> { toast("Enter surname"); return }
            email.isEmpty() -> { toast("Enter email"); return }
            pass.length < 6 -> { toast("Password must be at least 6 characters"); return }
            confirm != null && confirm != pass -> { toast("Passwords do not match"); return }
        }

        binding.btnSignUpSubmit.isEnabled = false

        auth.createUserWithEmailAndPassword(email, pass)
            .addOnCompleteListener { task ->
                if (!task.isSuccessful) {
                    toast("Sign up failed: ${task.exception?.localizedMessage}")
                    binding.btnSignUpSubmit.isEnabled = true
                    return@addOnCompleteListener
                }

                val user = auth.currentUser
                user?.sendEmailVerification()

                val uid = user?.uid
                if (uid == null) {
                    toast("No user id; please try again.")
                    binding.btnSignUpSubmit.isEnabled = true
                    return@addOnCompleteListener
                }

                val now = Timestamp.now()
                val userDoc = mapOf(
                    "first" to first,
                    "last"  to last,
                    "email" to email,
                    "created_at" to now,
                    "updated_at" to now,
                    "onboarding_completed" to false
                )

                db.collection("users").document(uid).set(userDoc)
                    .addOnSuccessListener {
                        toast("Account created. Please verify your email to continue.")
                        startActivity(Intent(this, LoginActivity::class.java))
                        finish()
                    }
                    .addOnFailureListener {
                        toast("Profile save failed: ${it.localizedMessage}")
                    }
                    .addOnCompleteListener {
                        binding.btnSignUpSubmit.isEnabled = true
                    }
            }
    }

    private fun toast(msg: String) =
        Toast.makeText(this, msg, Toast.LENGTH_LONG).show()
}
