-- Product 서비스 데이터베이스 초기화
CREATE DATABASE IF NOT EXISTS rain_product_db
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

-- 권한 부여
GRANT ALL PRIVILEGES ON rain_product_db.* TO 'root'@'%';
FLUSH PRIVILEGES;

-- 데이터베이스 사용
USE rain_product_db;

-- Product 테이블 생성
CREATE TABLE IF NOT EXISTS products
(
    id                    BIGINT AUTO_INCREMENT PRIMARY KEY,
    owner_id              BIGINT         NOT NULL COMMENT '판매자(판매처) ID',
    product_code          VARCHAR(255)   NOT NULL COMMENT '상품 코드 (VO)',
    code                  VARCHAR(255)   NOT NULL COMMENT '상품 코드 실제값',
    stock                 BIGINT         NOT NULL DEFAULT 0 COMMENT '현재 재고 수량',
    name                  VARCHAR(20)    NOT NULL COMMENT '상품명 (한글/영문/숫자만)',
    product_price         DECIMAL(19, 2) NOT NULL COMMENT '가격 (Money VO - amount)',
    product_currency_code VARCHAR(255)   NOT NULL DEFAULT 'KOR' COMMENT '통화 코드 (Money VO)',
    created_at            DATETIME(6)    NOT NULL DEFAULT CURRENT_TIMESTAMP(6) COMMENT '생성일시',
    updated_at            DATETIME(6)    NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6) COMMENT '수정일시',
    deleted_at            DATETIME(6)    NULL COMMENT '삭제일시 (소프트 삭제)',
    UNIQUE KEY uk_product_code (product_code),
    UNIQUE KEY uk_code (code),
    INDEX idx_owner_id (owner_id),
    CONSTRAINT chk_stock CHECK (stock >= 0),
    CONSTRAINT chk_price CHECK (product_price >= 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='상품 정보';

-- Exception log 테이블 생성 (재고 정합성 보장용)
CREATE TABLE IF NOT EXISTS exception_logs
(
    id              BIGINT AUTO_INCREMENT PRIMARY KEY,
    request_key     VARCHAR(255) UNIQUE COMMENT '멱등성 보장 키',
    request_content JSON COMMENT '재시도할 요청 데이터',
    reason          VARCHAR(255) COMMENT '에러 타입 (STOCK_CHANGE)',
    created_at      TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '로그 생성 시간',
    is_executed     TINYINT(1) DEFAULT 0 COMMENT '재시도 완료 여부 (0=대기, 1=완료)',
    INDEX idx_execution_status (is_executed, created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='Redis-MySQL 재고 정합성 로그';
