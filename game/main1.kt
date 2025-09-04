package com.game

fun main() {
    val game = Game()
    println("Welcome to Tic Tac Toe!")
    println("Enter moves in format: row col (e.g., '1 2')")
    println("Or type 'reset' to start over, 'quit' to exit")
    game.reset()

    while (true) {
        print("Enter your move: ")
        val input = readLine() ?: continue

        when {
            input.equals("quit", ignoreCase = true) -> {
                println("Thanks for playing!")
                break
            }
            input.equals("reset", ignoreCase = true) -> {
                game.reset()
                continue
            }
            else -> {
                try {
                    val (row, col) = input.split(" ").map { it.toInt() }
                    game.play(row, col)
                } catch (e: Exception) {
                    println("Invalid input! Please use format: row col (e.g., '1 2')")
                }
            }
        }
    }
}
