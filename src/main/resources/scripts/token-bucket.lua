local capacity = tonumber(ARGV[1])
local rate = tonumber(ARGV[2])
local now = tonumber(ARGV[3])
local ttl = tonumber(ARGV[4])
local values = redis.call('HMGET', KEYS[1], 'tokens', 'timestamp')
local tokens = tonumber(values[1])
local timestamp = tonumber(values[2])
if not tokens or not timestamp then tokens = capacity; timestamp = now end
local elapsed = math.max(0, now - timestamp)
tokens = math.min(capacity, tokens + (elapsed / 1000.0) * rate)
timestamp = now
local allowed = 0
if tokens >= 1 then tokens = tokens - 1; allowed = 1 end
local remaining = math.floor(tokens)
local retryAfter = 0
if allowed == 0 and rate > 0 then retryAfter = math.ceil(((1 - tokens) / rate) * 1000) end
redis.call('HSET', KEYS[1], 'tokens', tokens, 'timestamp', timestamp)
redis.call('PEXPIRE', KEYS[1], ttl)
return {allowed, remaining, retryAfter}
