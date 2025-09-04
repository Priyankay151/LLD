package src.main.kotlin

import java.time.ZoneOffset.UTC

class Invoice {
    var invoicedId : Int
    var ticektId :Int
    var paymentMode : PaymentModeEnum.PaymentMode? = null
    var exitTimeStamp : Long
    var amount : Double
    var fareType : FareTypeEnum.FareType? = null
    var paymentStatus : PaymentStatusEnum.PaymentStatus? = null

    constructor(invoicedId: Int, ticektId: Int, paymentMode: PaymentModeEnum.PaymentMode, exitTimeStamp: Long, amount: Double, fareType: FareTypeEnum.FareType?, totalAmount: Double, paymentStatus: PaymentStatusEnum.PaymentStatus) {
        this.invoicedId = invoicedId
        this.ticektId = ticektId
        this.paymentMode = paymentMode
        this.exitTimeStamp = exitTimeStamp
        this.amount = amount
        this.fareType = fareType
        this.paymentStatus = paymentStatus
    }
}

class InvoiceManager{
    var invoiceList : MutableList<Invoice> = mutableListOf()
    private var invoiceId : Int = 0

    fun generateInvoice(ticket: Ticket, paymentMode: PaymentModeEnum.PaymentMode) : Invoice{
        invoiceId += 1
        var amount = ((System.currentTimeMillis() - ticket.entryTimeStamp)*10).toDouble() / 1000
        val invoice = Invoice(invoiceId, ticket.ticketNumber, paymentMode, System.currentTimeMillis(), amount, ticket.fareType, amount, PaymentStatusEnum.PaymentStatus.Unpaid)
        invoiceList.add(invoice)
        return invoice
    }
}