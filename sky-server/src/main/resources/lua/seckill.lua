-- 秒杀抢券脚本
-- KEYS[1] 库存 key    seckill:{voucherId}:stock
-- KEYS[2] 已领集合    seckill:{voucherId}:order
-- ARGV[1] 用户 id
-- 返回：0 成功 / 2 已领过 / 3 已抢完 / 4 未预热

local stock = redis.call('get', KEYS[1])
if stock == nil then
    return 4
end

if tonumber(stock) <= 0 then
    return 3
end

if redis.call('sismember', KEYS[2], ARGV[1]) == 1 then
    return 2
end

redis.call('decr', KEYS[1])
redis.call('sadd', KEYS[2], ARGV[1])
return 0
