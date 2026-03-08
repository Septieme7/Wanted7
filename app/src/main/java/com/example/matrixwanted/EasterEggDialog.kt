package com.example.matrixwanted

import android.app.Dialog
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.media.MediaPlayer
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.animation.AnimationUtils
import android.widget.ImageView
import androidx.fragment.app.DialogFragment
import com.example.matrixwanted.R

class EasterEggDialog : DialogFragment() {

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        return inflater.inflate(R.layout.dialog_easter_egg, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val img = view.findViewById<ImageView>(R.id.imgEaster)
        img.setImageResource(R.drawable.mrsmith)
        val bounce = AnimationUtils.loadAnimation(requireContext(), R.anim.bounce)
        img.startAnimation(bounce)

        val mediaPlayer = MediaPlayer.create(requireContext(), R.raw.lavoix)
        mediaPlayer.start()
        mediaPlayer.setOnCompletionListener { dismiss() }
    }

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        val dialog = super.onCreateDialog(savedInstanceState)
        dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        return dialog
    }

    companion object {
        fun show(manager: androidx.fragment.app.FragmentManager) {
            EasterEggDialog().show(manager, "easter_egg")
        }
    }
}