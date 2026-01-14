package junrain.order.command.domain.vo

import junrain.common.contract.vo.Address
import jakarta.persistence.Embeddable
import jakarta.persistence.Embedded

@Embeddable
data class Orderer(
    val ordererId: Long,
    @Embedded
    val address: Address
)

