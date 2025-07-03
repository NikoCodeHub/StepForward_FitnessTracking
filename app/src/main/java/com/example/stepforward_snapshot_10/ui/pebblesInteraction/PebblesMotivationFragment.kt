package com.example.stepforward_snapshot_10.ui.pebblesInteraction

import android.animation.AnimatorSet
import android.animation.ObjectAnimator
import android.app.Dialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.animation.AccelerateDecelerateInterpolator
import android.view.animation.BounceInterpolator
import android.widget.ImageView
import android.widget.TextView
import androidx.core.os.bundleOf
import androidx.fragment.app.DialogFragment
import com.example.stepforward_snapshot_10.R
import com.google.android.material.button.MaterialButton
import com.google.android.material.card.MaterialCardView

class PebblesMotivationFragment : DialogFragment() {

    private lateinit var cardView: MaterialCardView
    private lateinit var pebblesImage: ImageView
    private lateinit var titleText: TextView
    private lateinit var messageText: TextView
    private lateinit var okButton: MaterialButton

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.popup_pebbles, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Views initialisieren
        cardView = view.findViewById(R.id.pebbles_card)
        pebblesImage = view.findViewById(R.id.pebbles_image)
        titleText = view.findViewById(R.id.pebbles_title)
        messageText = view.findViewById(R.id.pebbles_message)
        okButton = view.findViewById(R.id.pebbles_ok_button)

        // Daten aus Arguments setzen
        titleText.text = arguments?.getString(ARG_TITLE) ?: ""
        messageText.text = arguments?.getString(ARG_MESSAGE) ?: ""

        okButton.setOnClickListener { dismissWithAnimation() }

        // Einheitliche Begrüßungsanimation für alle Popup-Typen
        animation()
    }

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        val dialog = super.onCreateDialog(savedInstanceState)
        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)
        dialog.window?.clearFlags(android.view.WindowManager.LayoutParams.FLAG_DIM_BEHIND)
        dialog.window?.setDimAmount(0f)
        return dialog
    }

    /**
     * Einheitliche Begrüßungsanimation für alle Popups
     */
    private fun animation() {
        // Card sanft einblenden mit leichtem Bounce
        cardView.alpha = 0f
        cardView.scaleX = 0.7f
        cardView.scaleY = 0.7f

        val fadeIn = ObjectAnimator.ofFloat(cardView, "alpha", 0f, 1f)
        val scaleX = ObjectAnimator.ofFloat(cardView, "scaleX", 0.7f, 1f)
        val scaleY = ObjectAnimator.ofFloat(cardView, "scaleY", 0.7f, 1f)

        val set = AnimatorSet().apply {
            playTogether(fadeIn, scaleX, scaleY)
            duration = 600
            interpolator = BounceInterpolator()
            addListener(object : android.animation.AnimatorListenerAdapter() {
                override fun onAnimationEnd(animation: android.animation.Animator) {
                    // Pebbles wackeln
                    ObjectAnimator.ofFloat(pebblesImage, "rotation", -5f, 5f, -5f, 5f, 0f).apply {
                        duration = 1000
                        interpolator = AccelerateDecelerateInterpolator()
                        start()
                    }
                }
            })
        }
        set.start()
    }

    private fun dismissWithAnimation() {
        val fadeOut = ObjectAnimator.ofFloat(cardView, "alpha", 1f, 0f)
        val scaleDownX = ObjectAnimator.ofFloat(cardView, "scaleX", 1f, 0.8f)
        val scaleDownY = ObjectAnimator.ofFloat(cardView, "scaleY", 1f, 0.8f)

        AnimatorSet().apply {
            playTogether(fadeOut, scaleDownX, scaleDownY)
            duration = 300
            addListener(object : android.animation.AnimatorListenerAdapter() {
                override fun onAnimationEnd(animation: android.animation.Animator) {
                    dismiss()
                }
            })
            start()
        }
    }

    companion object {
        private const val ARG_TITLE = "arg_title"
        private const val ARG_MESSAGE = "arg_message"
        private const val ARG_TYPE = "arg_type"

        fun newInstance(title: String, message: String, type: PebblesMessageType) = PebblesMotivationFragment().apply {
            arguments = bundleOf(
                ARG_TITLE to title,
                ARG_MESSAGE to message,
                ARG_TYPE to type
            )
        }
    }
}
