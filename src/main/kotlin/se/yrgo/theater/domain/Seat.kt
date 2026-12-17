package se.yrgo.theater.domain

import jakarta.persistence.*
import java.math.BigDecimal

@Entity
@Table(name = "seats")
class Seat(
    val seatRow: Char,
    val num: Int,
    val price: BigDecimal,
    val description: String,

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null
) {
    override fun toString(): String =
        "Seat $seatRow-$num $$price ($description)"
}