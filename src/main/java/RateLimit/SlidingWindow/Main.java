package RateLimit.SlidingWindow;


import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;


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

class SlidingWindowRateLimit implements IRateLimit {

    private static final int MAX_COUNT = 5;
    private static final int FREQUENCY = 1000;
    private final Map<Integer, List<Long>> cache = new ConcurrentHashMap<>();

    @Override
    public boolean canAcquire(Request request) {
        List<Long> requestList = cache.compute(request.getUserId(), (key, value) -> {
            if (value == null) {
                return new ArrayList<>();
            }
            return value;
        });
        synchronized (requestList) {
            long timeDiff = System.currentTimeMillis() - FREQUENCY;
            while (!requestList.isEmpty() && timeDiff > requestList.get(0)) {
                requestList.remove(0);
            }
            if (requestList.size() == MAX_COUNT) {
                return false;
            }
            requestList.add(System.currentTimeMillis());
            return true;
        }
    }
}

public class Main {
    public static void main(String[] args) {
        IRateLimit rateLimit = new SlidingWindowRateLimit();
        for (int i = 0; i < 15; i++) {
            new Thread(() -> {
            }).start();
        }
    }
}

