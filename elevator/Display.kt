package com.elevator

class Display{
    var floorNumber : Int = 0
    var direction : Direction = Direction.IDLE

    fun showDisplay(){
        println("Floor: $floorNumber, Direction: $direction")
    }

    fun updateDisplay(floor: Int, dir: Direction){
        floorNumber = floor
        direction = dir
        showDisplay()
    }
}

//class InternalDisplay{
//    var floorNumber : Int = 0
//    var direction : String = "UP"
//
//    fun showDisplay(){
//        println("Floor: $floorNumber, Direction: $direction")
//    }
//
//    fun updateDisplay(floor: Int, dir: String){
//        floorNumber = floor
//        direction = dir
//        showDisplay()
//    }
//
//}