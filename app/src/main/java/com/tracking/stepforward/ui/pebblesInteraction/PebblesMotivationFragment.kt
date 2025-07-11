package com.tracking.stepforward.ui.pebblesInteraction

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
import com.tracking.stepforward.R
import com.google.android.material.button.MaterialButton
import com.google.android.material.card.MaterialCardView

/**
 * DialogFragment für animierte Pebbles-Maskottchen-Motivations-Popups.
 * Zeigt personalisierte Nachrichten mit charakteristischen Bounce- und Wackel-Animationen.
 * Unterstützt verschiedene Nachrichtentypen über PebblesMessageType-Enum.
 *
 * Features:
 * - Transparenter Dialog-Hintergrund ohne Dimming
 * - Bounce-Eingangs-Animation mit Scale- und Fade-Effekten
 * - Charakteristische Pebbles-Wackel-Animation
 * - Sanfte Ausgangs-Animation beim Schließen
 * - Factory-Pattern für typisierte Instanz-Erstellung
 */
class PebblesMotivationFragment : DialogFragment() {

    private lateinit var cardView: MaterialCardView
    private lateinit var pebblesImage: ImageView
    private lateinit var titleText: TextView
    private lateinit var messageText: TextView
    private lateinit var okButton: MaterialButton

    /**
     * Erstellt die Fragment-View aus dem Pebbles-Popup-Layout.
     *
     * @param inflater LayoutInflater für View-Erstellung
     * @param container Parent ViewGroup oder null
     * @param savedInstanceState Gespeicherter Zustand oder null
     * @return Inflated Popup-View
     */
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.popup_pebbles, container, false)
    }

    /**
     * Initialisiert UI-Elemente, lädt Arguments-Daten und startet Eingangs-Animation.
     * Konfiguriert Button-Listener und startet charakteristische Pebbles-Animation.
     *
     * @param view Die erstellte Fragment-View
     * @param savedInstanceState Gespeicherter Zustand oder null
     */
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // UI-Komponenten initialisieren
        cardView = view.findViewById(R.id.pebbles_card)
        pebblesImage = view.findViewById(R.id.pebbles_image)
        titleText = view.findViewById(R.id.pebbles_title)
        messageText = view.findViewById(R.id.pebbles_message)
        okButton = view.findViewById(R.id.pebbles_ok_button)

        // Arguments-Daten in UI laden
        titleText.text = arguments?.getString(ARG_TITLE) ?: ""
        messageText.text = arguments?.getString(ARG_MESSAGE) ?: ""

        okButton.setOnClickListener { dismissWithAnimation() }

        // Eingangs-Animation starten
        animation()
    }

    /**
     * Konfiguriert Dialog-Window mit transparentem Hintergrund ohne Dimming-Effekt.
     * Ermöglicht subtile Popup-Darstellung ohne App-Unterbrechung.
     *
     * @param savedInstanceState Gespeicherter Zustand oder null
     * @return Konfigurierter Dialog
     */
    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        val dialog = super.onCreateDialog(savedInstanceState)
        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)
        dialog.window?.clearFlags(android.view.WindowManager.LayoutParams.FLAG_DIM_BEHIND)
        dialog.window?.setDimAmount(0f)
        return dialog
    }

    /**
     * Führt charakteristische Pebbles-Eingangs-Animation aus.
     * Kombiniert Bounce-Einblendung mit nachfolgender Maskottchen-Wackel-Animation.
     * Verwendet BounceInterpolator für spielerischen Effekt.
     */
    private fun animation() {
        // Initial-Zustand für Animation
        cardView.alpha = 0f
        cardView.scaleX = 0.7f
        cardView.scaleY = 0.7f

        // Koordinierte Einblend- und Scale-Animation
        val fadeIn = ObjectAnimator.ofFloat(cardView, "alpha", 0f, 1f)
        val scaleX = ObjectAnimator.ofFloat(cardView, "scaleX", 0.7f, 1f)
        val scaleY = ObjectAnimator.ofFloat(cardView, "scaleY", 0.7f, 1f)

        val set = AnimatorSet().apply {
            playTogether(fadeIn, scaleX, scaleY)
            duration = 600
            interpolator = BounceInterpolator()
            addListener(object : android.animation.AnimatorListenerAdapter() {
                override fun onAnimationEnd(animation: android.animation.Animator) {
                    // Charakteristische Pebbles-Wackel-Animation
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

    /**
     * Führt sanfte Ausgangs-Animation aus und schließt den Dialog.
     * Verwendet Fade-Out und leichte Scale-Reduktion für eleganten Abgang.
     */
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

        /**
         * Factory-Methode zur Erstellung typisierter Fragment-Instanzen.
         * Verwendet Bundle-Arguments für sichere Datenübergabe zwischen Lifecycles.
         *
         * @param title Titel-Text für das Popup
         * @param message Haupt-Nachricht für das Popup
         * @param type PebblesMessageType für potentielle typ-spezifische Anpassungen
         * @return Konfigurierte PebblesMotivationFragment-Instanz
         */
        fun newInstance(title: String, message: String, type: PebblesMessageType) = PebblesMotivationFragment().apply {
            arguments = bundleOf(
                ARG_TITLE to title,
                ARG_MESSAGE to message,
                ARG_TYPE to type
            )
        }
    }
}