package com.elevator

class Elevator(val totalFloors: Int, val elevatorID: Int) {
    var elevatorName : String = "Elevator $elevatorID"
    var currentFloor : Int = 0
    var door : Door = Door()
    var Externaldisplay : Display = Display()
    var internalDisplay : Display = Display()
    var internalButtons : MutableList<Button> = mutableListOf()
    init {
        for (i in 0 until totalFloors){
            var button = Button()
            button.floorNumber = i
            internalButtons.add(button)
        }
    }
    var direction : Direction = Direction.IDLE
    var isMoving : Boolean = false
    var moveQueue : MutableList<Int> = mutableListOf()
    var pendingRequests : MutableList<Int> = mutableListOf()
}

