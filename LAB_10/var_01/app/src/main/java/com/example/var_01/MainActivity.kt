package com.example.var_01

import android.os.Bundle
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private lateinit var database: LibraryDatabase
    private lateinit var library: Library

    private lateinit var reader: Reader
    private lateinit var administrator: Administrator

    private lateinit var textBooks: TextView
    private lateinit var spinnerRole: Spinner
    private lateinit var editTitle: EditText
    private lateinit var editAuthor: EditText
    private lateinit var btnAdd: Button
    private lateinit var btnBorrow: Button

    override fun onCreate(savedInstanceState: Bundle?) {

        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // Подключение базы данных
        database = LibraryDatabase.getDatabase(this)

        // Создание объекта библиотеки
        library = Library(database.bookDao())

        // Создание пользователей
        reader = Reader("Читатель", library)

        administrator = Administrator(
            "Администратор",
            library
        )

        // Получение элементов интерфейса
        textBooks = findViewById(R.id.textBooks)
        spinnerRole = findViewById(R.id.spinnerRole)
        editTitle = findViewById(R.id.editTitle)
        editAuthor = findViewById(R.id.editAuthor)
        btnAdd = findViewById(R.id.btnAdd)
        btnBorrow = findViewById(R.id.btnBorrow)

        // Категории пользователей
        val roles = arrayOf(
            "Читатель",
            "Администратор"
        )

        val adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            roles
        )

        adapter.setDropDownViewResource(
            android.R.layout.simple_spinner_dropdown_item
        )

        spinnerRole.adapter = adapter

        // Выбор категории пользователя
        spinnerRole.onItemSelectedListener =
            object : AdapterView.OnItemSelectedListener {

                override fun onItemSelected(
                    parent: AdapterView<*>?,
                    view: View?,
                    position: Int,
                    id: Long
                ) {

                    if (position == 0) {

                        // Читатель
                        btnBorrow.visibility = View.VISIBLE
                        btnAdd.visibility = View.GONE
                        editAuthor.visibility = View.GONE

                    } else {

                        // Администратор
                        btnBorrow.visibility = View.GONE
                        btnAdd.visibility = View.VISIBLE
                        editAuthor.visibility = View.VISIBLE
                    }

                    lifecycleScope.launch {
                        showBooks()
                    }
                }

                override fun onNothingSelected(
                    parent: AdapterView<*>?
                ) {
                }
            }

        // Добавление книги
        btnAdd.setOnClickListener {

            val title = editTitle.text.toString().trim()
            val author = editAuthor.text.toString().trim()

            lifecycleScope.launch {

                val result = administrator.addBook(
                    title,
                    author
                )

                Toast.makeText(
                    this@MainActivity,
                    result,
                    Toast.LENGTH_SHORT
                ).show()

                showBooks()
            }
        }

        // Получение книги напрокат
        btnBorrow.setOnClickListener {

            val title = editTitle.text.toString().trim()

            lifecycleScope.launch {

                val result = reader.borrowBook(title)

                Toast.makeText(
                    this@MainActivity,
                    result,
                    Toast.LENGTH_SHORT
                ).show()

                showBooks()
            }
        }

        // Первоначальная загрузка каталога
        lifecycleScope.launch {
            showBooks()
        }
    }

    // Отображение каталога
    private suspend fun showBooks() {

        val books: List<Book>

        if (spinnerRole.selectedItemPosition == 0) {

            books = reader.getBooks()

        } else {

            books = administrator.getBooks()
        }

        if (books.isEmpty()) {

            textBooks.text = "Каталог пуст"

            return
        }

        val result = StringBuilder()

        for (book in books) {

            val status: String

            if (book.isAvailable) {
                status = "Доступна"
            } else {
                status = "Выдана"
            }

            result.append("ID: ${book.id}\n")
            result.append("Название: ${book.title}\n")
            result.append("Автор: ${book.author}\n")
            result.append("Статус: $status\n\n")
        }

        textBooks.text = result.toString()
    }
}