package itmo.soa.grammy.api

import itmo.soa.grammy.model.ErrorResponse
import itmo.soa.grammy.service.ApiException
import jakarta.servlet.http.HttpServletRequest
import org.springframework.dao.DataAccessException
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.transaction.TransactionException
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RestControllerAdvice
import org.springframework.web.HttpMediaTypeNotAcceptableException
import org.springframework.web.HttpRequestMethodNotSupportedException
import org.springframework.web.servlet.NoHandlerFoundException
import org.springframework.web.servlet.resource.NoResourceFoundException

@RestControllerAdvice
class ApiExceptionMapper {
    @ExceptionHandler(ApiException::class)
    fun toResponse(exception: ApiException, request: HttpServletRequest): ResponseEntity<ErrorResponse> =
        response(exception.status, exception.code, exception.message, request)

    @ExceptionHandler(DataAccessException::class, TransactionException::class)
    fun databaseUnavailable(exception: Exception, request: HttpServletRequest): ResponseEntity<ErrorResponse> =
        response(503, "GRAMMY_DATABASE_UNAVAILABLE", exception.message ?: "Grammy database is unavailable", request)

    @ExceptionHandler(HttpRequestMethodNotSupportedException::class)
    fun methodNotAllowed(request: HttpServletRequest): ResponseEntity<ErrorResponse> =
        response(405, "METHOD_NOT_ALLOWED", "HTTP method is not supported for this endpoint", request)

    @ExceptionHandler(HttpMediaTypeNotAcceptableException::class)
    fun notAcceptable(request: HttpServletRequest): ResponseEntity<ErrorResponse> =
        response(406, "NOT_ACCEPTABLE", "Only application/json responses are available", request)

    @ExceptionHandler(NoHandlerFoundException::class, NoResourceFoundException::class)
    fun endpointNotFound(request: HttpServletRequest): ResponseEntity<ErrorResponse> =
        response(404, "ENDPOINT_NOT_FOUND", "Endpoint ${requestPath(request)} was not found", request)

    @ExceptionHandler(Exception::class)
    fun internalError(request: HttpServletRequest): ResponseEntity<ErrorResponse> =
        response(500, "INTERNAL_SERVER_ERROR", "Unexpected server error.", request)

    private fun response(
        status: Int,
        code: String,
        message: String,
        request: HttpServletRequest,
    ): ResponseEntity<ErrorResponse> {
        val error = HttpStatus.resolve(status)?.reasonPhrase ?: "Error"
        return ResponseEntity.status(status).body(ErrorResponse(status, error, code, message, requestPath(request)))
    }

    private fun requestPath(request: HttpServletRequest): String =
        request.requestURI.removePrefix(request.contextPath).ifEmpty { "/" }
}
