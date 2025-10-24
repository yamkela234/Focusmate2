package com.example.focusmate.ui.onboarding

import android.app.TimePickerDialog
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.focusmate.databinding.ActivityAddTimetableItemBinding
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import java.util.*

class AddTimetableItemActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAddTimetableItemBinding
    private val auth by lazy { FirebaseAuth.getInstance() }
    private val db by lazy { FirebaseFirestore.getInstance() }

    private var startMinutes: Int? = null
    private var endMinutes: Int? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddTimetableItemBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupTimePickers()
        binding.btnSave.setOnClickListener { saveItem() }
    }

    private fun setupTimePickers() {
        binding.etStartTime.setOnClickListener {
            showTimePicker { h, m ->
                startMinutes = h * 60 + m
                binding.etStartTime.setText(String.format("%02d:%02d", h, m))
            }
        }

        binding.etEndTime.setOnClickListener {
            showTimePicker { h, m ->
                endMinutes = h * 60 + m
                binding.etEndTime.setText(String.format("%02d:%02d", h, m))
            }
        }
    }

    private fun showTimePicker(onPicked: (Int, Int) -> Unit) {
        val cal = Calendar.getInstance()
        TimePickerDialog(
            this,
            { _, h, m -> onPicked(h, m) },
            cal.get(Calendar.HOUR_OF_DAY),
            cal.get(Calendar.MINUTE),
            true
        ).show()
    }

    private fun saveItem() {
        val uid = auth.currentUser?.uid ?: return Toast.makeText(this, "Not signed in", Toast.LENGTH_SHORT).show()

        val title = binding.etTitle.text.toString().trim()
        val venue = binding.etVenue.text.toString().trim()
        val notes = binding.etNotes.text.toString().trim()
        val s = startMinutes
        val e = endMinutes

        if (title.isEmpty()) {
            binding.tilTitle.error = "Title required"
            return
        }

        if (s == null || e == null || e <= s) {
            Toast.makeText(this, "Invalid time range", Toast.LENGTH_SHORT).show()
            return
        }

        val selectedDay = binding.chipGroupDays.checkedChipId.let {
            findViewById<com.google.android.material.chip.Chip>(it)?.text.toString()
        }

        val repeatPattern = binding.chipGroupRepeat.checkedChipId.let {
            findViewById<com.google.android.material.chip.Chip>(it)?.text.toString()
        }

        val col = db.collection("users").document(uid).collection("timetable_items")
        val docRef = col.document()
        val payload = mapOf(
            "id" to docRef.id,
            "title" to title,
            "venue" to venue,
            "day" to selectedDay,
            "start_time" to s,
            "end_time" to e,
            "repeat_pattern" to repeatPattern,
            "notes" to notes,
            "created_at" to FieldValue.serverTimestamp(),
            "updated_at" to FieldValue.serverTimestamp()
        )

        binding.btnSave.isEnabled = false
        docRef.set(payload)
            .addOnSuccessListener {
                Toast.makeText(this, "Saved ✔", Toast.LENGTH_SHORT).show()
                finish()
            }
            .addOnFailureListener {
                binding.btnSave.isEnabled = true
                Toast.makeText(this, "Save failed: ${it.message}", Toast.LENGTH_LONG).show()
            }
    }
}
