package ktx.wait.web

import ktx.auth.JwtScope
import ktx.auth.JwtService
import ktx.wait.domain.QueueKeys
import ktx.wait.domain.TestKeys
import ktx.wait.service.QueueService
import ktx.wait.service.TestModeService
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty
import org.springframework.data.redis.core.StringRedisTemplate
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestHeader
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController
import java.time.Clock
import java.time.Duration
import java.time.Instant
import java.util.UUID

@RestController
@RequestMapping("/wait/test")
@ConditionalOnProperty(name = ["ktx.test.mode"], havingValue = "true")
class WaitTestController(
  private val testMode: TestModeService,
  private val redis: StringRedisTemplate,
  private val queueService: QueueService,
  private val jwtService: JwtService,
  private val clock: Clock,
) {
  data class EnqueueRequest(
    val count: Int,
    val forceWaitSeconds: Long,
    val heartbeatTtlSeconds: Long = 3600,
    val returnUserTokens: Boolean = false,
  )

  data class EnqueueUser(
    val userId: String,
    val userToken: String?,
    val rank: Long?,
    val active: Boolean,
  )

  data class EnqueueResponse(
    val runId: String,
    val createdCount: Int,
    val queueTotal: Long,
    val users: List<EnqueueUser>,
  )

  @PostMapping("/enqueue")
  fun enqueue(
    @RequestHeader("X-KTX-TEST-SECRET", required = false) secret: String?,
    @RequestBody req: EnqueueRequest,
  ): ResponseEntity<EnqueueResponse> {
    testMode.verifySecret(secret)
    require(req.count in 1..50_000) { "count must be between 1 and 50000" }
    require(req.forceWaitSeconds in 1..86_400) { "forceWaitSeconds must be between 1 and 86400" }
    require(req.heartbeatTtlSeconds in 5..86_400) { "heartbeatTtlSeconds must be between 5 and 86400" }

    val runId = UUID.randomUUID()
    val now = Instant.now(clock)
    val forceUntilMs = now.plusSeconds(req.forceWaitSeconds).toEpochMilli().toString()

    val runUsersKey = TestKeys.runUsersKey(runId)
    val users = ArrayList<EnqueueUser>(minOf(req.count, 200))

    // Put them at the head of the queue (small scores) but guarantee they won't be promoted.
    for (i in 0 until req.count) {
      val userId = "test-$runId-$i"
      val score = now.toEpochMilli().toDouble() + (i.toDouble() / 1000.0)
      redis.opsForZSet().add(QueueKeys.QUEUE_ZSET, userId, score)

      // Mark as test user.
      redis.opsForSet().add(TestKeys.TEST_USERS_SET, userId)
      redis.opsForSet().add(runUsersKey, userId)
      redis.opsForValue().set(TestKeys.forceWaitUntilKey(userId), forceUntilMs)

      // Heartbeat so scheduler won't drop them.
      redis.opsForValue().set(QueueKeys.heartbeatKey(userId), "1", Duration.ofSeconds(req.heartbeatTtlSeconds))

      if (req.returnUserTokens && users.size < 200) {
        val userToken = jwtService.issue(userId = userId, scope = JwtScope.USER, ttl = Duration.ofHours(1))
        users.add(
          EnqueueUser(
            userId = userId,
            userToken = userToken,
            rank = queueService.getRank(userId),
            active = false,
          ),
        )
      }
    }

    return ResponseEntity.ok(
      EnqueueResponse(
        runId = runId.toString(),
        createdCount = req.count,
        queueTotal = queueService.getTotal(),
        users = users,
      ),
    )
  }

  data class SummaryResponse(
    val runId: String,
    val totalInQueue: Long,
    val runTotal: Long,
    val runWaiting: Long,
    val runActive: Long,
    val sample: List<EnqueueUser>,
  )

  @GetMapping("/summary")
  fun summary(
    @RequestHeader("X-KTX-TEST-SECRET", required = false) secret: String?,
    @RequestParam runId: String,
    @RequestParam(required = false) topK: Int? = 20,
  ): ResponseEntity<SummaryResponse> {
    testMode.verifySecret(secret)
    val rid = UUID.fromString(runId)
    val runUsersKey = TestKeys.runUsersKey(rid)
    val members = redis.opsForSet().members(runUsersKey).orEmpty()

    var active = 0L
    var waiting = 0L
    val sampleOut = ArrayList<EnqueueUser>(minOf(topK ?: 20, 200))

    for (userId in members) {
      val isActive = queueService.isActive(userId)
      if (isActive) {
        active++
      } else {
        // Consider it waiting if still in ZSET.
        if (queueService.getRank(userId) != null) waiting++
      }

      if (sampleOut.size < (topK ?: 20)) {
        sampleOut.add(
          EnqueueUser(
            userId = userId,
            userToken = null,
            rank = queueService.getRank(userId),
            active = isActive,
          ),
        )
      }
    }

    sampleOut.sortWith(compareBy(nullsLast()) { it.rank })

    return ResponseEntity.ok(
      SummaryResponse(
        runId = rid.toString(),
        totalInQueue = queueService.getTotal(),
        runTotal = members.size.toLong(),
        runWaiting = waiting,
        runActive = active,
        sample = sampleOut,
      ),
    )
  }

  data class CleanupRequest(val runId: String)
  data class CleanupResponse(val runId: String, val removedCount: Int)

  @PostMapping("/cleanup")
  fun cleanup(
    @RequestHeader("X-KTX-TEST-SECRET", required = false) secret: String?,
    @RequestBody req: CleanupRequest,
  ): ResponseEntity<CleanupResponse> {
    testMode.verifySecret(secret)
    val rid = UUID.fromString(req.runId)
    val runUsersKey = TestKeys.runUsersKey(rid)
    val members = redis.opsForSet().members(runUsersKey).orEmpty()

    for (userId in members) {
      queueService.remove(userId)
      redis.opsForSet().remove(TestKeys.TEST_USERS_SET, userId)
      redis.delete(TestKeys.forceWaitUntilKey(userId))
    }

    redis.delete(runUsersKey)
    return ResponseEntity.ok(CleanupResponse(runId = rid.toString(), removedCount = members.size))
  }
}
