package com.elevator

class ExternalButton{
    var floorNumber : Int = 0
    var upButton : Button = Button()
    var downButton : Button = Button()
}

//class InternalButton{
//
//
//}

class Button{
    var floorNumber : Int = 0
    var isButtonPressed : Boolean = false
}