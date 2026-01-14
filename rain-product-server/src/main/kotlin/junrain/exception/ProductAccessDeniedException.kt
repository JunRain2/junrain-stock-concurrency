package junrain.exception

import junrain.contract.exception.BusinessException

class ProductAccessDeniedException : BusinessException(ProductErrorCode.PRODUCT_ACCESS_DENIED) {}