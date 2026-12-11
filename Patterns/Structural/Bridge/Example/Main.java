// Runnable example of the Bridge pattern.
public class Main {

    public static void main(String[] args) {
        // Any remote works with any device. The two sides grow on their own.
        RemoteControl basicOnTv = new RemoteControl(new Tv());
        basicOnTv.togglePower();
        basicOnTv.volumeUp();

        AdvancedRemote advancedOnRadio = new AdvancedRemote(new Radio());
        advancedOnRadio.togglePower();
        advancedOnRadio.volumeUp();
        advancedOnRadio.mute();
    }
}
