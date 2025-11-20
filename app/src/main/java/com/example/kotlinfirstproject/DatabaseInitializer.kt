package com.example.kotlinfirstproject

import android.content.Context
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class DatabaseInitializer(private val context: Context) {

    fun initializeDatabase() {
        CoroutineScope(Dispatchers.IO).launch {
            val database = AppDatabase.getDatabase(context)
            val questionDao = database.questionDao()

            if (questionDao.getQuestionCount() == 0) {
                val questions = listOf(
                    Question(
                        id = 1,
                        questionText = "В строчке кода Kotlin 'val VarName : Type' представлена общая форма объявления переменной, предназначенной только для чтения...",
                        option1 = "с начальной инициализацией",
                        option2 = "с частичной инициализацией",
                        option3 = "с инициализацией по мере объявления переменной",
                        option4 = "без начальной инициализации",
                        correctAnswer = 1
                    ),
                    Question(
                        id = 2,
                        questionText = "Какой вариант кода на Kotlin соответствует императивной реализации цикла?",
                        option1 = "Вариант 1 (с циклом while)",
                        option2 = "Вариант 2 (с хвостовой рекурсией)",
                        option3 = "Оба варианта",
                        option4 = "Ни один вариант",
                        correctAnswer = 1
                    ),
                    Question(
                        id = 3,
                        questionText = "______ подразумевает разбиение функции многих переменных в последовательность вызовов нескольких функций одного аргумента.",
                        option1 = "Каррирование",
                        option2 = "Композиция",
                        option3 = "Аппликация",
                        option4 = "Частичное применение",
                        correctAnswer = 1
                    ),
                    Question(
                        id = 4,
                        questionText = "Укажите все верные утверждения о языке Kotlin:",
                        option1 = "Kotlin можно интегрировать с Maven, Gradle и другими системами сборки",
                        option2 = "Поддерживается повышение функциональности любых классов без необходимости описания новых классов",
                        option3 = "Компилируется в байткод JVM или в JavaScript посредством LLVM",
                        option4 = "Более громоздкий программный код, по сравнению с языками-предшественниками",
                        correctAnswer = 3 // Правильные ответы: 1 и 3
                    ),
                    Question(
                        id = 5,
                        questionText = "Как называется подход к описанию функций, который позволяет зафиксировать некоторые параметры функции и получить функцию с меньшим количеством аргументов (Kotlin)?",
                        option1 = "Каррирование",
                        option2 = "Замыкание",
                        option3 = "Рекурсия",
                        option4 = "Инкапсуляция",
                        correctAnswer = 1
                    )
                )

                questionDao.insertAll(questions)
            }
        }
    }
}