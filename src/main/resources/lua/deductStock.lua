-- 原子扣减库存
-- KEYS[1]: ce:stock:{skuId}
-- ARGV[1]: 扣减数量
-- 返回值:
--   1 = 扣减成功
--   0 = 库存不足
--  -1 = 库存未初始化(Redis中不存在该key)

local key = KEYS[1]
local quantity = tonumber(ARGV[1])

if quantity == nil or quantity <= 0 then
    return -2
end

local stock = redis.call('GET', key)
if stock == false then
    return -1
end

stock = tonumber(stock)
if stock == nil then
    return -1
end

if stock < quantity then
    return 0
end

redis.call('DECRBY', key, quantity)
return 1
