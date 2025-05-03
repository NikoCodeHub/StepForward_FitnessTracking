package com.example.stepforward_snapshot_10.ui.home

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.fragment.app.Fragment
import com.example.stepforward_snapshot_10.R
import com.google.android.material.progressindicator.CircularProgressIndicator

class HomeFragment : Fragment() {
    private var stepsCountTextView: TextView? = null
    private var caloriesValueTextView: TextView? = null
    private var distanceValueTextView: TextView? = null
    private var stepsProgressIndicator: CircularProgressIndicator? = null


    private val dailyGoal = 10000

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?, savedInstanceState: Bundle?
    ): View? {
        val root: View = inflater.inflate(R.layout.fragment_home, container, false)


        // Initialize views
        stepsCountTextView = root.findViewById<TextView>(R.id.steps_count)
        caloriesValueTextView = root.findViewById<TextView>(R.id.calories_value)
        distanceValueTextView = root.findViewById<TextView>(R.id.distance_value)
        stepsProgressIndicator = root.findViewById<CircularProgressIndicator>(R.id.steps_progress)


        // Set maximum progress value to daily goal
        stepsProgressIndicator?.max = dailyGoal


        // Example: Update UI with current step data
        updateStepData(7500)

        return root
    }

    /**
     * Updates the UI with the current step data
     *
     * @param steps Current step count
     */
    private fun updateStepData(steps: Int) {
        // Update step count
        stepsCountTextView!!.text = String.format("%,d", steps)


        // Update progress circle (percentage of daily goal)
        stepsProgressIndicator!!.progress = steps


        // Calculate and update calories (approximate calculation)
        val calories = calculateCalories(steps)
        caloriesValueTextView!!.text = calories.toString()


        // Calculate and update distance (approximate calculation)
        val distance = calculateDistance(steps)
        distanceValueTextView!!.text = String.format("%.1f", distance)
    }

    /**
     * Calculates calories burned based on step count
     * This is a simplified calculation and could be improved with user data
     *
     * @param steps Step count
     * @return Estimated calories burned
     */
    private fun calculateCalories(steps: Int): Int {
        // Approximate calculation: 1 step ≈ 0.045 calories for an average person
        return (steps * 0.045).toInt()
    }

    /**
     * Calculates distance traveled based on step count
     * This is a simplified calculation and could be improved with user data
     *
     * @param steps Step count
     * @return Estimated distance in km or miles
     */
    private fun calculateDistance(steps: Int): Double {
        // Approximate calculation: 1 step ≈ 0.0007 km for an average person
        return steps * 0.0007
    }
}