package junrain.exception

import junrain.contract.exception.BusinessException
import junrain.product.command.domain.ProductCode

class ProductDuplicateCodeException(val code: ProductCode) :
    BusinessException(ProductErrorCode.PRODUCT_CODE_DUPLICATED)