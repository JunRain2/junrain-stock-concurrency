package junrain.contract.dto

import junrain.contract.exception.ErrorCode

data class ApiResponse<T>(
    val success: Boolean,
    val data: T?,
    val meta: Meta? = null,
) {
    data class Meta(
        val errorCode: ErrorCode,
        val errorMessage: String?,
        val errors: List<FieldError>?
    ) {
        data class FieldError(
            val field: String,
            val value: String?,
            val reason: String?
        )
    }

    companion object {
        fun <T> ok(data: T? = null): ApiResponse<T> {
            return ApiResponse(success = true, data = data)
        }

        fun <T> fail(meta: Meta): ApiResponse<T> {
            return ApiResponse(
                success = false,
                data = null,
                meta = meta
            )
        }
    }
}