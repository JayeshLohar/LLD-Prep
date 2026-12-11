// Another concrete implementation.
public class Radio implements Device {
    private boolean enabled;
    private int volume = 10;

    @Override
    public boolean isEnabled() { return enabled; }

    @Override
    public void enable() {
        enabled = true;
        System.out.println("Radio is on");
    }

    @Override
    public void disable() {
        enabled = false;
        System.out.println("Radio is off");
    }

    @Override
    public int getVolume() { return volume; }

    @Override
    public void setVolume(int volume) {
        this.volume = Math.max(0, Math.min(100, volume));
        System.out.println("Radio volume: " + this.volume);
    }
}
