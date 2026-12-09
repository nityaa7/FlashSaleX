-- KEYS: stock counter, original reservation, release marker
-- ARGV: marker TTL in hours
local stock = redis.call('GET', KEYS[1])
if not stock then
  return {-1, 0}
end

-- Check the marker before the reservation record. A successful release can
-- outlive the original reservation key, and retries must still be idempotent.
if redis.call('EXISTS', KEYS[3]) == 1 then
  return {2, tonumber(stock)}
end

local reservation = redis.call('GET', KEYS[2])
if not reservation then
  return {-1, tonumber(stock)}
end

local separator = string.find(reservation, '|', 1, true)
if not separator then
  return {-2, tonumber(stock)}
end

local quantity = tonumber(string.sub(reservation, 1, separator - 1))
if not quantity or quantity <= 0 then
  return {-2, tonumber(stock)}
end

local remaining = redis.call('INCRBY', KEYS[1], quantity)
redis.call('SET', KEYS[3], '1', 'EX', tonumber(ARGV[1]) * 3600)
return {1, remaining}
