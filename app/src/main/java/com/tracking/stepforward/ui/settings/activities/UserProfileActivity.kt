package com.tracking.stepforward.ui.settings.activities

import android.os.Bundle
import android.widget.Button
import android.widget.ImageButton
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.tracking.stepforward.R
import com.tracking.stepforward.controller.IUserPreferenceController
import com.tracking.stepforward.controller.UserPreferenceController
import com.google.android.material.textfield.TextInputEditText

/**
 * Activity für die Verwaltung von Benutzerprofil- und Gesundheitsdaten.
 * Ermöglicht Eingabe und Bearbeitung persönlicher Informationen wie Name, Alter, Gewicht,
 * Körpergröße und Blutgruppe mit automatischer Validierung und Persistierung.
 *
 * Features:
 * - Material Design TextInputEditText-Felder für optimale UX
 * - Automatisches Laden gespeicherter Daten beim Activity-Start
 * - Controller-basierte Eingabevalidierung mit Benutzer-Feedback
 * - Intelligente Fallback-Behandlung für leere/ungültige Werte
 * - Zweistufige Speicherung (Name getrennt von Gesundheitsdaten)
 */
class UserProfileActivity : AppCompatActivity() {

    private lateinit var settingsController: IUserPreferenceController

    private lateinit var firstNameInput: TextInputEditText
    private lateinit var lastNameInput: TextInputEditText
    private lateinit var ageInput: TextInputEditText
    private lateinit var weightInput: TextInputEditText
    private lateinit var heightInput: TextInputEditText
    private lateinit var bloodTypeInput: TextInputEditText
    private lateinit var saveButton: Button

    /**
     * Initialisiert Activity mit UI-Setup, Controller-Konfiguration und Datenladung.
     * Lädt gespeicherte Benutzerdaten und konfiguriert Event-Listener für Save- und Back-Button.
     *
     * @param savedInstanceState Gespeicherter Activity-Zustand oder null
     */
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        if (supportActionBar != null) {
            supportActionBar?.hide()
        }

        setContentView(R.layout.activity_health_details)

        // Interface-basierte Controller-Initialisierung für lose Kopplung
        settingsController = UserPreferenceController(this)

        // Material Design Input-Felder initialisieren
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

    /**
     * Lädt gespeicherte Benutzerdaten aus Controller und befüllt Input-Felder.
     * Implementiert intelligente Fallback-Logik für leere oder Null-Werte zur
     * Vermeidung von Anzeige-Inkonsistenzen (z.B. "0" für leere numerische Felder).
     */
    private fun loadSavedData() {
        firstNameInput.setText(settingsController.getFirstName())
        lastNameInput.setText(settingsController.getLastName())

        // Intelligente Fallback-Behandlung für numerische Werte
        val age = settingsController.getAge()
        ageInput.setText(if (age > 0) age.toString() else "")

        val weight = settingsController.getWeight()
        weightInput.setText(if (weight > 0f) weight.toString() else "")

        val height = settingsController.getHeight()
        heightInput.setText(if (height > 0) height.toString() else "")

        bloodTypeInput.setText(settingsController.getBloodType())
    }

    /**
     * Speichert Benutzereingaben mit Controller-basierter Validierung und Fehlerbehandlung.
     * Implementiert robuste String-zu-Typ-Konvertierung mit Null-Safety und zeigt
     * entsprechende Success-/Error-Nachrichten basierend auf Validierungsergebnis.
     */
    private fun saveData() {
        // Sichere String-Extraktion mit Trimming und Null-Handling
        val firstName = firstNameInput.text?.toString()?.trim() ?: ""
        val lastName = lastNameInput.text?.toString()?.trim() ?: ""
        val age = ageInput.text?.toString()?.toIntOrNull() ?: 0
        val weight = weightInput.text?.toString()?.toFloatOrNull() ?: 0f
        val height = heightInput.text?.toString()?.toIntOrNull() ?: 0
        val bloodType = bloodTypeInput.text?.toString()?.trim() ?: ""

        // Controller-basierte Validierung mit strukturierter Fehlerbehandlung
        if (settingsController.validateHealthDetails(firstName, lastName, age, weight, height, bloodType)) {
            // Zweistufige Speicherung: Name und Gesundheitsdaten getrennt
            settingsController.setUserName(firstName, lastName)

            // Gender-Parameter als leerer String (zukünftige Erweiterung)
            settingsController.setHealthDetails(height, weight, age, "", bloodType)

            Toast.makeText(this, "Health details saved successfully!", Toast.LENGTH_SHORT).show()
            finish()
        } else {
            Toast.makeText(this, "Please fill in all fields correctly.", Toast.LENGTH_SHORT).show()
        }
    }
}