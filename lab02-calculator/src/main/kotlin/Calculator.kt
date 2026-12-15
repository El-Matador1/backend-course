fun add(a: Double, b: Double): Double = a + b

fun subtract(a: Double, b: Double): Double = a - b

fun multiply(a: Double, b: Double): Double = a * b

fun divide(a: Double, b: Double): Double {
    if (b == 0.0) {
        throw IllegalArgumentException("Cannot divide by zero")
    }
    return a / b
}

fun parseNumber(input: String?): Double? {
    return input?.trim()?.toDoubleOrNull()
}

fun calculate(first: Double, operator: String, second: Double): Double {
    return when (operator.trim()) {
        "+" -> add(first, second)
        "-" -> subtract(first, second)
        "*" -> multiply(first, second)
        "/" -> divide(first, second)
        else -> throw IllegalArgumentException("Unknown operator: $operator")
    }
}

fun main() {
    println("Welcome to the Kotlin Calculator!")
    println("Enter 'quit' to exit.")

    while (true) {
        print("Enter first number: ")
        val firstInput = readlnOrNull() ?: break
        if (firstInput.trim().equals("quit", ignoreCase = true)) break

        val first = parseNumber(firstInput)
        if (first == null) {
            println("Invalid number. Try again.")
            continue
        }

        print("Enter operator (+, -, *, /): ")
        val operator = readlnOrNull() ?: break
        if (operator.trim().equals("quit", ignoreCase = true)) break

        print("Enter second number: ")
        val secondInput = readlnOrNull() ?: break
        if (secondInput.trim().equals("quit", ignoreCase = true)) break

        val second = parseNumber(secondInput)
        if (second == null) {
            println("Invalid number. Try again.")
            continue
        }

        val result = try {
            calculate(first, operator, second)
        } catch (e: IllegalArgumentException) {
            println("Error: ${e.message}")
            continue
        }

        println("Result: $result")
        println()
    }

    println("Goodbye!")
}
