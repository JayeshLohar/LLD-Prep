import java.util.HashMap;
import java.util.Map;

// The proxy: same interface as the real service. It stands in front of it and controls how it is used.
public class ReportServiceProxy implements ReportService {
    private RealReportService real;                        // created only when it is really needed
    private final Map<String, String> cache = new HashMap<>();

    @Override
    public String getReport(User user, String reportId) {
        // 1. Protection: check who is asking before doing anything.
        if (!user.isAdmin()) {
            System.out.println("[Proxy] access denied for " + user.getName());
            return "ACCESS DENIED";
        }

        // 2. Caching: answer from memory if we already have it.
        if (cache.containsKey(reportId)) {
            System.out.println("[Proxy] served " + reportId + " from cache");
            return cache.get(reportId);
        }

        // 3. Lazy creation: build the real service on first use only.
        if (real == null) {
            real = new RealReportService();
        }
        String report = real.getReport(user, reportId);
        cache.put(reportId, report);
        return report;
    }
}
