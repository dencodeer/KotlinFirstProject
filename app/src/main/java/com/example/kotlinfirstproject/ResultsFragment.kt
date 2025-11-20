package com.example.kotlinfirstproject

import android.content.Context
import android.content.SharedPreferences
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.example.kotlinfirstproject.databinding.FragmentResultsBinding

class ResultsFragment : Fragment() {

    private var _binding: FragmentResultsBinding? = null
    private val binding get() = _binding!!
    private lateinit var sharedPreferences: SharedPreferences

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentResultsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        sharedPreferences = requireActivity().getSharedPreferences("app_prefs", Context.MODE_PRIVATE)

        val userName = sharedPreferences.getString("user_name", "Пользователь")
        val score = sharedPreferences.getInt("quiz_score", 0)
        val totalQuestions = sharedPreferences.getInt("total_questions", 5)

        val resultMessage = getResultMessage(score, totalQuestions)

        val resultText = """
            $userName, ваш результат теста:
            
            Правильных ответов: $score из $totalQuestions
            
            $resultMessage
        """.trimIndent()

        binding.tvResults.text = resultText

        setupLottieAnimation(score, totalQuestions)

        binding.btnRestart.setOnClickListener {
            findNavController().navigate(R.id.action_resultsFragment_to_registrationFragment)
        }
    }

    private fun setupLottieAnimation(score: Int, total: Int) {
        val percentage = score.toDouble() / total.toDouble() * 100

        when {
            percentage >= 60 -> {
                binding.lottieResults.setAnimation(R.raw.success)
                binding.lottieResults.playAnimation()
            }
            else -> {
                binding.lottieResults.setAnimation(R.raw.failure)
                binding.lottieResults.playAnimation()
            }
        }
    }

    private fun getResultMessage(score: Int, total: Int): String {
        val percentage = score.toDouble() / total.toDouble() * 100
        return when {
            percentage >= 80 -> "Отличный результат! Вы хорошо знаете Kotlin! 🎉"
            percentage >= 60 -> "Хороший результат! Есть что повторить. 👍"
            percentage >= 40 -> "Неплохо, но нужно больше практики! 📚"
            else -> "Пора изучать Kotlin более внимательно! 💪"
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}