package ktx.reservation.repo

import ktx.reservation.domain.Car
import org.springframework.data.jpa.repository.JpaRepository

interface CarRepository : JpaRepository<Car, Long> {
  fun findAllByTrainId(trainId: Long): List<Car>
}
