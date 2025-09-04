package com.elevator

class Building(val name: String, val numFloors: Int, val numElevators: Int) {
    var floors : MutableList<Floor> = mutableListOf()
    var elevators : MutableList<Elevator> = mutableListOf()
    var totalFloors : Int = numFloors
    var totalElevators : Int = numElevators
    var buildingName : String = name
}