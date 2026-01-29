package ktx.reservation.repo

import ktx.reservation.domain.Seat
import ktx.reservation.domain.SeatStatus
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Lock
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import java.time.Instant
import jakarta.persistence.LockModeType

interface SeatRepository : JpaRepository<Seat, Long> {
  fun findAllByCarId(carId: Long): List<Seat>

  fun findAllByHoldBy(holdBy: String): List<Seat>

  fun findAllByStatusAndHoldUntilBefore(status: SeatStatus, holdUntil: Instant): List<Seat>

  @Lock(LockModeType.PESSIMISTIC_WRITE)
  @Query("select s from Seat s where s.id = :seatId")
  fun findByIdForUpdate(@Param("seatId") seatId: Long): Seat?
}
