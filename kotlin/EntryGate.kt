package src.main.kotlin

class EntryGate(
    private val parkingSpotManager: ParkingSpotManager,
    private val ticketManager: TicketManager,

){
    // Update the function
    fun generateTicket(vehicle: Vehicle): TicketResult {
        var getParkingSpot = parkingSpotManager.getFreeSpotForVehicleType(vehicle.vehicleType)
        if(getParkingSpot == null){
            return TicketResult.NoSpotAvailable(vehicle.vehicleNumber)  // ← Using subclass
        }

        parkingSpotManager.allotParkingSpot(getParkingSpot.spotNumber)
        var ticket = ticketManager.createTicket(vehicle, getParkingSpot)
        return TicketResult.Success(ticket)  // ← Using subclass
    }

}

// Define the sealed class with its subclasses
sealed class TicketResult {
    data class Success(val ticket: Ticket) : TicketResult()        // ← subclass 1
    data class NoSpotAvailable(val vehicleNumber: String) : TicketResult()  // ← subclass 2
    data class Error(val message: String) : TicketResult()         // ← subclass 3
}

