package junrain.exception

import junrain.common.exception.MemberErrorCode
import junrain.contract.exception.BusinessException

class MemberNotFoundException : BusinessException(MemberErrorCode.MEMBER_NOT_FOUND) {
}