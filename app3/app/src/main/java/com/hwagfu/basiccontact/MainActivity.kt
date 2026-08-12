package com.hwagfu.basiccontact

import android.app.DatePickerDialog
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.hwagfu.basiccontact.databinding.ActivityMainBinding
import java.util.Calendar
import java.util.Locale

/**
 * The data entry screen: name, date of birth, e-mail and — the CW2 extension —
 * a profile picture chosen from the avatars held in `res/drawable`.
 */
class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var databaseHelper: DatabaseHelper
    private lateinit var avatarAdapter: AvatarAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        databaseHelper = DatabaseHelper(this)

        setUpAvatarPicker(savedInstanceState?.getString(STATE_AVATAR))

        // The date is picked rather than typed, so the stored value is always well formed.
        // The field stays focusable for accessibility, but never raises the soft keyboard.
        binding.editDob.showSoftInputOnFocus = false
        binding.editDob.setOnClickListener { showDatePicker() }
        binding.buttonSave.setOnClickListener { saveContact() }
        binding.buttonViewContacts.setOnClickListener {
            startActivity(Intent(this, DetailsActivity::class.java))
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putString(STATE_AVATAR, avatarAdapter.selectedKey)
    }

    private fun setUpAvatarPicker(restoredKey: String?) {
        avatarAdapter = AvatarAdapter { avatar ->
            binding.imageSelectedAvatar.setImageResource(avatar.drawableRes)
        }
        binding.recyclerAvatars.layoutManager =
            LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false)
        binding.recyclerAvatars.adapter = avatarAdapter

        restoredKey?.let { avatarAdapter.restoreSelection(it) }
        binding.imageSelectedAvatar.setImageResource(
            AvatarCatalog.drawableFor(avatarAdapter.selectedKey)
        )
    }

    private fun showDatePicker() {
        val today = Calendar.getInstance()
        DatePickerDialog(
            this,
            { _, year, month, dayOfMonth ->
                // Stored as an ISO-8601 style string, which sorts and reads consistently.
                binding.editDob.setText(
                    String.format(Locale.UK, "%04d-%02d-%02d", year, month + 1, dayOfMonth)
                )
            },
            today.get(Calendar.YEAR) - 20,
            today.get(Calendar.MONTH),
            today.get(Calendar.DAY_OF_MONTH)
        ).apply {
            datePicker.maxDate = today.timeInMillis
        }.show()
    }

    /** Validates the form, then writes the contact through the database helper. */
    private fun saveContact() {
        val result = ContactValidator.validate(
            name = binding.editName.text.toString(),
            dateOfBirth = binding.editDob.text.toString(),
            email = binding.editEmail.text.toString(),
            avatarKey = avatarAdapter.selectedKey
        )

        when (result) {
            is ValidationResult.Invalid -> showMessage(messageOf(result.error))

            is ValidationResult.Valid -> {
                val newId = databaseHelper.insertDetails(result.person)
                if (newId == -1L) {
                    showMessage(R.string.error_save_failed)
                } else {
                    showMessage(R.string.message_saved)
                    clearForm()
                    startActivity(Intent(this, DetailsActivity::class.java))
                }
            }
        }
    }

    private fun clearForm() {
        binding.editName.text?.clear()
        binding.editDob.text?.clear()
        binding.editEmail.text?.clear()
        binding.editName.requestFocus()
    }

    private fun showMessage(messageRes: Int) {
        Toast.makeText(this, messageRes, Toast.LENGTH_SHORT).show()
    }

    /** Validation errors are mapped to string resources here. */
    private fun messageOf(error: ContactError): Int = when (error) {
        ContactError.EMPTY_NAME -> R.string.error_empty_name
        ContactError.EMPTY_DOB -> R.string.error_empty_dob
        ContactError.EMPTY_EMAIL -> R.string.error_empty_email
        ContactError.INVALID_EMAIL -> R.string.error_invalid_email
    }

    private companion object {
        const val STATE_AVATAR = "selected_avatar"
    }
}
