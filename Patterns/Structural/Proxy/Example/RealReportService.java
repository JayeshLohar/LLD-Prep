// The real subject: it does the work, and it is slow and costly to create.
public class RealReportService implements ReportService {

    public RealReportService() {
        System.out.println("[Real] starting up (slow, opens a database connection)");
    }

    @Override
    public String getReport(User user, String reportId) {
        System.out.println("[Real] building report " + reportId + " (slow)");
        return "Report " + reportId + " data";
    }
}
