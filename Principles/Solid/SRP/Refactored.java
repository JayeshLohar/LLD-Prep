// Refactored version following Single Responsibility Principle: each class has one reason to change.
public class Refactored {

    // Only holds data.
    static class Employee {
        private final String name;
        private final double hourlyRate;
        private final int hoursWorked;

        Employee(String name, double hourlyRate, int hoursWorked) {
            this.name = name;
            this.hourlyRate = hourlyRate;
            this.hoursWorked = hoursWorked;
        }

        String getName() { return name; }
        double getHourlyRate() { return hourlyRate; }
        int getHoursWorked() { return hoursWorked; }
    }

    // Only knows the pay rules.
    static class PayCalculator {
        double calculate(Employee employee) {
            int hours = employee.getHoursWorked();
            double pay = employee.getHourlyRate() * Math.min(hours, 40);
            if (hours > 40) {
                pay += employee.getHourlyRate() * 1.5 * (hours - 40);
            }
            return pay;
        }
    }

    // Only knows how to store employees.
    static class EmployeeRepository {
        void save(Employee employee) {
            System.out.println("INSERT INTO employee VALUES ('" + employee.getName() + "')");
        }
    }

    // Only knows how to format the report.
    static class PayReportPrinter {
        String print(Employee employee, double pay) {
            return employee.getName() + " earned " + pay;
        }
    }

    public static void main(String[] args) {
        Employee employee = new Employee("Asha", 20, 45);

        new EmployeeRepository().save(employee);
        double pay = new PayCalculator().calculate(employee);
        System.out.println(new PayReportPrinter().print(employee, pay));
    }
}
