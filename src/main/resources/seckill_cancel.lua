-- 关单后可靠恢复 Redis 库存与去重标记；cancelledKey 防止重复补偿。
local stockKey = 'seckill:stock:' .. ARGV[1]
local orderKey = 'seckill:order:' .. ARGV[1]
local cancelledKey = 'seckill:cancelled:' .. ARGV[3]
if redis.call('exists', cancelledKey) == 1 then
    return 0
end
local stock = redis.call('get', stockKey)
if not stock then
    return -1
end
redis.call('incrby', stockKey, 1)
redis.call('srem', orderKey, ARGV[2])
redis.call('set', cancelledKey, '1', 'EX', 86400)
return 1
