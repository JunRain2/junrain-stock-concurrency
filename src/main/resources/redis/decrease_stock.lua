-- 재고 차감. n개 상품이 모두 충분할 때만 전부 차감하고, 성공하면 완료 마커를 남긴다.
--
-- KEYS[1]   = stock_op:{trxId}          완료 마커
-- KEYS[i+1] = product_stock:{productId}
-- ARGV[1]   = 마커 TTL(초)
-- ARGV[i+1] = 차감 수량 (KEYS와 같은 순서)
--
-- 반환 {status, index}
--   status 0=성공, 2=재고부족, 3=상품없음
--   index  실패한 상품의 순번 (1-based). 성공이면 0
--   status 1(이미처리)은 멱등키를 없애면서 사라졌다. 감소/증가 규약을 맞추려고 번호만 비워 둔다
--
-- 멱등키가 없다. 같은 명령이 두 번 도착하면 두 번 차감된다 = 오버셀.
-- Redisson 커넥션 재시도(retryAttempts)를 0으로 묶어 두는 것이 이를 막는 유일한 장치다.
-- RedissonConfig 참고.
--
-- ponytail: 단일 노드 전제. Cluster로 가면 product_stock 키에 hash tag가 필요하고,
-- 마커 필드에 담긴 재고 키는 KEYS로 선언되지 않으므로 보상 스크립트가 슬롯 검사에 걸린다.

local n = #KEYS - 1

-- 검사는 전부 앞, 쓰기는 전부 뒤. Lua는 원자적이지만 롤백이 없어서, 첫 쓰기 이후에 실패할 수 있는
-- 연산이 남아 있으면 되돌릴 수 없는 "반쯤 적용된 상태"가 만들어진다
for i = 1, n do
    local current = redis.call('GET', KEYS[i + 1])
    if current == false then
        return {3, i}
    end
    if tonumber(current) < tonumber(ARGV[i + 1]) then
        return {2, i}
    end
end

for i = 1, n do
    redis.call('DECRBY', KEYS[i + 1], ARGV[i + 1])
end

-- 완료 마커. 필드를 재고 키 자체로 두면 보상이 productId를 파싱하거나 Reservation을 다시 읽지 않고
-- HGETALL 결과를 그대로 INCRBY에 넘길 수 있다 - 복구 근거가 Redis 안에서 자기완결적이 된다.
--
-- TTL은 정리(GC)용 여유가 아니라 판정 가능 기간 자체다. 마커가 스케줄러보다 먼저 사라지면
-- 실제로 적용됐던 차감을 "미적용"으로 오판하고, 그 재고는 아무도 되돌리지 못한다.
local marker = {}
for i = 1, n do
    marker[#marker + 1] = KEYS[i + 1]
    marker[#marker + 1] = ARGV[i + 1]
end
redis.call('HSET', KEYS[1], unpack(marker))
redis.call('EXPIRE', KEYS[1], ARGV[1])

return {0, 0}
