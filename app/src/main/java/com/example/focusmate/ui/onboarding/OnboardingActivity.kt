package com.example.focusmate.ui.onboarding

import android.content.Intent
import android.os.Bundle
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import com.example.focusmate.ui.main.MainActivity
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class OnboardingActivity : AppCompatActivity() {

    private val auth by lazy { FirebaseAuth.getInstance() }
    private val db by lazy { FirebaseFirestore.getInstance() }

    // STEP 1: Add Timetable Item
    private val addTimetableLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { launchTimetable() }

    // STEP 2: Timetable overview
    private val timetableLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { launchGoals() }

    // STEP 3: Add Goals
    private val addGoalsLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { launchAppBlockerSetup() }

    // STEP 4: App blocker setup (permissions & selection)
    private val appBlockerLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { markCompletedAndGoMain() }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // You can show a minimal splash here if you want
        launchAddTimetable()
    }

    private fun launchAddTimetable() {
        addTimetableLauncher.launch(Intent(this, AddTimetableItemActivity::class.java))
    }

    private fun launchTimetable() {
        timetableLauncher.launch(Intent(this, TimetableActivity::class.java))
    }

    private fun launchGoals() {
        addGoalsLauncher.launch(Intent(this, AddGoalsActivity::class.java))
    }

    private fun launchAppBlockerSetup() {
        appBlockerLauncher.launch(Intent(this, AppBlockerSetupActivity::class.java))
    }

    private fun markCompletedAndGoMain() {
        val uid = auth.currentUser?.uid
        if (uid == null) {
            goMain()
            return
        }

        db.collection("users").document(uid)
            .update(
                mapOf(
                    "onboarding_completed" to true,
                    "updated_at" to Timestamp.now()
                )
            )
            .addOnCompleteListener { goMain() }
    }

    private fun goMain() {
        startActivity(
            Intent(this, MainActivity::class.java)
                .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK)
        )
        finish()
    }
}
