# rain-product-server

상품/재고 관리 서비스 (포트: 8081, DB: `rain_product_db`)

## 기술 특성
- **ORM**: Spring Data JPA + Hibernate (쓰기), QueryDSL 7.1 + KSP (읽기)
- **동시성**: Redisson 분산락 (MultiLock), Redis 원자적 재고 관리
- **배치**: JDBC Batch Insert (chunk 1,000건, max 5,000건)
- **스케줄러**: Quartz (JDBC JobStore, tablePrefix: `rain_product_db.QRTZ_`)
- **외부 의존**: Member API (`http://localhost:8082`)

## Command API
- `POST /api/v1/products/bulk?ownerId={id}` - 대량 상품 등록
- `POST /api/v1/products/reserve` - 재고 예약 (Redis)
- `POST /api/v1/products/deduct` - 재고 차감 (MySQL)
- `GET /api/v1/products/stock/availability` - 재고 가용성 확인

## Query API (CQRS)
- `GET /api/v1/products/{productId}` - 상품 상세
- `GET /api/v1/products` - 커서 페이지네이션 (검색, 필터, 정렬)

## 도메인
- **Product**: `ownerId`, `code` (ProductCode VO), `stock`, `price` (Money VO), `name` (20자, 특수문자 불가)
- **Money**: `amount` (BigDecimal 19,2), `currencyCode` (KOR), operator overloading
- **ProductCode**: `code` (unique, 빈 값 불가)

## 재고 관리 흐름
```
주문 → Redis 재고 예약 (addAndGet) → 결제 → MySQL 재고 차감
```
- 멱등성: `requestKey` (UUID, TTL 1일)
- Redis 타임아웃: 1초
- 장애 시: `exception_logs` 테이블에 에러 로그 → Quartz 5분 주기 배치 재시도

## 설정 (application.yml)
```yaml
bulk-insert:
  max-size: 5000
  chunk-size: 1000
  retry-milliseconds: 2000,5000
```

## DB 스키마
- **products**: `owner_id`, `product_code` (unique), `stock` (>= 0), `name`, `product_price` (>= 0), `product_currency_code`
- **exception_logs**: `request_key` (unique), `request_content` (JSON), `reason`, `is_executed`

## 에러 코드
| 코드 | 메시지 | HTTP |
|------|--------|------|
| PRO001 | 상품을 찾을 수 없습니다 | 404 |
| PRO002 | 이미 존재하는 상품 코드입니다 | 409 |
| PRO003 | 재고가 부족합니다 | 400 |
| PRO04 | 상품에 대한 권한이 없습니다 | 403 |
| PRO05 | 상품을 생성하던 중 예외가 발생했습니다 | 400 |

## API 계약 (rain-product-api)
- `ProductApiContract`: `reserveProducts`, `deductStocks`, `checkStockAvailability`
- Order 서버에서 사용

## 테스트
- **TestContainers**: MySQL + Redis + Toxiproxy
- **동시성 테스트**: 50개 스레드 동시 예약
- **Redis 장애 테스트**: Toxiproxy로 타임아웃/연결 실패 시뮬레이션
- **배치 재시도 테스트**: 에러 로그 → Quartz 배치 → 정합성 복구
