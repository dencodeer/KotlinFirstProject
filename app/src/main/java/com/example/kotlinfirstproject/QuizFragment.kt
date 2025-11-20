package com.example.kotlinfirstproject

import android.content.Context
import android.content.SharedPreferences
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.example.kotlinfirstproject.databinding.FragmentQuizBinding
import com.google.android.material.checkbox.MaterialCheckBox
import kotlinx.coroutines.launch

class QuizFragment : Fragment() {

    private var _binding: FragmentQuizBinding? = null
    private val binding get() = _binding!!
    private lateinit var sharedPreferences: SharedPreferences
    private lateinit var database: AppDatabase

    private var currentQuestionIndex = 0
    private var userAnswers = mutableListOf<Int>()
    private var questions = listOf<Question>()
    private var multipleChoiceAnswers = mutableSetOf<Int>()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentQuizBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        sharedPreferences = requireActivity().getSharedPreferences("app_prefs", Context.MODE_PRIVATE)
        database = AppDatabase.getDatabase(requireContext())

        val userName = sharedPreferences.getString("user_name", "Пользователь")
        binding.tvWelcome.text = "Добро пожаловать, $userName!"

        loadQuestions()

        binding.btnNextQuestion.setOnClickListener {
            if (currentQuestionIndex == 3) {
                if (multipleChoiceAnswers.isNotEmpty()) {
                    val answerMask = multipleChoiceAnswers.fold(0) { acc, answer -> acc or (1 shl (answer - 1)) }
                    userAnswers.add(answerMask)
                    currentQuestionIndex++

                    if (currentQuestionIndex < questions.size) {
                        showQuestion(questions[currentQuestionIndex])
                    } else {
                        navigateToResults()
                    }
                } else {
                    android.widget.Toast.makeText(requireContext(), "Выберите хотя бы один вариант ответа!", android.widget.Toast.LENGTH_SHORT).show()
                }
            } else {
                val selectedAnswer = getSelectedAnswer()
                if (selectedAnswer != -1) {
                    userAnswers.add(selectedAnswer)
                    currentQuestionIndex++

                    if (currentQuestionIndex < questions.size) {
                        showQuestion(questions[currentQuestionIndex])
                    } else {
                        navigateToResults()
                    }
                } else {
                    android.widget.Toast.makeText(requireContext(), "Выберите вариант ответа!", android.widget.Toast.LENGTH_SHORT).show()
                }
            }
        }

        setupCheckboxListeners()
    }

    private fun setupCheckboxListeners() {
        binding.checkboxOption1.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) multipleChoiceAnswers.add(1) else multipleChoiceAnswers.remove(1)
        }
        binding.checkboxOption2.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) multipleChoiceAnswers.add(2) else multipleChoiceAnswers.remove(2)
        }
        binding.checkboxOption3.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) multipleChoiceAnswers.add(3) else multipleChoiceAnswers.remove(3)
        }
        binding.checkboxOption4.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) multipleChoiceAnswers.add(4) else multipleChoiceAnswers.remove(4)
        }
    }

    private fun loadQuestions() {
        lifecycleScope.launch {
            questions = database.questionDao().getAllQuestions()
            if (questions.isNotEmpty()) {
                showQuestion(questions[currentQuestionIndex])
            }
        }
    }

    private fun showQuestion(question: Question) {
        binding.tvQuestion.text = question.questionText

        when (currentQuestionIndex) {
            1 -> {
                binding.imageContainer.visibility = View.VISIBLE
                binding.imageCode1.visibility = View.VISIBLE
                binding.imageCode2.visibility = View.VISIBLE
                binding.imageCode3.visibility = View.GONE

                binding.imageCode1.setImageResource(R.drawable.question2_option1)
                binding.imageCode2.setImageResource(R.drawable.question2_option2)
            }
            2 -> {
                binding.imageContainer.visibility = View.VISIBLE
                binding.imageCode1.visibility = View.GONE
                binding.imageCode2.visibility = View.GONE
                binding.imageCode3.visibility = View.VISIBLE

                binding.imageCode3.setImageResource(R.drawable.question3_code)
            }
            else -> {
                binding.imageContainer.visibility = View.GONE
            }
        }

        if (currentQuestionIndex == 3) {
            binding.radioGroupAnswers.visibility = View.GONE
            binding.checkboxContainer.visibility = View.VISIBLE

            binding.checkboxOption1.text = question.option1
            binding.checkboxOption2.text = question.option2
            binding.checkboxOption3.text = question.option3
            binding.checkboxOption4.text = question.option4

            binding.checkboxOption1.isChecked = false
            binding.checkboxOption2.isChecked = false
            binding.checkboxOption3.isChecked = false
            binding.checkboxOption4.isChecked = false
            multipleChoiceAnswers.clear()
        } else {
            binding.radioGroupAnswers.visibility = View.VISIBLE
            binding.checkboxContainer.visibility = View.GONE

            binding.radioOption1.text = question.option1
            binding.radioOption2.text = question.option2
            binding.radioOption3.text = question.option3
            binding.radioOption4.text = question.option4

            binding.radioGroupAnswers.clearCheck()
        }

        binding.btnNextQuestion.text = if (currentQuestionIndex == questions.size - 1) {
            "Завершить тест"
        } else {
            "Следующий вопрос"
        }

        binding.tvProgress.text = "Вопрос ${currentQuestionIndex + 1} из ${questions.size}"
    }

    private fun getSelectedAnswer(): Int {
        return when (binding.radioGroupAnswers.checkedRadioButtonId) {
            R.id.radioOption1 -> 1
            R.id.radioOption2 -> 2
            R.id.radioOption3 -> 3
            R.id.radioOption4 -> 4
            else -> -1
        }
    }

    private fun navigateToResults() {
        val score = calculateScore()
        sharedPreferences.edit().putInt("quiz_score", score).apply()
        sharedPreferences.edit().putInt("total_questions", questions.size).apply()

        findNavController().navigate(R.id.action_quizFragment_to_resultsFragment)
    }

    private fun calculateScore(): Int {
        var score = 0
        for (i in questions.indices) {
            if (i < userAnswers.size) {
                if (i == 3) {
                    val correctMask = (1 shl 0) or (1 shl 2)
                    if (userAnswers[i] == correctMask) {
                        score++
                    }
                } else {
                    if (userAnswers[i] == questions[i].correctAnswer) {
                        score++
                    }
                }
            }
        }
        return score
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}