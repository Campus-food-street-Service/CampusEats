-- 原子恢复库存
-- KEYS[1]: ce:stock:{skuId}
-- ARGV[1]: 恢复数量
-- 返回值:
--   1 = 恢复成功
--  -1 = key不存在
--  -2 = 参数无效

local key = KEYS[1]
local quantity = tonumber(ARGV[1])

if quantity == nil or quantity <= 0 then
    return -2
end

if redis.call('EXISTS', key) == 0 then
    return -1
end

redis.call('INCRBY', key, quantity)
return 1
