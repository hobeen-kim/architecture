package ktx.auth

object BearerToken {
  fun fromAuthorizationHeader(value: String?): String? {
    if (value.isNullOrBlank()) return null
    if (!value.startsWith("Bearer ")) return null
    val token = value.removePrefix("Bearer ").trim()
    return token.ifBlank { null }
  }
}
