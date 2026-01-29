package ktx.wait.service

import org.springframework.beans.factory.annotation.Value
import org.springframework.scheduling.annotation.Scheduled
import org.springframework.stereotype.Component
import java.time.Clock
import java.time.Instant

@Component
class ActiveGateScheduler(
  private val queueService: QueueService,
  private val testMode: TestModeService,
  private val clock: Clock,
  @Value("\${ktx.queue.maxActive:10000}") private val maxActive: Long,
  @Value("\${ktx.queue.promoteBatch:1000}") private val promoteBatch: Long,
) {
  @Scheduled(fixedDelayString = "\${ktx.queue.promoteIntervalMs:5000}")
  fun promote() {
    val currentActive = queueService.countActive(maxActive)
    val availableSlots = maxActive - currentActive
    if (availableSlots <= 0) return

    val promoteCount = minOf(promoteBatch, availableSlots)
    val scanCount = promoteCount * 10
    val candidates = queueService.popNextCandidates(scanCount)

    var promoted = 0L

    for (userId in candidates) {
      if (promoted >= promoteCount) return

      if (!queueService.heartbeatExists(userId)) {
        queueService.removeFromQueue(userId)
        continue
      }

      // Test users must remain WAITING until force-wait expires.
      if (testMode.enabled() && testMode.isTestUser(userId) && testMode.shouldForceWait(userId)) {
        // Push them back so they don't block queue head and we can still promote normal users.
        val bumpScore = Instant.now(clock).toEpochMilli().toDouble() + 60_000.0
        queueService.bumpQueueScore(userId, bumpScore)
        continue
      }

      queueService.removeFromQueue(userId)
      queueService.activate(userId)
      promoted++
    }
  }
}
