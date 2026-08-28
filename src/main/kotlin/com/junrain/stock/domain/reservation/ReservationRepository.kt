package com.junrain.stock.domain.reservation

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Modifying
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import org.springframework.transaction.annotation.Transactional

interface ReservationRepository : JpaRepository<Reservation, Long> {
    fun findByTrxId(trxId: String): Reservation?

    /**
     * 차감 확정. 저장과 다른 트랜잭션에서 도는 것이 정상이므로 엔티티를 다시 붙이지 않는다 -
     * `save`로 하면 detached 엔티티가 merge되어 UPDATE 앞에 SELECT가 한 번 더 나간다.
     */
    @Modifying
    @Transactional
    @Query("update Reservation r set r.status = com.junrain.stock.domain.reservation.ReservationStatus.HELD where r.id = :id")
    fun markHeld(
        @Param("id") id: Long,
    ): Int

    /** 확정 거절된 시도를 지운다. 상태로 남기지 않는 이유는 [ReservationStatus] 참고. */
    @Modifying
    @Transactional
    @Query("delete from Reservation r where r.id = :id")
    fun hardDelete(
        @Param("id") id: Long,
    ): Int
}
