package src.main.kotlin
import src.main.kotlin.VehicleTypeEnum.VehicleType

class Vehicle(val type: VehicleType, val number: String) {
    var vehicleNumber : String = number
    var vehicleType : VehicleType = type
}