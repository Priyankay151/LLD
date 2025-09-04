package src.main.kotlin

class Ticket {
    var ticketNumber : Int = 0
    var vehicleNumber : String = ""
    var spotNumber : Int = 0
    var forVehicleType : VehicleTypeEnum.VehicleType? = null
    var isActive : Boolean = true
    var entryTimeStamp : Long = 0
    var fareType : FareTypeEnum.FareType? = null
}

class TicketManager{
    private var ticketNumber : Int = 0
    var activeTickets : MutableList<Ticket> = mutableListOf()
    var closedTickets : MutableList<Ticket> = mutableListOf()

    fun createTicket(vehicle: Vehicle, spot: ParkingSpot) : Ticket{
        ticketNumber += 1
        val ticket = Ticket()
        ticket.ticketNumber = ticketNumber
        ticket.vehicleNumber = vehicle.vehicleNumber
        ticket.spotNumber = spot.spotNumber
        ticket.forVehicleType = vehicle.vehicleType
        ticket.entryTimeStamp = System.currentTimeMillis()
        activeTickets.add(ticket)
        return ticket
    }

    fun closeTicket(ticketNumber: Int){
        for(ticket in activeTickets){
            if(ticket.ticketNumber == ticketNumber && ticket.isActive){
                ticket.isActive = false
                closedTickets.add(ticket)
                activeTickets.remove(ticket)
                return
            }
        }
    }
}