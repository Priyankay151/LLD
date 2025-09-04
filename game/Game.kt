package com.game

class Game(private val board: Board = Board()) {
    private var currentPlayer: Player = Player.X
    private var gameStatus: GameStatus = GameStatus.PLAYING

    enum class GameStatus {
        PLAYING,
        WON,
        DRAW
    }

    fun play(row: Int, col: Int): Boolean {
        if (gameStatus != GameStatus.PLAYING) {
            println("Game is already over!")
            return false
        }

        if (!board.makeMove(row, col, currentPlayer)) {
            println("Invalid move! Try again.")
            return false
        }

        board.display()
        updateGameStatus()
        
        if (gameStatus == GameStatus.PLAYING) {
            currentPlayer = currentPlayer.next()
            println("${currentPlayer.name}'s turn")
        } else {
            announceResult()
        }

        return true
    }

    private fun updateGameStatus() {
        val winner = board.checkWinner()
        gameStatus = when {
            winner != null -> GameStatus.WON
            board.isFull() -> GameStatus.DRAW
            else -> GameStatus.PLAYING
        }
    }

    private fun announceResult() {
        when (gameStatus) {
            GameStatus.WON -> println("Player ${currentPlayer.name} wins!")
            GameStatus.DRAW -> println("It's a draw!")
            GameStatus.PLAYING -> {} // Do nothing
        }
    }

    fun reset() {
        board.reset()
        currentPlayer = Player.X
        gameStatus = GameStatus.PLAYING
        println("New game started! ${currentPlayer.name}'s turn")
        board.display()
    }

    fun getCurrentPlayer(): Player = currentPlayer
    fun getGameStatus(): GameStatus = gameStatus
} 