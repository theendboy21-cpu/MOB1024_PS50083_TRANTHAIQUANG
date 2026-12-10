package entity;

/** Ánh xạ bảng employee(id INT IDENTITY PK, name NVARCHAR(100), salary FLOAT). */
public class Employee {

    private int id;
    private String name;
    private double salary;

    public Employee() {
    }

    public Employee(String name, double salary) {
        this.name = name;
        this.salary = salary;
    }

    public Employee(int id, String name, double salary) {
        // this.id = id;
        // this.name = name;
        // this.salary = salary;
        setId(id);
        setName(name);
        setSalary(salary);
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        if(id < 0) {
            throw new IllegalArgumentException("ID must be non-negative.");
        }
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        if(name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Name cannot be null or empty.");
        }
        this.name = name;
    }

    public double getSalary() {
        return salary;
    }

    public void setSalary(double salary) {
        if(salary < 0) {
            throw new IllegalArgumentException("Salary must be non-negative.");
        }
        this.salary = salary;
    }

    @Override
    public String toString() {
        return String.format("%-4d | %-22s | %,14.0f", id, name, salary);
    }
}
