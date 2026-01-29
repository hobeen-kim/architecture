package ktx.reservation.service

import ktx.reservation.domain.SeatStatus
import java.time.Instant

data class SeatCache(
  val seatId: Long,
  val seatNumber: String,
  val status: SeatStatus,
  val holdBy: String?,
  val holdUntil: Instant?,
)
