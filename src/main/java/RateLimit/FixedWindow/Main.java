package RateLimit.FixedWindow;


import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

class UserConfig {
    long currentTime;
    int maxCount;
    int timeInMillis;

    UserConfig(int maxCount, int timeInMillis) {
        currentTime = System.currentTimeMillis();
        this.maxCount = maxCount;
        this.timeInMillis = timeInMillis;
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

class FixedWindowRateLimit implements IRateLimit {

    private static final int MAX_COUNT = 5;
    private static final int FREQUENCY = 1000;
    private final Map<Integer, UserConfig> cache = new ConcurrentHashMap<>();

    @Override
    public boolean canAcquire(Request user) {
        UserConfig config = cache.compute(user.getUserId(), (key, value) -> {
            if (value == null) {
                return new UserConfig(MAX_COUNT, FREQUENCY);
            }
            return value;
        });
        synchronized (config) {
            long timeDiff = System.currentTimeMillis() - config.currentTime;
            if (timeDiff < FREQUENCY) {
                if (config.maxCount == 0) {
                    return false;
                }
                config.maxCount -= 1;
            } else {
                config.maxCount = FREQUENCY - 1;
                config.currentTime = System.currentTimeMillis();
            }
            return true;
        }
    }
}

public class Main {
    public static void main(String[] args) {
        IRateLimit rateLimit = new FixedWindowRateLimit();
        for (int i = 0; i < 15; i++) {
            new Thread(() -> {
                boolean canAcquire = rateLimit.canAcquire(new Request(10, "/reward", "123.2.3.4"));
                System.out.println(canAcquire);
            }).start();
        }
    }
}
