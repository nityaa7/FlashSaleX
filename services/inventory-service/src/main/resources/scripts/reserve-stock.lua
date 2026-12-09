-- KEYS[1] = stock counter; KEYS[2] = idempotency record
-- ARGV[1] = requested quantity; ARGV[2] = idempotency TTL in hours
local quantity = tonumber(ARGV[1])
local ttlSeconds = tonumber(ARGV[2]) * 3600

if not quantity or quantity < 1 then
    return {0, "0"}
end

local previous = redis.call("GET", KEYS[2])
if previous then
    local previousQuantity, previousRemaining = string.match(previous, "^(%d+)|(%d+)$")
    if tonumber(previousQuantity) ~= quantity then
        return {-2, "0"}
    end
    return {2, previous}
end

local stock = redis.call("GET", KEYS[1])
if not stock then
    return {-1, "0"}
end

stock = tonumber(stock)
if not stock or stock < quantity then
    return {0, tostring(stock or 0)}
end

local remaining = redis.call("DECRBY", KEYS[1], quantity)
redis.call("SET", KEYS[2], tostring(quantity) .. "|" .. tostring(remaining), "EX", ttlSeconds)
return {1, tostring(remaining)}
