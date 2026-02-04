package junrain.exception

import junrain.common.exception.BusinessException

class ProductAccessDeniedException : BusinessException(ProductErrorCode.PRODUCT_ACCESS_DENIED) {}