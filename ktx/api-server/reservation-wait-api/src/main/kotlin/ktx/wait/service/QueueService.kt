package ktx.wait.service

import ktx.wait.domain.QueueKeys
import org.springframework.beans.factory.annotation.Value
import org.springframework.data.redis.core.StringRedisTemplate
import org.springframework.stereotype.Service
import org.springframework.data.redis.core.ScanOptions
import java.time.Clock
import java.time.Duration
import java.time.Instant

@Service
class QueueService(
  private val redis: StringRedisTemplate,
  private val clock: Clock,
  @Value("\${ktx.queue.heartbeatTtlSeconds:15}") private val heartbeatTtlSeconds: Long,
  @Value("\${ktx.queue.activeTtlSeconds:300}") private val activeTtlSeconds: Long,
) {
  fun enqueue(userId: String) {
    val score = Instant.now(clock).toEpochMilli().toDouble()
    redis.opsForZSet().add(QueueKeys.QUEUE_ZSET, userId, score)
    touchHeartbeat(userId)
  }

  fun remove(userId: String) {
    redis.opsForZSet().remove(QueueKeys.QUEUE_ZSET, userId)
    redis.delete(QueueKeys.heartbeatKey(userId))
    redis.delete(QueueKeys.activeKey(userId))
  }

  fun touchHeartbeat(userId: String) {
    redis.opsForValue().set(QueueKeys.heartbeatKey(userId), "1", Duration.ofSeconds(heartbeatTtlSeconds))
  }

  fun getRank(userId: String): Long? {
    return redis.opsForZSet().rank(QueueKeys.QUEUE_ZSET, userId)
  }

  fun getTotal(): Long {
    return redis.opsForZSet().zCard(QueueKeys.QUEUE_ZSET) ?: 0
  }

  fun isActive(userId: String): Boolean {
    return redis.hasKey(QueueKeys.activeKey(userId)) == true
  }

  fun activate(userId: String) {
    redis.opsForValue().set(QueueKeys.activeKey(userId), "1", Duration.ofSeconds(activeTtlSeconds))
  }

  fun popNextCandidates(limit: Long): List<String> {
    if (limit <= 0) return emptyList()
    return redis.opsForZSet().range(QueueKeys.QUEUE_ZSET, 0, limit - 1)?.toList().orEmpty()
  }

  fun removeFromQueue(userId: String) {
    redis.opsForZSet().remove(QueueKeys.QUEUE_ZSET, userId)
  }

  fun bumpQueueScore(userId: String, score: Double) {
    redis.opsForZSet().add(QueueKeys.QUEUE_ZSET, userId, score)
  }

  fun heartbeatExists(userId: String): Boolean {
    return redis.hasKey(QueueKeys.heartbeatKey(userId)) == true
  }

  fun countActive(limit: Long): Long {
    if (limit <= 0) return 0
    var count = 0L
    val cursor = redis.scan(
      ScanOptions.scanOptions()
        .match(QueueKeys.activeKey("*"))
        .count(1000)
        .build(),
    )
    cursor.use {
      while (it.hasNext()) {
        it.next()
        count++
        if (count >= limit) return count
      }
    }
    return count
  }
}
