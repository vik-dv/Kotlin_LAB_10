package com.example.var_01

class Administrator(
    val name: String,
    library: Library
) : LibraryCatalog by library,
    AdminOperations by library