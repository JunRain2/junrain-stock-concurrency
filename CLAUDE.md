# CLAUDE.md

## 프로젝트 개요
- **목적**: 동시성 환경에서의 재고 관리 시스템 성능 최적화
- **주요 기술**: Kotlin 2.1.0, Spring Boot 3.5.7, MySQL, Redis, Kotlin Coroutines
- **구조**: Gradle 멀티모듈 모노레포 (Provider-Owned API Module 패턴)
  - `rain-api-common`: 공통 기반 (ApiResponse, ErrorCode, BaseException)
  - `rain-member-server`: 회원 관리 서비스
    - `rain-member-api`: Member API 계약 (다른 서비스에서 사용)
  - `rain-product-server`: 상품/재고 관리 서비스
    - `rain-product-api`: Product API 계약 (다른 서비스에서 사용)
  - `rain-order-server`: 주문 처리 서비스

## 아키텍처

### 모듈 구조
```
stock-concurrency/
├── rain-api-common/              # 공통 기반 계약
│   └── src/main/kotlin/junrain/
│       ├── api/dto/ApiResponse.kt
│       └── common/exception/
│
├── rain-member-server/
│   ├── rain-member-api/          # Member API 계약 (공유)
│   │   └── src/main/kotlin/api/member/
│   │       ├── MemberApiContract.kt
│   │       └── MemberRoleVerificationResponse.kt
│   └── src/                      # Member 구현
│
├── rain-product-server/
│   ├── rain-product-api/         # Product API 계약 (공유)
│   │   └── src/main/kotlin/api/product/
│   │       ├── ProductApiContract.kt
│   │       ├── ReserveProductsRequest.kt
│   │       ├── ReserveProductsResponse.kt
│   │       └── ...
│   └── src/                      # Product 구현
│
└── rain-order-server/            # Order 구현 (API 미제공)
    └── src/
```

### API 의존성 체인
```
Order Server → Product API → Member API
                     ↓              ↓
              Product Server   Member Server
```

### 레이어드 아키텍처 (각 서버 내부)
- **패턴**: 4계층 레이어드 아키텍처 + DDD 원칙
- **디렉토리 구조**:
```
/src/main/kotlin/junrain/{module}
  /command
    /ui                (Controller, Request/Response DTO)
    /application       (Service, Application DTO)
    /domain            (Entity, Repository interface, Value Object)
    /infrastructure    (Repository impl, API client)
  /query               (Read model - 적용 가능한 경우)
```
- **의존성 규칙**: UI → Application → Domain ← Infrastructure
- **핵심 원칙**: Domain 계층은 순수 비즈니스 로직만 포함 (다른 계층에 의존하지 않음)

## 코딩 컨벤션
- **네이밍**:
  - 클래스: PascalCase (예: `Product`, `Money`, `OrderPlacementService`)
  - 변수/함수: camelCase (예: `productId`, `deductStocks()`)
  - 패키지: lowercase.dotted (예: `junrain.product.command.domain`)
- **들여쓰기**: 4칸 (스페이스)
- **따옴표**: 쌍따옴표 (")
- **에러 메시지**: 한글 사용 (사용자 친화적)

## 선호 라이브러리
- **Redisson (3.52.0)** - Redis 분산락
- **QueryDSL (7.1) with KSP** - 타입 안전 쿼리
- **Kotlin Coroutines (1.8.1)** - 비동기 처리
- **TestContainers (1.20.4)** - 통합 테스트 (MySQL, Redis, Toxiproxy)
- **Micrometer Prometheus** - 메트릭 수집
- **kotlin-logging (7.0.3)** - 구조화된 로깅
- **Spring Data JPA + Hibernate** - ORM

## 코딩 표준
- **함수**: 단일 책임 원칙, 도메인 검증은 `init {}` 블록에서 수행
- **에러 처리**:
  - `BusinessException` 상속으로 비즈니스 예외 정의
  - `ErrorCode` enum으로 에러 코드/메시지/HTTP 상태 관리
  - `ApiResponse<T>` 래퍼로 통일된 응답 포맷 사용
  - Infrastructure 계층 예외는 `InfraException`으로 감싸기
  - 도메인 검증 실패 시 `require()` 사용 (한글 메시지)
- **비동기**: `suspend` 함수와 Kotlin coroutines 사용
- **Value Objects**:
  - 불변(immutable) 설계
  - Operator overloading 활용 (예: `Money` 클래스의 `+`, `-`, `*`, `/`)
  - `@Embeddable` 어노테이션으로 Entity에 포함
- **Batch 작업**: Bulk insert/update 시 chunk 단위로 처리

## 워크플로
- **브랜치**: feature/기능명
- **커밋**: `type: 내용` (한글 메시지)
  - 예: `feat: 로그인 기능 추가`, `refactor: 모노레포 멀티모듈로 변경`, `test: Member 모듈 테스트 추가`

## 제약 조건
- **성능**:
  - API 응답 p95 < 200ms (Prometheus histogram으로 모니터링)
  - Bulk 작업: 최대 5000건, chunk 1000건 단위 처리
  - Redis timeout 명시적 처리 필수
  - Batch statement rewriting 활성화 (`rewriteBatchedStatements=true`)
- **동시성**:
  - 분산 환경에서 Redisson 분산락 사용
  - Optimistic/Pessimistic locking 전략 적절히 적용
- **데이터베이스**:
  - MySQL Dialect 사용
  - Connection pool 적절히 관리
  - QueryDSL로 타입 안전 쿼리 작성
  - **도메인별 데이터베이스 분리**:
    - Member: `rain_member_db`
    - Product: `rain_product_db` (Quartz: `rain_product_db.QRTZ_*`)
    - Order: `rain_order_db`
- **모듈 독립성**:
  - 모듈 간 통신은 Provider-Owned API Module 사용
  - 각 도메인이 자신의 API 모듈 소유 (`rain-member-api`, `rain-product-api`)
  - API 계약은 `api.{domain}` 패키지 (예: `api.member`, `api.product`)
  - API 변경 시 컴파일 타임에 Breaking Change 감지
  - 공통 기반 코드만 `rain-api-common`에 집중
- **테스트**:
  - 통합 테스트는 TestContainers로 실제 DB/Redis 환경 검증
  - 단위 테스트는 Mockito Kotlin 활용

## Docker 환경
- **docker-compose.yml**: 3개 서버 + MySQL + Redis 통합 실행
- **데이터베이스 초기화**: `docker/mysql/init.sql`로 3개 DB 자동 생성
- **서비스 포트**:
  - Member: 8082
  - Product: 8081
  - Order: 8083
  - MySQL: 3306
  - Redis: 6379
- **헬스체크**: 각 서비스는 `/actuator/health` 엔드포인트 제공
- **실행**: `docker-compose up --build`
- **문서**: `README-DOCKER.md` 참고

## Claude 주의사항
1. 에러는 절대 무시하지 말고 명시적으로 처리 (`BusinessException` 또는 `InfraException` 사용)
2. Domain 계층은 순수 비즈니스 로직만 포함 (Infrastructure 의존 금지)
3. Entity 생성 시 반드시 `init {}` 블록에서 도메인 검증 수행 (`require()` 사용)
4. Bulk 작업 시 chunk 단위 처리로 메모리 최적화 (설정: max 5000건, chunk 1000건)
5. 비동기 작업은 Kotlin coroutines 사용 (`suspend` 함수)
6. 분산 환경을 고려한 동시성 제어 (Redisson 분산락 활용)
7. Value Object는 불변으로 설계하고 operator overloading 활용 (예: `Money` 클래스)
8. 테스트는 TestContainers로 실제 DB/Redis 환경에서 검증
9. 에러 메시지는 한글로 작성 (사용자 친화적)
10. 성능 메트릭 모니터링 활성화 (Actuator `/actuator/prometheus` 엔드포인트)
11. `ApiResponse<T>` 래퍼로 일관된 API 응답 구조 유지
12. Repository 인터페이스는 Domain 계층에, 구현은 Infrastructure 계층에 배치
13. **API 계약 변경 시**: 해당 API 모듈(`rain-{domain}-api`) 수정 → 컴파일 타임 검증
14. **API 타입**: 계약에서는 표준 타입(BigDecimal) 사용, 내부에서 도메인 타입(Money)으로 변환
15. **데이터베이스**: 각 서비스는 독립 DB 사용 (`rain_{domain}_db`)
