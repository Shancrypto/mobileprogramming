
package com.example.myapplication3

import android.os.Bundle
import android.app.AlertDialog
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    private lateinit var editName: EditText
    private lateinit var editEmail: EditText
    private lateinit var editRegNumber: EditText
    private lateinit var editPhone: EditText

    private lateinit var radioGroup: RadioGroup
    private lateinit var btnSubmit: Button
    private lateinit var textResult: TextView

    private lateinit var databaseHelper: DatabaseHelper

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // Initialize SQLite database
        databaseHelper = DatabaseHelper(this)

        // Connect XML components
        editName = findViewById(R.id.editTextTextEmailAddress2)
        editEmail = findViewById(R.id.editTextEmail)
        editRegNumber = findViewById(R.id.editTextRegNumber)
        editPhone = findViewById(R.id.editTextPhone)

        radioGroup = findViewById(R.id.rgGender)

        btnSubmit = findViewById(R.id.button3)
        textResult = findViewById(R.id.textViewResult)

        // Submit button functionality
        btnSubmit.setOnClickListener {

            val name = editName.text.toString().trim()
            val email = editEmail.text.toString().trim()
            val regNumber = editRegNumber.text.toString().trim()
            val phone = editPhone.text.toString().trim()

            // Validate Full Name
            if (name.isEmpty()) {
                editName.error = "Enter your full name"
                editName.requestFocus()
                return@setOnClickListener
            }

            // Validate Email
            if (email.isEmpty()) {
                editEmail.error = "Enter your email"
                editEmail.requestFocus()
                return@setOnClickListener
            }

            // Validate Registration Number
            if (regNumber.isEmpty()) {
                editRegNumber.error = "Enter registration number"
                editRegNumber.requestFocus()
                return@setOnClickListener
            }

            // Validate Phone
            if (phone.isEmpty()) {
                editPhone.error = "Enter phone number"
                editPhone.requestFocus()
                return@setOnClickListener
            }

            // Validate Gender
            val selectedGenderId = radioGroup.checkedRadioButtonId

            if (selectedGenderId == -1) {
                Toast.makeText(
                    this,
                    "Please select your gender",
                    Toast.LENGTH_SHORT
                ).show()
                return@setOnClickListener
            }

            val selectedRadioButton =
                findViewById<RadioButton>(selectedGenderId)

            val gender = selectedRadioButton.text.toString()

            // Check for duplicate registration
            if (databaseHelper.checkDuplicate(regNumber, email)) {

                AlertDialog.Builder(this)
                    .setTitle("Duplicate Registration")
                    .setMessage(
                        "This email address or registration number is already registered."
                    )
                    .setPositiveButton("OK", null)
                    .show()

                return@setOnClickListener
            }

            // Insert student into SQLite
            val result = databaseHelper.insertStudent(
                name,
                regNumber,
                email,
                phone,
                gender
            )

            if (result != -1L) {

                // Display successful registration details
                val studentDetails = """
                    Registration Successful!

                    Full Name: $name
                    Email: $email
                    Registration Number: $regNumber
                    Phone Number: $phone
                    Gender: $gender
                """.trimIndent()

                AlertDialog.Builder(this)
                    .setTitle("Student Registered")
                    .setMessage(studentDetails)
                    .setPositiveButton("OK", null)
                    .show()

                textResult.text = studentDetails
                textResult.visibility = View.VISIBLE

                // Clear input fields
                editName.text.clear()
                editEmail.text.clear()
                editRegNumber.text.clear()
                editPhone.text.clear()
                radioGroup.clearCheck()

            } else {

                Toast.makeText(
                    this,
                    "Registration failed. Please try again.",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        databaseHelper.close()
    }
}
