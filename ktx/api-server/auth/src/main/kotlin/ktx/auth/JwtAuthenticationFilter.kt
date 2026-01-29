package ktx.auth

import jakarta.servlet.FilterChain
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken
import org.springframework.security.core.authority.SimpleGrantedAuthority
import org.springframework.security.core.context.SecurityContextHolder
import org.springframework.web.filter.OncePerRequestFilter

class JwtAuthenticationFilter(
  private val jwtService: JwtService,
) : OncePerRequestFilter() {

  override fun doFilterInternal(
    request: HttpServletRequest,
    response: HttpServletResponse,
    filterChain: FilterChain,
  ) {
    val token = BearerToken.fromAuthorizationHeader(request.getHeader("Authorization"))

    if (token != null && SecurityContextHolder.getContext().authentication == null) {
      val claims = jwtService.parse(token)
      val userId = claims.subject
      val scope = claims[JwtClaims.SCOPE]?.toString() ?: JwtScope.USER.name
      val authorities = listOf(SimpleGrantedAuthority("SCOPE_$scope"))
      val auth = UsernamePasswordAuthenticationToken(userId, token, authorities)
      SecurityContextHolder.getContext().authentication = auth
    }

    filterChain.doFilter(request, response)
  }
}
