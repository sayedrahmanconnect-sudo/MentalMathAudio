package com.example.mentalmathaudio

import kotlin.random.Random

enum class Operation(val symbol: String, val audioFile: String) {
    ADDITION("+", "operations/op_plus.wav"),
    SUBTRACTION("-", "operations/op_minus.wav"),
    MULTIPLICATION("×", "operations/op_multiply.wav"),
    DIVISION("÷", "operations/op_divide.wav")
}

data class Question(
    val operand1: Int,
    val operand2: Int,
    val operation: Operation,
    val answer: Int
) {
    fun getAudioSequence(): List<String> {
        val list = mutableListOf<String>()
        list.addAll(NumberToAudioConverter.getAudioSequence(operand1))
        list.add(operation.audioFile)
        list.addAll(NumberToAudioConverter.getAudioSequence(operand2))
        return list
    }
}

object MathQuestionGenerator {

    fun generateQuestion(
        difficulty: String, // "Easy", "Medium", "Hard", "Custom"
        selectedOperations: Set<Operation>,
        rangeMin: Int = 1,
        rangeMax: Int = 20
    ): Question {
        if (selectedOperations.isEmpty()) throw IllegalArgumentException("No operations selected")

        val op = selectedOperations.random()
        
        // Define ranges based on difficulty if not Custom
        // Define ranges based on difficulty if not Custom
        val (min, max) = when (difficulty) {
            "Easy" -> 1 to 20
            "Medium" -> 21 to 100 
            "Hard" -> 101 to 1000 
            else -> 1 to 20 // Explicit default
        }

        var num1 = Random.nextInt(min, max + 1)
        var num2 = Random.nextInt(min, max + 1)

        // Adjust for valid answers based on operation
        return when (op) {
            Operation.ADDITION -> {
                Question(num1, num2, op, num1 + num2)
            }
            Operation.SUBTRACTION -> {
                // Ensure positive result for standard mental math (usually)
                if (num1 < num2) {
                    val temp = num1; num1 = num2; num2 = temp
                }
                Question(num1, num2, op, num1 - num2)
            }
            Operation.MULTIPLICATION -> {
                // For multiplication, maybe limit range slightly to avoid massive numbers?
                // E.g. Medium 1-100 * 1-100 = 10000. 
                // Let's stick to the generated range logic for now.
                Question(num1, num2, op, num1 * num2)
            }
            Operation.DIVISION -> {
                // Ensure integer division result
                // Generate answer first, then multiply
                val answer = Random.nextInt(min, max + 1) // Using same range for answer? Or factor?
                // Start with smaller factors usually
                // Logic: num1 / num2 = answer.
                // num2 * answer = num1.
                // Let's generate num2 and answer within range/10 maybe? Or just sqrt(max)?
                // Simple approach: num2 is [1..20], answer is [1..20] for easy.
                // General approach:
                val divisor = if(max > 1) Random.nextInt(1, 13) else 1 // Cap divisor for mental math sanity usually
                val quot = Random.nextInt(1, max)
                num2 = divisor
                val dividend = divisor * quot
                num1 = dividend
                
                Question(num1, num2, op, quot)
            }
        }
    }
}
