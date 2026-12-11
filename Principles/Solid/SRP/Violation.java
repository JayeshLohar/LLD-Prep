// Violation of Single Responsibility Principle: one class has many reasons to change.
public class Violation {

    // Does three jobs: holds employee data, calculates pay, and saves to a database.
    static class Employee {
        private final String name;
        private final double hourlyRate;
        private final int hoursWorked;

        Employee(String name, double hourlyRate, int hoursWorked) {
            this.name = name;
            this.hourlyRate = hourlyRate;
            this.hoursWorked = hoursWorked;
        }

        // Job 1: pay rules (changes when HR changes the overtime policy)
        double calculatePay() {
            double pay = hourlyRate * Math.min(hoursWorked, 40);
            if (hoursWorked > 40) {
                pay += hourlyRate * 1.5 * (hoursWorked - 40);
            }
            return pay;
        }

        // Job 2: storage (changes when the database changes)
        void save() {
            System.out.println("INSERT INTO employee VALUES ('" + name + "')");
        }

        // Job 3: report format (changes when the report layout changes)
        String report() {
            return name + " earned " + calculatePay();
        }
    }

    public static void main(String[] args) {
        Employee employee = new Employee("Asha", 20, 45);
        employee.save();
        System.out.println(employee.report());
    }
}
