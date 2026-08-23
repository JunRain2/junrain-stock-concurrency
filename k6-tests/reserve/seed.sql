-- 재고 점유 부하테스트 시드
--
-- 상품 100개, 재고 각 100,000.
-- 100개인 이유: 최고 rate 1200에서도 행당 12 RPS라 경합이 사실상 없다 (시나리오 B의 분모 조건).
-- 재고 100,000인 이유: 1회 실행이 상품 1개에서 최대 약 45,000건을 쓴다. 재고 부족이 측정에 섞이면 안 된다.
--
-- 주의: ddl-auto=create 이므로 앱이 기동한 뒤에 적용해야 한다.

TRUNCATE TABLE reservations;
TRUNCATE TABLE products;
TRUNCATE TABLE members;

INSERT INTO members (id, member_type, member_name, created_at, updated_at)
VALUES (1, 'SELLER', 'BenchSeller', NOW(), NOW());

INSERT INTO products (id, owner_id, product_code, product_price, product_currency_code, stock, name, created_at, updated_at)
WITH RECURSIVE seq (n) AS (SELECT 1
                           UNION ALL
                           SELECT n + 1
                           FROM seq
                           WHERE n < 100)
SELECT n,
       1,
       CONCAT('BENCH_', LPAD(n, 4, '0')),
       10000.00,
       'KOR',
       100000,
       CONCAT('Bench', n),
       NOW(),
       NOW()
FROM seq;
