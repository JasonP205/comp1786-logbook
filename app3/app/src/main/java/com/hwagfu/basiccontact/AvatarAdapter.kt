package com.hwagfu.basiccontact

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.hwagfu.basiccontact.databinding.ItemAvatarBinding

/**
 * Horizontal picker for the profile image. Exactly one avatar is selected at a
 * time; tapping another one moves the selection and reports it back through
 * [onAvatarSelected].
 */
class AvatarAdapter(
    private val avatars: List<Avatar> = AvatarCatalog.avatars,
    private val onAvatarSelected: (Avatar) -> Unit
) : RecyclerView.Adapter<AvatarAdapter.AvatarViewHolder>() {

    var selectedKey: String = AvatarCatalog.defaultKey
        private set

    class AvatarViewHolder(val binding: ItemAvatarBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): AvatarViewHolder {
        val binding = ItemAvatarBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return AvatarViewHolder(binding)
    }

    override fun onBindViewHolder(holder: AvatarViewHolder, position: Int) {
        val avatar = avatars[position]
        val isSelected = avatar.key == selectedKey

        holder.binding.imageAvatar.setImageResource(avatar.drawableRes)
        holder.binding.imageAvatar.alpha = if (isSelected) 1f else 0.45f
        // A visible frame rather than colour alone, so the choice is still clear in print.
        holder.binding.root.setBackgroundResource(
            if (isSelected) R.drawable.bg_avatar_selected else R.drawable.bg_avatar_unselected
        )
        holder.binding.root.contentDescription =
            holder.itemView.context.getString(R.string.avatar_option_format, position + 1)

        holder.binding.root.setOnClickListener { select(avatar) }
    }

    override fun getItemCount(): Int = avatars.size

    /** Moves the selection, refreshing only the two rows whose appearance changes. */
    fun select(avatar: Avatar) {
        if (avatar.key == selectedKey) return

        val previousIndex = avatars.indexOfFirst { it.key == selectedKey }
        selectedKey = avatar.key
        val newIndex = avatars.indexOfFirst { it.key == selectedKey }

        if (previousIndex >= 0) notifyItemChanged(previousIndex)
        if (newIndex >= 0) notifyItemChanged(newIndex)

        onAvatarSelected(avatar)
    }

    /** Restores a selection, e.g. after the screen is rotated. */
    fun restoreSelection(key: String) {
        avatars.firstOrNull { it.key == key }?.let { select(it) }
    }
}
