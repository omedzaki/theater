package se.yrgo.theater.control

import org.springframework.stereotype.Controller
import org.springframework.ui.Model
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.ModelAttribute
import org.springframework.dao.EmptyResultDataAccessException
import se.yrgo.theater.services.TheaterService
import se.yrgo.theater.services.BookingService
import se.yrgo.theater.data.SeatRepository

@Controller
class MainController(
    private val theaterService: TheaterService,
    private val bookingService: BookingService,
    private val seatRepository: SeatRepository
) {

    @GetMapping("/helloworld")
    fun helloWorld(): String {
        return "helloworld"
    }

    @GetMapping("/")
    fun homePage(model: Model): String {
        model.addAttribute("bean", CheckAvailabilityBackingBean())
        return "seatBooking"
    }

    @PostMapping("/checkAvailability")
    fun checkAvailability(
        @ModelAttribute("bean") bean: CheckAvailabilityBackingBean,
        model: Model
    ): String {

        try {
            val seat = theaterService.find(
                bean.selectedSeatNum,
                bean.selectedSeatRow
            )

            bean.result = if (bookingService.isSeatFree(seat)) {
                "Seat ${seat.seatRow}-${seat.num} is available. Price: ${seat.price} (${seat.description})"
            } else {
                "The seat is already booked."
            }

        } catch (e: EmptyResultDataAccessException) {
            bean.result = "The selected seat does not exist."
        }

        model.addAttribute("bean", bean)
        return "seatBooking"
    }

    @GetMapping("/bootstrap")
    fun createInitialData(model: Model): String {

        if (seatRepository.count() == 0L) {
            seatRepository.saveAll(theaterService.seats)
        }

        return homePage(model)
    }
}