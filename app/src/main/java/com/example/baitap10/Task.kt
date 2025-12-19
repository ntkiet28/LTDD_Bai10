package com.example.baitap10

data class Task(
    val id: Int = -1,
    val userId: String, // ID của người dùng từ Firebase
    val title: String,
    val description: String
)