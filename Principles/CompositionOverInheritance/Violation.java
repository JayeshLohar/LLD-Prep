// Violation of Composition over Inheritance: behaviour is shared by extending a base class.
public class Violation {

    static class Duck {
        void swim() { System.out.println("Swimming"); }
        void quack() { System.out.println("Quack"); }
        void fly() { System.out.println("Flying"); }
    }

    static class MallardDuck extends Duck {
    }

    // Inherits fly() and quack() it cannot honour, so it overrides them to opt out.
    static class RubberDuck extends Duck {
        @Override void quack() { System.out.println("Squeak"); }
        @Override void fly() { throw new UnsupportedOperationException("Rubber ducks can't fly"); }
    }

    static class DecoyDuck extends Duck {
        @Override void quack() { }
        @Override void fly() { throw new UnsupportedOperationException("Decoys can't fly"); }
    }

    // New requirement: a duck that flies with a rocket. Every flavour needs another subclass,
    // and the behaviour is fixed at compile time, so it can't change at runtime.
    static class RocketDuck extends Duck {
        @Override void fly() { System.out.println("Flying with a rocket"); }
    }

    public static void main(String[] args) {
        new MallardDuck().fly();
        new RocketDuck().fly();
        try {
            new RubberDuck().fly();
        } catch (UnsupportedOperationException e) {
            System.out.println("Broken contract: " + e.getMessage());
        }
    }
}
