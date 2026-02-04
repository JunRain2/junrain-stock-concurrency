-- Order 서비스 데이터베이스 초기화
CREATE DATABASE IF NOT EXISTS rain_order_db
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

-- 권한 부여
GRANT ALL PRIVILEGES ON rain_order_db.* TO 'root'@'%';
FLUSH PRIVILEGES;

-- 데이터베이스 사용
USE rain_order_db;

-- Order 테이블 생성
CREATE TABLE IF NOT EXISTS orders
(
    id                    BIGINT AUTO_INCREMENT PRIMARY KEY,
    orderer_id            BIGINT         NOT NULL COMMENT '주문자 ID (Orderer VO)',
    postal_code           VARCHAR(10)    NOT NULL COMMENT '우편번호 (Address VO)',
    street_address        VARCHAR(200)   NOT NULL COMMENT '도로명 주소 (Address VO)',
    detail_address        VARCHAR(100)   NULL COMMENT '상세주소 (Address VO)',
    order_code            VARCHAR(255)   NOT NULL COMMENT '주문 코드 (order-yyyyMMddHHmmss-xxxx)',
    order_status          VARCHAR(255)   NOT NULL COMMENT '주문 상태 (PENDING/PAID/CONFIRMED/...)',
    order_total_amount    DECIMAL(19, 2) NOT NULL COMMENT '주문 총액 (Money VO - amount)',
    order_currency_code   VARCHAR(255)   NOT NULL DEFAULT 'KOR' COMMENT '통화 코드 (Money VO)',
    created_at            DATETIME(6)    NOT NULL DEFAULT CURRENT_TIMESTAMP(6) COMMENT '생성일시',
    updated_at            DATETIME(6)    NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6) COMMENT '수정일시',
    deleted_at            DATETIME(6)    NULL COMMENT '삭제일시 (소프트 삭제)',
    UNIQUE KEY uk_order_code (order_code),
    INDEX idx_orderer_id (orderer_id),
    INDEX idx_order_status (order_status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='주문 정보';

-- OrderItem 테이블 생성
CREATE TABLE IF NOT EXISTS order_items
(
    id                BIGINT AUTO_INCREMENT PRIMARY KEY,
    product_id        BIGINT         NOT NULL COMMENT '상품 ID (Product 참조)',
    product_quantity  BIGINT         NOT NULL COMMENT '구매 수량',
    total_amounts     DECIMAL(19, 2) NOT NULL COMMENT '상품 구매 금액 (Money VO - deprecated)',
    amount            DECIMAL(19, 2) NOT NULL COMMENT '상품 구매 금액 (Money VO - amount)',
    currency_code     VARCHAR(255)   NOT NULL DEFAULT 'KOR' COMMENT '통화 코드 (Money VO)',
    order_id          BIGINT         NOT NULL COMMENT '주문 ID (Order FK)',
    seller_id         BIGINT         NOT NULL COMMENT '판매자 ID (Member 참조)',
    order_item_state  VARCHAR(255)   NOT NULL DEFAULT 'WAITING' COMMENT '주문 항목 상태',
    created_at        DATETIME(6)    NOT NULL DEFAULT CURRENT_TIMESTAMP(6) COMMENT '생성일시',
    updated_at        DATETIME(6)    NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6) COMMENT '수정일시',
    deleted_at        DATETIME(6)    NULL COMMENT '삭제일시 (소프트 삭제)',
    INDEX idx_order_id (order_id),
    INDEX idx_seller_id (seller_id),
    INDEX idx_product_id (product_id),
    FOREIGN KEY fk_order_items_order (order_id) REFERENCES orders (id),
    CONSTRAINT chk_product_quantity CHECK (product_quantity >= 1)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='주문 항목';

-- CartItem 테이블 생성
CREATE TABLE IF NOT EXISTS cart_items
(
    id         BIGINT AUTO_INCREMENT PRIMARY KEY,
    member_id  BIGINT      NOT NULL COMMENT '회원 ID (Member 참조)',
    product_id BIGINT      NOT NULL COMMENT '상품 ID (Product 참조)',
    quantity   BIGINT      NOT NULL COMMENT '장바구니 수량',
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) COMMENT '생성일시',
    updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6) COMMENT '수정일시',
    deleted_at DATETIME(6) NULL COMMENT '삭제일시 (소프트 삭제)',
    UNIQUE KEY uk_member_product (member_id, product_id) COMMENT '장바구니 중복 방지',
    INDEX idx_member_id (member_id),
    INDEX idx_product_id (product_id),
    CONSTRAINT chk_quantity CHECK (quantity >= 1)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='장바구니';
