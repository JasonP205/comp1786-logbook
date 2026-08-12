package com.hwagfu.basiccontact

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.hwagfu.basiccontact.databinding.ItemContactBinding

/**
 * Fills the RecyclerView on the contact list screen.
 *
 * Each row follows the layout suggested in Lab 5: the chosen avatar on the
 * left, the name on top, and the e-mail and date of birth underneath.
 */
class ContactAdapter(
    private var people: List<Person>,
    private val onContactLongPressed: (Person) -> Unit
) : RecyclerView.Adapter<ContactAdapter.ContactViewHolder>() {

    class ContactViewHolder(val binding: ItemContactBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ContactViewHolder {
        val binding = ItemContactBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ContactViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ContactViewHolder, position: Int) {
        val person = people[position]

        // The stored key is turned back into a drawable here.
        holder.binding.imageAvatar.setImageResource(AvatarCatalog.drawableFor(person.avatarKey))
        holder.binding.textName.text = person.name
        holder.binding.textEmail.text = person.email
        holder.binding.textDob.text = person.dateOfBirth

        holder.binding.root.setOnLongClickListener {
            onContactLongPressed(person)
            true
        }
    }

    override fun getItemCount(): Int = people.size

    fun submit(updated: List<Person>) {
        people = updated
        notifyDataSetChanged()
    }
}
