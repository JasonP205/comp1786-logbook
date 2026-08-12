package com.hwagfu.basicgallery

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.hwagfu.basicgallery.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    /** Index of the picture currently on screen. */
    private var currentIndex = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Restore the position after a rotation so the user does not jump back to image 1.
        currentIndex = savedInstanceState?.getInt(STATE_INDEX, 0) ?: 0

        binding.buttonPrevious.setOnClickListener { showImageAt(currentIndex - 1) }
        binding.buttonNext.setOnClickListener { showImageAt(currentIndex + 1) }

        showImageAt(currentIndex)
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putInt(STATE_INDEX, currentIndex)
    }

    /**
     * Shows one image at a time. The index is ignored when it falls outside the
     * gallery, and the buttons are disabled at each end so the user can see
     * there is nothing further in that direction.
     */
    private fun showImageAt(index: Int) {
        if (index !in Gallery.images.indices) return

        currentIndex = index
        val image = Gallery.images[index]

        binding.imagePhoto.setImageResource(image.imageRes)
        binding.imagePhoto.contentDescription = getString(image.captionRes)
        binding.textCaption.setText(image.captionRes)
        binding.textCounter.text = getString(R.string.counter_format, index + 1, Gallery.size)

        binding.buttonPrevious.isEnabled = index > 0
        binding.buttonNext.isEnabled = index < Gallery.size - 1
    }

    private companion object {
        const val STATE_INDEX = "current_index"
    }
}
