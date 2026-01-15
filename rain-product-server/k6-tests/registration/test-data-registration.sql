-- 상품 등록 부하 테스트용 데이터 초기화

-- 기존 데이터 삭제
TRUNCATE TABLE products;

-- 테스트용 Owner ID 사용
-- Step 1: Owner 1명 사용 (owner_id: 1)
-- Step 2: Owner 1-5명 사용 (owner_id: 1-5)
-- Step 3: Owner 1-10명 사용 (owner_id: 1-10)
--
-- 참고: Member 검증은 외부 Member API를 통해 수행됩니다.
-- 테스트 실행 전에 Member 서비스에 해당 owner_id들이 SELLER로 등록되어 있어야 합니다.

-- Step 1-3: 상품 등록 테스트
-- 상품 등록 테스트는 매번 새로운 상품을 등록하므로 초기 상품 데이터는 불필요
-- Owner ID만 유효하면 됨
