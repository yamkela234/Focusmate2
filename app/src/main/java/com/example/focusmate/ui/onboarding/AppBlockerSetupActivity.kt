package com.example.focusmate.ui.onboarding

import android.app.AppOpsManager
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.example.focusmate.R
import com.example.focusmate.databinding.ActivityAppBlockerSetupBinding

class AppBlockerSetupActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAppBlockerSetupBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAppBlockerSetupBinding.inflate(layoutInflater)
        setContentView(binding.root)

        refreshPermissionUi()

        binding.btnOpenSettings.setOnClickListener {
            startActivity(Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS))
            Toast.makeText(
                this,
                "Scroll to find FocusMate and toggle Usage Access ON.",
                Toast.LENGTH_LONG
            ).show()
        }

        binding.btnContinue.setOnClickListener {
            setResult(RESULT_OK)
            finish()
        }
    }

    override fun onResume() {
        super.onResume()
        refreshPermissionUi()
    }

    private fun refreshPermissionUi() {
        val granted = hasUsageAccess()
        val pillColor: Int
        val pillText: String

        if (granted) {
            pillText = "Granted"
            pillColor = ContextCompat.getColor(this, android.R.color.holo_green_dark)
            binding.btnContinue.isEnabled = true
        } else {
            pillText = "Not granted"
            pillColor = ContextCompat.getColor(this, android.R.color.darker_gray)
            binding.btnContinue.isEnabled = false
        }

        binding.statusPill.text = pillText
        binding.statusPill.background.setTint(pillColor)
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
