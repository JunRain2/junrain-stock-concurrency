package junrain.common.vo


data class Address(
    val postalCode: String,

    val streetAddress: String,

    val detailAddress: String? = null,
) {
    init {
        require(postalCode.isNotBlank()) { "우편번호는 필수입니다" }
        require(streetAddress.isNotBlank()) { "도로명 주소는 필수입니다" }
    }

    fun fullAddress(): String {
        return if (detailAddress.isNullOrBlank()) {
            "[$postalCode] $streetAddress"
        } else {
            "[$postalCode] $streetAddress, $detailAddress"
        }
    }
}
