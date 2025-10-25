package RateLimit.tokenbucket;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

class RateLimitConfig {
    long currentTime;
    int totalCapacity;
    int currentCapacity;
    // 1 token/1ms
    // 1 token/5000ms
    // 1 token/ 100ms
    int fillTime;

    RateLimitConfig(int totalCapacity, int fillTime) {
        currentTime = System.currentTimeMillis();
        this.totalCapacity = totalCapacity;
        this.currentCapacity = totalCapacity;
        this.fillTime = fillTime;
    }
}

class Request {
    private final Integer userId;
    private final String resourcePath;
    private final String ipAddress;

    public Request(int id, String resourcePath, String ipAddress) {
        this.userId = id;
        this.resourcePath = resourcePath;
        this.ipAddress = ipAddress;
    }

    public Integer getUserId() {
        return userId;
    }

    public String getResourcePath() {
        return resourcePath;
    }

    public String getIpAddress() {
        return ipAddress;
    }
}

interface IRateLimit {
    boolean canAcquire(Request request);
}

abstract class BaseRateLimit implements IRateLimit {

    public void fillBucket(RateLimitConfig config) {
        long currentTime = System.currentTimeMillis();
        int tokenToAdd = (int) ((currentTime - config.currentTime) / config.fillTime);
        if (tokenToAdd > 0) {
            config.currentCapacity = Math.min(config.totalCapacity, config.currentCapacity + tokenToAdd);
            config.currentTime = currentTime + (long) tokenToAdd * config.fillTime;
        }
    }

    public boolean checkCapacity(final RateLimitConfig config) {
        synchronized (config) {
            fillBucket(config);
            if (config.currentCapacity == 0) {
                return false;
            }
            config.currentCapacity -= 1;
            return true;
        }
    }
}

class TokenBucketUserRateLimit extends BaseRateLimit {

    private static final int TOTAL_CAPACITY = 5;
    private static final int FILL_TIME = 1000;

    private final Map<Integer, RateLimitConfig> cache = new ConcurrentHashMap<>();

    @Override
    public boolean canAcquire(Request request) {
        RateLimitConfig config = cache.compute(request.getUserId(), (key, value) -> {
            if (value == null) {
                return new RateLimitConfig(TOTAL_CAPACITY, FILL_TIME);
            }
            return value;
        });
        return checkCapacity(config);
    }
}

class TokenBucketPathRateLimit extends BaseRateLimit {

    private static final int TOTAL_CAPACITY = 5;
    private static final int FILL_TIME = 1000;

    private final Map<String, RateLimitConfig> cache = new ConcurrentHashMap<>();

    @Override
    public boolean canAcquire(Request request) {
        RateLimitConfig config = cache.compute(request.getResourcePath(), (key, value) -> {
            if (value == null) {
                return new RateLimitConfig(TOTAL_CAPACITY, FILL_TIME);
            }
            return value;
        });
        return checkCapacity(config);
    }
}

class TokenBucketIpRateLimit extends BaseRateLimit {

    private static final int TOTAL_CAPACITY = 5;
    private static final int FILL_TIME = 1000;

    private final Map<String, RateLimitConfig> cache = new ConcurrentHashMap<>();

    @Override
    public boolean canAcquire(Request request) {
        RateLimitConfig config = cache.compute(request.getIpAddress(), (key, value) -> {
            if (value == null) {
                return new RateLimitConfig(TOTAL_CAPACITY, FILL_TIME);
            }
            return value;
        });
        return checkCapacity(config);
    }
}

enum RateLimitType {
    IP, RESOURCE, USER
}

class RateLimitFactory {

    private static final IRateLimit ipBasedRateLimit = new TokenBucketIpRateLimit();
    private static final IRateLimit userBasedRateLimit = new TokenBucketUserRateLimit();
    private static final IRateLimit resourceBasedRateLimit = new TokenBucketPathRateLimit();

    private RateLimitFactory() {
        throw new RuntimeException("Object cannot be created");
    }

    public static IRateLimit getRateLimit(RateLimitType rateLimitType) {
        switch (rateLimitType) {
            case IP:
                return ipBasedRateLimit;
            case RESOURCE:
                return resourceBasedRateLimit;
            case USER:
                return userBasedRateLimit;
            default:
                throw new RuntimeException("Invalid Rate Limit type: " + rateLimitType);
        }
    }
}

public class Main {
    public static void main(String[] args) {
        IRateLimit rateLimit = RateLimitFactory.getRateLimit(RateLimitType.IP);
        boolean canAcquire = rateLimit.canAcquire(new Request(1, "/user", "123.2.3.4"));
        System.out.println(canAcquire);
    }
}
