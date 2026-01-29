package ktx.reservation.web

import ktx.reservation.service.SeatCache
import ktx.reservation.service.SeatService
import org.springframework.http.ResponseEntity
import org.springframework.security.core.Authentication
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/reservation")
class ReservationController(
  private val seatService: SeatService,
) {
  data class TrainResponse(val trainId: Long, val name: String)
  data class CarResponse(val carId: Long, val carNumber: Int)

  @GetMapping("/trains")
  fun trains(): List<TrainResponse> = seatService.listTrains().map { TrainResponse(it.id, it.name) }

  @GetMapping("/trains/{trainId}/cars")
  fun cars(@PathVariable trainId: Long): List<CarResponse> =
    seatService.listCars(trainId).map { CarResponse(it.id, it.carNumber) }

  @GetMapping("/cars/{carId}/seats")
  fun seats(@PathVariable carId: Long): List<SeatCache> = seatService.listSeats(carId)

  @PostMapping("/seats/{seatId}/hold")
  fun hold(@PathVariable seatId: Long, auth: Authentication): SeatCache = seatService.holdSeat(seatId, auth.name)

  @PostMapping("/seats/{seatId}/release")
  fun release(@PathVariable seatId: Long, auth: Authentication): ResponseEntity<Void> {
    seatService.releaseSeat(seatId, auth.name)
    return ResponseEntity.noContent().build()
  }

  @GetMapping("/me/seats")
  fun mySeats(auth: Authentication): List<SeatCache> = seatService.mySeats(auth.name)
}
