package com.hwagfu.basiccontact

import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.DividerItemDecoration
import androidx.recyclerview.widget.LinearLayoutManager
import com.hwagfu.basiccontact.databinding.ActivityDetailsBinding

/**
 * Lists every saved contact in a RecyclerView, ordered by name, with each
 * person's chosen avatar beside their details.
 */
class DetailsActivity : AppCompatActivity() {

    private lateinit var binding: ActivityDetailsBinding
    private lateinit var databaseHelper: DatabaseHelper
    private lateinit var contactAdapter: ContactAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityDetailsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        databaseHelper = DatabaseHelper(this)

        contactAdapter = ContactAdapter(emptyList()) { person -> confirmDelete(person) }
        binding.recyclerContacts.layoutManager = LinearLayoutManager(this)
        binding.recyclerContacts.adapter = contactAdapter
        binding.recyclerContacts.addItemDecoration(
            DividerItemDecoration(this, DividerItemDecoration.VERTICAL)
        )

        // This screen is only ever opened from the entry form, so finishing it returns
        // to that form with its fields already cleared, ready for the next contact.
        // Starting MainActivity again instead would stack a second copy of it.
        binding.buttonNewContact.setOnClickListener { finish() }
    }

    override fun onResume() {
        super.onResume()
        // Reload on every return so a contact saved on the previous screen appears.
        loadContacts()
    }

    private fun loadContacts() {
        val people = databaseHelper.getDetails()
        contactAdapter.submit(people)

        // Without this the user just sees a blank screen on first run.
        binding.textEmpty.visibility = if (people.isEmpty()) View.VISIBLE else View.GONE
        binding.recyclerContacts.visibility = if (people.isEmpty()) View.GONE else View.VISIBLE
        binding.textCount.text = resources.getQuantityString(
            R.plurals.contact_count, people.size, people.size
        )
    }

    private fun confirmDelete(person: Person) {
        AlertDialog.Builder(this)
            .setTitle(R.string.dialog_delete_title)
            .setMessage(getString(R.string.dialog_delete_message, person.name))
            .setPositiveButton(R.string.action_delete) { _, _ ->
                databaseHelper.deletePerson(person.id)
                loadContacts()
            }
            .setNegativeButton(R.string.action_cancel, null)
            .show()
    }
}
