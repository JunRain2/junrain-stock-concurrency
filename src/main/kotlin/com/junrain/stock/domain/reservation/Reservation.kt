package com.junrain.stock.domain.reservation

import com.junrain.stock.domain.common.BaseEntity
import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.EnumType
import jakarta.persistence.Enumerated
import jakarta.persistence.Index
import jakarta.persistence.Table
import org.hibernate.annotations.JdbcTypeCode
import org.hibernate.type.SqlTypes
import java.time.LocalDateTime

/**
 * 구매 요청이 점유한 상품과 수량. 항목은 JSON 한 컬럼에 담는다.
 *
 * 항목별 조회/집계를 하지 않기 때문에 자식 테이블 대신 JSON으로 둔다.
 *
 * 이 행은 재고 차감 **이전에** [ReservationStatus.PENDING]으로 저장되고 커밋된다. 차감 응답을 못 받거나
 * 그 직후 프로세스가 죽어도 이 행이 남아 있어야 사후에 무엇이 샜는지 찾을 수 있다.
 */
@Entity
@Table(
    name = "reservations",
    // 스케줄러가 만료된 PENDING(판정 대상)과 만료된 HELD(반납 대상)를 같은 인덱스로 훑는다
    indexes = [Index(name = "idx_reservations_status_expire_at", columnList = "status, expire_at")],
)
class Reservation(
    @Column(name = "trx_id", unique = true, length = 36)
    val trxId: String,
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "items", columnDefinition = "json")
    val items: List<Item>,
    @Column(name = "expire_at", nullable = false)
    val expireAt: LocalDateTime,
) : BaseEntity() {
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 16)
    var status: ReservationStatus = ReservationStatus.PENDING
        private set

    init {
        require(trxId.isNotBlank()) { "트랜잭션 ID는 필수입니다" }
        require(items.isNotEmpty()) { "예약 항목이 없습니다" }
        require(items.distinctBy { it.productId }.size == items.size) { "같은 상품을 중복해서 예약할 수 없습니다" }
    }

    fun hold() {
        status = ReservationStatus.HELD
    }

    data class Item(
        val productId: Long,
        val quantity: Long,
    ) {
        init {
            require(quantity > 0) { "예약 수량은 1 이상이어야 합니다" }
        }
    }
}
