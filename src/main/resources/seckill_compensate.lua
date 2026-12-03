-- Redis 已扣减但本地事务回滚时，补偿库存与一人一单标记。
local stockKey = 'seckill:stock:' .. ARGV[1]
local orderKey = 'seckill:order:' .. ARGV[1]
local stock = redis.call('get', stockKey)
if not stock then
    return -1
end
redis.call('incrby', stockKey, 1)
redis.call('srem', orderKey, ARGV[2])
return 1
