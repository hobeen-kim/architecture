package ktx.reservation.service

import com.fasterxml.jackson.core.type.TypeReference
import com.fasterxml.jackson.databind.ObjectMapper
import ktx.reservation.domain.Seat
import ktx.reservation.domain.SeatStatus
import ktx.reservation.repo.CarRepository
import ktx.reservation.repo.SeatRepository
import ktx.reservation.repo.TrainRepository
import org.springframework.beans.factory.annotation.Value
import org.springframework.dao.OptimisticLockingFailureException
import org.springframework.data.redis.core.StringRedisTemplate
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.Clock
import java.time.Duration
import java.time.Instant

@Service
class SeatService(
  private val trainRepository: TrainRepository,
  private val carRepository: CarRepository,
  private val seatRepository: SeatRepository,
  private val redis: StringRedisTemplate,
  private val objectMapper: ObjectMapper,
  private val clock: Clock,
  @Value("\${ktx.seat.holdSeconds:600}") private val holdSeconds: Long,
) {
  fun listTrains() = trainRepository.findAll()

  fun listCars(trainId: Long) = carRepository.findAllByTrainId(trainId)

  fun listSeats(carId: Long): List<SeatCache> {
    val key = seatsCacheKey(carId)
    val cachedJson = redis.opsForValue().get(key)
    if (cachedJson != null) {
      try {
        return objectMapper.readValue(cachedJson, object : TypeReference<List<SeatCache>>() {})
      } catch (e: Exception) {
        // Cache corruption / schema change; ignore.
        redis.delete(key)
      }
    }

    val seats = seatRepository.findAllByCarId(carId).map { it.toCache() }
    redis.opsForValue().set(key, objectMapper.writeValueAsString(seats), Duration.ofSeconds(5))
    return seats
  }

  @Transactional
  fun holdSeat(seatId: Long, userId: String): SeatCache {
    val now = Instant.now(clock)
    val seat = seatRepository.findByIdForUpdate(seatId) ?: throw NoSuchElementException("seat not found")

    if (seat.status == SeatStatus.HELD) {
      val until = seat.holdUntil
      if (until != null && until.isBefore(now)) {
        // expired; treat as available
        seat.status = SeatStatus.AVAILABLE
        seat.holdBy = null
        seat.holdUntil = null
      } else {
        throw OptimisticLockingFailureException("seat is already held")
      }
    }

    if (seat.status != SeatStatus.AVAILABLE) {
      throw OptimisticLockingFailureException("seat is not available")
    }

    seat.status = SeatStatus.HELD
    seat.holdBy = userId
    seat.holdUntil = now.plusSeconds(holdSeconds)
    val saved = seatRepository.save(seat)

    refreshSeatsCache(saved.carId)
    return saved.toCache()
  }

  @Transactional
  fun releaseSeat(seatId: Long, userId: String) {
    val seat = seatRepository.findByIdForUpdate(seatId) ?: throw NoSuchElementException("seat not found")
    if (seat.status == SeatStatus.HELD && seat.holdBy == userId) {
      seat.status = SeatStatus.AVAILABLE
      seat.holdBy = null
      seat.holdUntil = null
      val saved = seatRepository.save(seat)
      refreshSeatsCache(saved.carId)
    }
  }

  fun mySeats(userId: String): List<SeatCache> = seatRepository.findAllByHoldBy(userId).map { it.toCache() }

  @Transactional
  fun releaseExpiredHolds(): Int {
    val now = Instant.now(clock)
    val expired = seatRepository.findAllByStatusAndHoldUntilBefore(SeatStatus.HELD, now)
    if (expired.isEmpty()) return 0

    val affectedCars = expired.map { it.carId }.toSet()
    for (seat in expired) {
      seat.status = SeatStatus.AVAILABLE
      seat.holdBy = null
      seat.holdUntil = null
    }
    seatRepository.saveAll(expired)
    for (carId in affectedCars) {
      refreshSeatsCache(carId)
    }
    return expired.size
  }

  private fun refreshSeatsCache(carId: Long) {
    val key = seatsCacheKey(carId)
    val seats = seatRepository.findAllByCarId(carId).map { it.toCache() }
    redis.opsForValue().set(key, objectMapper.writeValueAsString(seats), Duration.ofSeconds(5))
  }

  private fun seatsCacheKey(carId: Long): String = "ktx:car:$carId:seats"
}

private fun Seat.toCache(): SeatCache = SeatCache(
  seatId = id,
  seatNumber = seatNumber,
  status = status,
  holdBy = holdBy,
  holdUntil = holdUntil,
)
