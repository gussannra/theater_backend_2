package se.yrgo.theater.control

import org.springframework.stereotype.Controller
import org.springframework.ui.Model
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.ModelAttribute
import org.springframework.web.bind.annotation.PostMapping
import se.yrgo.theater.CheckAvailabilityBackingBean
import se.yrgo.theater.data.SeatRepository
import se.yrgo.theater.domain.Seat
import se.yrgo.theater.services.BookingService
import se.yrgo.theater.services.TheaterService

@Controller
class MainController(
    private val theaterService: TheaterService,
    private val bookingService: BookingService,
    private val seatRepository: SeatRepository
) {

    @GetMapping("bootstrap")
    fun createInitialData(model : Model): String {
        seatRepository.saveAll(theaterService.seats)
        return homePage(model)
    }

    @PostMapping("/checkAvailability")
    fun checkAvailability(@ModelAttribute("bean") bean: CheckAvailabilityBackingBean, model: Model): String {
        val row: Char = bean.selectedSeatRow
        val seatNum: Int = bean.selectedSeatNum

        val selectedSeat: Seat? = theaterService.find(seatNum, row)

        // kontrollera om platsen finns
        bean.result = if (selectedSeat == null) {
            "Seat not found"
        } else {
            // bookingService kontrollerar om platsen är ledig
            val available = bookingService.isSeatFree(selectedSeat)
            "Seat $selectedSeat is ${
                if (available) "available" else "booked"
            }"
        }

        model.addAttribute("bean", bean)
        return "seatBooking"
    }

    @GetMapping("/helloworld")
    fun helloWorld(): String = "helloworld"

    @GetMapping("/")
    fun homePage(model: Model): String {
        model.addAttribute("bean", CheckAvailabilityBackingBean())
        return "seatBooking"
    }
}
