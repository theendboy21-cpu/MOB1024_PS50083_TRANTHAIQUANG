package bai2.model;

public class Employee {

    private String id;
    private String name;
    private double salary;

    public Employee(String id, String name, double salary) {
        this.id = id;
        this.name = name;
        this.salary = salary;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public double getSalary() {
        return salary;
    }

    public void setSalary(double salary) {
        this.salary = salary;
    }

    public void inThongTin() {
        System.out.printf("%-6s | %-20s | Lương: %,.0f%n", id, name, salary);
    }

    @Override
    public String toString() {
        return String.format("Employee[%s, %s, %,.0f]", id, name, salary);
    }
}