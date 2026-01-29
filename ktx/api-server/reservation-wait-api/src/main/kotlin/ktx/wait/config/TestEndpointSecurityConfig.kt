package ktx.wait.config

import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.core.annotation.Order
import org.springframework.security.config.annotation.web.builders.HttpSecurity
import org.springframework.security.web.SecurityFilterChain

@Configuration
class TestEndpointSecurityConfig {
  @Bean
  @Order(0)
  fun testEndpointsSecurityFilterChain(http: HttpSecurity): SecurityFilterChain {
    return http
      .securityMatcher("/wait/test/**")
      .cors { }
      .csrf { it.disable() }
      .authorizeHttpRequests { it.anyRequest().permitAll() }
      .build()
  }
}
