package src.main.kotlin

class Payment{
   fun makePayment(invoice: Invoice){
//       make payment
         invoice.paymentStatus = PaymentStatusEnum.PaymentStatus.Paid
   }
}