package com.game

class Board(private val size: Int = 3) {
    private val board: Array<Array<Player?>> = Array(size) { Array(size) { null } }

    fun makeMove(row: Int, col: Int, player: Player): Boolean {
        if (!isValidMove(row, col)) return false
        board[row][col] = player
        return true
    }

    fun isValidMove(row: Int, col: Int): Boolean {
        return row in 0 until size && 
               col in 0 until size && 
               board[row][col] == null
    }

    fun checkWinner(): Player? {
        // Check rows
        for (row in 0 until size) {
            if (checkLine(row, 0, 0, 1)) return board[row][0]
        }

        // Check columns
        for (col in 0 until size) {
            if (checkLine(0, col, 1, 0)) return board[0][col]
        }

        // Check diagonals
        if (checkLine(0, 0, 1, 1)) return board[0][0]
        if (checkLine(0, size - 1, 1, -1)) return board[0][size - 1]

        return null
    }

    private fun checkLine(startRow: Int, startCol: Int, rowDelta: Int, colDelta: Int): Boolean {
        val player = board[startRow][startCol] ?: return false
        var row = startRow
        var col = startCol

        for (i in 1 until size) {
            row += rowDelta
            col += colDelta
            if (board[row][col] != player) return false
        }
        return true
    }

    fun isFull(): Boolean {
        return board.all { row -> row.all { it != null } }
    }

    fun display() {
        println("\n Current Board:")
        println("  " + (0 until size).joinToString(" ") { "$it" })
        for (i in 0 until size) {
            print("$i ")
            for (j in 0 until size) {
                print(board[i][j]?.symbol ?: '.')
                print(" ")
            }
            println()
        }
        println()
    }

    fun reset() {
        for (i in 0 until size) {
            for (j in 0 until size) {
                board[i][j] = null
            }
        }
    }
} 