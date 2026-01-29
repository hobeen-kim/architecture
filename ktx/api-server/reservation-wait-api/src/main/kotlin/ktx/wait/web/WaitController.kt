package ktx.wait.web

import ktx.auth.JwtScope
import ktx.auth.JwtService
import ktx.wait.service.QueueService
import org.springframework.beans.factory.annotation.Value
import org.springframework.http.ResponseEntity
import org.springframework.security.core.Authentication
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import java.time.Duration
import java.util.UUID

@RestController
@RequestMapping("/wait")
class WaitController(
  private val queueService: QueueService,
  private val jwtService: JwtService,
  @Value("\${ktx.jwt.userTtlSeconds:3600}") private val userTtlSeconds: Long,
  @Value("\${ktx.jwt.activeTtlSeconds:300}") private val activeTtlSeconds: Long,
  @Value("\${ktx.queue.maxActive:10000}") private val maxActive: Long,
) {

  data class EnterResponse(
    val userId: String,
    val userToken: String,
    val activeToken: String?,
  )

  @PostMapping("/enter")
  fun enter(): ResponseEntity<EnterResponse> {
    val userId = UUID.randomUUID().toString()
    queueService.enqueue(userId)
    val userToken = jwtService.issue(userId = userId, scope = JwtScope.USER, ttl = Duration.ofSeconds(userTtlSeconds))

    // If there is no waiting (we are the first in queue) and active slots are available,
    // activate immediately and return an activeToken so the client can skip the wait page.
    val rank = queueService.getRank(userId)
    val canActivateNow = (rank == 0L) && (queueService.countActive(maxActive) < maxActive)
    val activeToken = if (canActivateNow) {
      queueService.removeFromQueue(userId)
      queueService.activate(userId)
      jwtService.issue(userId = userId, scope = JwtScope.ACTIVE, ttl = Duration.ofSeconds(activeTtlSeconds))
    } else {
      null
    }

    return ResponseEntity.ok(EnterResponse(userId = userId, userToken = userToken, activeToken = activeToken))
  }

  data class StatusResponse(
    val rank: Long?,
    val total: Long,
    val active: Boolean,
    val activeToken: String?,
  )

  @GetMapping("/status")
  fun status(auth: Authentication): ResponseEntity<StatusResponse> {
    val userId = auth.name
    queueService.touchHeartbeat(userId)

    val active = queueService.isActive(userId)
    val activeToken = if (active) {
      jwtService.issue(userId = userId, scope = JwtScope.ACTIVE, ttl = Duration.ofSeconds(activeTtlSeconds))
    } else {
      null
    }

    return ResponseEntity.ok(
      StatusResponse(
        rank = queueService.getRank(userId),
        total = queueService.getTotal(),
        active = active,
        activeToken = activeToken,
      ),
    )
  }

  @PostMapping("/leave")
  fun leave(auth: Authentication): ResponseEntity<Void> {
    queueService.remove(auth.name)
    return ResponseEntity.noContent().build()
  }
}
