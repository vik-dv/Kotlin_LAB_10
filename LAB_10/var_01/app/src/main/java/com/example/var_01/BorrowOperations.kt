package com.example.var_01

interface BorrowOperations {

    suspend fun borrowBook(title: String): String
}