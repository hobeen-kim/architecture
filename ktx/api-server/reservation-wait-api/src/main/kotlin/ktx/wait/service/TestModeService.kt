package ktx.wait.service

import ktx.wait.domain.TestKeys
import org.springframework.beans.factory.annotation.Value
import org.springframework.data.redis.core.StringRedisTemplate
import org.springframework.stereotype.Service
import org.springframework.security.access.AccessDeniedException
import java.time.Clock

@Service
class TestModeService(
  private val redis: StringRedisTemplate,
  private val clock: Clock,
  @Value("\${ktx.test.mode:false}") private val testMode: Boolean,
  @Value("\${ktx.test.secret:}") private val testSecret: String,
) {
  fun enabled(): Boolean = testMode

  fun verifySecret(provided: String?) {
    if (!testMode) throw AccessDeniedException("test mode disabled")
    if (testSecret.isBlank()) throw AccessDeniedException("test secret not configured")
    if (provided == null || provided != testSecret) throw AccessDeniedException("invalid test secret")
  }

  fun isTestUser(userId: String): Boolean {
    if (!testMode) return false
    return redis.opsForSet().isMember(TestKeys.TEST_USERS_SET, userId) == true
  }

  fun shouldForceWait(userId: String): Boolean {
    if (!testMode) return false
    val until = redis.opsForValue().get(TestKeys.forceWaitUntilKey(userId)) ?: return false
    val untilMs = until.toLongOrNull() ?: return false
    return untilMs > clock.millis()
  }
}
