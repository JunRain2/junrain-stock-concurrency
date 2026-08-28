package com.junrain.stock.application.product

import com.junrain.stock.application.product.port.StockWriter
import com.junrain.stock.domain.product.exception.StockUnavailableException
import com.junrain.stock.domain.reservation.Reservation
import com.junrain.stock.domain.reservation.ReservationRepository
import com.junrain.stock.domain.reservation.TrxIdGenerator
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Service
import java.time.LocalDateTime

/**
 * 사용자가 제품을 예약하면 재고가 감소하고 Reservation이 생성된다.
 *
 * **이 메서드에 `@Transactional`을 붙이면 안 된다.** 붙이면 PENDING INSERT가 메서드가 끝날 때까지
 * 커밋되지 않아, 재고 차감 도중 프로세스가 죽었을 때 그 행이 아예 남지 않는다. 선기록의 목적이
 * 통째로 무의미해진다. 부수적으로 Redis 왕복 내내 DB 커넥션과 트랜잭션을 점유하게 된다.
 *
 * 이걸 "트랜잭션을 쪼갠다"고 읽으면 어색하다. 재고 차감은 원래부터 RDB 트랜잭션의 원자성 보호
 * 범위 밖에 있었다. 한 메서드 안에 나란히 써 놓아서 하나로 묶인 것처럼 보였을 뿐이다.
 */
@Service
class ReserveProducts(
    private val stockWriter: StockWriter,
    private val reservationRepository: ReservationRepository,
    private val trxIdGenerator: TrxIdGenerator,
    @param:Value("\${stock.reserve.hold-minutes}") private val holdMinutes: Long,
) {
    operator fun invoke(command: Command): Result {
        val trxId = trxIdGenerator.generate()

        // 1. 차감보다 먼저 커밋된다. 이후 어느 지점에서 죽더라도 이 행이 남아 사후 확인의 대상이 된다
        val reservation = reservationRepository.save(command.toPendingReservation(trxId))

        // 2. 트랜잭션 바깥. 타임아웃이 나도 구현체는 재시도하지 않고 재시도 가능 예외를 그대로 올린다
        try {
            stockWriter.decrease(trxId, command.toStockChanges())
        } catch (e: StockUnavailableException) {
            // 응답을 받은 확정 사실이다. 재조회할 이유가 없으므로 그 자리에서 지운다
            reservationRepository.hardDelete(reservation.id)
            throw e
        }
        // StockUnstableException은 일부러 잡지 않는다. 적용 여부를 모르는 채로 예약을 지우면
        // 스케줄러가 확인할 진입점이 사라져, 실제로 적용됐던 차감을 영영 놓친다

        reservationRepository.markHeld(reservation.id)

        return Result(trxId)
    }

    private fun Command.toPendingReservation(trxId: String) =
        Reservation(
            trxId = trxId,
            items = changes.map { Reservation.Item(it.productId, it.quantity) },
            expireAt = LocalDateTime.now().plusMinutes(holdMinutes),
        )

    private fun Command.toStockChanges() = changes.map { StockWriter.StockChange(it.productId, it.quantity) }

    data class Command(
        val changes: List<Change>,
    ) {
        init {
            require(changes.isNotEmpty()) { "예약할 상품이 없습니다." }
            require(changes.distinctBy { it.productId }.size == changes.size) { "같은 상품을 중복해서 예약할 수 없습니다." }
        }

        data class Change(
            val productId: Long,
            val quantity: Long,
        )
    }

    data class Result(
        val trxId: String,
    )
}
