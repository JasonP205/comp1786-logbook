package com.hwagfu.basicgallery

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes

/** One picture in the gallery: the drawable resource plus the caption shown under it. */
data class GalleryImage(
    @param:DrawableRes val imageRes: Int,
    @param:StringRes val captionRes: Int
)

/**
 * The pictures the app can show. Both the images and their captions live in
 * `res/`, as the exercise requires, so nothing is hardcoded in the Kotlin.
 */
object Gallery {
    val images: List<GalleryImage> = listOf(
        GalleryImage(R.drawable.img_mountains, R.string.caption_mountains),
        GalleryImage(R.drawable.img_beach, R.string.caption_beach),
        GalleryImage(R.drawable.img_forest, R.string.caption_forest),
        GalleryImage(R.drawable.img_city, R.string.caption_city),
        GalleryImage(R.drawable.img_desert, R.string.caption_desert)
    )

    val size: Int get() = images.size
}
