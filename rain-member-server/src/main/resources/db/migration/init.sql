-- Member 서비스 데이터베이스 초기화
CREATE DATABASE IF NOT EXISTS rain_member_db
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

-- 권한 부여
GRANT ALL PRIVILEGES ON rain_member_db.* TO 'root'@'%';
FLUSH PRIVILEGES;

-- 데이터베이스 사용
USE rain_member_db;

-- Member 테이블 생성
CREATE TABLE IF NOT EXISTS members
(
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    member_type VARCHAR(255) NOT NULL COMMENT 'BUYER 또는 SELLER',
    member_name VARCHAR(255) NOT NULL COMMENT '회원명',
    created_at  DATETIME(6)  NOT NULL DEFAULT CURRENT_TIMESTAMP(6) COMMENT '생성일시',
    updated_at  DATETIME(6)  NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6) COMMENT '수정일시',
    deleted_at  DATETIME(6)  NULL COMMENT '삭제일시 (소프트 삭제)',
    INDEX idx_member_type (member_type)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='회원 정보';
