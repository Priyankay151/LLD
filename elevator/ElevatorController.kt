package com.elevator

class ElevatorController (val building : Building){
    var elevators : MutableList<Elevator> = building.elevators
//    var floors : MutableList<Floor> = building.floors

    fun requestElevator(floorNumber : Int, directionRequested:Direction) {
        var assignedElevator: Elevator? = null
        var minTimeToReach: Int = Int.MAX_VALUE

        for (elevator in elevators) {
            if (elevator.direction == Direction.IDLE) {
                var currentFloor = elevator.currentFloor
                var timeToReach = kotlin.math.abs(currentFloor - floorNumber)
                if (timeToReach < minTimeToReach) {
                    minTimeToReach = timeToReach
                    assignedElevator = elevator
                }
            } else if (elevator.direction == Direction.UP && directionRequested == Direction.UP) {
                if (floorNumber >= elevator.currentFloor) {
                    var currentFloor = elevator.currentFloor
                    var timeToReach = kotlin.math.abs(currentFloor - floorNumber)
                    if (timeToReach < minTimeToReach) {
                        minTimeToReach = timeToReach
                        assignedElevator = elevator
                    }
                } else {
                    var currentFloor = elevator.currentFloor
                    var lastUpFloor =
                        if (elevator.moveQueue.isNotEmpty()) elevator.moveQueue.maxOrNull()!! else currentFloor
                    var lastDownFloor =
                        if (elevator.pendingRequests.isNotEmpty()) elevator.pendingRequests.minOrNull()!! else lastUpFloor
                    var timeToReach =
                        kotlin.math.abs(currentFloor - lastUpFloor) + kotlin.math.abs(lastUpFloor - lastDownFloor) + kotlin.math.abs(
                            lastDownFloor - floorNumber
                        )
                    if (timeToReach < minTimeToReach) {
                        minTimeToReach = timeToReach
                        assignedElevator = elevator
                    }
                }

            } else if (elevator.direction == Direction.DOWN && directionRequested == Direction.DOWN) {
                if (floorNumber <= elevator.currentFloor) {
                    var currentFloor = elevator.currentFloor
                    var timeToReach = kotlin.math.abs(currentFloor - floorNumber)
                    if (timeToReach < minTimeToReach) {
                        minTimeToReach = timeToReach
                        assignedElevator = elevator
                    }
                } else {
                    var currentFloor = elevator.currentFloor
                    var lastDownFloor =
                        if (elevator.moveQueue.isNotEmpty()) elevator.moveQueue.minOrNull()!! else currentFloor
                    var lastUpFloor =
                        if (elevator.pendingRequests.isNotEmpty()) elevator.pendingRequests.maxOrNull()!! else lastDownFloor
                    var timeToReach =
                        kotlin.math.abs(currentFloor - lastDownFloor) + kotlin.math.abs(lastDownFloor - lastUpFloor) + kotlin.math.abs(
                            lastUpFloor - floorNumber
                        )
                    if (timeToReach < minTimeToReach) {
                        minTimeToReach = timeToReach
                        assignedElevator = elevator
                    }
                }

            }

        }
        if (assignedElevator != null) {
            println("Assigned Elevator: ${assignedElevator.elevatorName} to Floor: $floorNumber")
            if(assignedElevator.direction == Direction.IDLE ){
                assignedElevator.moveQueue.add(floorNumber)
            }
            else if(assignedElevator.direction == Direction.UP ){
                if(floorNumber >= assignedElevator.currentFloor)
                    assignedElevator.moveQueue.add(floorNumber)
                else
                assignedElevator.pendingRequests.add(floorNumber)
            }
            else if(assignedElevator.direction == Direction.DOWN){
                if(floorNumber <= assignedElevator.currentFloor)
                    assignedElevator.moveQueue.add(floorNumber)
                else
                assignedElevator.pendingRequests.add(floorNumber)
            }
        }
//        shouldn't be called ever
        else {
            println("All elevators are busy. Please wait.")
        }
    }

    fun stepSimulation(){
        for(elevator in elevators){
            if(elevator.moveQueue.isNotEmpty()){
                var targetFloor = elevator.moveQueue.first()
                if(elevator.currentFloor < targetFloor){
                    elevator.currentFloor += 1
                    elevator.direction = Direction.UP
                    elevator.isMoving = true
                }
                else if(elevator.currentFloor > targetFloor){
                    elevator.currentFloor -= 1
                    elevator.direction = Direction.DOWN
                    elevator.isMoving = true
                }
                if(elevator.currentFloor == targetFloor){
                    println("${elevator.elevatorName} reached Floor ${elevator.currentFloor}")
//                    elevator.door.openDoor()
                    elevator.moveQueue.removeAt(0)
                    if(elevator.moveQueue.isEmpty() && elevator.pendingRequests.isEmpty()){
                        elevator.direction = Direction.IDLE
                        elevator.isMoving = false
                    }
                    else if(elevator.moveQueue.isEmpty() && elevator.pendingRequests.isNotEmpty()){
                        if(elevator.direction == Direction.UP){
                            elevator.moveQueue.addAll(elevator.pendingRequests.sorted())
                        }
                        else if(elevator.direction == Direction.DOWN){
                            elevator.moveQueue.addAll(elevator.pendingRequests.sortedDescending())
                        }
                        elevator.pendingRequests.clear()
                    }
//                    elevator.door.closeDoor()
                }
                elevator.Externaldisplay.updateDisplay(elevator.currentFloor, elevator.direction)
                elevator.internalDisplay.updateDisplay(elevator.currentFloor, elevator.direction)
            }
            else{
                if(elevator.pendingRequests.isNotEmpty()){
                    if(elevator.direction == Direction.UP){
                        elevator.moveQueue.addAll(elevator.pendingRequests.sorted())
                    }
                    else if(elevator.direction == Direction.DOWN){
                        elevator.moveQueue.addAll(elevator.pendingRequests.sortedDescending())
                    }
                    elevator.pendingRequests.clear()
                }
                else{
                    elevator.direction = Direction.IDLE
                    elevator.isMoving = false
                }
            }
        }
    }

    fun internalRequestElevator(elevator: Elevator, floorNumber: Int){
        if(floorNumber < 0 || floorNumber >= building.totalFloors){
            println("Invalid floor number")
            return
        }
        if(elevator.direction == Direction.IDLE){
            elevator.moveQueue.add(floorNumber)
        }
        else if(elevator.direction == Direction.UP){
            if(floorNumber >= elevator.currentFloor) {
                elevator.moveQueue.add(floorNumber)
                elevator.moveQueue.sort()
            }
            else {
                elevator.pendingRequests.add(floorNumber)
//                elevator.pendingRequests.sortDescending()
            }
        }
        else if(elevator.direction == Direction.DOWN){
            if(floorNumber <= elevator.currentFloor) {
                elevator.moveQueue.add(floorNumber)
                elevator.moveQueue.sortDescending()
            }
            else
                elevator.pendingRequests.add(floorNumber)
        }
        println("Internal request in ${elevator.elevatorName} to Floor: $floorNumber")
    }


}