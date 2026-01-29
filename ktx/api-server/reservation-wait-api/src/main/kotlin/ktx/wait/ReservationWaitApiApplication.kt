package ktx.wait

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication
import org.springframework.scheduling.annotation.EnableScheduling

@SpringBootApplication
@EnableScheduling
class ReservationWaitApiApplication

fun main(args: Array<String>) {
  runApplication<ReservationWaitApiApplication>(*args)
}
