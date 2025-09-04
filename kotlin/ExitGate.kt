package src.main.kotlin

class ExitGate(
    val parkingSpotManager: ParkingSpotManager,
    val ticketManager: TicketManager,
    val invoiceManager: InvoiceManager,
    val payment: Payment
){
    fun processExit(ticket: Ticket, paymentMode: PaymentModeEnum.PaymentMode){
        var invoice = invoiceManager.generateInvoice(ticket, paymentMode)
        payment.makePayment(invoice)
        ticketManager.closeTicket(ticket.ticketNumber)
        parkingSpotManager.freeParkingSpot(spotNumber = ticket.spotNumber)
        println("Vehicle ${ticket.vehicleNumber} exited. Ticket number ${ticket.ticketNumber} is closed. Invoice amount: ${invoice.amount}. Payment status: ${invoice.paymentStatus}")
        println("Thank you for parking with us!")
    }
}