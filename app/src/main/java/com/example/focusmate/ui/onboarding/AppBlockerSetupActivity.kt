package com.example.focusmate.ui.onboarding

import android.app.AppOpsManager
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.focusmate.databinding.ActivityAppBlockerSetupBinding

class AppBlockerSetupActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAppBlockerSetupBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAppBlockerSetupBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Initial UI state
        refreshPermissionUi()

        binding.btnOpenSettings.setOnClickListener {
            // Opens the system screen where the user grants Usage Access
            startActivity(Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS))
            Toast.makeText(this, "Find \"FocusMate\" and grant Usage Access.", Toast.LENGTH_LONG).show()
        }

        binding.btnContinue.setOnClickListener {
            // Only enabled when permission is granted
            setResult(RESULT_OK)
            finish()
        }
    }

    override fun onResume() {
        super.onResume()
        // When coming back from Settings, update UI
        refreshPermissionUi()
    }

    private fun refreshPermissionUi() {
        val granted = hasUsageAccess()
        if (granted) {
            binding.statusPill.text = "Granted"
            binding.statusPill.setBackgroundColor(getColor(android.R.color.holo_green_dark))
            binding.btnContinue.isEnabled = true
        } else {
            binding.statusPill.text = "Not granted"
            binding.statusPill.setBackgroundColor(getColor(android.R.color.darker_gray))
            binding.btnContinue.isEnabled = false
        }
    }

    private fun hasUsageAccess(): Boolean {
        val appOps = getSystemService(Context.APP_OPS_SERVICE) as AppOpsManager
        val mode = appOps.checkOpNoThrow(
            AppOpsManager.OPSTR_GET_USAGE_STATS,
            android.os.Process.myUid(),
            packageName
        )
        return mode == AppOpsManager.MODE_ALLOWED
    }
}
