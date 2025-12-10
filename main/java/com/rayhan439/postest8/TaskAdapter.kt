package com.rayhan439.postest8

import android.graphics.Paint
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.Toast
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.database.DatabaseReference
import com.rayhan439.postest8.databinding.ItemTaskBinding

class TaskAdapter(
    private val tasks: MutableList<Task>,
    private val tasksRef: DatabaseReference
) : RecyclerView.Adapter<TaskAdapter.TaskViewHolder>() {

    inner class TaskViewHolder(val binding: ItemTaskBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TaskViewHolder {
        val binding = ItemTaskBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return TaskViewHolder(binding)
    }

    override fun getItemCount() = tasks.size

    override fun onBindViewHolder(holder: TaskViewHolder, position: Int) {
        val task = tasks[position]
        val binding = holder.binding

        binding.tvTitle.text = task.title
        binding.tvDesc.text = task.desc
        binding.tvDate.text = task.date
        binding.checkbox.setOnCheckedChangeListener(null)
        binding.checkbox.isChecked = task.done

        if (task.done) {
            binding.tvTitle.paintFlags = binding.tvTitle.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG
            binding.tvDesc.paintFlags = binding.tvDesc.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG
            binding.card.alpha = 0.5f
        } else {
            binding.tvTitle.paintFlags = binding.tvTitle.paintFlags and Paint.STRIKE_THRU_TEXT_FLAG.inv()
            binding.tvDesc.paintFlags = binding.tvDesc.paintFlags and Paint.STRIKE_THRU_TEXT_FLAG.inv()
            binding.card.alpha = 1f
        }

        binding.checkbox.setOnCheckedChangeListener { _, checked ->
            task.id?.let {
                tasksRef.child(it).updateChildren(mapOf("done" to checked))
            }
        }

        binding.btnDelete.setOnClickListener {
            task.id?.let {
                tasksRef.child(it).removeValue()
                    .addOnSuccessListener {
                        Toast.makeText(binding.root.context, "Tugas berhasil dihapus", Toast.LENGTH_SHORT).show()
                    }
                    .addOnFailureListener {
                        Toast.makeText(binding.root.context, "Gagal menghapus tugas", Toast.LENGTH_SHORT).show()
                    }
            }
        }

        binding.card.setOnClickListener {
            val dialog = AddEditTaskDialog(binding.root.context, tasksRef, task)
            dialog.show()
        }
    }
}
