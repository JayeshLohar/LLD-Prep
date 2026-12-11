// Refactored version following Composition over Inheritance: behaviour is composed from small strategies.
public class Refactored {

    interface FlyBehavior { void fly(); }
    interface QuackBehavior { void quack(); }

    static class FlyWithWings implements FlyBehavior {
        public void fly() { System.out.println("Flying with wings"); }
    }

    static class FlyWithRocket implements FlyBehavior {
        public void fly() { System.out.println("Flying with a rocket"); }
    }

    static class NoFly implements FlyBehavior {
        public void fly() { }
    }

    static class LoudQuack implements QuackBehavior {
        public void quack() { System.out.println("Quack"); }
    }

    static class Squeak implements QuackBehavior {
        public void quack() { System.out.println("Squeak"); }
    }

    static class Silent implements QuackBehavior {
        public void quack() { }
    }

    // Duck HAS-A FlyBehavior and QuackBehavior instead of IS-A special kind of duck.
    static class Duck {
        private FlyBehavior flyBehavior;
        private final QuackBehavior quackBehavior;

        Duck(FlyBehavior flyBehavior, QuackBehavior quackBehavior) {
            this.flyBehavior = flyBehavior;
            this.quackBehavior = quackBehavior;
        }

        void fly() { flyBehavior.fly(); }
        void quack() { quackBehavior.quack(); }
        void swim() { System.out.println("Swimming"); }

        void setFlyBehavior(FlyBehavior flyBehavior) { this.flyBehavior = flyBehavior; }
    }

    public static void main(String[] args) {
        Duck mallard = new Duck(new FlyWithWings(), new LoudQuack());
        Duck rubber = new Duck(new NoFly(), new Squeak());
        Duck decoy = new Duck(new NoFly(), new Silent());

        mallard.fly();
        rubber.fly();   // no exception, just does nothing
        decoy.quack();

        // New behaviour needs no new Duck subclass, and can even change at runtime.
        rubber.setFlyBehavior(new FlyWithRocket());
        rubber.fly();
    }
}
