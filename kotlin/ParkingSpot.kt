package src.main.kotlin

class ParkingSpot{
    var spotNumber : Int
    var isFree : Boolean
    var vehicleType : VehicleTypeEnum.VehicleType
    var isActive : Boolean = true

    constructor(spotNumber: Int, isFree: Boolean, vehicleType: VehicleTypeEnum.VehicleType) {
        this.spotNumber = spotNumber
        this.isFree = isFree
        this.vehicleType = vehicleType
    }
}

open class ParkingSpotFactory{
//    companion object{
        private var spotNumber : Int = 0
        open fun createParkingSpot(vehicleType: VehicleTypeEnum.VehicleType) : ParkingSpot{
            spotNumber += 1
            return ParkingSpot(spotNumber, true, vehicleType)
        }
//    }
}

class ParkingSpotManager{
    var parkingSpots : MutableList<ParkingSpot> = mutableListOf()

    fun addParkingSpot(parkingSpot: ParkingSpot){
        parkingSpots.add(parkingSpot)
    }

    fun getFreeSpotForVehicleType(vehicleType: VehicleTypeEnum.VehicleType) : ParkingSpot?{
        for(spot in parkingSpots){
            if(spot.isFree && spot.vehicleType == vehicleType && spot.isActive){
                return spot
            }
        }
        return null
    }

    fun freeParkingSpot(spotNumber: Int){
        for(spot in parkingSpots){
            if(spot.spotNumber == spotNumber){
                spot.isFree = true
                return
            }
        }
    }

//    fun deactivateParkingSpot(spotNumber: Int){
//        for(spot in parkingSpots){
//            if(spot.spotNumber == spotNumber){
//                spot.isActive = false
//                return
//            }
//        }
//    }

    fun allotParkingSpot(spotNumber: Int){
        for(spot in parkingSpots){
            if(spot.spotNumber == spotNumber){
                spot.isFree = false
                return
            }
        }
    }
}