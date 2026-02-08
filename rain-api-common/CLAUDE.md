# rain-api-common

모든 서비스가 공유하는 공통 기반 모듈

## 구성 요소

### ApiResponse<T>
통일된 API 응답 래퍼
- `success: Boolean`, `data: T?`, `meta: Meta?`
- Meta: `errorCode`, `message`, `fieldErrors`

### 예외 체계
- **ErrorCode** (인터페이스): `code`, `message`, `httpStatus` - 각 도메인에서 enum으로 구현
- **BusinessException**: ErrorCode 기반 비즈니스 예외 (커스텀 메시지 지원)
- **InfraException**: 인프라 계층 예외 마커 (인프라에서 처리 완료, 상위 계층 롤백 불필요)

### Value Objects
- **Money**: `amount` (BigDecimal), `currencyCode` (CurrencyCode) - `@Embeddable`, operator overloading
- **Address**: `postalCode`, `streetAddress`, `detailAddress` - `@Embeddable`
