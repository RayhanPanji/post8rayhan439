package com.rayhan439.postest8

import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import androidx.recyclerview.widget.LinearLayoutManager
import com.rayhan439.postest8.databinding.ActivityMainBinding
import com.google.firebase.database.*

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var tasksRef: DatabaseReference
    private val taskList = mutableListOf<Task>()

    private lateinit var taskAdapter: TaskAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        tasksRef = FirebaseDatabase.getInstance().getReference("tasks")

        // RecyclerView setup
        binding.rvTasks.layoutManager = LinearLayoutManager(this)
        taskAdapter = TaskAdapter(taskList, tasksRef)
        binding.rvTasks.adapter = taskAdapter

        // Load tasks
        fetchTasks()

        // FAB action
        binding.fabAddTask.setOnClickListener {
            AddEditTaskDialog(this, tasksRef).show()
        }
    }

    private fun fetchTasks() {
        tasksRef.orderByChild("done").addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                taskList.clear()

                for (data in snapshot.children) {
                    val task = data.getValue(Task::class.java)
                    task?.id = data.key
                    task?.let { taskList.add(it) }
                }

                taskAdapter.notifyDataSetChanged()

                // ➤ Show empty layout if no data
                if (taskList.isEmpty()) {
                    binding.emptyView.visibility = android.view.View.VISIBLE
                    binding.rvTasks.visibility = android.view.View.GONE
                } else {
                    binding.emptyView.visibility = android.view.View.GONE
                    binding.rvTasks.visibility = android.view.View.VISIBLE
                }
            }

            override fun onCancelled(error: DatabaseError) {}
        })
    }
}
