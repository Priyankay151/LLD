package com.elevator

fun main(){
    println("Welcome to the elevator system!")

    println("Implementing a levator system here, please walk thorough with me in my this journey and motive me to keep growing and growing and growing and growing and growing and growing and growing and growing and growing and growing ans growing ")

    val Building1 = Building("Skyline Tower", 10, 3)
    println("Building Name: ${Building1.buildingName}, Total Floors: ${Building1.totalFloors}, Total Elevators: ${Building1.totalElevators}")

    for (i in 0 until Building1.totalFloors){
        var floor = Floor(i)
        Building1.floors.add(floor)
    }
    for (j in 0 until Building1.totalElevators){
        var elevator = Elevator(Building1.totalFloors, j+1)
        Building1.elevators.add(elevator)
    }
    println("Floors in the building:")
    for (floor in Building1.floors){
        println("Floor Number: ${floor.floorNumber}")
        floor.display.showDisplay()
    }
    println("Elevators in the building:")
    for (elevator in Building1.elevators){
        println("Elevator Name: ${elevator.elevatorName}")
        elevator.Externaldisplay.showDisplay()
    }

    val controller = ElevatorController(Building1)
    controller.startElevatorSystem()
    controller.requestElevator(0, Direction.UP)
    controller.requestElevator(3, Direction.UP)
    controller.requestElevator(5, Direction.DOWN)

    controller.requestElevator(9, Direction.DOWN)
    controller.requestElevator(2, Direction.UP)

    controller.requestElevator(7, Direction.DOWN)
    controller.requestElevator(4, Direction.UP)

    controller.requestElevator(6, Direction.DOWN)
    controller.requestElevator(1, Direction.UP)


    controller.stopElevatorSystem()
    println("Thank you for using the elevator system!")

}
