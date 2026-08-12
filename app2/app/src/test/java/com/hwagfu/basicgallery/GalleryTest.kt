package com.hwagfu.basicgallery

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** Checks the gallery data the navigation logic depends on. */
class GalleryTest {

    @Test
    fun galleryHasSeveralImagesToNavigateThrough() {
        assertTrue("Need at least two images to move forward and backward", Gallery.size >= 2)
    }

    @Test
    fun everyImageHasItsOwnDrawableAndCaption() {
        assertEquals(Gallery.size, Gallery.images.map { it.imageRes }.distinct().size)
        assertEquals(Gallery.size, Gallery.images.map { it.captionRes }.distinct().size)
    }

    @Test
    fun everyEntryPointsAtRealResources() {
        assertTrue(Gallery.images.all { it.imageRes != 0 && it.captionRes != 0 })
    }
}
