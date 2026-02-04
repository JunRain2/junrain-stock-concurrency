# Docker Compose 실행 가이드

## 사전 요구사항

- Docker 20.10+
- Docker Compose 2.0+

## 빠른 시작

### 1. 전체 서비스 실행

```bash
# 전체 빌드 및 실행 (최초 실행 시)
docker-compose up --build

# 백그라운드 실행
docker-compose up -d

# 로그 확인
docker-compose logs -f

# 특정 서비스 로그만 보기
docker-compose logs -f member-server
docker-compose logs -f product-server
docker-compose logs -f order-server
```

### 2. 서비스 상태 확인

```bash
# 모든 서비스 상태
docker-compose ps

# 헬스체크 확인
curl http://localhost:8082/actuator/health  # Member
curl http://localhost:8081/actuator/health  # Product
curl http://localhost:8083/actuator/health  # Order
```

### 3. 서비스 중지 및 제거

```bash
# 중지
docker-compose stop

# 중지 + 컨테이너 제거
docker-compose down

# 중지 + 컨테이너/볼륨/네트워크 모두 제거
docker-compose down -v
```

## 서비스 구성

### 포트 매핑

| 서비스 | 컨테이너 포트 | 호스트 포트 |
|--------|--------------|------------|
| MySQL | 3306 | 3306 |
| Redis | 6379 | 6379 |
| Member Server | 8082 | 8082 |
| Product Server | 8081 | 8081 |
| Order Server | 8083 | 8083 |

### 데이터베이스 구조

각 서비스는 독립적인 데이터베이스를 사용합니다:

| 서비스 | 데이터베이스 |
|--------|-------------|
| Member | rain_member_db |
| Product | rain_product_db |
| Order | rain_order_db |

**장점:**
- 도메인별 데이터 완전 격리
- 백업/복원 개별 수행 가능
- 테이블명 충돌 방지
- 마이크로서비스 원칙 준수

### 서비스 의존성

```
Order Server (8083)
  └─→ Product Server (8081)
        ├─→ Member Server (8082)
        │     └─→ MySQL
        ├─→ MySQL
        └─→ Redis
```

## API 테스트

### 1. Member 서버 테스트

```bash
# SELLER 회원 생성
curl -X POST http://localhost:8082/api/v1/members \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Test Seller",
    "memberType": "SELLER"
  }'

# SELLER 검증
curl "http://localhost:8082/api/v1/members/me/seller?memberId=1"
```

### 2. Product 서버 테스트 (Member API 호출)

```bash
# 상품 등록 (내부적으로 Member API 호출하여 SELLER 검증)
curl -X POST http://localhost:8081/api/v1/products \
  -H "Content-Type: application/json" \
  -d '{
    "sellerId": 1,
    "productName": "테스트 상품",
    "productCode": "TEST-001",
    "price": 10000,
    "quantity": 100
  }'

# 재고 확인
curl "http://localhost:8081/api/v1/products/stock/availability?productId=1&requiredQuantity=10"
```

### 3. Order 서버 테스트 (Product API 호출)

```bash
# 주문 생성 (내부적으로 Product API 호출하여 재고 예약)
curl -X POST http://localhost:8083/api/v1/orders \
  -H "Content-Type: application/json" \
  -d '{
    "memberId": 1,
    "products": [
      {
        "productId": 1,
        "quantity": 5
      }
    ],
    "shippingAddress": {
      "zipCode": "12345",
      "address1": "서울시 강남구",
      "address2": "테헤란로 123"
    }
  }'
```

## 개발 시 팁

### 특정 서비스만 재시작

```bash
# Product 서버만 재빌드 + 재시작
docker-compose up -d --build product-server

# Order 서버만 재시작 (빌드 없이)
docker-compose restart order-server
```

### 로그 레벨 조정

환경 변수로 로그 레벨을 조정할 수 있습니다:

```yaml
# docker-compose.yml에서
environment:
  LOGGING_LEVEL_JUNRAIN: DEBUG
```

### 데이터베이스 직접 접속

```bash
# Member DB
docker exec -it rain-mysql mysql -u root -p1234 rain_member_db

# Product DB
docker exec -it rain-mysql mysql -u root -p1234 rain_product_db

# Order DB
docker exec -it rain-mysql mysql -u root -p1234 rain_order_db
```

### 데이터베이스 백업

```bash
# Member DB 백업
docker exec rain-mysql mysqldump -u root -p1234 rain_member_db > backup_member.sql

# Product DB 백업
docker exec rain-mysql mysqldump -u root -p1234 rain_product_db > backup_product.sql

# Order DB 백업
docker exec rain-mysql mysqldump -u root -p1234 rain_order_db > backup_order.sql
```

### Redis 직접 접속

```bash
docker exec -it rain-redis redis-cli
```

## 트러블슈팅

### 빌드 실패 시

```bash
# 캐시 없이 재빌드
docker-compose build --no-cache

# Gradle 캐시 정리
./gradlew clean
```

### 포트 충돌 시

로컬에서 이미 사용 중인 포트가 있다면 `docker-compose.yml`에서 호스트 포트를 변경:

```yaml
ports:
  - "18082:8082"  # 8082 대신 18082 사용
```

### 헬스체크 실패 시

```bash
# 서비스 로그 확인
docker-compose logs member-server

# 컨테이너 내부 접속
docker exec -it rain-member-server sh
wget -O- http://localhost:8082/actuator/health
```

### 데이터 초기화

```bash
# 볼륨 포함 모든 데이터 제거
docker-compose down -v

# 재시작
docker-compose up -d
```

## 통합 테스트 스크립트

전체 시나리오를 테스트하는 스크립트:

```bash
chmod +x test-integration.sh
./test-integration.sh
```

## 모니터링

### Prometheus 메트릭

```bash
curl http://localhost:8082/actuator/prometheus  # Member
curl http://localhost:8081/actuator/prometheus  # Product
curl http://localhost:8083/actuator/prometheus  # Order
```

### 리소스 사용량

```bash
docker stats
```
