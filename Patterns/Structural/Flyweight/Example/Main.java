// Runnable example of the Flyweight pattern.
public class Main {

    public static void main(String[] args) {
        Forest forest = new Forest();

        forest.plantTree(1, 2, "Oak", "green", "rough");
        forest.plantTree(5, 8, "Oak", "green", "rough");
        forest.plantTree(9, 3, "Pine", "dark green", "needles");
        forest.plantTree(4, 7, "Pine", "dark green", "needles");
        forest.draw();

        // Now plant ten thousand more. Only the position is new each time.
        for (int i = 0; i < 10_000; i++) {
            forest.plantTree(i, i * 2, i % 2 == 0 ? "Oak" : "Pine",
                    i % 2 == 0 ? "green" : "dark green", i % 2 == 0 ? "rough" : "needles");
        }

        System.out.println("Trees: " + forest.getTreeCount());
        System.out.println("Tree types created: " + forest.getTypeCount());
    }
}
