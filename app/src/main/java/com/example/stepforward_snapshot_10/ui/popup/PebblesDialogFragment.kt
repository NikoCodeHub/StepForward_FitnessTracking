package com.example.stepforward_snapshot_10.ui.popup

import android.animation.AnimatorSet
import android.animation.ObjectAnimator
import android.animation.ValueAnimator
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

class PebblesDialogFragment : DialogFragment() {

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
        val title = arguments?.getString(ARG_TITLE) ?: ""
        val message = arguments?.getString(ARG_MESSAGE) ?: ""
        val type = arguments?.getSerializable(ARG_TYPE) as? PopupType ?: PopupType.WELCOME

        titleText.text = title
        messageText.text = message

        // Button Click Listener
        okButton.setOnClickListener {
            dismissWithAnimation()
        }

        // Verschiedene Animationen je nach Typ
        when (type) {
            PopupType.WELCOME -> startWelcomeAnimation()
            PopupType.ACHIEVEMENT -> startAchievementAnimation()
            PopupType.LEVEL_UP -> startLevelUpAnimation()
            PopupType.WELCOME_BACK ->startWelcomeAnimation()
        }
    }

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        val dialog = super.onCreateDialog(savedInstanceState)

        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)
        dialog.window?.clearFlags(android.view.WindowManager.LayoutParams.FLAG_DIM_BEHIND)
        dialog.window?.setDimAmount(0f)

        return dialog
    }

    private fun startWelcomeAnimation() {
        // Sanfte Einblendung mit leichtem Bounce
        cardView.alpha = 0f
        cardView.scaleX = 0.7f
        cardView.scaleY = 0.7f

        val fadeIn = ObjectAnimator.ofFloat(cardView, "alpha", 0f, 1f)
        val scaleX = ObjectAnimator.ofFloat(cardView, "scaleX", 0.7f, 1f)
        val scaleY = ObjectAnimator.ofFloat(cardView, "scaleY", 0.7f, 1f)

        val animatorSet = AnimatorSet()
        animatorSet.playTogether(fadeIn, scaleX, scaleY)
        animatorSet.duration = 600
        animatorSet.interpolator = BounceInterpolator()

        // Pebbles wackeln
        animatorSet.addListener(object : android.animation.AnimatorListenerAdapter() {
            override fun onAnimationEnd(animation: android.animation.Animator) {
                startPebblesWiggle()
            }
        })

        animatorSet.start()
    }

    private fun startAchievementAnimation() {
        // Dramatische Celebration Animation
        cardView.alpha = 0f
        cardView.scaleX = 0.3f
        cardView.scaleY = 0.3f
        cardView.rotationY = 180f

        val fadeIn = ObjectAnimator.ofFloat(cardView, "alpha", 0f, 1f)
        val scaleX = ObjectAnimator.ofFloat(cardView, "scaleX", 0.3f, 1.1f, 1f)
        val scaleY = ObjectAnimator.ofFloat(cardView, "scaleY", 0.3f, 1.1f, 1f)
        val rotate = ObjectAnimator.ofFloat(cardView, "rotationY", 180f, 0f)

        val animatorSet = AnimatorSet()
        animatorSet.playTogether(fadeIn, scaleX, scaleY, rotate)
        animatorSet.duration = 800
        animatorSet.interpolator = AccelerateDecelerateInterpolator()

        // Pebbles jubeln (hüpfen)
        animatorSet.addListener(object : android.animation.AnimatorListenerAdapter() {
            override fun onAnimationEnd(animation: android.animation.Animator) {
                startPebblesJump()
            }
        })

        animatorSet.start()
    }

    private fun startLevelUpAnimation() {
        // Glänzender Level-Up Effekt
        cardView.alpha = 0f
        cardView.translationY = -200f

        val fadeIn = ObjectAnimator.ofFloat(cardView, "alpha", 0f, 1f)
        val slideDown = ObjectAnimator.ofFloat(cardView, "translationY", -200f, 0f)

        val animatorSet = AnimatorSet()
        animatorSet.playTogether(fadeIn, slideDown)
        animatorSet.duration = 700
        animatorSet.interpolator = BounceInterpolator()

        // Glitzer-Effekt für Pebbles
        animatorSet.addListener(object : android.animation.AnimatorListenerAdapter() {
            override fun onAnimationEnd(animation: android.animation.Animator) {
                startPebblesGlitter()
            }
        })

        animatorSet.start()
    }

    private fun startPebblesWiggle() {
        val wiggle = ObjectAnimator.ofFloat(pebblesImage, "rotation", -5f, 5f, -5f, 5f, 0f)
        wiggle.duration = 1000
        wiggle.interpolator = AccelerateDecelerateInterpolator()
        wiggle.start()
    }

    private fun startPebblesJump() {
        val jump1 = ObjectAnimator.ofFloat(pebblesImage, "translationY", 0f, -30f, 0f)
        val jump2 = ObjectAnimator.ofFloat(pebblesImage, "translationY", 0f, -20f, 0f)
        val jump3 = ObjectAnimator.ofFloat(pebblesImage, "translationY", 0f, -15f, 0f)

        val jumpSequence = AnimatorSet()
        jumpSequence.playSequentially(jump1, jump2, jump3)
        jump1.duration = 300
        jump2.duration = 250
        jump3.duration = 200
        jumpSequence.start()
    }

    private fun startPebblesGlitter() {
        val scaleUp = ObjectAnimator.ofFloat(pebblesImage, "scaleX", 1f, 1.2f, 1f)
        val scaleUpY = ObjectAnimator.ofFloat(pebblesImage, "scaleY", 1f, 1.2f, 1f)
        val rotate = ObjectAnimator.ofFloat(pebblesImage, "rotation", 0f, 360f)

        val glitterSet = AnimatorSet()
        glitterSet.playTogether(scaleUp, scaleUpY)
        glitterSet.duration = 600

        val fullAnimation = AnimatorSet()
        fullAnimation.playSequentially(glitterSet, rotate)
        rotate.duration = 400
        fullAnimation.start()
    }

    private fun dismissWithAnimation() {
        val fadeOut = ObjectAnimator.ofFloat(cardView, "alpha", 1f, 0f)
        val scaleDownX = ObjectAnimator.ofFloat(cardView, "scaleX", 1f, 0.8f)
        val scaleDownY = ObjectAnimator.ofFloat(cardView, "scaleY", 1f, 0.8f)

        val animatorSet = AnimatorSet()
        animatorSet.playTogether(fadeOut, scaleDownX, scaleDownY)
        animatorSet.duration = 300

        animatorSet.addListener(object : android.animation.AnimatorListenerAdapter() {
            override fun onAnimationEnd(animation: android.animation.Animator) {
                dismiss()
            }
        })

        animatorSet.start()
    }

    companion object {
        private const val ARG_TITLE = "arg_title"
        private const val ARG_MESSAGE = "arg_message"
        private const val ARG_TYPE = "arg_type"

        fun newInstance(title: String, message: String, type: PopupType) = PebblesDialogFragment().apply {
            arguments = bundleOf(
                ARG_TITLE to title,
                ARG_MESSAGE to message,
                ARG_TYPE to type
            )
        }
    }
}
