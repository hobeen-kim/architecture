package ktx.reservation.service

import ktx.reservation.domain.Seat
import ktx.reservation.repo.CarRepository
import ktx.reservation.repo.SeatRepository
import org.springframework.boot.ApplicationArguments
import org.springframework.boot.ApplicationRunner
import org.springframework.stereotype.Component

@Component
class SeatSeeder(
  private val carRepository: CarRepository,
  private val seatRepository: SeatRepository,
) : ApplicationRunner {
  override fun run(args: ApplicationArguments?) {
    if (seatRepository.count() > 0) return

    val cars = carRepository.findAll()
    val seats = cars.flatMap { car ->
      val labels = listOf("A", "B", "C", "D")
      (1..20).flatMap { row ->
        labels.map { label ->
          Seat(
            seatNumber = "$row$label",
            carId = car.id,
          )
        }
      }
    }
    seatRepository.saveAll(seats)
  }
}
