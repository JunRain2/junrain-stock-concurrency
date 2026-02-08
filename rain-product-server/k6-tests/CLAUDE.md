# K6 부하 테스트

API별로 정리된 K6 부하 테스트 스크립트 모음

## 디렉토리 구조

```
k6-tests/
├── common/                          # 공통 유틸리티
│   ├── common.js                    # 공통 메트릭, HTML 생성 함수
│   └── clear-redis.sh               # Redis 완전 초기화 스크립트
│
├── purchase/                        # 상품 구매 API 테스트
│   ├── step1-single-product.js      # 단일 상품 경합 테스트
│   ├── step2-multiple-products.js   # 다중 상품 분산 테스트
│   ├── step3-mixed-scenario.js      # 혼합 시나리오 테스트
│   ├── step4-stock-depletion.js     # 재고 소진 테스트
│   ├── test-data.sql                # 구매 테스트용 초기 데이터
│   └── init-redis-stock.sh          # Redis 재고 초기화 스크립트
│
├── registration/                    # 상품 등록 API 테스트
│   ├── step1-basic-performance.js   # 기본 성능 측정
│   ├── step2-concurrent-brands.js   # 동시성 테스트
│   ├── step3-extreme-load.js        # 극한 상황 테스트
│   └── test-data-registration.sql   # 등록 테스트용 초기 데이터
│
├── run-all-tests.sh                 # 구매 API 전체 테스트 실행
└── run-registration-tests.sh        # 등록 API 전체 테스트 실행
```

## 실행 방법

### 사전 준비
```bash
brew install k6
./gradlew bootRun
```

### 상품 구매 API 테스트
```bash
mysql -u root -p1234 foo < k6-tests/purchase/test-data.sql
./k6-tests/run-all-tests.sh  # 전체 실행 (~32분)

# 개별 실행
k6 run --env BASE_URL=http://localhost:8080 k6-tests/purchase/step1-single-product.js
```

### 상품 등록 API 테스트
```bash
mysql -u root -p1234 foo < k6-tests/registration/test-data-registration.sql
./k6-tests/run-registration-tests.sh  # 전체 실행 (~35분)

# 개별 실행
k6 run --env BASE_URL=http://localhost:8080 --env OWNER_ID=1 k6-tests/registration/step1-basic-performance.js
```

### Redis 초기화 (구매 API 테스트 전 필요)
```bash
bash k6-tests/common/clear-redis.sh
bash k6-tests/purchase/init-redis-stock.sh  # product:1~10 각 100,000개
```
`run-all-tests.sh`는 각 Step 실행 전 자동으로 Redis를 초기화함

## 테스트 시나리오

### 구매 API (Pessimistic Lock)

| Step | 목적 | 특징 | VU | 소요시간 |
|------|------|------|----|----|
| Step 1 | 최악의 Lock 경합 | 동일 상품(ID=1) 구매 | 10-200 | ~7분 |
| Step 2 | Lock 경합 분산 | 1~10번 상품 랜덤 | 20-500 | ~2.5분 |
| Step 3 | 운영 환경 시뮬레이션 | Hot Item + 일반 트래픽 | 80-200 | ~16분 |
| Step 4 | 재고 소진 | 초고강도 부하 | 500-1500 | ~7분 |

### 등록 API (Bulk Registration)

| Step | 목적 | 시나리오 | VU | 소요시간 |
|------|------|----------|----|----------|
| Step 1 | 기본 성능 | 100/500/1K/3K/5K개 순차 | 1 | ~10분 |
| Step 2 | 동시성 | 5개 브랜드 동시 등록 | 5 | ~10분 |
| Step 3 | 극한 상황 | 10개 브랜드 x 5K개 동시 | 10 | ~20분 |

## 성능 목표

| 메트릭 | 구매 API | 등록 API |
|--------|---------|---------|
| P95 응답시간 | < 3초 | 배치 크기별 상이 |
| P99 응답시간 | < 5초 | 배치 크기별 상이 |
| 에러율 | < 1% (Step1-2) | - |
| 처리량 | - | > 100 products/sec |

## 환경 변수
```bash
export BASE_URL=http://localhost:8080
export MYSQL_HOST=localhost
export MYSQL_PORT=3306
export MYSQL_USER=root
export MYSQL_PASSWORD=1234
export MYSQL_DB=foo
export REDIS_HOST=localhost
export REDIS_PORT=6379
export OWNER_ID=1
```
