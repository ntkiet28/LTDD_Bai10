package com.example.baitap10

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class DatabaseHelper(context: Context) : SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        private const val DATABASE_NAME = "todolist.db"
        private const val DATABASE_VERSION = 2 // Nâng cấp version để thêm cột mới
        private const val TABLE_TASKS = "tasks"
        private const val COLUMN_ID = "id"
        private const val COLUMN_USER_ID = "user_id" // Cột mới để phân biệt người dùng
        private const val COLUMN_TITLE = "title"
        private const val COLUMN_DESCRIPTION = "description"
    }

    override fun onCreate(db: SQLiteDatabase?) {
        val createTable = ("CREATE TABLE $TABLE_TASKS (" +
                "$COLUMN_ID INTEGER PRIMARY KEY AUTOINCREMENT," +
                "$COLUMN_USER_ID TEXT," +
                "$COLUMN_TITLE TEXT," +
                "$COLUMN_DESCRIPTION TEXT)")
        db?.execSQL(createTable)
    }

    override fun onUpgrade(db: SQLiteDatabase?, oldVersion: Int, newVersion: Int) {
        if (oldVersion < 2) {
            db?.execSQL("ALTER TABLE $TABLE_TASKS ADD COLUMN $COLUMN_USER_ID TEXT")
        }
    }

    fun addTask(task: Task): Long {
        val db = this.writableDatabase
        val values = ContentValues()
        values.put(COLUMN_USER_ID, task.userId)
        values.put(COLUMN_TITLE, task.title)
        values.put(COLUMN_DESCRIPTION, task.description)
        val success = db.insert(TABLE_TASKS, null, values)
        db.close()
        return success
    }

    fun getTasksByUser(userId: String): List<Task> {
        val taskList = mutableListOf<Task>()
        val db = this.readableDatabase
        val selectQuery = "SELECT * FROM $TABLE_TASKS WHERE $COLUMN_USER_ID = ?"
        val cursor = db.rawQuery(selectQuery, arrayOf(userId))

        if (cursor.moveToFirst()) {
            do {
                val id = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ID))
                val uId = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_USER_ID)) ?: ""
                val title = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TITLE))
                val description = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_DESCRIPTION))
                taskList.add(Task(id, uId, title, description))
            } while (cursor.moveToNext())
        }
        cursor.close()
        db.close()
        return taskList
    }

    fun updateTask(task: Task): Int {
        val db = this.writableDatabase
        val values = ContentValues()
        values.put(COLUMN_TITLE, task.title)
        values.put(COLUMN_DESCRIPTION, task.description)
        // Đảm bảo chỉ cập nhật task của đúng user (thêm điều kiện userId nếu cần bảo mật hơn)
        val success = db.update(TABLE_TASKS, values, "$COLUMN_ID=?", arrayOf(task.id.toString()))
        db.close()
        return success
    }

    fun deleteTask(taskId: Int): Int {
        val db = this.writableDatabase
        val success = db.delete(TABLE_TASKS, "$COLUMN_ID=?", arrayOf(taskId.toString()))
        db.close()
        return success
    }
}