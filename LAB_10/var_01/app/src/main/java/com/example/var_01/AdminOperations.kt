package com.example.var_01

interface AdminOperations {

    suspend fun addBook(
        title: String,
        author: String
    ): String
}