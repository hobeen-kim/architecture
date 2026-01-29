package ktx.auth

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import java.time.Clock
import java.time.Duration
import java.time.Instant
import java.time.ZoneOffset

class JwtServiceTest {
  @Test
  fun `issue and parse roundtrip`() {
    // 32-byte key -> base64
    val secret = "MDEyMzQ1Njc4OWFiY2RlZjAxMjM0NTY3ODlhYmNkZWY="
    val fixedClock = Clock.fixed(Instant.parse("2026-01-29T00:00:00Z"), ZoneOffset.UTC)
    val jwtService = JwtService(secretBase64 = secret, issuer = "ktx", clock = fixedClock)

    val token = jwtService.issue(userId = "user-1", scope = JwtScope.ACTIVE, ttl = Duration.ofMinutes(10))
    val claims = jwtService.parse(token)

    assertEquals("user-1", claims.subject)
    assertEquals("ACTIVE", claims[JwtClaims.SCOPE])
  }
}
