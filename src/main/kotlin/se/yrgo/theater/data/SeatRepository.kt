package se.yrgo.theater.data

import se.yrgo.theater.domain.Seat
import org.springframework.data.jpa.repository.JpaRepository

interface SeatRepository : JpaRepository<Seat, Long> {

    fun findByNumAndSeatRow(num: Int, seatRow: Char): Seat

    fun findAllBySeatRow(seatRow: Char): List<Seat>

}