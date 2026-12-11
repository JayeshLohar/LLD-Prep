// The Singleton: one shared configuration object for the whole application.
public class AppConfig {
    private String environment = "dev";

    // 1. Private constructor: nobody outside can call new AppConfig().
    private AppConfig() { }

    // 2. The holder class is loaded only on the first getInstance() call.
    //    The JVM guarantees class loading is thread-safe, so no locks are needed.
    private static class Holder {
        private static final AppConfig INSTANCE = new AppConfig();
    }

    // 3. One global access point.
    public static AppConfig getInstance() { return Holder.INSTANCE; }

    public synchronized String getEnvironment() { return environment; }
    public synchronized void setEnvironment(String environment) { this.environment = environment; }
}
