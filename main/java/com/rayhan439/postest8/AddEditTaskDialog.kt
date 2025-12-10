package com.rayhan439.postest8

import android.app.DatePickerDialog
import android.content.Context
import android.view.LayoutInflater
import android.widget.Toast
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.firebase.database.DatabaseReference
import com.rayhan439.postest8.databinding.DialogAddEditTaskBinding
import java.text.SimpleDateFormat
import java.util.*

class AddEditTaskDialog(
    private val context: Context,
    private val tasksRef: DatabaseReference,
    private val existingTask: Task? = null
) {

    fun show() {
        val binding = DialogAddEditTaskBinding.inflate(LayoutInflater.from(context))

        if (existingTask != null) {
            binding.etTitle.setText(existingTask.title)
            binding.etDesc.setText(existingTask.desc)
            binding.etDate.setText(existingTask.date)
        }

        binding.etDate.setOnClickListener {
            val calendar = Calendar.getInstance()
            val dp = DatePickerDialog(
                context,
                { _, y, m, d ->
                    val cal = Calendar.getInstance()
                    cal.set(y, m, d)
                    val format = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
                    binding.etDate.setText(format.format(cal.time))
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
            )
            dp.show()
        }

        MaterialAlertDialogBuilder(context)
            .setTitle(if (existingTask == null) "Tambah Tugas Baru" else "Edit Tugas")
            .setView(binding.root)
            .setNegativeButton("Batal") { d, _ -> d.dismiss() }
            .setPositiveButton("Simpan") { d, _ ->
                val title = binding.etTitle.text.toString()
                val desc = binding.etDesc.text.toString()
                val date = binding.etDate.text.toString()

                if (title.isEmpty() || date.isEmpty()) {
                    Toast.makeText(context, "Judul & Deadline wajib diisi!", Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }

                if (existingTask == null) {
                    addTask(title, desc, date)
                } else {
                    updateTask(title, desc, date)
                }
            }
            .show()
    }

    private fun addTask(title: String, desc: String, date: String) {
        val id = tasksRef.push().key ?: return
        val task = Task(id, title, desc, date, false)
        tasksRef.child(id).setValue(task)
            .addOnSuccessListener {
                Toast.makeText(context, "Tugas ditambahkan", Toast.LENGTH_SHORT).show()
            }
            .addOnFailureListener {
                Toast.makeText(context, "Gagal menambahkan tugas", Toast.LENGTH_SHORT).show()
            }
    }

    private fun updateTask(title: String, desc: String, date: String) {
        existingTask?.id?.let { id ->
            val updateData = mapOf(
                "title" to title,
                "desc" to desc,
                "date" to date
            )
            tasksRef.child(id).updateChildren(updateData)
                .addOnSuccessListener {
                    Toast.makeText(context, "Tugas diperbarui", Toast.LENGTH_SHORT).show()
                }
                .addOnFailureListener {
                    Toast.makeText(context, "Gagal memperbarui tugas", Toast.LENGTH_SHORT).show()
                }
        }
    }
}
