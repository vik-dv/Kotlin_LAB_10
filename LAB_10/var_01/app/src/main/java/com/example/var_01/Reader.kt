package com.example.var_01

class Reader(
    val name: String,
    library: Library
) : LibraryCatalog by library,
    BorrowOperations by library