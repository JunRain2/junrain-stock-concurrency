package com.junrain.stock.domain.reservation

/**
 * 예약의 확정 단계.
 *
 * 재고 차감이 RDB 트랜잭션 밖(Redis)에 있어서 "요청은 들어왔는데 차감 여부를 아직 모르는" 구간이
 * 실제로 존재한다. [PENDING]은 그 구간을 관측 가능하게 만든 것이지 인프라 사정을 도메인에 흘린 게 아니다.
 *
 * 확정 거절은 상태로 남기지 않는다 - 그 자리에서 삭제한다. 실패 건수만큼 테이블이 오염되고,
 * 스케줄러가 봐야 할 [PENDING]에 노이즈가 섞이기 때문이다.
 */
enum class ReservationStatus {
    /** 차감을 요청했고 결과를 아직 모른다. 스케줄러의 확인 대상이다 */
    PENDING,

    /** 차감이 확정됐다 */
    HELD,
}
