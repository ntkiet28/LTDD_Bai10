package com.example.baitap10

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.google.firebase.auth.FirebaseAuth

class MainActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth
    private lateinit var dbHelper: DatabaseHelper
    private lateinit var taskAdapter: TaskAdapter
    private lateinit var rvTasks: RecyclerView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        auth = FirebaseAuth.getInstance()
        dbHelper = DatabaseHelper(this)

        val currentUser = auth.currentUser
        if (currentUser == null) {
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
            return
        }

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val tvWelcome = findViewById<TextView>(R.id.tvWelcome)
        val btnLogout = findViewById<Button>(R.id.btnLogout)
        val fabAddTask = findViewById<FloatingActionButton>(R.id.fabAddTask)
        rvTasks = findViewById(R.id.rvTasks)

        tvWelcome.text = "Hi, ${currentUser.email}"

        setupRecyclerView(currentUser.uid)

        btnLogout.setOnClickListener {
            auth.signOut()
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
        }

        fabAddTask.setOnClickListener {
            showTaskDialog(userId = currentUser.uid)
        }
    }

    private fun setupRecyclerView(userId: String) {
        taskAdapter = TaskAdapter(dbHelper.getTasksByUser(userId), 
            onEditClick = { task -> showTaskDialog(task, userId) },
            onDeleteClick = { task -> deleteTask(task, userId) }
        )
        rvTasks.layoutManager = LinearLayoutManager(this)
        rvTasks.adapter = taskAdapter
    }

    private fun showTaskDialog(task: Task? = null, userId: String) {
        val dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_task, null)
        val etTitle = dialogView.findViewById<EditText>(R.id.etTaskTitle)
        val etDescription = dialogView.findViewById<EditText>(R.id.etTaskDescription)
        val tvDialogTitle = dialogView.findViewById<TextView>(R.id.tvDialogTitle)

        if (task != null) {
            tvDialogTitle.text = "Sửa công việc"
            etTitle.setText(task.title)
            etDescription.setText(task.description)
        }

        AlertDialog.Builder(this)
            .setView(dialogView)
            .setPositiveButton(if (task == null) "Thêm" else "Cập nhật") { _, _ ->
                val title = etTitle.text.toString()
                val description = etDescription.text.toString()
                if (title.isNotEmpty()) {
                    if (task == null) {
                        dbHelper.addTask(Task(userId = userId, title = title, description = description))
                    } else {
                        dbHelper.updateTask(Task(id = task.id, userId = userId, title = title, description = description))
                    }
                    refreshTasks(userId)
                } else {
                    Toast.makeText(this, "Tiêu đề không được để trống", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Hủy", null)
            .show()
    }

    private fun deleteTask(task: Task, userId: String) {
        AlertDialog.Builder(this)
            .setTitle("Xóa công việc")
            .setMessage("Bạn có chắc chắn muốn xóa '${task.title}'?")
            .setPositiveButton("Xóa") { _, _ ->
                dbHelper.deleteTask(task.id)
                refreshTasks(userId)
            }
            .setNegativeButton("Hủy", null)
            .show()
    }

    private fun refreshTasks(userId: String) {
        taskAdapter.updateTasks(dbHelper.getTasksByUser(userId))
    }
}