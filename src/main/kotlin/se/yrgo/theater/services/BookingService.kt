package se.yrgo.theater.services

import org.springframework.stereotype.Service
import se.yrgo.theater.domain.Seat

@Service
class BookingService {

    fun isSeatFree(seat : Seat) : Boolean {

        // TODO: real logic later
        return true
    }
}