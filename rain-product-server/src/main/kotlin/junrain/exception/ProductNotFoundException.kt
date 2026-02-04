package junrain.exception

import junrain.common.exception.BusinessException


class ProductNotFoundException : BusinessException(ProductErrorCode.PRODUCT_NOT_FOUND) {}