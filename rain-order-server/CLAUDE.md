# rain-order-server

주문 처리 서비스 (포트: 8083, DB: `rain_order_db`)

## 기술 특성
- **ORM**: Spring Data JPA + Hibernate
- **동시성**: Redisson 분산락 (주문 결제 시)
- **외부 의존**: Product API (`http://localhost:8081`)
- **이벤트**: `OrderPaidEvent` (Spring ApplicationEvent)

## 주요 기능
- **주문 생성**: Product API 재고 예약 → Order/OrderItem 생성
- **주문 결제**: 분산락(orderCode) → 상태 확인(PENDING) → Product API 재고 차감 → PAID
- **장바구니 추가**: Product API 재고 가용성 확인 → CartItem 저장

## 도메인
- **Order**: `orderer` (Orderer VO), `code` (OrderCode VO), `totalAmount` (Money VO), `status`
- **OrderItem**: `productId`, `quantity`, `price` (Money VO), `sellerId`
- **CartItem**: `memberId`, `productId`, `quantity` (UNIQUE: memberId + productId)
- **OrderCode**: 자동 생성 (`order-{yyyyMMddHHmmss}-{UUID 4자리}`)
- **OrderStatus**: PENDING → PAID → CONFIRMED → PARTIAL_CANCELLED / CANCELLED

## DB 스키마
- **orders**: `orderer_id`, `postal_code`, `street_address`, `detail_address`, `order_code` (unique), `order_status`, `order_total_amount`
- **order_items**: `product_id`, `product_quantity` (>= 1), `amount`, `order_id` (FK → orders), `seller_id`, `order_item_state`
- **cart_items**: `member_id`, `product_id`, `quantity` (>= 1), UNIQUE(member_id, product_id)

## 도메인 서비스 인터페이스 (Infrastructure에서 구현)
- `ProductCatalogService`: 재고 예약/차감 (Product API 호출)
- `StockAvailabilityService`: 재고 가용성 확인 (Product API 호출)
