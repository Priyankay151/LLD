package src.main.kotlin

class VehicleTypeEnum{
    enum class VehicleType{
        TwoWheeler,
        FourWheeler,
        ThirdWheeler
    }
}

class FareTypeEnum{
    enum class FareType{
         Minute,
        Hourly
    }
}

class PaymentModeEnum{
    enum class PaymentMode{
        Cash,
        Card,
        UPI
    }
}

class PaymentStatusEnum{
    enum class PaymentStatus{
        Paid,
        Unpaid
    }
}