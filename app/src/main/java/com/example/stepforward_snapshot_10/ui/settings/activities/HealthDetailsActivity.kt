package com.example.stepforward_snapshot_10.ui.settings.activities

import android.os.Bundle
import android.widget.Button
import android.widget.ImageButton
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.stepforward_snapshot_10.R
import com.example.stepforward_snapshot_10.service.PreferencesManager
import com.google.android.material.textfield.TextInputEditText

class HealthDetailsActivity : AppCompatActivity() {

    private lateinit var preferencesManager: PreferencesManager

    private lateinit var firstNameInput: TextInputEditText
    private lateinit var lastNameInput: TextInputEditText
    private lateinit var ageInput: TextInputEditText
    private lateinit var weightInput: TextInputEditText
    private lateinit var heightInput: TextInputEditText
    private lateinit var bloodTypeInput: TextInputEditText
    private lateinit var saveButton: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_health_details)

        preferencesManager = PreferencesManager(this)

        firstNameInput = findViewById(R.id.edit_first_name)
        lastNameInput = findViewById(R.id.edit_last_name)
        ageInput = findViewById(R.id.edit_age)
        weightInput = findViewById(R.id.edit_weight)
        heightInput = findViewById(R.id.edit_height)
        bloodTypeInput = findViewById(R.id.edit_blood_type)
        saveButton = findViewById(R.id.btn_save_health)

        loadSavedData()

        saveButton.setOnClickListener {
            saveData()
        }

        // Change Button to ImageButton to match the actual view type
        findViewById<ImageButton>(R.id.back_button)?.setOnClickListener {
            finish()
        }
    }

    private fun loadSavedData() {
        firstNameInput.setText(preferencesManager.getFirstName())
        lastNameInput.setText(preferencesManager.getLastName())
        ageInput.setText(preferencesManager.getAge().takeIf { it > 0 }?.toString() ?: "")
        weightInput.setText(preferencesManager.getWeight().takeIf { it > 0f }?.toString() ?: "")
        heightInput.setText(preferencesManager.getHeight().takeIf { it > 0 }?.toString() ?: "")
        bloodTypeInput.setText(preferencesManager.getBloodType())
    }

    private fun saveData() {
        val firstName = firstNameInput.text?.toString()?.trim() ?: ""
        val lastName = lastNameInput.text?.toString()?.trim() ?: ""
        val age = ageInput.text?.toString()?.toIntOrNull() ?: -1
        val weight = weightInput.text?.toString()?.toFloatOrNull() ?: -1f
        val height = heightInput.text?.toString()?.toIntOrNull() ?: -1
        val bloodType = bloodTypeInput.text?.toString()?.trim() ?: ""

        if (firstName.isBlank() || lastName.isBlank() || age <= 0 || weight <= 0f || height <= 0 || bloodType.isBlank()) {
            Toast.makeText(this, "Please fill in all fields correctly.", Toast.LENGTH_SHORT).show()
            return
        }

        preferencesManager.setUserName(firstName, lastName)
        preferencesManager.setHealthDetails(height, weight, age, gender = "", bloodType = bloodType)

        Toast.makeText(this, "Health details saved successfully!", Toast.LENGTH_SHORT).show()
        finish()
    }
}