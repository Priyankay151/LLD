import java.util.*

class TimeStamp(var hour: Int, var min: Int) : Comparable<TimeStamp> {

    private val totalMinutes = this.hour * 60 + this.min

    override fun compareTo(other: TimeStamp): Int {
        return this.totalMinutes.compareTo(other.totalMinutes)
    }

    /**
     * This is the FIX.
     * This method provides a human-readable string representation of the object.
     * It will be called automatically by println().
     * String.format("%02d:%02d", ...) ensures that times like 9:05 are printed
     * with a leading zero.
     */
    override fun toString(): String {
        return String.format("%02d:%02d", hour, min)
    }
}

class MeetingRoom{
    var id:Int
    var name:String
    var capacity :Int
    var meetingId : Int
    
    constructor(id:Int,name:String,capacity:Int,meetingId:Int){
        this.id = id
        this.name = name
        this.capacity = capacity
        this.meetingId = meetingId
    }
}

class MeetingRoomController{
    var meetingRoomCount:Int = 1
    var meetingId:Int = 1
    
    var meetingRooms:HashMap<String,MeetingRoom> = HashMap<String,MeetingRoom>()
    
    fun addMeetingRoom(name:String,capacity:Int){
        val meetingRoom = MeetingRoom(meetingRoomCount,name,capacity,meetingId)
        meetingRooms[name]=meetingRoom
        meetingRoomCount++
        meetingId++
    }
    
    fun removeMeetingRoom(name:String){
        if(meetingRooms.containsKey(name)){
            meetingRooms.remove(name)
        }
    }
    
    fun findMeetingRoom(name:String) : MeetingRoom?{
        if(meetingRooms.containsKey(name)){
            return meetingRooms[name]
        }
        return null
    }   
}

class MeetingScheduler{
    var bookedSlots : HashMap<String,MutableList<Pair<TimeStamp,TimeStamp>>> = HashMap()
    
    fun bookSlot(startTime:TimeStamp, endTime:TimeStamp, meetingRoom:String){
        val slots = bookedSlots.getOrPut(meetingRoom) { mutableListOf() }
        var canBook : Boolean = true
        
        for(slot in slots){
            if(slot.first >= startTime && slot.first < endTime){ 
                canBook = false 
                break
            }
            
            else if(slot.second>=startTime && slot.second<endTime){ 
                canBook = false 
                break
            }
            
            else if(slot.first<=startTime && slot.second>=endTime){ 
                canBook = false 
                break
            }
        }
        
       if (canBook) {
            // Add the new slot ONLY after checking all existing slots
            slots.add(Pair(startTime, endTime))
            println("Success! Slot from ${startTime} to ${endTime} booked in '${meetingRoom}'.")
        } else {
            println("Booking Failed: Slot from ${startTime} to ${endTime} in '${meetingRoom}' is not available.")
        }
        
    }
    
    fun printSchedule(meetingRoomName: String) {
        println("\n--- Schedule for '$meetingRoomName' ---")
        if (!bookedSlots.containsKey(meetingRoomName) || bookedSlots[meetingRoomName]!!.isEmpty()) {
            println("No meetings scheduled.")
            return
        }
        
        // Sort slots by start time for clean printing
        val sortedSlots = bookedSlots[meetingRoomName]!!.sortedBy { it.first }
        
        for (slot in sortedSlots) {
            println("  - Booked from ${slot.first} to ${slot.second}")
        }
    }
    
   
    
}

fun main() {
     println("Welcome to meeting scheduler low level design journey with me. Let's begin!!! yooooo")
    
    val roomController = MeetingRoomController()
    val scheduler = MeetingScheduler()

    // Add a meeting room
    roomController.addMeetingRoom("Conference A", 10)
    
    println("\n--- Trying to book slots ---")
    
    // 1. Book a first successful slot
    scheduler.bookSlot(TimeStamp(9, 0), TimeStamp(10, 30), "Conference A")
    
    // 2. Book another successful slot
    scheduler.bookSlot(TimeStamp(11, 0), TimeStamp(12, 0), "Conference A")
    
    // 3. Try to book a slot that overlaps at the start (should fail)
    scheduler.bookSlot(TimeStamp(10, 0), TimeStamp(11, 30), "Conference A")
    
    // 4. Try to book a slot that is completely contained within another (should fail)
    scheduler.bookSlot(TimeStamp(9, 15), TimeStamp(10, 0), "Conference A")
    
    // 5. Try to book a slot with an invalid time range (should fail)
    scheduler.bookSlot(TimeStamp(14, 0), TimeStamp(13, 0), "Conference A")

    // Print the final schedule to verify
    scheduler.printSchedule("Conference A")
}