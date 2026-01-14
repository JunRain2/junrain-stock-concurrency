package junrain.spring.advice


import junrain.contract.dto.ApiResponse
import junrain.contract.exception.ErrorCode
import org.springframework.stereotype.Component
import org.springframework.validation.BindingResult

@Component
class ApiResponseFactory {
    fun <T> ok(data: T? = null): ApiResponse<T> {
        return ApiResponse.ok(data)
    }

    fun fail(
        errorCode: ErrorCode,
        errorMessage: String? = "유효하지 않은 입력",
        errors: BindingResult? = null
    ): ApiResponse<Any?> {
        val fieldErrors = errors?.fieldErrors?.map {
            ApiResponse.Meta.FieldError(
                field = it.field,
                value = it.rejectedValue?.toString(),
                reason = it.defaultMessage
            )
        }

        return ApiResponse.fail(
            meta = ApiResponse.Meta(
                errorCode = errorCode,
                errorMessage = errorMessage,
                errors = fieldErrors
            )
        )
    }
}

