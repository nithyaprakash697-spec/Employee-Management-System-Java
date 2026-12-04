package employeemanagement;

import java.io.Serializable;
import java.time.LocalDate;

/**
 * Employee class - stores the details of one employee.
 * It is Serializable in case we want to save in binary form later.
 */
public class Employee implements Serializable {

    private static final long serialVersionUID = 1L;

    private String id;
    private String name;
    private String department;
    private String position;
    private double salary;
    private LocalDate joinDate;

    // join date is today's date if it is not given
    public Employee(String id, String name, String department, String position, double salary) {
        this(id, name, department, position, salary, LocalDate.now());
    }

    public Employee(String id, String name, String department, String position,
                    double salary, LocalDate joinDate) {
        this.id = id;
        this.name = name;
        this.department = department;
        this.position = position;
        this.salary = salary;
        this.joinDate = joinDate;
    }

    // Getters and setters (no setId because the ID should never change)
    public String getId() { return id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDepartment() { return department; }
    public void setDepartment(String department) { this.department = department; }

    public String getPosition() { return position; }
    public void setPosition(String position) { this.position = position; }

    public double getSalary() { return salary; }
    public void setSalary(double salary) { this.salary = salary; }

    public LocalDate getJoinDate() { return joinDate; }
    public void setJoinDate(LocalDate joinDate) { this.joinDate = joinDate; }

    // Converts this employee into one line of the data file
    public String toFileLine() {
        return id + "," + name + "," + department + "," + position + "," + salary + "," + joinDate;
    }

    // Builds an Employee from one line of the data file.
    // Throws an exception if the line is not in the correct format.
    public static Employee fromFileLine(String line) {
        String[] parts = line.split(",");
        if (parts.length != 6) {
            throw new IllegalArgumentException("expected 6 fields but found " + parts.length);
        }
        String id = parts[0].trim();
        String name = parts[1].trim();
        String department = parts[2].trim();
        String position = parts[3].trim();
        double salary = Double.parseDouble(parts[4].trim());   // may throw NumberFormatException
        LocalDate joinDate = LocalDate.parse(parts[5].trim()); // may throw DateTimeParseException
        return new Employee(id, name, department, position, salary, joinDate);
    }

    @Override
    public String toString() {
        return String.format("ID: %s, Name: %s, Dept: %s, Position: %s, Salary: Rs.%.2f, Joined: %s",
                id, name, department, position, salary, joinDate);
    }
}
