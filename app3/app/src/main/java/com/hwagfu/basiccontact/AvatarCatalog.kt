package com.hwagfu.basiccontact

import androidx.annotation.DrawableRes

/** One selectable profile picture. */
data class Avatar(val key: String, @param:DrawableRes val drawableRes: Int)

/**
 * The avatars the user can choose from, maintained in Android resources as the
 * exercise requires.
 *
 * The database stores [Avatar.key]; this catalogue turns a stored key back into
 * a drawable at display time. An unknown key falls back to the first avatar, so
 * a row written by an older version of the app can still be shown.
 */
object AvatarCatalog {

    val avatars: List<Avatar> = listOf(
        Avatar("avatar_01", R.drawable.avatar_01),
        Avatar("avatar_02", R.drawable.avatar_02),
        Avatar("avatar_03", R.drawable.avatar_03),
        Avatar("avatar_04", R.drawable.avatar_04),
        Avatar("avatar_05", R.drawable.avatar_05),
        Avatar("avatar_06", R.drawable.avatar_06)
    )

    val defaultKey: String get() = avatars.first().key

    @DrawableRes
    fun drawableFor(key: String): Int =
        avatars.firstOrNull { it.key == key }?.drawableRes ?: avatars.first().drawableRes
}
