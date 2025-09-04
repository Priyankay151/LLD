package com.elevator

class Door{
    var isOpen: Boolean = false

    fun open() {
        isOpen = true
        println("Door is opening.")
    }

    fun close() {
        isOpen = false
        println("Door is closing.")
    }
}