package com.example.var_01

interface LibraryCatalog {

    suspend fun getBooks(): List<Book>
}