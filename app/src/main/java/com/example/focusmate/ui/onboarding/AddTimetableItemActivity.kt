package com.example.focusmate.ui.onboarding

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.focusmate.databinding.StubScreenBinding

class AddTimetableItemActivity : AppCompatActivity() {
    private lateinit var binding: StubScreenBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = StubScreenBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.textTitle.text = "Add Timetable Item"
        binding.btnNext.setOnClickListener { setResult(RESULT_OK); finish() }
    }
}
