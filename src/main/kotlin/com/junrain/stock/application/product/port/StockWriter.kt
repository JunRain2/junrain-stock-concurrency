package com.junrain.stock.application.product.port

/**
 * 확정 재고 포트. 저장소(MySQL/Redis)는 구현체가 정한다.
 */
interface StockWriter {
    /**
     * 여러 상품의 재고를 한 번에 감소시킨다. 하나라도 재고가 모자라면 전부 감소되지 않는다.
     *
     * [trxId]는 호출자가 만들어 넘긴다. 구현체가 자기 안에서 식별자를 만들면 그 값은 함수가 끝나는
     * 순간 사라져, 응답을 못 받았을 때 사후에 조회할 근거가 없다.
     *
     * **두 실패 예외는 사후 처리가 정반대다.** 하나에 뭉뚱그리면 안 된다.
     *
     * @throws IllegalArgumentException 같은 상품이 여러 번 들어온 경우
     * @throws com.junrain.stock.domain.product.exception.StockUnavailableException
     *   재고가 모자라거나 없는 상품이 있는 경우 (재시도 불가). 응답을 받은 확정 사실이므로
     *   호출자는 이 시도의 흔적을 그 자리에서 지워도 안전하다
     * @throws com.junrain.stock.domain.product.exception.StockUnstableException
     *   응답을 못 받아 적용 여부를 모르는 경우 (재시도 가능). 흔적을 지우면 사후 확인의 진입점이
     *   사라져, 실제로 적용됐던 차감을 영영 놓친다
     */
    fun decrease(
        trxId: String,
        changes: List<StockChange>,
    )

    data class StockChange(
        val productId: Long,
        val quantity: Long,
    ) {
        init {
            require(quantity > 0) { "재고 변경 수량은 1 이상이어야 합니다." }
        }
    }
}
