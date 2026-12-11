// The subject: the interface that both the real service and the proxy follow.
public interface ReportService {
    String getReport(User user, String reportId);
}
