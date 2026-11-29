package com.example.var_01

class Library(
    private val bookDao: BookDao
) : LibraryCatalog,
    BorrowOperations,
    AdminOperations {

    // Получение каталога
    override suspend fun getBooks(): List<Book> {

        return bookDao.getAllBooks()
    }

    // Добавление книги
    override suspend fun addBook(
        title: String,
        author: String
    ): String {

        if (title.isBlank() || author.isBlank()) {
            return "Заполните все поля"
        }

        val book = Book(
            title = title,
            author = author
        )

        bookDao.insert(book)

        return "Книга \"$title\" добавлена"
    }

    // Получение книги напрокат
    override suspend fun borrowBook(
        title: String
    ): String {

        if (title.isBlank()) {
            return "Введите название книги"
        }

        val books = bookDao.getAllBooks()

        for (book in books) {

            if (book.title.equals(
                    title,
                    ignoreCase = true
                ) && book.isAvailable
            ) {

                val updated = bookDao.borrowBook(book.id)

                if (updated > 0) {
                    return "Книга \"$title\" выдана"
                }
            }
        }

        return "Книга не найдена или недоступна"
    }
}