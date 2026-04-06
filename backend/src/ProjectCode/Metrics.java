package ProjectCode;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

public class Metrics {

    private static final long START_TIME_MS = System.currentTimeMillis();
    private static final AtomicInteger INFLIGHT_REQUESTS = new AtomicInteger(0);
    private static final AtomicLong TOTAL_REQUESTS = new AtomicLong(0);

    // key format: method|path|status
    private static final Map<String, AtomicLong> REQUEST_COUNTERS = new ConcurrentHashMap<>();

    private Metrics() {
    }

    public static void requestStarted() {
        INFLIGHT_REQUESTS.incrementAndGet();
    }

    public static void requestFinished(String method, String path, int statusCode) {
        INFLIGHT_REQUESTS.decrementAndGet();
        TOTAL_REQUESTS.incrementAndGet();

        String normalizedPath = normalizePath(path);
        String key = method + "|" + normalizedPath + "|" + statusCode;

        REQUEST_COUNTERS.computeIfAbsent(key, k -> new AtomicLong(0)).incrementAndGet();
    }

    public static String renderPrometheus() {
        StringBuilder sb = new StringBuilder();

        sb.append("# HELP java_backend_uptime_seconds Uptime of the Java backend in seconds.\n");
        sb.append("# TYPE java_backend_uptime_seconds gauge\n");
        sb.append("java_backend_uptime_seconds ").append((System.currentTimeMillis() - START_TIME_MS) / 1000.0).append("\n");

        sb.append("# HELP java_backend_inflight_requests Current number of in-flight HTTP requests.\n");
        sb.append("# TYPE java_backend_inflight_requests gauge\n");
        sb.append("java_backend_inflight_requests ").append(INFLIGHT_REQUESTS.get()).append("\n");

        sb.append("# HELP java_backend_requests_total Total number of HTTP requests handled by the backend.\n");
        sb.append("# TYPE java_backend_requests_total counter\n");
        sb.append("java_backend_requests_total ").append(TOTAL_REQUESTS.get()).append("\n");

        sb.append("# HELP java_backend_requests_by_route_total Total HTTP requests by method, path, and status.\n");
        sb.append("# TYPE java_backend_requests_by_route_total counter\n");
        for (Map.Entry<String, AtomicLong> entry : REQUEST_COUNTERS.entrySet()) {
            String[] parts = entry.getKey().split("\\|", 3);
            String method = escapeLabel(parts[0]);
            String path = escapeLabel(parts[1]);
            String status = escapeLabel(parts[2]);

            sb.append("java_backend_requests_by_route_total")
              .append("{method=\"").append(method)
              .append("\",path=\"").append(path)
              .append("\",status=\"").append(status)
              .append("\"} ")
              .append(entry.getValue().get())
              .append("\n");
        }

        return sb.toString();
    }

    private static String normalizePath(String path) {
        if (path == null || path.isEmpty()) {
            return "/";
        }

        if (path.equals("/api/files") || path.startsWith("/api/files/")) {
            return "/api/files";
        }

        if (path.equals("/static") || path.startsWith("/static/")) {
            return "/static";
        }

        return path;
    }

    private static String escapeLabel(String value) {
        return value.replace("\\", "\\\\").replace("\"", "\\\"");
    }
}
