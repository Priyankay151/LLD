package src.main.kotlin
//import src.main.kotlin.ParkingSpotFactory.createParkingSpot

fun main() {
    println("Welcome to parking lot low level system design!")
    println("this is just a simple parking lot design, we will try to make it extendable to add more and more features in future")
    
//    add vehicles
//    add parking lots
    
    val vehicle1 = Vehicle(VehicleTypeEnum.VehicleType.TwoWheeler, "KA-01-1234")
    val vehicle2 = Vehicle(VehicleTypeEnum.VehicleType.FourWheeler, "KA-01-5678")
    val vehicle3 = Vehicle(VehicleTypeEnum.VehicleType.ThirdWheeler, "KA-01-9999")
    val vehicle4 = Vehicle(VehicleTypeEnum.VehicleType.TwoWheeler, "KA-01-1111")

    val parkingSpotFactory = ParkingSpotFactory()
    val parkingSpot1 = parkingSpotFactory.createParkingSpot(VehicleTypeEnum.VehicleType.TwoWheeler)
    val parkingSpot2 = parkingSpotFactory.createParkingSpot(VehicleTypeEnum.VehicleType.FourWheeler)
    val parkingSpot3 = parkingSpotFactory.createParkingSpot(VehicleTypeEnum.VehicleType.ThirdWheeler)
    
    val parkingSpotManager = ParkingSpotManager()
    parkingSpotManager.addParkingSpot(parkingSpot1)
    parkingSpotManager.addParkingSpot(parkingSpot2)
    parkingSpotManager.addParkingSpot(parkingSpot3)
    
    val ticketManager = TicketManager()
    val entryGate = EntryGate(parkingSpotManager, ticketManager)
    val exitGate = ExitGate(parkingSpotManager, ticketManager, InvoiceManager(), Payment())

    val result1 = entryGate.generateTicket(vehicle1)
    val result2 = entryGate.generateTicket(vehicle2)
    val result3 = entryGate.generateTicket(vehicle3)
    var result4 = entryGate.generateTicket(vehicle4)

    val ticket1 = (result1 as? TicketResult.Success)?.ticket
    println("ticket1: ${ticket1?.ticketNumber ?: "Failed"}")

    val ticket2 = (result2 as? TicketResult.Success)?.ticket
    println("ticket2: ${ticket2?.ticketNumber ?: "Failed"}")

    val ticket3 = (result3 as? TicketResult.Success)?.ticket
    println("ticket3: ${ticket3?.ticketNumber ?: "Failed"}")

    var ticket4 = (result4 as? TicketResult.Success)?.ticket
    println("ticket4: ${ticket4?.ticketNumber ?: "Failed"}")
    
//    println("ticket1: ${result1.ticket.ticektNumber}\n" +
//            "ticket2: ${result2.toString()}\n" +
//            "ticket3: ${result3.toString()}\n" +
//            "ticket4: ${result4.toString()}\n" )

    // Only process exit if tickets were successfully generated
    ticket1?.let { exitGate.processExit(it, PaymentModeEnum.PaymentMode.Cash) }
    ticket2?.let { exitGate.processExit(it, PaymentModeEnum.PaymentMode.Card) }
    ticket3?.let { exitGate.processExit(it, PaymentModeEnum.PaymentMode.UPI) }
    ticket4?.let { exitGate.processExit(it, PaymentModeEnum.PaymentMode.Cash) }

     result4 = entryGate.generateTicket(vehicle4)

     ticket4 = (result4 as? TicketResult.Success)?.ticket
    println("ticket4: ${ticket4?.ticketNumber ?: "Failed"}")

//    val spotForVehicle1 = parkingSpotManager.getFreeSpotForVehicleType(vehicle1.vehicleType)
//    if(spotForVehicle1 != null){
//        parkingSpotManager.allotParkingSpot(spotForVehicle1.spotNumber)
//        val ticket1 = ticketManager.createTicket(vehicle1, spotForVehicle1)
//        println("Ticket created for vehicle ${vehicle1.vehicleNumber} at spot ${spotForVehicle1.spotNumber} with ticket number ${ticket1.ticketNumber}")
//    } else {
//        println("No free spot available for vehicle ${vehicle1.vehicleNumber}")
//    }
//
//
//    val spotForVehicle2 = parkingSpotManager.getFreeSpotForVehicleType(vehicle2.vehicleType)
//    if(spotForVehicle2 != null){
//        parkingSpotManager.allotParkingSpot(spotForVehicle2.spotNumber)
//        val ticket2 = ticketManager.createTicket(vehicle2, spotForVehicle2)
//        println("Ticket created for vehicle ${vehicle2.vehicleNumber} at spot ${spotForVehicle2.spotNumber} with ticket number ${ticket2.ticketNumber}")
//    } else {
//        println("No free spot available for vehicle ${vehicle2.vehicleNumber}")
//    }
//
//    val spotForVehicle3 = parkingSpotManager.getFreeSpotForVehicleType(vehicle3.vehicleType)
//    if(spotForVehicle3 != null){
//        parkingSpotManager.allotParkingSpot(spotForVehicle3.spotNumber)
//        val ticket3 = ticketManager.createTicket(vehicle3, spotForVehicle3)
//        println("Ticket created for vehicle ${vehicle3.vehicleNumber} at spot ${spotForVehicle3.spotNumber} with ticket number ${ticket3.ticketNumber}")
//    } else {
//        println("No free spot available for vehicle ${vehicle3.vehicleNumber}")
//    }
//
//    val spotForVehicle4 = parkingSpotManager.getFreeSpotForVehicleType(vehicle4.vehicleType)
//    if(spotForVehicle4 != null){
//        parkingSpotManager.allotParkingSpot(spotForVehicle4.spotNumber)
//        val ticket4 = ticketManager.createTicket(vehicle4, spotForVehicle4)
//        println("Ticket created for vehicle ${vehicle4.vehicleNumber} at spot ${spotForVehicle4.spotNumber} with ticket number ${ticket4.ticketNumber}")
//    } else {
//        println("No free spot available for vehicle ${vehicle4.vehicleNumber}")
//    }


    
}