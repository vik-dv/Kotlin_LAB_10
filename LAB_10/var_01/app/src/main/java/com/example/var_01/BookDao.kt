package com.example.var_01

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import androidx.room.Delete

@Dao
interface BookDao {

    // Добавление книги
    @Insert
    suspend fun insert(book: Book)

    // Получение всех книг
    @Query("SELECT * FROM books ORDER BY id")
    suspend fun getAllBooks(): List<Book>

    // Поиск доступной книги
    @Query("""
        SELECT * FROM books
        WHERE title = :title
        AND isAvailable = 1
        ORDER BY id
        LIMIT 1
    """)
    suspend fun findAvailableBook(title: String): Book?

    // Обновление книги
    @Update
    suspend fun update(book: Book)

    // Выдача книги
    @Query("""
        UPDATE books
        SET isAvailable = 0
        WHERE id = :id
        AND isAvailable = 1
    """)
    suspend fun borrowBook(id: Int): Int

    // Удаление книги
    @Delete
    suspend fun delete(book: Book)

    // Количество книг
    @Query("SELECT COUNT(*) FROM books")
    suspend fun getCount(): Int
}