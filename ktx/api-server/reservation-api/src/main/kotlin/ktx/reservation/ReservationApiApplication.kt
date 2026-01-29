package ktx.reservation

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication
import org.springframework.scheduling.annotation.EnableScheduling

@SpringBootApplication
@EnableScheduling
class ReservationApiApplication

fun main(args: Array<String>) {
  runApplication<ReservationApiApplication>(*args)
}
