package se.yrgo.theater.domain

import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Table
import java.math.BigDecimal

@Entity
@Table(name="seats")
class Seat(
    @field:Id
    @field:GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null,
    var seatRow: Char = 'A',
    var num: Int = 0,
    var price: BigDecimal = BigDecimal.ZERO,
    var description: String = ""
) {
    override fun toString(): String = "Seat ${seatRow}ow-$num $$price ($description)"
}
