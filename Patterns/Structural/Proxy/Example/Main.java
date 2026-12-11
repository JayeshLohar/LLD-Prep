// Runnable example of the Proxy pattern.
public class Main {

    public static void main(String[] args) {
        // The client uses the interface and cannot tell it is talking to a proxy.
        ReportService service = new ReportServiceProxy();   // nothing slow has happened yet

        User admin = new User("Asha", true);
        User guest = new User("Ravi", false);

        System.out.println(service.getReport(guest, "sales"));
        System.out.println();
        System.out.println(service.getReport(admin, "sales"));
        System.out.println();
        System.out.println(service.getReport(admin, "sales"));
    }
}
