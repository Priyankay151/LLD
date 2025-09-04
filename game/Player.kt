package com.game

enum class Player(val symbol: Char) {
    X('X'),
    O('O');

    fun next(): Player = when (this) {
        X -> O
        O -> X
    }
} 