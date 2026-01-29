package ktx.reservation.service

import org.springframework.scheduling.annotation.Scheduled
import org.springframework.stereotype.Component

@Component
class ExpiredHoldScheduler(
  private val seatService: SeatService,
) {
  @Scheduled(fixedDelayString = "\${ktx.seat.reapIntervalMs:10000}")
  fun reap() {
    seatService.releaseExpiredHolds()
  }
}
