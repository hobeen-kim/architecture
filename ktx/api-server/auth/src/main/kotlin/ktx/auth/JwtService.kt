package ktx.auth

import io.jsonwebtoken.Claims
import io.jsonwebtoken.Jwts
import io.jsonwebtoken.io.Decoders
import io.jsonwebtoken.security.Keys
import java.time.Clock
import java.time.Duration
import java.time.Instant
import javax.crypto.SecretKey

class JwtService(
  secretBase64: String,
  private val issuer: String,
  private val clock: Clock = Clock.systemUTC(),
) {
  private val key: SecretKey = Keys.hmacShaKeyFor(Decoders.BASE64.decode(secretBase64))

  fun issue(
    userId: String,
    scope: JwtScope,
    ttl: Duration,
  ): String {
    val now = Instant.now(clock)
    val exp = now.plus(ttl)

    return Jwts.builder()
      .issuer(issuer)
      .subject(userId)
      .issuedAt(java.util.Date.from(now))
      .expiration(java.util.Date.from(exp))
      .claim(JwtClaims.SCOPE, scope.name)
      .signWith(key)
      .compact()
  }

  fun parse(token: String): Claims {
    return Jwts.parser()
      .verifyWith(key)
      .requireIssuer(issuer)
      .clock(io.jsonwebtoken.Clock { java.util.Date.from(Instant.now(clock)) })
      .build()
      .parseSignedClaims(token)
      .payload
  }
}
