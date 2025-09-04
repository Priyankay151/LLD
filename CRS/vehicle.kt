package com.CRS

class Vehicle{
    var vechicleId : String =""
    var vehicleNumber: String = ""
//    var brand: String = ""
    var model: String = ""
    var year: Int = 0
    var numberOfSheets: Int = 0
//    var mileage: Double = 0.0
    var price: Double = 0.0
    var reserved: Boolean = false

    fun displayInfo(){
        println("plateNumber: ${vehicleNumber}, , Model: ${model}, Year: ${year}, vechicleId: ${vechicleId}, Price: ${price}, numberOfSheets: $numberOfSheets")
    }
}

class Stores{
    var storeId : String =""
    var location : String = ""
    var contactNumber : String =""
    var vehicleInventoryManagement : VehicleInventoryManagement = VehicleInventoryManagement()
    var ListOfReservations : List<Reservation> = listOf(Reservation())

}

class Reservation{
    var resrvationId : String = ""
    var userId : String = ""
    var vehichleId : String = ""
    var startDate : String = ""
    var endDate : String = ""
    var status : String = ""
}

class Location{
    var locationId: String = ""
    var address: String = ""
    var contactNumber: String = ""
    var stores: List<Stores> = listOf(Stores())

    fun addStore(store: Stores){
        // add store to the location's list of stores
        stores = stores + store
    }

    fun removeStore(store: Stores){
        // remove store from the location's list of stores
        stores = stores.filter { it != store }
    }
}

open class Users{
    var userId: String = ""
    var name: String = ""
    var email: String = ""
    var password: String = ""
    var drivingLicense : String = ""
}

class VehicleInventoryManagement{
    var ListOfVehicles : List<Vehicle> = listOf(Vehicle())
    fun addVehicle(vehicle: Vehicle){
        // add vehicle to the store's list of vehicles
        ListOfVehicles = ListOfVehicles + vehicle
    }
    fun removeVehicle(vehicle: Vehicle){
        // remove vehicle from the store's list of vehicles
        ListOfVehicles = ListOfVehicles.filter { it != vehicle }
    }
}

class VehicleRentalSystem{
    var ListOfUsers : List<Users> = listOf(Users())
    var ListOfStores : List<Stores> = listOf(Stores())
    fun adduser(user: Users){
        // add user to the system's list of users
        ListOfUsers = ListOfUsers + user
    }
    fun removeuser(user: Users){
        // remove user from the system's list of users
        ListOfUsers = ListOfUsers.filter { it != user }
    }
    fun addstore(store: Stores){
        // add store to the system's list of stores
        ListOfStores = ListOfStores + store
    }
    fun removestore(store: Stores){
        // remove store from the system's list of stores
        ListOfStores = ListOfStores.filter { it != store }
    }
    fun displayInfo(){
        println("ListOfUsers: ${ListOfUsers}, ListOfStores: ${ListOfStores}")
    }
}

class Bill(    var user: Users,
    var vehicle: Vehicle,
    var store: Stores,
    var reservation: Reservation
) {
    fun generateBill(): String {
        return "Bill for ${user.name}:\n" +
                "Vehicle: ${vehicle.model} (${vehicle.year})\n" +
                "Store: ${store.location}\n" +
                "Reservation ID: ${reservation.resrvationId}\n" +
                "Total Amount: $${vehicle.price}"
    }
}

class Payment(
    var user: Users,
    var vehicle: Vehicle,
    var store: Stores,
    var reservation: Reservation
) {
    fun processPayment(): String {
        // Here you would implement the payment processing logic
        return "Payment processed for ${user.name} for vehicle ${vehicle.model} at store ${store.location}."
    }
}

