package com.dailyjobs.app

import android.app.Dialog
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TimePicker
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.DialogFragment

class AddJobDialog(
    private val onJobAdded: (name: String, hour: Int, minute: Int) -> Unit
) : DialogFragment() {

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        val inflater = requireActivity().layoutInflater
        val view = inflater.inflate(R.layout.dialog_add_job, null)

        val etJobName = view.findViewById<EditText>(R.id.etJobName)
        val timePicker = view.findViewById<TimePicker>(R.id.timePicker)
        timePicker.setIs24HourView(true)

        val dialog = AlertDialog.Builder(requireContext())
            .setTitle(R.string.add_job_title)
            .setView(view)
            .setPositiveButton(R.string.add_button, null) // override below to prevent dismiss on error
            .setNegativeButton(R.string.cancel_button) { d, _ -> d.dismiss() }
            .create()

        dialog.setOnShowListener {
            val addButton: Button = dialog.getButton(AlertDialog.BUTTON_POSITIVE)
            addButton.setOnClickListener {
                val name = etJobName.text.toString().trim()
                if (name.isEmpty()) {
                    etJobName.error = getString(R.string.job_name_required)
                    return@setOnClickListener
                }
                val hour = timePicker.hour
                val minute = timePicker.minute
                onJobAdded(name, hour, minute)
                dialog.dismiss()
            }
        }

        return dialog
    }
}
