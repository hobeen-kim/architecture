package ktx.reservation.domain

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.EnumType
import jakarta.persistence.Enumerated
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Index
import jakarta.persistence.Table
import java.time.Instant

@Entity
@Table(
  name = "seat",
  indexes = [
    Index(name = "idx_seat_car", columnList = "car_id"),
    Index(name = "idx_seat_hold_by", columnList = "hold_by"),
    Index(name = "idx_seat_hold_until", columnList = "hold_until"),
  ],
)
class Seat(
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  @Column(name = "seat_id")
  val id: Long = 0,

  @Column(name = "seat_number", nullable = false)
  val seatNumber: String,

  @Enumerated(EnumType.STRING)
  @Column(name = "status", nullable = false)
  var status: SeatStatus = SeatStatus.AVAILABLE,

  @Column(name = "hold_by")
  var holdBy: String? = null,

  @Column(name = "hold_until")
  var holdUntil: Instant? = null,

  @Column(name = "car_id", nullable = false)
  val carId: Long,
)
