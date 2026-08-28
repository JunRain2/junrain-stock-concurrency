package com.junrain.stock.infra.product

import com.junrain.stock.application.product.port.StockWriter
import com.junrain.stock.domain.product.exception.StockUnavailableException
import com.junrain.stock.domain.product.exception.StockUnstableException
import io.github.oshai.kotlinlogging.KotlinLogging
import io.micrometer.core.instrument.Counter
import io.micrometer.core.instrument.MeterRegistry
import org.redisson.api.RScript
import org.redisson.api.RedissonClient
import org.redisson.client.RedisConnectionException
import org.redisson.client.RedisTimeoutException
import org.redisson.client.codec.StringCodec
import org.springframework.beans.factory.annotation.Value
import org.springframework.core.io.ClassPathResource
import org.springframework.stereotype.Component

private val logger = KotlinLogging.logger { }

/**
 * Lua 스크립트로 n개 상품의 재고를 원자적으로 차감한다.
 *
 * 스크립트 한 번의 실행이 곧 원자 단위라 "전부 충분할 때만 전부 차감"이 보장된다.
 * 오버셀은 이 원자성이 매 순간 막고, 언더셀은 회복될 때까지 허용한다.
 *
 * **응답을 못 받으면 판정하지도, 재시도하지도 않는다.** 재시도 가능 예외로 바꿔 던지고
 * 판정 책임 전체를 스케줄러에게 넘긴다. 자체 재시도를 하려면 "이전 시도가 이미 적용됐는지"를 실행
 * 시점에 알아야 하고, 그러려면 시도를 어딘가에 기록하는 별도의 부기 계층이 필요해진다.
 * 재시도를 포기하면 그 기록의 역할이 통째로 사라진다.
 *
 * 남는 것은 성공 시 스크립트가 스스로 남기는 완료 마커(`stock_op:{trxId}`)뿐이고,
 * 스케줄러는 그것만 조회하면 된다.
 */
@Component
class RedisStockWriterImpl(
    private val redissonClient: RedissonClient,
    meterRegistry: MeterRegistry,
    @param:Value("\${stock.reserve.marker-ttl-seconds}") private val markerTtlSeconds: Long,
    @Value("\${stock.reserve.hold-minutes}") holdMinutes: Long,
) : StockWriter {
    /**
     * 반환값은 항상 `{status, index}` 두 칸이다. index는 실패한 상품의 순번(1-based)이고 실패가 아니면 0이다.
     *
     * - 성공한 경우 `{0, 0}`을 반환. 이때만 재고가 움직이고 마커가 남는다
     * - 하나라도 재고가 부족한 경우 `{2, index}`를 반환. 검사를 모두 통과해야 차감하므로 부분 차감은 없다
     * - 재고 키가 없는 상품이 섞인 경우 `{3, index}`를 반환. 마찬가지로 아무것도 건드리지 않는다
     */
    private val decreaseScript = ClassPathResource("redis/decrease_stock.lua").inputStream.bufferedReader().use { it.readText() }

    /** 적용 여부를 모른 채 끝난 차감 횟수. 언더셀 누수의 상한을 이 값으로 가늠한다 */
    private val unknownOutcomes: Counter =
        Counter
            .builder("stock.decrease.unknown")
            .description("적용 여부를 확인하지 못하고 실패한 재고 차감 횟수")
            .register(meterRegistry)

    init {
        // 마커가 PENDING 스캔보다 먼저 사라지면 적용된 차감을 "미적용"으로 오판하고, 그 재고는
        // 아무도 되돌리지 못하는 고아가 된다. 조용히 넘어가면 알 방법이 없으므로 기동을 막는다
        require(markerTtlSeconds > holdMinutes * 60) {
            "stock.reserve.marker-ttl-seconds($markerTtlSeconds)는 stock.reserve.hold-minutes($holdMinutes)를 초로 환산한 값보다 커야 합니다."
        }
    }

    override fun decrease(
        trxId: String,
        changes: List<StockWriter.StockChange>,
    ) {
        require(changes.isNotEmpty()) { "재고를 변경할 상품이 없습니다." }
        require(changes.distinctBy { it.productId }.size == changes.size) { "같은 상품이 여러 번 들어왔습니다." }

        val keys = buildList<Any> {
            add(markerKey(trxId))
            addAll(changes.map { stockKey(it.productId) })
        }
        val argv =
            buildList<Any> {
                add(markerTtlSeconds.toString())
                addAll(changes.map { it.quantity.toString() })
            }.toTypedArray()

        val result =
            try {
                // StringCodec 필수. 기본 코덱이면 키/인자가 직렬화돼 스크립트가 못 읽는다
                redissonClient
                    .getScript(StringCodec.INSTANCE)
                    .eval<List<Long>>(RScript.Mode.READ_WRITE, decreaseScript, RScript.ReturnType.MULTI, keys, *argv)
            } catch (e: RedisTimeoutException) {
                throw unstable("Redis 응답 타임아웃", changes, e)
            } catch (e: RedisConnectionException) {
                throw unstable("Redis 연결 실패", changes, e)
            }

        val status = result[0]
        val index = result[1].toInt()

        when (status) {
            STATUS_OK -> Unit

            STATUS_INSUFFICIENT -> {
                val change = changes[index - 1]
                throw unavailable("재고부족(id=${change.productId}, 요청=${change.quantity})")
            }

            STATUS_NOT_FOUND -> throw unavailable("상품없음(id=${changes[index - 1].productId})")

            else -> error("알 수 없는 스크립트 반환값: $status")
        }
    }

    private fun unavailable(reason: String): StockUnavailableException {
        logger.warn { "재고 감소 실패(재시도 불가) : $reason" }

        return StockUnavailableException(reason)
    }

    /** 적용됐는지 알 수 없다. 판정하지 않고 재시도 가능으로 넘긴다 - 적용됐다면 언더셀로 남는다 */
    private fun unstable(
        reason: String,
        changes: List<StockWriter.StockChange>,
        cause: Exception,
    ): StockUnstableException {
        unknownOutcomes.increment()
        logger.error(cause) { "$reason, 대상=${changes.map { it.productId }}" }

        return StockUnstableException(reason, cause)
    }

    // 키 생성을 밖으로 빼면 어디서든 끌어다 쓸 수 있게 되어 Redis 세부사항이 위로 새어 나간다
    private fun stockKey(productId: Long) = "product_stock:$productId"

    /** 마커 키는 Reservation.trxId를 그대로 쓴다. 이미 MySQL에 durable하게 있는 값이라 op_id를 따로 만들지 않는다 */
    private fun markerKey(trxId: String) = "stock_op:$trxId"

    companion object {
        private const val STATUS_OK = 0L
        private const val STATUS_INSUFFICIENT = 2L
        private const val STATUS_NOT_FOUND = 3L
    }
}
