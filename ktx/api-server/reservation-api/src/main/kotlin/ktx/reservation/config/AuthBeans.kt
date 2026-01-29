package ktx.reservation.config

import ktx.auth.JwtAuthenticationFilter
import ktx.auth.JwtService
import org.springframework.beans.factory.annotation.Value
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import java.time.Clock

@Configuration
class AuthBeans {
  @Bean
  fun clock(): Clock = Clock.systemUTC()

  @Bean
  fun jwtService(
    @Value("\${auth.jwt.secretBase64}") secretBase64: String,
    @Value("\${auth.jwt.issuer:ktx}") issuer: String,
    clock: Clock,
  ): JwtService = JwtService(secretBase64 = secretBase64, issuer = issuer, clock = clock)

  @Bean
  fun jwtAuthenticationFilter(jwtService: JwtService): JwtAuthenticationFilter =
    JwtAuthenticationFilter(jwtService)
}
