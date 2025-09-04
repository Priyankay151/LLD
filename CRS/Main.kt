package com.CRS
//import com.CRS.vehicle.*



fun main() {
    println("Welcome to the car rental system")

//    add users
    val user1 = Users()
    user1.userId = "U001"
    user1.name = "John Doe"
    user1.email = "abd1@gmail.com"
    user1.password = "password123"
    user1.drivingLicense = "12324"
    val user2 = Users()
    user2.userId = "U002"
    user2.name = "Jane Smith"
    user2.email = "abc2@gmail.com"
    user2.password = "password456"
    user2.drivingLicense = "34523"
    val vehicleRentalSystem = VehicleRentalSystem()
    vehicleRentalSystem.adduser(user1)
    vehicleRentalSystem.adduser(user2)

//    add vehicles
    val vehicle1 = Vehicle()
    vehicle1.vechicleId = "V001"
    vehicle1.vehicleNumber = "1234"
    vehicle1.model = "Camry"
    vehicle1.year = 2020
    vehicle1.numberOfSheets = 5
    vehicle1.price = 100.0

    val vehicle2 = Vehicle()
    vehicle2.vechicleId = "V002"
    vehicle2.vehicleNumber = "2345"
    vehicle2.model = "Civic"
    vehicle2.year = 2019
    vehicle2.numberOfSheets = 7
    vehicle2.price  = 102.0

    val vehicleInventoryManagement = VehicleInventoryManagement()
    vehicleInventoryManagement.addVehicle(vehicle1)
    vehicleInventoryManagement.addVehicle(vehicle2)

//    add stores
    val store1 = Stores()
    store1.storeId = "S001"
    store1.location = "Downtown"
    store1.contactNumber = "123-456-7890"
    store1.vehicleInventoryManagement = vehicleInventoryManagement
    val store2 = Stores()
    store2.storeId = "S002"
    store2.location = "Airport"
    store2.contactNumber = "987-654-3210"
    store2.vehicleInventoryManagement = vehicleInventoryManagement

    vehicleRentalSystem.addstore(store1)
    vehicleRentalSystem.addstore(store2)

    vehicleRentalSystem.displayInfo()

    var user = vehicleRentalSystem.ListOfUsers[0]

    var store = vehicleRentalSystem.ListOfStores[0]

    var vehicle = store.vehicleInventoryManagement.ListOfVehicles[0]

    println("User ${user.name} is renting vehicle ${vehicle.model} from store at ${store.location}")

    var reservation = Reservation()
    reservation.resrvationId = "R001"
    reservation.userId = user.userId
    reservation.vehichleId = vehicle.vechicleId
    reservation.startDate = "2024-10-01"
    reservation.endDate = "2024-10-05"
    reservation.status = "Confirmed"

    store.ListOfReservations = store.ListOfReservations + reservation

    println("Reservation ID: ${reservation.resrvationId}, User ID: ${reservation.userId}, Vehicle ID: ${reservation.vehichleId}, Start Date: ${reservation.startDate}, End Date: ${reservation.endDate}, Status: ${reservation.status}")

    vehicle.displayInfo()

//    make bill
    var bill = Bill(user, vehicle, store, reservation)
    bill.generateBill()
    println("Bill generated successfully!")

//     make payment
    var payment = Payment(bill.user, bill.vehicle, bill.store, bill.reservation)
    payment.processPayment()

    println("Payment processed successfully!")


//    vehicleRentalSystem.displayInfo()
//    store.vehicleInventoryManagement.ListOfVehicles.forEach { it.displayInfo() }
//    store.ListOfReservations.forEach { println("Reservation ID: ${it.resrvationId}, User ID: ${it.userId}, Vehicle ID: ${it.vehichleId}, Start Date: ${it.startDate}, End Date: ${it.endDate}, Status: ${it.status}") }
//    vehicleRentalSystem.ListOfUsers.forEach { println("User ID: ${it.userId}, Name: ${it.name}, Email: ${it.email}, Driving License: ${it
}