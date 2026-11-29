package com.example.var_01

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "books")
data class Book(

    val title: String,

    val author: String,

    var isAvailable: Boolean = true,

    @PrimaryKey(autoGenerate = true)
    val id: Int = 0
)