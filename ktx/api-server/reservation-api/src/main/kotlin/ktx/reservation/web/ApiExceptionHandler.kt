package ktx.reservation.web

import org.springframework.dao.OptimisticLockingFailureException
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RestControllerAdvice

@RestControllerAdvice
class ApiExceptionHandler {
  data class ErrorBody(
    val code: String,
    val message: String,
  )

  @ExceptionHandler(NoSuchElementException::class)
  fun notFound(e: NoSuchElementException): ResponseEntity<ErrorBody> {
    return ResponseEntity.status(HttpStatus.NOT_FOUND).body(ErrorBody(code = "NOT_FOUND", message = e.message ?: "not found"))
  }

  @ExceptionHandler(OptimisticLockingFailureException::class)
  fun conflict(e: OptimisticLockingFailureException): ResponseEntity<ErrorBody> {
    return ResponseEntity.status(HttpStatus.CONFLICT).body(ErrorBody(code = "CONFLICT", message = e.message ?: "conflict"))
  }

  @ExceptionHandler(IllegalArgumentException::class)
  fun badRequest(e: IllegalArgumentException): ResponseEntity<ErrorBody> {
    return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(ErrorBody(code = "BAD_REQUEST", message = e.message ?: "bad request"))
  }
}
