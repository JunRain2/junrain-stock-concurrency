package com.junrain.stock.config

import org.redisson.api.RedissonClient
import org.springframework.stereotype.Component

/**
 * 확정 재고를 읽는 테스트 전용 프로브.
 *
 * 통합 테스트가 실제 저장소를 확인하는 건 정상이다. 다만 저장소를 아는 지점을 여기 한 곳으로 모아,
 * 재고 키 형식이 바뀌어도 테스트 본문은 그대로 두게 한다.
 */
@Component
class StockProbe(
    private val redissonClient: RedissonClient,
) {
    fun stockOf(productId: Long): Long = redissonClient.getAtomicLong("product_stock:$productId").get()
}
