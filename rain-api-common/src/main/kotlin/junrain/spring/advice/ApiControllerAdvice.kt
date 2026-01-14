package junrain.spring.advice

import junrain.contract.dto.ApiResponse
import junrain.contract.exception.BusinessException
import junrain.contract.exception.CommonErrorCode
import org.slf4j.LoggerFactory
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.MethodArgumentNotValidException
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RestControllerAdvice

@RestControllerAdvice
class ApiControllerAdvice(
    private val apiResponseFactory: ApiResponseFactory
) {
    private val log = LoggerFactory.getLogger(ApiControllerAdvice::class.java)

    @ExceptionHandler
    fun handleBusinessException(e: BusinessException): ResponseEntity<ApiResponse<*>> {
        log.error("BusinessException : {}", e.message, e)
        return ResponseEntity.status(e.errorCode.httpStatus)
            .body(apiResponseFactory.fail(e.errorCode, e.message))
    }

    @ExceptionHandler
    fun handleIllegalArgumentException(e: IllegalArgumentException): ResponseEntity<ApiResponse<*>> {
        log.error("IllegalArgumentException : {}", e.message, e)
        return ResponseEntity.status(CommonErrorCode.COMMON_INVALID_INPUT.httpStatus)
            .body(apiResponseFactory.fail(CommonErrorCode.COMMON_INVALID_INPUT, e.message))
    }

    @ExceptionHandler
    fun handleValidationException(e: MethodArgumentNotValidException): ResponseEntity<ApiResponse<*>> {
        log.error("MethodArgumentNotValidException : {}", e.message, e)
        return ResponseEntity.status(CommonErrorCode.COMMON_INVALID_INPUT.httpStatus).body(
            apiResponseFactory.fail(
                CommonErrorCode.COMMON_INVALID_INPUT,
                CommonErrorCode.COMMON_INVALID_INPUT.message,
                e.bindingResult
            )
        )
    }

    @ExceptionHandler
    fun handleException(e: Exception): ResponseEntity<ApiResponse<*>> {
        log.error("Exception: {}", e.message, e)
        return ResponseEntity.status(CommonErrorCode.COMMON_INTERNAL_ERROR.httpStatus)
            .body(apiResponseFactory.fail(CommonErrorCode.COMMON_INTERNAL_ERROR, e.message))
    }
}