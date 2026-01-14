package junrain.exception

import junrain.contract.exception.BusinessException
import junrain.product.command.domain.ProductCode

class ProductCreationException(val code: ProductCode) : BusinessException(
    ProductErrorCode.PRODUCT_CREATION_ERROR, "$code 삽입 도중에 문제가 발생 했습니다. 데이터를 다시 한 번 확인해보세요."
) {}