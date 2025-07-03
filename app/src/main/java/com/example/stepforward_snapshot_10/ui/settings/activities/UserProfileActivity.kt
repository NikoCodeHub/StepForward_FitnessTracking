package com.example.stepforward_snapshot_10.ui.settings.activities

import android.os.Bundle
import android.widget.Button
import android.widget.ImageButton
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.stepforward_snapshot_10.R
import com.example.stepforward_snapshot_10.controller.IUserPreferenceController
import com.example.stepforward_snapshot_10.controller.UserPreferenceController
import com.google.android.material.textfield.TextInputEditText

class UserProfileActivity : AppCompatActivity() {

    private lateinit var settingsController: IUserPreferenceController

    private lateinit var firstNameInput: TextInputEditText
    private lateinit var lastNameInput: TextInputEditText
    private lateinit var ageInput: TextInputEditText
    private lateinit var weightInput: TextInputEditText
    private lateinit var heightInput: TextInputEditText
    private lateinit var bloodTypeInput: TextInputEditText
    private lateinit var saveButton: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        if (supportActionBar != null) {
            supportActionBar?.hide()
        }

        setContentView(R.layout.activity_health_details)

        // Verwende Interface für lose Kopplung
        settingsController = UserPreferenceController(this)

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

        findViewById<ImageButton>(R.id.back_button)?.setOnClickListener {
            finish()
        }
    }

    private fun loadSavedData() {
        firstNameInput.setText(settingsController.getFirstName())
        lastNameInput.setText(settingsController.getLastName())

        val age = settingsController.getAge()
        ageInput.setText(if (age > 0) age.toString() else "")

        val weight = settingsController.getWeight()
        weightInput.setText(if (weight > 0f) weight.toString() else "")

        val height = settingsController.getHeight()
        heightInput.setText(if (height > 0) height.toString() else "")

        bloodTypeInput.setText(settingsController.getBloodType())
    }

    private fun saveData() {
        val firstName = firstNameInput.text?.toString()?.trim() ?: ""
        val lastName = lastNameInput.text?.toString()?.trim() ?: ""
        val age = ageInput.text?.toString()?.toIntOrNull() ?: 0
        val weight = weightInput.text?.toString()?.toFloatOrNull() ?: 0f
        val height = heightInput.text?.toString()?.toIntOrNull() ?: 0
        val bloodType = bloodTypeInput.text?.toString()?.trim() ?: ""

        // Validierung über den Controller
        if (settingsController.validateHealthDetails(firstName, lastName, age, weight, height, bloodType)) {
            // Erst den Namen setzen
            settingsController.setUserName(firstName, lastName)

            // Dann die Gesundheitsdaten (gender wird erstmal leer gelassen)
            settingsController.setHealthDetails(height, weight, age, "", bloodType)

            Toast.makeText(this, "Health details saved successfully!", Toast.LENGTH_SHORT).show()
            finish()
        } else {
            Toast.makeText(this, "Please fill in all fields correctly.", Toast.LENGTH_SHORT).show()
        }
    }
}