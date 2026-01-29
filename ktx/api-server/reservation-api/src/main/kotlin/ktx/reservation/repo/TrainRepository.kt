package ktx.reservation.repo

import ktx.reservation.domain.Train
import org.springframework.data.jpa.repository.JpaRepository

interface TrainRepository : JpaRepository<Train, Long>
