package se.yrgo.theater

class CheckAvailabilityBackingBean() {
    // Platsnummer 1-36
    val seatNums = 1..36
    // Raderna A-O
    val seatRows = 'A'..'O'
    // Vald plats
    var selectedSeatNum: Int = 1
    // Vald rad
    var selectedSeatRow: Char = 'A'
    // Resultatet från kontrollern
    var result: String = ""
}