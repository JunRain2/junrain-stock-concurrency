package junrain.product.query.application.dto

import com.querydsl.core.annotations.QueryProjection
import junrain.common.vo.Money
import java.time.LocalDateTime

data class ProductPageResult @QueryProjection constructor(
    val productId: Long,
    val name: String,
    val price: Money,
    val createdAt: LocalDateTime,
)